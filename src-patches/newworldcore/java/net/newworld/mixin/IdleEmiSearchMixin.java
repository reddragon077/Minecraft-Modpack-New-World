package net.newworld.mixin;

import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.search.EmiSearch;
import java.util.Set;
import net.minecraft.client.searchtree.SuffixArray;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep EMI plugin/recipe registration. JEI already indexes every searchable stack. */
@Mixin(value=EmiSearch.class,remap=false,priority=1400)
abstract class IdleEmiSearchMixin {
    @Inject(method="bake",at=@At("HEAD"),cancellable=true)
    private static void newworldcore$skipHiddenSearch(CallbackInfo info) {
        if (EmiConfig.enabled) return;
        EmiSearch.names=new SuffixArray<>();
        EmiSearch.tooltips=new SuffixArray<>();
        EmiSearch.mods=new SuffixArray<>();
        EmiSearch.aliases=new SuffixArray<>();
        EmiSearch.bakedStacks=Set.of();
        info.cancel();
    }
}
