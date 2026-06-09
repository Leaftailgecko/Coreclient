// ══════════════════════════════════
//   CORE CLIENT — app.js
// ══════════════════════════════════

const { ipcRenderer } = require('electron');

// ── MOD DATA ──────────────────────────────────────────────
const MODS = {
  performance: [
    {
      id: 'sodium',
      name: 'Sodium',
      desc: 'Major rendering engine that maximizes game FPS via optimized chunk rendering.',
      tag: 'Rendering Engine',
      enabled: true,
    },
    {
      id: 'optifine',
      name: 'OptiFine',
      desc: 'Classic performance mod with HD textures and advanced graphics control.',
      tag: 'Rendering Engine',
      enabled: false,
    },
    {
      id: 'iris',
      name: 'Iris Shaders',
      desc: 'Built-in shader support for modern Minecraft versions. Works alongside Sodium.',
      tag: 'Shader Engine',
      enabled: true,
    },
    {
      id: 'phosphor',
      name: 'Phosphor',
      desc: 'Lighting engine optimization to prevent world-loading lag and stutter.',
      tag: 'Lighting',
      enabled: true,
    },
    {
      id: 'starlight',
      name: 'Starlight',
      desc: 'Full rewrite of the lighting engine for dramatically faster world loading.',
      tag: 'Lighting',
      enabled: false,
    },
    {
      id: 'ferritecore',
      name: 'FerriteCore',
      desc: 'Reduces memory usage of Minecraft by optimizing data structures in RAM.',
      tag: 'RAM Optimizer',
      enabled: true,
    },
    {
      id: 'noxesium',
      name: 'Noxesium',
      desc: 'Network and server-side optimizations for smoother multiplayer performance.',
      tag: 'Network',
      enabled: true,
    },
    {
      id: 'lithium',
      name: 'Lithium',
      desc: 'Optimizes physics, chunk loading, and entity AI ticking to smooth out micro-stutters.',
      tag: 'Optimization',
      enabled: true,
    },
    {
      id: 'entity-culling',
      name: 'Entity Culling',
      desc: 'Stops rendering tiles and players blocked behind solid walls, freeing CPU/GPU processing power.',
      tag: 'Rendering',
      enabled: true,
    },
  ],

  hud: [
    {
      id: 'fps-counter',
      name: 'FPS Counter',
      desc: 'Displays your current frames-per-second live on screen.',
      tag: 'HUD',
      enabled: true,
    },
    {
      id: 'cps-counter',
      name: 'CPS Counter',
      desc: 'Tracks left and right click-per-second in real time.',
      tag: 'HUD',
      enabled: true,
    },
    {
      id: 'armor-status',
      name: 'Armor Status',
      desc: 'Monitors all equipped item durability without opening your inventory.',
      tag: 'HUD',
      enabled: true,
    },
    {
      id: 'keystrokes',
      name: 'Keystrokes',
      desc: 'Shows WASD and mouse buttons on screen to visualize movement inputs.',
      tag: 'HUD',
      enabled: false,
    },
    {
      id: 'coordinates',
      name: 'Coordinates HUD',
      desc: 'Provides a highly visible compass and XYZ location tracker.',
      tag: 'Navigation',
      enabled: true,
    },
    {
      id: 'direction',
      name: 'Direction HUD',
      desc: 'Displays cardinal direction and facing angle at all times.',
      tag: 'Navigation',
      enabled: false,
    },
    {
      id: 'potion-effects',
      name: 'Potion Effects',
      desc: 'Tracks all active status effects with exact remaining countdown times.',
      tag: 'HUD',
      enabled: true,
    },
  ],

  combat: [
    {
      id: 'pvp-essentials-refined',
      name: 'PvP Essentials Refined',
      desc: 'Groups essential HUD layouts like armor durability trackers and active status effects with zero configuration bloat.',
      tag: 'PvP Bundle',
      enabled: true,
    },
    {
      id: 'crosshair-addon',
      name: 'Crosshair Addon',
      desc: 'Dynamically scale and color-code your crosshair based on whether an entity is within your hitting range.',
      tag: 'Crosshair',
      enabled: true,
    },
    {
      id: 'small-shield',
      name: 'Small Shield / Totem Pop',
      desc: 'Lowers shield and totem visual positioning in your off-hand to prevent blocking your screen during battles.',
      tag: 'Visual',
      enabled: false,
    },
    {
      id: 'better-pvp',
      name: 'Better PVP',
      desc: 'Adds entity health stats, mini-maps, and early warnings for detonating TNT.',
      tag: 'PvP Info',
      enabled: false,
    },
    {
      id: 'reach-display',
      name: 'Reach Display',
      desc: 'Measures and displays your exact attack distance in real time.',
      tag: 'PvP',
      enabled: true,
    },
    {
      id: 'combo-counter',
      name: 'Combo Counter',
      desc: 'Counts and displays active hit streaks during combat.',
      tag: 'PvP',
      enabled: true,
    },
    {
      id: '1.7-visuals',
      name: '1.7 Visuals',
      desc: 'Replicates old block-hitting animations and legacy camera mechanics.',
      tag: 'Legacy PvP',
      enabled: false,
    },
    {
      id: 'hitbox',
      name: 'Hitbox Mod',
      desc: 'Renders visible hitboxes around entities for precision targeting.',
      tag: 'PvP',
      enabled: false,
    },
    {
      id: 'hit-color',
      name: 'Hit Color',
      desc: 'Customizes the color flashes shown when you or opponents take damage.',
      tag: 'Visual',
      enabled: true,
    },
    {
      id: 'tnt-countdown',
      name: 'TNT Countdown',
      desc: 'Places a live timer directly over ignited TNT blocks in the world.',
      tag: 'Utility',
      enabled: true,
    },
  ],

  utility: [
    {
      id: 'waypoints',
      name: 'Waypoints',
      desc: 'Place custom marker beacons across maps to track key coordinates.',
      tag: 'Navigation',
      enabled: true,
    },
    {
      id: 'freelook',
      name: 'Freelook',
      desc: 'Allows 360-degree camera rotation without turning your character.',
      tag: 'Camera',
      enabled: false,
    },
    {
      id: 'snaplook',
      name: 'Snaplook',
      desc: 'Snap camera to cardinal directions without moving your player.',
      tag: 'Camera',
      enabled: false,
    },
    {
      id: 'zoom',
      name: 'Zoom',
      desc: 'Magnifies screen focus, working identically to OptiFine zoom.',
      tag: 'Utility',
      enabled: true,
    },
    {
      id: 'time-changer',
      name: 'Time Changer',
      desc: 'Changes world time appearance locally without server commands.',
      tag: 'World',
      enabled: false,
    },
    {
      id: 'weather-changer',
      name: 'Weather Changer',
      desc: 'Changes weather appearance locally for a cleaner view.',
      tag: 'World',
      enabled: false,
    },
    {
      id: 'replay-mod',
      name: 'Replay Mod',
      desc: 'Records full gameplay sessions for cinematic camera rendering.',
      tag: 'Recording',
      enabled: false,
    },
  ],
};

