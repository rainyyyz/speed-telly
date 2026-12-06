package dev.sprintbridge.mixin;

import dev.sprintbridge.client.SprintBridge;
import net.minecraft.client.settings.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.8.9 isKeyDown() is the held state (1.21 isPressed()). Movement and sprint read it. */
@Mixin(KeyBinding.class)
public abstract class KeyBindingMixin {

    @Inject(method = "isKeyDown", at = @At("RETURN"), cancellable = true)
    private void sprintbridge$heldState(CallbackInfoReturnable<Boolean> cir) {
        boolean physical = cir.getReturnValue();
        boolean state = SprintBridge.keyState((KeyBinding) (Object) this, physical);
        if (state != physical) cir.setReturnValue(state);
    }
}
