package net.newworld.player;

import static net.newworld.player.SurfaceRules.*;
import mekanism.api.radiation.IRadiationManager;
import mekanism.common.capabilities.Capabilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Native planet conditions are sampled at the player's feet, without loading other chunks.
 * The field changes gravity through Auxiliary. Mekanism owns the player's only radiation dose. */
final class Atmosphere {
    private Atmosphere(){}
    static int index(ResourceKey<Level> dim){
        String id=dim.location().toString();
        for(int i=1;i<WORLDS.size();i++)if(WORLDS.get(i).id().equals(id))return i;
        return 0;
    }
    static double factor(ServerPlayer p){
        int i=index(p.serverLevel().dimension());
        if(i==0||p.isCreative()||p.isSpectator()||p.getAbilities().flying)return 1;
        return gravity(i,p.serverLevel().getGameTime(),FieldGear.read(p).gravity())/100.;
    }

    static String gas(int g){return switch(g){case 1 -> "Spor";case 2 -> "Ağır gaz";case 3 -> "Buhar";default -> "Temiz";};}
    private static Conditions sample(ServerPlayer p,int i,boolean shield){
        if(i==0)return new Conditions(0,0,0);
        var w=p.serverLevel();
        return SurfaceRules.sample(i,p.getBlockY(),w.canSeeSky(p.blockPosition().above()),w.getGameTime()/20,shield);
    }
    private static boolean filter(FieldGear.Kit kit,int gas){
        if(kit.left()==0)return false;
        int price=filterCost(gas,kit.sealed());
        if(price==0)return false;
        var stack=kit.air();
        int left=kit.left();
        if(left<=price)stack.shrink(1);
        else stack.setDamageValue(stack.getDamageValue()+price);
        return left>=price;
    }
    private static void effect(ServerPlayer p,net.minecraft.core.Holder<MobEffect> effect){
        p.addEffect(new MobEffectInstance(effect,50,0,false,false,true));
    }
    static void clear(CompoundTag t){
        t.remove("surfaceToxin");t.remove("surfaceFallout");t.remove("suitDust");
    }
    static int load(CompoundTag t){return Math.max(t.getInt("surfaceToxin"),t.getInt("surfaceFallout"));}

    /** One update per crew second. Penalties debit expedition time and never prevent recall. */
    static int tick(ServerPlayer p,CompoundTag t,boolean home){
        int i=home?0:index(p.serverLevel().dimension());
        int old=t.getInt("surfaceHeat"),toxin=t.getInt("surfaceToxin"),dust=t.getInt("surfaceFallout");
        if(i==0&&old==0&&toxin==0&&dust==0)return 0;
        boolean shield=i!=0&&Auxiliary.protectedAt(p.serverLevel(),p.position());
        var c=sample(p,i,shield);
        var gear=i==0?FieldGear.Kit.EMPTY:FieldGear.read(p);
        int heat=temperature(old,c.heat(),gear.climate(),home);
        // Calibration improves recovery with a fitted liner. It cannot replace any equipment.
        if(gear.climate()&&heat!=0&&ChapterOne.done(p,"heat_curve"))
            heat-=Integer.signum(heat)*Math.min(2,Math.abs(heat));
        int dirty=0;
        if(c.gas()!=0){
            if(p.tickCount%40==0)p.serverLevel().sendParticles(c.gas()==3?ParticleTypes.CLOUD:ParticleTypes.SPORE_BLOSSOM_AIR,
                p.getX(),p.getY()+.6,p.getZ(),6,1.6,.5,1.6,.01);
            dirty=1;
        }
        boolean filtered=filter(gear,c.gas());
        if(c.gas()!=0&&gear.left()==0&&filtered)p.sendSystemMessage(Component.literal("§eTanık • Filtre tükendi. Temiz bölgeye geç veya kartuşu değiştir."));
        if(filtered&&ChapterOne.done(p,"heat_curve"))toxin=Math.max(0,toxin-1);
        toxin=Math.clamp(toxin+(c.gas()!=0&&!filtered?c.gas()==2?4:3:home? -6:-2),0,100);
        var manager=IRadiationManager.INSTANCE;
        if(c.radiation()>0&&manager.isRadiationEnabled()){
            // Planetary flux is local, never seed persistent sources or affect a reactor leak.
            int intensity=gear.gravity()==2?0:c.radiation();
            if(intensity>0){
                manager.radiate(p,intensity*.00002);
                if(p.tickCount%40==0)dust=Math.min(100,dust+intensity);
                dirty+=intensity;
            }
        }else if(home&&p.tickCount%100==0)dust=Math.max(0,dust-1);
        if(dirty>0&&p.tickCount%100==0)t.putInt("suitDust",Math.min(100,t.getInt("suitDust")+dirty));
        t.putInt("surfaceHeat",heat);t.putInt("surfaceToxin",toxin);t.putInt("surfaceFallout",dust);
        if(i==0||shield)return 0;
        if(Math.abs(heat)>=180)effect(p,MobEffects.MOVEMENT_SLOWDOWN);
        if(toxin>=40)effect(p,MobEffects.WEAKNESS);
        if(toxin>=80&&c.gas()!=0&&!filtered)effect(p,MobEffects.POISON);
        if(dust>=70)effect(p,MobEffects.DIG_SLOWDOWN);
        return surcharge(heat,toxin,dust);
    }