// ── STATE ──────────────────────────────────────────────────
const state = {
  activeTab: 'home',
  mods: JSON.parse(JSON.stringify(MODS)), // deep clone
  launching: false,
};

// ── DOM HELPERS ────────────────────────────────────────────
const $ = id => document.getElementById(id);
const $q = sel => document.querySelector(sel);
const $all = sel => document.querySelectorAll(sel);

// ── TABS ──────────────────────────────────────────────────
const featuredOverlay = $('featured-overlay');

// ── FEATURED BACKGROUND CANVAS ────────────────────────────
(function initFeaturedCanvas() {
  const canvas = document.getElementById('featured-canvas');
  const ctx = canvas.getContext('2d');
  const BS = 24; // block size in px (before scaling)

  // Colour palettes
  const SKY_TOP    = '#5b8dd9';
  const SKY_BOT    = '#87ceeb';
  const SUN_COL    = '#ffffa0';
  const CLOUD_COL  = '#ffffff';
  const DIRT_DARK  = '#6b4423';
  const DIRT_MID   = '#7d5230';
  const DIRT_LIGHT = '#8b5e3c';
  const GRASS_TOP  = '#5d9e3f';
  const GRASS_SIDE = '#4a7d2e';
  const STONE_COLS = ['#888','#7e7e7e','#929292','#848484'];
  const WATER_COLS = ['#2a5faa','#3370bb','#1f4f99'];
  const LEAF_COLS  = ['#2d6e1e','#3a8a28','#256018','#4a9e35'];
  const LOG_COL    = '#5c3d1a';
  const LOG_RING   = '#3d2810';
  const SAND_COL   = '#c8b560';
  const WOOD_COL   = '#b8902a';
  const SNOW_COL   = '#f0f4f8';
  const TALL_GRASS = '#4a8a22';

  // Seeded random (so scene is stable each render)
  function seeded(seed) {
    let s = seed;
    return () => { s = (s * 1664525 + 1013904223) & 0xffffffff; return (s >>> 0) / 0xffffffff; };
  }

  // Build a heightmap for terrain
  function buildTerrain(cols, rng) {
    const heights = [];
    let h = 7;
    for (let x = 0; x < cols; x++) {
      h += (rng() - 0.5) * 2.5;
      h = Math.max(4, Math.min(12, h));
      heights.push(Math.round(h));
    }
    return heights;
  }

  // Draw a single pixelated block
  function drawBlock(x, y, w, h, top, side, shade) {
    ctx.fillStyle = top;
    ctx.fillRect(x, y, w, h);
    if (shade) {
      // left edge darker
      ctx.fillStyle = 'rgba(0,0,0,0.15)';
      ctx.fillRect(x, y, 2, h);
      // bottom edge darker
      ctx.fillStyle = 'rgba(0,0,0,0.1)';
      ctx.fillRect(x, y + h - 2, w, 2);
      // top-right highlight
      ctx.fillStyle = 'rgba(255,255,255,0.08)';
      ctx.fillRect(x + w - 2, y, 2, h);
    }
  }

  // Draw a tree at block col cx, ground row gy (in block coords)
  function drawTree(cx, gy, px, py, rng) {
    const trunkH = 3 + Math.floor(rng() * 2);
    const leafR  = 2;
    // Trunk
    for (let i = 0; i < trunkH; i++) {
      const tx = px + cx * BS;
      const ty = py + (gy - i - 1) * BS;
      ctx.fillStyle = LOG_COL;
      ctx.fillRect(tx, ty, BS, BS);
      ctx.fillStyle = LOG_RING;
      ctx.fillRect(tx + BS * 0.35, ty, BS * 0.3, BS);
    }
    // Leaves
    const leafCy = gy - trunkH;
    for (let dy = -leafR; dy <= 1; dy++) {
      for (let dx = -leafR; dx <= leafR; dx++) {
        if (Math.abs(dx) + Math.abs(dy) > leafR + 1) continue;
        if (rng() < 0.2) continue;
        const lx = px + (cx + dx) * BS;
        const ly = py + (leafCy + dy) * BS;
        ctx.fillStyle = LEAF_COLS[Math.floor(rng() * LEAF_COLS.length)];
        ctx.fillRect(lx, ly, BS, BS);
        ctx.fillStyle = 'rgba(0,0,0,0.1)';
        ctx.fillRect(lx, ly + BS - 2, BS, 2);
      }
    }
  }

  let panOffset = 0;
  let animId = null;

  function drawScene() {
    const W = canvas.width;
    const H = canvas.height;
    ctx.clearRect(0, 0, W, H);

    // Sky gradient
    const skyGrad = ctx.createLinearGradient(0, 0, 0, H * 0.65);
    skyGrad.addColorStop(0, SKY_TOP);
    skyGrad.addColorStop(1, SKY_BOT);
    ctx.fillStyle = skyGrad;
    ctx.fillRect(0, 0, W, H);

    // Sun
    const sunX = W * 0.78 - panOffset * 0.05;
    const sunY = H * 0.12;
    ctx.fillStyle = SUN_COL;
    ctx.fillRect(sunX - 20, sunY - 20, 40, 40);
    ctx.fillStyle = 'rgba(255,255,200,0.3)';
    ctx.fillRect(sunX - 28, sunY - 28, 56, 56);

    // Clouds (pixel blocks)
    const cloudRng = seeded(99);
    const clouds = [
      { x: 0.1, y: 0.08, w: 5, h: 2 },
      { x: 0.35, y: 0.06, w: 7, h: 2 },
      { x: 0.6,  y: 0.10, w: 4, h: 2 },
      { x: 0.82, y: 0.07, w: 6, h: 2 },
    ];
    clouds.forEach(c => {
      const cx = (c.x * W - panOffset * 0.12 + W) % (W + c.w * 18) - c.w * 9;
      const cy = c.y * H;
      ctx.fillStyle = CLOUD_COL;
      ctx.fillRect(cx, cy, c.w * 18, c.h * 10);
      ctx.fillStyle = 'rgba(200,200,200,0.5)';
      ctx.fillRect(cx, cy + c.h * 10 - 3, c.w * 18, 3);
    });

    // Terrain
    const cols = Math.ceil(W / BS) + 6;
    const groundRow = Math.floor(H / BS) - 3;
    const groundY = groundRow * BS;

    const rng = seeded(42);
    const heights = buildTerrain(cols + 10, rng);

    const panCols = Math.floor(panOffset / BS);
    const panRem  = panOffset % BS;

    // Draw terrain columns
    for (let cx = -2; cx < cols + 2; cx++) {
      const hIdx = ((cx + panCols) % (cols + 10) + cols + 10) % (cols + 10);
      const terrH = heights[hIdx] || 7;
      const px = cx * BS - panRem;
      const topY = groundY - (terrH - 7) * BS;

      // Grass top block
      ctx.fillStyle = GRASS_TOP;
      ctx.fillRect(px, topY, BS, BS);
      ctx.fillStyle = GRASS_SIDE;
      ctx.fillRect(px, topY + BS * 0.75, BS, BS * 0.25);
      ctx.fillStyle = 'rgba(0,0,0,0.08)';
      ctx.fillRect(px, topY + BS - 2, BS, 2);

      // Dirt layers beneath
      for (let dy = 1; dy <= terrH + 2; dy++) {
        const by = topY + dy * BS;
        if (by > H) break;
        const dirtShade = dy === 1 ? DIRT_LIGHT : dy === 2 ? DIRT_MID : DIRT_DARK;
        ctx.fillStyle = dirtShade;
        ctx.fillRect(px, by, BS, BS);
        // dirt texture dots
        if (dy > 1) {
          ctx.fillStyle = 'rgba(0,0,0,0.12)';
          ctx.fillRect(px + 4, by + 4, 3, 3);
          ctx.fillRect(px + 14, by + 10, 2, 2);
          ctx.fillRect(px + 9, by + 16, 3, 2);
        }
      }

      // Stone deeper down
      for (let dy = terrH + 3; dy <= groundRow + 4; dy++) {
        const by = topY + dy * BS;
        if (by > H) break;
        ctx.fillStyle = STONE_COLS[(cx + dy) % STONE_COLS.length];
        ctx.fillRect(px, by, BS, BS);
        ctx.fillStyle = 'rgba(0,0,0,0.06)';
        ctx.fillRect(px, by + BS - 1, BS, 1);
      }

      // Water in low spots
      if (terrH <= 5) {
        for (let dy = 0; dy <= 7 - terrH; dy++) {
          const wy = topY + dy * BS;
          if (wy > H) break;
          const wc = WATER_COLS[(cx * 3 + dy + Math.floor(panOffset * 0.01)) % WATER_COLS.length];
          ctx.fillStyle = wc;
          ctx.globalAlpha = 0.82;
          ctx.fillRect(px, wy, BS, BS);
          ctx.globalAlpha = 1;
        }
      }

      // Tall grass on top
      if (terrH >= 6 && rng() < 0.35) {
        ctx.fillStyle = TALL_GRASS;
        ctx.fillRect(px + 8, topY - 10, 3, 10);
        ctx.fillRect(px + 14, topY - 7, 3, 7);
      }

      // Trees
      const treeRng = seeded(cx + panCols * 7 + 1000);
      if (terrH >= 6 && treeRng() < 0.18) {
        drawTree(0, terrH + 7 - groundRow + groundRow - terrH + terrH, terrH, px, topY - BS, treeRng);
        // simplified: draw tree inline
        const trunkH = 3 + Math.floor(treeRng() * 2);
        for (let ti = 0; ti < trunkH; ti++) {
          ctx.fillStyle = LOG_COL;
          ctx.fillRect(px + BS * 0.25, topY - (ti + 1) * BS, BS * 0.5, BS);
          ctx.fillStyle = LOG_RING;
          ctx.fillRect(px + BS * 0.4, topY - (ti + 1) * BS, BS * 0.2, BS);
        }
        const lr = 2;
        const leafCy_px = topY - (trunkH + 1) * BS;
        for (let dy2 = -lr; dy2 <= 1; dy2++) {
          for (let dx2 = -lr; dx2 <= lr; dx2++) {
            if (Math.abs(dx2) + Math.abs(dy2) > lr + 1) continue;
            if (treeRng() < 0.25) continue;
            ctx.fillStyle = LEAF_COLS[Math.floor(treeRng() * LEAF_COLS.length)];
            ctx.fillRect(px + dx2 * BS, leafCy_px + dy2 * BS, BS, BS);
          }
        }
      }
    }

    // Bottom fill (bedrock)
    ctx.fillStyle = '#222';
    ctx.fillRect(0, H - BS * 2, W, BS * 2);
  }

  function resize() {
    canvas.width  = canvas.offsetWidth  || window.innerWidth;
    canvas.height = canvas.offsetHeight || window.innerHeight;
    drawScene();
  }

  function animate() {
    panOffset += 0.4;
    drawScene();
    animId = requestAnimationFrame(animate);
  }

  // Start/stop animation when tab is shown/hidden
  const origSwitch = window._featuredTabHook;
  window._startFeaturedCanvas = () => {
    resize();
    if (!animId) animate();
  };
  window._stopFeaturedCanvas = () => {
    if (animId) { cancelAnimationFrame(animId); animId = null; }
  };

  window.addEventListener('resize', () => {
    if (!featuredOverlay.classList.contains('hidden')) resize();
  });
})();

