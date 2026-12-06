package dev.sprintbridge.client.compat;

import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;

import java.util.List;

/** Axis-aligned box with the 1.21 Yarn Box API used by the port. */
public final class Box {
    public final double minX, minY, minZ, maxX, maxY, maxZ;

    public Box(double x1, double y1, double z1, double x2, double y2, double z2) {
        minX = Math.min(x1, x2); minY = Math.min(y1, y2); minZ = Math.min(z1, z2);
        maxX = Math.max(x1, x2); maxY = Math.max(y1, y2); maxZ = Math.max(z1, z2);
    }

    public Box(BlockPos pos) { this(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1); }

    public static Box of(AxisAlignedBB bb) { return new Box(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ); }
    public AxisAlignedBB toMc() { return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ); }

    public Box offset(Vec3d v) { return offset(v.x, v.y, v.z); }
    public Box offset(double x, double y, double z) { return new Box(minX + x, minY + y, minZ + z, maxX + x, maxY + y, maxZ + z); }
    public Box offset(BlockPos p) { return offset(p.getX(), p.getY(), p.getZ()); }

    /** Grows every side by the given amount (Yarn expand). */
    public Box expand(double x, double y, double z) { return new Box(minX - x, minY - y, minZ - z, maxX + x, maxY + y, maxZ + z); }
    public Box expand(double v) { return expand(v, v, v); }
    public Box contract(double v) { return expand(-v); }

    public Vec3d getCenter() { return new Vec3d((minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2); }
    public double getLengthX() { return maxX - minX; }
    public double getLengthY() { return maxY - minY; }
    public double getLengthZ() { return maxZ - minZ; }

    public double getMin(Direction.Axis axis) { return axis.choose(minX, minY, minZ); }
    public double getMax(Direction.Axis axis) { return axis.choose(maxX, maxY, maxZ); }

    public boolean intersects(Box o) {
        return minX < o.maxX && maxX > o.minX && minY < o.maxY && maxY > o.minY && minZ < o.maxZ && maxZ > o.minZ;
    }

    public boolean contains(Vec3d p) {
        return p.x >= minX && p.x < maxX && p.y >= minY && p.y < maxY && p.z >= minZ && p.z < maxZ;
    }

    /** Nearest hit of the segment against the local boxes placed at pos, or null. */
    public static BlockHitResult raycast(List<Box> boxes, Vec3d from, Vec3d to, BlockPos pos) {
        BlockHitResult best = null;
        double bestDistance = Double.POSITIVE_INFINITY;
        for (Box box : boxes) {
            MovingObjectPosition hit = box.offset(pos).toMc().calculateIntercept(from.toMc(), to.toMc());
            if (hit == null) continue;
            Vec3d at = Vec3d.of(hit.hitVec);
            double distance = from.squaredDistanceTo(at);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = new BlockHitResult(at, Direction.of(hit.sideHit), pos, false);
            }
        }
        return best;
    }

    @Override public String toString() {
        return "Box[" + minX + ", " + minY + ", " + minZ + " -> " + maxX + ", " + maxY + ", " + maxZ + "]";
    }
}
