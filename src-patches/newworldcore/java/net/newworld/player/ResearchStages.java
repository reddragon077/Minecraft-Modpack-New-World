package net.newworld.player;

import com.alessandro.astages.api.event.AddRestrictionEvent;
import com.alessandro.astages.api.constant.AEventPhase;
import com.alessandro.astages.api.holder.AHolder;
import com.alessandro.astages.api.util.ARestrictionUtils;
import com.alessandro.astages.api.util.AStagesUtils;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Restrict both native mod recipes and the pack's alternate namespace. */
@EventBusSubscriber(modid="newworldcore")
public final class ResearchStages {
    private ResearchStages(){}
    private static final String[][] MODS={
        {"metals","productivemetalworks"},{"grid","powah"},{"network","ae2"},{"patterns","replication"},
        {"arrived_koz","immersiveengineering","pneumaticcraft","voidminersremastered"},{"arrived_kiragi","oritech","enderio"},
        {"arrived_arsiv","botania","ars_nouveau","neovitae","mysticalagriculture"},
        {"arrived_yarik","mekanism","mekanismgenerators","mekanismtools"},
        {"arrived_yanki","molecularmanipulator"}};
    private static final String[][] CUSTOM={
        {"metals","echo/starter_controller","echo/starter_coil","echo/die_recovery"},
        {"patterns","chapter1/replication/raw_replica","chapter1/replication/disintegrator",
            "chapter1/replication/identification_chamber","chapter1/replication/replication_terminal","mining_module"},
        {"network","chapter1/ae2/certus_quartz_crystal","chapter1/ae2/silicon_press","chapter1/ae2/engineering_processor_press",
            "chapter1/ae2/logic_processor_press","chapter1/ae2/calculation_processor_press","chapter1/ae2/inscriber","chapter1/ae2/drive","chapter1/ae2/terminal"},
        {"grid","chapter1/newworldcore/lab_housing","chapter1/newworldcore/lab_drawer",
            "chapter1/newworldcore/lab_display","chapter1/newworldcore/sample_scanner","chapter1/newworldcore/refit_arm",
            "chapter1/newworldcore/galley_hob","chapter1/newworldcore/galley_sink","chapter1/newworldcore/grow_bed",
            "chapter1/newworldcore/grow_lamp","chapter1/newworldcore/rinse_column","chapter1/newworldcore/rinse_jet",
            "chapter1/newworldcore/med_chair","chapter1/newworldcore/med_arm","chapter1/newworldcore/star_chart",
            "chapter1/newworldcore/bridge_scope","chapter1/newworldcore/bridge_brake",
            "chapter1/powah/energizing_orb","chapter1/kubejs/archive_console","chapter1/newworldcore/wall_glass",
            "chapter1/newworldcore/wall_ship","chapter1/newworldcore/wall_nav","chapter1/newworldcore/wall_mine","chapter1/newworldcore/strip_light",
            "chapter1/newworldcore/deck_stairs","chapter1/newworldcore/deck_slope",
            "chapter1/newworldcore/decor_ayaz_panel","chapter1/newworldcore/decor_ayaz_wedge","chapter1/newworldcore/decor_ayaz_steps",
            "chapter1/newworldcore/decor_ayaz_strip","chapter1/newworldcore/decor_ayaz_elbow","chapter1/newworldcore/decor_ayaz_lamp",
            "chapter1/newworldcore/decor_koz_hull","chapter1/newworldcore/decor_koz_grate","chapter1/newworldcore/decor_koz_steps",
            "chapter1/newworldcore/decor_koz_rail","chapter1/newworldcore/decor_koz_guide","chapter1/newworldcore/decor_koz_brace",
            "chapter1/newworldcore/decor_yorunge_panel","chapter1/newworldcore/decor_yorunge_glass","chapter1/newworldcore/decor_yorunge_trim",
            "chapter1/newworldcore/decor_yorunge_bend","chapter1/newworldcore/decor_yorunge_cove","chapter1/newworldcore/decor_yorunge_arrow",
            "chapter1/newworldcore/decor_chamfer","chapter1/newworldcore/decor_skin","chapter1/newworldcore/decor_slab",
            "chapter1/newworldcore/decor_skylight","chapter1/newworldcore/decor_spine","chapter1/newworldcore/decor_seam",
            "chapter1/newworldcore/decor_portal","chapter1/newworldcore/decor_sign","chapter1/newworldcore/decor_path",
            "chapter1/newworldcore/decor_alarm","chapter1/newworldcore/decor_sill","chapter1/newworldcore/decor_medal",
            "chapter1/newworldcore/decor_console","chapter1/newworldcore/decor_stand","chapter1/newworldcore/decor_brake",
            "chapter1/newworldcore/decor_rim","chapter1/newworldcore/decor_seat","chapter1/newworldcore/decor_dock",
            "chapter1/newworldcore/decor_tray","chapter1/newworldcore/decor_pipe","chapter1/newworldcore/decor_hatch",
            "chapter1/newworldcore/decor_vent","chapter1/newworldcore/decor_window","chapter1/newworldcore/decor_ladder",
            "chapter1/newworldcore/decor_counter","chapter1/newworldcore/decor_cupboard","chapter1/newworldcore/decor_samples",
            "chapter1/newworldcore/decor_screen","chapter1/newworldcore/decor_drain","chapter1/newworldcore/decor_filter",
            "chapter1/newworldcore/decor_signal","chapter1/newworldcore/decor_sky","chapter1/newworldcore/decor_relic",
            "chapter1/newworldcore/decor_wreck","chapter1/newworldcore/decor_access","chapter1/newworldcore/decor_plaque"},{"propulsion","engine_dimensional_drive"},
        {"jump_calc","echo/alloy_1"},{"sample_koz","echo/alloy_2"},{"sample_kiragi","echo/alloy_3"},
        {"sample_arsiv","echo/alloy_4"},{"sample_yarik","echo/alloy_5","engine_universal_drive"},
        {"arrived_koz","void/start","chapter1/immersiveengineering/workbench","chapter1/pneumaticcraft/air_compressor"},
        {"arrived_kiragi","void/azure","chapter1/oritech/machine_core_1","chapter1/oritech/machine_core_2","chapter1/oritech/machine_core_2_alt",
            "chapter1/oritech/machine_core_3","chapter1/oritech/machine_core_3_alt","chapter1/oritech/machine_core_4",
            "chapter1/oritech/machine_core_5","chapter1/oritech/machine_core_6","chapter1/oritech/machine_core_7",
            "chapter1/oritech/assembler_block"},
        {"arrived_arsiv","void/amethyst","echo/source","echo/inferium"},{"arrived_yarik","void/rose","chapter1/mekanism/metallurgic_infuser","chapter1/mekanism/steel_casing","chapter1/mekanism/digital_miner"},
        {"automation","echo/phase","echo/nav_backup","chapter1/replication/replicator_motor",
            "chapter1/industrialforegoing/machine_frame_pity","chapter1/celestech/stellar_fabricator",
            "chapter1/ae2/wireless_access_point","chapter1/ae2/controller","chapter1/ae2/crafting_unit","chapter1/ae2/molecular_assembler"},
        {"arrived_yanki","void/ultimate","void/stellar_core"},
        {"synthesis","chapter1/industrialforegoing/ore_laser_base","chapter1/replication/replicator"}};
    private static final Set<String> STAGES=new LinkedHashSet<>();
    static {for(var row:MODS)STAGES.add(row[0]);for(var row:CUSTOM)STAGES.add(row[0]);}
    @SubscribeEvent public static void register(AddRestrictionEvent e){
        if(e.getEventPhase()!=AEventPhase.RELOAD_STARTED)return;
        for(var row:MODS)for(int i=1;i<row.length;i++)
            ARestrictionUtils.addRestrictionForModRecipe("nw_mod_"+row[i],"nw_"+row[0],row[i]);
        for(var row:CUSTOM){
            List<ResourceLocation> recipes=new ArrayList<>();
            for(int i=1;i<row.length;i++)recipes.add(ResourceLocation.fromNamespaceAndPath("newworldcore",row[i]));
            MatrixBank.recipes(row[0],recipes);
            ARestrictionUtils.addRestrictionForRecipe("nw_craft_"+row[0],"nw_"+row[0],RecipeType.CRAFTING,recipes);
        }
    }
    static void sync(ServerPlayer p){
        var holder=AHolder.player(p);
        Set<String> earned=new LinkedHashSet<>();
        for(String key:STAGES)if(ChapterOne.done(p,key) && !AStagesUtils.hasStage(holder,"nw_"+key))earned.add("nw_"+key);
        if(!earned.isEmpty())AStagesUtils.addStages(holder,earned,false,false,false);
    }
}
