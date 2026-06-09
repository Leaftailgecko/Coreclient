const { app, BrowserWindow, ipcMain, dialog } = require('electron');
const path = require('path');
const fs   = require('fs');
const os   = require('os');
const { buildMod, installFabric } = require('./modBuilder');

// ── AUTO-UPDATER (electron-updater via GitHub Releases) ──────────────────────
// Only runs in packaged builds — not during `npm start` dev mode.
let autoUpdater;
if (app.isPackaged) {
  try {
    autoUpdater = require('electron-updater').autoUpdater;
    autoUpdater.autoDownload         = true;   // download silently in background
    autoUpdater.autoInstallOnAppQuit = true;   // install when user quits

    autoUpdater.on('update-available', info => {
      mainWindow && mainWindow.webContents.send('update-status', {
        type: 'available', version: info.version,
      });
    });
    autoUpdater.on('update-downloaded', info => {
      mainWindow && mainWindow.webContents.send('update-status', {
        type: 'ready', version: info.version,
      });
    });
    autoUpdater.on('error', err => {
      console.log('[Updater] error:', err.message);
    });
  } catch (e) {
    console.log('[Updater] electron-updater not available:', e.message);
  }
}

ipcMain.handle('check-for-updates', () => {
  if (autoUpdater) autoUpdater.checkForUpdates();
});
ipcMain.handle('install-update', () => {
  if (autoUpdater) autoUpdater.quitAndInstall(false, true);
});

let mainWindow;

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1100,
    height: 700,
    minWidth: 900,
    minHeight: 600,
    frame: false,
    transparent: false,
    backgroundColor: '#000000',
    webPreferences: {
      nodeIntegration: true,
      contextIsolation: false,
    },
    icon: path.join(__dirname, '../../assets/icon.png'),
    titleBarStyle: 'hidden',
  });

  mainWindow.loadFile(path.join(__dirname, '../renderer/index.html'));

  mainWindow.on('closed', () => {
    mainWindow = null;
  });
}

app.whenReady().then(createWindow);

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});

app.on('activate', () => {
  if (mainWindow === null) createWindow();
});

// --- IPC Handlers ---

// Window controls
ipcMain.on('window-minimize', () => mainWindow.minimize());
ipcMain.on('window-maximize', () => {
  if (mainWindow.isMaximized()) mainWindow.unmaximize();
  else mainWindow.maximize();
});
ipcMain.on('window-close', () => mainWindow.close());

// System info
ipcMain.handle('get-system-info', () => ({
  platform: os.platform(),
  arch: os.arch(),
  totalRam: Math.round(os.totalmem() / 1024 / 1024 / 1024),
  freeRam: Math.round(os.freemem() / 1024 / 1024 / 1024),
  cpus: os.cpus().length,
  cpuModel: os.cpus()[0]?.model || 'Unknown',
}));

// ── GAME LAUNCH ──────────────────────────────────────────
const { Client, Authenticator } = require('minecraft-launcher-core');

// Auth state stored here after a successful login
let currentAuth = null;

