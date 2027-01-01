package net.newworld.mixin;

import appeng.api.ids.AEComponents;
import appeng.api.networking.crafting.*;
import appeng.api.networking.security.IActionSource;
import appeng.crafting.execution.CraftingSubmitResult;
import appeng.crafting.pattern.AECraftingPattern;
import appeng.me.service.CraftingService;
import net.minecraft.network.chat.Component;
import net.newworld.player.MeResearch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=CraftingService.class,remap=false)
abstract class MeOrderMixin {
    // A player may inherit an encoded pattern from an older save. Check sub-crafts before reserving stock.
    @Inject(method="submitJob",at=@At("HEAD"),cancellable=true)
    private void newworldcore$authorize(ICraftingPlan plan,ICraftingRequester requester,ICraftingCPU cpu,
            boolean prioritize,IActionSource source,CallbackInfoReturnable<ICraftingSubmitResult> ci){
        var player=source.player().orElse(null);
        if(player==null||plan.simulation())return;
        for(var entry:plan.patternTimes().keySet()){
            if(!(entry instanceof AECraftingPattern craft))continue;
            var recipe=craft.getDefinition().get(AEComponents.ENCODED_CRAFTING_PATTERN);
            if(recipe!=null&&MeResearch.locked(player,recipe.recipeId())){
                player.displayClientMessage(Component.literal("Tanık • Bu sipariş için araştırma gerekiyor. ")
                        .append(recipe.result().getHoverName()),false);
                ci.setReturnValue(CraftingSubmitResult.INCOMPLETE_PLAN);
                return;
            }
        }
    }
}
