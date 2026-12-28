package net.newworld.mixin;

import java.util.UUID;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.newworld.player.Voyage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="net.drgmes.dwm.newworld.EngineTravelGate",remap=false)
abstract class VoyageGateMixin {
    @Inject(method="prepare",at=@At("HEAD"),cancellable=true)
    private static void newworldcore$requireChart(Object state,Object flight,UUID id,CallbackInfoReturnable<Boolean> ci) {
        if(state instanceof TardisStateManager ship && !Voyage.authorized(ship)) ci.setReturnValue(false);
    }
}