ipcMain.handle('launch-game', async (event, config) => {
  const send = (step, pct) =>
    mainWindow && mainWindow.webContents.send('launch-progress', { step, pct });
  const log = (...args) => {
    console.log('[Core Launch]', ...args);
    mainWindow && mainWindow.webContents.send('launch-log', args.join(' '));
  };

  try {
    send('Preparing launch options…', 5);
    log('Launch config:', JSON.stringify(config));

    // Build auth options depending on login type
    let auth;
    if (currentAuth && currentAuth.accessToken) {
      auth = {
        access_token:    currentAuth.accessToken,
        client_token:    currentAuth.uuid,
        uuid:            currentAuth.uuid,
        name:            currentAuth.username,
        user_properties: '{}',
      };
      log('Using Microsoft auth for:', currentAuth.username);
    } else if (currentAuth && currentAuth.offline) {
      // FIX #7: null-check the result of getAuth and surface a helpful error
      auth = Authenticator.getAuth(currentAuth.username);
      if (!auth) {
        throw new Error(
          `Offline auth failed for username "${currentAuth.username}". ` +
          'Username may contain invalid characters. Please choose a simpler name.'
        );
      }
      log('Using offline auth for:', currentAuth.username);
    } else {
      throw new Error('Please log in before launching.');
    }

    send('Setting up game directory…', 15);

    const ram            = config.ram || 2;
    const fps            = config.fps || 0;
    const renderDistance = config.renderDistance || 12;
    const vsync          = config.vsync !== undefined ? config.vsync : false;
    const closeOnLaunch  = config.closeOnLaunch !== undefined ? config.closeOnLaunch : true;
    const gameDir = path.join(app.getPath('appData'), '.core-client');
    log('Game directory:', gameDir);
    log('RAM:', ram + 'G');
    log('FPS cap:', fps === 0 ? 'unlimited' : fps);
    log('Render distance:', renderDistance + ' chunks');
    log('VSync:', vsync);
    log('Version:', config.version);

    const launcher = new Client();

    launcher.on('debug', msg => log('DEBUG:', msg));
    launcher.on('data',  msg => log('DATA:', msg));
    launcher.on('progress', ({ type, task, total }) => {
      const labels = {
        assets:  'Downloading assets…',
        natives: 'Extracting natives…',
        classes: 'Downloading libraries…',
      };
      const label = labels[type] || `Preparing ${type}…`;
      const pct = total > 0 ? Math.round(20 + (task / total) * 60) : 50;
      send(label, pct);
      log(`Progress [${type}]: ${task}/${total}`);
    });

    // ── JAVA PATH DETECTION ────────────────────────────────────
    function findJava() {
      // 1. JAVA_HOME env var
      if (process.env.JAVA_HOME) {
        const j = path.join(process.env.JAVA_HOME, 'bin', process.platform === 'win32' ? 'java.exe' : 'java');
        if (fs.existsSync(j)) { log('Java found via JAVA_HOME:', j); return j; }
      }
      // 2. Common Windows install paths (Adoptium / Oracle / Mojang bundled)
      if (process.platform === 'win32') {
        const roots = [
          'C:\\Program Files\\Eclipse Adoptium',
          'C:\\Program Files\\Java',
          'C:\\Program Files\\Microsoft',
          path.join(process.env.APPDATA || '', 'Minecraft', 'runtime'),
          path.join(process.env.LOCALAPPDATA || '', 'Packages\\Microsoft.4297127D64EC6_8wekyb3d8bbwe\\LocalCache\\Local\\runtime'),
        ];
        for (const root of roots) {
          if (!fs.existsSync(root)) continue;
          for (const sub of fs.readdirSync(root)) {
            const jexe  = path.join(root, sub, 'bin', 'java.exe');
            const jexe2 = path.join(root, sub, 'jre', 'bin', 'java.exe');
            if (fs.existsSync(jexe))  { log('Java found at:', jexe);  return jexe;  }
            if (fs.existsSync(jexe2)) { log('Java found at:', jexe2); return jexe2; }
          }
        }
        // 3. Mojang's bundled JRE inside .minecraft
        const mojangRt = path.join(app.getPath('appData'), '.minecraft', 'runtime');
        if (fs.existsSync(mojangRt)) {
          for (const jreDir of ['java-runtime-delta', 'java-runtime-gamma', 'java-runtime-beta', 'java-runtime-alpha']) {
            const jexe = path.join(mojangRt, jreDir, 'windows-x64', jreDir, 'bin', 'java.exe');
            if (fs.existsSync(jexe)) { log('Java found (Mojang runtime):', jexe); return jexe; }
          }
        }
      }
      log('Java not found in known paths — letting MCLC auto-detect');
      return undefined;
    }
    const javaPath = (config.javaPath && config.javaPath.trim()) ? config.javaPath.trim() : findJava();

    // ── FABRIC + MOD AUTO-INSTALL ─────────────────────────────
    send('Checking Fabric loader…', 20);
    let launchVersion = config.version;
    let isFabric = false;
    try {
      const fabricId = await installFabric(config.version, gameDir, log, send);
      if (fabricId) {
        launchVersion = fabricId;
        isFabric = true;
        log('Launching with Fabric profile:', fabricId);

        // FIX #2: pass config.mods (the user's enabled mod list) to buildMod
        // Previously this arg was missing so NO mods were ever installed.
        send('Installing mods…', 35);
        await buildMod(config.version, gameDir, config.mods || [], log, send);
      }
    } catch (fabErr) {
      log('Fabric/mod setup ERROR:', fabErr.message);
      log(fabErr.stack || '');
      throw new Error('Mod build failed: ' + fabErr.message);
    }

    send('Checking game files…', 78);

    // MCLC version config:
    // - For Fabric: number = base MC version, type = 'fabric', custom = full fabric version id
    // - For vanilla: number = MC version, type = 'release'
    const launchOpts = {
      authorization: auth,
      root: gameDir,
      version: isFabric ? {
        number: config.version,
        type:   'fabric',
        custom: launchVersion,
      } : {
        number: launchVersion,
        type:   'release',
      },
      memory: {
        max: `${ram}G`,
        min: `${Math.max(1, Math.floor(ram / 2))}G`,
      },
      javaPath: javaPath,
      detach: true,
      // Force the correct asset index — overrides whatever is in the profile JSON
      // This prevents the immediate crash caused by Fabric setting assetIndex to its own version ID
      overrides: {
        assetIndex: config.version,
        gameDirectory: gameDir,
      },
    };


    // ── AUTO-INSTALL LEAF CLIENT PANORAMA RESOURCE PACK ──────
    send('Installing Core Client resource pack…', 80);
    try {
      const packSrc = path.join(__dirname, '../../assets/CoreClient-Panorama.zip');
      if (!fs.existsSync(packSrc)) {
        log('WARN: Resource pack not found at', packSrc);
      } else {
        const dirsToInstall = [gameDir];
        const defaultMC = path.join(app.getPath('appData'), '.minecraft');
        if (fs.existsSync(defaultMC)) dirsToInstall.push(defaultMC);

        for (const dir of dirsToInstall) {
          const packsDir = path.join(dir, 'resourcepacks');
          fs.mkdirSync(packsDir, { recursive: true });
          fs.copyFileSync(packSrc, path.join(packsDir, 'CoreClient-Panorama.zip'));
          log('Pack installed to:', packsDir);

          const optionsPath = path.join(dir, 'options.txt');
          let opts = fs.existsSync(optionsPath) ? fs.readFileSync(optionsPath, 'utf8') : '';
          const PACK_ID = 'CoreClient-Panorama.zip';

          // FIX #8: robust line-by-line options.txt update that handles any
          // whitespace/newline variation and avoids the fragile single-regex approach.
          opts = updateOptionsLine(opts, 'resourcePacks', arr => {
            if (arr.includes(PACK_ID)) return arr;
            return [PACK_ID, ...arr];
          });

          opts = updateOptionsLine(opts, 'incompatibleResourcePacks', arr => {
            if (arr.includes(PACK_ID)) return arr;
            return [PACK_ID, ...arr];
          });

          fs.writeFileSync(optionsPath, opts);
          log('options.txt updated at:', optionsPath);
        }
      }
    } catch (packErr) {
      log('Resource pack install warning:', packErr.message);
      // Non-fatal — continue launching
    }


    // ── WRITE MINECRAFT OPTIONS ───────────────────────────────
    // Write user's settings (FPS, render distance, vsync) to options.txt
    // so Minecraft picks them up on launch.
    send('Applying settings…', 82);
    try {
      const dirsForOptions = [gameDir];
      for (const dir of dirsForOptions) {
        fs.mkdirSync(dir, { recursive: true });
        const optionsPath = path.join(dir, 'options.txt');
        let opts = fs.existsSync(optionsPath) ? fs.readFileSync(optionsPath, 'utf8') : '';

        // FPS limit: 0 = unlimited = 260 in MC's internal scale
        const mcFps = fps === 0 ? 260 : fps;
        opts = updateOptionsLine(opts, 'maxFps',            () => String(mcFps));
        opts = updateOptionsLine(opts, 'renderDistance',    () => String(renderDistance));
        opts = updateOptionsLine(opts, 'enableVsync',       () => String(vsync));
        opts = updateOptionsLine(opts, 'entityDistanceScaling', () => '1.0');

        fs.writeFileSync(optionsPath, opts);
        log('Options written to:', optionsPath);
      }
    } catch (optErr) {
      log('Options write warning:', optErr.message);
    }

    log('Calling launcher.launch()…');
    send('Starting Minecraft…', 85);

    // launcher.launch() returns a promise that resolves with the child process
    // once the JVM has been spawned (not when the game closes).
    const proc = await launcher.launch(launchOpts);

    if (!proc) {
      throw new Error('launcher.launch() returned null — Java may not be installed or the version download failed.');
    }

    log('Minecraft process spawned, PID:', proc.pid);

    // Pipe stdout/stderr to our log channel so errors are visible
    proc.stdout && proc.stdout.on('data', d => log('MC stdout:', d.toString().trim()));
    proc.stderr && proc.stderr.on('data', d => log('MC stderr:', d.toString().trim()));

    proc.on('close', code => log('Minecraft exited with code:', code));
    proc.on('error', err => {
      log('Process error:', err.message);
      mainWindow && mainWindow.webContents.send('launch-progress', {
        step: 'Minecraft crashed: ' + err.message, pct: 0,
      });
    });

    send('Launched!', 100);

    // Close or minimise the launcher once the game is running
    if (closeOnLaunch && mainWindow) {
      setTimeout(() => mainWindow && mainWindow.minimize(), 2000);
    }
    return { success: true, message: `Minecraft ${config.version} launched! (PID ${proc.pid})` };

  } catch (err) {
    log('LAUNCH ERROR:', err.message, err.stack || '');
    return { success: false, message: 'Launch error: ' + err.message };
  }
});

