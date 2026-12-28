package net.newworld.mixin;

import java.util.Collection;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.runtime.IIngredientManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.miiickey.kubejei.kubejs.plugin.KubeJEIBridgePlugin", remap = false)
abstract class KubeJeiIngredientsMixin {
    // JEI rejects empty lists. Let the bridge finish its other registrations.
    @Redirect(method = "registerRecipes", at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/runtime/IIngredientManager;removeIngredientsAtRuntime(Lmezz/jei/api/ingredients/IIngredientType;Ljava/util/Collection;)V"))
    private <T> void newworldcore$removeMatches(IIngredientManager manager, IIngredientType<T> type,
            Collection<T> items) {
        if (!items.isEmpty()) manager.removeIngredientsAtRuntime(type, items);
    }

    @Redirect(method = "registerRecipes", at = @At(value = "INVOKE",
            target = "Lmezz/jei/api/runtime/IIngredientManager;addIngredientsAtRuntime(Lmezz/jei/api/ingredients/IIngredientType;Ljava/util/Collection;)V"))
    private <T> void newworldcore$addMatches(IIngredientManager manager, IIngredientType<T> type,
            Collection<T> items) {
        if (!items.isEmpty()) manager.addIngredientsAtRuntime(type, items);
    }
}
