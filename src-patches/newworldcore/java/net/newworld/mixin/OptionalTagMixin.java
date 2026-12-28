package net.newworld.mixin;

import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import net.minecraft.tags.TagLoader.EntryWithSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TagLoader.class)
abstract class OptionalTagMixin {
    // A replace:true data pack would discard contributions from the other tools mods.
    @Inject(method = "load", at = @At("RETURN"))
    private void newworldcore$optionalIntegrations(ResourceManager resources,
            CallbackInfoReturnable<Map<ResourceLocation, List<EntryWithSource>>> result) {
        var tags = result.getReturnValue();
        newworldcore$optional(tags.get(ResourceLocation.parse("c:tools")),
                "mod/scguns", "scguns:anthralite_knife");
        newworldcore$optional(tags.get(ResourceLocation.parse("c:tools/knives")),
                "mod/scguns", "scguns:anthralite_knife");
        newworldcore$optional(tags.get(ResourceLocation.parse("geodejei:buddingtype/phasorite")),
                "mod/geodejei", "phasoritenetworks:budding_phasorite");
    }

    @Unique
    private static void newworldcore$optional(List<EntryWithSource> entries, String source, String id) {
        if (entries == null) return;
        ResourceLocation optionalId = ResourceLocation.parse(id);
        entries.replaceAll(value -> {
            TagEntry e = value.entry();
            if (value.remove() || !source.equals(value.source()) || !e.isRequired() || e.isTag()
                    || !optionalId.equals(e.getId())) return value;
            return new EntryWithSource(TagEntry.optionalElement(optionalId), source);
        });
    }
}
