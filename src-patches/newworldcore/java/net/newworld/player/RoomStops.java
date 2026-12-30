package net.newworld.player;

import java.util.*;
import net.drgmes.dwm.blocks.tardis.misc.tardisarsdestroyer.TardisArsDestroyerBlockEntity;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.newworld.core.*;

final class RoomStops extends SavedData {
    private static final String KEY="newworld_room_stops";
    private static final int LIMIT=64;
    record Stop(BlockPos at,UUID uid,String name,boolean enabled){}
    private final Map<BlockPos,Stop> stops=new LinkedHashMap<>();

    static RoomStops get(ServerLevel w){
        return w.getDataStorage().computeIfAbsent(new Factory<>(RoomStops::new,(root,reg)->{
            var result=new RoomStops();
            for(Tag el:root.getList("stops",Tag.TAG_COMPOUND)){
                var t=(CompoundTag)el;
                if(!t.hasUUID("uid"))continue;
                var pos=BlockPos.of(t.getLong("at"));
                result.stops.put(pos,new Stop(pos,t.getUUID("uid"),t.getString("name"),t.getBoolean("on")));
            }
            return result;
        }),KEY);
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider provider){
        ListTag list=new ListTag();
        for(var s:stops.values()){
            CompoundTag t=new CompoundTag();
            t.putLong("at",s.at.asLong());t.putUUID("uid",s.uid);t.putString("name",s.name);t.putBoolean("on",s.enabled);
            list.add(t);
        }
        root.put("stops",list);return root;
    }
    private static boolean matches(ServerLevel w,Stop s){
        return w.hasChunkAt(s.at) && w.getBlockEntity(s.at) instanceof TardisArsDestroyerBlockEntity be
            && be.getPersistentData().hasUUID(KEY) && be.getPersistentData().getUUID(KEY).equals(s.uid);
    }
    private void clean(ServerLevel w){
        if(stops.values().removeIf(s->w.hasChunkAt(s.at)&&!matches(w,s)))setDirty();
    }
    Stop lookup(ServerLevel w,BlockPos pos){
        var s=stops.get(pos);
        return s!=null&&matches(w,s)?s:null;
    }
    String change(ServerLevel w,BlockPos pos,String input,boolean toggle){
        clean(w);
        if(!(w.getBlockEntity(pos) instanceof TardisArsDestroyerBlockEntity be))return "Oda noktası bulunamadı.";
        Stop old=stops.get(pos);
        if(old==null && stops.size()>=LIMIT)return "En fazla 64 oda noktası kaydedilebilir.";
        String name=toggle?(old!=null?old.name:"Oda "+pos.getX()+" / "+pos.getY()+" / "+pos.getZ()):input.strip();
        if(!toggle && !name.matches("[\\p{L}\\p{N} ._()/-]{1,24}"))return "1–24 karakterlik bir oda adı gir.";
        for(var s:stops.values())if(!s.at.equals(pos)&&s.name.equalsIgnoreCase(name))return "Bu ad başka bir odada kullanılıyor.";
        UUID uid=old==null?UUID.randomUUID():old.uid;
        if(old==null){be.getPersistentData().putUUID(KEY,uid);be.setChanged();}
        boolean on=toggle!=(old!=null&&old.enabled);
        stops.put(pos,new Stop(pos,uid,name,on));setDirty();
        return toggle?on?"Ulaşım açıldı.":"Ulaşım kapatıldı.":"Oda adı kaydedildi.";
    }
    List<Stop> active(ServerLevel w){
        clean(w);
        return stops.values().stream().filter(Stop::enabled).toList();
    }
    record Cost(int distance,int fe,int we,int discount){
        String label(){return distance+" m    "+fe+" FE    "+we+" WE"+(discount>0?"   (−%"+discount+")":"");}
    }
    static Cost cost(ServerPlayer p,Stop s){
        int d=(int)Math.ceil(Math.sqrt(p.blockPosition().distSqr(s.at)));
        int off=ChapterOne.done(p,"synthesis")?25:ChapterOne.done(p,"network")?10:0;
        return new Cost(d,(int)Math.ceil((300+25.0*d)*(100-off)/100d),Math.max(1,(int)Math.floor((5+Math.ceil(d/8d))*(100-off)/100d)),off);
    }
    private static final List<BlockPos> LANDINGS=List.of(BlockPos.ZERO,BlockPos.ZERO.east(),BlockPos.ZERO.west(),
        BlockPos.ZERO.north(),BlockPos.ZERO.south());
    private static BlockPos landing(ServerPlayer p,Stop s){
        var w=p.serverLevel();
        for(int y:new int[]{1,0,-1})for(var offset:LANDINGS){
            var at=s.at.above(y).offset(offset);
            if(!w.hasChunkAt(at)||!Expedition.safe(w,at))continue;
            if(w.getEntities(p,new AABB(at).expandTowards(0,1,0),e->e.isAlive()&&!e.isSpectator()&&e.isPickable()).isEmpty())return at;
        }
        return null;
    }
    String travel(ServerPlayer p,Stop target,Cost quote){
        var w=p.serverLevel();
        boolean test=DeckBlocks.demo(p);
        var ship=TardisStateManager.get(w).orElse(null);
        if(!test && (ship==null || !Expedition.aboard(p) || !DeckLife.idle(ship)))return "Gemi seyir halinde veya erişim yok.";
        if(!w.hasChunkAt(target.at))return "Oda şu anda yüklü değil.";
        if(!target.enabled || !target.equals(lookup(w,target.at)))return "Nokta değişti. Listeyi yeniden aç.";
        if(!cost(p,target).equals(quote))return "Mesafe değişti. Hedefi yeniden seç.";
        var spot=landing(p,target);
        if(spot==null)return "Güvenli iniş alanı bulunamadı.";
        if(p.blockPosition().distSqr(target.at)<4)return "Zaten bu noktadasın.";
        int warp=0;
        boolean arrived=false;
        if(!test && (WarpEnergySystem.getEnergy(w)<quote.we || !DeckLife.pay(w,quote.fe)))return "Kullanılabilir FE veya WE yetersiz.";
        try{
            if(!test && (warp=WarpEnergySystem.consume(w,quote.we))!=quote.we)return "WE yetersiz.";
            arrived=Expedition.move(p,w,spot,p.getYRot());
            return arrived?"":"Geçiş reddedildi.";
        }finally{
            if(!test&&!arrived){
                LongFEEnergySystem.add(w,ship.getId(),quote.fe,false);
                if(warp>0){
                    var bank=p.server.overworld().getDataStorage().computeIfAbsent(WarpEnergySavedData.FACTORY,WarpEnergySavedData.DATA_NAME);
                    bank.addEnergy(ship.getId(),warp,bank.getEnergy(ship.getId())+warp);
                }
            }
        }
    }
}
