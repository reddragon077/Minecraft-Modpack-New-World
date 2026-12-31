package net.newworld.player;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** The four lab sockets and the separate water slot never resize. */
enum FieldGear {
    FILTER("carbon_filter","Karbon","minecraft:coal_block","Kömür bloğu","grid","Güç",2,50000,120),
    THERMAL("thermal_liner","Isıl astar","powah:dielectric_paste","Dielektrik macun","metals","Metalürji",3,90000,0),
    ANCHOR("gravity_anchor","Çapa","minecraft:compass","Pusula","automation","Elektronik",5,200000,0),
    VALVE("pressure_filter","Basınçlı","pneumaticcraft:ingot_iron_compressed","Sıkışık demir","sample_koz","Köz numunesi",6,360000,300),
    METER("dose_meter","Doz ölçer","ae2:engineering_processor","Müh. işlemcisi","sample_kiragi","Kırağı numunesi",8,640000,0),
    FRAME("inertial_frame","Atalet","botania:manasteel_ingot","Mana çeliği","sample_arsiv","Arşiv numunesi",10,1200000,0);

    static final FieldGear[] ALL=values();
    final String key,label,input,material,need,gate;
    final int minutes,fe,capacity;
    FieldGear(String key,String label,String input,String material,String need,String gate,int minutes,int fe,int capacity){
        this.key=key;this.label=label;this.input=input;this.material=material;this.need=need;this.gate=gate;
        this.minutes=minutes;this.fe=fe;this.capacity=capacity;
    }
    String id(){return "newworldcore:"+key;}
    Item item(){return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id()));}
    Research.Study study(){return new Research.Study(key,label,minutes*60,fe,id(),1);}
    static FieldGear from(String key){
        for(var gear:ALL)if(gear.key.equals(key))return gear;
        return null;
    }
    static FieldGear input(String name){
        for(var gear:ALL)if(gear.input.equals(name))return gear;
        return null;
    }
    static void register(RegisterEvent event){
        event.register(Registries.ITEM,Canteen.ID,Canteen::new);
        for(var gear:ALL)event.register(Registries.ITEM,ResourceLocation.parse(gear.id()),()->new Module(gear));
    }
    static void creative(BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("tools_and_utilities"))){
            for(var gear:ALL)e.accept(gear.item());
            e.accept(Canteen.item());
        }
    }
    static final class Module extends Item{
        final FieldGear gear;
        Module(FieldGear g){super(g.capacity==0?new Properties().stacksTo(1):new Properties().durability(g.capacity));gear=g;}
        @Override public boolean isEnchantable(ItemStack s){return false;}
        @Override public void appendHoverText(ItemStack stack,TooltipContext ctx,List<Component> lines,TooltipFlag flag){
            lines.add(Component.translatable(getDescriptionId()+".hint").withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("field.newworldcore.lab",
                    BuiltInRegistries.ITEM.get(ResourceLocation.parse(gear.input)).getDescription()).withStyle(ChatFormatting.GRAY));
            if(gear.capacity>0)lines.add(Component.translatable("field.newworldcore.left",gear.capacity-stack.getDamageValue(),gear.capacity).withStyle(ChatFormatting.GOLD));
        }
    }
    record Kit(ItemStack air, boolean climate, int gravity, boolean meter){
        static final Kit EMPTY=new Kit(ItemStack.EMPTY,false,0,false);
        boolean sealed(){return air.is(VALVE.item());}
        int left(){return Math.max(0,air.getMaxDamage()-air.getDamageValue());}
    }
    static Kit read(ServerPlayer p){
        var inv=CuriosApi.getCuriosInventory(p).orElse(null);
        if(inv==null)return Kit.EMPTY;
        var air=slot(inv,"nw_air");
        var field=slot(inv,"nw_field");
        return new Kit(air.is(FILTER.item())||air.is(VALVE.item())?air:ItemStack.EMPTY,
            slot(inv,"nw_climate").is(THERMAL.item()),field.is(FRAME.item())?2:field.is(ANCHOR.item())?1:0,
            slot(inv,"nw_sensor").is(METER.item()));
    }
    static ItemStack slot(top.theillusivec4.curios.api.type.capability.ICuriosItemHandler inv,String name){
        var h=inv.getStacksHandler(name).orElse(null);
        return h==null||h.getStacks().getSlots()==0?ItemStack.EMPTY:h.getStacks().getStackInSlot(0);
    }
}
