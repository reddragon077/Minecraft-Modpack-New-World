package net.newworld.player;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** The server menu and automation share this storage. The client has a synchronized copy. */
final class StationSlots extends SimpleContainer {
    StationSlots(){this(3);}
    StationSlots(int size){super(size);}
    ItemStack input(){return getItem(0);}
    ItemStack card(){return getItem(1);}
    ItemStack output(){return getItem(2);}
}
