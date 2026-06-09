/**
 * Core Client — Fabric mod auto-builder
 * Called from main.js before each launch.
 * Downloads Gradle if needed, resolves correct Fabric mappings for the
 * requested Minecraft version, updates gradle.properties, then runs
 * `gradle build` to produce the mod JAR.
 */

const { execFile, exec } = require('child_process');
const https  = require('https');
const http   = require('http');
const fs     = require('fs');
const path   = require('path');
const os     = require('os');
const zlib   = require('zlib');

// ── Version mapping table ────────────────────────────────────────────────────
// Add new versions here as Fabric publishes mappings.
// yarn_mappings: from https://fabricmc.net/develop/
// fabricApi: the minimum fabric-api version string required by mods on that MC version.
//            We resolve the actual latest compatible JAR dynamically from Modrinth,
//            but record the minimum here so the error message is useful if it fails.
const VERSION_MAP = {
  '1.21.4': { yarn: '1.21.4+build.8',  loader: '0.16.9',  fabricApiMin: '0.119.4+1.21.4' },
  '1.21.3': { yarn: '1.21.3+build.2',  loader: '0.16.9',  fabricApiMin: '0.110.0+1.21.3' },
  '1.21.2': { yarn: '1.21.2+build.1',  loader: '0.16.7',  fabricApiMin: '0.105.0+1.21.2' },
  '1.21.1': { yarn: '1.21.1+build.3',  loader: '0.16.5',  fabricApiMin: '0.102.0+1.21.1' },
  '1.21':   { yarn: '1.21+build.9',    loader: '0.15.11', fabricApiMin: '0.100.8+1.21'   },
  '1.20.6': { yarn: '1.20.6+build.1',  loader: '0.15.11', fabricApiMin: '0.100.1+1.20.6' },
  '1.20.4': { yarn: '1.20.4+build.3',  loader: '0.15.9',  fabricApiMin: '0.97.2+1.20.4'  },
  '1.20.2': { yarn: '1.20.2+build.4',  loader: '0.15.3',  fabricApiMin: '0.91.6+1.20.2'  },
  '1.20.1': { yarn: '1.20.1+build.10', loader: '0.14.24', fabricApiMin: '0.92.2+1.20.1'  },
  '1.20':   { yarn: '1.20+build.1',    loader: '0.14.21', fabricApiMin: '0.83.0+1.20'    },
  '1.19.4': { yarn: '1.19.4+build.2',  loader: '0.14.21', fabricApiMin: '0.87.2+1.19.4'  },
  '1.19.2': { yarn: '1.19.2+build.28', loader: '0.14.21', fabricApiMin: '0.77.0+1.19.2'  },
  '1.18.2': { yarn: '1.18.2+build.4',  loader: '0.14.21', fabricApiMin: '0.77.0+1.18.2'  },
  '1.17.1': { yarn: '1.17.1+build.65', loader: '0.14.21', fabricApiMin: '0.46.4+1.17'    },
};

// ── Modrinth download table ───────────────────────────────────────────────────
// Maps mod ID (as used in app.js) → Modrinth project slug.
// Versions are resolved dynamically at launch time via the Modrinth API so
// this table never goes stale when new MC versions ship.
// Mods that are cosmetic/display-only (HUD, combat counters, etc.) and have
// no distributable JAR on Modrinth are marked null — they are skipped silently.
const MOD_SLUGS = {
  // Performance
  'sodium':        'sodium',
  'optifine':      null,           // not on Modrinth; skip (proprietary)
  'iris':          'iris',
  'phosphor':      'phosphor',
  'starlight':     'starlight',
  'ferritecore':   'ferrite-core',
  'noxesium':      'noxesium',
  'lithium':       'lithium',
  'entity-culling':'entity-culling',

  // HUD — built into the Core Client mod (InGameHudMixin); no separate download needed
  'fps-counter':   null,
  'cps-counter':   null,
  'armor-status':  null,
  'keystrokes':    null,
  'coordinates':   null,
  'direction':     null,
  'potion-effects':'status-effect-timer',

  // Combat — most are built-in; those with standalone Modrinth releases are mapped
  'pvp-essentials-refined': null,         // built-in bundle
  'crosshair-addon':        'better-crosshair-dynamic',
  'small-shield':           'shield-indicator',
  'better-pvp':             'better-pvp-mod',
  'reach-display':          null,         // built-in (ComboReachModule)
  'combo-counter':          null,         // built-in (ComboReachModule)
  '1.7-visuals':            'atum',       // legacy 1.7 animations
  'hitbox':                 null,         // built-in toggle
  'hit-color':              null,         // built-in (HitColorModule)
  'tnt-countdown':          null,         // built-in (TntCountdownModule)

  // Utility
  'waypoints':      'xaeros-minimap',     // includes waypoints
  'freelook':       'freelook',
  'snaplook':       null,                 // no Modrinth equivalent
  'zoom':           'ok-zoomer',
  'time-changer':   'time-changer',
  'weather-changer':null,                 // no standalone mod
  'replay-mod':     'replaymod',
};

