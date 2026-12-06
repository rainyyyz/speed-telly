package dev.sprintbridge.client.compat;

import dev.sprintbridge.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import org.lwjgl.opengl.Display;

/** Yarn MinecraftClient fields and calls, as methods over the live 1.8.9 Minecraft. */
public final class MinecraftClient {
    private static final MinecraftClient INSTANCE = new MinecraftClient();

    private MinecraftClient() {}

    public static MinecraftClient getInstance() { return INSTANCE; }

    public Minecraft mc() { return Minecraft.getMinecraft(); }
    public ClientPlayerEntity player() { return ClientPlayerEntity.of(mc().thePlayer); }
    public ClientWorld world() { return ClientWorld.of(mc().theWorld); }
    public GameSettings options() { return mc().gameSettings; }
    public GuiScreen currentScreen() { return mc().currentScreen; }
    public void setScreen(GuiScreen screen) { mc().displayGuiScreen(screen); }
    public boolean isWindowFocused() { return Display.isActive(); }
    /** 1.8.9 has no overlays (resource reload screens are GuiScreens). */
    public Object getOverlay() { return null; }
    public boolean isPaused() { return mc().isGamePaused(); }
    public Entity getCameraEntity() { return mc().getRenderViewEntity(); }
    public boolean isBreakingBlock() { return mc().playerController != null && mc().playerController.getIsHittingBlock(); }

    /** GameRenderer.updateCrosshairTarget(1). */
    public void updateCrosshairTarget() { mc().entityRenderer.getMouseOver(1.0F); }

    /** MinecraftClient.crosshairTarget: BlockHitResult for blocks, HitResult otherwise, or null. */
    public HitResult crosshairTarget() {
        MovingObjectPosition hit = mc().objectMouseOver;
        if (hit == null) return null;
        Vec3d at = hit.hitVec == null ? Vec3d.ZERO : Vec3d.of(hit.hitVec);
        switch (hit.typeOfHit) {
            case BLOCK:
                return new BlockHitResult(at, Direction.of(hit.sideHit), BlockPos.of(hit.getBlockPos()), false);
            case ENTITY:
                return new HitResult(HitResult.Type.ENTITY, at);
            default:
                return new HitResult(HitResult.Type.MISS, at);
        }
    }

    /** MinecraftClient.doItemUse(): vanilla right click with the current crosshair. */
    public void doItemUse() { ((MinecraftAccessor) mc()).sprintbridge$rightClickMouse(); }
}
