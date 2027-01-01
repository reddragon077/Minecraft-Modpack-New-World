package net.newworld.player;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import static net.newworld.player.ChapterOne.*;
import static net.newworld.player.Expedition.give;
import static net.newworld.player.FieldSites.*;

/** Evidence belongs to the explorer, installations and drawers to the world. Pending
 * measurements live only for the current panel session, never across a disconnect. */
final class FieldWork {
    private int site;
    private BlockPos preview;
    private long retry;
    private int pumpStart=-1,ventStart=-1,traceStart=-1;
    private boolean outside,fan;

    FieldWork(ServerPlayer p,BlockPos panel){
        if(panel!=null)site=Math.max(0,at(p,panel));
    }
    private static CompoundTag journal(ServerPlayer p){
        var t=Expedition.state(p);
        if(!t.contains("archive11")){
            var init=new CompoundTag();
            init.putBoolean("creek",true);
            t.put("archive11",init);
        }
        return t.getCompound("archive11");
    }
    private boolean close(ServerPlayer p){
        if(!inField(p))return false;
        var q=get(p).point(site);
        return q!=null && p.distanceToSqr(q.getX()+.5,q.getY()+.5,q.getZ()+.5)<=25
                &&p.serverLevel().hasChunkAt(q)&&p.serverLevel().getBlockState(q).is(PANEL);
    }
    private void interrupt(){
        fan=outside=false;
        pumpStart=ventStart=traceStart=-1;
    }
    void tick(ServerPlayer p){
        if(pumpStart<0&&!fan)return;
        if(!close(p)||!p.mayBuild()||Expedition.owner(p)==null){interrupt();return;}
        if(pumpStart>=0&&p.tickCount-pumpStart>=60){
            pumpStart=-1;
            award(p,PROOF[0]);
        }
        if(traceStart>=0&&p.tickCount-traceStart>=220){
            traceStart=-1;fan=false;
            award(p,PROOF[2]);
        }
    }
    static String xyz(BlockPos q){return "X "+q.getX()+"   Y "+q.getY()+"   Z "+q.getZ();}
    void snapshot(ServerPlayer p,CompoundTag v){
        var store=get(p);
        var base=store.origin(p);
        var q=store.point(site);
        v.putInt("section",site);
        v.putString("current",xyz(p.blockPosition()));
        v.putBoolean("ready",done(p,"gas_probe")&&done(p,"time_shift"));
        v.putBoolean("clean",done(p,"water_loop"));
        v.putBoolean("solved",done(p,PROOF[site]));
        v.putBoolean("loot",store.claimed(site));
        if(base!=null){
            v.putInt("range",distance(p.blockPosition(),base));
            v.putString("base","X "+base.getX()+" Z "+base.getZ());
        }
        if(q!=null){
            v.putString("where",xyz(q));
            v.putInt("remaining",distance(p.blockPosition(),q));
            v.putBoolean("local",close(p));
            if(p.serverLevel().hasChunkAt(q)&&!p.serverLevel().getBlockState(q).is(PANEL))v.putBoolean("missing",true);
        }else if(preview!=null)v.putString("preview",xyz(preview));
        if(!close(p))return;
        v.put("record",journal(p).copy());
        if(pumpStart>=0)v.putInt("boil",p.tickCount-pumpStart);
        v.putBoolean("fan",fan);v.putBoolean("out",outside);
        if(ventStart>=0)v.putInt("vent",p.tickCount-ventStart);
        if(traceStart>=0)v.putInt("trace",p.tickCount-traceStart);
    }
    String receive(ServerPlayer p,int id){
        if(!inField(p)||!p.mayBuild()||Expedition.owner(p)==null)return "Gemi bağlantısını ve yapı iznini kontrol et.";
        if(id>=5&&id<=7){
            if(site!=id-5){interrupt();preview=null;site=id-5;}
            return "";
        }
        var store=get(p);
        if(id==8){
            if(store.origin(p)==null)return "Önce gemiyi Yeryüzü’ne indir. İlk iniş konumu gerekli.";
            if(p.tickCount<retry)return "Ölçüm soğuyor. Birkaç saniye bekle.";
            retry=p.tickCount+60;
            preview=store.search(p,site);
            return preview!=null?"İz bulundu. Önce konumu kontrol et.":"Düz ve açık yer ara. Gerekirse 17 × 15 toprak zemin hazırla. 3 sn sonra ölç.";
        }
        if(id==9){
            boolean ok=store.install(p,site,preview);
            preview=null;
            return ok?"Saha açıldı. Ortadaki oymalı tüf paneline yaklaş.":"Arazi değişti veya menzil dışında. Yeniden ölç.";
        }
        if(!close(p))return "Kayıtlı oymalı tüf panelinin 5 blok yakınına gel.";
        if(done(p,PROOF[site])){
            if(id==10&&!store.claimed(site)){
                store.claim(site);
                switch(site){
                    case 0 -> {give(p,"newworldcore:field_canteen",1);give(p,"minecraft:coal",1);
                        give(p,"minecraft:string",2);give(p,"minecraft:bread",2);}
                    case 1 -> {give(p,"minecraft:paper",2);give(p,"minecraft:redstone",2);give(p,"minecraft:torch",4);}
                    case 2 -> {give(p,"minecraft:glass",1);give(p,"minecraft:white_wool",1);give(p,"minecraft:torch",2);}
                }
                return "Çekmece boşaldı. Bulgular ayrıca Tanık’ta kayıtlı.";
            }
            if(id==11&&site==0&&done(p,"water_loop")){
                var stack=Canteen.active(p);
                if(Canteen.left(stack)<0)return "Matarayı eline al veya su yuvasına tak.";
                Canteen.set(stack,ProvisionRules.MAX_SIPS);
                BridgeFeed.environment(p);
                return "Arıtılmış suyla doldurdun.";
            }
            return "Kayıt güvende.";
        }
        var j=journal(p);
        return switch(site){
            case 0 -> pump(p,j,id);
            case 1 -> relay(p,j,id);
            default -> well(p,id);
        };
    }
    private String pump(ServerPlayer p,CompoundTag j,int id){
        if(pumpStart>=0)return "Kaynatma sürüyor. Paneli açık tut.";
        if(id==12||id==13){
            String key=id==12?"tank":"creek";
            j.putBoolean(key,!j.getBoolean(key));
            j.remove("drained");
            return "Basınç değişti. Tortuyu yeniden boşalt.";
        }
        if(id!=14&&id!=15)return "";
        if(!j.getBoolean("tank")&&!j.getBoolean("creek"))return "İki hat da kapalı.";
        if(j.getBoolean("creek")||id==15&&!j.getBoolean("drained")){
            j.remove("drained");
            return "Su bulanık. Çentikli hattı kes, halka hattını aç ve tortuyu boşalt.";
        }
        if(id==14){j.putBoolean("drained",true);return "Çökelti boşaldı. Su berrak.";}
        pumpStart=p.tickCount;
        return "Pompa çalıştı. Paneli 3 saniye açık tut.";
    }
    private String relay(ServerPlayer p,CompoundTag j,int id){
        if(id==16){j.putBoolean("fuse",true);return "Sigorta yerinde. Direkteki plakayı oku.";}
        if(!j.getBoolean("fuse"))return "Yedek sigorta yuvasında.";
        if(id==17){j.putBoolean("plate",true);return "Plaka frekansı gösteriyor. İbrede sıfır nerede?";}
        if(!j.getBoolean("plate"))return "Önce plakayı oku.";
        if(id==18){j.putBoolean("zero",true);j.putInt("dial",2);return "Sıfır çizgisi iki diş sağda.";}
        if(!j.getBoolean("zero"))return "Önce sıfırı ölç.";
        if(id==19||id==20){
            j.putInt("dial",Math.floorMod(j.getInt("dial")+(id==19?-1:1),10));
            return "";
        }
        if(id!=21)return "";
        int n=j.getInt("dial");
        if(n!=5&&n!=0)return "Parazit. Plakaya iki ekle. Dokuzdan sonra sıfır gelir.";
        String tape=n==5?"a":"b";
        if(j.getBoolean(tape)&&!(j.getBoolean("a")&&j.getBoolean("b")))return "Bu kayıt zaten sende.";
        j.putBoolean(tape,true);
        if(j.getBoolean("a")&&j.getBoolean("b")){
            award(p,PROOF[1]);
            return "İki makara da doldu. Kesinti çizgileri farklı.";
        }
        return "Bir makara doldu. Ötekinin sayacı dönüyor.";
    }
    private String well(ServerPlayer p,int id){
        if(!done(p,"gas_probe")||!done(p,"time_shift"))return "S3 sonda ve arşivde saat eşleme gerekiyor.";
        if(id==22||id==23){
            if(id==22)fan=!fan;else outside=!outside;
            traceStart=-1;
            ventStart=fan&&outside?p.tickCount:-1;
            return ventStart>=0?"Hava dışarı akıyor. 3 saniye bekle.":"Sonda durdu. Fan havayı dışarı atmalı.";
        }
        if(id!=24||traceStart>=0)return "";
        if(ventStart<0||p.tickCount-ventStart<60)return "Önce kuyuyu dışarı doğru havalandır.";
        traceStart=p.tickCount;
        return "Tanık   /   Bekle.";
    }
}
