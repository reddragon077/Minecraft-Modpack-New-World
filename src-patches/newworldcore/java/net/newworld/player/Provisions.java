package net.newworld.player;

import java.util.Arrays;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import static net.newworld.player.ProvisionRules.*;

/** Personal stores are separate from air and the ship's shared research. */
@EventBusSubscriber(modid="newworldcore")
public final class Provisions {
    private Provisions(){}
    // Attribute keys are scoped to each attribute. Our modifiers never overwrite potions or gear.
    private static final ResourceLocation DIET=ResourceLocation.parse("newworldcore:field_nutrition");
    private static void adjust(AttributeInstance a,int percent){
        if(a==null)return;
        var current=a.getModifier(DIET);
        if(percent==0){
            if(current!=null)a.removeModifier(DIET);
        }else if(current==null||current.amount()!=percent/100.0){
            a.addOrUpdateTransientModifier(new AttributeModifier(DIET,percent/100.0,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }
    private static void modifiers(ServerPlayer p,int[] diet){
        adjust(p.getAttribute(Attributes.MOVEMENT_SPEED),diet==null?0:change(CARBS,diet));
        adjust(p.getAttribute(Attributes.BLOCK_BREAK_SPEED),diet==null?0:change(PROTEIN,diet));
        adjust(p.getAttribute(Attributes.ATTACK_SPEED),diet==null?0:change(FAT,diet));
    }
    private static boolean crew(ServerPlayer p){
        return p.isAlive()&&"crew".equals(Expedition.state(p).getString("mode"));
    }
    private static boolean field(ServerPlayer p){
        return !p.isCreative()&&!p.isSpectator()&&crew(p)&&!Expedition.aboard(p);
    }
    private static void refresh(PlayerEvent e){
        if(e.getEntity() instanceof ServerPlayer p)modifiers(p,field(p)?levels(Expedition.state(p)):null);
    }
    @SubscribeEvent public static void moved(PlayerEvent.PlayerChangedDimensionEvent e){refresh(e);}
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){refresh(e);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){refresh(e);}
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void mode(PlayerEvent.PlayerChangeGameModeEvent e){
        if(e.getEntity() instanceof ServerPlayer p)
            modifiers(p,e.getNewGameMode().isSurvival()&&crew(p)&&!Expedition.aboard(p)?levels(Expedition.state(p)):null);
    }
    @SubscribeEvent(priority=EventPriority.LOW)
    public static void healing(LivingHealEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0&&field(p)){
            int percent=change(VITAMINS,levels(Expedition.state(p)));
            if(percent!=0)e.setAmount(e.getAmount()*(100+percent)/100f);
        }
    }
    static int water(CompoundTag t){return t.contains("water102")?Math.clamp(t.getInt("water102"),0,100):100;}
    static int[] levels(CompoundTag t){
        int[] v=t.getIntArray("diet102").clone();
        if(v.length!=SIZE){v=new int[SIZE];Arrays.fill(v,50);}
        for(int i=0;i<SIZE;i++)v[i]=Math.clamp(v[i],0,100);
        return v;
    }
    static int tick(ServerPlayer p,CompoundTag t,boolean home){
        if(home){modifiers(p,null);Canteen.issue(p);}
        if(home||p.isCreative())return 0;
        int site=Atmosphere.index(p.serverLevel().dimension());
        boolean shield=site!=0&&Auxiliary.protectedAt(p.serverLevel(),p.position());
        int[] diet=levels(t);
        int seconds=t.getInt("mealSeconds")+1;
        if(seconds>=DECAY_SECONDS){
            for(int i=0;i<SIZE;i++)diet[i]=Math.max(0,diet[i]-1);
            t.putIntArray("diet102",diet);
            seconds=0;
        }
        t.putInt("mealSeconds",seconds);
        modifiers(p,diet);
        int rate=waterRate(site,shield,site==1&&FieldGear.read(p).climate(),p.isSprinting(),diet);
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
    // Aboard, crew can prepare for the next outing. In the field only deficiencies
    // bypass full hunger. Normal use handles interruptions, food cost and empty bowls.
    static void startSupplement(PlayerInteractEvent.RightClickItem e,int[] diet,boolean home){
        var p=e.getEntity();
        if(!p.isShiftKeyDown()||p.isCreative()||p.isSpectator()||!p.isAlive()||p.isUsingItem()||p.canEat(false))return;
        var s=e.getItemStack();
        var id=BuiltInRegistries.ITEM.getKey(s.getItem());
        if(!supplement(id.getNamespace().equals("minecraft")?id.getPath():id.toString(),diet,home)
                ||s.getFoodProperties(p)==null||p.getCooldowns().isOnCooldown(s.getItem()))return;
        p.startUsingItem(e.getHand());
        if(p.isUsingItem()){
            e.setCancellationResult(InteractionResult.CONSUME);
            e.setCanceled(true);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOW)
    public static void supplementUse(PlayerInteractEvent.RightClickItem e){
        if(e.getEntity() instanceof ServerPlayer p&&p.isShiftKeyDown()&&crew(p))
            startSupplement(e,levels(Expedition.state(p)),Expedition.aboard(p));
    }
    private static String foodKey(ItemStack s,String id){
        if(ProvisionRules.galley(id)!=null)return id;
        if(id.startsWith("minecraft:")&&!id.matches("minecraft:(.*berries|melon_slice|beetroot|cod|salmon|beef|chicken|mutton|rabbit|porkchop)"))return id;
        return s.getTags().map(k->k.location().toString()).map(k->switch(k){
            case "c:foods/fruit","c:foods/fruits","c:foods/berries" -> "fruit";
            case "c:foods/vegetable","c:foods/vegetables" -> "vegetable";
            case "c:foods/cooked_meat","c:foods/raw_meat","c:foods/raw_fish","c:foods/cooked_fish" -> "meat";
            case "c:foods/bread","c:foods/breads" -> "grain";
            default -> "";
        }).filter(k->!k.isEmpty()).findFirst().orElse(id);
    }
    static int[] portion(ServerPlayer p,ItemStack s,int nutrition){
        var t=Expedition.state(p);
        String id=BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        int[] points=meal(foodKey(s,id),nutrition);
        for(int i=0;i<SIZE;i++)points[i]=benefit(points[i],previous(t,id));
        return points;
    }
    private static int previous(CompoundTag t,String id){
        int repeats=0;
        for(int i=0;i<8;i++)if(id.equals(t.getString("meal"+i)))repeats++;
        return repeats;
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
            int[] points=portion(p,s,food.nutrition()),v=levels(t);
            int repeats=previous(t,id);
            for(int i=0;i<SIZE;i++)v[i]=Math.min(100,v[i]+points[i]);
            if(id.equals("newworldcore:vitamin_mix"))t.putInt("water102",Math.min(100,water(t)+10));
            t.putIntArray("diet102",v);
            modifiers(p,Expedition.aboard(p)?null:v);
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
        v.putInt("mealSeconds",t.getInt("mealSeconds"));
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
