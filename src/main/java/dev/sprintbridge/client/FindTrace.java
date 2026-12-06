package dev.sprintbridge.client;

import dev.sprintbridge.client.compat.BlockHitResult;
import dev.sprintbridge.client.compat.BlockPos;
import dev.sprintbridge.client.compat.Direction;
import dev.sprintbridge.client.compat.Vec3d;
import dev.sprintbridge.client.compat.VoxelShape;

/**
 * Development diagnostics for OpeningLedge.find (on with -Dsprintbridge.debugHooks=true).
 * When no attachment face is found it logs why each candidate ray was rejected, with one example each.
 */
final class FindTrace {
    private static final boolean ENABLED = Boolean.getBoolean("sprintbridge.debugHooks");
    private static final FindTrace OFF = new FindTrace(null);

    private final String header;
    private int tooFar, wrongFace, offTarget, notPlaceable;
    private String farExample, faceExample, targetExample, placeExample;

    private FindTrace(String header) { this.header = header; }

    static FindTrace start(BlockPos ledge, Direction outward, Vec3d eye, float backYaw, boolean live, double reach, VoxelShape shape) {
        if (!ENABLED) return OFF;
        return new FindTrace("ledge=" + ledge + " outward=" + outward + " eye=" + eye + " backYaw=" + backYaw
                + " live=" + live + " reach=" + reach + " boxes=" + shape.getBoundingBoxes());
    }

    void tooFar(Vec3d target) {
        if (this == OFF) return;
        if (tooFar++ == 0) farExample = "target=" + target;
    }

    void wrongFace(Vec3d target, BlockHitResult hit) {
        if (this == OFF) return;
        if (wrongFace++ == 0) faceExample = "target=" + target + " hit=" + describe(hit);
    }

    void offTarget(Vec3d target, BlockHitResult hit) {
        if (this == OFF) return;
        if (offTarget++ == 0) targetExample = "target=" + target + " hit=" + describe(hit)
                + " dist2=" + hit.getPos().squaredDistanceTo(target);
    }

    void notPlaceable(Vec3d target, BlockHitResult hit, BlockPos destination) {
        if (this == OFF) return;
        if (notPlaceable++ == 0) placeExample = "target=" + target + " hit=" + describe(hit) + " destination=" + destination;
    }

    void report() {
        if (this == OFF) return;
        SpeedTellyMod.LOG.info("[find] no face: {} | tooFar={} {} | wrongFace={} {} | offTarget={} {} | notPlaceable={} {}",
                header, tooFar, farExample, wrongFace, faceExample, offTarget, targetExample, notPlaceable, placeExample);
    }

    private static String describe(BlockHitResult hit) {
        return hit == null ? "null" : hit.getType() + " " + hit.getBlockPos() + " " + hit.getSide() + " at " + hit.getPos();
    }
}
