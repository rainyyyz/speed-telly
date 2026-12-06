package dev.sprintbridge.mixin;

import dev.sprintbridge.client.SprintBridge;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Client tick hooks. 1.8.9 has no separate handleInputEvents(); runTick() reads the mouse,
 * the keyboard and the use/attack bindings inline, ending with sendClickBlockToController,
 * and only then ticks the world. The hooks keep the original 1.21 order:
 * tick start, before input, after input, tick end.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "runTick", at = @At("HEAD"))
    private void sprintbridge$tickStart(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        SprintBridge.tickLook();
        SprintBridge.queueUse(mc);
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;sendClickBlockToController(Z)V", shift = At.Shift.AFTER))
    private void sprintbridge$afterInput(CallbackInfo ci) {
        SprintBridge.finishUse((Minecraft) (Object) this);
    }

    @Inject(method = "runTick", at = @At("RETURN"))
    private void sprintbridge$tickEnd(CallbackInfo ci) {
        SprintBridge.nextInputs((Minecraft) (Object) this);
    }
}
