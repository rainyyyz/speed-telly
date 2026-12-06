package dev.sprintbridge.client;

import dev.sprintbridge.client.compat.BlockPos;
import dev.sprintbridge.client.compat.ClientPlayerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;

import java.util.Locale;
import java.util.Optional;

/** Development per-tick trace of an opener run (on with -Dsprintbridge.debugHooks=true). */
final class RunTrace {
    private static final boolean ENABLED = Boolean.getBoolean("sprintbridge.debugHooks");

    private RunTrace() {}

    static void tick(String stage, String step, ClientPlayerEntity p, boolean mainHeld) {
        if (!ENABLED || p == null) return;
        GameSettings o = Minecraft.getMinecraft().gameSettings;
        Optional<BlockPos> support = p.supportingBlockPos();
        SpeedTellyMod.LOG.info(String.format(Locale.ROOT,
                "[run] %s/%s pos=%.3f,%.3f,%.3f v=%.3f,%.3f,%.3f ground=%s support=%s step=%s under=%s yaw=%.1f pitch=%.1f keys=%s%s%s%s%s%s%s",
                stage, step, p.getX(), p.getY(), p.getZ(), p.getVelocity().x, p.getVelocity().y, p.getVelocity().z,
                p.isOnGround(), support.isPresent() ? support.get() : "none", p.getSteppingPos(), under(p), p.getYaw(), p.getPitch(),
                o.keyBindForward.isKeyDown() ? "W" : "", o.keyBindLeft.isKeyDown() ? "A" : "", o.keyBindBack.isKeyDown() ? "S" : "",
                o.keyBindRight.isKeyDown() ? "D" : "", o.keyBindJump.isKeyDown() ? "J" : "", o.keyBindSprint.isKeyDown() ? "R" : "", mainHeld ? " B" : ""));
    }

    /** Who ended the run: the first two callers outside this class and clear(). */
    static void cleared(String stage, int placed, boolean mainHeld, String useIssue, String clickBlocker) {
        if (!ENABLED) return;
        StackTraceElement[] stack = new Throwable().getStackTrace();
        StringBuilder callers = new StringBuilder();
        int shown = 0;
        for (StackTraceElement e : stack) {
            if (e.getClassName().equals(RunTrace.class.getName()) || "clear".equals(e.getMethodName())) continue;
            if (shown++ == 2) break;
            callers.append(e.getMethodName()).append(':').append(e.getLineNumber()).append(' ');
        }
        SpeedTellyMod.LOG.info("[run] cleared at {} placed={} mainHeld={} useIssue={} clickBlocker={} by {}", stage, placed, mainHeld,
                useIssue, clickBlocker, callers.toString().trim());
    }

    static void issue(String reason, int placed, String stage) {
        if (ENABLED) SpeedTellyMod.LOG.info("[run] issue at {} placed={}: {}", stage, placed, reason);
    }

    private static boolean watching;

    /** Start watching the first Classic use around its planned contact tick. */
    static void watch(boolean on, long tick, long contact, boolean sweeping, boolean backward, boolean held) {
        watching = ENABLED && on;
        if (watching) SpeedTellyMod.LOG.info("[use] tick={} contact={} sweep={} backward={} held={}",
                tick, contact, sweeping, backward, held);
    }

    /** Log where a watched first use stopped. Always returns false. */
    static boolean no(String where) {
        if (watching) SpeedTellyMod.LOG.info("[use]   -> {}", where);
        return false;
    }

    /** At a watched first use: the planned face against the real crosshair. */
    static void aim(String target, dev.sprintbridge.client.compat.HitResult crosshair, ClientPlayerEntity p) {
        if (!watching) return;
        String hit = crosshair == null ? "null" : crosshair.getType() + " at " + crosshair.getPos();
        if (crosshair instanceof dev.sprintbridge.client.compat.BlockHitResult) {
            dev.sprintbridge.client.compat.BlockHitResult b = (dev.sprintbridge.client.compat.BlockHitResult) crosshair;
            hit += " block=" + b.getBlockPos() + " side=" + b.getSide();
        }
        SpeedTellyMod.LOG.info(String.format(Locale.ROOT, "[use]   target=%s crosshair=%s eye=%s yaw=%.2f pitch=%.2f v=%s ground=%s",
                target, hit, p.getEyePos(), p.getYaw(), p.getPitch(), p.getVelocity(), p.isOnGround()));
    }

