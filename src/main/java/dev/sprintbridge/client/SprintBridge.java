package dev.sprintbridge.client;

import dev.sprintbridge.core.BridgeCycle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.Display;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Forge 1.8.9 port of the Speed Telly client controller.
 *
 * <p>This class keeps the hook entry points of the original (tickLook, queueUse, finishUse,
 * nextInputs, frameLook, controlsLook, keyState) so the bridging logic can be moved in from
 * the 1.21.11 SprintBridge without changing how it is driven. The hooks are wired; the
 * bridging itself is not ported yet, so a held key only arms and disarms a run.
 */
public final class SprintBridge {

    public static final BridgeCycle CYCLE = new BridgeCycle();
    private static final String CATEGORY = "key.categories.movement";

    private static KeyBinding activate, unbraked, flats, toggleDirection, classicStyle;
    private static KeyBinding toggleBlocks, openSettings, queueMissKey;

    private static Path blocksPreference, turnPreference, classicStylePreference, placementTurnPreference;
    static final int DEFAULT_PLACEMENT_TURN = 94;
    private static int placementTurnAmount = DEFAULT_PLACEMENT_TURN;
    private static boolean changeBlocks, placeRight, centeredSelected;
    private static EntityPlayerSP queuedMissPlayer;

    private static EntityPlayerSP runner;
    private static WorldClient world;
    private static boolean waitForRelease;
    private static long clientTick;

    private SprintBridge() {}

    static void init(File configDir) {
        activate = register("key.sprintbridge.hold", Keyboard.KEY_B);
        unbraked = register("key.sprintbridge.unbraked", Keyboard.KEY_V);
        flats = register("key.sprintbridge.flat", Keyboard.KEY_N);
        toggleDirection = register("key.sprintbridge.turn_direction", Keyboard.KEY_RBRACKET);
        classicStyle = register("key.sprintbridge.classic_style", Keyboard.KEY_LBRACKET);
        toggleBlocks = register("key.sprintbridge.blocks_changer", Keyboard.KEY_NONE);
        queueMissKey = register("key.sprintbridge.queue_miss", Keyboard.KEY_J);
        openSettings = register("key.sprintbridge.open_settings", Keyboard.KEY_RSHIFT);

        Path dir = configDir.toPath();
        blocksPreference = dir.resolve("speed-telly-blocks-changer.txt");
        turnPreference = dir.resolve("speed-telly-turn.txt");
        classicStylePreference = dir.resolve("speed-telly-classic-style.txt");
        placementTurnPreference = dir.resolve("speed-telly-placement-turn.txt");

        changeBlocks = readPreference(blocksPreference, "on");
        placeRight = readPreference(turnPreference, "right");
        centeredSelected = readPreference(classicStylePreference, "center");
        String turnAmount = readPreferenceValue(placementTurnPreference);
        try {
            placementTurnAmount = clamp(Integer.parseInt(turnAmount), 0, 100);
        } catch (NumberFormatException ignored) {
            placementTurnAmount = "off".equals(turnAmount) ? 0 : DEFAULT_PLACEMENT_TURN;
        }
    }

    private static KeyBinding register(String name, int key) {
        KeyBinding binding = new KeyBinding(name, key, CATEGORY);
        ClientRegistry.registerKeyBinding(binding);
        return binding;
    }

    // ---- Hooks (called from the mixins) ----

    /** Start of Minecraft.runTick(). */
    public static void tickLook() {
        ++clientTick;
        HookTrace.tickStart(held());
    }

    /** Start of the tick, before the mouse, keyboard and use binding are read. */
    public static void queueUse(Minecraft mc) {
        HookTrace.hook("queueUse");
    }

    /** After sendClickBlockToController, before the world ticks. */
    public static void finishUse(Minecraft mc) {
        HookTrace.hook("finishUse");
    }

    /** End of Minecraft.runTick(). */
    public static void nextInputs(Minecraft mc) {
        HookTrace.hook("nextInputs");
        beforePick(mc);
    }

    /** Every frame, after mouse look and before the world is drawn. */
    public static void frameLook(Minecraft mc, float partialTicks) {
        HookTrace.frame();
    }

    /** True while the bridge sequence owns the camera, which blocks mouse look. */
    public static boolean controlsLook() {
        return false;
    }

