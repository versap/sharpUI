# SharpUI

Clean, sharp, see-through menus for Minecraft (Fabric). Built for PvP players who want a quiet, fast UI.

SharpUI removes things instead of adding them. Panoramas, background blur, dirt textures and splash text are gone, and every menu button, slider and text box becomes a plain box. **While you're playing, nothing changes:** the HUD, hotbar, inventories, containers and chat stay vanilla.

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
| 26.3 | 0.20.1+ | 25+ |

This is the 26.3 branch. The 26.4.1 version is on `main`.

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
