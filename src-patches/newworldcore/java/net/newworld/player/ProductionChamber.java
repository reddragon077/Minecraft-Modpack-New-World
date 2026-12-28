package net.newworld.player;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.newworld.core.LongFEEnergySystem;
import net.newworld.core.ShipRoomRegistry;
import net.newworld.navigation.NavigationDiscoverySavedData;
import net.newworld.navigation.NavigationDiscoverySavedData.Discovery;

/** Owner-operated room. No inventory or background job survives removal of the shell. */
@EventBusSubscriber(modid = "newworldcore")
public final class ProductionChamber {
    private ProductionChamber() {}
    private static final ResourceLocation ID = ResourceLocation.parse("kubejs:production_controller");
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

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand()!=InteractionHand.MAIN_HAND || e.getEntity().isShiftKeyDown()
                || e.getUseBlock()==TriState.FALSE || e.getUseItem()==TriState.FALSE
                || !ID.equals(BuiltInRegistries.BLOCK.getKey(e.getLevel().getBlockState(e.getPos()).getBlock()))) return;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.mayBuild()) return;
        StationMenu.open(p,e.getPos(),e.getPos(),StationMenu.FOUNDRY);
    }

    static Set<String> surveyed(ServerLevel level,String ship) throws Exception {
        var db=NavigationDiscoverySavedData.get(level);
        Object row=((Map<?,?>)PlayerOverview0670.field(db,"ships")).get(ship);
        Set<String> studies=new HashSet<>();
        if (row!=null) for(Object item:((Map<?,?>)PlayerOverview0670.field(row,"discoveries")).values()) {
            if (item instanceof Discovery d && "GEOLOGY".equals(d.kind) && d.visited
                    && d.primaryResource!=null && PRODUCTS.containsKey(d.primaryResource)
                    && ((Number)PlayerOverview0670.field(d,"analysisLevel")).intValue()>0) studies.add(d.primaryResource);
        }
        return studies;
    }

    static int tier(int machines,int studies){
        return Math.min(machines, studies>=6 ? 3 : studies>=3 ? 2 : 1);
    }
    static long price(ServerPlayer p,int tier,int batch){
        return batch*(5000L-tier*1000L)*CrewSkills.efficiency(p,"kiln","casting")/100;
    }

    static String run(ServerPlayer p, BlockPos pos,StationSlots tray, boolean preview) throws Exception {
        ServerLevel level=p.serverLevel();
        var link=PlayerShipLink0680.resolve(p);
        if (link.ship()==null || !link.snapshot().allowed() || !"ON BOARD".equals(link.snapshot().reason()))
            return "Kendi geminde olmalısın.";
        String ship=link.ship().id();
        int machines=room(level,pos);
        if (machines==0) return "5×4×5 kapalı oda ve en az bir yüksek fırın gerekli.";
        if (!ChapterOne.done(p,"metals")) return "Dökümhane bağlı • Önce laboratuvarda ham metali araştır.";
        ChapterOne.award(p,"kiln");
        if(tray.input().isEmpty())return "Dökümhane hazır • "+machines+" yüksek fırın • Analizli ham metali yerleştir.";
        String input=BuiltInRegistries.ITEM.getKey(tray.input().getItem()).toString();
        String output=PRODUCTS.get(input);
        if (output==null) return "Taranan yatağın ham metalini yerleştir.";
        var studies=surveyed(level,ship);
        if (!studies.contains(input)) return "Ham metalin yatağını ziyaret edip analiz et • " + input;
        int tier=tier(machines,studies.size());
        int batch=Math.min(tray.input().getCount(),1 << (tier-1));
        var product=BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(output));
        if (product.isEmpty()) return "Ürün bulunamadı.";
        int count=batch*2;
        ItemStack stack=new ItemStack(product.get(),count);
        if (!tray.output().isEmpty()) return "Önce ürünü al.";
        long cost=price(p,tier,batch);
        long reserve=ShipRoomRegistry.feEmergencyReserve(ship);
        if (LongFEEnergySystem.consume(level,ship,cost,reserve,true)!=cost) return "Rezerv üzerinde "+cost+" FE gerekli.";
        if(preview)return null;
        if (LongFEEnergySystem.consume(level,ship,cost,reserve,false)!=cost) return "CHAMBER // POWER LOST";
        tray.input().shrink(batch);
        tray.setItem(2,stack);
        ChapterOne.award(p,"casting");
        return "Döküm "+tier+" • "+count+" külçe / "+cost+" FE / "+studies.size()+" analiz";
    }

    /** Interior is 3x2x3. The controller is the center of the lower interior layer. */
    static int room(ServerLevel level,BlockPos pos) {
        return checkRoom(level,pos,true);
    }

    static int checkRoom(ServerLevel level,BlockPos pos,boolean production) {
        int furnaces=0, doors=0;
        BlockPos entrance=null;
        for(int y=-1;y<=2;y++) for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++) {
            BlockPos at=pos.offset(x,y,z);
            if (!level.hasChunkAt(at)) return 0;
            var state=level.getBlockState(at);
            boolean wall=Math.abs(x)==2 || Math.abs(z)==2;
            if (y==-1 || y==2 || wall) {
                if (wall && (y==0 || y==1) && state.is(Blocks.IRON_DOOR) && (x==0 || z==0)) {
                    if (state.getValue(DoorBlock.HALF)!=(y==0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER)
                            || state.getValue(DoorBlock.OPEN)) return 0;
                    if (y==0) entrance=at;
                    else if (!at.below().equals(entrance)) return 0;
                    doors++;
                } else if (!state.isCollisionShapeFullBlock(level,at)) return 0;
            } else if (x!=0 || y!=0 || z!=0) {
                if (production && state.is(Blocks.BLAST_FURNACE) && y==0) furnaces++;
                else if (!state.isAir() && !state.is(Blocks.STONE_BUTTON)) return 0;
            }
        }
        if (doors!=2) return 0;
        if (!production) return 1;
        return furnaces>=1 && furnaces<=3 ? furnaces : 0;
    }
}
