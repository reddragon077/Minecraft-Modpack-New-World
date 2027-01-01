package net.newworld.mixin;

import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.menu.slot.PatternTermSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.newworld.player.MeResearch;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=PatternEncodingTermMenu.class,remap=false)
abstract class MeEncodingMixin {
    @Shadow private RecipeHolder<CraftingRecipe> currentRecipe;
    @Shadow @Final private PatternTermSlot craftOutputSlot;

    // This result drives both the preview and encodeCraftingPattern's blank-pattern check.
    @Inject(method="getAndUpdateOutput",at=@At("RETURN"),cancellable=true)
    private void newworldcore$pattern(CallbackInfoReturnable<ItemStack> ci){
        var player=((PatternEncodingTermMenu)(Object)this).getPlayer();
        if(currentRecipe!=null&&MeResearch.locked(player,currentRecipe.id())){
            currentRecipe=null;
            craftOutputSlot.setResultItem(ItemStack.EMPTY);
            ci.setReturnValue(ItemStack.EMPTY);
        }
    }
}
