package net.newworld.player;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** Temporary tray. The server returns all three stacks to the owner on close. */
final class StationSlots extends SimpleContainer {
    StationSlots(){super(3);}
    ItemStack input(){return getItem(0);}
    ItemStack card(){return getItem(1);}
    ItemStack output(){return getItem(2);}
}