function switchTab(tab) {
  state.activeTab = tab;
  $all('.nav-item').forEach(el => el.classList.toggle('active', el.dataset.tab === tab));
  $all('.tab-pane').forEach(el => el.classList.toggle('active', el.id === `tab-${tab}`));

  // Featured tab shows a full-screen overlay instead of a normal pane
  if (tab === 'featured') {
    featuredOverlay.classList.remove('hidden');
    window._startFeaturedCanvas && window._startFeaturedCanvas();
  } else {
    featuredOverlay.classList.add('hidden');
    window._stopFeaturedCanvas && window._stopFeaturedCanvas();
  }
}

$all('.nav-item').forEach(el => {
  el.addEventListener('click', () => switchTab(el.dataset.tab));
});

// ── FEATURED MENU BUTTONS ─────────────────────────────────
const FEATURED_SERVER_IP = 'updates-technological.gl.joinmc.link';
const FEATURED_SERVER_NAME = 'Core Client Featured Server';

$('feat-mods') && $('feat-mods').addEventListener('click', () => {
  // Close the featured overlay and go to the mods tab in the launcher
  switchTab('mods');
});

$('feat-singleplayer').addEventListener('click', () => {
  // Switch to home tab and launch directly — Minecraft will open to singleplayer menu
  switchTab('home');
  $('launch-btn').click();
});

