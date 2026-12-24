package dev.cbc.mixin;

import dev.cbc.CameraController;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Oculta la mano en los planos cinematográficos. */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
    private void cbc$noHand(Camera camera, float partialTick, Matrix4f projection, CallbackInfo ci) {
        if (CameraController.INSTANCE.overriding()) ci.cancel();
    }
}
