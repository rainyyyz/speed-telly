package dev.sprintbridge.client.compat;

import net.minecraft.util.EnumFacing;

/** Yarn 1.21 Direction API on top of EnumFacing. Same constant order (D, U, N, S, W, E). */
public enum Direction {
    DOWN(0, -1, 0, Axis.Y, AxisDirection.NEGATIVE, -1),
    UP(0, 1, 0, Axis.Y, AxisDirection.POSITIVE, -1),
    NORTH(0, 0, -1, Axis.Z, AxisDirection.NEGATIVE, 2),
    SOUTH(0, 0, 1, Axis.Z, AxisDirection.POSITIVE, 0),
    WEST(-1, 0, 0, Axis.X, AxisDirection.NEGATIVE, 1),
    EAST(1, 0, 0, Axis.X, AxisDirection.POSITIVE, 3);

    public enum AxisDirection { POSITIVE, NEGATIVE;
        public int offset() { return this == POSITIVE ? 1 : -1; }
    }

    public enum Axis {
        X, Y, Z;
        public boolean isHorizontal() { return this != Y; }
        public boolean isVertical() { return this == Y; }
        public double choose(double x, double y, double z) { return this == X ? x : this == Y ? y : z; }
        public int choose(int x, int y, int z) { return this == X ? x : this == Y ? y : z; }
    }

    private static final Direction[] HORIZONTAL = {SOUTH, WEST, NORTH, EAST};

    private final int dx, dy, dz, horizontal;
    private final Axis axis;
    private final AxisDirection direction;

    Direction(int dx, int dy, int dz, Axis axis, AxisDirection direction, int horizontal) {
        this.dx = dx; this.dy = dy; this.dz = dz;
        this.axis = axis; this.direction = direction; this.horizontal = horizontal;
    }

    public int getOffsetX() { return dx; }
    public int getOffsetY() { return dy; }
    public int getOffsetZ() { return dz; }
    public Axis getAxis() { return axis; }
    public AxisDirection getDirection() { return direction; }
    public Vec3d getDoubleVector() { return new Vec3d(dx, dy, dz); }
    public int getHorizontalQuarterTurns() { return horizontal; }

    public Direction getOpposite() {
        switch (this) {
            case DOWN: return UP;
            case UP: return DOWN;
            case NORTH: return SOUTH;
            case SOUTH: return NORTH;
            case WEST: return EAST;
            default: return WEST;
        }
    }

    public Direction rotateYClockwise() {
        switch (this) {
            case NORTH: return EAST;
            case EAST: return SOUTH;
            case SOUTH: return WEST;
            case WEST: return NORTH;
            default: throw new IllegalStateException("Unable to rotate " + this);
        }
    }

    public Direction rotateYCounterclockwise() { return rotateYClockwise().getOpposite(); }

    /** South = 0, west = 90, north = 180, east = 270, like Yarn. */
    public float getPositiveHorizontalDegrees() { return (horizontal & 3) * 90f; }

    public static Direction fromHorizontalDegrees(double degrees) {
        return HORIZONTAL[(int) Math.floor(degrees / 90.0 + 0.5) & 3];
    }

    public static Direction from(Axis axis, AxisDirection dir) {
        for (Direction d : values()) if (d.axis == axis && d.direction == dir) return d;
        throw new IllegalArgumentException(axis + " " + dir);
    }

    public static Direction of(EnumFacing facing) { return values()[facing.getIndex()]; }
    public EnumFacing toMc() { return EnumFacing.getFront(ordinal()); }
}
