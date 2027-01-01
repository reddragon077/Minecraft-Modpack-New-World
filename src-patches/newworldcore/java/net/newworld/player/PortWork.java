package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.Blocks;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import net.newworld.player.ShipPorts.Port;
import static net.newworld.player.ShipPorts.*;

/** The draft is private until space, live recipe, research and power all agree. */
final class PortWork {
    private PortWork(){}
    private static final Map<String,Galley.Entry> RECIPES=new LinkedHashMap<>();
    static {for(var e:Galley.BOOK)RECIPES.put(e.key().toString(),e);}
    static Galley.Entry selected(Port port){return RECIPES.get(port.recipe);}
    static Recipe<?> recipe(ServerLevel w,Galley.Entry e){
        return e.own()!=null?null:w.getRecipeManager().byKey(e.key()).map(RecipeHolder::value).orElse(null);
    }
    static boolean accepts(ServerLevel w,Port port,ItemStack s){
        if(port.hob()){
            var entry=selected(port);
            if(entry==null)return false;
            var bill=Galley.bill(entry,recipe(w,entry),w.registryAccess());
            return bill!=null&&bill.needs().stream().anyMatch(i->i.test(s));
        }
        if(port.farm())return s.is(Items.BONE_MEAL)||Hydroponics.water(s)
                ||Hydroponics.CROPS.stream().anyMatch(c->s.is(c.input()));
        if(w.getBlockEntity(port.at) instanceof MatrixStation.Display d){
            if(!s.getComponentsPatch().isEmpty())return false;
            for(var b:d.bank().bays)for(int i=1;i<=8;i++)if(b.block(i)!=Blocks.AIR&&s.is(b.block(i).asItem()))return true;
            return false;
        }
        return switch(port.block){
            case "newworldcore:galley_sink" -> s.is(Items.GLASS_BOTTLE)||s.is(Items.WATER_BUCKET)
                ||Canteen.left(s)>=0&&Canteen.left(s)<ProvisionRules.MAX_SIPS;
            case "newworldcore:med_chair" -> s.is(Items.HONEY_BOTTLE);
            case "newworldcore:rinse_column" -> s.is(Items.WATER_BUCKET);
            case "newworldcore:system_gravity","newworldcore:system_shield" -> s.is(MachineParts.item("warp_efficiency_coil"));
            case "newworldcore:system_mining","newworldcore:mining_terminal" -> upgrade(s,false);
            case "newworldcore:system_radar","newworldcore:structure_radar" -> upgrade(s,true);
            default -> false;
        };
    }
    static boolean upgrade(ItemStack s,boolean radar){
        for(int i=0;i<5;i++)if(s.is(MachineParts.item(MachineParts.part(radar,i))))return true;
        return false;
    }

