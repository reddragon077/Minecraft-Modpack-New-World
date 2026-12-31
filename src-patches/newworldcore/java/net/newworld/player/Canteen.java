package net.newworld.player;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import static net.newworld.player.ProvisionRules.*;

/** The water belongs to this item. Crafting a spare yields a dry bottle. */
final class Canteen extends Item {
    static final ResourceLocation ID=ResourceLocation.parse("newworldcore:field_canteen");
    Canteen(){super(new Properties().stacksTo(1));}
    static Item item(){return BuiltInRegistries.ITEM.get(ID);}
    static int left(ItemStack s){
        return s.is(item())?Math.clamp(s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getInt("sips"),0,MAX_SIPS):-1;
    }
    private static void set(ItemStack s,int count){
        CustomData.update(DataComponents.CUSTOM_DATA,s,n->n.putInt("sips",count));
    }
    static ItemStack active(ServerPlayer p){
        var inv=CuriosApi.getCuriosInventory(p).orElse(null);
        if(inv!=null){
            var worn=FieldGear.slot(inv,"nw_water");
            if(worn.is(item()))return worn;
        }
        for(var hand:InteractionHand.values())if(p.getItemInHand(hand).is(item()))return p.getItemInHand(hand);
        return ItemStack.EMPTY;
    }
    static void issue(ServerPlayer p){
        var t=Expedition.state(p);
        if(t.getBoolean("canteen102"))return;
        var stack=new ItemStack(item());
        set(stack,MAX_SIPS);
        var inv=CuriosApi.getCuriosInventory(p).orElse(null);
        var slot=inv==null?null:inv.getStacksHandler("nw_water").orElse(null);
        if(slot!=null && slot.getStacks().getSlots()>0)stack=slot.getStacks().insertItem(0,stack,false);
        if(!stack.isEmpty()&&!p.getInventory().add(stack))return;
        t.putBoolean("canteen102",true);
        p.sendSystemMessage(Component.translatable("nano.newworldcore.issue"));
    }
    static String change(ServerPlayer p,ItemStack s,boolean fill){
        var t=Expedition.state(p);
        if(!"crew".equals(t.getString("mode"))||!p.isAlive()||p.isSpectator())return "crew";
        int count=left(s);
        if(count<0)return "missing";
        if(fill){
            if(!Expedition.aboard(p))return "aboard";
            if(count==MAX_SIPS)return "full";
            set(s,MAX_SIPS);
        }else{
            if(count==0)return "empty";
            int water=Provisions.water(t);
            if(water>=100)return "hydrated";
            if(p.getCooldowns().isOnCooldown(item()))return "";
            set(s,count-1);
            t.putInt("water102",drink(water));
            p.getCooldowns().addCooldown(item(),12);
            p.playNotifySound(net.minecraft.sounds.SoundEvents.GENERIC_DRINK,net.minecraft.sounds.SoundSource.PLAYERS,.55f,1f);
        }
        BridgeFeed.environment(p);
        return fill?"filled":"drank";
    }
    static void use(ServerPlayer p,ItemStack s,boolean fill){
        String result=change(p,s,fill);
        if(!result.isEmpty())p.displayClientMessage(Component.translatable("nano.newworldcore."+result),true);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level world,Player player,InteractionHand hand){
        var stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer p)use(p,stack,p.isShiftKeyDown());
        return InteractionResultHolder.sidedSuccess(stack,world.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s,TooltipContext c,List<Component> lines,TooltipFlag f){
        lines.add(Component.translatable("nano.newworldcore.sips",left(s)).withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable(getDescriptionId()+".hint").withStyle(ChatFormatting.GRAY));
    }
    @Override public boolean isBarVisible(ItemStack s){return left(s)<MAX_SIPS;}
    @Override public int getBarWidth(ItemStack s){return Math.round(left(s)*13f/MAX_SIPS);}
    @Override public int getBarColor(ItemStack s){return 0x45cfff;}
}
