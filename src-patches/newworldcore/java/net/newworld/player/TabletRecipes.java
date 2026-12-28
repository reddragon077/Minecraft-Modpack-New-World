package net.newworld.player;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

/** Keep recipe controls clear of the scaled display and its side key. */
@EmiEntrypoint
public final class TabletRecipes implements EmiPlugin {
    @Override public void register(EmiRegistry registry){
        registry.addScreenBoundsProvider(StationScreen.class, StationScreen::recipeBounds);
    }
}
