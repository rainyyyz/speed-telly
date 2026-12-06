package dev.sprintbridge.client.compat;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;

import java.util.List;

/** Yarn-style client world. One wrapper per WorldClient, so identity comparisons keep working. */
public final class ClientWorld {
    private static ClientWorld cached;
    public final WorldClient mc;

    private ClientWorld(WorldClient mc) { this.mc = mc; }

    public static ClientWorld of(WorldClient world) {
        if (world == null) return null;
        if (cached == null || cached.mc != world) cached = new ClientWorld(world);
        return cached;
    }

    public BlockState getBlockState(BlockPos pos) {
        net.minecraft.util.BlockPos p = pos.toMc();
        return new BlockState(mc, p, mc.getBlockState(p));
    }

    /** Outline-shape ray without fluids (RaycastContext OUTLINE / NONE). Never null. */
    public BlockHitResult raycast(Vec3d from, Vec3d to) {
        MovingObjectPosition hit = mc.rayTraceBlocks(from.toMc(), to.toMc(), false, false, false);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            Vec3d d = from.subtract(to);
            return BlockHitResult.createMissed(to, facing(d), BlockPos.ofFloored(to));
        }
        BlockPos pos = BlockPos.of(hit.getBlockPos());
        boolean inside = false;
        for (Box box : getBlockState(pos).getOutlineShape().getBoundingBoxes()) {
            if (box.offset(pos).contains(from)) inside = true;
        }
        return new BlockHitResult(Vec3d.of(hit.hitVec), Direction.of(hit.sideHit), pos, inside);
    }

    /** No block collision boxes (and no hard entities) inside the box. */
    public boolean isSpaceEmpty(ClientPlayerEntity entity, Box box) {
        return mc.getCollidingBoundingBoxes(entity == null ? null : entity.mc, box.toMc()).isEmpty();
    }

    /** Block collision boxes only, world coordinates. */
    public List<AxisAlignedBB> blockCollisions(Box box) {
        return mc.getCollisionBoxes(box.toMc());
    }

    private static Direction facing(Vec3d d) {
        Direction best = Direction.NORTH;
        double most = Double.NEGATIVE_INFINITY;
        for (Direction dir : Direction.values()) {
            double dot = d.dotProduct(dir.getDoubleVector());
            if (dot > most) { most = dot; best = dir; }
        }
        return best;
    }
}
