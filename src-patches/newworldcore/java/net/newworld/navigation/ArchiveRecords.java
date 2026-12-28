package net.newworld.navigation;

import java.util.*;
import net.newworld.navigation.NavigationDiscoverySavedData.Discovery;

/** The terminal's visible() is the favourites list. Field work does not require a favourite. */
public final class ArchiveRecords {
    private ArchiveRecords(){}
    private static boolean field(Discovery d){
        return d!=null && "STRUCTURE".equals(d.kind) && d.visited && "FIELD".equals(d.source)
                && Navigation0610DiscoveryRuntime.analysisLevel(d)>=1;
    }
    public static List<Map.Entry<String,Discovery>> list(NavigationDiscoverySavedData db,String ship){
        return db.state(ship).discoveries.entrySet().stream().filter(e->field(e.getValue()))
                .sorted(Map.Entry.comparingByKey()).toList();
    }
    public static Discovery select(NavigationDiscoverySavedData db,String ship,String key){
        var state=db.state(ship);
        var d=state.discoveries.get(key);
        if(!field(d))return null;
        if(!key.equals(state.selectedKey)){
            state.selectedKey=key;
            db.setDirty();
        }
        return d;
    }
    public static String selected(NavigationDiscoverySavedData db,String ship){
        return field(db.selected(ship))?db.state(ship).selectedKey:"";
    }
}