const GRADLE_VERSION  = '8.14';
const GRADLE_URL = `https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip`;

// ── Helpers ──────────────────────────────────────────────────────────────────

function httpsGet(url) {
  return new Promise((resolve, reject) => {
    const mod = url.startsWith('https') ? https : http;
    mod.get(url, { headers: { 'User-Agent': 'CoreClient/1.0' } }, res => {
      if (res.statusCode >= 300 && res.statusCode < 400 && res.headers.location) {
        return resolve(httpsGet(res.headers.location));
      }
      const chunks = [];
      res.on('data', c => chunks.push(c));
      res.on('end', () => resolve(Buffer.concat(chunks)));
      res.on('error', reject);
    }).on('error', reject);
  });
}

function httpsGetJSON(url) {
  return httpsGet(url).then(buf => JSON.parse(buf.toString()));
}

function unzipTo(zipBuf, destDir) {
  // Pure-Node zip extraction — works on Windows, Mac, and Linux
  // without requiring any system unzip binary.
  return new Promise((resolve, reject) => {
    try {
      fs.mkdirSync(destDir, { recursive: true });

      function read32LE(buf, pos) { return buf.readUInt32LE(pos); }
      function read16LE(buf, pos) { return buf.readUInt16LE(pos); }

      let offset = 0;
      while (offset < zipBuf.length - 4) {
        const sig = read32LE(zipBuf, offset);
        if (sig !== 0x04034b50) break;

        const compression = read16LE(zipBuf, offset + 8);
        const compSize    = read32LE(zipBuf, offset + 18);
        const nameLen     = read16LE(zipBuf, offset + 26);
        const extraLen    = read16LE(zipBuf, offset + 28);
        const name        = zipBuf.toString('utf8', offset + 30, offset + 30 + nameLen);
        const dataStart   = offset + 30 + nameLen + extraLen;
        offset = dataStart + compSize;

        const outPath = path.join(destDir, name.split('/').join(path.sep));
        if (name.endsWith('/')) { fs.mkdirSync(outPath, { recursive: true }); continue; }

        fs.mkdirSync(path.dirname(outPath), { recursive: true });
        const compressed = zipBuf.slice(dataStart, dataStart + compSize);
        if (compression === 0) {
          fs.writeFileSync(outPath, compressed);
        } else if (compression === 8) {
          fs.writeFileSync(outPath, zlib.inflateRawSync(compressed));
        } else {
          return reject(new Error('Unsupported zip compression method ' + compression + ' for ' + name));
        }
      }
      resolve();
    } catch (err) { reject(err); }
  });
}

function run(cmd, args, cwd, onData) {
  return new Promise((resolve, reject) => {
    const child = execFile(cmd, args, { cwd, env: { ...process.env, JAVA_HOME: getJavaHome() } });
    child.stdout.on('data', d => onData && onData(d.toString()));
    child.stderr.on('data', d => onData && onData(d.toString()));
    child.on('close', code => code === 0 ? resolve() : reject(new Error(`Exit ${code}`)));
  });
}

