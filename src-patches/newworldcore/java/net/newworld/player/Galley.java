package net.newworld.player;

import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.*;

/** A menu only pins recipe identities. Rebuild the bill from live ingredients on each server action. */
final class Galley {
    record Entry(int tab, ResourceLocation key,GalleyFood own){}
    static final int SELECT=10,PREPARE=1000;
    static final List<Entry> BOOK=book();
    private static void section(List<Entry> list,int tab,String namespace,String names){
        for(String name:names.split(" "))list.add(new Entry(tab,ResourceLocation.fromNamespaceAndPath(namespace,name),null));
    }
    private static List<Entry> book(){
        List<Entry> list=new ArrayList<>();
        for(var dish:GalleyFood.ALL)list.add(new Entry(0,dish.id,dish));
        section(list,1,"minecraft","cooked_beef cooked_chicken cooked_salmon cooked_cod baked_potato cooked_mutton cooked_porkchop cooked_rabbit dried_kelp_from_smelting");
        section(list,1,"farmersdelight","fried_egg beef_patty cooked_bacon cooked_chicken_cuts cooked_cod_slice cooked_mutton_chops cooked_salmon_slice smoked_ham bread_from_smelting");
        section(list,1,"corn_delight","grilled_corn cornbread tortilla popcorn");
        section(list,2,"farmersdelight","cooking/beef_stew cooking/chicken_soup cooking/vegetable_soup cooking/mushroom_stew cooking/beetroot_soup cooking/rabbit_stew cooking/fish_stew cooking/baked_cod_stew cooking/bone_broth cooking/onion_soup cooking/pumpkin_soup cooking/tomato_sauce cooking/cooked_rice cooking/fried_rice cooking/mushroom_rice cooking/noodle_soup cooking/pasta_with_meatballs cooking/pasta_with_mutton_chop cooking/vegetable_noodles cooking/squid_ink_pasta cooking/cabbage_rolls cooking/dumplings cooking/ratatouille cooking/stuffed_pumpkin_block cooking/glow_berry_custard cooking/hot_cocoa cooking/apple_cider cooking/dog_food");
        section(list,2,"corn_delight","cooking/corn_soup cooking/boiled_corn cooking/creamed_corn cooking/creamy_corn_drink cooking/corn_dog cooking/classic_corn_dog cooking/cornbread_stuffing cooking/stuffed_pumpkin_from_cornbread cooking/nachos_block cooking/caramel_popcorn");
        section(list,3,"minecraft","bread pumpkin_pie");
        section(list,3,"farmersdelight","chicken_sandwich egg_sandwich bacon_sandwich mixed_salad fruit_salad nether_salad hamburger mutton_wrap grilled_salmon bacon_and_eggs steak_and_potatoes stuffed_potato barbecue_stick roasted_mutton_chops salmon_roll cod_roll kelp_roll melon_juice milk_bottle wheat_dough_from_egg pie_crust apple_pie chocolate_pie sweet_berry_cheesecake honey_cookie sweet_berry_cookie melon_popsicle rice_roll_medley_block shepherds_pie_block honey_glazed_ham_block roast_chicken_block gleaming_salad_block");
        section(list,3,"corn_delight","taco tortilla_raw cornbread_batter corn_popsicle popcorn_box");
        section(list,4,"farmersdelight","cutting/beef cutting/chicken cutting/cod cutting/salmon cutting/mutton cutting/porkchop cutting/ham cutting/cooked_salmon cutting/cooked_cod cutting/cooked_mutton cutting/cooked_chicken cutting/smoked_ham cutting/cabbage cutting/pumpkin cutting/melon cutting/rice_panicle cutting/tag_dough cutting/kelp_roll cutting/apple_pie cutting/chocolate_pie cutting/sweet_berry_cheesecake cutting/pumpkin_pie cutting/cake cutting/wild_cabbages cutting/wild_tomatoes cutting/wild_onions cutting/wild_rice cutting/wild_carrots cutting/wild_beetroots cutting/wild_potatoes");
        section(list,4,"corn_delight","cutting/corn cutting/wild_corn cutting/tortilla_chip");
        return List.copyOf(list);
    }

