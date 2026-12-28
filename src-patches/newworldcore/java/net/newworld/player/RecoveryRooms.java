package net.newworld.player;

import java.util.List;
import net.drgmes.dwm.blocks.tardis.misc.tardisarsdestroyer.TardisArsDestroyerBlockEntity;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid="newworldcore")
public final class RecoveryRooms {
    private RecoveryRooms(){}
    private record Bay(String key,String controller,String desk,String help){}
    private static final List<Bay> BAYS=List.of(
        new Bay("laboratory","research_console","smithing_table","Bakır → güç devresi. Kömür → FE. Alet yükseltmek için ana elde alet, diğer elde kart."),
        new Bay("archive","archive_console","cartography_table","Kağıt → yapı analizi. Ametist → L3. Çipi merkezdeki konsola okut."),
        new Bay("foundry","production_controller","stonecutter","Ham metali merkezde işle. İlk fırın bağlı. İki ek fırınla kapasiteyi artırabilirsin."));
    private static String id(ServerLevel w,BlockPos pos){
        return BuiltInRegistries.BLOCK.getKey(w.getBlockState(pos).getBlock()).toString();
    }
    private static boolean fits(ServerLevel w,BlockPos pos,Bay b){
        return id(w,pos).equals("kubejs:"+b.controller()) && ProductionChamber.checkRoom(w,pos,b.key().equals("foundry"))>0;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void use(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND || e.getEntity().isShiftKeyDown()
                || e.getUseBlock()==TriState.FALSE || e.getUseItem()==TriState.FALSE)return;
        String name=BuiltInRegistries.BLOCK.getKey(e.getLevel().getBlockState(e.getPos()).getBlock()).toString();
        for(var b:BAYS)if(name.equals("kubejs:"+b.key()+"_panel")){
            e.setCancellationResult(InteractionResult.SUCCESS);
            e.setCanceled(true);
            if(!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.mayBuild() || !Expedition.aboard(p))return;
            for(var z:Direction.Plane.HORIZONTAL){
                // .80 wall console faces the bay. .78/.79 service stands used a diagonal offset.
                var pos=e.getPos().relative(z,11).below();
                if(!p.level().hasChunkAt(pos) || !fits(p.serverLevel(),pos,b)){
                    pos=e.getPos().relative(z,2).relative(z.getCounterClockWise(),4).below();
                    if(!p.level().hasChunkAt(pos) || !fits(p.serverLevel(),pos,b))continue;
                }
                String result=b.help();
                if(b.key().equals("laboratory")){
                    if(ChapterOne.done(p,"horizon"))ChapterOne.award(p,"console");
                    String refit=ExpeditionKit.refit(p);
                    if(refit!=null)result=refit;
                    else if(p.getMainHandItem().isEmpty())result=ExpeditionKit.charge(p)+" "+result;
                }else if(b.key().equals("archive") && ChapterOne.done(p,"grid")){
                    ChapterOne.award(p,"archive_room");
                    Expedition.menu(p);
                }else if(b.key().equals("foundry")){
                    if(ChapterOne.done(p,"metals"))ChapterOne.award(p,"kiln");
                    result="Bağlı fırın • "+ProductionChamber.room(p.serverLevel(),pos)+" / 3 • "+result;
                }
                p.sendSystemMessage(Component.literal("§b◇ "+result));
                return;
            }
            p.sendSystemMessage(Component.literal("§eKapıyı kapat. Merkez konsolu ve oda duvarlarını kontrol et."));
        }
    }

    // Old templates have the same footprint. Locate actual ARS anchors in loaded chunks only.
    // Match the .78 shell, never replace a block, never rebuild a player-modified room.
    static void checkLegacy(ServerPlayer p){
        if(p.tickCount%80!=0 || !p.mayBuild())return;
        var w=p.serverLevel();
        var c=p.chunkPosition();
        for(int x=c.x-1;x<=c.x+1;x++)for(int z=c.z-1;z<=c.z+1;z++){
            var chunk=w.getChunkSource().getChunkNow(x,z);
            if(chunk==null)continue;
            for(var be:List.copyOf(chunk.getBlockEntities().values())){
                if(!(be instanceof TardisArsDestroyerBlockEntity a) || a.arsStructureName==null
                        || !a.getBlockPos().closerToCenterThan(p.position(),16))continue;
                for(var b:BAYS)if(a.arsStructureName.equals("rooms_new_world_recovery_"+b.key()))
                    retrofit(p,a.getBlockPos(),b);
            }
        }
    }
    private static void retrofit(ServerPlayer p,BlockPos start,Bay b){
        var w=p.serverLevel();
        var tag=Expedition.state(p);
        String key="bay79_"+start.asLong();
        if(tag.contains(key))return;
        for(var z:Direction.Plane.HORIZONTAL){
            var center=start.relative(z,6).above();
            var right=z.getCounterClockWise();
            var desk=start.relative(z,4).relative(right,4).above();
            var panel=start.relative(z,4).relative(right,-4).above(2);
            if(!w.hasChunksAt(center.offset(-6,-1,-6),center.offset(6,4,6))
                    || !id(w,center.below()).equals("newworldmatrix:ship_light_panel")
                    || !w.getBlockState(start.relative(z,4).above()).is(Blocks.IRON_DOOR))continue;
            if(id(w,panel).equals("kubejs:"+b.key()+"_panel")) {tag.putBoolean(key,true);return;}
            if(ProductionChamber.checkRoom(w,center,false)==0)continue;
            if(!free(w,center) || !free(w,panel) || !free(w,desk) || !free(w,panel.below())
                    || (b.key().equals("foundry") && !free(w,center.relative(z))))continue;
            // The uncommissioned .78 bay had open air at its desk and no controller.
            place(w,center,"kubejs:"+b.controller());
            if(b.key().equals("foundry"))place(w,center.relative(z),"minecraft:blast_furnace");
            place(w,panel.below(),"newworldshipdecor:ship_hull_dark_normal");
            place(w,panel,"kubejs:"+b.key()+"_panel");
            place(w,desk,"minecraft:"+b.desk());
            var socket=start.relative(z,12).above(2);
            if(id(w,socket).equals("dwm:tardis_ars_creator")){
                // An unused .78 socket opened into the void. Leave connected passages untouched.
                for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++){
                    var edge=socket.relative(right,dx).above(dy);
                    if(free(w,edge))place(w,edge,dy==1?"newworldmatrix:ship_light_panel":"newworldshipdecor:ship_hull_dark_normal");
                }
            }
            tag.putBoolean(key,true);
            p.sendSystemMessage(Component.literal("§bKurtarma • Boş odaya kontrol ünitesi ve bakım paneli bağlandı."));
            return;
        }
    }
    private static boolean free(ServerLevel w,BlockPos pos){
        return w.isEmptyBlock(pos) && w.getEntitiesOfClass(net.minecraft.world.entity.Entity.class,new AABB(pos),e->!e.isSpectator()).isEmpty();
    }
    private static void place(ServerLevel w,BlockPos at,String key){
        var block=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(key));
        if(w.isEmptyBlock(at) && block!=Blocks.AIR)w.setBlockAndUpdate(at,block.defaultBlockState());
    }
}
