package dev.cbc.mixin;

import dev.cbc.CameraController;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** En órbita, WASD mueve la cámara y no al jugador. */
@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void cbc$freeze(boolean sneaking, float sneakFactor, CallbackInfo ci) {
        if (!CameraController.INSTANCE.orbiting()) return;
        Input input = (Input) (Object) this;
        input.forwardImpulse = 0;
        input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = false;
        input.jumping = false;
        input.shiftKeyDown = false;
    }
}
