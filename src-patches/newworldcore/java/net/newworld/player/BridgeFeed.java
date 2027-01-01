package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.newworld.core.FETierSupport;
import net.newworld.navigation.NavigationDiscoverySavedData;
import static net.newworld.player.PlayerOverview0670.field;

/** One read-only owner feed per viewer. No scan, route creation, click authority or ship IDs on disk. */
@EventBusSubscriber(modid="newworldcore")
public final class BridgeFeed {
    private BridgeFeed(){}
    private static final Map<ServerLevel,Set<BridgeWall.Display>> LIVE=new WeakHashMap<>();
    private static final Map<ServerPlayer,CompoundTag> SENT=new WeakHashMap<>();
    static void track(BridgeWall.Display hub,boolean add){
        if(!(hub.getLevel() instanceof ServerLevel level))return;
        var walls=LIVE.computeIfAbsent(level,k->Collections.newSetFromMap(new WeakHashMap<>()));
        if(add)walls.add(hub);else walls.remove(hub);
    }
    record Frame(int page,CompoundTag data) implements CustomPacketPayload {
        static final Type<Frame> ID=new Type<>(MatrixStation.key("bridge_readout"));
        static final StreamCodec<RegistryFriendlyByteBuf,Frame> CODEC=StreamCodec.of(
            (b,x)->{b.writeInt(x.page);b.writeNbt(x.data);},b->new Frame(b.readInt(),b.readNbt()));
        public Type<Frame> type(){return ID;}
    }
    @SubscribeEvent public static void payload(RegisterPayloadHandlersEvent e){
        e.registrar("1").playToClient(Frame.ID,Frame.CODEC,(s,ctx)->{
            if(s.data!=null)BridgeRenderer.receive(s.page,s.data);
        });
    }
    static void environment(ServerPlayer p){
        var v=new CompoundTag();
        Atmosphere.snapshot(p,v);
        Provisions.snapshot(p,v);
        if(v.getBoolean("home"))Preflight.snapshot(p,v);
        PacketDistributor.sendToPlayer(p,new Frame(-2,v));
    }
    static void open(ServerPlayer p,int page){
        PacketDistributor.sendToPlayer(p,new Frame(page,new CompoundTag()));
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;
        var w=p.serverLevel();
        var walls=LIVE.get(w);
        if(p.isSpectator()||walls==null||walls.isEmpty()||walls.stream().noneMatch(h->
                !h.isRemoved()&&h.getBlockPos().closerToCenterThan(p.position(),48))||!Expedition.aboard(p)){
            if(SENT.remove(p)!=null)PacketDistributor.sendToPlayer(p,new Frame(-1,new CompoundTag()));
            return;
        }
        try{
            var data=sample(p);
            if(!data.equals(SENT.put(p,data))||p.tickCount%60==0)
                PacketDistributor.sendToPlayer(p,new Frame(-1,data));
        }catch(Exception ex){
            if(SENT.remove(p)!=null)PacketDistributor.sendToPlayer(p,new Frame(-1,new CompoundTag()));
            if(p.tickCount%600==0)System.getLogger("NewWorld").log(System.Logger.Level.WARNING,"Bridge feed unavailable",ex);
        }
    }
    static CompoundTag sample(ServerPlayer p)throws Exception{
        var w=p.serverLevel();
        var o=PlayerOverview0670.wall(p);
        var t=new CompoundTag();
        if(o.ship().isEmpty())return t;
        t.putString("room",w.dimension().location().toString());
        t.putLong("fe",o.fe());t.putLong("cap",o.feCapacity());
        t.putLong("we",o.warp());t.putLong("limit",o.warpCapacity());
        t.putInt("arc",Auxiliary.generation(w));
        t.putLong("reserve",FETierSupport.emergencyReserveLongForShip(o.ship()));
        t.putString("motor",o.engine());t.putString("brake",o.brake());t.putString("switch",o.excavator());
        t.putString("dim",o.dimension());t.putString("pos",o.position());
        var nav=PlayerNavigation0690.sample(p);
        if(o.ship().equals(nav.ship())){
            var data=NavigationDiscoverySavedData.get(w);
            var state=((Map<?,?>)field(data,"ships")).get(o.ship());
            if(state!=null){
                var entries=(Map<?,?>)field(state,"discoveries");
                t.putInt("count",entries.size());
                var selected=(NavigationDiscoverySavedData.Discovery)entries.get(field(state,"selectedKey"));
                if(selected!=null){
                    t.putString("target",nav.target().substring(0,Math.min(96,nav.target().length())));
                    t.putString("distance",nav.distance());
                    t.putBoolean("ore","GEOLOGY".equals(selected.kind));
                    if(o.dimension().equals(selected.dimension)){
                        var pos=net.drgmes.dwm.common.tardis.TardisStateManager.get(w).orElseThrow().getCurrentExteriorPosition();
                        t.putInt("dx",selected.x-pos.getX());t.putInt("dz",selected.z-pos.getZ());
                    }
                }
            }
            t.putString("route",nav.route());t.putString("hop",nav.progress());t.putString("cost",nav.estimate());
        }
        var mine=PlayerMining0700.sample(p);
        if(o.ship().equals(mine.ship())){
            t.putString("phase",mine.phase());t.putString("status",mine.status());
            t.putString("scan",mine.scan());t.putString("dug",mine.extraction());
            t.putString("ae",mine.ae());
            for(int i=0;i<Math.min(3,mine.yields().size());i++)t.putString("yield"+i,mine.yields().get(i));
        }
        return t;
    }
}
