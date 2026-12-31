package net.newworld.mixin;

import net.minecraft.server.level.ServerLevel;
import net.newworld.network.FENetworkRegistry;
import net.newworld.network.NetworkNodeBlockEntity;
import net.newworld.player.Auxiliary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=FENetworkRegistry.class,remap=false)
abstract class ArcInputMixin {
    // The reactor is an internal feed, so outputs work before a separate cable input is built.
    @Inject(method="inputCount",at=@At("RETURN"),cancellable=true)
    private static void newworldcore$internalInput(NetworkNodeBlockEntity node,CallbackInfoReturnable<Integer> result){
        if(result.getReturnValueI()==0&&node!=null&&node.resourceType()==0
                &&node.getLevel() instanceof ServerLevel w&&Auxiliary.feeds(w))result.setReturnValue(1);
    }
}
