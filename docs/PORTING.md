# Porting notes: 1.21.11 Fabric → 1.8.9 Forge

The original code is on the `main` branch (`git show main:src/main/java/dev/sprintbridge/client/<File>.java`).
The port keeps the original logic and names. Only the Minecraft API calls and the Java 9+ syntax change.

## The compat layer

`dev.sprintbridge.client.compat` re-creates the Yarn 1.21 types the mod uses on top of 1.8.9.
Ported code imports these **instead of** `net.minecraft.*`:

| 1.21 Yarn import | Port import (`dev.sprintbridge.client.compat.*`) |
| --- | --- |
| `net.minecraft.util.math.Vec3d` | `Vec3d` (same methods, `x/y/z` fields) |
| `net.minecraft.util.math.Box` | `Box` (same methods, `minX..maxZ` fields, `Box.raycast`) |
| `net.minecraft.util.math.BlockPos` | `BlockPos` (own immutable type; `toMc()`/`of()` convert) |
| `net.minecraft.util.math.Direction` (+ `Axis`, `AxisDirection`) | `Direction` |
| `net.minecraft.util.math.MathHelper` | `MathHelper` (`clamp`, `wrapDegrees`, `lerp`) |
| `net.minecraft.util.hit.HitResult` / `BlockHitResult` | `HitResult` / `BlockHitResult` |
| `net.minecraft.client.network.ClientPlayerEntity` | `ClientPlayerEntity` (wrapper; `.mc` is the EntityPlayerSP) |
| `net.minecraft.client.world.ClientWorld` | `ClientWorld` (wrapper; `.mc` is the WorldClient) |
| `net.minecraft.client.MinecraftClient` | `MinecraftClient` (fields become methods, see below) |
| `net.minecraft.item.ItemStack` | `ItemStack` (null-safe; `.mc` is the 1.8.9 stack) |
| `net.minecraft.entity.player.PlayerInventory` | `PlayerInventory` |
| `net.minecraft.block.BlockState` | `BlockState` (carries world + pos) |
| `net.minecraft.util.shape.VoxelShape` | `VoxelShape` (local boxes) |

## Call rewrites

| 1.21 | Port |
| --- | --- |
| `client.player`, `client.world`, `client.options`, `client.currentScreen`, `client.crosshairTarget` | `client.player()`, `client.world()`, `client.options()`, `client.currentScreen()`, `client.crosshairTarget()` |
| `client.gameRenderer.updateCrosshairTarget(1)` | `client.updateCrosshairTarget()` |
| `((ClientUseAccessor) client).sprintbridge$use()` | `client.doItemUse()` |
| `client.interactionManager.isBreakingBlock()` | `client.isBreakingBlock()` |
| `client.getRenderTickCounter().getTickProgress(false)` | the `partialTicks` passed to `frameLook` |
| `options.forwardKey/backKey/leftKey/rightKey/jumpKey/sprintKey/useKey` | `options.keyBindForward/keyBindBack/keyBindLeft/keyBindRight/keyBindJump/keyBindSprint/keyBindUseItem` |
| **`KeyBinding.isPressed()`** (held) | **`KeyBinding.isKeyDown()`** |
| **`KeyBinding.wasPressed()`** (consume one press) | **`KeyBinding.isPressed()`** |
| `key.getBoundKeyTranslationKey()` | `GameSettings.getKeyDisplayString(key.getKeyCode())` |
| `player.supportingBlockPos` (field) | `player.supportingBlockPos()` (method) |
| `player.getAttributeValue(EntityAttributes.MOVEMENT_SPEED)` | `player.getMovementSpeed()` |
| `player.getAttributeValue(EntityAttributes.JUMP_STRENGTH)` | `player.getJumpStrength()` |
| `floor.getJumpVelocityMultiplier()` | `1.0` (no honey in 1.8.9) |
| `world.getBlockState(p).getBlock().getSlipperiness()` | `world.getBlockState(p).getSlipperiness()` |
| `state.getCollisionShape(world, pos)` | `state.getCollisionShape()` |
| `state.getOutlineShape(world, pos, ShapeContext.of(player))` | `state.getOutlineShape()` |
| `Block.isShapeFullCube(shape)` | `shape.isFullCube()` |
| `state.getBlock() instanceof SlabBlock && state.get(SlabBlock.TYPE) == SlabType.BOTTOM` | `state.isBottomSlab()` |
| `world.raycast(new RaycastContext(a, b, OUTLINE, NONE, player))` | `world.raycast(a, b)` |
| `world.isSpaceEmpty(player, box)` | `world.isSpaceEmpty(player, box)` |
| `Entity.adjustMovementForCollisions(player, v, box, world, List.of())` | `ClientPlayerEntity.adjustMovementForCollisions(player, v, box, world)` |
| `stack.getItem() instanceof BlockItem` | `stack.isBlockItem()` |
| `new ItemPlacementContext(player, Hand.MAIN_HAND, stack, hit).getBlockPos()` | `Placement.destination(world, hit)` |
| `BlockItem.getPlacementState(context) != null` (placement allowed) | `Placement.canPlace(player, world, hit)` |
| `player.getAbilities().flying / creativeMode / allowModifyWorld` | same names on the `Abilities` snapshot |
| `stack.canPlaceOn(new CachedBlockPosition(world, pos, false))` | `stack.canPlaceOn(world.getBlockState(pos).getBlock())` |
| `com.mojang.logging.LogUtils.getLogger()` | `SpeedTellyMod.LOG` |
| `Math.clamp(v, a, b)` (Java 21) | `MathHelper.clamp(v, a, b)` |

## Java 8 syntax

- `record R(A a, B b)` → `static final class R` (nested) or `final class R` (top level) with `final` fields,
  a constructor, accessor methods with the **same names** (`a()`, `b()`), and `equals`/`hashCode`/`toString`
  when the record is compared, hashed or printed. Compact constructors become normal constructor code.
- `var` → the explicit type.
- `switch` expressions (`case X -> v`) → a `switch` statement or a ternary chain. Keep the default/throw behavior.
- `x instanceof Foo foo` → `x instanceof Foo` followed by a cast.
- `List.of(...)` → `Collections.emptyList()` / `Arrays.asList(...)` / `Collections.singletonList(...)`.
- `Files.readString/writeString` → `new String(Files.readAllBytes(p), UTF_8)` / `Files.write(p, s.getBytes(UTF_8))`.
- `Math.clamp` → `MathHelper.clamp`.
- `ThreadLocalRandom.current().nextDouble(a, b)` and `nextInt(a, b)` exist in Java 8; keep them.

## Behaviour notes

- Rotation vectors use the 1.8.9 sine table (`ClientPlayerEntity.getRotationVector`), so predicted rays match
  the vanilla crosshair ray.
- `supportingBlockPos()` is rebuilt from collision boxes (empty while airborne, closest supporting block otherwise).
- Collision prediction resolves Y, then X, then Z, like 1.8.9 `Entity.moveEntity`.
- There is no off hand; `getOffHandStack()` is always empty.
- `UseClick` presses the vanilla use binding through `KeyBinding.setKeyBindState`/`onTick`, the same path a real
  mouse event takes. The 1.21 Win32 message injection is not ported.