$('feat-multiplayer').addEventListener('click', () => {
  // Switch to home tab and launch
  switchTab('home');
  $('launch-btn').click();
});

$('feat-store') && $('feat-store').addEventListener('click', async () => {
  const toast = $('featured-toast');
  toast.textContent = 'Adding server…';
  toast.className = 'featured-server-toast';

  try {
    const result = await ipcRenderer.invoke('add-featured-server', {
      ip:   FEATURED_SERVER_IP,
      name: FEATURED_SERVER_NAME,
    });
    if (result.success) {
      toast.textContent = '✓ Featured server added! Launching…';
      toast.className = 'featured-server-toast success';
      // Short delay so the user sees the message, then launch
      await new Promise(r => setTimeout(r, 800));
      switchTab('home');
      $('launch-btn').click();
    } else {
      toast.textContent = '✗ ' + result.message;
      toast.className = 'featured-server-toast error';
    }
  } catch (err) {
    toast.textContent = '✗ ' + err.message;
    toast.className = 'featured-server-toast error';
  }
});

// ── TITLEBAR CONTROLS ────────────────────────────────────
$('btn-min').addEventListener('click', () => ipcRenderer.send('window-minimize'));
$('btn-max').addEventListener('click', () => ipcRenderer.send('window-maximize'));
$('btn-close').addEventListener('click', () => ipcRenderer.send('window-close'));

