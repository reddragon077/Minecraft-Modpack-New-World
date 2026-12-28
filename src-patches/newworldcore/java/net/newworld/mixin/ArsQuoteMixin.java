package net.newworld.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.newworld.player.ShipConstruction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.drgmes.dwm.blocks.tardis.misc.tardisarscreator.screens.TardisArsCreatorScreen", remap=false)
abstract class ArsQuoteMixin {
    @Shadow private Button acceptButton;

    @Inject(method="setSelectedArsStructure",at=@At("RETURN"))
    private void newworldcore$quote(@Coerce Object entry, CallbackInfo info) {
        var plan=entry instanceof ArsEntryAccess a ? a.newworldcore$structure() : null;
        acceptButton.setTooltip(plan==null || !acceptButton.active ? null :
                Tooltip.create(Component.literal(ShipConstruction.quote(plan.name))));
    }
}
