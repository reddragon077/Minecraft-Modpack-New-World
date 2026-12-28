package net.newworld.mixin;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.newworld.core.VillageTables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only data-pack templates, before they enter the template cache. No saves or player stacks. */
@Mixin(StructureTemplateManager.class)
abstract class VillageTemplateMixin {
    @Inject(method="loadFromResource", at=@At("RETURN"))
    private void newworldcore$repairTable(ResourceLocation id,
            CallbackInfoReturnable<Optional<StructureTemplate>> result) {
        if (VillageTables.isMechanic(id)) result.getReturnValue().ifPresent(VillageTables::repair);
    }
}
