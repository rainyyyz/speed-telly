# Speed Telly Mod — Forge 1.8.9 port (work in progress)

Unofficial port of [Speed Telly Mod](https://github.com/DanielAtiasYT/speed-telly) by **DanielAtias** to Minecraft Forge 1.8.9.
The original Fabric 1.21.11 version is on the `main` branch.

| Credits | |
| --- | --- |
| Original developer | DanielAtias |
| Playtester | GriGlow |
| Security guardian | aliaggah |
| Forge 1.8.9 port | rainyyyz |

**Status:** the opening 4b flat and chained speed tellies work in a dev client. Starting right at the edge and an occasional flat miss still need work. The settings screen is not ported yet.

This mod jumps, turns and places blocks for you. Most servers forbid that, so check the rules of the server you play on; using it there can get you banned.

## Use

Hold **B** to start with a 4b flat and go into speed tellies; hold **N** while bridging for more flats.
Start with about 4–5 blocks of runway before the edge: like the original, the opener makes a setup jump that
has to land back on the runway before the flat takes off. From a bottom slab at the edge it can start directly.

## Build

Needs a JDK 17 or 21 to run Gradle (Gradle downloads JDK 8 for compiling by itself).

- Windows PowerShell: `.\gradlew.bat build`
- Linux or macOS: `./gradlew build`

The mod is written to `build/libs/`. To start a dev client: `.\gradlew.bat runDevClient`.

## License

GPL-3.0-only, like the original. See [LICENSE](LICENSE), [NOTICE](NOTICE) and [CHANGES.md](CHANGES.md) for what changed in this port.
