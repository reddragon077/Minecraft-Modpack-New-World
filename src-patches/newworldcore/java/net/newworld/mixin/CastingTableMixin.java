package net.newworld.mixin;

import cy.jdkdigital.productivemetalworks.common.block.CastingTableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.newworld.player.ProductionChamber;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=CastingTableBlock.class,remap=false)
abstract class CastingTableMixin {
    // PMW has delivered or dropped the item and is about to clear the table slot.
    @Inject(method="useWithoutItem",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void newworldcore$collected(BlockState state,Level level,BlockPos pos,Player player,
            BlockHitResult hit,CallbackInfoReturnable<InteractionResult> result) {
        if(player instanceof ServerPlayer p) ProductionChamber.collected(p,pos);
    }
}
