package net.newworld.mixin;

import net.drgmes.dwm.common.tardis.ars.ArsStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets="net.drgmes.dwm.blocks.tardis.misc.tardisarscreator.screens.TardisArsCreatorScreen$ListWidget$ListEntry", remap=false)
public interface ArsEntryAccess {
    @Accessor("arsStructure") ArsStructure newworldcore$structure();
}
