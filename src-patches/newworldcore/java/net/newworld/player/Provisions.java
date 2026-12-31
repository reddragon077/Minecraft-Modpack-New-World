package net.newworld.player;

import java.util.Arrays;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import static net.newworld.player.ProvisionRules.*;

/** Personal stores are separate from air and the ship's shared research. */
@EventBusSubscriber(modid="newworldcore")
public final class Provisions {
    private Provisions(){}
    static int water(CompoundTag t){return t.contains("water102")?Math.clamp(t.getInt("water102"),0,100):100;}
    static int[] levels(CompoundTag t){
        int[] v=t.getIntArray("diet102").clone();
        if(v.length!=SIZE){v=new int[SIZE];Arrays.fill(v,50);}
        for(int i=0;i<SIZE;i++)v[i]=Math.clamp(v[i],0,100);
        return v;
    }
    static int tick(ServerPlayer p,CompoundTag t,boolean home){
        if(home)Canteen.issue(p);
        if(home||p.isCreative())return 0;
        int site=Atmosphere.index(p.serverLevel().dimension());
        boolean shield=site!=0&&Auxiliary.protectedAt(p.serverLevel(),p.position());
        int[] diet=levels(t);
        int seconds=t.getInt("mealSeconds")+1;
        if(seconds>=45){
            for(int i=0;i<SIZE;i++)diet[i]=Math.max(0,diet[i]-1);
            t.putIntArray("diet102",diet);
            seconds=0;
        }
        t.putInt("mealSeconds",seconds);
        int rate=waterRate(site,shield,site==1&&FieldGear.read(p).climate(),p.isSprinting(),diet[least(diet)]>=60);
        int due=t.getInt("waterUnits")+rate;
        t.putInt("waterUnits",due%600);
        int old=water(t),now=Math.max(0,old-due/600);
        if(now!=old){
            t.putInt("water102",now);
            if(now==35||now==15||now==0)p.sendSystemMessage(Component.translatable("nano.newworldcore.warn"+now));
        }
        // Dry suit cooling draws on the existing recall clock. No direct health or hunger damage.
        return now==0?1:0;
    }
    private static String foodKey(ItemStack s,String id){
        if(id.startsWith("minecraft:")&&!id.matches("minecraft:(.*berries|melon_slice|beetroot|cod|salmon|beef|chicken|mutton|rabbit|porkchop)"))return id;
        return s.getTags().map(k->k.location().toString()).map(k->switch(k){
            case "c:foods/fruit","c:foods/fruits","c:foods/berries" -> "fruit";
            case "c:foods/vegetable","c:foods/vegetables" -> "vegetable";
            case "c:foods/cooked_meat","c:foods/raw_meat","c:foods/raw_fish","c:foods/cooked_fish" -> "meat";
            case "c:foods/bread","c:foods/breads" -> "grain";
            default -> "";
        }).filter(k->!k.isEmpty()).findFirst().orElse(id);
    }
    @SubscribeEvent public static void consumed(LivingEntityUseItemEvent.Finish e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||p.isCreative()||!p.isAlive())return;
        var t=Expedition.state(p);
        if(!"crew".equals(t.getString("mode")))return;
        var s=e.getItem();
        if(s.is(Items.POTION)&&s.getOrDefault(DataComponents.POTION_CONTENTS,PotionContents.EMPTY).is(Potions.WATER)){
            t.putInt("water102",drink(water(t)));
        }else{
            var food=s.getFoodProperties(p);
            if(food==null||food.nutrition()<1)return;
            String id=BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
            int[] points=meal(foodKey(s,id),food.nutrition()),v=levels(t);
            int repeats=0;
            for(int i=0;i<8;i++)if(id.equals(t.getString("meal"+i)))repeats++;
            for(int i=0;i<SIZE;i++)v[i]=Math.min(100,v[i]+benefit(points[i],repeats));
            t.putIntArray("diet102",v);
            int index=t.getInt("mealIndex")&7;
            t.putString("meal"+index,id);
            t.putInt("mealIndex",(index+1)&7);
            t.putInt("lastMeal",strength(repeats)*10);
        }
        BridgeFeed.environment(p);
    }
    static void snapshot(ServerPlayer p,CompoundTag v){
        var t=Expedition.state(p);
        if(!"crew".equals(t.getString("mode")))return;
        boolean home=Expedition.aboard(p);
        v.putBoolean("home",home);
        v.putString("level",p.level().dimension().location().toString());
        v.putInt("air",t.getInt("air"));
        v.putInt("water",water(t));
        v.putInt("sips",Canteen.left(Canteen.active(p)));
        v.putIntArray("diet",levels(t));
        v.putInt("meal",t.getInt("lastMeal"));
        v.putInt("charge",ExpeditionKit.percent(p));
        if(!home){
            var ship=Expedition.owner(p);
            if(ship!=null&&ship.getExteriorWorld()==p.serverLevel()){
                var pos=ship.getCurrentExteriorPosition();
                if(pos!=null)v.putLong("door",pos.asLong());
            }
        }
    }
}
