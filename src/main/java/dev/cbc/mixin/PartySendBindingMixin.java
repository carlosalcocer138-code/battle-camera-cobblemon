package dev.cbc.mixin;

import com.cobblemon.mod.common.client.keybind.keybinds.PartySendBinding;
import dev.cbc.CameraController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** PUNTO A VERIFICAR (Cobblemon): al soltar R se alterna battle.minimised. */
@Mixin(value = PartySendBinding.class, remap = false)
public class PartySendBindingMixin {
    @Inject(method = "onRelease", at = @At("HEAD"), cancellable = true)
    private void cbc$lockDuringIntro(CallbackInfo ci) {
        if (CameraController.INSTANCE.blocksToggleKey()) {
            PartySendBinding.INSTANCE.setWasDown(false);
            ci.cancel();
        }
    }
}