// ── SYSTEM INFO ───────────────────────────────────────────
async function loadSystemInfo() {
  try {
    const info = await ipcRenderer.invoke('get-system-info');
    $('si-ram').textContent = `${info.freeRam}/${info.totalRam} GB`;
    $('si-cpu').textContent = `${info.cpus} cores`;
    $('si-os').textContent = info.platform;
    // Set RAM slider max
    const ramSlider = $('ram-slider');
    ramSlider.max = Math.min(info.totalRam, 16);
    ramSlider.value = Math.min(4, info.totalRam);
    updateRamLabel();
  } catch (e) {
    $('si-ram').textContent = 'N/A';
    $('si-cpu').textContent = 'N/A';
    $('si-os').textContent = 'N/A';
  }
}

// ── MOD RENDERING ─────────────────────────────────────────
function countActiveMods() {
  let total = 0;
  Object.values(state.mods).forEach(list => {
    list.forEach(m => { if (m.enabled) total++; });
  });
  return total;
}

function updateActiveCount() {
  const n = countActiveMods();
  $('active-count').textContent = n;
  const statMods = $('stat-mods');
  if (statMods) statMods.textContent = n;
}

function renderMods() {
  Object.entries(state.mods).forEach(([cat, mods]) => {
    const grid = $(`grid-${cat}`);
    if (!grid) return;
    grid.innerHTML = '';

    mods.forEach(mod => {
      const card = document.createElement('div');
      card.className = 'mod-card' + (mod.enabled ? ' enabled' : '');
      card.dataset.modId = mod.id;
      card.dataset.cat = cat;
      card.innerHTML = `
        <div class="mod-card-name">${mod.name}</div>
        <div class="mod-card-desc">${mod.desc}</div>
        <span class="mod-card-tag">${mod.tag}</span>
      `;
      card.addEventListener('click', () => toggleMod(cat, mod.id, card));
      grid.appendChild(card);
    });
  });

  updateActiveCount();
}

