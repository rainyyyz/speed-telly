package dev.sprintbridge.client;

import dev.sprintbridge.client.compat.BlockHitResult;
import dev.sprintbridge.client.compat.BlockPos;
import dev.sprintbridge.client.compat.ClientPlayerEntity;
import dev.sprintbridge.client.compat.ClientWorld;
import dev.sprintbridge.client.compat.Direction;
import dev.sprintbridge.client.compat.HitResult;
import dev.sprintbridge.client.compat.Vec3d;

import java.util.Set;

/** Pitch-only targeting along the placement heading. The actual use still uses the vanilla crosshair. */
final class BridgeAim {
    private final BlockPos ledge;
    private final Direction outward;
    private final Vec3d back;

    BridgeAim(BlockPos ledge, Direction outward, Vec3d back) {
        this.ledge = ledge;
        this.outward = outward;
        this.back = back;
    }

    BlockPos ledge() { return ledge; }
    Direction outward() { return outward; }
    Vec3d back() { return back; }

    // Three blocks of travel plus half of the last block, measured from the takeoff center.
    static final double CLASSIC_FRONT_EDGE = 3.5;
    private static final double[] SIDE_HEIGHTS = {0.55, 0.85, 0.25, 0.96};
    private static final double[] TOP_DEPTHS = {0.5, 0.15, 0.85, 0.03, 0.97};

    static final class Face {
        private final BlockPos anchor;
        private final Direction side;

        Face(BlockPos anchor, Direction side) {
            this.anchor = anchor;
            this.side = side;
        }

        BlockPos anchor() { return anchor; }
        Direction side() { return side; }

        BlockPos destination() { return anchor.offset(side); }

        boolean matches(BlockHitResult hit) {
            return hit != null && hit.getType() == HitResult.Type.BLOCK
                    && anchor.equals(hit.getBlockPos()) && hit.getSide() == side;
        }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Face)) return false;
            Face other = (Face) o;
            return anchor.equals(other.anchor) && side == other.side;
        }

        @Override public int hashCode() { return anchor.hashCode() * 31 + side.hashCode(); }

        @Override public String toString() { return "Face[anchor=" + anchor + ", side=" + side + "]"; }
    }

    Face flatFace(int index) { return new Face(ledge.offset(outward, index), outward); }

    // Two supports below a level row of three, rising one block over the jump.
    Face flatSpeedFace(int index) {
        BlockPos first = ledge.offset(outward);
        BlockPos second = first.offset(outward);
        switch (index) {
            case 0: return new Face(ledge, outward);
            case 1: return new Face(first, Direction.UP);
            case 2: return new Face(first, outward);
            case 3: return new Face(second, Direction.UP);
            case 4: return new Face(second.up(), outward);
            default: throw new IllegalArgumentException("Flat speed placement index " + index);
        }
    }

    // Five blocks observed on a normal speed, relative to the takeoff ledge.
    Face speedFace(int index) {
        BlockPos first = ledge.offset(outward);
        switch (index) {
            case 0: return new Face(ledge, outward);
            case 1: return new Face(first, Direction.UP);
            case 2: return new Face(first.up(), outward);
            case 3: return new Face(first.up().offset(outward), outward);
            case 4: return new Face(first.up().offset(outward), Direction.UP);
            default: throw new IllegalArgumentException("Speed placement index " + index);
        }
    }

    boolean needsCenterBlock(Set<BlockPos> placed) {
        if (placed.size() != 4) return false;
        for (int i = 0; i < 4; i++) {
            if (!placed.contains(speedFace(i).destination())) return false;
        }
        return true;
    }

    float pitch(ClientWorld world, ClientPlayerEntity player, Face target, Vec3d heading, double preferred) {
        return pitch(world, player, target, heading, preferred, Float.NaN);
    }

    float pitch(ClientWorld world, ClientPlayerEntity player, Face target, Vec3d heading, double preferred, float currentPitch) {
        return pitch(world, player, player.getEyePos(), target, heading, preferred, currentPitch);
    }

    float pitch(ClientWorld world, ClientPlayerEntity player, Vec3d eye, Face target, Vec3d heading, double preferred, float currentPitch) {
        float closest = Float.NaN;
        Vec3d outer = Vec3d.ofCenter(target.anchor()).add(outward.getDoubleVector().multiply(0.5));
        double reach = player.getBlockInteractionRange();
        boolean top = target.side() == Direction.UP;
        double[] fractions = top ? TOP_DEPTHS : SIDE_HEIGHTS;
        for (int index = -1; index < fractions.length; index++) {
            double fraction = index < 0 ? preferred : fractions[index];
            Vec3d point = top ? outer.subtract(outward.getDoubleVector().multiply(fraction)) : outer;
            double run = outward.getAxis() == Direction.Axis.X ? (point.x - eye.x) / heading.x : (point.z - eye.z) / heading.z;
            if (!(run > 0 && run < reach)) continue;
            double rise = target.anchor().getY() + (top ? 1 : fraction) - eye.y;
            Vec3d ray = heading.multiply(run).add(0, rise, 0);
            if (ray.lengthSquared() > reach * reach) continue;
            BlockHitResult hit = world.raycast(eye, eye.add(ray.normalize().multiply(reach)));
            if (target.matches(hit)) {
                float pitch = (float) Math.toDegrees(Math.atan2(-rise, run));
                if (!Float.isFinite(currentPitch)) return pitch;
                if (!Float.isFinite(closest) || Math.abs(pitch-currentPitch) < Math.abs(closest-currentPitch)) closest = pitch;
            }
        }
        return closest;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BridgeAim)) return false;
        BridgeAim other = (BridgeAim) o;
        return ledge.equals(other.ledge) && outward == other.outward && back.equals(other.back);
    }

    @Override public int hashCode() { return (ledge.hashCode() * 31 + outward.hashCode()) * 31 + back.hashCode(); }
}
