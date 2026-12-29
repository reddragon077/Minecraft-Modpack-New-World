package net.newworld.player;

import java.util.Map;
import cy.jdkdigital.productivemetalworks.common.block.FoundryControllerBlock;
import cy.jdkdigital.productivemetalworks.common.block.entity.CastingBlockEntity;
import cy.jdkdigital.productivemetalworks.common.block.entity.FoundryControllerBlockEntity;
import cy.jdkdigital.productivemetalworks.common.block.entity.FoundryDrainBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import static net.newworld.player.ChapterOne.*;

/** Observe native Metalworks interactions without taking over the machine or its inventory. */
public final class ProductionChamber {
    private ProductionChamber() {}
    static final Map<String,String> PRODUCTS = Map.ofEntries(
            Map.entry("minecraft:raw_iron","minecraft:iron_ingot"),
            Map.entry("minecraft:raw_copper","minecraft:copper_ingot"),
            Map.entry("minecraft:raw_gold","minecraft:gold_ingot"),
            Map.entry("kubejs:raw_zinc","kubejs:zinc_ingot"),
            Map.entry("mekanism:raw_osmium","mekanism:ingot_osmium"),
            Map.entry("mekanism:raw_tin","mekanism:ingot_tin"),
            Map.entry("mekanism:raw_lead","mekanism:ingot_lead"),
            Map.entry("mekanism:raw_uranium","mekanism:ingot_uranium"),
            Map.entry("immersiveengineering:raw_aluminum","immersiveengineering:ingot_aluminum"),
            Map.entry("immersiveengineering:raw_nickel","immersiveengineering:ingot_nickel"),
            Map.entry("immersiveengineering:raw_silver","immersiveengineering:ingot_silver"));

    private static boolean formed(ServerLevel level,BlockPos pos,BlockPos drain) {
        if (pos==null || !level.hasChunkAt(pos) ||
                !(level.getBlockEntity(pos) instanceof FoundryControllerBlockEntity foundry)) return false;
        var data=foundry.getMultiblockData();
        return data!=null && data.volume()>0 && pos.equals(data.controllerPos())
                && data.peripherals().contains(drain);
    }

    // Also works for hand-built machines and older saves with an assembled foundry.
    static void inspect(ServerPlayer p,BlockPos pos) {
        if (!p.mayBuild() || !done(p,"metals") || done(p,"kiln")) return;
        // The interaction event fires before PMW attaches a newly hand-built structure.
        try {
            var data=FoundryControllerBlock.detectMultiblock(p.serverLevel(),pos);
            if (data!=null && data.volume()>0 && pos.equals(data.controllerPos())) award(p,"kiln");
        } catch (Exception incomplete) {
            // PMW reports an invalid shell to the player through its own interaction.
        }
    }

    public static void collected(ServerPlayer p,BlockPos pos) {
        var level=p.serverLevel();
        if (p.isSpectator() || !p.mayBuild() || !Expedition.aboard(p) || !done(p,"metals") || done(p,"casting")
                || !(level.getBlockEntity(pos) instanceof CastingBlockEntity table)
                || table.isCooling() || table.getFluidHandler().getFluidAmount()!=0) return;
        // Slot 0 is the finished product. Picking up just the mold must never count.
        var output=table.getItemHandler().getStackInSlot(0);
        if (output.isEmpty() || !PRODUCTS.containsValue(BuiltInRegistries.ITEM.getKey(output.getItem()).toString())) return;
        var tap=pos.above();
        var state=level.getBlockState(tap);
        if (!BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals("productivemetalworks:foundry_tap")) return;
        var drain=tap.relative(state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite());
        if (!level.hasChunkAt(drain) || !(level.getBlockEntity(drain) instanceof FoundryDrainBlockEntity outlet)
                || !formed(level,outlet.getMultiblockController(),drain)) return;
        award(p,"kiln");
        award(p,"casting");
    }
}
