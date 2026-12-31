package net.newworld.player;

import java.util.Objects;
import net.drgmes.dwm.blocks.tardis.consoleunits.BaseTardisConsoleUnitBlockEntity;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.common.tardis.consoleunits.controls.TardisConsoleControlsStorage;
import net.drgmes.dwm.common.tardis.systems.*;
import net.drgmes.dwm.enums.TardisConsoleUnitControlRole;
import net.drgmes.dwm.items.sonicdevices.SonicScrewdriverItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.MapItem;
import net.newworld.core.ShipRoomRegistry;
import net.newworld.core.WarpEnergySystem;
import static net.drgmes.dwm.enums.TardisConsoleUnitControlRole.*;
import static net.minecraft.world.InteractionHand.*;

/** A menu is bound to one real console. No duplicate inventory, world scan or chunk ticket. */
final class Helm {
    enum Key {
        Brake(HANDBRAKE), Fly(STARTER), Hull(MATERIALIZATION), Doors(DOORS), Lamp(LIGHT),
        Fuel(FUEL_HARVESTING), Monitor(MONITOR), Nav(TELEPATHIC_INTERFACE), Sonic(SONIC_SCREWDRIVER_SLOT),
        PageBack(MONITOR_PAGE_PREV), PageNext(MONITOR_PAGE_NEXT),
        XDown(XSET), XUp(XSET,true), YDown(YSET), YUp(YSET,true), ZDown(ZSET), ZUp(ZSET,true),
        Smaller(XYZSTEP), Larger(XYZSTEP,true), Left(FACING), Right(FACING,true),
        Above(VERTICAL_SCANNING), Below(VERTICAL_SCANNING,true),
        Prev(DIM_PREV), Next(DIM_NEXT), Here(RESET_TO_CURR), Last(RESET_TO_PREV), Random(RANDOMIZER),
        Shield(SHIELDS), Oxygen(SHIELDS_OXYGEN), Heat(SHIELDS_FIRE_PROOF), Med(SHIELDS_MEDICAL),
        Mine(SHIELDS_MINING), Gravity(SHIELDS_GRAVITATION), Special(SHIELDS_SPECIAL);
        final TardisConsoleUnitControlRole role;
        final InteractionHand hand;
        Key(TardisConsoleUnitControlRole role){this(role,false);}
        Key(TardisConsoleUnitControlRole role,boolean positive){
            this.role=role;hand=positive?MAIN_HAND:OFF_HAND;
        }
        int id(){return ordinal()+1;}
        boolean enabled(CompoundTag v){return (v.getLong("keys")&(1L<<ordinal()))!=0;}
        boolean on(CompoundTag v){return v.getBoolean(role.name());}
    }

    static final int ACCEPT=100, BACK=101;
    private static final Key[] KEYS=Key.values();
    private final TardisStateManager ship;
    private final BaseTardisConsoleUnitBlockEntity console;
    private final TardisConsoleControlsStorage readout=new TardisConsoleControlsStorage();
    private record Request(Key key,CompoundTag route,long until){}
    private Request pending;

    Helm(ServerPlayer p){
        ship=TardisStateManager.get(p.serverLevel()).orElse(null);
        console=resolve(p);
    }
    private BaseTardisConsoleUnitBlockEntity resolve(ServerPlayer p){
        if(ship==null||!p.getUUID().equals(ship.getOwner()))return null;
        var w=p.serverLevel();
        // A saved registration may not yet have a live reference after loading a world.
        BaseTardisConsoleUnitBlockEntity found=null;
        for(var at:ship.getConsoleTiles().keySet()){
            if(w.hasChunkAt(at)&&w.getBlockEntity(at) instanceof BaseTardisConsoleUnitBlockEntity be
                    &&!be.isRemoved())found=be;
        }
        if(found!=null)found.init();
        return found;
    }
    private boolean linked(ServerPlayer p){
        if(console==null||console.isRemoved()||ship==null||!p.getUUID().equals(ship.getOwner()))return false;
        var w=p.serverLevel();
        var at=console.getBlockPos();
        return w==console.getLevel() && TardisStateManager.get(w).orElse(null)==ship
                && w.hasChunkAt(at) && w.getBlockEntity(at)==console && ship.getConsoleTiles().get(at)==console;
    }