function getJavaHome() {
  // 1. Honour explicit env var first
  if (process.env.JAVA_HOME && fs.existsSync(process.env.JAVA_HOME)) {
    return process.env.JAVA_HOME;
  }

  // 2. Scan Adoptium folder for any jdk-21.x install (handles jdk-21.0.11+10 etc.)
  const adoptiumDir = 'C:\\Program Files\\Eclipse Adoptium';
  if (fs.existsSync(adoptiumDir)) {
    const entries = fs.readdirSync(adoptiumDir);
    const jdk21 = entries
      .filter(e => e.startsWith('jdk-21') && fs.existsSync(path.join(adoptiumDir, e, 'bin', 'java.exe')))
      .sort()
      .pop();
    if (jdk21) return path.join(adoptiumDir, jdk21);
  }

  // 3. Mac / Linux fallbacks
  const unix = [
    '/usr/lib/jvm/java-21-openjdk-amd64',
    '/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home',
  ];
  for (const c of unix) {
    if (fs.existsSync(c)) return c;
  }

  return '';
}

// ── Gradle download + mod build helpers ──────────────────────────────────────

/**
 * Download Gradle if not already cached, return the path to the gradle executable.
 * Cache location: <userData>/gradle-<version>/
 */
async function ensureGradle(log) {
  const gradleHome = path.join(os.homedir(), '.core-client', `gradle-${GRADLE_VERSION}`);
  const gradleExe  = process.platform === 'win32'
    ? path.join(gradleHome, `gradle-${GRADLE_VERSION}`, 'bin', 'gradle.bat')
    : path.join(gradleHome, `gradle-${GRADLE_VERSION}`, 'bin', 'gradle');

  if (fs.existsSync(gradleExe)) {
    log(`Gradle ${GRADLE_VERSION} already cached.`);
    return gradleExe;
  }

  log(`Downloading Gradle ${GRADLE_VERSION}…`);
  fs.mkdirSync(gradleHome, { recursive: true });
  const zipBuf = await httpsGet(GRADLE_URL);
  await unzipTo(zipBuf, gradleHome);

  if (!fs.existsSync(gradleExe)) {
    throw new Error(`Gradle install failed — expected binary at: ${gradleExe}`);
  }
  if (process.platform !== 'win32') {
    fs.chmodSync(gradleExe, 0o755);
  }
  log(`Gradle ${GRADLE_VERSION} ready.`);
  return gradleExe;
}

/**
 * Build the leaf-titlescreen mod from source for the given MC version.
 * Updates gradle.properties with the correct mappings, then runs `gradle build`.
 * Returns the path to the produced JAR.
 */
async function buildModFromSource(mcVersion, log) {
  const mappings = VERSION_MAP[mcVersion];
  if (!mappings) {
    throw new Error(`No Fabric mappings found for Minecraft ${mcVersion}. Cannot build mod from source.`);
  }

  const modDir = path.join(__dirname, '../../mod');
  const propsPath = path.join(modDir, 'gradle.properties');

  // Update gradle.properties for the target MC version
  let props = fs.readFileSync(propsPath, 'utf8');
  props = props
    .replace(/^minecraft_version=.*/m, `minecraft_version=${mcVersion}`)
    .replace(/^yarn_mappings=.*/m,     `yarn_mappings=${mappings.yarn}`)
    .replace(/^loader_version=.*/m,    `loader_version=${mappings.loader}`)
    .replace(/^fabric_version=.*/m,    `fabric_version=${mappings.fabricApiMin}`);
  fs.writeFileSync(propsPath, props, 'utf8');
  log(`Updated gradle.properties for MC ${mcVersion} (yarn: ${mappings.yarn})`);

  const gradleExe = await ensureGradle(log);

  log(`Building leaf-titlescreen mod for MC ${mcVersion}…`);
  await run(gradleExe, ['build', '--no-daemon'], modDir, msg => log(msg.trimEnd()));

  // Gradle puts the output JAR in mod/build/libs/
  const libsDir = path.join(modDir, 'build', 'libs');
  const jars = fs.readdirSync(libsDir).filter(f => f.endsWith('.jar') && !f.includes('-sources') && !f.includes('-dev'));
  if (jars.length === 0) {
    throw new Error(`Gradle build succeeded but no JAR found in ${libsDir}`);
  }
  const builtJar = path.join(libsDir, jars[0]);
  log(`Build complete: ${builtJar}`);
  return builtJar;
}