/**
 * Parse a Minecraft options.txt line and update its value.
 * Handles both scalar values (maxFps:120) and array values (resourcePacks:[...]).
 * The transform receives the current value as a string (or array) and returns the new one.
 */
function updateOptionsLine(opts, key, transform) {
  const lines = opts.split('\n');
  let found = false;

  const updated = lines.map(line => {
    const trimmed = line.trim();
    if (!trimmed.startsWith(key + ':')) return line;
    found = true;

    const rawValue = trimmed.slice(key.length + 1).trim();

    // Array value?
    if (rawValue.startsWith('[')) {
      let arr = [];
      try { arr = JSON.parse(rawValue); } catch {
        try {
          const inner = rawValue.replace(/^\[|\]$/g, '');
          arr = inner ? inner.split(',').map(s => s.trim().replace(/^"|"$/g, '')) : [];
        } catch { arr = []; }
      }
      const result = transform(arr);
      return `${key}:${Array.isArray(result) ? JSON.stringify(result) : result}`;
    }

    // Scalar value
    const result = transform(rawValue);
    return `${key}:${Array.isArray(result) ? JSON.stringify(result) : result}`;
  });

  if (!found) {
    const result = transform('');
    updated.push(`${key}:${Array.isArray(result) ? JSON.stringify(result) : result}`);
  }

  return updated.join('\n');
}


