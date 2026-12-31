package net.newworld.player;

import java.util.*;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Client-only recipe display. No transfer button or way to submit a JEI recipe to the server. */
final class StationJei implements IRecipeCategory<StationJei.Page> {
    enum Station {
        HOB("galley","Sefer ocağı",0x52e8cf,"galley_hob"),
        FARM("hydroponics","Hidroponik tarım",0x9ce977,"grow_bed","grow_lamp"),
        WATER("water","Su arıtma evyesi",0x6ddcff,"galley_sink"),
        STUDY("research","Saha laboratuvarı",0x60ecff,"kubejs:research_console","sample_scanner"),
        REFIT("refit","Donanım tezgâhı",0xd7acff,"refit_arm","kubejs:research_console"),
        ARCHIVE("archive","Seyir arşivi",0xffce69,"kubejs:archive_console","star_chart"),
        WARP("warp_feed","WE beslemesi",0xb4aeff,"kubejs:research_console","sample_scanner"),
        MED("treatment","Revir",0x5febb5,"med_chair","med_arm"),
        RINSE("rinse","Arındırma",0x83cfff,"rinse_column","rinse_jet");

        final RecipeType<Page> type;
        final String title;
        final int accent;
        final List<String> machines;
        Station(String id,String title,int color,String... parts){
            this.type=RecipeType.create("newworldcore",id,Page.class);
            this.title=title;
            this.accent=color|0xff000000;
            machines=Arrays.stream(parts).map(s->s.contains(":")?s:"newworldcore:"+s).toList();
        }
        ItemStack[] catalysts(){return machines.stream().map(Galley::item).toArray(ItemStack[]::new);}
    }
    record Slot(List<ItemStack> options,String hint){
        Slot(ItemStack item){this(List.of(item),"");}
        Slot(ItemStack item,String hint){this(List.of(item),hint);}
        boolean valid(){return !options.isEmpty()&&options.stream().noneMatch(ItemStack::isEmpty);}
    }
    record Page(ResourceLocation id,String action,List<Slot> inputs,List<Slot> outputs,
                String effect,String power,String duration,String condition,String note){
        boolean valid(){
            return !inputs.isEmpty()&&inputs.size()<=9&&inputs.stream().allMatch(Slot::valid)
                &&outputs.size()<=4&&outputs.stream().allMatch(Slot::valid)
                &&(!outputs.isEmpty()||!effect.isBlank());
        }
    }
    private final Station station;
    private final IDrawable icon;
    StationJei(Station station,IGuiHelper gui){
        this.station=station;
        this.icon=gui.createDrawableItemStack(Galley.item(station.machines.getFirst()));
    }
    @Override public RecipeType<Page> getRecipeType(){return station.type;}
    @Override public Component getTitle(){return Component.literal(station.title);}
    @Override public IDrawable getIcon(){return icon;}
    @Override public int getWidth(){return 166;}
    @Override public int getHeight(){return 132;}
    @Override public ResourceLocation getRegistryName(Page page){return page.id;}

    private static int x(int i,int count,boolean in){
        int columns=in?3:2;
        int row=Math.min(columns,count-i/columns*columns);
        return (in?37:129)-8+(i%columns)*19-(row-1)*19/2;
    }
    private static int y(int i,int count,boolean in){
        int columns=in?3:2;
        return 38+19*(i/columns)-19*((count-1)/columns)/2;
    }
    private void slots(IRecipeLayoutBuilder builder,List<Slot> slots,boolean in){
        for(int i=0;i<slots.size();i++){
            var slot=slots.get(i);
            var b=builder.addSlot(in?RecipeIngredientRole.INPUT:RecipeIngredientRole.OUTPUT,
                x(i,slots.size(),in),y(i,slots.size(),in)).addItemStacks(slot.options);
            if(!slot.hint.isEmpty())b.addRichTooltipCallback((view,t)->t.add(Component.literal("§b"+slot.hint)));
        }
    }
    @Override public void setRecipe(IRecipeLayoutBuilder builder,Page page,IFocusGroup focus){
        slots(builder,page.inputs,true);
        slots(builder,page.outputs,false);
    }
    private static final int BRIGHT=0xffecf7ff, DIM=0xffb1c7d5;
    private static void label(GuiGraphics g,String text,int x,int y,int width,int color,boolean center){
        var font=Minecraft.getInstance().font;
        if(font.width(text)>width)text=font.plainSubstrByWidth(text,width-9)+"...";
        if(center)x+=(width-font.width(text))/2;
        g.drawString(font,text,x,y,color,false);
    }
    private void frames(GuiGraphics g,int count,boolean in){
        for(int i=0;i<count;i++){
            int x=x(i,count,in),y=y(i,count,in);
            g.fill(x-1,y-1,x+17,y+17,in?0xff456071:station.accent);
            g.fill(x,y,x+16,y+16,0xff172d3c);
        }
    }
    @Override public void draw(Page page,IRecipeSlotsView slots,GuiGraphics g,double mx,double my){
        int color=station.accent;
        g.fill(0,0,getWidth(),getHeight(),0xff08151f);
        g.fill(0,0,166,15,0xff163140);
        g.fill(0,0,2,15,color);
        label(g,page.action,6,4,154,color,false);
        frames(g,page.inputs.size(),true);
        frames(g,page.outputs.size(),false);
        g.fill(72,45,90,47,color);
        for(int i=0;i<5;i++)g.fill(88+i,41+i,90+i,51-i,color);
        if(!page.effect.isEmpty()){
            var lines=page.effect.split("\\n");
            for(int i=0;i<lines.length;i++)label(g,lines[i],96,42-(lines.length-1)*6+i*12,66,BRIGHT,true);
        }
        g.fill(4,76,162,91,0xff112b39);
        label(g,page.power,8,80,91,0xffffd174,false);
        label(g,page.duration,103,80,56,BRIGHT,true);
        var font=Minecraft.getInstance().font;
        var lines=font.split(Component.literal(page.condition),154);
        for(int i=0;i<Math.min(2,lines.size());i++)
            g.drawString(font,lines.get(i),6,95+i*11,BRIGHT,false);
        label(g,page.note,6,lines.size()>1?118:110,154,DIM,false);
    }
    @Override public void getTooltip(ITooltipBuilder t,Page page,IRecipeSlotsView slots,double mx,double my){
        if(my<76 && my>=15)return;
        t.add(Component.literal("§b"+station.title+" / "+page.action));
        t.add(Component.literal(page.power+"  •  "+page.duration));
        t.add(Component.literal(page.condition));
        t.add(Component.literal(page.note));
    }
}
