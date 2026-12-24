package dev.cbc.mixin;

import com.cobblemon.mod.common.client.CobblemonClient;
import com.cobblemon.mod.common.client.gui.battle.BattleGUI;
import dev.cbc.CameraController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * PUNTO A VERIFICAR (Cobblemon): BattleGUI.charTyped es donde la R minimiza el menú.
 * Capturar y Huir también minimizan, pero no pasan por aquí: por eso no activan la órbita.
 */
@Mixin(BattleGUI.class)
public class BattleGUIMixin {
    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void cbc$lockDuringIntro(char chr, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (CameraController.INSTANCE.blocksToggleKey()) cir.setReturnValue(true);
    }

    @Inject(method = "charTyped", at = @At("RETURN"))
    private void cbc$orbitOnKey(char chr, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        var battle = CobblemonClient.INSTANCE.getBattle();
        if (cir.getReturnValueZ() && battle != null && battle.getMinimised()
                && !CameraController.INSTANCE.blocksToggleKey()) {
            CameraController.INSTANCE.requestOrbit();
        }
    }
}
