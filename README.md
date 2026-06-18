# QuickToggle

**QuickToggle** is a client-side Fabric mod for Minecraft **1.21.1** that lets you manage resource packs and installed mods from a modern in-game GUI.

## Features

- **Pause menu integration** — open via **Mods & Packs** button
- **Resource pack manager** — enable, disable, reorder, favorite, and search packs with instant reload (F3+T equivalent)
- **Mod manager** — enable/disable mods by moving jars between `mods/` and `mods_disabled/` (requires restart)
- **Dependency safety** — prevents disabling QuickToggle, Fabric Loader, Fabric API modules, and mods required by others
- **Profiles** — save/load mod and resource pack combinations (Vanilla, PvP, Building, Survival built-in)
- **Settings** — restart behavior, UI scale, favorites-first, confirm-on-disable
- **Hotkey** — Right Shift by default (configurable in `config.json`)
- **Mod Menu & Cloth Config** — optional integration when those mods are installed

## Requirements

| Component | Version |
|-----------|---------|
| Minecraft | 1.21.1 |
| Fabric Loader | ≥ 0.16.0 |
| Fabric API | Required |
| Java | 21 |

## Build

1. Install **JDK 21**
2. Clone this repository
3. Run:

```bash
./gradlew build
```

The mod JAR is produced at:

```
build/libs/quicktoggle-1.0.0.jar
```

## Development

```bash
./gradlew runClient
```

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.1
2. Install [Fabric API](https://modrinth.com/mod/fabric-api)
3. Copy `quicktoggle-1.0.0.jar` into your `mods/` folder
4. Launch Minecraft

Optional: [Mod Menu](https://modrinth.com/mod/modmenu) and [Cloth Config](https://modrinth.com/mod/cloth-config) for enhanced configuration UI.

## Usage

### Opening QuickToggle

- Pause menu → **Mods & Packs**
- Default hotkey: **Right Shift**

### Resource packs

Changes apply immediately and trigger a resource reload. No restart required.

### Mods

Mods are toggled by moving JAR files:

| Action | File move |
|--------|-----------|
| Disable | `mods/mod.jar` → `mods_disabled/mod.jar` |
| Enable | `mods_disabled/mod.jar` → `mods/mod.jar` |

A **Restart Required** banner appears after mod changes. Use **Apply & Restart** or restart manually.

### Profiles

Profiles are stored as JSON in:

```
config/quicktoggle/profiles/
```

Example:

```json
{
  "name": "PvP",
  "mods": ["sodium", "iris"],
  "resourcePacks": ["faithful"]
}
```

### Configuration

Main config file:

```
config/quicktoggle/config.json
```

Stores UI settings, favorites, hotkeys, and user preferences.

## Architecture

```
com.quicktoggle
├── QuickToggleClient          Client entry point
├── config/                    Gson-backed configuration
├── gui/                       Screens, tabs, widgets
├── resourcepacks/             Resource pack discovery & reload
├── mods/                      Mod discovery, toggling, dependency analysis
├── profiles/                  Profile CRUD and apply
├── restart/                   Restart tracking and relaunch
├── integration/               Mod Menu & Cloth Config
├── util/                      Layout helpers, file I/O
└── mixin/                     Pause menu injection
```

## Safety

QuickToggle will **never** allow disabling:

- QuickToggle itself
- Fabric Loader
- Fabric API modules (`fabric-*`)
- Mods that other installed mods depend on

## License

MIT — see [LICENSE](LICENSE).