// ── Main export ──────────────────────────────────────────────────────────────

/**
 * Install all enabled mods into the game's /mods directory.
 * - Builds the leaf-titlescreen mod from source for the target MC version,
 *   ensuring Mixin mappings are always correct.
 * - Downloads enabled Modrinth-backed mods that aren't already present.
 * - Removes any JAR for a mod the user has now disabled.
 *
 * @param {string}   mcVersion   e.g. "1.21.1"
 * @param {string}   gameDir     MCLC game directory
 * @param {string[]} enabledMods Array of mod IDs the user has toggled on (from renderer)
 * @param {function} log         log callback(msg)
 * @param {function} send        progress callback(step, pct)
 * @returns {Promise<string>}    path to leaf-titlescreen JAR
 */
async function buildMod(mcVersion, gameDir, enabledMods, log, send) {
  const modsDir = path.join(gameDir, 'mods');
  fs.mkdirSync(modsDir, { recursive: true });

  // ── 1. Install the Core Client title-screen mod ───────────────────────────
  // Build from source for every MC version so that the Mixin annotation
  // resolves against the correct intermediary mappings — otherwise Fabric's
  // Mixin processor throws "missing @Mixin annotation" at startup.
  const destJar = path.join(modsDir, `leaf-titlescreen-${mcVersion}.jar`);

  // Always remove ALL leaf-titlescreen JARs before reinstalling.
  // Previously we kept the file if its name matched, which meant a corrupt
  // or wrong-version JAR was never replaced. Now we unconditionally wipe and
  // reinstall so the mods folder always has a fresh, correct copy.
  for (const f of fs.readdirSync(modsDir)) {
    if (f.startsWith('leaf-titlescreen-') || f.startsWith('leafui-')) {
      fs.unlinkSync(path.join(modsDir, f));
      log('Removed old Leaf mod: ' + f);
    }
  }

  // Always build from source — the mod source (mod/) is the authoritative version.
  // The pre-built bundled JAR has been removed; building from source ensures the
  // correct mappings and latest TitleScreenMixin are always used.
  log(`Building Leaf mod from source for MC ${mcVersion}…`);
  send('Building Leaf mod for MC ' + mcVersion + '…', 15);
  const builtJar = await buildModFromSource(mcVersion, log);
  fs.copyFileSync(builtJar, destJar);
  log(`Core Client mod installed (built from source): ${destJar}`);
  send('Installing Fabric API…', 40);

  // ── 2. ALWAYS install Fabric API — it is a hard runtime dependency for
  //       virtually every Fabric mod (Noxesium, Ok Zoomer, Iris, etc. all
  //       require it). Without it the game crashes immediately with
  //       "net.fabricmc.loader.impl.FormattedException: Some of your mods
  //       are incompatible" before the title screen even loads.
  await installManagedMod('fabric-api', mcVersion, modsDir, log, true /* required */);
  send('Fabric API ready!', 50);

  // ── 3. Build the set of user-enabled slugs ────────────────────────────────
  const enabledSlugs = new Set(
    (enabledMods || [])
      .map(id => MOD_SLUGS[id])
      .filter(slug => slug != null)
  );

  // ── 4. Remove JARs for mods that are now DISABLED ────────────────────────
  // We tag every managed file with the lc-mod-<slug>- prefix so we can
  // identify and remove stale files safely without touching unrelated JARs.
  const allSlugs = new Set(Object.values(MOD_SLUGS).filter(Boolean));
  for (const f of fs.readdirSync(modsDir)) {
    if (f.startsWith('leaf-titlescreen-')) continue; // never remove our own jar
    if (f.startsWith('lc-mod-fabric-api-'))  continue; // never remove Fabric API
    for (const slug of allSlugs) {
      if (f.startsWith(`lc-mod-${slug}-`) && !enabledSlugs.has(slug)) {
        fs.unlinkSync(path.join(modsDir, f));
        log(`Removed disabled mod: ${f}`);
      }
    }
  }

  // ── 5. Download / verify each enabled mod ────────────────────────────────
  let modIdx = 0;
  const totalMods = enabledSlugs.size;

  for (const slug of enabledSlugs) {
    modIdx++;
    const pct = Math.round(50 + (modIdx / Math.max(totalMods, 1)) * 25);
    send(`Downloading mod ${modIdx}/${totalMods}: ${slug}…`, pct);
    await installManagedMod(slug, mcVersion, modsDir, log, false);
  }

  send('All mods ready!', 75);
  return destJar;
}

