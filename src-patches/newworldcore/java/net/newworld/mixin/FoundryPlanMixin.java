package net.newworld.mixin;

import igentuman.mbtool.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.newworld.player.BridgeWorkshop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only the ship schematic uses our checked seven-piece transaction. Never place client-supplied NBT. */
@Mixin(value=MultiblockBuilder.class,remap=false)
abstract class FoundryPlanMixin {
    @Inject(method="buildMultiblock(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Ligentuman/mbtool/util/MultiblockStructure;Lnet/minecraft/core/BlockPos;ILigentuman/mbtool/util/BlockReplacementPreferences;)Ligentuman/mbtool/util/MultiblockBuilder$BuildResult;",
            at=@At("HEAD"),cancellable=true)
    private static void newworldcore$foundry(Level level,Player player,ItemStack stack,
            MultiblockStructure plan,BlockPos corner,int rotation,BlockReplacementPreferences substitutions,
            CallbackInfoReturnable<MultiblockBuilder.BuildResult> result){
        if(plan==null || !BridgeWorkshop.FOUNDRY.equals(plan.getId()))return;
        if(!(player instanceof ServerPlayer p) || p.serverLevel()!=level || corner==null){
            result.setReturnValue(new MultiblockBuilder.BuildResult(false,Component.literal("Döküm • Konum geçersiz.")));
            return;
        }
        var built=BridgeWorkshop.fromGallery(p,corner,rotation);
        result.setReturnValue(new MultiblockBuilder.BuildResult(built.success(),Component.literal("Döküm • "+built.message())));
    }
}
