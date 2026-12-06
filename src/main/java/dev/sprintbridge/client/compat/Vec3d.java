package dev.sprintbridge.client.compat;

import net.minecraft.util.Vec3;

/** Immutable double vector with the 1.21 Yarn Vec3d API used by the port. */
public final class Vec3d {
    public static final Vec3d ZERO = new Vec3d(0, 0, 0);
    public final double x, y, z;

    public Vec3d(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }

    public static Vec3d of(Vec3 v) { return new Vec3d(v.xCoord, v.yCoord, v.zCoord); }
    public Vec3 toMc() { return new Vec3(x, y, z); }
    public static Vec3d ofCenter(BlockPos pos) { return new Vec3d(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5); }
    public static Vec3d ofBottomCenter(BlockPos pos) { return new Vec3d(pos.getX() + .5, pos.getY(), pos.getZ() + .5); }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }

    public Vec3d add(Vec3d o) { return new Vec3d(x + o.x, y + o.y, z + o.z); }
    public Vec3d add(double dx, double dy, double dz) { return new Vec3d(x + dx, y + dy, z + dz); }
    public Vec3d subtract(Vec3d o) { return new Vec3d(x - o.x, y - o.y, z - o.z); }
    public Vec3d subtract(double dx, double dy, double dz) { return new Vec3d(x - dx, y - dy, z - dz); }
    public Vec3d multiply(double f) { return new Vec3d(x * f, y * f, z * f); }
    public Vec3d multiply(double fx, double fy, double fz) { return new Vec3d(x * fx, y * fy, z * fz); }
    public Vec3d multiply(Vec3d o) { return new Vec3d(x * o.x, y * o.y, z * o.z); }
    public Vec3d negate() { return new Vec3d(-x, -y, -z); }

    public double dotProduct(Vec3d o) { return x * o.x + y * o.y + z * o.z; }
    public Vec3d crossProduct(Vec3d o) { return new Vec3d(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x); }
    public double lengthSquared() { return x * x + y * y + z * z; }
    public double length() { return Math.sqrt(lengthSquared()); }
    public double horizontalLengthSquared() { return x * x + z * z; }
    public double horizontalLength() { return Math.sqrt(horizontalLengthSquared()); }
    public double squaredDistanceTo(Vec3d o) { return subtract(o).lengthSquared(); }
    public double squaredDistanceTo(double ox, double oy, double oz) { return squaredDistanceTo(new Vec3d(ox, oy, oz)); }
    public double distanceTo(Vec3d o) { return Math.sqrt(squaredDistanceTo(o)); }

    /** Same threshold as Yarn: shorter vectors normalize to zero. */
    public Vec3d normalize() {
        double length = length();
        return length < 1.0E-5 ? ZERO : new Vec3d(x / length, y / length, z / length);
    }

    public double getComponentAlongAxis(Direction.Axis axis) { return axis.choose(x, y, z); }

    public Vec3d withAxis(Direction.Axis axis, double value) {
        switch (axis) {
            case X: return new Vec3d(value, y, z);
            case Y: return new Vec3d(x, value, z);
            default: return new Vec3d(x, y, value);
        }
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vec3d)) return false;
        Vec3d v = (Vec3d) o;
        return Double.compare(v.x, x) == 0 && Double.compare(v.y, y) == 0 && Double.compare(v.z, z) == 0;
    }

    @Override public int hashCode() {
        long h = Double.doubleToLongBits(x);
        h = 31 * h + Double.doubleToLongBits(y);
        h = 31 * h + Double.doubleToLongBits(z);
        return (int) (h ^ (h >>> 32));
    }

    @Override public String toString() { return "(" + x + ", " + y + ", " + z + ")"; }
}
