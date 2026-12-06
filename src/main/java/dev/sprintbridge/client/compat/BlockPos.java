package dev.sprintbridge.client.compat;

/** Immutable block position with the 1.21 Yarn BlockPos API used by the port. */
public final class BlockPos {
    private final int x, y, z;

    public BlockPos(int x, int y, int z) { this.x = x; this.y = y; this.z = z; }

    public static BlockPos of(net.minecraft.util.BlockPos pos) { return new BlockPos(pos.getX(), pos.getY(), pos.getZ()); }
    public net.minecraft.util.BlockPos toMc() { return new net.minecraft.util.BlockPos(x, y, z); }

    public static BlockPos ofFloored(double x, double y, double z) {
        return new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }
    public static BlockPos ofFloored(Vec3d v) { return ofFloored(v.x, v.y, v.z); }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getZ() { return z; }

    public BlockPos add(int dx, int dy, int dz) { return dx == 0 && dy == 0 && dz == 0 ? this : new BlockPos(x + dx, y + dy, z + dz); }
    public BlockPos subtract(BlockPos o) { return new BlockPos(x - o.x, y - o.y, z - o.z); }
    public BlockPos up() { return up(1); }
    public BlockPos up(int n) { return add(0, n, 0); }
    public BlockPos down() { return down(1); }
    public BlockPos down(int n) { return add(0, -n, 0); }
    public BlockPos offset(Direction d) { return offset(d, 1); }
    public BlockPos offset(Direction d, int n) { return add(d.getOffsetX() * n, d.getOffsetY() * n, d.getOffsetZ() * n); }
    public BlockPos offset(Direction.Axis axis, int n) {
        switch (axis) {
            case X: return add(n, 0, 0);
            case Y: return add(0, n, 0);
            default: return add(0, 0, n);
        }
    }
    public BlockPos toImmutable() { return this; }
    public int getComponentAlongAxis(Direction.Axis axis) { return axis.choose(x, y, z); }
    public Vec3d toCenterPos() { return Vec3d.ofCenter(this); }

    /** Yarn 1.21 measures from the block center. */
    public double getSquaredDistance(Vec3d p) {
        double dx = x + .5 - p.x, dy = y + .5 - p.y, dz = z + .5 - p.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public int compareTo(BlockPos o) {
        if (y != o.y) return Integer.compare(y, o.y);
        if (z != o.z) return Integer.compare(z, o.z);
        return Integer.compare(x, o.x);
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlockPos)) return false;
        BlockPos p = (BlockPos) o;
        return p.x == x && p.y == y && p.z == z;
    }

    @Override public int hashCode() { return (y + z * 31) * 31 + x; }

    @Override public String toString() { return "BlockPos{x=" + x + ", y=" + y + ", z=" + z + "}"; }
}