    static final class Draft {
        final Port port;
        final List<ItemStack> stacks;
        Draft(Port p){port=p;stacks=p.items.getItems().stream().map(ItemStack::copy).collect(java.util.stream.Collectors.toCollection(ArrayList::new));}
        List<ItemStack> inputs(){return stacks.subList(0,INPUT);}
        boolean put(ItemStack s,boolean secondary){
            int left=s.getCount(),start=secondary?RESULT:INPUT,end=secondary?SIZE:RESULT;
            for(int pass=0;pass<2&&left>0;pass++)for(int i=start;i<end&&left>0;i++){
                var old=stacks.get(i);
                if(pass==0?!ItemStack.isSameItemSameComponents(s,old):!old.isEmpty())continue;
                int count=Math.min(left,Math.min(64,s.getMaxStackSize())-old.getCount());
                if(count<=0)continue;
                stacks.set(i,s.copyWithCount(old.getCount()+count));left-=count;
            }
            return left==0;
        }
        boolean take(Item item){
            for(var stack:inputs())if(stack.is(item)){stack.shrink(1);return true;}
            return false;
        }
        boolean commit(){
            for(int i=0;i<SIZE;i++)port.items.getItems().set(i,stacks.get(i));
            port.items.setChanged();return true;
        }
        boolean pay(ServerLevel w,long cost){
            if(!DeckLife.pay(w,cost))return waitFor(port,"FE bekleniyor");
            return commit();
        }
    }
    static boolean waitFor(Port port,String error){port.status=error;return false;}
    static boolean run(ServerLevel w,ServerPlayer owner,Port port) throws Exception {
        if(!port.accessible(owner))return waitFor(port,LifeDeck.LOCKED);
        port.status="Malzeme bekleniyor";
        if(port.station)return laboratory(w,owner,port);
        if(port.hob())return cook(w,owner,port);
        if(port.farm())return farm(w,owner,port);
        if(!port.block.equals("newworldcore:galley_sink"))return false;
        var d=new Draft(port);
        for(var can:d.inputs())if(Canteen.left(can)>=0&&Canteen.left(can)<ProvisionRules.MAX_SIPS){
            var full=can.copyWithCount(1);
            if(!"crew".equals(Expedition.state(owner).getString("mode")))return waitFor(port,"Mürettebat kaydı gerekli");
            Canteen.set(full,ProvisionRules.MAX_SIPS);
            if(!d.put(full,false))return waitFor(port,"Çıkış dolu");
            can.shrink(1);return d.commit();
        }
        if(!d.take(Items.WATER_BUCKET)||!d.take(Items.GLASS_BOTTLE))return false;
        if(!d.put(PotionContents.createItemStack(Items.POTION,Potions.WATER),false)||!d.put(new ItemStack(Items.BUCKET),true))
            return waitFor(port,"Ürün veya iade dolu");
        return d.pay(w,DeckLife.WATER_FE);
    }
    private static boolean cook(ServerLevel w,ServerPlayer owner,Port port){
        if(!DeckBlocks.demo(owner)&&!ChapterOne.done(owner,"grid"))return waitFor(port,"Otomasyon için Güç araştırması gerekli");
        var e=selected(port);
        if(e==null)return waitFor(port,"Yeniden tarif seç");
        var r=recipe(w,e);
        var bill=Galley.bill(e,r,w.registryAccess());
        if(bill==null)return waitFor(port,"Tarif geçersiz");
        if(e.own()!=null&&!e.own().unlocked(owner))return waitFor(port,"Araştırma • "+e.own().gate());
        var d=new Draft(port);
        var slots=Galley.allocate(bill.needs(),d.inputs());
        List<ItemStack> picked=new ArrayList<>();
        for(int i:slots){
            if(i<0)return false;
            picked.add(d.stacks.get(i).copyWithCount(1));
        }
        var prep=Galley.prepareBill(w,r,bill,picked,e);
        if(prep==null)return waitFor(port,"Malzemeler uyuşmuyor");
        for(var stack:prep.returns())if(!stack.isEmpty()&&!d.put(stack,true))return waitFor(port,"İade dolu");
        for(int i=0;i<slots.length;i++){
            var stack=d.stacks.get(slots[i]);
            if(i==bill.inputs()&&r instanceof CuttingBoardRecipe)continue;
            stack.shrink(1);
        }
        if(r instanceof CuttingBoardRecipe cut){
            // Reserve the worst case before rolling. Never discard a secondary drop or fish for a reroll.
            var space=new Draft(port);
            for(int i=INPUT;i<SIZE;i++)space.stacks.set(i,d.stacks.get(i).copy());
            for(var roll:cut.getRollableResults())if(!space.put(roll.stack(),false))return waitFor(port,"Çıkış dolu");
            if(space.stacks.subList(RESULT,SIZE).stream().noneMatch(ItemStack::isEmpty))
                return waitFor(port,"Bıçak iadesi dolu");
            if(!DeckLife.pay(w,bill.cost()))return waitFor(port,"FE bekleniyor");
            for(var stack:cut.rollResults(w.random,0,prep.wrapper()))d.put(stack,false);
            var blade=d.stacks.get(slots[bill.inputs()]).copyWithCount(1);
            d.stacks.get(slots[bill.inputs()]).shrink(1);
            blade.hurtAndBreak(1,w,null,item->{});
            if(!blade.isEmpty())d.put(blade,true);
            return d.commit();
        }
        if(!d.put(prep.output(),false))return waitFor(port,"Çıkış dolu");
        return d.pay(w,bill.cost());
    }
    private static boolean farm(ServerLevel w,ServerPlayer owner,Port port){
        var at=port.at;
        var state=w.getBlockState(at);
        var data=Hydroponics.get(w);
        int stage=state.getValue(DeckBlocks.GROWTH);
        if(stage!=0){
            if(!port.planted)return waitFor(port,"Elle ekildi • panelden hasat et");
            if(stage<3)return waitFor(port,DeckBlocks.ready(w,at)?"Büyüyor":"Işık bekleniyor");
            var plant=data.plant(at);
            if(plant==null)return waitFor(port,"Ekim kaydı bekleniyor");
            var d=new Draft(port);
            if(!d.put(new ItemStack(plant.crop().output()),false)||!d.put(new ItemStack(plant.crop().input()),true))
                return waitFor(port,"Hasat veya iade dolu");
            if(!w.setBlockAndUpdate(at,state.setValue(DeckBlocks.GROWTH,0)))return false;
            data.release(at);port.planted=false;return d.commit();
        }
        if(!DeckBlocks.ready(w,at))return waitFor(port,"Üstte ışık gerekli");
        data.clean(w);
        if(data.full())return waitFor(port,"Dört tepsi etkin");
        var d=new Draft(port);
        for(var crop:Hydroponics.CROPS){
            if(crop.input()==Items.AIR||crop.output()==Items.AIR||!d.take(crop.input()))continue;
            if(!crop.study().isEmpty()&&!ChapterOne.done(owner,crop.study()))return waitFor(port,"Araştırma bekleniyor");
            var water=d.inputs().stream().filter(Hydroponics::water).findFirst().orElse(ItemStack.EMPTY);
            if(water.isEmpty()||!d.take(Items.BONE_MEAL))return false;
            water.shrink(1);
            if(!d.put(new ItemStack(Items.GLASS_BOTTLE),true))return waitFor(port,"İade dolu");
            if(!w.setBlockAndUpdate(at,state.setValue(DeckBlocks.GROWTH,1)))return false;
            data.reserve(w,at,crop,1);port.planted=true;return d.commit();
        }
        return false;
    }
    private static boolean laboratory(ServerLevel w,ServerPlayer p,Port port)throws Exception{
        var tray=port.items;
        if(port.block.equals(ARCH)||tray.input().isEmpty())return false;
        if(!tray.output().isEmpty())return waitFor(port,"Ürünü al");
        if(p.serverLevel()!=w||!Expedition.aboard(p))return waitFor(port,"Gemi sahibi bekleniyor");
        int kind=LabAssembly.identify(w,port.at,port.at);
        String id=StationMenu.key(tray.input());
        if(!StationMenu.accepts(kind<0?StationMenu.LAB:kind,tray.input()))return waitFor(port,"Başlığı kontrol et");
        if(id.startsWith(ExpeditionKit.TOOL)){
            if(tray.card().isEmpty())return waitFor(port,"Kart gerekli");
        }else if((!WarpFeed.accepts(id)&&!id.equals("minecraft:redstone_block"))||id.equals("kubejs:phase_crystal")){
            int index=Research.indexOfInput(id);
            if(index<0||!ChapterOne.done(p,Research.ALL.get(index).node()))return waitFor(port,"Önce elle araştır");
        }
        int before=tray.input().getCount();
        String msg=ChapterOne.run(p,port.at,tray);
        if(tray.input().getCount()>=before)return waitFor(port,msg);
        tray.setChanged();return true;
    }
}
