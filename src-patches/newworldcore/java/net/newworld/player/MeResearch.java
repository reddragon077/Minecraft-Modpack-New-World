package net.newworld.player;

import com.alessandro.astages.api.holder.AClientHolder;
import com.alessandro.astages.api.holder.AHolder;
import com.alessandro.astages.api.wrapper.RecipeWrapper;
import com.alessandro.astages.engine.AClientRestrictionManager;
import com.alessandro.astages.engine.ARestrictionManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeType;

/** Keep AE2 workbenches on the same stage policy as the vanilla crafting table. */
public final class MeResearch {
    private MeResearch(){}
    public static boolean locked(Player player,ResourceLocation id){
        var recipe=new RecipeWrapper(RecipeType.CRAFTING,id);
        if(player.level().isClientSide())
            return AClientRestrictionManager.RECIPE_INSTANCE.getRestriction(AClientHolder.serverAndPlayer(),recipe)!=null;
        return ARestrictionManager.RECIPE_INSTANCE.getRestriction(AHolder.serverAndPlayer(player),recipe)!=null;
    }
}
