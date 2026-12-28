package net.newworld.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

// EntityCulling adds isCulled to both classes at priority 1000. Its occlusion
// checks are for the main camera. A nested portal has a different viewpoint.
@Mixin(value = {Entity.class, BlockEntity.class}, priority = 1200)
abstract class PortalVisibilityMixin {
    @Inject(method = "isCulled()Z", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void newworldcore$portalView(CallbackInfoReturnable<Boolean> result) {
        if (RenderSystem.isOnRenderThread() && PortalRendering.isRendering()) result.setReturnValue(false);
    }
}
