package net.newworld.player;

import java.util.IdentityHashMap;
import java.util.Map;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.newworld.EngineTravelBalance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.newworld.core.RoomControllerBlockEntity;
import net.newworld.core.ShipRoomRegistry;
import static net.newworld.player.MatrixBank.ENGINE;

/** Server-only circuit test. Never detach the physical controller or reset the power banks. */
@EventBusSubscriber(modid="newworldcore")
final class MatrixService {
    static final int CHECK=121, ARM=122, START=123, RESUME=124;
    private static final int DURATION=240;
    private record Test(RoomControllerBlockEntity anchor,int until){}
    private static final Map<ServerLevel,Test> tests=new IdentityHashMap<>();
    private int confirmUntil;
    private String report="";
    private int reportedUntil;

    static boolean testing(ServerLevel w){return tests.containsKey(w);}
    private static int tick(ServerLevel w){return w.getServer().getTickCount();}
    private static boolean parked(TardisStateManager ship){
        return DeckLife.idle(ship)&&ship.isHandbrakeLocked();
    }
    private static boolean resume(ServerLevel w,Test test){
        tests.remove(w);
        var be=MatrixBank.anchor(w,ENGINE.port);
        // Unloaded or replaced controllers publish their own state on load.
        if(be!=test.anchor||!be.isIntegrated()||MatrixBank.of(be)!=ENGINE)return false;
        var modules=ENGINE.scan(w);
        if(modules==null)return false;
        ShipRoomRegistry.update(be.tardisId(),ENGINE.type,modules,true);
        return true;
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post e){
        if(tests.isEmpty())return;
        for(var w:java.util.List.copyOf(tests.keySet())){
            if(w.getServer()!=e.getServer())continue;
            var test=tests.get(w);
            var ship=TardisStateManager.get(w).orElse(null);
            if(tick(w)>=test.until||ship==null||!parked(ship)||test.anchor.isRemoved())resume(w,test);
        }
    }
    @SubscribeEvent public static void stop(ServerStoppingEvent e){
        for(var w:java.util.List.copyOf(tests.keySet()))if(w.getServer()==e.getServer())resume(w,tests.get(w));
    }
    void view(ServerPlayer p,MatrixBank bank,CompoundTag v){
        var w=p.serverLevel();
        int now=tick(w);
        var ship=TardisStateManager.get(w).orElseThrow();
        v.putBoolean("parked",parked(ship));
        v.putBoolean("engine",bank==ENGINE);
        if(reportedUntil>now)v.putString("report",report);
        if(bank!=ENGINE)return;
        var test=tests.get(w);
        if(test!=null){
            v.putInt("remaining",Math.max(1,(test.until-now+19)/20));
            v.putBoolean("idle",false);
            v.putString("status","Bakım testi   /   Uçuş kilitli");
        }
        v.putBoolean("armedTest",now<confirmUntil&&parked(ship)&&test==null);
        var from=ship.getCurrentExteriorDimension();
        var to=ship.getDestinationExteriorDimension();
        if(from==null||to==null)return;
        int travel=EngineTravelBalance.travelClass(from,to);
        String need=switch(travel){case 0->"Yerel uçuş";case 2->"Evrensel sürücü";default->"Gezegensel sürücü";};
        boolean missing=PlayerAlerts0720.drive(travel,new int[]{0,0,0,v.getInt("count3"),v.getInt("count4")})>0;
        v.putString("target",to.location().toString());
        v.putString("need",need+(missing?"   /   Eksik":test!=null?"   /   Uçuş kilitli":"   /   Uygun"));
        v.putBoolean("missing",missing);
    }
    String act(ServerPlayer p,MatrixBank bank,int action){
        var w=p.serverLevel();
        var be=MatrixBank.anchor(w,bank.port);
        if(!bank.connected(p,be))return "Denetleyiciye erişilemiyor.";
        var ship=TardisStateManager.get(w).orElseThrow();
        int now=tick(w);
        boolean armed=now<confirmUntil;
        confirmUntil=0;
        if(action==CHECK){
            var modules=bank.scan(w);
            if(bank==ENGINE&&modules!=null&&!testing(w)&&parked(ship))
                ShipRoomRegistry.update(be.tardisId(),bank.type,modules,true);
            report=modules==null?"Kasa eksik. Bağlantıları kontrol et.":"Kasa tam. Modül yuvaları doğrulandı.";
            reportedUntil=now+200;
            return report;
        }
        if(bank!=ENGINE)return "Kesinti testi yalnızca motor için kullanılabilir.";
        var test=tests.get(w);
        if(action==RESUME){
            if(test==null)return "Test iptal edildi.";
            return resume(w,test)?"Motor yeniden bağlı.":"Denetleyici ve kasayı kontrol et.";
        }
        if(test!=null)return "Test zaten sürüyor.";
        if(!parked(ship))return "Önce inişi tamamla ve el frenini çek.";
        if(action==ARM){confirmUntil=now+200;return "Başlatmak için 10 saniye içinde onayla.";}
        if(action!=START||!armed)return "Önce testi seçip onayla.";
        var modules=bank.scan(w);
        if(modules==null)return "Kasa eksik. Test başlatılamadı.";
        ShipRoomRegistry.update(be.tardisId(),bank.type,modules,false);
        tests.put(w,new Test(be,now+DURATION));
        return "Test başladı. Paneli kapatabilirsin.";
    }
}
