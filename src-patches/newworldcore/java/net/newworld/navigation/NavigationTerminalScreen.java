package net.newworld.navigation;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import net.newworld.player.InstrumentScreen;

public final class NavigationTerminalScreen extends InstrumentScreen {
    public NavigationTerminalScreen(ChestMenu menu,Component title){super(menu,title,Kind.NAV);}
}
