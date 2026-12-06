# Changes in the Forge 1.8.9 port

This branch (`forge-1.8.9`) is an unofficial port of Speed Telly Mod 1.6.28 by DanielAtias.
The original Fabric 1.21.11 code is on the `main` branch.

## 2026-12-06 — rainyyyz

- Replaced the Fabric Loom build with a Forge 1.8.9 build (Java 8, MCP `stable_22`, Mixin 0.7).
- Moved the game-independent logic (`dev.sprintbridge.core`) into the main source set, unchanged.
- Removed the Fabric client code; it will be ported to Forge piece by piece.
- Removed the credits screen (Up Arrow), its signed artwork, the Nunito font and the release verification files.
- Replaced WARNING.md and TERMS.md (which describe the Up Arrow credits screen) with a short warning and credits table in the README.
- Converted the language file to the 1.8.9 `.lang` format.
