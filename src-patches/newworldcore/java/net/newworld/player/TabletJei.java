package net.newworld.player;

import java.util.List;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.runtime.IClickableIngredient;

@JeiPlugin
public final class TabletJei implements IModPlugin {
    public ResourceLocation getPluginUid() {
        return ResourceLocation.parse("newworldcore:tablet");
    }
    @Override public void registerCategories(IRecipeCategoryRegistration registration){
        var gui=registration.getJeiHelpers().getGuiHelper();
        for(var station:StationJei.Station.values())registration.addRecipeCategories(new StationJei(station,gui));
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration){
        for(var station:StationJei.Station.values())registration.addRecipeCatalysts(station.type,station.catalysts());
    }
    @Override public void registerRecipes(IRecipeRegistration registration) {
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        StationPages.load(level).forEach((station,recipes)->registration.addRecipes(station.type,recipes));
        registration.addItemStackInfo(Galley.item("newworldcore:grow_bed"),Component.literal(
            "İki blok yukarıya yetiştirme lambası koy. Arayı boş bırak. Ekimlik, su şişesi ve kemik tozu gerekir. Gemide en çok dört etkin tepsi kullanılabilir. Hasatta bir ekimlik de geri alırsın."));
    }
    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(DeckScreen.class,new IGuiContainerHandler<DeckScreen>(){
            @Override public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(
                    IClickableIngredientFactory factory,DeckScreen screen,double mx,double my){
                var hit=screen.galleyIcon(mx,my);
                if(hit==null)return Optional.empty();
                return factory.createBuilder(hit.item()).buildWithArea(hit.bounds());
            }
        });
        registration.addGuiContainerHandler(StationScreen.class, new IGuiContainerHandler<StationScreen>() {
            @Override public List<Rect2i> getGuiExtraAreas(StationScreen screen) {
                var b = screen.recipeBounds();
                return List.of(new Rect2i(b.x(), b.y(), b.width(), b.height()));
            }
        });
    }
}
