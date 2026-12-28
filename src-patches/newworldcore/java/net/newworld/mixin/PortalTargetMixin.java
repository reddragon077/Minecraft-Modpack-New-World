package net.newworld.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.block_manipulation.BlockManipulationClient", remap = false)
abstract class PortalTargetMixin {
    // The destination is computed from the camera but the portal intersection
    // comes from the player. Wait for a consistent view after a long teleport.
    // Run after the mod clears remoteHitResult and remotePointedDim so we
    // cannot interact with a block at the old location in the meantime.
    @Inject(method = "updatePointedBlock", cancellable = true, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;getPosition()Lnet/minecraft/world/phys/Vec3;"))
    private static void newworldcore$checkOrigin(float partial, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        var camera = mc.gameRenderer.getMainCamera();
        if (mc.player != null && mc.getCameraEntity() == mc.player
                && camera.getPosition().distanceToSqr(mc.player.getEyePosition(partial)) > 64.0 * 64.0) {
            ci.cancel();
        }
    }
}
