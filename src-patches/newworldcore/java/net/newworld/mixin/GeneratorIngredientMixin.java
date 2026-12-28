package net.newworld.mixin;

import dev.emi.emi.jemi.JemiUtil;
import mekanism.client.recipe_viewer.jei.MekanismJEI;
import mezz.jei.api.registration.IModIngredientRegistration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

// JEMI skips plugins with a native EMI counterpart. The separate generator
// plugin still uses Mekanism's JEI ingredient type for fuel and gas slots.
@Pseudo
@Mixin(targets = "com.devdyna.mekagenjei.client.jei.MainPlugin", remap = false)
abstract class GeneratorIngredientMixin {
    public void registerIngredients(IModIngredientRegistration registration) {
        if (JemiUtil.getHandledMods().contains("mekanism")) {
            new MekanismJEI().registerIngredients(registration);
        }
    }
}