// ── MICROSOFT / MINECRAFT AUTH ────────────────────────────
// Uses the official Minecraft Launcher's client ID — no Azure registration needed.
// Flow: Microsoft OAuth → Xbox Live → XSTS → Minecraft token → profile

const https = require('https');

// Official Minecraft launcher credentials (publicly documented)
const MC_CLIENT_ID = '00000000402B5328';
const MC_REDIRECT  = 'https://login.live.com/oauth20_desktop.srf';
// Special scope + extra params that bypass the consent screen
const MC_SCOPE     = 'service::user.auth.xboxlive.com::MBI_SSL';
const MC_AUTH_URL  =
  `https://login.live.com/oauth20_authorize.srf` +
  `?client_id=${MC_CLIENT_ID}` +
  `&response_type=code` +
  `&redirect_uri=${encodeURIComponent(MC_REDIRECT)}` +
  `&scope=${encodeURIComponent(MC_SCOPE)}` +
  `&lw=1&fl=dob,easi2&xsup=1&nopa=2`;   // skip consent page

let authWindow = null;

// Simple HTTPS POST/GET helper (no external deps needed)
function httpsRequest(url, { method = 'GET', headers = {}, body } = {}) {
  return new Promise((resolve, reject) => {
    const u = new URL(url);
    const opts = {
      hostname: u.hostname,
      path: u.pathname + u.search,
      method,
      headers: { ...headers, ...(body ? { 'Content-Length': Buffer.byteLength(body) } : {}) },
    };
    const req = https.request(opts, res => {
      let data = '';
      res.on('data', chunk => { data += chunk; });
      res.on('end', () => {
        try { resolve({ status: res.statusCode, body: JSON.parse(data) }); }
        catch { resolve({ status: res.statusCode, body: data }); }
      });
    });
    req.on('error', reject);
    if (body) req.write(body);
    req.end();
  });
}

