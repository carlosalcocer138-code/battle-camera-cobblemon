package dev.cbc.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.cbc.CameraController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** WrapWithCondition y no Redirect: Cobblemon ya envuelve esta misma llamada. */
@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
    @WrapWithCondition(method = "turnPlayer",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private boolean cbc$orbit(LocalPlayer player, double dx, double dy) {
        if (!CameraController.INSTANCE.orbiting()) return true;
        CameraController.INSTANCE.rotate(dx, dy);
        return false;
    }

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void cbc$zoom(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (CameraController.INSTANCE.orbiting() && Minecraft.getInstance().screen == null) {
            CameraController.INSTANCE.zoom(vertical);
            ci.cancel();
        }
    }
}
