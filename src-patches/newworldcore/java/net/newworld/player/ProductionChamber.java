package net.newworld.player;

import java.util.*;
import cy.jdkdigital.productivemetalworks.common.block.entity.CastingBlockEntity;
import cy.jdkdigital.productivemetalworks.common.block.entity.FoundryControllerBlockEntity;
import cy.jdkdigital.productivemetalworks.common.block.entity.FoundryDrainBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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

    static long price(ServerPlayer p) {
        return 500L*CrewSkills.efficiency(p,"kiln","casting")/100;
    }

    // Search loaded block entities only while the station is open. Never ticket
    // chunks. The closest formed controller on this deck wins.
    static FoundryControllerBlockEntity controller(ServerLevel level,BlockPos pos) {
        FoundryControllerBlockEntity best=null;
        double distance=121;
        for (int x=(pos.getX()-10)>>4;x<=(pos.getX()+10)>>4;x++) {
            for (int z=(pos.getZ()-10)>>4;z<=(pos.getZ()+10)>>4;z++) {
                var chunk=level.getChunkSource().getChunkNow(x,z);
                if (chunk==null) continue;
                for (var be:chunk.getBlockEntities().values()) {
                    if (!(be instanceof FoundryControllerBlockEntity foundry) || be.isRemoved()) continue;
                    var at=be.getBlockPos();
                    double d=at.distSqr(pos);
                    if (d>100 || d>=distance || Math.abs(pos.getY()-at.getY())>2) continue;
                    var data=foundry.getMultiblockData();
                    if (data==null || data.volume()<1 || !at.equals(data.controllerPos())) continue;
                    distance=d;
                    best=foundry;
                }
            }
        }
        return best;
    }

    // The casting table holds a preview during cooling. Only extract a finished
    // item from a table fed by a tap on this controller's own drain.
    private static String collect(ServerPlayer p,StationSlots tray,FoundryControllerBlockEntity foundry,Set<String> studies) {
        var level=p.serverLevel();
        for (var drain:foundry.getMultiblockData().peripherals()) {
            if (!level.hasChunkAt(drain) || !(level.getBlockEntity(drain) instanceof FoundryDrainBlockEntity)) continue;
            for (var dir:net.minecraft.core.Direction.Plane.HORIZONTAL) {
                var tap=drain.relative(dir);
                if (!level.hasChunkAt(tap)) continue;
                var state=level.getBlockState(tap);
                if (!BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals("productivemetalworks:foundry_tap")
                        || state.getValue(BlockStateProperties.HORIZONTAL_FACING)!=dir) continue;
                if (!(level.getBlockEntity(tap.below()) instanceof CastingBlockEntity table)
                        || table.isCooling() || !BuiltInRegistries.BLOCK.getKey(table.getBlockState().getBlock())
                            .toString().equals("productivemetalworks:casting_table")) continue;
                var handler=table.getItemHandler();
                var sample=handler.extractItem(0,1,true);
                if (sample.isEmpty()) continue;
                String result=BuiltInRegistries.ITEM.getKey(sample.getItem()).toString();
                if (studies.stream().noneMatch(raw->result.equals(PRODUCTS.get(raw)))) continue;
                var stack=handler.extractItem(0,1,false);
                if (stack.isEmpty()) continue;
                tray.setItem(2,stack);
                table.setChanged();
                table.sync(level);
                ChapterOne.award(p,"casting");
                return "Külçe döküm masasından alındı.";
            }
        }
        return "Analizli metal • Musluğu aç. Külçe kalıplı masada soğuyunca tekrar dene.";
    }

    static String run(ServerPlayer p, BlockPos pos,StationSlots tray) throws Exception {
        var level=p.serverLevel();
        var link=PlayerShipLink0680.resolve(p);
        if (link.ship()==null || !link.snapshot().allowed() || !"ON BOARD".equals(link.snapshot().reason())
                || Expedition.owner(p)==null || checkRoom(level,pos,true)==0) return "Kendi gemindeki bölmeyi kapat.";
        var foundry=controller(level,pos);
        if (foundry==null) return "En fazla 10 blok ötede çalışan PMW çoklu blok yapısı gerekli.";
        if (!ChapterOne.done(p,"metals")) return "Önce laboratuvarda ham metali araştır.";
        ChapterOne.award(p,"kiln");
        if (!tray.output().isEmpty()) return "Önce ürünü al.";
        String ship=link.ship().id();
        var studies=surveyed(level,ship);
        if (tray.input().isEmpty()) return collect(p,tray,foundry,studies);
        String input=BuiltInRegistries.ITEM.getKey(tray.input().getItem()).toString();
        if (!studies.contains(input)) return "Ham metalin yatağını ziyaret edip analiz et.";
        if (foundry.getCoilType()==cy.jdkdigital.productivemetalworks.util.CoilType.FLUID && foundry.getFuel().isEmpty())
            return "Önce döküm tankına lav koy.";
        var handler=foundry.getItemHandler();
        var one=tray.input().copyWithCount(1);
        if (!ItemHandlerHelper.insertItemStacked(handler,one.copy(),true).isEmpty()) return "PMW girişi dolu veya metal desteklenmiyor.";
        long cost=price(p);
        long reserve=ShipRoomRegistry.feEmergencyReserve(ship);
        if (LongFEEnergySystem.consume(level,ship,cost,reserve,true)!=cost) return "Rezerv üzerinde "+cost+" FE gerekli.";
        if (LongFEEnergySystem.consume(level,ship,cost,reserve,false)!=cost) return "Aktarım için enerji yetersiz.";
        if (!ItemHandlerHelper.insertItemStacked(handler,one,false).isEmpty()) {
            LongFEEnergySystem.add(level,ship,cost,false);
            return "PMW girdiyi reddetti.";
        }
        tray.input().shrink(1);
        foundry.setChanged();
        return "1 ham metal aktarıldı. Tankı besle ve musluğu aç.";
    }

    /** Interior is 3x2x3. The controller is the center of the lower interior layer. */
    static int room(ServerLevel level,BlockPos pos) {
        return checkRoom(level,pos,true);
    }

    static int checkRoom(ServerLevel level,BlockPos pos,boolean production) {
        int doors=0;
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
                if (production && state.is(Blocks.BLAST_FURNACE) && y==0) continue; // existing saves
                if (!state.isAir() && !state.is(Blocks.STONE_BUTTON)) return 0;
            }
        }
        return doors==2 ? 1 : 0;
    }
}
