package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import static net.newworld.player.DeckBlocks.*;

/** Each DWM interior is its own ServerLevel. Keep even unloaded and ripe beds reserved. */
final class Hydroponics extends SavedData {
    static final int LIMIT=4;
    record Crop(String seed,String produce,int minutes,int fe,String study){
        Item input(){return BuiltInRegistries.ITEM.get(ResourceLocation.parse(seed));}
        Item output(){return BuiltInRegistries.ITEM.get(ResourceLocation.parse(produce));}
        int interval(){return minutes*600;}
    }
    static final List<Crop> CROPS=List.of(
        new Crop("wheat_seeds","wheat",2,400,""),
        new Crop("carrot","carrot",3,600,""),
        new Crop("potato","potato",3,600,""),
        new Crop("beetroot_seeds","beetroot",4,800,""),
        new Crop("farmersdelight:cabbage_seeds","farmersdelight:cabbage",4,800,""),
        new Crop("farmersdelight:onion","farmersdelight:onion",4,800,""),
        new Crop("brown_mushroom","brown_mushroom",5,1200,"patterns"),
        new Crop("red_mushroom","red_mushroom",5,1200,"patterns"),
        new Crop("farmersdelight:tomato_seeds","farmersdelight:tomato",6,1500,"patterns"),
        new Crop("farmersdelight:rice","farmersdelight:rice",6,1500,"patterns"),
        new Crop("corn_delight:corn_seeds","corn_delight:corn",6,1500,"patterns"),
        new Crop("sunflower","sunflower",8,2000,"automation"),
        new Crop("newworldcore:soy_bean","newworldcore:soy_bean",8,2000,"automation"));
    record Plant(Crop crop,long due){}
    private final Map<BlockPos,Plant> beds=new LinkedHashMap<>();
    static Hydroponics get(ServerLevel w){
        return w.getDataStorage().computeIfAbsent(new Factory<>(Hydroponics::new,(root,reg)->{
            var data=new Hydroponics();
            for(Tag entry:root.getList("beds",Tag.TAG_COMPOUND)){
                var tag=(CompoundTag)entry;
                for(var crop:CROPS)if(crop.seed.equals(tag.getString("seed"))){
                    data.beds.put(BlockPos.of(tag.getLong("pos")),new Plant(crop,tag.getLong("due")));
                    break;
                }
            }
            return data;
        }),"newworld_hydroponics");
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider reg){
        var list=new ListTag();
        beds.forEach((at,plant)->{
            var t=new CompoundTag();
            t.putLong("pos",at.asLong()); t.putString("seed",plant.crop.seed); t.putLong("due",plant.due);
            list.add(t);
        });
        root.put("beds",list);
        return root;
    }
    void release(BlockPos pos){if(beds.remove(pos)!=null)setDirty();}
    void clean(ServerLevel w){
        if(beds.keySet().removeIf(pos->w.hasChunkAt(pos)&&(!is(w,pos,"grow_bed")||
                w.getBlockState(pos).getValue(GROWTH)==0)))setDirty();
    }
    void reserve(ServerLevel w,BlockPos at,Crop crop,int stage){
        long due=stage==3?0:w.getGameTime()+crop.interval();
        beds.put(at.immutable(),new Plant(crop,due));setDirty();
        if(stage!=3)w.scheduleTick(at,w.getBlockState(at).getBlock(),crop.interval());
    }
    // Existing .104 crops are wheat. Extra legacy beds wait for a free circuit.
    static boolean adopt(ServerLevel w,BlockPos pos,int stage){
        var data=get(w);
        if(data.beds.containsKey(pos))return true;
        data.clean(w);
        if(data.beds.size()>=LIMIT)return false;
        data.reserve(w,pos,CROPS.getFirst(),stage);
        return true;
    }
    static void advance(ServerLevel w,BlockPos at,BlockState state){
        int stage=state.getValue(GROWTH);
        if(stage==0||stage==3)return;
        var data=get(w);
        var plant=data.beds.get(at);
        if(plant==null){
            if(!adopt(w,at,stage))w.scheduleTick(at,state.getBlock(),200);
            return;
        }
        // An older planting can still have a tick scheduled at this coordinate.
        long remaining=plant.due-w.getGameTime();
        if(remaining>0){w.scheduleTick(at,state.getBlock(),(int)Math.min(remaining,plant.crop.interval()));return;}
        if(!ready(w,at)||!DeckLife.pay(w,plant.crop.fe/2)){
            w.scheduleTick(at,state.getBlock(),100);return;
        }
        if(w.setBlockAndUpdate(at,state.setValue(GROWTH,stage+1)))data.reserve(w,at,plant.crop,stage+1);
    }
    Plant plant(BlockPos at){return beds.get(at);}
    boolean full(){return beds.size()>=LIMIT;}
    static boolean water(ItemStack stack){
        var potion=stack.get(DataComponents.POTION_CONTENTS);
        return stack.is(Items.POTION)&&potion!=null&&potion.is(Potions.WATER);
    }
    static String panel(ServerPlayer p,BlockPos at,int choice,CompoundTag v,boolean run){
        var w=p.serverLevel();
        var data=get(w);
        data.clean(w);
        boolean present=is(w,at,"grow_bed"),lit=present&&ready(w,at);
        int n=present?w.getBlockState(at).getValue(GROWTH):0;
        if(n>0)adopt(w,at,n);
        var plant=data.beds.get(at);
        var crop=plant==null?CROPS.get(choice):plant.crop;
        v.putInt("active",data.beds.size());v.putInt("stage",n);v.putInt("crop",CROPS.indexOf(crop));
        v.putBoolean("lit",lit);
        if(!present)return "Lambanın iki blok altına tepsi koy.";
        if(n>0){
            if(plant==null)return "Eski ekim için önce dolu bir tepsiyi hasat et.";
            if(n==3){
                var automatic=ShipPorts.existing(w,at);
                if(automatic!=null&&automatic.enabled&&automatic.planted)return "Otomatik hasat • G/Ç bölümünde ürün ve iade alanı aç.";
                v.putBoolean("can",true);
                if(!run)return "Bir ürün ve bir ekimlik hazır.";
                if(!w.setBlockAndUpdate(at,w.getBlockState(at).setValue(GROWTH,0)))return "Hasat başarısız.";
                data.release(at);
                var port=ShipPorts.existing(w,at);
                if(port!=null){port.planted=false;port.changed();}
                DeckLife.give(p,new ItemStack(crop.output()));DeckLife.give(p,new ItemStack(crop.input()));
                Preflight.action(p,"galley_crop");
                return "Hasat ve ekimlik çantana aktarıldı.";
            }
            long left=Math.max(0,plant.due-w.getGameTime());
            v.putLong("left",(left+(n==1?crop.interval():0)+19)/20);
            if(!lit)return "Işık bekleniyor. Tepsi ile lamba arasında bir blok boşluk bırak.";
            return left>0?"Büyüyor. Her aşamanın sonunda gemiden enerji çekilir.":"Enerji veya sonraki büyüme kontrolü bekleniyor.";
        }
        var inv=p.getInventory();
        var seed=inv.items.stream().filter(s->s.is(crop.input())).findFirst().orElse(ItemStack.EMPTY);
        var bottle=inv.items.stream().filter(Hydroponics::water).findFirst().orElse(ItemStack.EMPTY);
        var meal=inv.items.stream().filter(s->s.is(Items.BONE_MEAL)).findFirst().orElse(ItemStack.EMPTY);
        v.putBoolean("seed",!seed.isEmpty());v.putBoolean("water",!bottle.isEmpty());v.putBoolean("bone",!meal.isEmpty());
        if(data.beds.size()>=LIMIT)return "Dört tepsi dolu. Yeni ekim için önce hasat yap.";
        if(!lit)return "Tepsinin iki blok üstüne lamba tak. Arayı boş bırak.";
        if(!crop.study.isEmpty()&&!ChapterOne.done(p,crop.study)&&!demo(p))
            return "Gerekli araştırma • "+(crop.study.equals("patterns")?"Örüntü":"Otomasyon");
        if(crop.input()==Items.AIR||crop.output()==Items.AIR)return "Ürün kayıtlı değil.";
        if(seed.isEmpty()||bottle.isEmpty()||meal.isEmpty())return "Ekimlik, su şişesi ve kemik tozu gerekli.";
        v.putBoolean("can",true);
        if(!run)return "Ekim için hazır. Boş şişe çantana döner.";
        if(!w.setBlockAndUpdate(at,w.getBlockState(at).setValue(GROWTH,1)))return "Ekim başarısız.";
        data.reserve(w,at,crop,1);
        var port=ShipPorts.existing(w,at);
        if(port!=null){port.planted=false;port.changed();}
        seed.shrink(1);bottle.shrink(1);meal.shrink(1);
        DeckLife.give(p,new ItemStack(Items.GLASS_BOTTLE));
        return "Ekim tamamlandı.";
    }
}
