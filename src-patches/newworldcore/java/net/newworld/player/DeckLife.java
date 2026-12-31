package net.newworld.player;

import java.util.Map;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.common.tardis.systems.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.level.GameType;
import net.newworld.core.*;
import static net.newworld.player.DeckBlocks.*;

final class DeckLife {
    private DeckLife(){}
    private static final Map<Item,Item> FOOD=Map.of(Items.BEEF,Items.COOKED_BEEF,Items.CHICKEN,Items.COOKED_CHICKEN,
        Items.COD,Items.COOKED_COD,Items.PORKCHOP,Items.COOKED_PORKCHOP,Items.RABBIT,Items.COOKED_RABBIT,
        Items.MUTTON,Items.COOKED_MUTTON,Items.POTATO,Items.BAKED_POTATO,Items.SALMON,Items.COOKED_SALMON);

    static boolean pay(ServerLevel w,long amount){
        var ship=TardisStateManager.get(w).orElse(null);
        if(ship==null)return w==w.getServer().overworld() && DEMO.equals(w.getServer().getWorldData().getLevelName())
            && w.getServer().getWorldData().getGameType()==GameType.CREATIVE;
        String id=ship.getId();
        long reserve=FETierSupport.emergencyReserveLongForShip(id);
        if(LongFEEnergySystem.consume(w,id,amount,reserve,true)!=amount)return false;
        long paid=LongFEEnergySystem.consume(w,id,amount,reserve,false);
        if(paid==amount)return true;
        if(paid>0)LongFEEnergySystem.add(w,id,paid,false);
        return false;
    }
    static boolean idle(TardisStateManager m){
        var mat=m.getSystem(TardisSystemMaterialization.class);
        return !m.getSystem(TardisSystemFlight.class).inProgress() && !mat.inProgress() && mat.isMaterialized();
    }
    private static ItemStack first(ServerPlayer p,Item item){
        for(var stack:p.getInventory().items)
            if(!stack.isEmpty() && (item==null?FOOD.containsKey(stack.getItem()):stack.is(item)))return stack;
        return ItemStack.EMPTY;
    }
    private static void give(ServerPlayer p,ItemStack stack){
        if(!p.getInventory().add(stack))p.drop(stack,false);
    }
    static void lines(CompoundTag v,String title,String a,String b,String c,String button){
        v.putString("title",title);
        v.putString("a",a);
        v.putString("b",b);
        v.putString("c",c);
        v.putString("button",button);
    }
    // Each panel evaluates the exact same prerequisites on display and again on server click.
    static String panel(ServerPlayer p,BlockPos pos,String kind,CompoundTag v,boolean run){
        var w=p.serverLevel();
        var m=TardisStateManager.get(w).orElse(null);
        boolean test=demo(p);
        String low="Kullanılabilir FE yetersiz. Acil rezerv korunuyor.";
        var id=m==null?"":m.getId();
        switch(kind){
            case "galley_hob" -> {
                var raw=first(p,null);
                lines(v,"Mutfak  /  Isıl işlem","Envanter sırasına göre bir porsiyon pişirir.",
                    "Çiğ et, balık veya patates","Bir porsiyon   ·   300 FE",raw.isEmpty()?"":"Pişir");
                if(raw.isEmpty())return "Pişirilecek malzeme yok.";
                if(!run)break;
                if(!pay(w,300))return low;
                Item out=FOOD.get(raw.getItem());
                raw.shrink(1);give(p,new ItemStack(out));return "Porsiyon hazır.";
            }
            case "galley_sink" -> {
                var bottle=Canteen.active(p);
                if(!test&&Canteen.left(bottle)>=0&&Canteen.left(bottle)<ProvisionRules.MAX_SIPS){
                    lines(v,"Mutfak  /  Su filtresi","Takılı veya eldeki matara   ·   "+Canteen.left(bottle)+" / 4",
                        "Geminin içme suyu hattı","Dolu mataradan sonra cam şişe doldurabilirsin.","Matarayı doldur");
                    if(!run)break;
                    return Canteen.change(p,bottle,true).equals("filled")?"Matara dolu.":"Matara doldurulamadı.";
                }
                var water=first(p,Items.WATER_BUCKET);var flask=first(p,Items.GLASS_BOTTLE);
                lines(v,"Mutfak  /  Su filtresi","Bir su kovası ve bir cam şişe gerekir.",
                    "Çıktı   ·   Su şişesi ve boş kova","Filtreleme   ·   100 FE",water.isEmpty()||flask.isEmpty()?"":"Şişeyi doldur");
                if(water.isEmpty() || flask.isEmpty())return "Su veya şişe eksik.";
                if(!run)break;
                if(!pay(w,100))return low;
                water.shrink(1);flask.shrink(1);give(p,new ItemStack(Items.BUCKET));
                give(p,PotionContents.createItemStack(Items.POTION,Potions.WATER));return "Temiz su hazır.";
            }
            case "grow_lamp","grow_bed" -> {
                BlockPos at=kind.equals("grow_bed")?pos:pos.below(2);
                boolean ok=is(w,at,"grow_bed") && ready(w,at);
                var state=w.getBlockState(at);
                int n=ok?state.getValue(GROWTH):0;
                var seed=first(p,Items.WHEAT_SEEDS);
                lines(v,"Hidroponik  /  Buğday",!ok?"Tepsi ile lamba arasında bir boşluk bırak.":
                    switch(n){case 0->"Boş tepsi   ·   Bir buğday tohumu gerekir";case 1->"Çimleniyor";case 2->"Başak veriyor";default->"Hasada hazır";},
                    "İki büyüme evresi   ·   Her biri 60 sn, 200 FE","Hasat   ·   Bir buğday ve bir tohum",
                    !ok?"":n==3?"Hasat et":n==0&&!seed.isEmpty()?"Tohumu ek":"");
                if(!run)break;
                if(!ok)return "Tepsi ve ışık bağlantısını kontrol et.";
                if(n==0){
                    if(seed.isEmpty())return "Tohum yok.";
                    if(!w.setBlockAndUpdate(at,state.setValue(GROWTH,1)))return "Tepsi kullanılamıyor.";
                    seed.shrink(1);w.scheduleTick(at,state.getBlock(),1200);return "Ekim tamamlandı.";
                }
                if(n!=3 || !w.setBlockAndUpdate(at,state.setValue(GROWTH,0)))return "Henüz yetişmedi.";
                give(p,new ItemStack(Items.WHEAT));give(p,new ItemStack(Items.WHEAT_SEEDS));return "Hasat toplandı.";
            }
            case "med_arm","med_chair" -> {
                var seat=kind.equals("med_chair")?pos:pos.below(2);
                boolean ok=is(w,seat,"med_chair") && w.isEmptyBlock(seat.above()) && is(w,seat.above(2),"med_arm");
                var honey=first(p,Items.HONEY_BOTTLE);
                boolean hurt=p.getHealth()<p.getMaxHealth();
                lines(v,"Revir  /  Doku onarımı","Sağlık   "+p.getHealth()+" / "+p.getMaxHealth()+"     Zırh   "+p.getArmorValue(),
                    !ok?"Koltuğun iki blok üstüne tedavi kolu tak.":hurt?"Doku hasarı var.":"Yaşam bulguları normal.",
                    "Bir bal şişesi ve 800 FE   ·   +4 sağlık",ok&&hurt&&!honey.isEmpty()?"Tedaviyi başlat":"");
                if(!run)break;
                if(!ok || !hurt || honey.isEmpty())return "Tedavi gerekmiyor veya malzeme eksik.";
                if(!pay(w,800))return low;
                honey.shrink(1);give(p,new ItemStack(Items.GLASS_BOTTLE));p.heal(4);return "Tedavi tamamlandı.";
            }
            case "rinse_column","rinse_jet" -> {
                var state=Expedition.state(p);
                int dust=state.getInt("suitDust");
                boolean poison=p.hasEffect(MobEffects.POISON)||Atmosphere.load(state)>0;
                var water=first(p,Items.WATER_BUCKET);
                boolean ok=rinseReady(w,pos,kind);
                lines(v,"Arındırma  /  Giysi","Kir %"+dust+" • Zehir %"+state.getInt("surfaceToxin")+" • Toz %"+state.getInt("surfaceFallout"),
                    ok?"Toz ve zehri giderir. Doz korunur.":"İki sütun ve iki püskürtücüyü kontrol et.",
                    "Bir su kovası   ·   500 FE",ok&&(dust>0||poison)&&!water.isEmpty()?"Arındır":"");
                if(!run)break;
                if(!ok || (dust==0&&!poison) || water.isEmpty())return "Sistem hazır değil veya giysi temiz.";
                if(!pay(w,500))return low;
                water.shrink(1);give(p,new ItemStack(Items.BUCKET));Atmosphere.clear(state);
                p.removeEffect(MobEffects.POISON);return "Giysi arındırıldı.";
            }
            case "bridge_brake" -> {
                boolean lock=m!=null && m.isHandbrakeLocked();
                lines(v,"Köprü  /  El freni",m==null?"Sergide uçuş devre dışı.":lock?"Kilitli":"Serbest",
                    "Yalnızca gemi yerdeyken kullanılabilir.","Freni bırakırsan kazı durur.",
                    m==null||!idle(m)?"":lock?"Freni bırak":"Freni kilitle");
                if(!run)break;
                if(m==null||!idle(m))return "Uçuş sırasında fren değiştirilemez.";
                m.setHandbrakeLockState(!lock,p);return m.isHandbrakeLocked()?"Fren kilitli.":"Fren serbest.";
            }
            case "bridge_scope" -> {
                int page=is(w,pos.below(),"structure_radar")?1:is(w,pos.below(),"navigation_terminal")?3:is(w,pos.below(),"mining_terminal")?4:0;
                String name=page==1?"Yapı radarı":page==3?"Navigasyon":page==4?"Madencilik":"Bağlı değil";
                lines(v,"Köprü  /  "+name,"Alt terminalin verilerini kullanır.",test?"Sergide gemi bağlantısı yok.":"Gemi bağlantısı etkin.",
                    "Alt bloğa tıklayarak yerel paneli açabilirsin.",test||page==0?"":"Gemi ekranını aç");
                if(!test)v.putInt("page",page);
            }
            case "power_gauge" -> lines(v,"Enerji  /  FE matrisi",test?"Altı hücre   ·   Bir acil kapasitör":
                    LongFEEnergySystem.getEnergy(w,id)+" / "+LongFEEnergySystem.getCapacity(w,id)+" FE",
                    test?"Acil rezerv görevdeki sistemlere ayrılır.":"Acil rezerv   "+ShipRoomRegistry.feEmergencyReserve(id)+" FE",
                    "Öncelik 100 hatları rezervi kullanabilir.","");
            case "warp_lens_unit" -> lines(v,"Sıçrama  /  WE matrisi",test?"Altı kapasitör ve bir dönüştürücü":
                    WarpEnergySystem.getEnergy(w)+" / "+WarpEnergySystem.capacityForShip(id)+" WE",
                    test?"Katalizör ve verim bobini içerir.":WarpFeed.status(w),"Mercek üretim durumunu izler.","");
            case "drive_rotor" -> lines(v,"Motor  /  Menzil",test?"Üç menzil bobini ve bir dengeleyici":
                    "Menzil   "+ShipRoomRegistry.maxRange(id)+" blok",
                    test?"Motor yükseltmelerini buradan izle.":m.isHandbrakeLocked()?"El freni kilitli.":"El freni serbest.",
                    "Oda denetleyicisinden tarama yapabilirsin.","");
            case "lab" -> lines(v,"Laboratuvar  /  Sergi","Numune tarayıcı ve donanım tezgâhı","Gemi içinde araştırma konsoluna bağlanır.",
                    "Bu alanda görev ilerlemesi kaydedilmez.","");
            case "star_chart","archive" -> lines(v,"Seyir arşivi  /  Sergi","Harita, alttaki arşiv konsoluna bağlanır.",
                    "Gemide yapı kayıtlarını ve rota verisini işler.","Bu alanda sefer başlatılamaz.","");
        }
        return "";
    }
    private static boolean rinseReady(ServerLevel w,BlockPos pos,String kind){
        Direction d=w.getBlockState(pos).getValue(FRONT).getClockWise();
        for(int x=0;x<4;x++)for(int y=0;y<3;y++){
            if(kind.equals("rinse_jet")?(y!=2||x==0||x==3):(y==2||x==1||x==2))continue;
            BlockPos a=pos.relative(d,-x).below(y);
            if(is(w,a,"rinse_column") && is(w,a.above(),"rinse_column") &&
               is(w,a.relative(d,3),"rinse_column") && is(w,a.relative(d,3).above(),"rinse_column") &&
               is(w,a.relative(d).above(2),"rinse_jet") && is(w,a.relative(d,2).above(2),"rinse_jet"))return true;
        }
        return false;
    }
}
