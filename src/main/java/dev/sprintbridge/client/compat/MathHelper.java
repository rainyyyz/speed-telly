package dev.sprintbridge.client.compat;

/** The Yarn MathHelper calls used by the port, plus Java 8 stand-ins for Math.clamp. */
public final class MathHelper {
    private MathHelper() {}

    public static double clamp(double v, double min, double max) { return v < min ? min : v > max ? max : v; }
    public static float clamp(float v, float min, float max) { return v < min ? min : v > max ? max : v; }
    public static int clamp(int v, int min, int max) { return v < min ? min : v > max ? max : v; }
    public static long clamp(long v, long min, long max) { return v < min ? min : v > max ? max : v; }

    public static float wrapDegrees(float degrees) {
        float f = degrees % 360f;
        if (f >= 180f) f -= 360f;
        if (f < -180f) f += 360f;
        return f;
    }

    public static double wrapDegrees(double degrees) {
        double d = degrees % 360.0;
        if (d >= 180.0) d -= 360.0;
        if (d < -180.0) d += 360.0;
        return d;
    }

    public static float lerp(float delta, float start, float end) { return start + delta * (end - start); }
    public static double lerp(double delta, double start, double end) { return start + delta * (end - start); }

    /** Vanilla 1.8.9 sine table, so predicted rays match the crosshair ray. */
    public static float sin(float value) { return net.minecraft.util.MathHelper.sin(value); }
    public static float cos(float value) { return net.minecraft.util.MathHelper.cos(value); }
}
