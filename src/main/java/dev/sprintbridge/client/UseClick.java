package dev.sprintbridge.client;

import dev.sprintbridge.client.compat.MinecraftClient;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Mouse;

/**
 * One short press of the vanilla Use Item / Place Block binding.
 *
 * <p>1.21 delivered the press through GLFW (and a Win32 window message for the right button).
 * 1.8.9 reads mouse buttons inside runTick and turns each event into
 * {@code KeyBinding.setKeyBindState(code, down)} plus {@code KeyBinding.onTick(code)} on press.
 * This class drives the binding through that same path, so vanilla handles the click exactly as
 * it handles a real one. A physical press of the same button always takes priority.
 */
final class UseClick {
    private static final int NONE = Integer.MIN_VALUE;
    private static int down = NONE;
    private static boolean physicalTakeover;
    private static long releaseAt;
    private static String blocker;
    static String lastBlocker() { return blocker; }

    private static boolean blocked(String reason) {
        blocker = reason;
        return false;
    }

    private UseClick() {}

    static boolean press(MinecraftClient client) {
        release(client);
        KeyBinding use = client.options().keyBindUseItem;
        if (client.currentScreen() != null || client.getOverlay() != null || !client.isWindowFocused())
            return blocked("Game window could not accept input");
        int code = use.getKeyCode();
        if (code == 0) return blocked("Use Item/Place Block is unbound");
        if (down != NONE || use.isKeyDown()) return blocked("Use Item/Place Block was already held");
        if (code > 0) {
            // A keyboard binding: queue one press, as KeyBinding.onKeyPressed did in 1.21.
            KeyBinding.onTick(code);
            return true;
        }
        if (physicallyDown(code)) return blocked("Physical mouse button was already held");
        down = code;
        releaseAt = System.nanoTime() + 12_000_000L;
        KeyBinding.setKeyBindState(code, true);
        KeyBinding.onTick(code);
        return true;
    }

    static void update(MinecraftClient client) {
        if (down != NONE && (System.nanoTime() >= releaseAt || !client.isWindowFocused() || client.currentScreen() != null))
            release(client);
    }

    static void release(MinecraftClient client) {
        if (down == NONE) return;
        int code = down;
        if (physicallyDown(code)) {
            // The player is holding the same button now. Leave its held state to the real release.
            physicalTakeover = true;
            return;
        }
        // After a takeover the real release event has already cleared the binding.
        boolean released = physicalTakeover;
        down = NONE;
        physicalTakeover = false;
        if (!released) KeyBinding.setKeyBindState(code, false);
    }

    /** Mouse bindings use codes button - 100. */
    private static boolean physicallyDown(int code) {
        int button = code + 100;
        return code < 0 && button >= 0 && button < Mouse.getButtonCount() && Mouse.isButtonDown(button);
    }
}