/**
 * Download (or verify already-present) a single Modrinth mod JAR.
 * Files are stored as  lc-mod-<slug>-<mcVersion>-<modVersion>.jar
 * so stale versions from other MC releases are detected and removed.
 *
 * @param {string}  slug       Modrinth project slug
 * @param {string}  mcVersion  e.g. "1.21.4"
 * @param {string}  modsDir    Absolute path to /mods
 * @param {function} log
 * @param {boolean} required   If true, throw on failure instead of just logging
 */
async function installManagedMod(slug, mcVersion, modsDir, log, required = false) {
  try {
    // Remove any copy for a different MC version (stale from a version switch)
    for (const f of fs.readdirSync(modsDir)) {
      if (f.startsWith(`lc-mod-${slug}-`) && !f.startsWith(`lc-mod-${slug}-${mcVersion}-`)) {
        fs.unlinkSync(path.join(modsDir, f));
        log(`Removed stale ${slug} (wrong MC version): ${f}`);
      }
    }

    // Already have the right version for this MC release — nothing to do
    const existing = fs.readdirSync(modsDir).find(f => f.startsWith(`lc-mod-${slug}-${mcVersion}-`));
    if (existing) {
      log(`  ✓ Already installed: ${existing}`);
      return;
    }

    // Query Modrinth for the latest release compatible with this MC + Fabric
    const versionsUrl =
      `https://api.modrinth.com/v2/project/${slug}/version` +
      `?game_versions=["${mcVersion}"]&loaders=["fabric"]`;

    log(`  Fetching Modrinth releases for ${slug} (MC ${mcVersion})…`);
    let versions;
    try {
      versions = await httpsGetJSON(versionsUrl);
    } catch (e) {
      const msg = `Could not reach Modrinth for ${slug}: ${e.message}`;
      if (required) throw new Error(msg);
      log(`  WARN: ${msg}`);
      return;
    }

    if (!Array.isArray(versions) || versions.length === 0) {
      const msg = `No Fabric release found for ${slug} on MC ${mcVersion}.`;
      if (required) throw new Error(msg + ' This is a required dependency — launch cannot continue.');
      log(`  WARN: ${msg} Skipping.`);
      return;
    }

    // Prefer a stable release; fall back to beta/alpha if that's all there is
    const preferred = versions.find(v => v.version_type === 'release') || versions[0];
    const file = preferred.files.find(f => f.primary) || preferred.files[0];
    if (!file) {
      const msg = `Modrinth returned no downloadable file for ${slug}.`;
      if (required) throw new Error(msg);
      log(`  WARN: ${msg}`);
      return;
    }

    const managedName = `lc-mod-${slug}-${mcVersion}-${preferred.version_number}.jar`;
    const destPath    = path.join(modsDir, managedName);

    log(`  Downloading ${slug} v${preferred.version_number} (${(file.size / 1024 / 1024).toFixed(1)} MB)…`);
    const buf = await httpsGet(file.url);
    fs.writeFileSync(destPath, buf);
    log(`  ✓ Installed: ${managedName}`);

  } catch (err) {
    if (required) throw err;
    log(`  ERROR installing ${slug}: ${err.message}`);
  }
}