function toggleMod(cat, id, cardEl) {
  const mod = state.mods[cat].find(m => m.id === id);
  if (!mod) return;
  mod.enabled = !mod.enabled;
  cardEl.classList.toggle('enabled', mod.enabled);
  updateActiveCount();
  animateCard(cardEl);
}

function animateCard(el) {
  el.style.transform = 'scale(0.96)';
  setTimeout(() => { el.style.transform = ''; }, 150);
}

// ── CATEGORY TOGGLE ALL ───────────────────────────────────
$all('.cat-toggle-all').forEach(btn => {
  btn.addEventListener('click', () => {
    const cat = btn.dataset.cat;
    const mods = state.mods[cat];
    const allOn = mods.every(m => m.enabled);
    mods.forEach(m => { m.enabled = !allOn; });
    btn.textContent = allOn ? 'Enable All' : 'Disable All';
    renderMods();
  });
});

// ── MOD SEARCH ────────────────────────────────────────────
$('mod-search').addEventListener('input', e => {
  const query = e.target.value.toLowerCase().trim();
  $all('.mod-card').forEach(card => {
    const name = card.querySelector('.mod-card-name').textContent.toLowerCase();
    const desc = card.querySelector('.mod-card-desc').textContent.toLowerCase();
    const matches = !query || name.includes(query) || desc.includes(query);
    card.classList.toggle('hidden', !matches);
  });

  // Hide empty categories
  $all('.mod-category').forEach(catEl => {
    const visible = catEl.querySelectorAll('.mod-card:not(.hidden)').length;
    catEl.classList.toggle('all-hidden', visible === 0);
  });
});

// ── LAUNCH BUTTON ─────────────────────────────────────────
$('launch-btn').addEventListener('click', async () => {
  if (state.launching) return;
  state.launching = true;

  const btn = $('launch-btn');
  const status = $('launch-status');
  const progress = $('launch-progress');
  const btnText = btn.querySelector('.launch-btn-text');

  btn.disabled = true;
  btnText.textContent = 'LAUNCHING…';
  status.textContent = 'Initializing Core Client…';

  const version = $('mc-version').value;
  const ram = parseInt($('ram-slider').value) || 2;
  const fps = parseInt($('fps-slider').value) || 0;
  const renderDistance = parseInt($('rd-slider').value) || 12;
  const vsync = $('vsync').checked;
  const entityCulling = $('culling').checked;
  const dynamicFov = $('dynfov').checked;
  const closeOnLaunch = $('close-on-launch').checked;
  const javaPath = $('java-path').value.trim() || null;

  const activeMods = [];
  Object.values(state.mods).forEach(list => {
    list.forEach(m => { if (m.enabled) activeMods.push(m.id); });
  });

  // Listen for real progress + log events pushed from the main process
  const progressHandler = (_event, { step, pct }) => {
    status.textContent = step;
    progress.style.width = pct + '%';
  };
  const logHandler = (_event, msg) => {
    console.log('[Core Launch]', msg);
    if (typeof msg === 'string' && (msg.includes('ERROR') || msg.includes('stderr'))) {
      status.textContent = msg.replace(/^.*?:/, '').trim().slice(0, 120);
    }
  };
  ipcRenderer.on('launch-progress', progressHandler);
  ipcRenderer.on('launch-log', logHandler);

  try {
    const result = await ipcRenderer.invoke('launch-game', {
      version,
      mods: activeMods,
      ram,
      fps,
      renderDistance,
      vsync,
      entityCulling,
      dynamicFov,
      closeOnLaunch,
      javaPath,
    });
    status.textContent = result.message;
  } catch (err) {
    status.textContent = 'Launch failed: ' + err.message;
  } finally {
    ipcRenderer.removeListener('launch-progress', progressHandler);
    ipcRenderer.removeListener('launch-log', logHandler);
    await delay(2000);
    progress.style.width = '0%';
    btn.disabled = false;
    btnText.textContent = 'LAUNCH CORE CLIENT';
    status.textContent = 'Ready to launch';
    state.launching = false;
  }
});

