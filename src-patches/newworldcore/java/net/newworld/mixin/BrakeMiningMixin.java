package net.newworld.mixin;

import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.world.entity.player.Player;
import net.newworld.player.Auxiliary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=TardisStateManager.class,remap=false)
abstract class BrakeMiningMixin {
    // Even a release and re-lock within one tick must require another explicit start.
    @Inject(method="setHandbrakeLockState",at=@At("RETURN"))
    private void newworldcore$stopExcavator(boolean locked,Player player,CallbackInfoReturnable<Boolean> result){
        if(!locked&&result.getReturnValueZ())Auxiliary.setMining(this,false);
    }
}
