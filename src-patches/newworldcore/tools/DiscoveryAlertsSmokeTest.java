package net.newworld.player;

import java.util.*;
import net.newworld.navigation.NavigationDiscoveryEventBus;
import net.newworld.navigation.NavigationDiscoveryEventBus.Change;
import static net.newworld.player.PlayerAlerts0720.*;

public class DiscoveryAlertsSmokeTest {
    static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
    public static void main(String[] args)throws Exception{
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