async function exchangeMicrosoftCode(authCode) {
  // Step 1 — Microsoft auth code → access token
  const tokenBody =
    `client_id=${MC_CLIENT_ID}` +
    `&code=${encodeURIComponent(authCode)}` +
    `&grant_type=authorization_code` +
    `&redirect_uri=${encodeURIComponent(MC_REDIRECT)}` +
    `&scope=${encodeURIComponent(MC_SCOPE)}`;

  const msToken = await httpsRequest('https://login.live.com/oauth20_token.srf', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: tokenBody,
  });
  if (!msToken.body.access_token) throw new Error('Microsoft token exchange failed');
  const msAccessToken = msToken.body.access_token;

  // Step 2 — Microsoft token → Xbox Live token
  const xblBody = JSON.stringify({
    Properties: { AuthMethod: 'RPS', SiteName: 'user.auth.xboxlive.com', RpsTicket: msAccessToken },
    RelyingParty: 'http://auth.xboxlive.com',
    TokenType: 'JWT',
  });
  const xbl = await httpsRequest('https://user.auth.xboxlive.com/user/authenticate', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: xblBody,
  });
  if (!xbl.body.Token) throw new Error('Xbox Live authentication failed');
  const xblToken = xbl.body.Token;
  const userHash = xbl.body.DisplayClaims.xui[0].uhs;

  // Step 3 — Xbox Live token → XSTS token
  const xstsBody = JSON.stringify({
    Properties: { SandboxId: 'RETAIL', UserTokens: [xblToken] },
    RelyingParty: 'rp://api.minecraftservices.com/',
    TokenType: 'JWT',
  });
  const xsts = await httpsRequest('https://xsts.auth.xboxlive.com/xsts/authorize', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: xstsBody,
  });
  if (!xsts.body.Token) {
    const err = xsts.body.XErr;
    if (err === 2148916233) throw new Error('This Microsoft account has no Xbox profile. Visit xbox.com to create one.');
    if (err === 2148916238) throw new Error('Child accounts must be added to a Family before signing in.');
    throw new Error(`XSTS error: ${err}`);
  }
  const xstsToken = xsts.body.Token;

  // Step 4 — XSTS → Minecraft access token
  const mcBody = JSON.stringify({ identityToken: `XBL3.0 x=${userHash};${xstsToken}` });
  const mc = await httpsRequest('https://api.minecraftservices.com/authentication/login_with_xbox', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: mcBody,
  });
  if (!mc.body.access_token) throw new Error('Minecraft authentication failed');
  const mcAccessToken = mc.body.access_token;

  // Step 5 — Fetch Minecraft profile (username + UUID)
  const profile = await httpsRequest('https://api.minecraftservices.com/minecraft/profile', {
    headers: { Authorization: `Bearer ${mcAccessToken}` },
  });
  if (!profile.body.name) {
    throw new Error("No Minecraft profile found. Make sure this account owns Minecraft Java Edition and has launched it at least once.");
  }

  return { success: true, username: profile.body.name, uuid: profile.body.id, accessToken: mcAccessToken };
}

// Open a frameless child window that sits centred over the main window.
// This avoids the modal/parent bugs in some Electron versions while keeping
// the login experience fully inside the launcher (no system browser).
ipcMain.handle('microsoft-login', () => {
  return new Promise((resolve) => {
    const [x, y, w, h] = (() => {
      const b = mainWindow.getBounds();
      const aw = 480, ah = 620;
      return [Math.round(b.x + (b.width - aw) / 2), Math.round(b.y + (b.height - ah) / 2), aw, ah];
    })();

    authWindow = new BrowserWindow({
      x, y,
      width: w,
      height: h,
      minWidth: w,
      minHeight: h,
      resizable: false,
      frame: true,                 // keep native title bar so user can close it
      title: 'Sign in with Microsoft — Core Client',
      show: false,                 // reveal only once the page is ready
      alwaysOnTop: true,           // stay above the launcher
      webPreferences: {
        nodeIntegration: false,
        contextIsolation: true,
        // allow the Microsoft login page to run normally
        webSecurity: true,
      },
    });

    authWindow.once('ready-to-show', () => authWindow && authWindow.show());
    authWindow.setMenuBarVisibility(false);
    authWindow.loadURL(MC_AUTH_URL);

    let resolved = false;

    // Catch the redirect that carries the auth code
    const handleRedirect = async (_e, url) => {
      if (resolved) return;
      if (!url.startsWith(MC_REDIRECT)) return;
      resolved = true;

      const params = new URL(url).searchParams;
      const code  = params.get('code');
      const error = params.get('error_description') || params.get('error');

      if (authWindow) { authWindow.destroy(); authWindow = null; }

      if (!code) {
        resolve({ success: false, error: error || 'Sign-in cancelled.' });
        return;
      }

      try {
        const result = await exchangeMicrosoftCode(code);
        if (result.success) {
          currentAuth = { accessToken: result.accessToken, uuid: result.uuid, username: result.username };
        }
        resolve(result);
      } catch (err) {
        resolve({ success: false, error: err.message });
      }
    };

    authWindow.webContents.on('will-redirect',        handleRedirect);
    authWindow.webContents.on('will-navigate',         handleRedirect);
    authWindow.webContents.on('did-navigate',          (_e, url) => handleRedirect(_e, url));
    authWindow.webContents.on('did-navigate-in-page',  (_e, url) => handleRedirect(_e, url));

    authWindow.on('closed', () => {
      authWindow = null;
      if (!resolved) {
        resolved = true;
        resolve({ success: false, error: 'Sign-in window was closed.' });
      }
    });
  });
});

