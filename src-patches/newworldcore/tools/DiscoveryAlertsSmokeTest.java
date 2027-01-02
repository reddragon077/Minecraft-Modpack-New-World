package net.newworld.player;

import java.util.*;
import net.newworld.navigation.NavigationDiscoveryEventBus;
import net.newworld.navigation.NavigationDiscoveryEventBus.Change;
import static net.newworld.player.PlayerAlerts0720.*;

public class DiscoveryAlertsSmokeTest {
    static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
    record Player(Object connection) {}

    static void travel(){
        Object login=new Object(), other=new Object();
        var first=session(new Player(login));
        eq(session(new Player(login)),first);
        eq(session(new Player(other))==first,false);

        long t=100_000_000_000L;
        var drive=new Event(1,1,Kind.DRIVE,2);
        var found=new Event(2,2,Kind.STRUCTURE,1);
        var before=new Snapshot("ship","",40,120,0,List.of(drive));
        var after=new Snapshot("ship","",40,120,0,List.of(found,drive));
        context(login,new Object(),new Player(login));
        receive(before,t);
        eq(nextNotice(t),drive);
        context(login,new Object(),new Player(login));
        eq(clientSnapshot(),null);
        receive(before,t+10_000_000_000L);
        eq(nextNotice(t+10_000_000_000L),null);
        receive(after,t+11_000_000_000L);
        eq(nextNotice(t+11_000_000_000L),found);
        context(login,new Object(),new Player(login));
        receive(after,t+100_000_000_000L);
        eq(nextNotice(t+100_000_000_000L),null);
        context(null,null,null);
        eq(clientSnapshot(),null);
        context(other,new Object(),new Player(other));
        receive(before,t+101_000_000_000L);
        eq(nextNotice(t+101_000_000_000L),drive);
        context(null,null,null);
    }

    public static void main(String[] args)throws Exception{
        travel();
        long ms=1_798_805_310_549L;
        eq(PlayerDiscoveries0650.encodeLastSeen(0L,ms),0);
        eq(PlayerDiscoveries0650.encodeLastSeen(397848L,ms),397848);
        eq(PlayerDiscoveries0650.encodeLastSeen(Integer.MAX_VALUE,ms),0);
        eq(PlayerDiscoveries0650.encodeLastSeen(ms+500,ms),-1);
        eq(PlayerDiscoveries0650.encodeLastSeen(ms-9250,ms),-10);
        eq(HudText.translate("ZINC-RICH DEPOSIT",true),"ÇİNKO YATAĞI");
        eq(HudText.translate("DEPOSIT 100.0% 781/781",true),"YATAK 100.0% 781/781");
        eq(HudText.translate("ZINC-RICH DEPOSIT",false),"ZINC-RICH DEPOSIT");
        eq(HudText.translate("kubejs:raw_zinc",true),"kubejs:raw_zinc");
        eq(HudText.translate("GEMİ sefer:koz",true),"GEMİ Köz");
        eq(HudText.translate("sefer:kiragi",true),"Kırağı");
        eq(HudText.translate("sefer:arsiv",true),"Arşiv");
        eq(HudText.translate("sefer:yarik",true),"Yarık");
        eq(HudText.translate("ikincievren:yanki",true),"Yankı");
        eq(HudText.translate("sefer:koz_alt",true),"sefer:koz_alt");
        eq(HudText.translate("sefer:koz",false),"sefer:koz");
        var registry=PlayerAlerts0720.class.getDeclaredField("SERVER");
        registry.setAccessible(true);
        var map=(Map<Object,ServerState>)registry.get(null);
        var emit=NavigationDiscoveryEventBus.class.getDeclaredMethod("emit",NavigationDiscoveryEventBus.Event.class);
        emit.setAccessible(true);
        Object owner=new Object(),peer=new Object();
        var a=new ServerState();var b=new ServerState();
        map.put(owner,a);map.put(peer,b);
        a.link("ship",true);b.link("other",true);
        a.requested=b.requested=System.nanoTime();
        for(var change:Change.values()){
            for(String kind:List.of("STRUCTURE","GEOLOGY","WAYPOINT")){
                for(int i=0;i<128;i++)emit.invoke(null,new NavigationDiscoveryEventBus.Event(
                    "ship",null,"k"+i,kind,"FIELD",change,0,1,1,1));
            }
            a.flush(1);b.flush(1);
        }
        var h=a.history;
        eq(h.events.size(),2);eq(h.values.size(),0);eq(b.history.events.size(),0);
        eq(h.events.getFirst().kind(),Kind.GEOLOGY);eq(h.events.getLast().kind(),Kind.STRUCTURE);
        resetClient();
        for(int code:encode(new Snapshot("ship","0 ACTIVE",40,120,0,h.events)))accept(code);
        eq(clientSnapshot().events(),h.events);eq(nextNotice(100_000_000_000L).kind(),Kind.GEOLOGY);
        var e=new NavigationDiscoveryEventBus.Event("ship",null,"new","STRUCTURE","RADAR",Change.DISCOVERED,0,0,1,1);
        emit.invoke(null,e);a.link("ship",false);a.flush(2);eq(h.events.size(),2);
        a.link("ship",true);a.requested=System.nanoTime()-120_000_000_000L;
        emit.invoke(null,e);a.flush(3);eq(h.events.size(),2);
        a.link("other",true);eq(a.history.events.size(),0);
        System.out.println("Discovery batches, link loss, ship isolation, stale guard and HUD round trip passed.");
    }
}