    static String line(ServerPlayer p,CompoundTag t,int extra){
        int i=index(p.serverLevel().dimension());
        if(i==0)return "";
        var kit=FieldGear.read(p);
        boolean safe=Auxiliary.protectedAt(p.serverLevel(),p.position());
        var c=sample(p,i,safe);
        int g=(int)Math.round(p.getAttributeValue(Attributes.GRAVITY)*1250);
        String s=" §7• §b"+g+"% g";
        if(safe)return s+" §aKalkan";
        int heat=t.getInt("surfaceHeat"),gas=t.getInt("surfaceToxin"),dust=t.getInt("surfaceFallout");
        if(c.heat()!=0||heat!=0)s+=kit.climate()?" §aIsıl astar":" §e"+(heat<0||c.heat()<0?"Soğuk ":"Isı ")+Math.abs(heat)/3+"%";
        int cost=filterCost(c.gas(),kit.sealed());
        if(c.gas()!=0)s+=" "+(cost>0&&kit.left()>=cost?"§a"+gas(c.gas())+" "+kit.left():"§c"+gas(c.gas())+"!");
        if(gas>0)s+=" §cZehir "+gas+"%";
        if(c.radiation()>0||dust>0)s+=kit.gravity()==2&&dust==0?" §aYalıtım":" §6Işınım "+c.radiation()+" · Toz "+dust+"%";
        return s+(extra>0?" §c−"+(extra+1)+" sn":"");
    }
    static void snapshot(ServerPlayer p,CompoundTag v){
        var w=p.serverLevel();
        int i=index(w.dimension());
        var kit=FieldGear.read(p);
        var t=Expedition.state(p);
        boolean shield=i!=0&&Auxiliary.protectedAt(w,p.position());
        var c=sample(p,i,shield);
        v.putInt("site",i);v.putInt("gravity",(int)Math.round(p.getAttributeValue(Attributes.GRAVITY)*1250));
        v.putInt("thermal",t.getInt("surfaceHeat")/3);v.putInt("toxin",t.getInt("surfaceToxin"));
        v.putInt("dust",t.getInt("surfaceFallout"));v.putInt("gas",c.gas());v.putInt("flux",c.radiation());
        v.putInt("left",kit.left());v.putBoolean("sealed",kit.sealed());v.putBoolean("liner",kit.climate());
        v.putInt("anchor",kit.gravity());v.putBoolean("shield",shield);
        if(kit.meter()){
            var cap=p.getCapability(Capabilities.RADIATION_ENTITY);
            var rad=IRadiationManager.INSTANCE;
            if(cap!=null&&rad.isRadiationEnabled()){
                v.putDouble("dose",cap.getRadiation());
                v.putDouble("ambient",rad.getRadiationLevel(p));
            }
        }
    }
}