ipcMain.handle('cancel-microsoft-login', () => {
  if (authWindow) { authWindow.destroy(); authWindow = null; }
});

// Called by renderer when user picks offline/demo mode
ipcMain.handle('set-offline-auth', (_event, { username }) => {
  currentAuth = { offline: true, username };
  return { success: true };
});

// ── FEATURED SERVER ───────────────────────────────────────
// Writes the server into Minecraft's servers.dat (NBT format) so it
// appears in the Multiplayer list immediately on first launch.
ipcMain.handle('add-featured-server', async (_event, { ip, name }) => {
  try {
    const gameDir = path.join(app.getPath('appData'), '.core-client');
    const serversPath = path.join(gameDir, 'servers.dat');

    // Read existing servers if the file exists
    let existingServers = [];
    if (fs.existsSync(serversPath)) {
      try {
        const zlib = require('zlib');
        const raw = zlib.gunzipSync(fs.readFileSync(serversPath));
        // Find all 'ip' tag values by scanning for the pattern
        let pos = 0;
        while (pos < raw.length - 4) {
          // TAG_String (8) followed by 2-byte key length "ip" (0x00 0x02 0x69 0x70)
          if (raw[pos] === 8 && raw[pos+1] === 0 && raw[pos+2] === 2 &&
              raw[pos+3] === 0x69 && raw[pos+4] === 0x70) {
            pos += 5;
            const valLen = raw.readUInt16BE(pos); pos += 2;
            const existingIp = raw.slice(pos, pos + valLen).toString('utf8');
            if (existingIp === ip) {
              return { success: true, message: 'Server already in list.' };
            }
            existingServers.push({ ip: existingIp, name: existingIp });
          }
          pos++;
        }
      } catch (_) { /* corrupt file — just overwrite */ }
    }

    // Prepend our server so it appears first
    const serverList = [{ ip, name }, ...existingServers];

    // FIX #1: was calling the inner writeNBT (dead code) then falling through to
    // the outer buildNBT. Now there is only one function — buildNBT — defined
    // once below and called correctly here.
    const nbtData = buildNBT(serverList);

    // Ensure game dir exists
    fs.mkdirSync(gameDir, { recursive: true });

    const zlib = require('zlib');
    fs.writeFileSync(serversPath, zlib.gzipSync(nbtData));

    return { success: true, message: 'Server added to multiplayer list.' };
  } catch (err) {
    return { success: false, message: err.message };
  }
});

// Single canonical NBT builder — FIX #1: removed the duplicate inner writeNBT
// that was defined inside add-featured-server but never called (buildNBT was
// called instead, defeating the duplicate-check logic).
function buildNBT(serverList) {
  const encStr = s => {
    const b = Buffer.from(s, 'utf8');
    const h = Buffer.alloc(2); h.writeUInt16BE(b.length);
    return Buffer.concat([h, b]);
  };
  const buildServerCompound = ({ ip, name }) => {
    const ipTag   = Buffer.concat([Buffer.from([8]), encStr('ip'),   encStr(ip)]);
    const nameTag = Buffer.concat([Buffer.from([8]), encStr('name'), encStr(name)]);
    const texTag  = Buffer.concat([Buffer.from([1]), encStr('acceptTextures'), Buffer.from([1])]);
    return Buffer.concat([ipTag, nameTag, texTag, Buffer.from([0])]);
  };
  const items = serverList.map(buildServerCompound);
  const listPayload = Buffer.allocUnsafe(5);
  listPayload.writeUInt8(10, 0);
  listPayload.writeInt32BE(items.length, 1);
  const listTag = Buffer.concat([
    Buffer.from([9]),
    encStr('servers'),
    listPayload,
    ...items,
  ]);
  return Buffer.concat([Buffer.from([10, 0, 0]), listTag, Buffer.from([0])]);
}
