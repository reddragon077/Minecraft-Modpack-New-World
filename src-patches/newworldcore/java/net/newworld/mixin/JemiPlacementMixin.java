package net.newworld.mixin;

import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.common.util.PlaceableUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

// EMI 1.1.24 only provides the two-argument method. Use the same alignment
// calculation as JEI 19.76 for Chipped workbench inputs and outputs.
@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder", remap = false)
abstract class JemiPlacementMixin {
    public IRecipeSlotBuilder setPosition(int x, int y, int width, int height,
            HorizontalAlignment horizontal, VerticalAlignment vertical) {
        return PlaceableUtil.setPosition((IRecipeSlotBuilder) (Object) this,
                x, y, width, height, horizontal, vertical);
    }
}
