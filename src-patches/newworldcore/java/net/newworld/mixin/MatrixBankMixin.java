package net.newworld.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.newworld.core.RoomControllerBlockEntity;
import net.newworld.player.MatrixBank;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep the original controller, protection, energy and flight services. Only replace shell recognition. */
@Mixin(value=RoomControllerBlockEntity.class,remap=false)
abstract class MatrixBankMixin {
    @Shadow private boolean scanValid;
    @Shadow private int errorCode,totalBlocks;
    @Shadow private BlockPos scanMin,scanMax;
    @Shadow @Final private int[] modules;
    @Shadow private void bindTardis(){throw new AssertionError();}
    @Shadow private void sync(){throw new AssertionError();}

    @Inject(method="scanRoom",at=@At("HEAD"),cancellable=true)
    private void newworldcore$bank(CallbackInfoReturnable<Boolean> result){
        var be=(RoomControllerBlockEntity)(Object)this;
        var m=MatrixBank.of(be);
        if(m==null||!(be.getLevel() instanceof ServerLevel w))return;
        var stats=m.scan(w);
        if(stats==null){result.setReturnValue(false);return;}
        scanMin=m.lower();scanMax=m.upper();
        totalBlocks=(scanMax.getX()-scanMin.getX()+1)*(scanMax.getZ()-scanMin.getZ()+1)*5;
        System.arraycopy(stats,0,modules,0,5);
        scanValid=true;errorCode=0;
        bindTardis();be.setChanged();sync();
        result.setReturnValue(true);
    }
}
