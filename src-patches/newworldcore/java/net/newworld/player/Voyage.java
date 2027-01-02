package net.newworld.player;

import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.common.tardis.systems.TardisSystemFlight;
import net.drgmes.dwm.common.tardis.systems.TardisSystemMaterialization;
import net.minecraft.core.BlockPos;
import net.newworld.core.WarpEnergySystem;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import static net.newworld.player.ChapterOne.*;
import static net.newworld.player.Expedition.*;

/** The route identifies a destination. The Doctor flight system owns departure, cost and the exterior. */
public final class Voyage {
    private Voyage(){}
    // One short-lived ticket near the actual departure coordinates. Never generate on a worker
    // of our own, move the ship, place a raft, or spend energy until the player confirms.
    private static final TicketType<ChunkPos> APPROACH=TicketType.create("newworld_koz_approach",
            java.util.Comparator.comparingLong(ChunkPos::toLong),600);
    private static final WeakHashMap<ServerPlayer,ChunkPos> prepared=new WeakHashMap<>();

    private static void prepareFirstLanding(ServerPlayer p,TardisStateManager ship){
        if(!Level.OVERWORLD.equals(ship.getCurrentExteriorDimension())||ship.isBroken()
                ||p.isSpectator()||!done(p,"route_koz")||done(p,"arrived_koz"))return;
        var at=ship.getCurrentExteriorPosition();
        if(at==null)return;
        var centre=new ChunkPos(at);
        if(centre.equals(prepared.get(p))||WarpEnergySystem.getEnergy(ship.getWorld())<990
                ||Helm.cooldown(ship.getSystem(TardisSystemFlight.class),ship.getWorld().getGameTime())>200
                ||PlayerAlerts0720.engineStatus(ship.getId(),1)!=0)return;
        var target=p.server.getLevel(ROUTES.getFirst().world());
        if(target==null||!target.getWorldBorder().isWithinBounds(at))return;
        prepared.put(p,centre);
        target.getChunkSource().addRegionTicket(APPROACH,centre,2,centre);
    }
    private static boolean localSystem(ResourceKey<?> key){
        return key.equals(Level.OVERWORLD) || key.location().getNamespace().equals("sefer");
    }
    public static boolean sameSector(ResourceKey<?> a,ResourceKey<?> b){
        return localSystem(a) && localSystem(b);
    }
    private static Route route(ResourceKey<?> to){
        for(var r:ROUTES)if(r.world().equals(to))return r;
        return null;
    }
    public static boolean authorized(TardisStateManager ship){
        if(MatrixService.testing(ship.getWorld()))return false;
        var dest=ship.getDestinationExteriorDimension();
        var from=ship.getCurrentExteriorDimension();
        if(dest==null || dest.equals(from))return true;
        var target=route(dest);
        if(target==null && route(from)==null)return true;
        var world=ship.getWorld();
        if(world==null || ship.getOwner()==null)return false;
        var p=world.getServer().getPlayerList().getPlayer(ship.getOwner());
        if(p==null || p.serverLevel()!=world)return false;
        if(p.isCreative())return true;
        if(target!=null && !done(p,"route_"+target.key())){
            p.sendSystemMessage(Component.literal("§eÖnce "+target.name()+" çipini seyir arşivinde okut."));
            return false;
        }
        if(target!=null && target.key().equals("koz") && !done(p,"arrived_koz"))Preflight.warn(p);
        return true;
    }
    static void arrival(ServerPlayer p){
        var t=state(p);
        if(!t.getBoolean("flying85") && p.tickCount%100!=0)return;
        var ship=owner(p);
        if(ship==null || ship.getSystem(TardisSystemFlight.class).inProgress())return;
        var mat=ship.getSystem(TardisSystemMaterialization.class);
        if(mat.inProgress() || !mat.isMaterialized())return;
        t.remove("flying85");
        prepareFirstLanding(p,ship);
        var r=route(ship.getCurrentExteriorDimension());
        if(r!=null && done(p,"route_"+r.key())){
            t.putBoolean("arrived85",true);
            if(!done(p,"arrived_"+r.key())) {
                award(p,"arrived_"+r.key());
                p.sendSystemMessage(Component.literal("§b"+r.name()+" • Dış kapı bağlandı. N → Sefer → Dış kapıdan in."));
            }
        }
    }
    static String jump(ServerPlayer p,Route r){
        var ship=owner(p);
        if(!aboard(p) || ship==null || ship.isBroken())return "Çalışan geminin köprüsüne dön.";
        if(BridgeTraining.locked(p))return "Önce gemi turunu bitir.";
        if(r!=null && !done(p,"route_"+r.key()))return "Önce seyir arşivinde çipi okut.";
        var w=r==null?p.server.overworld():p.server.getLevel(r.world());
        if(w==null)return "Hedef boyut yüklenmedi.";
        if(ship.getCurrentExteriorDimension().equals(w.dimension()))return "Gemi zaten burada. Yerel rota için Navigasyon’u aç.";
        if(ship.isHandbrakeLocked())return "Uçuş için el frenini bırak.";
        var flight=ship.getSystem(TardisSystemFlight.class);
        var mat=ship.getSystem(TardisSystemMaterialization.class);
        if(flight.inProgress() || mat.inProgress() || !mat.isMaterialized())return "Uçuş veya iniş devam ediyor.";
        var old=ship.getCurrentExteriorPosition();
        if(old==null)return "Dış konum okunamadı.";
        int cost=sameSector(ship.getCurrentExteriorDimension(),w.dimension())?1000:2500;
        if(WarpEnergySystem.getEnergy(ship.getWorld())<cost)return cost+" WE gerekli. "+WarpFeed.status(ship.getWorld());
        long cooling=Helm.cooldown(flight,ship.getWorld().getGameTime());
        if(cooling>0)return "Motor soğuyor. Kalan süre "+((cooling+19)/20)+" sn.";
        // Keep coordinates close so even a basic range coil can select the first safe landing.
        BlockPos at=landingPad(w,old);
        if(at==null)return "Güvenli zemin yok. Yerel uçuşla başka bir bölge dene.";
        return depart(p,ship,w,at,r==null?"Overworld":r.name());
    }

    // Both chart jumps and recovery use the real DWM flight, including its engine gate.
    static String depart(ServerPlayer p,TardisStateManager ship,net.minecraft.server.level.ServerLevel w,BlockPos at,String label){
        var flight=ship.getSystem(TardisSystemFlight.class);
        var previous=ship.getDestinationExteriorDimension();
        var previousPos=ship.getDestinationExteriorPosition();
        var previousFace=ship.getDestinationExteriorFacing();
        ship.setDestinationDimension(w.dimension());
        ship.setDestinationPosition(at);
        ship.setDestinationFacing(Direction.NORTH);
        if(!flight.init(true,p.getUUID())){
            ship.setDestinationDimension(previous);
            ship.setDestinationPosition(previousPos);
            ship.setDestinationFacing(previousFace);
            return "Uçuş reddedildi. Sürücü, menzil ve stabilizasyonu kontrol et.";
        }
        state(p).putBoolean("flying85",true);
        if(ROUTES.getFirst().world().equals(w.dimension())&&!done(p,"arrived_koz")){
            // DWM's arrival callback checks structure starts three chunks each way. Stage that
            // exact area only after a successful departure, centred on the actual landing pad.
            var centre=new ChunkPos(at);
            w.getChunkSource().addRegionTicket(APPROACH,centre,3,centre);
        }
        ship.setDirty();
        return label+" • Sıçrama başladı. İnişten sonra dış kapıyı kullan.";
    }
}
