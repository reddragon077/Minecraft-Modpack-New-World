package net.newworld.mixin;

import appeng.menu.me.items.CraftingTermMenu;
import appeng.menu.slot.CraftingTermSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.newworld.player.MeResearch;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=CraftingTermMenu.class,remap=false)
abstract class MeCraftingMixin {
    @Shadow private RecipeHolder<CraftingRecipe> currentRecipe;
    @Shadow @Final private CraftingTermSlot outputSlot;

    @Inject(method="updateCurrentRecipeAndOutput",at=@At("RETURN"))
    private void newworldcore$workbench(boolean force,CallbackInfo ci){
        var player=((CraftingTermMenu)(Object)this).getPlayer();
        if(currentRecipe!=null&&MeResearch.locked(player,currentRecipe.id())){
            currentRecipe=null;
            outputSlot.set(ItemStack.EMPTY);
        }
    }
}