    /** Block names in the cells the feet overlap, one block down. */
    private static String under(ClientPlayerEntity p) {
        dev.sprintbridge.client.compat.Box bb = p.getBoundingBox();
        int y = (int) Math.floor(bb.minY - 1.0E-6);
        StringBuilder out = new StringBuilder("[");
        for (int x = (int) Math.floor(bb.minX); x <= (int) Math.floor(bb.maxX); x++) {
            for (int z = (int) Math.floor(bb.minZ); z <= (int) Math.floor(bb.maxZ); z++) {
                dev.sprintbridge.client.compat.BlockState state = p.getEntityWorld().getBlockState(new BlockPos(x, y, z));
                if (state.isAir()) continue;
                if (out.length() > 1) out.append(' ');
                out.append(x).append(',').append(y).append(',').append(z).append('=')
                        .append(net.minecraft.block.Block.blockRegistry.getNameForObject(state.getBlock()))
                        .append(state.getCollisionShape().getBoundingBoxes());
            }
        }
        return out.append(']').toString();
    }

    /** For a crosshair issue in the flat: the planned face and what the crosshair hit. */
    static void crosshair(BridgeAim.Face target, dev.sprintbridge.client.compat.HitResult hit) {
        if (!ENABLED) return;
        String seen = hit == null ? "null" : hit.getType() + " at " + hit.getPos();
        if (hit instanceof dev.sprintbridge.client.compat.BlockHitResult) {
            dev.sprintbridge.client.compat.BlockHitResult b = (dev.sprintbridge.client.compat.BlockHitResult) hit;
            seen += " block=" + b.getBlockPos() + " side=" + b.getSide();
        }
        SpeedTellyMod.LOG.info("[run] crosshair target={} {} hit={}", target == null ? "none" : target.anchor(),
                target == null ? "" : target.side(), seen);
    }

    /** The run stopped for want of a usable block stack: show the hotbar. */
    static void noBlocks(boolean switcher, dev.sprintbridge.client.compat.PlayerInventory inventory, int placed) {
        if (!ENABLED) return;
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < dev.sprintbridge.client.compat.PlayerInventory.getHotbarSize(); i++) {
            dev.sprintbridge.client.compat.ItemStack stack = inventory.getStack(i);
            if (i > 0) bar.append(' ');
            bar.append(i == inventory.getSelectedSlot() ? "[" : "").append(i).append(':')
                    .append(stack.isEmpty() ? "-" : (stack.isBlockItem() ? "block" : "item") + "x" + stack.getCount())
                    .append(i == inventory.getSelectedSlot() ? "]" : "");
        }
        SpeedTellyMod.LOG.info("[run] stopped: no usable block stack, switcher={} placed={} hotbar={}", switcher, placed, bar);
    }

    /** At the opener takeoff: what already occupies the cells the flat will fill. */
    static void flatCells(dev.sprintbridge.client.compat.ClientWorld world, BlockPos ledge,
                          dev.sprintbridge.client.compat.Direction outward) {
        if (!ENABLED) return;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i <= 5; i++) {
            BlockPos cell = ledge.offset(outward, i);
            dev.sprintbridge.client.compat.BlockState state = world.getBlockState(cell);
            out.append(' ').append(i).append('=').append(state.isAir() ? "air"
                    : String.valueOf(net.minecraft.block.Block.blockRegistry.getNameForObject(state.getBlock())));
        }
        SpeedTellyMod.LOG.info("[flat] takeoff ledge={} outward={} cells:{}", ledge, outward, out);
    }

    /** Every block the run placed, in order. */
    static void placedBlock(BlockPos pos, int count, String stage, boolean flat) {
        if (ENABLED) SpeedTellyMod.LOG.info("[flat] placed #{} at {} stage={} flatJump={}", count, pos, stage, flat);
    }
}
