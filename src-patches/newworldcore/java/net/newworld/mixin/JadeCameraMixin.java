package net.newworld.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "snownee.jade.overlay.RayTracing", remap = false)
abstract class JadeCameraMixin {
    // Jade extends its ray by the camera offset. In the frame before camera.setup()
    // after a ship jump the offset can still span the entire previous location.
    @Redirect(method = "rayTrace", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;getPosition()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 newworldcore$origin(Camera camera, Entity observer, double blockReach, double entityReach) {
        Vec3 origin = camera.getPosition();
        if (observer != camera.getEntity()) return origin;
        Vec3 eye = observer.getEyePosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
        // Keep normal third-person offsets and the actual interaction distances.
        return origin.distanceToSqr(eye) > 64.0 * 64.0 ? eye : origin;
    }
}
