package net.newworld.mixin;

import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.common.tardis.ars.ArsStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.newworld.player.ShipConstruction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets="net.drgmes.dwm.network.server.ArsCreatorApplyPacket", remap=false)
abstract class ArsPaymentMixin {
    @Redirect(method="lambda$handle$0",at=@At(value="INVOKE",
            target="Lnet/drgmes/dwm/common/tardis/ars/ArsStructure;place(Lnet/minecraft/world/entity/player/Player;Lnet/drgmes/dwm/common/tardis/TardisStateManager;Lnet/minecraft/core/BlockPos;)Z"))
    private static boolean newworldcore$purchase(ArsStructure plan, Player actor, TardisStateManager ship, BlockPos socket) {
        return ShipConstruction.build(plan,actor,ship,socket);
    }
}
