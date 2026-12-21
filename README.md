# SharpUI

Clean, sharp, see-through menus for Minecraft (Fabric). Built for PvP players who want a quiet, fast UI.

[![Download for 26.4.1](https://img.shields.io/badge/Download-Minecraft%2026.4.1-2b1b4a?style=for-the-badge&logo=github)](https://github.com/versap/sharpUI/releases/download/v0.1.0/sharpui-0.1.0%2B26.4.1.jar)
[![Download for 26.3](https://img.shields.io/badge/Download-Minecraft%2026.3-0b1226?style=for-the-badge&logo=github)](https://github.com/versap/sharpUI/releases/download/v0.1.0/sharpui-0.1.0%2B26.3.jar)

## Download

| Minecraft | Download |
|---|---|
| **26.4.1** | [sharpui-0.1.0+26.4.1.jar](https://github.com/versap/sharpUI/releases/download/v0.1.0/sharpui-0.1.0%2B26.4.1.jar) |
| **26.3** | [sharpui-0.1.0+26.3.jar](https://github.com/versap/sharpUI/releases/download/v0.1.0/sharpui-0.1.0%2B26.3.jar) |

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer for your Minecraft version.
2. Download the jar for your Minecraft version above.
3. Put it in your `.minecraft/mods` folder. Fabric API is **not** needed.

All versions and changelogs are on the [Releases page](https://github.com/versap/sharpUI/releases).

SharpUI removes things instead of adding them. Panoramas, background blur, dirt textures and splash text are gone, and every menu button, slider and text box becomes a plain box. **While you're playing, nothing changes:** the HUD, hotbar, inventories, containers and chat stay vanilla.

## What it changes

SharpUI only changes how menus look: the title screen, options, escape menu, world and server lists, and other non-gameplay screens.

- The HUD, hotbar, inventories, chests, chat, scoreboard and tab list are left completely vanilla.
- It's client-side only and doesn't send anything to servers.

All of its changes to the game are in [`src/main/java/dev/sharpui/mixin`](src/main/java/dev/sharpui/mixin):

| File | What it changes |
|---|---|
| `GuiGraphicsExtractorMixin` | Draws menu buttons, sliders, text boxes and menu backgrounds as flat boxes instead of textures, only while a menu screen is open |
| `ScreenMixin` | Turns the styling on while a menu is drawing; replaces the panorama with a gradient; removes menu blur |
| `PauseScreenMixin` | Arranges the escape menu's existing buttons in one centred panel |
| `OptionsScreenMixin` | Adds a "SharpUI Settings..." button to Options |
| `SplashRendererMixin` | Hides the yellow splash text on the title screen |

### Checksums

SHA-256 checksums of the release jars. In PowerShell, `Get-FileHash <file> -Algorithm SHA256` shows a file's checksum.

| File | SHA-256 |
|---|---|
| `sharpui-0.1.0+26.4.1.jar` | `90a08fd05fd6605bcecba7de06b8cbaa96b74d143a6b40d58d7de7f84fc514c5` |
| `sharpui-0.1.0+26.3.jar` | `5a944d9951239b2a0028e38123c4a6405c72419cb17b64178c3df0add4e2ae2a` |

## Features

- **Flat or Glass style.** Flat is solid boxes with a white hover bar. Glass is see-through boxes with a light edge and top highlight.
- **Gradient background** instead of the panorama on the title screen and other out-of-world menus.
- **Centred escape menu** with no blur or darkening. Your world stays fully visible around a single panel. Buttons added by other mods go into the panel too.
- **Custom colours in game:** background gradient, accent, buttons, panels and opacity, each with its own reset button.
- **Presets:** six built-in looks (Midnight, Graphite, Ocean, Sunset, Forest, Rose), plus save and delete your own.
- **Lightweight:** about 40 KB, no Fabric API needed, no shaders, nothing runs while you're in game.
- **Server-safe:** purely visual, sends nothing to servers and gives no gameplay advantage.

Open it from **Options → SharpUI Settings...**

## Requirements

| Minecraft | Fabric Loader | Java |
|---|---|---|
| 26.4.1 | 0.20.1+ | 25+ |
| 26.3 | 0.20.1+ | 25+ |

The 26.3 source is on the `mc/26.3` branch.

## Compatibility

Tested together on Minecraft 26.4.1 (81 mods loaded, no conflicts):

Sodium, Iris, Sodium Extra, Reese's Sodium Options, Lithium, ImmediatelyFast, Entity Culling, FerriteCore, LambDynamicLights, Mod Menu, Cloth Config, AppleSkin, Fabric API.

- **Mod Menu:** SharpUI's config button opens its settings. Mod Menu's Mods button goes into the escape menu panel automatically.
- **Sodium / Iris:** their own settings screens keep their look and draw over SharpUI's background.
- Screens from other mods that use vanilla buttons and lists get the SharpUI look automatically.

## Building

```
./gradlew build
```

The jar is written to `build/libs/`. Run a test client with `./gradlew runClient`. The test client also loads the popular mods listed above (versions in `gradle.properties`); use `./gradlew runClient -PtestMods=false` for SharpUI on its own.

## Config

Settings live in `config/sharpui.json`. They're easiest to change in game, but you can edit the file by hand:

```json
{
  "style": "glass",
  "backgroundTop": "#0B1226",
  "backgroundBottom": "#2B1B4A",
  "accent": "#FFFFFF",
  "surface": "#FFFFFF",
  "panel": "#000000",
  "opacity": 1.0,
  "presets": []
}
```

Custom presets are stored in the same file, so you can share them by copying the `presets` entries.

## How it works

Every menu widget and background is drawn through two methods in `GuiGraphicsExtractor`. SharpUI hooks those, plus a few screen methods (panorama, blur, splash text, escape menu layout). Styling only happens while a menu screen is drawing: anything Mojang marks as in-game UI, and chat, is skipped. All colours live in `Theme.java`.

## License

MIT
