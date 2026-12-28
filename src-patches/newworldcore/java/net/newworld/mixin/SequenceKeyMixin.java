package net.newworld.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Do not poll GLFW for the unbound (-1) JEI guide key. */
@Mixin(targets="com.atir.molecularmanipulator.integration.jei.SequenceMatterGuide",remap=false)
abstract class SequenceKeyMixin {
    @Redirect(method="tick",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/platform/InputConstants;isKeyDown(JI)Z"))
    private static boolean newworldcore$guide(long window,int key) {
        return key>=32 && key<=348 && InputConstants.isKeyDown(window,key);
    }
}
