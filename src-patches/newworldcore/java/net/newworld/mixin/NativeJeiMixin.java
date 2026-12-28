package net.newworld.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Keep native EMI addons. Avoid importing JEI recipes a second time or
// replacing its bookmarks, filter, recipe screen and sidebar with JEMI.
@Mixin(targets = "dev.emi.emi.jemi.JemiPlugin", remap = false)
abstract class NativeJeiMixin {
    @Inject(method = {"registerRuntime", "register"}, at = @At("HEAD"), cancellable = true)
    private void newworldcore$nativeViewer(CallbackInfo ci) {
        ci.cancel();
    }
}