    private boolean enabled(Key k,CompoundTag v){
        if(!console.getConsoleUnitType().controlEntries.containsKey(k.role)||v.getBoolean("offline"))return false;
        boolean idle=!v.getBoolean("busy"), ready=idle&&v.getBoolean("landed");
        boolean pilot=!v.getBoolean("tour"), free=idle&&pilot&&!Key.Brake.on(v);
        return switch(k){
            case Fly -> free&&v.getBoolean("flight")&&v.getBoolean("hull")&&v.getLong("cool")==0
                    &&v.getInt("distance")<=v.getInt("range")&&v.getInt("cost")<=v.getLong("we");
            case Hull -> free&&v.getBoolean("hull");
            case Brake -> idle;
            case Lamp -> ready;
            case Doors -> ready&&pilot&&!v.getBoolean("locked");
            case Shield -> ready&&v.getBoolean("shields");
            case Oxygen,Heat,Med,Mine,Gravity,Special -> ready&&v.getBoolean("shields")&&Key.Shield.on(v);
            case Monitor -> pilot&&idle;
            case Fuel -> idle;
            case Sonic -> v.getBoolean("socket")||v.getBoolean("tool");
            case PageBack,PageNext -> true;
            case Above,Below -> idle&&v.getBoolean("hull")&&(k==Key.Above?v.getInt("scan")>0:v.getInt("scan")<3);
            case Smaller,Larger -> idle&&v.getBoolean("flight")&&(k==Key.Smaller?v.getInt("step")>1:v.getInt("step")<100000);
            default -> idle&&v.getBoolean("flight");
        };
    }
    private static long cooldown(TardisSystemFlight flight,long tick){
        // The bridge accessor is synthetic and cannot be referenced directly by javac.
        try{return Math.max(0,(long)PlayerOverview0670.call(flight,"newWorld$getCooldownUntil")-tick);}
        catch(Exception ignored){return 0;} // Flight.init still checks the gate.
    }
    private static void location(CompoundTag tag,String key,String dim,BlockPos at){
        tag.putString(key,dim);
        tag.putInt(key+"X",at.getX());tag.putInt(key+"Y",at.getY());tag.putInt(key+"Z",at.getZ());
    }
    private CompoundTag route(){
        var r=new CompoundTag();
        var from=ship.getCurrentExteriorPosition();
        var to=ship.getDestinationExteriorPosition();
        var a=ship.getCurrentExteriorDimension();
        var b=ship.getDestinationExteriorDimension();
        location(r,"from",a.location().toString(),from);
        location(r,"to",b.location().toString(),to);
        r.putInt("distance",a.equals(b)?(int)Math.ceil(Math.sqrt(from.distSqr(to))):-1);
        r.putInt("cost",PlayerNavigation0690.estimateCost(ship.getId(),a,b,from,to));
        r.putInt("face",(int)readout.get(FACING));
        r.putInt("scan",(int)readout.get(VERTICAL_SCANNING));
        r.putBoolean("landed",ship.getSystem(TardisSystemMaterialization.class).isMaterialized());
        return r;
    }
    private void read(ServerPlayer p,CompoundTag v){
        var w=p.serverLevel();
        var flight=ship.getSystem(TardisSystemFlight.class);
        var mat=ship.getSystem(TardisSystemMaterialization.class);
        readout.applyDataFromTardis(ship);
        v.putBoolean("linked",true);
        v.putBoolean("offline",ship.isBroken()||ship.getSystem(TardisSystemConsoleRoom.class).inProgress());
        v.putBoolean("busy",flight.inProgress()||mat.inProgress());
        v.putBoolean("tour",BridgeTraining.locked(p));
        v.putBoolean("locked",ship.isDoorsLocked());
        v.putBoolean("hull",mat.isEnabled());
        v.putBoolean("flight",flight.isEnabled());
        v.putBoolean("shields",ship.getSystem(TardisSystemShields.class).isEnabled());
        v.putBoolean("socket",!console.sonicScrewdriverItemStack.isEmpty());
        v.putBoolean("tool",p.getMainHandItem().getItem() instanceof SonicScrewdriverItem
                ||p.getOffhandItem().getItem() instanceof SonicScrewdriverItem);
        v.putBoolean("map",p.getMainHandItem().getItem() instanceof MapItem||p.getOffhandItem().getItem() instanceof MapItem);
        v.putInt("page",console.monitorPage);
        v.putInt("step",ship.getXYZStep());
        v.putLong("cool",(cooldown(flight,w.getGameTime())+19)/20);
        v.putLong("we",WarpEnergySystem.getEnergy(w));
        v.putInt("range",Math.max(512,ShipRoomRegistry.maxRange(ship.getId())));
        v.merge(route());
        for(var k:KEYS)if(readout.get(k.role) instanceof Boolean on)v.putBoolean(k.role.name(),on);
        long mask=0;
        for(var k:KEYS)if(enabled(k,v))mask|=1L<<k.ordinal();
        v.putLong("keys",mask);
    }

