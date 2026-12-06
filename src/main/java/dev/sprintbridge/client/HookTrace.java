package dev.sprintbridge.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Development check for the hook wiring. Enabled with -Dsprintbridge.debugHooks=true
 * (runClient sets it). While a run is armed it logs, once per second, how many ticks and
 * frames passed, how often movement keys were queried, and the hook order of the last tick.
 */
final class HookTrace {
    private static final boolean ENABLED = Boolean.getBoolean("sprintbridge.debugHooks");
    private static final String EXPECTED = "[queueUse, finishUse, nextInputs]";

    private static boolean active;
    private static int ticks, frames, keyQueries;
    private static List<String> current = new ArrayList<String>();
    private static List<String> last = new ArrayList<String>();

    private HookTrace() {}

    static void tickStart(boolean held) {
        if (!ENABLED) return;
        last = current;
        current = new ArrayList<String>();
        if (!held) {
            if (active) SpeedTellyMod.LOG.info("[hooks] run disarmed");
            active = false;
            ticks = frames = keyQueries = 0;
            return;
        }
        active = true;
        if (++ticks % 20 == 0) {
            String order = last.toString();
            String verdict = finishUseSeen(order) ? "ok" : "unexpected";
            SpeedTellyMod.LOG.info("[hooks] ticks={} frames={} keyQueries={} order={} ({})",
                    ticks, frames, keyQueries, order, verdict);
        }
    }

    /** finishUse is skipped on ticks where runTick returns before input handling. */
    private static boolean finishUseSeen(String order) {
        return EXPECTED.equals(order) || "[queueUse, nextInputs]".equals(order);
    }

    static void hook(String name) {
        if (ENABLED) current.add(name);
    }

    static void frame() {
        if (ENABLED && active) frames++;
    }

    static void keyQuery() {
        if (ENABLED && active) keyQueries++;
    }
}
