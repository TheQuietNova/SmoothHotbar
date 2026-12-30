# Smooth Hotbar (1.7.10)

Makes the hotbar selection frame slide smoothly between slots when you scroll the mouse wheel or press number keys, instead of snapping instantly. Selection logic itself stays vanilla, so inventory/input behavior is unchanged.

Client-side only. Safe on multiplayer servers and in modpacks.

> This is the **Minecraft 1.7.10 (Forge)** edition. It is unrelated to same-named mods for 1.20+/Fabric (which animate a different kind of hotbar) and to "Smooth Hotbar" resource packs. The mod name displayed in the Forge Mods list is **Smooth Hotbar (1.7.10)**.

## Features

- Smooth exponential slide of the 24x22 selection frame.
- Ring wrap-around only for true edge-to-edge moves: slot 1 -> slot 9 slides left out of the hotbar and re-enters from the right; slot 9 -> slot 1 does the reverse (internal slot indices 0 <-> 8). Other moves slide directly between slots.
- Fast-scroll adaptation: estimates your scroll speed and shortens the animation time constant so the frame keeps up even when rolling quickly.
- Snap-to-device-pixel rendering + scissor clipping on wrap-around: crisp frame, no shimmering or tearing.
- Instant vanilla draw when at rest, so there is zero visual difference from vanilla when not scrolling.
- In-game settings screen via the Mods list, plus an optional (unbound by default) key binding.

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614 (or compatible)
- **UniMixins / +unimixins-all** (required; the mod uses a Mixin to hook `GuiIngameForge.renderHotbar`). Already bundled in GTNH 2.8.4 and most modern 1.7.10 packs.
- Java 8 or newer (compatible with the Java 17 runtime used by GTNH)

## Installation

Drop `smoothhotbar-0.2.5-1.7.10.jar` into `mods/`. No server-side installation is needed.

## Configuration

Open **Mods -> Smooth Hotbar -> Config** to edit settings in game, or bind **Smooth Hotbar settings** under **Options -> Controls -> Smooth Hotbar** (no key is bound by default) to open the settings screen directly with a key press.

You can also edit `config/smoothhotbar.cfg` by hand:

| Key | Default | Meaning |
| --- | --- | --- |
| `enabled` | `true` | Turn smooth sliding on/off |
| `smoothness` | `60` | 0 = vanilla instant jump, 100 = slowest/smoothest slide |
| `debug` | `false` | Log frame positions to the FML client log (`[SH]` lines) |

Changes made in the GUI take effect immediately and are saved to `config/smoothhotbar.cfg`.

## AI disclosure

This project was built with generative AI assistance, and says so up front:

- **Code, documentation and build scripts** were written with the help of an AI coding assistant (DeepSeek model via WorkBuddy). The assistant authored the Java source, mixin config and build script from the author's requirements.
- **Human contribution:** the mod idea, feature requirements and design decisions (sliding selection frame, wrap-around only on edge-to-edge moves, fast-scroll adaptation, default-unbound key, display name), hands-on testing on a real Minecraft 1.7.10 / GTNH 2.8.4 client, bug reports and all release decisions. The author reviewed the behaviour of every released build and takes responsibility for it.
- **No AI-generated art:** the mod ships no textures, models, icons or sounds, and this repository and its release page use no AI-generated images.
- **No telemetry, no network access.**

## Credits and references

- Uses the public Forge 1.7.10 APIs (`GuiIngameForge`, `IModGuiFactory`, `KeyBinding`) and the UniMixins / GTNHMixins API (`IEarlyMixinLoader`). None of these libraries are bundled; only this mod's own classes are shipped.
- During development, decompiled Minecraft/Forge classes (`GuiIngame`, `GuiIngameForge`, `GuiScreen`, `KeyBinding`, `ScaledResolution`, ...) were read to learn the vanilla hotbar drawing code and SRG method names, and Angelica's mixin classes were read to confirm that this mod does not clash with its HUD caching. No code from Minecraft, Forge, Angelica or any other mod was copied into this project.
- Feature inspiration: the general idea of animating the hotbar selection comes from "smooth scrolling" style mods for other Minecraft versions. No code from those projects was used.
- The `dev.shwg` package prefix is a leftover from an earlier local prototype of the author and does not indicate affiliation with any other project or author.

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## Building from source

The project is plain Java 8 with no Gradle wrapper. Set up a classpath containing the Minecraft 1.7.10 SRG jar, Forge 1.7.10 universal jar, UniMixins, LWJGL 2.9.1 and log4j-api 2.0-beta9, put their semicolon-separated paths in `build/cp.txt` (or pass the `MC_SRG_JAR`, `FORGE_JAR`, `UNIMIXINS_JAR`, `LWJGL_JAR`, `LOG4J_JAR` environment variables), then run:

```bash
./build.sh
```

`lib/ConfigGuiFactory.class` is a prebuilt class file for the Forge mod-list settings button. It is shipped prebuilt because Forge 1.7.10's `IModGuiFactory` uses deobfuscated `GuiScreen` names while the SRG compile classpath uses `bdw`; `src/main/java/dev/shwg/smoothhotbar/ConfigGuiFactory.java` documents the intended source.

## License

MIT — see [LICENSE](LICENSE).
