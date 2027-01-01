package net.newworld.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.*;
import net.newworld.player.ShipPorts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class MachineRemovalMixin {
    @Inject(method="onRemove",at=@At("HEAD"))
    private void newworldcore$release(Level level,BlockPos pos,BlockState next,boolean moving,CallbackInfo ci){
        var old=(BlockState)(Object)this;
        if(old.getBlock()!=next.getBlock()&&level instanceof ServerLevel w)ShipPorts.remove(w,pos,old);
    }
}