async function installFabric(mcVersion, gameDir, log, send) {
  const mappings = VERSION_MAP[mcVersion];
  if (!mappings) {
    log(`Fabric not available for ${mcVersion}`);
    return false;
  }

  send('Checking Fabric loader...', 22);

  const fabricVersionId = `fabric-loader-${mappings.loader}-${mcVersion}`;
  const versionsDir = path.join(gameDir, 'versions');
  const profileDir  = path.join(versionsDir, fabricVersionId);
  const profileJsonPath = path.join(profileDir, `${fabricVersionId}.json`);

  // ── FIX: patch the profile in-place rather than re-downloading every time ──
  // If the profile already exists we still rewrite the assetIndex fields so
  // they point at the correct vanilla index (Fabric sets them to its own IDs).
  if (fs.existsSync(profileJsonPath)) {
    try {
      const existing = JSON.parse(fs.readFileSync(profileJsonPath, 'utf8'));
      // Only rewrite if the assetIndex id is wrong (fabric-loader-… instead of plain MC version)
      if (existing.assetIndex && existing.assetIndex.id !== mcVersion) {
        log('Patching assetIndex in cached Fabric profile…');
        await patchAndWriteProfile(existing, mcVersion, profileJsonPath, log);
      } else {
        log(`Fabric profile already up to date: ${fabricVersionId}`);
      }
      return fabricVersionId;
    } catch (e) {
      log('Could not read cached profile, re-fetching: ' + e.message);
    }
  }

  log(`Installing Fabric ${mappings.loader} for Minecraft ${mcVersion}...`);
  send('Installing Fabric loader...', 24);

  const profileUrl = `https://meta.fabricmc.net/v2/versions/loader/${mcVersion}/${mappings.loader}/profile/json`;
  log('Fetching Fabric profile from:', profileUrl);
  let profile;
  try {
    profile = await httpsGetJSON(profileUrl);
  } catch (e) {
    log('Failed to fetch Fabric profile:', e.message);
    return false;
  }

  fs.mkdirSync(profileDir, { recursive: true });
  await patchAndWriteProfile(profile, mcVersion, profileJsonPath, log);
  log(`Fabric profile written: ${fabricVersionId}`);

  return fabricVersionId;
}

/**
 * Patch a Fabric profile's assetIndex to use the correct vanilla MC values,
 * fetching the real sha1 from the Mojang version manifest.
 *
 * FIX for bug #3: previously we reconstructed the URL using the Fabric sha1
 * which doesn't match the vanilla asset index — causing 404s on asset download.
 */
async function patchAndWriteProfile(profile, mcVersion, destPath, log) {
  // Fetch the real vanilla asset index sha1 from the Mojang version manifest
  let vanillaAssetIndex = null;
  try {
    const manifest = await httpsGetJSON('https://launchermeta.mojang.com/mc/game/version_manifest.json');
    const entry = manifest.versions.find(v => v.id === mcVersion);
    if (entry) {
      const versionData = await httpsGetJSON(entry.url);
      vanillaAssetIndex = versionData.assetIndex; // { id, url, sha1, size, totalSize }
      log(`Resolved vanilla assetIndex: id=${vanillaAssetIndex.id} sha1=${vanillaAssetIndex.sha1}`);
    }
  } catch (e) {
    log('WARN: Could not resolve vanilla assetIndex from Mojang manifest: ' + e.message);
  }

  if (vanillaAssetIndex) {
    profile.assetIndex = vanillaAssetIndex;
  } else if (profile.assetIndex) {
    // Fallback: at minimum correct the id so MCLC doesn't look for the wrong file
    profile.assetIndex.id = mcVersion;
    // Leave URL/sha1 as-is (MCLC override in launchOpts will handle it)
  } else {
    profile.assetIndex = { id: mcVersion, totalSize: 0, url: '', sha1: '', size: 0 };
  }

  if (!profile.jar) {
    profile.jar = mcVersion;
  }

  fs.writeFileSync(destPath, JSON.stringify(profile, null, 2));
}


module.exports = { buildMod, installFabric, VERSION_MAP, MOD_SLUGS };
