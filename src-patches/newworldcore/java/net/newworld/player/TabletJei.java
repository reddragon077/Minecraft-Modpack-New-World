package net.newworld.player;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public final class TabletJei implements IModPlugin {
    public ResourceLocation getPluginUid() {
        return ResourceLocation.parse("newworldcore:tablet");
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
