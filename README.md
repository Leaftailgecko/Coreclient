# 🌿 Leaf Client — Minecraft Launcher

A high-performance, mod-packed Minecraft launcher with a smooth **green / slate-grey** UI.
Built as an Electron desktop application.

---

## ✅ Requirements

- [Node.js](https://nodejs.org/) v18 or newer
- [npm](https://www.npmjs.com/) (comes with Node.js)

---

## 🚀 Quick Start

```bash
# 1. Open a terminal and navigate into this folder
cd leaf-client

# 2. Install dependencies (downloads Electron — ~120 MB, one-time only)
npm install

# 3. Launch Leaf Client
npm start
```

That's it! The launcher window will open.

---

## 📁 Project Structure

```
leaf-client/
├── package.json              ← npm config & scripts
├── README.md                 ← this file
├── assets/
│   └── icon.png              ← app icon (add your own)
└── src/
    ├── main/
    │   └── main.js           ← Electron main process (window, IPC)
    └── renderer/
        ├── index.html        ← UI layout
        ├── style.css         ← Green/grey theme & all styles
        └── app.js            ← All UI logic, mod data, launch flow
```

---

## 🎮 Features

### 🖥️ Launcher UI
- Custom frameless window with green/grey theme
- Tab navigation: Home, Mods, Settings, About
- System info panel (RAM, CPU, OS) in sidebar

### ⚡ Performance & Engine Mods
| Mod | Purpose |
|-----|---------|
| Sodium | Major rendering engine for max FPS |
| OptiFine | HD textures + advanced graphics |
| Iris Shaders | Shader support (works with Sodium) |
| Phosphor | Lighting engine optimisation |
| Starlight | Full lighting engine rewrite |
| FerriteCore | RAM usage reduction |
| Noxesium | Network/multiplayer optimisation |

### ◉ HUD Mods
| Mod | Purpose |
|-----|---------|
| FPS Counter | Live frames-per-second display |
| CPS Counter | Clicks-per-second tracker |
| Armor Status | Item durability overlay |
| Keystrokes | WASD/mouse input visualiser |
| Coordinates HUD | XYZ position display |
| Direction HUD | Compass & facing angle |
| Potion Effects | Status effect countdown timers |

### ⚔️ Combat & PvP Mods
| Mod | Purpose |
|-----|---------|
| Reach Display | Attack distance measurement |
| Combo Counter | Hit streak tracker |
| 1.7 Visuals | Legacy animations & camera |
| Hitbox Mod | Entity hitbox visualiser |
| Hit Color | Damage flash customiser |
| TNT Countdown | Timer over ignited TNT |

### 🧭 Utility & Exploration Mods
| Mod | Purpose |
|-----|---------|
| Waypoints | Map marker beacons |
| Freelook | 360° camera without turning |
| Snaplook | Snap camera to directions |
| Zoom | Screen magnification |
| Time Changer | Local world time control |
| Weather Changer | Local weather control |
| Replay Mod | Gameplay recording |

---

## ⚙️ Settings
- **RAM Allocation** — slide to set GB allocated to JVM
- **FPS Cap** — 0 = unlimited
- **Render Distance** — in chunks
- **Shader Pack** selector
- **Graphics Quality** selector
- VSync, Entity Culling, Dynamic FOV toggles
- Java Path override

---

## 🔧 Extending / Real Implementation

This is a **launcher blueprint**. To wire up real Minecraft launching:

1. Install the actual mods (`.jar` files) via Fabric or Forge into `~/.minecraft/mods/`
2. In `src/main/main.js` → `launch-game` handler, replace the simulation with:
   ```js
   const { spawn } = require('child_process');
   spawn('java', ['-jar', 'minecraft.jar', ...jvmArgs]);
   ```
3. Use [MCLC (Minecraft Launcher Core)](https://github.com/Pierce01/MinecraftLauncherCore) for full auth + version management:
   ```bash
   npm install minecraft-launcher-core
   ```

---

## 📝 License
MIT — free to use, modify, and distribute.
