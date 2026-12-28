package net.newworld.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "qouteall.imm_ptl.core.portal.animation.StableClientTimer", remap = false)
abstract class PortalClockMixin {
    @Shadow private static boolean initialized;
    @Unique private static long newworldcore$lastTarget;

    // A long first login can advance the provisional client clock several seconds
    // before the server sends its first time. Let the native initializer re-anchor
    // only the animation clock on a large backwards step. Keep normal smoothing.
    @Inject(method = "update", at = @At("HEAD"))
    private static void newworldcore$onClockSync(long tick, float partial, CallbackInfo ci) {
        if (initialized && newworldcore$lastTarget - tick > 80L) initialized = false;
        newworldcore$lastTarget = tick;
    }
}
