package dev.cbc.mixin;

import dev.cbc.CameraController;
import dev.cbc.CameraMath.Pose;
import dev.cbc.ModConfig;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla 1.21.1 (Mojang mappings). */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(Vec3 pos);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At("TAIL"))
    private void cbc$apply(BlockGetter level, Entity entity, boolean thirdPerson, boolean reverse,
                           float partialTick, CallbackInfo ci) {
        Pose pose = CameraController.INSTANCE.frame(partialTick);
        if (pose == null) return;
        setRotation(pose.yaw(), pose.pitch());
        setPosition(new Vec3(pose.pos().x(), pose.pos().y(), pose.pos().z()));
        detached = !ModConfig.get().hidePlayerModel; // detached = se dibuja al jugador
    }
}
