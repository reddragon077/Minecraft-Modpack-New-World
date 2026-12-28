package net.newworld.core;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

/** CTOV 3.6.4 serializes empty display stacks as air with a legacy Count of 0 or 5. */
public final class VillageTables {
    private static final ResourceLocation TABLE = ResourceLocation.parse("pneumaticcraft:display_table");

    // The mushroom site's two shelves use the same block entity ID as the tables.
    private static final ResourceLocation SHELF = ResourceLocation.parse("pneumaticcraft:display_shelf");

    private VillageTables() {}

    public static boolean isMechanic(ResourceLocation id) {
        return id.getNamespace().equals("ctov") && id.getPath().startsWith("village/")
                && id.getPath().endsWith("/jobsite/mechanic");
    }

    public static void repair(StructureTemplate template) {
        repair(template, TABLE);
        repair(template, SHELF);
    }

    private static void repair(StructureTemplate template, ResourceLocation block) {
        var table = BuiltInRegistries.BLOCK.getOptional(block).orElse(null);
        if (table == null) return;
        // Each of the pinned job sites has one palette. filterBlocks shares the template's tags.
        for (var info : template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), table, false)) {
            var tag = info.nbt();
            if (tag == null || !TABLE.toString().equals(tag.getString("id"))) continue;
            var item = tag.getCompound("Item");
            if (!"minecraft:air".equals(item.getString("id"))) continue;
            // PneumaticCraft reads Item via parseOptional. Preserve Items, loot and other metadata.
            tag.put("Item", new CompoundTag());
        }
    }
}
