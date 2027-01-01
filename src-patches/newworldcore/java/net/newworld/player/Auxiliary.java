package net.newworld.player;

import java.util.*;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.core.*;
import net.newworld.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import static net.newworld.player.ShipMachine.Device;
import static net.newworld.player.MatrixBank.fmt;

/** The single active reactor charges the ship FE matrix. Existing nodes retain all transfer and reserve rules. */
@EventBusSubscriber(modid="newworldcore")
public final class Auxiliary extends SavedData {
    private static final int[] RATE={2000,5000,10000,20000,40000,65000,100000};
    private static final String[] NEED={"","grid","automation","sample_koz","sample_kiragi","sample_arsiv","sample_yarik"};
    private static final String[] STUDY={"Başlangıç","Güç","Elektronik","Köz","Kırağı","Arşiv","Yarık"};
    private static final int[] RADIUS={12,20,32,48};
    private static final int[] COST={1000,3500,14200,46000};
    private static final double[] GRAVITY={.08,.04,.12};
    private static final String[] PROFILE={"Standart  1 g","Hafif  0,5 g","Ağır  1,5 g"};
    private static final ResourceLocation MOD=MatrixStation.key("field_gravity");
    private static final TicketType<BlockPos> LEASE=TicketType.create("newworld_services",BlockPos::compareTo,35);
    private final EnumMap<Device,BlockPos> points=new EnumMap<>(Device.class);
    private final EnumSet<Device> enabled=EnumSet.noneOf(Device.class);
    private int stage,range,gravity,shieldCoils,gravityCoils;
    private boolean field,regulator,reactor,excavating;
    private int input;
    private static final Factory<Auxiliary> FACTORY=new Factory<>(Auxiliary::new,(t,provider)->{
        var a=new Auxiliary();
        for(var d:Device.values())if(d.terminal==null&&t.contains(d.name())){
            a.points.put(d,BlockPos.of(t.getLong(d.name())));
            if(t.getBoolean("on"+d))a.enabled.add(d);
        }
        a.excavating=t.getBoolean("excavating");
        a.shieldCoils=Math.clamp(t.getInt("shieldCoils"),0,3);
        a.gravityCoils=Math.clamp(t.getInt("gravityCoils"),0,3);
        a.stage=Math.clamp(t.getInt("stage"),0,RATE.length-1);
        a.range=Math.clamp(t.getInt("range"),0,RADIUS.length-1);
        a.gravity=Math.clamp(t.getInt("gravity"),0,GRAVITY.length-1);
        return a;
    });
    static Auxiliary get(ServerLevel w){return w.getDataStorage().computeIfAbsent(FACTORY,"newworld_services");}
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider provider){
        points.forEach((d,p)->{t.putLong(d.name(),p.asLong());t.putBoolean("on"+d,enabled.contains(d));});
        t.putBoolean("excavating",excavating);
        t.putInt("shieldCoils",shieldCoils);t.putInt("gravityCoils",gravityCoils);
        t.putInt("stage",stage);t.putInt("range",range);t.putInt("gravity",gravity);
        return t;
    }
    void connect(ShipMachine.Hub h){
        points.put(h.device(),h.getBlockPos().immutable());
        if(h.device()==Device.ARC)enabled.add(Device.ARC);
        else enabled.remove(h.device());
        setDirty();
    }
    private boolean bound(ShipMachine.Hub h){return h.getBlockPos().equals(points.get(h.device()));}
    private boolean ready(ServerLevel w,Device d){
        var p=points.get(d);
        return enabled.contains(d)&&p!=null&&w.hasChunkAt(p)&&w.getBlockEntity(p) instanceof ShipMachine.Hub h
                &&h.device()==d&&h.complete(w);
    }
    public static boolean feeds(ServerLevel w){
        return "dwm".equals(w.dimension().location().getNamespace())&&get(w).reactor;
    }
    static int generation(ServerLevel w){var a=get(w);return a.reactor?a.input:-1;}
    static String output(ServerLevel w){
        var a=get(w);
        return a.reactor?fmt(a.input)+" / "+fmt(RATE[a.stage])+" FE/t":"Devre dışı";
    }
    // The excavation switch belongs to this interior, never to the DWM shields.
    public static boolean mining(Object manager){
        if(!(manager instanceof TardisStateManager m)||m.getWorld()==null||!m.isHandbrakeLocked())return false;
        return get(m.getWorld()).excavating;
    }
    public static boolean setMining(Object manager,boolean on){
        if(!(manager instanceof TardisStateManager m)||m.getWorld()==null)return false;
        var w=m.getWorld();
        if(!w.getServer().isSameThread())return false;
        var a=get(w);
        on=on&&m.isHandbrakeLocked();
        if(a.excavating!=on){a.excavating=on;a.setDirty();}
        return on;
    }
    public static Object miningCall(Object manager,String op,Object[] args){
        return "writeMining".equals(op)?setMining(manager,Boolean.TRUE.equals(args[0])):mining(manager);
    }
    public record Excavator(Object manager) implements PlayerMiningStop0701.Switch {
        public boolean isMiningEnabled(){return mining(manager);}
        public boolean setMiningEnabled(boolean on){return setMining(manager,on);}
    }
    static String toggle(ServerPlayer p){
        var m=TardisStateManager.get(p.serverLevel()).orElseThrow();
        if(!m.isHandbrakeLocked())return "Önce el frenini çek.";
        return setMining(m,!mining(m))?"Kazı açıldı.":"Kazı durduruldu.";
    }
    private static String progress(String text){
        int end=text.indexOf('%');
        return end<0?"—":text.substring(0,end+1).replace('.',',');
    }
    static void miningView(ServerPlayer p,CompoundTag t){
        var w=p.serverLevel();var m=TardisStateManager.get(w).orElseThrow();
        boolean brake=m.isHandbrakeLocked(),on=mining(m);
        var data=PlayerMining0700.sample(p);
        long stored=LongFEEnergySystem.getEnergy(w,m.getId()),cap=LongFEEnergySystem.getCapacity(w,m.getId());
        t.putString("title","Madencilik");
        t.putBoolean("idle",DeckLife.idle(m)&&!on);
        t.putString("device","MINING");
        MachineParts.mining(p,m.getId(),t);
        t.putString("status",fmt(stored)+" / "+fmt(cap)+" FE");
        t.putInt("pct",cap<=0?0:(int)(100.0*stored/cap));
        t.putString("line1","El freni   "+(brake?"Çekili":"Serbest")+"     /     Kazı   "+(on?"Açık":"Kapalı"));
        t.putString("line2","Tarama   "+progress(data.scan())+"     /     Çıkarma   "+progress(data.extraction()));
        t.putString("line3",!on?"El frenini bırakınca kazı durur.":switch(data.status()){
            case "WAITING FOR MODULE" -> "Kazı modülü bulunamadı.";
            case "WAITING FOR BUFFER" -> "Toplama tamponu bulunamadı.";
            case "NO ENERGY" -> "Enerji yetersiz.";
            case "BUFFER FULL" -> "Toplama tamponu dolu.";
            case "SCANNING" -> "Cevherler taranıyor.";
            case "MINING" -> "Kazı sürüyor.";
            default -> "Ayrıntılar için Kaynaklar’ı aç.";
        });
        t.putString("note",!brake?"Başlatmak için el frenini çek.":"Dış kalkan bağımsız çalışır.");
        t.putString("button",on?"Kazıyı durdur":"Kazıyı başlat");
        t.putBoolean("locked",!brake);
        t.putString("mode","Kaynaklar   ›");
    }
    static String action(ServerPlayer p,ShipMachine.Hub h,int id){
        var w=p.serverLevel();
        if(!DeckLife.idle(TardisStateManager.get(w).orElseThrow()))return "Ayar için inişi bekle.";
        var a=get(w);var d=h.device();
        if(!a.bound(h)){
            if(id!=1)return "Önce gemiye bağla.";
            a.connect(h);return "Bağlantı bu makineye taşındı.";
        }
        if(id==3){
            if(d!=Device.SHIELD&&d!=Device.GRAVITY)return "Ark kademeleri araştırmayla açılır.";
            int n=d==Device.SHIELD?a.shieldCoils:a.gravityCoils;
            if(n>=3)return "Tüm bobinler takılı.";
            if(!MachineParts.take(p,"warp_efficiency_coil"))return "Bobini G/Ç veya çantaya koy.";
            if(d==Device.SHIELD)a.shieldCoils++;else a.gravityCoils++;
            a.setDirty();return "Bobin kalıcı olarak işlendi.";
        }
        if(id==1){
            if(!a.enabled.remove(d))a.enabled.add(d);
        }else if(d==Device.SHIELD)a.range=(a.range+1)%RADIUS.length;
        else if(d==Device.GRAVITY)a.gravity=(a.gravity+1)%GRAVITY.length;
        else return "Araştırma bitince kademe otomatik açılır.";
        a.setDirty();return "";
    }
    private int draw(Device d){
        return d==Device.SHIELD?COST[range]*(10-shieldCoils)/10:500*(10-gravityCoils)/10;
    }
    static void view(ServerPlayer p,ShipMachine.Hub h,CompoundTag t){
        var a=get(p.serverLevel());var d=h.device();
        boolean connected=a.bound(h),on=a.enabled.contains(d);
        var w=p.serverLevel();
        String ship=TardisStateManager.get(w).orElseThrow().getId();
        long store=LongFEEnergySystem.getEnergy(w,ship),cap=LongFEEnergySystem.getCapacity(w,ship);
        String charge=fmt(store)+" / "+fmt(cap)+" FE";
        t.putString("title",d.title);
        t.putString("device",d.name());t.putBoolean("connected",connected);
        t.putBoolean("idle",DeckLife.idle(TardisStateManager.get(w).orElseThrow()));
        if(d==Device.ARC){
            t.putInt("stage",a.stage);
            for(int i=0;i<RATE.length;i++)t.putString("step"+i,STUDY[i]+"   /   "+fmt(RATE[i])+" FE/t");
        }else{
            t.putInt("stage",d==Device.SHIELD?a.shieldCoils:a.gravityCoils);
            t.putInt("stock",MachineParts.stock(p,"warp_efficiency_coil"));
            t.putInt("base",d==Device.SHIELD?COST[a.range]:500);
            t.putInt("draw",a.draw(d));
        }
        t.putInt("pct",cap<=0?0:(int)(100.0*store/cap));
        t.putString("status",charge);
        t.putString("button",!connected?"Gemiye bağla":on?"Kapat":"Aç");
        if(!connected){
            t.putString("line1","Bu makine yedekte.");
            t.putString("line2","Bağlarsan önceki konum devreden çıkar.");
            t.putString("line3","Gemi başına tek etkin makine.");
            t.putString("note","Aynı türden iki cihaz üretimi artırmaz.");return;
        }
        boolean running=d==Device.ARC?a.reactor:d==Device.SHIELD?a.field:a.regulator;
        t.putString("note",!on?"Kapalı":running?"Çalışıyor":"Bekliyor • Enerji, iniş ve kasayı kontrol et.");
        switch(d){
            case ARC -> {
                t.putString("line1","MK"+(a.stage+1)+"    Yakıtsız    "+fmt(RATE[a.stage])+" FE/t");
                t.putString("line2","Matrise aktarılan   "+fmt(a.reactor?a.input:0)+" FE/t");
                t.putString("line3",a.stage+1<RATE.length?"Sonraki araştırma   "+STUDY[a.stage+1]+"  •  "+fmt(RATE[a.stage+1])+" FE/t":"Son kademe   •   100.000 FE/t");
                if(on&&running)t.putString("note",store>=cap?"Depo dolu   /   Üretim beklemede":"Ana matris   /   Gemi ve bağlı makineler");
            }
            case SHIELD -> {
                t.putString("line1","Dış yarıçap   "+RADIUS[a.range]+" blok    "+fmt(a.draw(Device.SHIELD))+" FE/t");
                t.putString("line2","Isı • Gaz • Gezegen ışınımı • İtme");
                t.putString("line3","Yer çekimi   "+(a.regulator?PROFILE[a.gravity]:"Düzenleyici kapalı"));
                t.putString("mode","Menzil   ›");
            }
            case GRAVITY -> {
                t.putString("line1",PROFILE[a.gravity]+"     "+a.draw(Device.GRAVITY)+" FE/t");
                t.putString("line2","İç mekân   •   Tüm güverteler");
                t.putString("line3",a.field?"Dış alan   •   "+RADIUS[a.range]+" blok":"Dış alan için kalkanı aç.");
                t.putString("mode","Profil   ›");
            }
            default -> throw new IllegalStateException();
        }
    }
    // Keep enabled services loaded while the owner is online, including remote excursions.
    private void service(ServerPlayer owner,TardisStateManager ship,Map<ServerPlayer,Double> gravityTargets){
        var w=ship.getWorld();
        var outside=ship.getExteriorWorld();
        var base=ship.getCurrentExteriorPosition();
        boolean landed=outside!=null&&base!=null&&DeckLife.idle(ship);
        field=regulator=reactor=false;
        if(w.getServer().getTickCount()%20==0)for(var d:enabled){
            var pos=points.get(d);
            if(pos!=null)w.getChunkSource().addRegionTicket(LEASE,new ChunkPos(pos),1,pos);
        }
        while(stage+1<RATE.length&&ChapterOne.done(owner,NEED[stage+1])){stage++;setDirty();}
        String id=ship.getId();
        reactor=ready(w,Device.ARC)&&ShipRoomRegistry.feIoModules(id)>0;

        if(ready(w,Device.GRAVITY))regulator=DeckLife.pay(w,5L*draw(Device.GRAVITY));
        if(landed&&ready(w,Device.SHIELD))field=DeckLife.pay(w,5L*draw(Device.SHIELD));
        if(regulator)for(var p:w.players())gravityTargets.put(p,GRAVITY[gravity]);
        if(!field||outside.players().isEmpty())return;
        int r=RADIUS[range];
        var c=Vec3.atCenterOf(base);
        for(var p:outside.players()){
            if(p.distanceToSqr(c)>r*r||p.isSpectator())continue;
            p.clearFire();
            p.removeEffect(MobEffects.POISON);
            if(regulator)gravityTargets.put(p,GRAVITY[gravity]);
        }
        for(var mob:outside.getEntitiesOfClass(Mob.class,new AABB(base).inflate(r),
                m->m instanceof Enemy&&m.isAlive()&&m.distanceToSqr(c)<=r*r)){
            var v=mob.position().subtract(c);
            var push=new Vec3(v.x,0,v.z);
            if(push.lengthSqr()<.001)push=new Vec3(1,0,0);
            push=push.normalize().scale(.7);
            mob.setTarget(null);mob.getNavigation().stop();
            mob.setDeltaMovement(push.x,Math.max(.12,mob.getDeltaMovement().y),push.z);
            mob.hurtMarked=true;
        }
        if(outside.players().stream().anyMatch(p->p.distanceToSqr(c)<(r+24)*(r+24))){
            double phase=(outside.getGameTime()%120)*Math.PI/60;
            for(int i=0;i<16;i++){
                double a=phase+i*Math.PI/8;
                double elev=(i%4)*.31;
                outside.sendParticles(ParticleTypes.ELECTRIC_SPARK,c.x+r*Math.cos(a)*Math.cos(elev),
                        c.y+r*Math.sin(elev),c.z+r*Math.sin(a)*Math.cos(elev),1,0,0,0,0);
            }
        }
    }
    // Credit at most the rated amount per actual server tick, even after a long pause.
    @SubscribeEvent public static void generate(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel w)||!"dwm".equals(w.dimension().location().getNamespace()))return;
        var a=get(w);
        var ship=TardisStateManager.get(w).orElse(null);
        if(a.excavating&&(ship==null||!ship.isHandbrakeLocked())){a.excavating=false;a.setDirty();}
        if(!a.reactor)return;
        if(ship==null||ship.getWorld()!=w||!a.ready(w,Device.ARC)){
            a.reactor=false;a.input=0;return;
        }
        a.input=(int)LongFEEnergySystem.add(w,ship.getId(),RATE[a.stage],false);
    }
    private static final ResourceLocation LEDGE=MatrixStation.key("field_jump");
    private static void assist(ServerPlayer p,double gravity){
        var attr=p.getAttribute(Attributes.JUMP_STRENGTH);
        if(attr==null)return;
        double boost=SurfaceRules.jumpAssist(gravity);
        var old=attr.getModifier(LEDGE);
        if(old!=null&&Math.abs(old.amount()-boost)<.00001)return;
        if(old!=null)attr.removeModifier(LEDGE);
        if(boost>0)attr.addTransientModifier(new AttributeModifier(LEDGE,boost,AttributeModifier.Operation.ADD_VALUE));
    }
    @SubscribeEvent public static void server(ServerTickEvent.Post event){
        var server=event.getServer();
        if(server.getTickCount()%5!=0)return;
        var targets=new HashMap<ServerPlayer,Double>();
        for(var w:server.getAllLevels()){
            if(!w.dimension().location().getNamespace().equals("dwm"))continue;
            var ship=TardisStateManager.get(w).orElse(null);
            if(ship==null||ship.getOwner()==null||ship.getWorld()!=w)continue;
            var p=server.getPlayerList().getPlayer(ship.getOwner());
            var a=get(w);
            if(p!=null&&p.isAlive()&&!p.isSpectator())a.service(p,ship,targets);
            else a.field=a.regulator=a.reactor=false;
        }
        for(var p:server.getPlayerList().getPlayers()){
            var attr=p.getAttribute(Attributes.GRAVITY);
            if(attr==null)continue;
            var goal=targets.get(p);
            double factor=goal==null?Atmosphere.factor(p):goal/.08;
            assist(p,p.isSpectator()||p.getAbilities().flying?1:factor);
            if(goal==null){
                // Multiply the native gravity, preserving third-party modifiers on field exit.
                var old=attr.getModifier(MOD);
                if(old!=null&&Math.abs(old.amount()-(factor-1))<.00001)continue;
                if(old!=null)attr.removeModifier(MOD);
                if(factor!=1)attr.addTransientModifier(new AttributeModifier(MOD,factor-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                continue;
            }
            if(!p.isSpectator()&&!p.getAbilities().flying){
                if(attr.hasModifier(MOD)&&Math.abs(attr.getValue()-goal)<.00001)continue;
                attr.removeModifier(MOD);
                double old=attr.getValue();
                if(old>.00001&&Math.abs(old-goal)>.00001)
                    attr.addTransientModifier(new AttributeModifier(MOD,goal/old-1,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }else if(attr.hasModifier(MOD))attr.removeModifier(MOD);
        }
    }
    public static boolean protectedAt(ServerLevel level,Vec3 pos){
        for(var w:level.getServer().getAllLevels()){
            if(!w.dimension().location().getNamespace().equals("dwm"))continue;
            var a=get(w);
            if(!a.field)continue;
            var m=TardisStateManager.get(w).orElse(null);
            if(m==null||m.getExteriorWorld()!=level||!DeckLife.idle(m))continue;
            var center=m.getCurrentExteriorPosition();
            if(center!=null&&center.distToCenterSqr(pos)<=RADIUS[a.range]*RADIUS[a.range])return true;
        }
        return false;
    }
    @SubscribeEvent public static void filter(MobEffectEvent.Applicable e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getEffectInstance().is(MobEffects.POISON)
                &&protectedAt(p.serverLevel(),p.position()))e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
    @SubscribeEvent public static void heat(LivingIncomingDamageEvent e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var s=e.getSource();
        if((s.is(DamageTypes.IN_FIRE)||s.is(DamageTypes.ON_FIRE)||s.is(DamageTypes.HOT_FLOOR)
                ||s.is(DamageTypes.CAMPFIRE)||s.is(DamageTypes.LAVA))&&protectedAt(p.serverLevel(),p.position()))e.setCanceled(true);
    }
}
