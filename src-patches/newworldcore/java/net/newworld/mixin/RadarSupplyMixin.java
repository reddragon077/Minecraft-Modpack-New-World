package net.newworld.mixin;

import net.newworld.navigation.NavigationUpgradeRuntime;
import net.newworld.player.RadarAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=NavigationUpgradeRuntime.class,remap=false)
abstract class RadarSupplyMixin {
    @Inject(method="findUpgradeInInventory",at=@At("HEAD"),cancellable=true)
    private static void newworldcore$stock(Object player,String id,CallbackInfoReturnable<Object> ci){
        var part=RadarAccess.stock(player,id);
        if(part!=null)ci.setReturnValue(part);
    }
    @Inject(method="giveUpgrade",at=@At("HEAD"),cancellable=true)
    private static void newworldcore$return(Object player,String id,CallbackInfo ci){
        if(RadarAccess.receive(player,id))ci.cancel();
    }
}