function delay(ms) { return new Promise(r => setTimeout(r, ms)); }

// ── SETTINGS SLIDERS ─────────────────────────────────────
function updateRamLabel() {
  const v = $('ram-slider').value;
  $('ram-val').textContent = v + ' GB';
  const statRam = $('stat-ram');
  if (statRam) statRam.textContent = v + ' GB';
}

function updateFpsLabel() {
  const v = parseInt($('fps-slider').value);
  $('fps-val').textContent = v === 0 ? 'Unlimited' : v + ' FPS';
  $('stat-fps').textContent = v === 0 ? '∞' : v;
}

function updateRdLabel() {
  const v = $('rd-slider').value;
  $('rd-val').textContent = v + ' chunks';
}

$('ram-slider').addEventListener('input', updateRamLabel);
$('fps-slider').addEventListener('input', updateFpsLabel);
$('rd-slider').addEventListener('input', updateRdLabel);

// ── VERSION COMPAT BADGE ──────────────────────────────────
const FABRIC_VERSIONS = new Set([
  '1.21.4','1.21.3','1.21.2','1.21.1','1.21',
  '1.20.6','1.20.4','1.20.2','1.20.1','1.20',
  '1.19.4','1.19.2','1.18.2','1.17.1'
]);

function updateVersionBadge() {
  const v = $('mc-version').value;
  const badge = $('version-compat-badge');
  const icon  = $('compat-icon');
  const text  = $('compat-text');
  if (!badge) return;
  if (v === '1.8.9') {
    badge.style.color = '#ffcc44';
    badge.style.borderColor = 'rgba(255,200,50,0.3)';
    icon.textContent = '⚠';
    text.textContent = 'Vanilla only (no Fabric)';
  } else if (FABRIC_VERSIONS.has(v)) {
    badge.style.color = '#44cc44';
    badge.style.borderColor = 'rgba(50,200,50,0.3)';
    icon.textContent = '✓';
    text.textContent = 'Full mod support';
  } else {
    badge.style.color = '#888';
    badge.style.borderColor = 'rgba(150,150,150,0.2)';
    icon.textContent = '?';
    text.textContent = 'Limited support';
  }
}

$('mc-version').addEventListener('change', updateVersionBadge);

// ── SETTINGS PERSISTENCE ──────────────────────────────────
function saveSettings() {
  const s = {
    ram:            $('ram-slider').value,
    fps:            $('fps-slider').value,
    rd:             $('rd-slider').value,
    vsync:          $('vsync').checked,
    culling:        $('culling').checked,
    dynfov:         $('dynfov').checked,
    closeOnLaunch:  $('close-on-launch').checked,
    javaPath:       $('java-path').value,
    version:        $('mc-version').value,
  };
  localStorage.setItem('coreClientSettings', JSON.stringify(s));
}

function loadSettings() {
  try {
    const s = JSON.parse(localStorage.getItem('coreClientSettings') || '{}');
    if (s.ram)    { $('ram-slider').value = s.ram; }
    if (s.fps)    { $('fps-slider').value = s.fps; }
    if (s.rd)     { $('rd-slider').value  = s.rd;  }
    if (s.vsync          !== undefined) $('vsync').checked         = s.vsync;
    if (s.culling        !== undefined) $('culling').checked       = s.culling;
    if (s.dynfov         !== undefined) $('dynfov').checked        = s.dynfov;
    if (s.closeOnLaunch  !== undefined) $('close-on-launch').checked = s.closeOnLaunch;
    if (s.javaPath)  $('java-path').value  = s.javaPath;
    if (s.version)   $('mc-version').value = s.version;
  } catch(e) {}
}

// Save whenever any setting changes
['ram-slider','fps-slider','rd-slider'].forEach(id =>
  $(id).addEventListener('input', saveSettings));
['vsync','culling','dynfov','close-on-launch'].forEach(id =>
  $(id).addEventListener('change', saveSettings));
$('java-path').addEventListener('input', saveSettings);
$('mc-version').addEventListener('change', saveSettings);

// ── INIT ─────────────────────────────────────────────────
function init() {
  loadSettings();
  loadSystemInfo();
  renderMods();
  updateRamLabel();
  updateFpsLabel();
  updateRdLabel();
  updateVersionBadge();
}

init();

// ── ACCOUNT / LOGIN ───────────────────────────────────────

const loginModal   = $('login-modal');
const stepChoose   = $('step-choose');
const stepWaiting  = $('step-waiting');
const stepSuccess  = $('step-success');

