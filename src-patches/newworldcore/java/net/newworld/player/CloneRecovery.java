package net.newworld.player;

import com.breakinblocks.neosync.api.shell.ServerShell;
import com.breakinblocks.neosync.common.block.entity.ShellConstructorBlockEntity;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.common.tardis.systems.TardisSystemFlight;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.newworld.core.ShipRoomRegistry;
import net.newworld.core.WarpEnergySystem;
import java.util.UUID;

import static net.newworld.player.ChapterOne.*;

/** The player carries a private black box. NeoSync owns the bodies, inventory switch and animation. */
@EventBusSubscriber(modid="newworldcore")
public final class CloneRecovery {
    private CloneRecovery(){}
    static final int PLAN=110, FLY=111, CANCEL=112;
    private static final String LOSS="lastLoss", MARK="nwRecoveryId";
    private static void say(ServerPlayer p,String text){
        p.sendSystemMessage(Component.literal("§b◇ TANIK §r"+text));
    }

    // Use NeoSync's per-player index, not fixed block positions or a scan of the interior.
    private record Pods(int ready,int progress,boolean armed){}
    private static Pods pods(ServerPlayer p,ServerLevel deck,boolean bind){
        if(deck==null || !(p instanceof ServerShell shell))return new Pods(0,-1,false);
        int ready=0,progress=-1;
        for(var s:shell.getAvailableShellStates().toList()){
            if(!shell.canBeApplied(s)||s.isVirtual()||s.isManualOnly()||!deck.dimension().location().equals(s.getWorld()))continue;
            if(deck.hasChunkAt(s.getPos())){
                if(!(deck.getBlockEntity(s.getPos()) instanceof ShellConstructorBlockEntity pod))continue;
                var actual=pod.getShellState();
                if(actual==null||!s.getUuid().equals(actual.getUuid())||!shell.canBeApplied(actual))continue;
            }else if(bind)continue;
            if(shell.canAutoSyncInto(s))ready++;
            else if(s.getProgress()<1)progress=Math.max(progress,(int)(100*s.getProgress()));
        }
        // A natural body does not request auto-sync on death. Arm only a crew member
        // with a real, finished, personal deck constructor. Never create a virtual shell.
        if(bind && ready>0 && !shell.isArtificial() && !p.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY))
            shell.changeArtificialStatus(true);
        return new Pods(ready,progress,ready>0&&shell.isArtificial());
    }

    static void tick(ServerPlayer p,CompoundTag data,boolean home){
        if(data.getBoolean("lossNotice")){
            data.remove("lossNotice");
            var loss=data.getCompound(LOSS);
            String where=loss.getBoolean("inside")?"Gemi içi":loss.getString("world");
            String point=where+"  X "+loss.getInt("x")+"  Y "+loss.getInt("y")+"  Z "+loss.getInt("z");
            say(p,"Son ölüm • "+point+"\n§eN → Sefer → Kurtarma§r  /  "+(home?"Yedek bedeni kontrol et.":"Gemiye dönüp rotayı incele."));
        }
        if(!home||p.isCreative())return;
        Pods pods=pods(p,p.serverLevel(),true);
        if((pods.ready>0||pods.progress>=0)&&!done(p,"clone_sample"))award(p,"clone_sample");
        if(pods.armed){
            if(!data.getBoolean("cloneReady"))say(p,"Klon hazır. Otomatik dönüş etkin. N → Sefer → Kurtarma");
            if(!done(p,"clone_ready"))award(p,"clone_ready");
        }else if(data.getBoolean("cloneReady"))say(p,"Hazır klon yok. Bir sonraki sefer için boş kapsüle sağ tıkla.");
        if(data.getBoolean("cloneReady")!=pods.armed)data.putBoolean("cloneReady",pods.armed);
    }

    private static CompoundTag record(ServerPlayer p,CompoundTag data){
        var loss=new CompoundTag();
        var at=p.blockPosition();
        loss.putUUID("id",UUID.randomUUID());
        loss.putString("world",p.level().dimension().location().toString());
        loss.putInt("x",at.getX());loss.putInt("y",at.getY());loss.putInt("z",at.getZ());
        loss.putBoolean("inside","dwm".equals(p.level().dimension().location().getNamespace())&&TardisStateManager.get(p.serverLevel()).isPresent());
        data.put(LOSS,loss);
        data.putBoolean("lossNotice",true);
        data.remove("away");
        return loss;
    }

    // After the bound suit has been removed. Both normal death and in-place NeoSync
    // death drop here. Neither a totem nor switching dimensions runs this handler.
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void drops(LivingDropsEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator())return;
        var data=Expedition.state(p);
        if(!"crew".equals(data.getString("mode")))return;
        var loss=record(p,data);
        for(var drop:e.getDrops()){
            drop.getPersistentData().putUUID(MARK,loss.getUUID("id"));
            drop.lifespan=Math.max(drop.lifespan,15*60*20);
        }
        loss.putBoolean("dropped",!e.getDrops().isEmpty());
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.Clone e){
        if(!e.isWasDeath()||!(e.getOriginal() instanceof ServerPlayer old)||!(e.getEntity() instanceof ServerPlayer p)
                ||old.isCreative()||old.isSpectator())return;
        var data=Expedition.state(p);
        if(!"crew".equals(data.getString("mode")))return;
        var before=Expedition.state(old);
        if(before.getBoolean("lossNotice")&&before.contains(LOSS)){
            data.put(LOSS,before.getCompound(LOSS).copy());
            data.putBoolean("lossNotice",true);
            data.remove("away");
        }else record(old,data);
    }

    @SubscribeEvent
    public static void pickup(ItemEntityPickupEvent.Post e){
        var drop=e.getItemEntity().getPersistentData();
        if(!drop.hasUUID(MARK)||!(e.getPlayer() instanceof ServerPlayer p))return;
        var loss=Expedition.state(p).getCompound(LOSS);
        if(!loss.hasUUID("id")||!drop.getUUID(MARK).equals(loss.getUUID("id"))||loss.getBoolean("found"))return;
        loss.putBoolean("found",true);
        award(p,"recover_item");
        say(p,"İlk eşyanı geri aldın. Diğer eşyalar için son konumu sakladım.");
    }

    private static BlockPos point(CompoundTag loss){
        return new BlockPos(loss.getInt("x"),loss.getInt("y"),loss.getInt("z"));
    }
    private static ServerLevel destination(ServerPlayer p,CompoundTag loss){
        if(!loss.hasUUID("id")||loss.getBoolean("inside"))return null;
        var id=ResourceLocation.tryParse(loss.getString("world"));
        if(id==null)return null;
        ResourceKey<Level> key=ResourceKey.create(Registries.DIMENSION,id);
        if(!key.equals(Level.OVERWORLD)&&!key.equals(Level.NETHER)&&!key.equals(Level.END)
                && Expedition.ROUTES.stream().noneMatch(r->r.world().equals(key)&&done(p,"route_"+r.key())))return null;
        return p.server.getLevel(key);
    }
    private static boolean clear(ServerLevel w,BlockPos at){
        return w.getWorldBorder().isWithinBounds(at) && !w.isOutsideBuildHeight(at.above(2))
                && w.isEmptyBlock(at)&&w.isEmptyBlock(at.above())&&w.isEmptyBlock(at.above(2))
                && Expedition.safe(w,at)&&Expedition.safe(w,at.north());
    }
    // Bounded search on preview only. Never search more than 16 blocks from the signal.
    // No foundations or item teleport. Keep the exact death Y for underground salvage.
    private static BlockPos pad(ServerLevel w,BlockPos at){
        for(int radius=4;radius<=16;radius+=4){
            for(int i=0;i<8;i++){
                int x=(int)Math.round(radius*Math.cos(i*Math.PI/4)),z=(int)Math.round(radius*Math.sin(i*Math.PI/4));
                BlockPos probe=at.offset(x,0,z);
                if(!w.getWorldBorder().isWithinBounds(probe))continue;
                w.getChunkAt(probe);
                if(!w.isOutsideBuildHeight(probe.below())&&clear(w,probe))return probe;
                if(!w.dimensionType().hasCeiling()){
                    var top=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,probe);
                    if(clear(w,top))return top;
                }
            }
        }
        return null;
    }

    private record Quote(UUID id,String ship,ResourceKey<Level> from,BlockPos start,ResourceKey<Level> to,
                         BlockPos pad,int cost,long expires){}
    static final class Route {
        private Quote quote;
        private long nextPlan;
        private static int cost(TardisStateManager m,ServerLevel w,BlockPos to){
            return PlayerNavigation0690.estimateCost(m.getId(),m.getCurrentExteriorDimension(),w.dimension(),m.getCurrentExteriorPosition(),to);
        }
        private String reason(ServerPlayer p,TardisStateManager m,ServerLevel w,CompoundTag loss){
            if(!loss.hasUUID("id"))return "Ölüm kaydı yok. Kapsülünü hazırlayıp sefere çıkabilirsin.";
            if(loss.getBoolean("inside"))return "Gemi içindeki konuma yürüyerek git. Uçuş gerekmiyor.";
            if(m==null||p.serverLevel()!=m.getWorld())return "Önce N → Sefer → Gemiye dön.";
            if(w==null)return "Hedef kapalı. Boyut bağlantısını ve seyir çipini kontrol et.";
            if(m.isBroken()||!DeckLife.idle(m)||m.getCurrentExteriorPosition()==null)return "Gemi hazır değil. İnişin tamamlanmasını bekle.";
            if(BridgeTraining.locked(p))return "Önce gemi turunu bitir.";
            if(!w.getWorldBorder().isWithinBounds(point(loss)))return "Son konum dünya sınırının dışında.";
            if(m.getCurrentExteriorDimension().equals(w.dimension())&&point(loss).distSqr(m.getCurrentExteriorPosition())<=12*12)
                return "Gemi zaten yakın. N → Sefer → Dış kapıdan in.";
            return "";
        }
        void snapshot(ServerPlayer p,CompoundTag v){
            var m=Expedition.owner(p);
            var pods=pods(p,m==null?null:m.getWorld(),false);
            v.putBoolean("aboard",m!=null&&m.getWorld()==p.serverLevel());
            v.putInt("bodies",pods.ready);
            v.putBoolean("armed",pods.armed);
            v.putInt("growth",pods.progress);
            var loss=Expedition.state(p).getCompound(LOSS);
            v.put("loss",loss.copy());
            var w=destination(p,loss);
            var issue=reason(p,m,w,loss);
            v.putString("blocker",issue);
            if(quote==null)return;
            if(!issue.isEmpty()||!current(p,m,w,loss)){
                quote=null;v.putString("hint","Onay süresi doldu veya hedef değişti. Rotayı tekrar incele.");return;
            }
            var at=quote.pad;
            v.putIntArray("landing",new int[]{at.getX(),at.getY(),at.getZ()});
            v.putInt("price",quote.cost);
            v.putInt("supply",WarpEnergySystem.getEnergy(m.getWorld()));
            v.putBoolean("brake",m.isHandbrakeLocked());
            v.putInt("left",(int)(quote.expires-p.serverLevel().getGameTime()+19)/20);
        }
        private boolean current(ServerPlayer p,TardisStateManager m,ServerLevel w,CompoundTag loss){
            return quote!=null&&p.serverLevel().getGameTime()<quote.expires
                    &&quote.id.equals(loss.getUUID("id"))&&quote.ship.equals(m.getId())
                    &&quote.from.equals(m.getCurrentExteriorDimension())&&quote.start.equals(m.getCurrentExteriorPosition())
                    &&quote.to.equals(w.dimension())&&quote.cost==cost(m,w,quote.pad);
        }
        String act(ServerPlayer p,int id){
            if(id==CANCEL){quote=null;return "";}
            var m=Expedition.owner(p);
            var loss=Expedition.state(p).getCompound(LOSS);
            var w=destination(p,loss);
            var issue=reason(p,m,w,loss);
            if(!issue.isEmpty()){quote=null;return issue;}
            long now=p.serverLevel().getGameTime();
            if(id==PLAN){
                if(now<nextPlan)return "Tekrar taramak için bir an bekle.";
                nextPlan=now+40;quote=null;
                var start=m.getCurrentExteriorPosition();
                var dest=point(loss);
                int range=Math.max(512,ShipRoomRegistry.maxRange(m.getId()));
                boolean local=m.getCurrentExteriorDimension().equals(w.dimension());
                if(local&&Math.hypot(start.getX()-dest.getX(),start.getZ()-dest.getZ())>range+24)
                    return "Menzil "+range+" blok. Önce ara uçuşla yaklaş.";
                var at=pad(w,dest);
                if(at==null)return "Kuru iniş yeri yok. Konsoldan yakın bir kara parçası seç.";
                if(local&&start.distSqr(at)>(double)range*range)return "Menzil "+range+" blok. Önce ara uçuşla yaklaş.";
                int price=cost(m,w,at);
                if(price<1)return "Uçuş maliyeti okunamadı.";
                quote=new Quote(loss.getUUID("id"),m.getId(),m.getCurrentExteriorDimension(),start,w.dimension(),at,price,now+300);
                return "";
            }
            if(id!=FLY||!current(p,m,w,loss)){quote=null;return "Önce kurtarma rotasını incele.";}
            if(m.isHandbrakeLocked())return "Önce el frenini bırak.";
            if(WarpEnergySystem.getEnergy(m.getWorld())<quote.cost)return "Sıçrama enerjisi yetersiz.";
            var at=quote.pad;
            quote=null;
            // The target chunk may unload while the pilot considers the quote.
            // Reload exactly the quoted column and check it again, never pin it between clicks.
            w.getChunkAt(at);
            if(!clear(w,at))return "İniş alanı değişti. Rotayı tekrar incele.";
            var result=Voyage.depart(p,m,w,at,"Kurtarma");
            if(m.getSystem(TardisSystemFlight.class).inProgress())say(p,result);
            return result;
        }
    }
}
