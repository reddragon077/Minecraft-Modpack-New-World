package net.newworld.mixin;

import java.util.List;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.buuz135.smithingtemplateviewer.jei.JEIPlugin", remap = false)
abstract class JeiTrimMixin {
    // The viewer indexes the first matching stack. Skip incomplete previews
    // locally on each reload without touching any smithing table recipe.
    @Redirect(method = "registerRecipes", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/RecipeManager;getAllRecipesFor(Lnet/minecraft/world/item/crafting/RecipeType;)Ljava/util/List;"))
    private List<RecipeHolder<SmithingRecipe>> newworldcore$previewable(RecipeManager manager,
            RecipeType<SmithingRecipe> type) {
        return manager.getAllRecipesFor(type).stream()
                .filter(r -> !(r.value() instanceof SmithingTrimRecipe trim) || !trim.isIncomplete())
                .toList();
    }
}