    static String id(ItemStack stack){return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();}
    static ItemStack item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)).getDefaultInstance();}
    private static Recipe<?> recipe(ServerPlayer p,Entry entry){
        return p.server.getRecipeManager().byKey(entry.key).map(RecipeHolder::value).orElse(null);
    }
    static ItemStack result(ServerPlayer p,Entry entry,Recipe<?> recipe){
        if(entry.own!=null)return new ItemStack(entry.own.item());
        if(recipe==null)return ItemStack.EMPTY;
        return recipe.getResultItem(p.registryAccess()).copy();
    }
    static void catalogue(ServerPlayer p,CompoundTag v){
        var list=new ListTag();
        for(var entry:BOOK){
            var output=result(p,entry,entry.own!=null?null:recipe(p,entry));
            list.add(StringTag.valueOf(output.isEmpty()?"":id(output)));
        }
        v.put("book",list);
    }

    // Maximum bipartite matching over individual portions: e.g. a generic vegetable
    // must not take the only carrot needed by another slot. The inventory stays untouched.
    static int[] allocate(List<Ingredient> needs,List<ItemStack> inventory){
        List<Integer> units=new ArrayList<>();
        for(int i=0;i<inventory.size();i++)
            for(int j=0;j<Math.min(needs.size(),inventory.get(i).getCount());j++)units.add(i);
        int[] owner=new int[units.size()],slots=new int[needs.size()];
        Arrays.fill(owner,-1);Arrays.fill(slots,-1);
        for(int i=0;i<needs.size();i++)
            assign(i,needs,inventory,units,owner,new boolean[owner.length]);
        for(int u=0;u<owner.length;u++)if(owner[u]>=0)slots[owner[u]]=units.get(u);
        return slots;
    }
    private static boolean assign(int i,List<Ingredient> needs,List<ItemStack> inventory,List<Integer> units,int[] owner,boolean[] visited){
        for(int j=0;j<units.size();j++){
            if(visited[j]||!needs.get(i).test(inventory.get(units.get(j))))continue;
            visited[j]=true;
            if(owner[j]<0||assign(owner[j],needs,inventory,units,owner,visited)){owner[j]=i;return true;}
        }
        return false;
    }
    // Both the server and JEI resolve the same entry against their synced recipes.
    record Bill(ItemStack output,List<Ingredient> needs,int inputs,int cost){}
    static Bill bill(Entry e,Recipe<?> r,net.minecraft.core.HolderLookup.Provider registries){
        var output=e.own!=null?new ItemStack(e.own.item()):
                r==null?ItemStack.EMPTY:r.getResultItem(registries).copy();
        if(output.isEmpty()||switch(e.tab){
            case 0 -> e.own==null;
            case 1 -> !(r instanceof AbstractCookingRecipe);
            case 2 -> !(r instanceof CookingPotRecipe);
            case 3 -> !(r instanceof CraftingRecipe);
            case 4 -> !(r instanceof CuttingBoardRecipe);
            default -> true;
        })return null;
        int cost=e.own!=null?e.own.fe: switch(e.tab){case 1->300;case 2->Math.max(300,((CookingPotRecipe)r).getCookTime()*3);case 3->150;default->100;};
        var needs=new ArrayList<Ingredient>();
        if(e.own!=null){
            for(var id:e.own.materials)needs.add(Ingredient.of(BuiltInRegistries.ITEM.get(id)));
        }else{
            for(var ingredient:r.getIngredients())if(!ingredient.isEmpty())needs.add(ingredient);
        }
        int inputs=needs.size();
        if(r instanceof CookingPotRecipe pot){
            ItemStack vessel=pot.getOutputContainer();
            if(!vessel.isEmpty())for(int i=0;i<output.getCount();i++)needs.add(Ingredient.of(vessel.getItem()));
        }else if(r instanceof CuttingBoardRecipe cut)needs.add(cut.getTool());
        if(inputs==0||needs.size()>9||e.tab==2&&inputs>6|| (e.tab==1||e.tab==4)&&inputs!=1)
            return null;
        return new Bill(output,List.copyOf(needs),inputs,cost);
    }
    static String prepare(ServerPlayer p,int index,CompoundTag v,boolean run){
        var w=p.serverLevel();
        var e=BOOK.get(index);
        var r=e.own==null?recipe(p,e):null;
        var bill=bill(e,r,p.registryAccess());
        if(bill==null)return "Tarif yüklü değil veya mutfağa uygun değil.";
        var output=bill.output;
        var needs=bill.needs;
        int cost=bill.cost, inputs=bill.inputs;
        var inv=p.getInventory().items;
        int[] slots=allocate(needs,inv);
        var missing=false;
        List<ItemStack> picked=new ArrayList<>();
        var rows=new ListTag();
        for(int i=0;i<slots.length;i++){
            int slot=slots[i];
            var row=new CompoundTag();
            if(slot<0){
                missing=true;
                var options=needs.get(i).getItems();
                if(options.length>0)row.putString("item",id(options[0]));
                row.putInt("alternatives",Math.max(0,options.length-1));
            }else{
                var stack=inv.get(slot).copyWithCount(1);picked.add(stack);
                row.putBoolean("ok",true);row.putString("item",id(stack));
            }
            row.putBoolean("knife",i>=inputs&&r instanceof CuttingBoardRecipe);
            rows.add(row);
        }
        v.put("needs",rows);v.putInt("cost",cost);v.putInt("amount",output.getCount());
        var food=output.getFoodProperties(p);
        if(food!=null&&food.nutrition()>0){
            int[] levels=Provisions.levels(Expedition.state(p));
            v.putIntArray("before",levels);
            int[] gain=Provisions.portion(p,output,food.nutrition());
            for(int i=0;i<levels.length;i++)gain[i]=Math.min(100,levels[i]+gain[i]);
            v.putIntArray("after",gain);
            v.putInt("tier",ProvisionRules.balance(gain));
            v.putInt("duration",ProvisionRules.remaining(gain,Expedition.state(p).getInt("mealSeconds")));
        }
        if(e.own!=null&&!e.own.unlocked(p))return "Gerekli araştırma • "+e.own.gate();
        if(missing)return "Eksik malzemeleri çantana al. Alternatifleri JEI'de görebilirsin.";
        var prepared=prepareBill(w,r,bill,picked,e);
        if(prepared==null)return "Malzemeler canlı tarife uymuyor.";
        output=prepared.output();
        var returns=prepared.returns();
        var wrapper=prepared.wrapper();
        v.putBoolean("can",true);
        if(!run)return "Hazır. Malzemeler çantandan alınır.";
        if(!DeckLife.pay(w,cost))return "Kullanılabilir FE yetersiz. Malzemeler korundu.";
        for(int i=0;i<slots.length;i++){
            var stack=inv.get(slots[i]);
            if(i==inputs&&r instanceof CuttingBoardRecipe)stack.hurtAndBreak(1,w,p,item->{});
            else stack.shrink(1);
        }
        if(r instanceof CuttingBoardRecipe cut){
            for(var stack:cut.rollResults(w.random,0,wrapper))DeckLife.give(p,stack.copy());
        }else DeckLife.give(p,output);
        for(var stack:returns)if(!stack.isEmpty())DeckLife.give(p,stack.copy());
        if(e.own!=null && e.own.nutrition>0)Preflight.action(p,"galley_meal");
        return "Hazırlandı • "+cost+" FE";
    }

    record Prepared(ItemStack output,List<ItemStack> returns,RecipeWrapper wrapper){}
    static Prepared prepareBill(net.minecraft.server.level.ServerLevel w,Recipe<?> r,Bill bill,List<ItemStack> picked,Entry e){
        var output=bill.output().copy();int inputs=bill.inputs();
        var returns=new ArrayList<ItemStack>();
        var handler=new ItemStackHandler(6);
        var wrapper=new RecipeWrapper(handler);
        if(r instanceof CookingPotRecipe pot){
            for(int k=0;k<inputs;k++)handler.setStackInSlot(k,picked.get(k));
            if(!pot.matches(wrapper,w))return null;
            output=pot.assemble(wrapper,w.registryAccess());
        }else if(r instanceof CuttingBoardRecipe cut){
            handler.setStackInSlot(0,picked.getFirst());
            if(!cut.matches(new CuttingBoardRecipeInput(picked.getFirst(),picked.getLast()),w))return null;
        }else if(r instanceof CraftingRecipe craft){
            var grid=new ArrayList<ItemStack>();int k=0;
            for(var ingredient:r.getIngredients())grid.add(ingredient.isEmpty()?ItemStack.EMPTY:picked.get(k++));
            int width=craft instanceof ShapedRecipe shape?shape.getWidth():Math.min(3,inputs);
            while(grid.size()%width!=0)grid.add(ItemStack.EMPTY);
            var input=CraftingInput.of(width,grid.size()/width,grid);
            if(!craft.matches(input,w))return null;
            output=craft.assemble(input,w.registryAccess());returns.addAll(craft.getRemainingItems(input));
        }else if(r instanceof AbstractCookingRecipe oven){
            var input=new SingleRecipeInput(picked.getFirst());
            if(!oven.matches(input,w))return null;
            output=oven.assemble(input,w.registryAccess());
        }else if(e.own==null)return null;
        if(output.isEmpty())return null;
        if(!(r instanceof CraftingRecipe))for(int i=0;i<inputs;i++)returns.add(picked.get(i).getCraftingRemainingItem());
        return new Prepared(output,returns,wrapper);
    }
}
