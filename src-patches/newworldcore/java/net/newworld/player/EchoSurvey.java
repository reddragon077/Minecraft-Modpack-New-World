package net.newworld.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import static net.newworld.player.ChapterOne.*;

/** The first echo is a local signal. Only a decoded, confirmed field survey can place a site. */
final class EchoSurvey {
    private final FieldWork field;
    EchoSurvey(ServerPlayer p,BlockPos pos){field=new FieldWork(p,pos);}
    void update(ServerPlayer p){field.tick(p);}
    private static final String MARK="echo11Site", ORDER="echo11Order", STEP="echo11Step";
    private static final int[][] SHUFFLES={{1,0,2},{2,1,0},{2,0,1},{0,2,1},{1,2,0}};
    static boolean surface(ServerPlayer p){
        if(!p.isAlive()||p.isSpectator()||p.serverLevel()!=p.server.overworld()||p.isUnderWater())return false;
        // The heightmap includes water. A swimmer can see the sky while their feet cannot.
        var point=p.isInWater()?BlockPos.containing(p.getEyePosition()):p.blockPosition();
        return p.serverLevel().canSeeSky(point);
    }
    private static BlockPos base(ServerPlayer p){
        var ship=Expedition.owner(p);
        return ship==null||ship.getExteriorWorld()!=p.serverLevel()?null:ship.getCurrentExteriorPosition();
    }
    private static double distance(ServerPlayer p,BlockPos q){
        return Math.hypot(p.getX()-q.getX()-.5,p.getZ()-q.getZ()-.5);
    }
    private static boolean canTune(ServerPlayer p){
        if(!surface(p))return false;
        var door=base(p);
        return door!=null&&Math.hypot(p.getX()-door.getX(),p.getZ()-door.getZ())>=96;
    }
    private static void tune(ServerPlayer p,CompoundTag t,boolean first){
        var at=p.blockPosition();
        if(first){
            // Project the first bearing back towards the surveyed path. A manual fix centres it on the player.
            var door=base(p);
            if(door==null)return;
            double scale=8/Math.max(1,distance(p,door));
            var q=at.offset((int)Math.round((door.getX()-at.getX())*scale),0,(int)Math.round((door.getZ()-at.getZ())*scale));
            if(p.serverLevel().getWorldBorder().isWithinBounds(q))at=q;
        }
        t.putLong(MARK,at.asLong());
        t.putInt(ORDER,p.getRandom().nextInt(SHUFFLES.length));
        t.putInt(STEP,0);
    }
    static void tick(ServerPlayer p,CompoundTag t,boolean home){
        if(done(p,"echo_data"))return;
        if(home){
            // A previous expedition already opened the lab. Never interrupt its orders or revoke recipes.
            if(done(p,"lab")||done(p,"grid")||done(p,"console"))award(p,"echo_data");
            return;
        }
        if(p.serverLevel()!=p.server.overworld()||!done(p,"horizon")||p.isSpectator())return;
        if(!t.contains(MARK)&&canTune(p)){
            tune(p,t,true);
            p.sendSystemMessage(Component.literal("§b◇ TANIK §rYer altında bir alıcı var. Mavi izleri takip et. N → Sefer → İstasyon 11"));
        }
        if(!t.contains(MARK))return;
        var q=BlockPos.of(t.getLong(MARK));
        if(distance(p,q)>24||!p.serverLevel().hasChunkAt(q))return;
        // The hologram tracks eye altitude on cliffs and over water. Only this receiver sees it.
        for(int i=0;i<3;i++)p.serverLevel().sendParticles(p,ParticleTypes.END_ROD,false,
                q.getX()+.5,p.getY()+.35+.55*i,q.getZ()+.5,3,.07,.08,.07,.002);
        p.serverLevel().sendParticles(p,ParticleTypes.SOUL_FIRE_FLAME,false,
                q.getX()+.5,p.getY()+.25,q.getZ()+.5,9,.42,.02,.42,.002);
    }
    private static boolean near(ServerPlayer p,CompoundTag t){
        return t.contains(MARK)&&distance(p,BlockPos.of(t.getLong(MARK)))<=5&&surface(p);
    }
    private static int[] order(CompoundTag t){
        return SHUFFLES[Math.floorMod(t.getInt(ORDER),SHUFFLES.length)];
    }
    void snapshot(ServerPlayer p,CompoundTag v){
        var t=Expedition.state(p);
        v.putBoolean("decoded",done(p,"echo_data"));
        v.putBoolean("horizon",done(p,"horizon"));
        v.putBoolean("pack",done(p,"field_pack"));
        if(v.getBoolean("decoded")){field.snapshot(p,v);return;}
        if(!v.getBoolean("horizon"))return;
        v.putBoolean("tune",canTune(p));
        if(!t.contains(MARK))return;
        var q=BlockPos.of(t.getLong(MARK));
        v.putString("site","X "+q.getX()+"    Z "+q.getZ());
        v.putString("current","X "+p.getBlockX()+"    Z "+p.getBlockZ());
        v.putInt("metres",(int)Math.ceil(distance(p,q)));
        v.putBoolean("near",near(p,t));
        v.putInt("step",t.getInt(STEP));
        for(int i=0;i<3;i++)v.putInt("pulse"+i,order(t)[i]);
    }
    String receive(ServerPlayer p,int id){
        var t=Expedition.state(p);
        if(done(p,"echo_data"))return field.receive(p,id);
        if(!done(p,"horizon")||!surface(p))return "Ufuk kaydını tamamla ve açık havaya çık.";
        if(id==4){
            if(!canTune(p))return "Yeniden ölçmek için dış kapıdan 96 blok uzaklaş.";
            tune(p,t,false);
            return "Yeni iz bulundu. Kayıtlar baştan başlıyor.";
        }
        if(id<1||id>3||!near(p,t))return "Sinyalin 5 blok yakınına gel.";
        int step=t.getInt(STEP);
        if(order(t)[id-1]!=step){
            t.putInt(STEP,0);
            return "Zaman sırası bozuldu. En eski kayıttan tekrar başla.";
        }
        if(step<2){
            t.putInt(STEP,step+1);
            return step==0?"Kapı kapandı. İçeride biri kaldı.":"Hava akışı durdu. Son izi dinle.";
        }
        FieldSites.get(p).origin(p);
        award(p,"echo_data");
        if(!done(p,"echo_data"))return "Arşive erişilemiyor. Son kaydı tekrar dene.";
        t.remove(MARK);t.remove(ORDER);t.remove(STEP);
        p.sendSystemMessage(Component.literal("§b◇ TANIK §rBu senin nefesin. Ama sen nefes almadan bir saniye önce kaydedilmiş."));
        return "Güç devresinin şeması kurtarıldı.";
    }
}