    void snapshot(ServerPlayer p,CompoundTag v){
        v.putBoolean("checked",true);
        if(!linked(p)){pending=null;return;}
        read(p,v);
        if(pending!=null){
            if(expired(p,pending,v)){
                pending=null;v.putString("hint","Onay geçersiz. Uçuş ayarlarını yeniden kontrol et.");
            }else v.putInt("request",pending.key.id());
        }
    }
    private static boolean same(CompoundTag a,CompoundTag b,String key){
        return Objects.equals(a.get(key),b.get(key));
    }
    private boolean expired(ServerPlayer p,Request req,CompoundTag v){
        return p.serverLevel().getGameTime()>=req.until || !req.key.enabled(v) ||
                !req.route.getAllKeys().stream().allMatch(name->same(req.route,v,name));
    }

    String act(ServerPlayer p,int id,CompoundTag view){
        if(id==BACK){pending=null;return "";}
        if(id!=ACCEPT&&(id<1||id>KEYS.length||pending!=null))return null;
        if(!view.getBoolean("linked")||!linked(p)){pending=null;return "Konsol bağlantısı kesildi.";}
        var fresh=new CompoundTag();
        read(p,fresh);
        Key key;
        if(id==ACCEPT){
            var req=pending;
            pending=null;
            if(req==null||view.getInt("request")!=req.key.id()||expired(p,req,fresh))
                return "Onay geçersiz. Hedefi yeniden kontrol et.";
            key=req.key;
        }else{
            key=KEYS[id-1];
            if(!key.enabled(view)||!key.enabled(fresh))return "Bu kumanda şu anda kullanılamıyor.";
            if(!same(view,fresh,key.role.name())||!same(view,fresh,"socket")||!same(view,fresh,"map")
                    ||!same(view,fresh,"step"))return "Konsol durumu değişti. Tekrar dene.";
            if(key==Key.Fly||key==Key.Hull){
                var req=new Request(key,route(),p.serverLevel().getGameTime()+300);
                if(expired(p,req,view))return "Hedef değişti. Yeniden kontrol et.";
                pending=req;
                return "";
            }
        }
        return run(p,key,fresh);
    }
    private String run(ServerPlayer p,Key key,CompoundTag v){
        var role=key.role;
        switch(role.type){
            case ANIMATION,ANIMATION_DIRECT -> {
                if((int)console.controlsStorage.get(role)!=0)return "Kumanda hareket ediyor. Bir an bekle.";
            }
            default -> {}
        }
        console.controlsStorage.applyDataFromTardis(ship);
        InteractionHand hand=switch(key){
            case Brake,Hull -> key.on(v)?OFF_HAND:MAIN_HAND;
            case Fly -> MAIN_HAND;
            default -> key.hand;
        };
        // DWM sends its own screen or opens a navigation container. Never close the new menu afterwards.
        if(key==Key.Monitor||key==Key.Nav)p.closeContainer();
        console.useControl(role,hand,p);
        if(key==Key.Sonic){
            p.inventoryMenu.broadcastChanges();
            if(console.sonicScrewdriverItemStack.isEmpty()!=v.getBoolean("socket"))
                return "Sonik tornavida aktarılamadı. Envanteri kontrol et.";
        }
        if(key==Key.Fly&&!ship.getSystem(TardisSystemFlight.class).inProgress())
            return "Kalkış reddedildi. Motor, rota ve sıçrama iznini kontrol et.";
        if(key==Key.Hull&&!ship.getSystem(TardisSystemMaterialization.class).inProgress())
            return "Gövde geçişi başlatılamadı.";
        readout.applyDataFromTardis(ship);
        if(readout.get(role) instanceof Boolean state && state==key.on(v)&&key!=Key.Hull&&key!=Key.Fly)
            return "Durum değişmedi. Gemi bu işlemi kabul etmedi.";
        return "";
    }
}
