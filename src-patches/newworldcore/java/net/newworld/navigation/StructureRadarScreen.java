package net.newworld.navigation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import net.newworld.player.InstrumentScreen;

public final class StructureRadarScreen extends InstrumentScreen {
    public StructureRadarScreen(ChestMenu menu,Component title){super(menu,title,Kind.RADAR);}
}