const account = { loggedIn: false, username: null, uuid: null, offline: false };

function openLoginModal() {
  showStep('choose');
  loginModal.classList.remove('hidden');
}

function closeLoginModal() {
  loginModal.classList.add('hidden');
}

function showStep(step) {
  [stepChoose, stepWaiting, stepSuccess].forEach(el => el.classList.add('hidden'));
  if (step === 'choose')  stepChoose.classList.remove('hidden');
  if (step === 'waiting') stepWaiting.classList.remove('hidden');
  if (step === 'success') stepSuccess.classList.remove('hidden');
}

function setAccountUI(username, offline = false) {
  account.loggedIn = true;
  account.username = username;
  account.offline = offline;

  $('user-name').textContent = username;
  $('user-avatar').textContent = '🎮';
  const statusEl = $('user-status');
  statusEl.textContent = offline ? '● Offline mode' : '● Signed in';
  statusEl.className = 'user-status ' + (offline ? 'offline' : 'online');
  $('open-login-btn').classList.add('hidden');
}

// Open modal via badge or sign-in chip
$('open-login-btn').addEventListener('click', e => {
  e.stopPropagation();
  openLoginModal();
});
$('user-badge').addEventListener('click', () => {
  if (!account.loggedIn) openLoginModal();
});

// Close modal
$('modal-close-btn').addEventListener('click', closeLoginModal);
loginModal.addEventListener('click', e => {
  if (e.target === loginModal) closeLoginModal();
});

function showLoginError(msg) {
  showStep('choose');
  let errEl = document.getElementById('login-error');
  if (!errEl) {
    errEl = document.createElement('p');
    errEl.id = 'login-error';
    errEl.className = 'login-error-msg';
    stepChoose.appendChild(errEl);
  }
  errEl.textContent = '\u26a0 ' + msg;
  errEl.style.display = 'block';
}

// Microsoft OAuth login — opens a sign-in window centred over the launcher
$('ms-login-btn').addEventListener('click', async () => {
  const prev = document.getElementById('login-error');
  if (prev) prev.style.display = 'none';
  showStep('waiting');
  try {
    const result = await ipcRenderer.invoke('microsoft-login');
    if (result && result.success) {
      $('success-name').textContent = 'Welcome, ' + result.username + '!';
      setAccountUI(result.username, false);
      showStep('success');
    } else {
      showLoginError(result && result.error ? result.error : 'Sign-in was cancelled or failed. Please try again.');
    }
  } catch (err) {
    showLoginError('Sign-in failed: ' + err.message);
  }
});

// Cancel waiting
$('cancel-auth-btn').addEventListener('click', async () => {
  await ipcRenderer.invoke('cancel-microsoft-login').catch(() => {});
  showStep('choose');
});

// Offline / demo mode
$('demo-login-btn').addEventListener('click', async () => {
  const name = prompt('Enter a display name for offline mode:', 'Player') || 'Player';
  $('success-name').textContent = `Welcome, ${name}! (Offline)`;
  setAccountUI(name, true);
  // Tell the main process so it can use offline auth on launch
  await ipcRenderer.invoke('set-offline-auth', { username: name }).catch(() => {});
  showStep('success');
});

// Done / continue
$('login-done-btn').addEventListener('click', closeLoginModal);

// Show modal on first load if not already signed in
window.addEventListener('load', () => {
  if (!account.loggedIn) {
    setTimeout(openLoginModal, 400);
  }
});

// ── AUTO-UPDATE NOTIFICATIONS ─────────────────────────────
if (typeof ipcRenderer !== 'undefined') {
  ipcRenderer.on('update-status', (_e, { type, version }) => {
    const banner = $('update-banner');
    const text   = $('update-banner-text');
    if (!banner) return;

    if (type === 'available') {
      text.textContent = `Update v${version} is downloading…`;
      banner.classList.remove('hidden');
      $('update-install-btn').style.display = 'none';
    } else if (type === 'ready') {
      text.textContent = `v${version} ready to install`;
      banner.classList.remove('hidden');
      $('update-install-btn').style.display = '';
    }
  });

  $('update-install-btn') && $('update-install-btn').addEventListener('click', () => {
    ipcRenderer.invoke('install-update');
  });

  $('update-dismiss-btn') && $('update-dismiss-btn').addEventListener('click', () => {
    $('update-banner').classList.add('hidden');
  });

  // Check on startup (only fires in packaged build)
  ipcRenderer.invoke('check-for-updates').catch(() => {});
}
