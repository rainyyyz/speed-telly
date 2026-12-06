package dev.sprintbridge.mixin;

import dev.sprintbridge.client.SprintBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Per-frame hooks. updateCameraAndRender applies mouse look (setAngles, once for
 * smooth camera and once for normal) before reading skipRenderWorld and drawing.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Redirect(method = "updateCameraAndRender", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/entity/EntityPlayerSP;setAngles(FF)V"))
    private void sprintbridge$keepPlacementAngle(EntityPlayerSP player, float yaw, float pitch) {
        if (!SprintBridge.controlsLook()) player.setAngles(yaw, pitch);
    }

    @Inject(method = "updateCameraAndRender", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/Minecraft;skipRenderWorld:Z", ordinal = 0))
    private void sprintbridge$sampleTurn(float partialTicks, long nanoTime, CallbackInfo ci) {
        SprintBridge.frameLook(Minecraft.getMinecraft(), partialTicks);
    }
}
