package net.newworld.player;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

@JeiPlugin
public final class TabletJei implements IModPlugin {
    public ResourceLocation getPluginUid() {
        return ResourceLocation.parse("newworldcore:tablet");
    }
    @Override public void registerRecipes(mezz.jei.api.registration.IRecipeRegistration registration) {
        for(var dish:GalleyFood.ALL){
            var info=Component.literal("Gemi mutfağı / Kumanya\n"+dish.fe+" FE\n");
            if(!dish.study.isEmpty())info.append("Araştırma • "+dish.gate()+"\n");
            for(var id:dish.materials)info.append("\n• ").append(BuiltInRegistries.ITEM.get(id).getDescription());
            if(dish==GalleyFood.SOY)info.append("\n\nTepside çoğaltılabilir.");
            registration.addItemStackInfo(new ItemStack(dish.item()),info);
        }
        registration.addItemStackInfo(Galley.item("newworldcore:grow_bed"),Component.literal(
            "İki blok yukarıya yetiştirme lambası koy. Arayı boş bırak. Ekimlik, su şişesi ve kemik tozu gerekir. Gemide en çok dört etkin tepsi kullanılabilir. Hasatta bir ekimlik de geri alırsın."));
    }
    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(StationScreen.class, new IGuiContainerHandler<StationScreen>() {
            @Override public List<Rect2i> getGuiExtraAreas(StationScreen screen) {
                var b = screen.recipeBounds();
                return List.of(new Rect2i(b.x(), b.y(), b.width(), b.height()));
            }
        });
    }
}
