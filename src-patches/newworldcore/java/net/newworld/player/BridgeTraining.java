package net.newworld.player;

import appeng.api.stacks.AEItemKey;
import appeng.blockentity.misc.InterfaceBlockEntity;
import appeng.blockentity.storage.DriveBlockEntity;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.newworld.core.RoomControllerBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import static net.newworld.player.ChapterOne.*;

/** Each step is checked on the server, in the owner's own interior. */
@EventBusSubscriber(modid="newworldcore")
public final class BridgeTraining {
    private BridgeTraining(){}
    private record Stop(String lesson,String block,String note,BlockPos... positions){}
    private static final Stop[] STOPS={
        new Stop("me_tour","ae2:cable_bus","ME • Doğudaki üretim ekranı ağa bağlı hücreleri okur. Bir eşyayı bırakıp geri alabilirsin.",
                new BlockPos(13,129,-2),new BlockPos(13,129,2)),
        new Stop("matter_tour","replication:replication_terminal","Replication • Örüntüleri çipte, maddeyi tanklarda tut. Çoğaltıcıyı ileride kuracaksın.",
                new BlockPos(-12,129,-2),new BlockPos(-12,129,2),new BlockPos(-13,129,-1),new BlockPos(-13,129,1)),
        new Stop("radar_tour","newworldcore:structure_radar","Radar • Adayları burada bul. Kesin kayıt için yüzeyde N → Tarama kullan.",
                new BlockPos(14,129,-1)),
        new Stop("mining_tour","newworldcore:mining_terminal","Kazı için el frenini çek ve terminalden başlat. Şimdi X 0, Z -20 asansörüne git. İki kez eğilerek Y 110'a in.",
                new BlockPos(-14,129,-1)),
        new Stop("fe_tour","newworldcore:fe_room_controller","FE matrisi • Makineler ve zırh bu depoyu kullanır. I/O enerji aktarır. Acil dönüş rezervi ayrı tutulur. Şimdi batıya, motora git.",
                new BlockPos(0,112,-15)),
        new Stop("engine_tour","newworldcore:engine_room_controller","Motor matrisi • İtki ve menzili buradan izle. Uçuştan önce motor durumunu ve el frenini kontrol et. Doğuda Warp var.",
                new BlockPos(-5,112,-20)),
        new Stop("warp_tour","newworldcore:warp_room_controller","Warp matrisi • Dönüştürücü FE ile WE üretir. 300 WE sonrası inci gerekir. Asansöre dön, iki kez zıpla.",
                new BlockPos(12,112,-20))
    };
    private static final int FIRST=3;
    static final int END=FIRST+STOPS.length;
    private static void note(ServerPlayer p,String text){p.sendSystemMessage(Component.literal("§b◇ TANIK §r"+text));}
    // The original bridge template contains a six-slot test payload. Match it exactly at creation,
    // before installing a cell. Never run this against a player's existing network.
    static void commission(TardisStateManager ship){
        var w=ship.getWorld();
        if(!(w.getBlockEntity(new BlockPos(13,125,-1)) instanceof InterfaceBlockEntity port))return;
        var stock=port.getInterfaceLogic().getStorage();
        int[] counts={64,64,8,64,64,35};
        if(stock.size()<counts.length)return;
        for(int i=0;i<stock.size();i++){
            if(i>=counts.length){
                if(stock.getStack(i)!=null)return;
            }else if(stock.getAmount(i)!=counts[i] || !AEItemKey.of(i<3?Items.COAL:Items.DIAMOND).equals(stock.getKey(i)))return;
        }
        stock.clear();
        port.setChanged();
    }
    static void start(ServerPlayer p,TardisStateManager m){
        var tag=Expedition.state(p);
        if(!tag.contains("tour79")){
            // A previously travelled character keeps every unlocked action and FTB dependency.
            boolean prior=done(p,"return_home") || done(p,"bench") || done(p,"grid") || tag.getBoolean("away");
            tag.putBoolean("tour79",!prior);
            if(prior){
                award(p,"briefing");
                award(p,"suit");
                for(var stop:STOPS)award(p,stop.lesson());
                award(p,"clearance");
                note(p,"Eski sefer izinlerin geçerli. N → Sefer → Gemi turunu tekrarla ile sistemleri gezebilirsin.");
            }
        }
        ExpeditionKit.issue(p);
        if(locked(p)){
            if(m.isDoorsOpened()) m.setDoorsOpenState(false);
            if(!m.isDoorsLocked())m.setDoorsLockState(true,p);
        }
        if(!tag.getBoolean("cell79")){
            var pos=new BlockPos(13,125,1);
            if(m.getWorld().hasChunkAt(pos) && m.getWorld().getBlockEntity(pos) instanceof DriveBlockEntity drive){
                var inv=drive.getInternalInventory();
                if(inv.isEmpty()){
                    var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:item_storage_cell_1k")));
                    if(stack.isEmpty() || !inv.insertItem(0,stack,false).isEmpty())return;
                    drive.setChanged();
                }
                tag.putBoolean("cell79",true);
            }
        }
    }
    static boolean locked(ServerPlayer p){
        return Expedition.state(p).getBoolean("tour79") && !done(p,"clearance");
    }
    static String replay(ServerPlayer p){
        if(!Expedition.aboard(p) || locked(p) || !done(p,"clearance"))return "Önce kendi geminde ilk turu tamamla.";
        var tag=Expedition.state(p);
        if(tag.getInt("replay79")>0){
            tag.remove("replay79");
            return "Tekrar turu kapandı.";
        }
        tag.putInt("replay79",1);
        return "N → Sefer ile tekrar başla. İstediğin an turu bitirebilirsin.";
    }
    static void inspected(ServerPlayer p){
        if(Expedition.state(p).getInt("replay79")==2) Expedition.state(p).putInt("replay79",3);
        else if(done(p,"briefing")&&!done(p,"suit")){
            award(p,"suit");
            note(p,"Yaşam Güvertesi açıldı. Mutfak, revir ve arındırma kullanımına hazır.");
        }
    }
    static int progress(ServerPlayer p,boolean opened){
        var tag=Expedition.state(p);
        if(!locked(p) && tag.getInt("replay79")>0){
            if(opened && tag.getInt("replay79")==1 && Expedition.aboard(p))tag.putInt("replay79",2);
            return tag.getInt("replay79");
        }
        if(!locked(p))return 0;
        if(opened && Expedition.aboard(p))award(p,"briefing");
        if(!done(p,"briefing"))return 1;
        if(!done(p,"suit"))return 2;
        for(int i=0;i<STOPS.length;i++)if(!done(p,STOPS[i].lesson()))return FIRST+i;
        return END;
    }
    static void tick(ServerPlayer p){
        var m=Expedition.owner(p);
        if(m==null)return;
        var tag=Expedition.state(p);
        if(!tag.contains("tour79") || !tag.getBoolean("issued79") || !tag.getBoolean("cell79") || locked(p))start(p,m);
        if(!tag.getBoolean("tour80")){
            // A .79 player who has left the ship should never have the old exit permission revoked.
            if(done(p,"clearance")){
                for(var stop:STOPS)if(!done(p,stop.lesson()))award(p,stop.lesson());
                note(p,"Matris turu eklendi. N → Sefer → Gemi turunu tekrarla ile tekrar gezebilirsin.");
            }
            tag.putBoolean("tour80",true);
        }
        RecoveryRooms.checkLegacy(p);
        int stage=progress(p,false);
        if(stage>=FIRST && stage<END){
            int index=stage-FIRST;
            for(var pos:STOPS[index].positions())if(visit(p,pos,index))return;
        }else if(stage==END && Math.abs(p.getY()-128)<1.5 && p.distanceToSqr(0.5,128,-19.5)<16 && ExpeditionKit.suit(p)){
            if(tag.getInt("replay79")==END) {
                tag.remove("replay79");
                note(p,"Tekrar turu tamamlandı. Yeni odalar Köz’e indikten sonra açılır.");
                return;
            }
            m.setDoorsLockState(false,p);
            m.setDoorsOpenState(true);
            award(p,"clearance");
            tag.putBoolean("tour79",false);
            note(p,"Kapı açıldı. Yeni odalar Köz’e indikten sonra açılır. Hayatta Kalma → ilk saha gezisi.");
        }
    }
    // A validated click on the new casing is itself a visit. The opposite edge can be
    // several blocks from the original controller, beyond the proximity tour radius.
    static void visitTerminal(ServerPlayer p,boolean radar){
        int index=radar?2:3;
        if(progress(p,false)==index+FIRST)teach(p,index);
    }
    static void visitBank(ServerPlayer p,BlockPos controller){
        int index=progress(p,false)-FIRST;
        if(index<0||index>=STOPS.length||!STOPS[index].block().endsWith("_room_controller"))return;
        for(var at:STOPS[index].positions())if(at.equals(controller)){
            teach(p,index);
            return;
        }
    }
    private static boolean visit(ServerPlayer p,BlockPos pos,int index){
        var stop=STOPS[index];
        boolean matrix=stop.block().endsWith("_room_controller");
        if(!pos.closerToCenterThan(p.position(),3.8) || !p.serverLevel().hasChunkAt(pos))return false;
        if(matrix && (p.getY()<109 || p.getY()>111.5))return false;
        var block=p.serverLevel().getBlockState(pos).getBlock();
        if(!BuiltInRegistries.BLOCK.getKey(block).toString().equals(stop.block()))return false;
        if(matrix && !(p.serverLevel().getBlockEntity(pos) instanceof RoomControllerBlockEntity))return false;
        teach(p,index);
        return true;
    }
    private static void teach(ServerPlayer p,int index){
        var stop=STOPS[index];
        var tag=Expedition.state(p);
        if(tag.getInt("replay79")>0)tag.putInt("replay79",index+FIRST+1);
        else award(p,stop.lesson());
        note(p,stop.note());
    }
    @SubscribeEvent
    public static void protectStations(BlockEvent.BreakEvent e){
        if(!(e.getPlayer() instanceof ServerPlayer p) || p.isCreative() || !locked(p) || !Expedition.aboard(p))return;
        var pos=e.getPos();
        if(Math.abs(pos.getX())<=1 && Math.abs(pos.getZ()+20)<=1
                && (pos.getY()==109 || pos.getY()==123 || pos.getY()==127)){
            e.setCanceled(true);
            note(p,"Asansörde aşağı inmek için eğil, yukarı çıkmak için zıpla.");
            return;
        }
        for(var stop:STOPS)for(var at:stop.positions())if(pos.equals(at)){
            e.setCanceled(true);
            note(p,"Tur bitene kadar köprü istasyonları korunuyor.");
            return;
        }
    }
    @SubscribeEvent
    public static void interact(PlayerInteractEvent.RightClickBlock e){
        if(!(e.getEntity() instanceof ServerPlayer p) || !locked(p) || !Expedition.aboard(p))return;
        if(BuiltInRegistries.BLOCK.getKey(p.level().getBlockState(e.getPos()).getBlock()).toString().startsWith("dwm:tardis_doors")){
            e.setCanceled(true);
            note(p,"Önce Gemi Tanıtımı • N → Sefer");
            return;
        }
        int stage=progress(p,false);
        if(stage>=FIRST && stage<END){
            int index=stage-FIRST;
            for(var at:STOPS[index].positions())if(at.equals(e.getPos()))visit(p,at,index);
        }
    }
}