    /** Held state for movement keys; returns the physical state unless a run overrides it. */
    public static boolean keyState(KeyBinding key, boolean physical) {
        if (runner == null || !isMovementKey(key)) return physical;
        HookTrace.keyQuery();
        return physical;
    }

    // ---- Activation ----

    private static void beforePick(Minecraft mc) {
        while (openSettings.isPressed()) { /* Settings screen is not ported yet. */ }
        while (toggleDirection.isPressed()) toggleTurnDirection();
        while (classicStyle.isPressed()) toggleClassicStyle();
        while (toggleBlocks.isPressed()) toggleBlockStacks();
        while (queueMissKey.isPressed()) queueMiss();
        if (queuedMissPlayer != mc.thePlayer) queuedMissPlayer = null;
        // The main binding is level-triggered. Drain its press counter as well.
        while (activate.isPressed()) { }
        while (unbraked.isPressed()) { }
        while (flats.isPressed()) { }
        boolean mainHeld = activate.isKeyDown();
        if (!mainHeld) waitForRelease = false;
        if (!activeWorld(mc)) {
            if (runner != null) clear();
            return;
        }
        if (runner != null && (runner != mc.thePlayer || world != mc.theWorld)) clear();
        if (runner == null) {
            if (!mainHeld || waitForRelease || !mc.thePlayer.onGround) return;
            runner = mc.thePlayer;
            world = mc.theWorld;
            SpeedTellyMod.LOG.info("Run armed (bridging logic not ported yet)");
        } else if (!mainHeld) {
            clear();
        }
    }

    private static void clear() {
        CYCLE.reset();
        runner = null;
        world = null;
    }

    private static boolean activeWorld(Minecraft mc) {
        return Display.isActive() && mc.currentScreen == null && !mc.isGamePaused()
                && mc.thePlayer != null && mc.theWorld != null && mc.thePlayer.isEntityAlive()
                && mc.getRenderViewEntity() == mc.thePlayer && !mc.thePlayer.isSpectator()
                && mc.thePlayer.ridingEntity == null && !mc.thePlayer.capabilities.isFlying;
    }

    public static boolean held() {
        Minecraft mc = Minecraft.getMinecraft();
        return runner != null && runner == mc.thePlayer && world == mc.theWorld && activeWorld(mc);
    }

    private static boolean isMovementKey(KeyBinding key) {
        GameSettings o = Minecraft.getMinecraft().gameSettings;
        return o != null && (key == o.keyBindForward || key == o.keyBindBack || key == o.keyBindLeft
                || key == o.keyBindRight || key == o.keyBindSprint || key == o.keyBindJump);
    }

    // ---- Settings ----

    static void toggleTurnDirection() {
        placeRight = !placeRight;
        savePreference(turnPreference, placeRight ? "right" : "left");
    }

    static void toggleClassicStyle() {
        centeredSelected = !centeredSelected;
        savePreference(classicStylePreference, centeredSelected ? "center" : "side");
    }

    static void toggleBlockStacks() {
        changeBlocks = !changeBlocks;
        savePreference(blocksPreference, changeBlocks ? "on" : "off");
    }

    static void queueMiss() { queuedMissPlayer = Minecraft.getMinecraft().thePlayer; }
    static boolean missQueued() { return queuedMissPlayer != null; }

    static void setPlacementTurnAmount(int amount) {
        int next = clamp(amount, 0, 100);
        if (next == placementTurnAmount) return;
        placementTurnAmount = next;
        savePreference(placementTurnPreference, Integer.toString(next));
    }

    private static boolean readPreference(Path path, String enabled) {
        return enabled.equals(readPreferenceValue(path));
    }

    private static String readPreferenceValue(Path path) {
        try {
            return Files.exists(path) ? new String(Files.readAllBytes(path), StandardCharsets.UTF_8).trim() : "";
        } catch (IOException e) {
            SpeedTellyMod.LOG.warn("Could not load Speed Telly preference {}", path, e);
            return "";
        }
    }

    private static void savePreference(Path path, String value) {
        try {
            Files.write(path, (value + "\n").getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            SpeedTellyMod.LOG.warn("Could not save Speed Telly preference {}", path, e);
        }
    }

    /** Java 8 stand-in for Math.clamp (Java 21). */
    static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
