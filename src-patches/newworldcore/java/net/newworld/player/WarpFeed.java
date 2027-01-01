package net.newworld.player;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.newworld.core.WarpEnergySystem;

/** Persist the unspent catalyst allowance in the interior dimension, not a player inventory. */
public final class WarpFeed extends SavedData {
    static final int[] EDGE={300,1000,2500,5000,10000,Integer.MAX_VALUE};
    static final String[] INPUT={"minecraft:ender_pearl","kubejs:phase_crystal","kubejs:thermal_crystal",
            "kubejs:cryo_core","kubejs:quantum_catalyst"};
    static final String[] NAME={"Ender incisi","Faz kristali","Termal kristal","Kriyojenik çekirdek","Kuantum katalizörü"};
    static final int[] PACK={100,250,500,1000,2000};
    private final int[] credits=new int[5];
    private static WarpFeed of(ServerLevel w){
        return w.getDataStorage().computeIfAbsent(new Factory<>(WarpFeed::new,(tag,provider)->{
            WarpFeed f=new WarpFeed();
            for(int i=0;i<5;i++)f.credits[i]=Math.clamp(tag.getInt("c"+i),0,1000000);
            return f;
        }),"newworld_warp_feed");
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider lookup){
        for(int i=0;i<5;i++)t.putInt("c"+i,credits[i]);
        return t;
    }
    static int band(int energy){
        int i=0;
        while(i<4 && energy>=EDGE[i+1])i++;
        return i;
    }
    static boolean accepts(String id){for(String key:INPUT)if(key.equals(id))return true;return false;}
    static String load(ServerLevel w,ItemStack in,String id){
        for(int i=0;i<5;i++)if(INPUT[i].equals(id)){
            var f=of(w);
            if(f.credits[i]+PACK[i]>1000000)return "Katalizör haznesi dolu.";
            in.shrink(1);
            f.credits[i]+=PACK[i];
            f.setDirty();
            return NAME[i]+" • "+f.credits[i]+" WE üretim hakkı. FE ayrıca tüketilir.";
        }
        return "Geçersiz katalizör.";
    }
    static int pearlCredits(ServerLevel w){return of(w).credits[0];}
    static String status(ServerLevel w){
        int e=WarpEnergySystem.getEnergy(w),i=band(e);
        boolean on=net.drgmes.dwm.common.tardis.TardisStateManager.get(w).map(m->m.isFuelHarvesting()).orElse(false);
        return e+" WE • "+NAME[i]+" • "+of(w).credits[i]+" WE kredi • Yakıt toplama "+(on?"açık":"kapalı");
    }
    public static int limit(ServerLevel w,int max){
        int e=WarpEnergySystem.getEnergy(w);
        if(e<300)return Math.min(max,300-e);
        int i=band(e);
        return Math.min(Math.min(max,EDGE[i+1]-e),of(w).credits[i]);
    }
    public static void use(ServerLevel w,int before,int after){
        if(after<=before || after<=300)return;
        var f=of(w);
        int i=band(before);
        f.credits[i]=Math.max(0,f.credits[i]-(after-Math.max(300,before)));
        f.setDirty();
    }
}
