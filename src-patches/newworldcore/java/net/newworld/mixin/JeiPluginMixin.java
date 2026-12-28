package net.newworld.mixin;

import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// EMI 1.1.24 adds these two mutable sets at priority 1000. They suppress the
// native JEI GUI and plugins of mods that also have an EMI entrypoint.
@Mixin(targets = "mezz.jei.library.load.PluginCaller", priority = 1200, remap = false)
abstract class JeiPluginMixin {
    @Shadow @Final private static Set<ResourceLocation> SKIPPED;
    @Shadow @Final private static Set<String> SKIPPED_MODS;

    @Inject(method = "<clinit>", at = @At("RETURN"))
    private static void newworldcore$nativePlugins(CallbackInfo ci) {
        SKIPPED.clear();
        SKIPPED_MODS.clear();
    }
}
