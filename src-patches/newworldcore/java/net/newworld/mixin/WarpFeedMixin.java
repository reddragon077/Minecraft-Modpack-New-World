package net.newworld.mixin;

import net.newworld.core.*;
import net.newworld.player.WarpFeed;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** Limit proposed production before FE and I/O reservations. Charge only committed WE. */
@Mixin(value=WarpEnergySystem.class,remap=false)
abstract class WarpFeedMixin {
    @Redirect(method="tick",at=@At(value="INVOKE",target="Ljava/lang/Math;min(II)I",ordinal=1))
    private static int newworldcore$budget(int rate,int free,RoomControllerBlockEntity controller) {
        if(!(controller.getLevel() instanceof ServerLevel world))return 0;
        return WarpFeed.limit(world,Math.min(rate,free));
    }

    @Redirect(method="tick",at=@At(value="INVOKE",target="Lnet/newworld/core/WarpEnergySavedData;setEnergy(Ljava/lang/String;I)V",ordinal=1))
    private static void newworldcore$use(WarpEnergySavedData bank,String ship,int total,RoomControllerBlockEntity controller) {
        int before=bank.getEnergy(ship);
        bank.setEnergy(ship,total);
        WarpFeed.use((ServerLevel)controller.getLevel(),before,bank.getEnergy(ship));
    }
}
