package dev.sprintbridge.client.compat;

/** Yarn-style hit result. Entity and miss results use this class; blocks use BlockHitResult. */
public class HitResult {
    public enum Type { MISS, BLOCK, ENTITY }

    private final Type type;
    protected final Vec3d pos;

    public HitResult(Type type, Vec3d pos) { this.type = type; this.pos = pos; }

    public Type getType() { return type; }
    public Vec3d getPos() { return pos; }
}
