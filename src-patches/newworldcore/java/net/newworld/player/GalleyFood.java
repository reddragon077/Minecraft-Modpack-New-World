package net.newworld.player;

import java.util.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** These preparations belong to the ship. Their ingredients are also used by the JEI information page. */
enum GalleyFood {
    BRIDGE("bridge_sandwich",7,450,"","bread cooked_salmon carrot"),
    WATCH("watch_stew",8,550,"","cooked_beef brown_mushroom baked_potato bowl"),
    GREEN("hydro_salad",5,350,"","carrot beetroot farmersdelight:tomato bowl"),
    CREW("crew_breakfast",7,500,"","farmersdelight:fried_egg bread milk_bucket bowl"),
    BROTH("nursery_soup",6,450,"","baked_potato red_mushroom beetroot bowl"),
    JUICE("vitamin_mix",3,450,"patterns","apple carrot sweet_berries glass_bottle"),
    BAR("trail_bar",4,600,"patterns","wheat wheat honey_bottle sunflower"),
    RATION("field_ration",9,1000,"patterns","cooked_chicken bread farmersdelight:cabbage sunflower carrot"),
    SOY("soy_bean",0,2400,"automation","farmersdelight:cabbage_seeds brown_mushroom bone_meal"),
    PROTEIN("cultured_protein",5,2000,"automation","newworldcore:soy_bean newworldcore:soy_bean farmersdelight:rice brown_mushroom"),
    NANO("nano_meal",9,12000,"sample_yanki","newworldcore:cultured_protein newworldcore:trail_bar newworldcore:vitamin_mix newworldcore:hydro_salad corn_delight:cornbread");

    static final List<GalleyFood> ALL=List.of(values());
    final ResourceLocation id;
    final int nutrition,fe;
    final String study;
    final List<ResourceLocation> materials;
    GalleyFood(String key,int nutrition,int fe,String study,String inputs){
        this.id=ResourceLocation.fromNamespaceAndPath("newworldcore",key);
        this.nutrition=nutrition;this.fe=fe;this.study=study;
        materials=Arrays.stream(inputs.split(" ")).map(ResourceLocation::parse).toList();
    }
    Item item(){return BuiltInRegistries.ITEM.get(id);}
    boolean unlocked(ServerPlayer p){return study.isEmpty()||DeckBlocks.demo(p)||ChapterOne.done(p,study);}
    String gate(){return switch(study){
        case "patterns"->"Örüntü";case "automation"->"Otomasyon";case "sample_yanki"->"Yankı numunesi";default->"";
    };}
    private Item create(){
        var props=new Item.Properties();
        if(nutrition>0){
            var food=new FoodProperties.Builder().nutrition(nutrition).saturationModifier(.55f);
            Item vessel=materials.contains(ResourceLocation.parse("bowl"))?Items.BOWL:this==JUICE?Items.GLASS_BOTTLE:null;
            if(vessel!=null){food.usingConvertsTo(vessel);props.craftRemainder(vessel).stacksTo(1);}
            else props.stacksTo(16);
            props.food(food.build());
        }
        return new Item(props);
    }
    static void register(RegisterEvent e){
        for(var dish:ALL)e.register(Registries.ITEM,dish.id,dish::create);
    }
    static void creative(BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("food_and_drinks")))
            for(var dish:ALL)e.accept(dish.item());
    }
}
