package net.newworld.mining;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import net.newworld.player.InstrumentScreen;

public final class MiningModuleScreen extends InstrumentScreen {
    public MiningModuleScreen(ChestMenu menu,Component title){super(menu,title,Kind.EXCAVATOR);}
}
