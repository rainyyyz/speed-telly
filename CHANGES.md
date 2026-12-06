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

## 2026-12-06 — rainyyyz (hooks)

- Added Forge 1.8.9 hooks with the same entry points and order as the original:
  `Minecraft.runTick` start / after `sendClickBlockToController` / end, `KeyBinding.isKeyDown`,
  and `EntityRenderer.updateCameraAndRender` (mouse look and per-frame sampling).
- Added `SprintBridge` with the keybindings, preferences and run arming. The bridging logic itself is not ported yet.
- Added `HookTrace`, a dev-only log of the hook order (`-Dsprintbridge.debugHooks=true`, on in the dev client).
- Added the `runDevClient` Gradle task, because Loom 0.10's `runClient` fails Gradle 8 task validation.

## 2026-12-06 — rainyyyz (bridging logic)

- Ported the bridging logic: `SprintBridge`, `OpeningLedge`, `LandingPreview`, `SpeedFinish`, `FlatStrokePlanner`,
  `BridgeAim`, `FlatBridge`, `ClassicRebound`, `BlockStackCycle` and `UseClick`.
- Added the `dev.sprintbridge.client.compat` layer, which re-creates the 1.21 Yarn types the logic uses on top of
  1.8.9 (see `docs/PORTING.md`), including a rebuilt `supportingBlockPos` and 1.8.9 collision order.
- `UseClick` presses the vanilla Use binding through `KeyBinding.setKeyBindState`/`onTick`; the 1.21 Win32
  message path is not ported.
- The settings screen is not ported yet; the Right Shift binding does nothing for now.

## 2026-12-06 — rainyyyz (first in-game fixes)

- `supportingBlockPos` now looks at the footprint before the last horizontal move, like Yarn. The opener no longer
  aims at an air block after landing at the end of the runway.
- Turns now keep `rotationYawHead` with the yaw, because the 1.8.9 crosshair ray follows the head yaw. The first
  Classic use after the opening flat now hits its face.
- Added dev-client traces (`FindTrace`, `RunTrace`), off outside `runDevClient`.
- Tested in a dev client (creative, superflat): opening 4b flat followed by 50 chained speed tellies.

## 2026-12-06 — rainyyyz (settings screens)

- Ported the settings screen (Right Shift, or the "·" button in Controls) and the preset screen to 1.8.9 GUI
  classes, with the same options and layout. The Credits button is gone with the credits screen; the
  "By DanielAtias" heading stays. Labels use the vanilla font, since 1.8.9 cannot load the Nunito TTF.
- Presets are read with Gson 2.2.4 and rebuilt through the `Settings` constructor, so a missing turn amount
  still gets its default.
