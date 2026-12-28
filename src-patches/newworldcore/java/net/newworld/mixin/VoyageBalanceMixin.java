package net.newworld.mixin;

import net.minecraft.resources.ResourceKey;
import net.newworld.player.Voyage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets="net.drgmes.dwm.newworld.EngineTravelBalance",remap=false)
abstract class VoyageBalanceMixin {
    @Inject(method="travelClass",at=@At("HEAD"),cancellable=true)
    private static void newworldcore$sector(Object a,Object b,CallbackInfoReturnable<Integer> ci) {
        if (a instanceof ResourceKey<?> from && b instanceof ResourceKey<?> to
                && !from.equals(to) && Voyage.sameSector(from,to)) ci.setReturnValue(1);
    }

    @Inject(method="warpCost",at=@At("RETURN"),cancellable=true)
    private static void newworldcore$charge(int distance,int efficiency,Object a,Object b,CallbackInfoReturnable<Integer> ci) {
        if (a instanceof ResourceKey<?> from && b instanceof ResourceKey<?> to && !from.equals(to)
                && Voyage.sameSector(from,to)) ci.setReturnValue(1000);
    }
}
