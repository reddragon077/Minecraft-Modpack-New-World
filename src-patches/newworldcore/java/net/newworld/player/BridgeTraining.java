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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import static net.newworld.player.ChapterOne.*;

/** Proofs come from the owned ship, its HUD and real blocks on the upper deck. */
@EventBusSubscriber(modid="newworldcore")
public final class BridgeTraining {
    private BridgeTraining(){}
    private static final String[] LESSONS={"briefing","suit","me_tour","matter_tour","radar_tour","mining_tour","clearance"};
    private static final String[] BLOCKS={"ae2:cable_bus","replication:replication_terminal","newworldcore:structure_radar","newworldcore:mining_terminal"};
    private static final int[][][] STOPS={{{13,-2},{13,2}},{{-12,-2},{-12,2},{-13,-1},{-13,1}},{{14,-1}},{{-14,-1}}};
    private static final String[] NOTES={
        "ME • Doğudaki üretim ekranı ağa bağlı hücreleri okur. Bir eşyayı bırakıp geri alabilirsin.",
        "Replication • Doğal kaynakların örüntüleri çipte, madde tanklarda tutulur. Çoğaltıcıyı ileride kuracaksın.",
        "Radar • Adayları burada bul. Kesin kayıt için yüzeyde N → Tarama kullan. Seyir terminali hemen yanında.",
        "Madencilik • El frenini çekmeden kazı başlamaz. Çıktılar ortadaki toplama tamponuna gider. Şimdi girişe dön."
    };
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
                for(String key:LESSONS)award(p,key);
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
        else if(done(p,"briefing"))award(p,"suit");
    }
    static int progress(ServerPlayer p,boolean opened){
        var tag=Expedition.state(p);
        if(!locked(p) && tag.getInt("replay79")>0){
            if(opened && tag.getInt("replay79")==1 && Expedition.aboard(p))tag.putInt("replay79",2);
            return tag.getInt("replay79");
        }
        if(!locked(p))return 0;
        if(opened && Expedition.aboard(p))award(p,"briefing");
        for(int i=0;i<LESSONS.length;i++)if(!done(p,LESSONS[i]))return i+1;
        return 0;
    }
    static void tick(ServerPlayer p){
        var m=Expedition.owner(p);
        if(m==null)return;
        var tag=Expedition.state(p);
        if(!tag.contains("tour79") || !tag.getBoolean("issued79") || !tag.getBoolean("cell79") || locked(p))start(p,m);
        RecoveryRooms.checkLegacy(p);
        int stage=progress(p,false);
        if(stage>=3 && stage<=6){
            for(int[] at:STOPS[stage-3])if(visit(p,new BlockPos(at[0],129,at[1]),stage-3))return;
        }else if(stage==7 && p.distanceToSqr(0.5,128,-19.5)<16 && ExpeditionKit.suit(p)){
            if(tag.getInt("replay79")==7) {
                tag.remove("replay79");
                note(p,"Tekrar turu tamamlandı. Girişteki iki ARS paneli yeni odalar kurar.");
                return;
            }
            m.setDoorsLockState(false,p);
            m.setDoorsOpenState(true);
            award(p,"clearance");
            tag.putBoolean("tour79",false);
            note(p,"Kapı açıldı. Girişteki iki ARS paneli yeni odalar kurar. Hayatta Kalma → ilk saha gezisi.");
        }
    }
    private static boolean visit(ServerPlayer p,BlockPos pos,int index){
        if(!pos.closerToCenterThan(p.position(),3.8) || !p.serverLevel().hasChunkAt(pos))return false;
        var block=p.serverLevel().getBlockState(pos).getBlock();
        if(!BuiltInRegistries.BLOCK.getKey(block).toString().equals(BLOCKS[index]))return false;
        if(Expedition.state(p).getInt("replay79")>0) Expedition.state(p).putInt("replay79",index+4);
        else award(p,LESSONS[2+index]);
        note(p,NOTES[index]);
        return true;
    }
    @SubscribeEvent
    public static void protectStations(BlockEvent.BreakEvent e){
        if(!(e.getPlayer() instanceof ServerPlayer p) || p.isCreative() || !locked(p) || !Expedition.aboard(p))return;
        for(int[][] stop:STOPS)for(int[] at:stop)if(e.getPos().equals(new BlockPos(at[0],129,at[1]))){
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
        if(stage>=3 && stage<=6)visit(p,e.getPos(),stage-3);
    }
}
