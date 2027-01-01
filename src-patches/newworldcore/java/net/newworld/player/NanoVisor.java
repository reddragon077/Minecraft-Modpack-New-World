package net.newworld.player;

import java.util.*;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector4f;
import static net.neoforged.neoforge.client.gui.VanillaGuiLayers.*;

/** Tanık field optics. Never suppress the vanilla fallback before a live crew frame arrives. */
@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class NanoVisor {
    private static final int MINT=0xff76f8d5, BLUE=0xff52ddff, GOLD=0xffffd266, PINK=0xffccacff,
        HOT=0xffff9474, WHITE=0xffefffff, FAINT=0xffa9c6c9, GLASS=0xd207131a, EDGE=0xb85ad5c9;
    private static final Set<ResourceLocation> REPLACED=Set.of(PLAYER_HEALTH,ARMOR_LEVEL,FOOD_LEVEL,
        EXPERIENCE_BAR,EXPERIENCE_LEVEL,ResourceLocation.parse("inventoryhud:armor"));
    private static final String[] TR={"G","B","K","D"}, EN={"S","W","N","E"};
    private static final String[] GAS_TR={"","SPOR","AĞIR GAZ","BUZ BUHARI"}, GAS_EN={"","SPORES","HEAVY GAS","ICE VAPOUR"};
    private enum Icon {
        HEALTH,BOLT,WATER,FOOD,TEMP,TARGET,ALERT,SLOT,SELECTED,FLASK,EMPTY,MASK,CLOCK;
        final ResourceLocation texture=ResourceLocation.parse("newworldcore:textures/gui/nano/"+name().toLowerCase(Locale.ROOT)+".png");
    }
    private static CompoundTag last;
    private static int received,low,tier;
    private static String clock="",gravity="",bonusTime="";
    private static final Vector4f marker=new Vector4f();
    private static boolean visible;
    private static ItemStack suggestion=ItemStack.EMPTY;
    static void reset(){last=null;visible=false;suggestion=ItemStack.EMPTY;}
    static void read(CompoundTag v){
        var diet=v.getIntArray("diet");
        if(diet.length!=ProvisionRules.SIZE){reset();return;}
        last=v;
        received=Minecraft.getInstance().gui.getGuiTicks();
        int i=ProvisionRules.least(diet);
        low=diet[i]<ProvisionRules.LOW?i:-1;
        tier=ProvisionRules.balance(diet);
        if(tier>0){
            int remaining=ProvisionRules.remaining(diet,v.getInt("mealSeconds"));
            bonusTime=String.format(Locale.ROOT,"%02d:%02d",remaining/60,remaining%60);
        }
        suggestion=low<0?ItemStack.EMPTY:new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
            ResourceLocation.withDefaultNamespace(ProvisionRules.IDEAS[low])));
        int air=v.getInt("air");
        clock=String.format(Locale.ROOT,"%02d:%02d",air/60,air%60);
        gravity=String.format(Locale.ROOT,"%.2f g",v.getInt("gravity")/100.);
    }
    private final Minecraft mc;
    private final LocalPlayer p;
    private final GuiGraphics g;
    private final Font font;
    private final int w,h,mid;
    private final boolean tr,home;
    private final CompoundTag v;
    private NanoVisor(Minecraft mc,GuiGraphics g,float scale){
        this.mc=mc;this.p=mc.player;this.g=g;font=mc.font;
        w=Math.round(g.guiWidth()/scale);h=Math.round(g.guiHeight()/scale);mid=w/2;
        tr="tr_tr".equals(mc.getLanguageManager().getSelected());
        v=last;home=v.getBoolean("home");
    }
    private static boolean active(Minecraft mc){
        var player=mc.player;
        return last!=null&&player!=null&&!player.isCreative()&&!player.isSpectator()&&player.isAlive()
            &&!mc.options.hideGui&&mc.getCameraEntity()==player&&mc.gui.getGuiTicks()-received<=80
            &&last.getString("level").equals(player.level().dimension().location().toString());
    }
    private static float scale(GuiGraphics g){return Math.min(1f,g.guiWidth()/626f);}
    /** Use the actual camera projection, including zoom. Never load a chunk to place a marker. */
    @SubscribeEvent public static void project(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL)return;
        var mc=Minecraft.getInstance();
        if(e.getCamera()!=mc.gameRenderer.getMainCamera())return;
        visible=false;
        if(last==null||!last.contains("door")||!active(mc))return;
        var d=BlockPos.of(last.getLong("door"));
        var eye=e.getCamera().getPosition();
        marker.set((float)(d.getX()+.5-eye.x),(float)(d.getY()+3-eye.y),(float)(d.getZ()+.5-eye.z),1f);
        marker.mul(e.getModelViewMatrix()).mul(e.getProjectionMatrix());
        if(marker.w<1)return;
        marker.div(marker.w);
        visible=Math.abs(marker.x)<.86f&&Math.abs(marker.y)<.65f;
    }
    @SubscribeEvent public static void chat(CustomizeGuiOverlayEvent.Chat e){
        var mc=Minecraft.getInstance();
        // Only move passive chat. The interactive chat screen needs its own click coordinates.
        if(mc.screen==null&&active(mc)){
            var g=e.getGuiGraphics();
            e.setPosY(Math.min(e.getPosY(),g.guiHeight()-Math.round(73*scale(g))));
        }
    }
    @SubscribeEvent public static void layer(RenderGuiLayerEvent.Pre e){
        if(last==null)return;
        var id=e.getName();
        if(!HOTBAR.equals(id)&&!REPLACED.contains(id)&&!"appleskin".equals(id.getNamespace()))return;
        var mc=Minecraft.getInstance();
        if(!active(mc))return;
        if(HOTBAR.equals(id)){
            var graphics=e.getGuiGraphics();
            float scale=scale(graphics);
            graphics.pose().pushPose();
            try{
                graphics.pose().scale(scale,scale,1);
                new NanoVisor(mc,graphics,scale).render();
            }finally{
                graphics.pose().popPose();
                RenderSystem.disableBlend();
            }
        }
        e.setCanceled(true);
    }
    private String pick(String turkish,String english){return tr?turkish:english;}
    private void draw(String text,int x,int y,int color){g.drawString(font,text,x,y,color,false);}
    private void center(String s,int x,int y,int color){draw(s,x-font.width(s)/2,y,color);}
    private void right(String s,int x,int y,int color){draw(s,x-font.width(s),y,color);}
    private void icon(Icon id,int x,int y,int size){
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(id.texture,x,y,size,size,0,0,64,64,64,64);
    }
    private void bezel(int x,int y,int width,int height,int accent){
        int x2=x+width,y2=y+height;
        g.fill(x+4,y,x2-4,y2,GLASS);
        for(int j=0;j<4;j++){
            int inset=4-j;
            g.fill(x+j,y+inset,x+j+1,y2-inset,j==0?accent:GLASS);
            g.fill(x2-j-1,y+inset,x2-j,y2-inset,j==0?accent:GLASS);
        }
        g.fill(x+4,y,x2-4,y+1,accent);g.fill(x+4,y2-1,x2-4,y2,accent);
    }
    private void bar(int x,int y,int length,int value,int tint){
        int n=Math.clamp(Math.round(length*value/100f),0,length);
        g.fill(x,y,x+length,y+6,0xff263b43);
        if(n>0)g.fill(x,y,x+n,y+6,tint);
        for(int j=1;j<8;j++)g.fill(x+j*length/8,y,x+j*length/8+1,y+6,0x88051621);
    }
    private void meter(Icon ic,int y,String name,String text,int value,int tint){
        icon(ic,15,y-2,12);
        draw(name,32,y,WHITE);
        right(text,115,y,tint);
        bar(121,y+1,61,value,tint);
    }
    private void render(){
        // Keep sight, chat, notifications, Jade, the map, effects and mount controls native.
        g.fill(3,54,4,h-80,0x6574e7cf);g.fill(w-4,54,w-3,h-116,0x6574e7cf);
        g.fill(3,52,4,77,MINT);g.fill(w-4,h-135,w-3,h-116,MINT);
        int y=h-69;
        bezel(7,y,183,65,p.hurtTime>0?HOT:EDGE);
        int hp=Mth.ceil(p.getHealth()),max=Mth.ceil(p.getMaxHealth()),absorb=Mth.ceil(p.getAbsorptionAmount());
        String life=hp+"/"+max+(absorb>0?"+"+absorb:"");
        meter(Icon.HEALTH,y+8,pick("CAN","HP"),life,hp*100/Math.max(1,max),hp*4<=max?HOT:absorb>0?GOLD:MINT);
        int charge=v.getInt("charge");
        meter(Icon.BOLT,y+22,pick("ZIRH","SUIT"),charge<0?"—":charge+"%",charge,PINK);
        int water=v.getInt("water"),sips=v.getInt("sips");
        icon(Icon.WATER,15,y+34,12);draw(pick("SU","WATER"),32,y+36,WHITE);
        for(int i=0;i<4;i++)icon(sips>i?Icon.FLASK:Icon.EMPTY,63+i*7,y+36,8);
        right(water+"%",115,y+36,water<=15?HOT:BLUE);
        bar(121,y+37,61,water,water<=15?HOT:BLUE);
        int food=p.getFoodData().getFoodLevel()*5;
        meter(Icon.FOOD,y+50,pick("TOKLUK","FOOD"),food+"%",food,food<=20?HOT:GOLD);
        int site=Math.clamp(v.getInt("site"),0,5);
        String location=home?pick("GEMİ","ABOARD"):site==0?pick("YERYÜZÜ","EARTH"):SurfaceRules.WORLDS.get(site).name();
        bezel(7,22,162,21,EDGE);
        g.fill(74,27,75,38,0x995f8086);g.fill(122,27,123,38,0x995f8086);
        for(int j=0;j<3;j++)for(int k=0;k<5;k++)g.fill(15+j*4+k,36-k*2,17+j*4+k,38-k*2,MINT);
        draw(pick("TANIK","WITNESS"),34,29,WHITE);
        draw(location,80,29,MINT);
        right(tr?gravity.replace('.',','):gravity,161,29,FAINT);
        if(!home)course();
        alerts();
        hotbar();
    }
    private void course(){
        int air=v.getInt("air"),tint=air<=15?HOT:air<=60?GOLD:MINT;
        float yaw=p.getYRot();
        int width=Math.min(152,mid-185);
        int yy=mc.hitResult!=null&&mc.hitResult.getType()!=net.minecraft.world.phys.HitResult.Type.MISS?64:8;
        bezel(mid-width-5,yy,width*2+10,22,0x7663b4bd);
        g.fill(mid-width,yy+14,mid+width,yy+15,0xb9aacdcf);
        int heading=Math.round(yaw/15);
        for(int i=heading-7;i<=heading+7;i++){
            int dx=Math.round((i*15-yaw)*width/100);
            if(Math.abs(dx)>width-4)continue;
            if(i%6==0)center((tr?TR:EN)[Math.floorMod(i/6,4)],mid+dx,yy+3,WHITE);
            g.fill(mid+dx,yy+(i%6==0?12:13),mid+dx+1,yy+18,FAINT);
        }
        g.fill(mid-1,yy+13,mid+2,yy+20,MINT);
        String timer=(air<=15?pick("DÖN  ","RETURN  "):pick("SEFER  ","FIELD  "))+clock;
        String waypoint="";
        if(v.contains("door")){
            var door=BlockPos.of(v.getLong("door"));
            double dx=door.getX()+.5-p.getX(),dz=door.getZ()+.5-p.getZ();
            int distance=(int)Math.round(Math.hypot(dx,dz));
            float angle=Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(-dx,dz))-yaw);
            int pin=mid+Math.round(Math.clamp(angle/100,-1f,1f)*(width-4));
            icon(Icon.TARGET,pin-6,yy+8,12);
            waypoint="  |  "+(angle<-100?"‹ ":"")+pick("GEMİ ","SHIP ")+distance+" m"+(angle>100?" ›":"");
            if(visible&&distance>5){
                int x=Math.round((1+marker.x)*mid),y=Math.round((1-marker.y)*h*.5f);
                String tag=pick("GEMİ ","SHIP ")+distance+" m";
                int hw=font.width(tag)/2+6;
                if((Math.abs(x-mid)>width+hw||y>yy+54)&&y<h-115&&x>hw+4&&x<w-hw-4
                    &&(x<w-195||y>h*.4)&&(Math.abs(x-mid)>hw+9||Math.abs(y-h/2)>35)){
                    icon(Icon.TARGET,x-7,y-7,14);
                    bezel(x-hw,y+9,hw*2,17,EDGE);
                    center(tag,x,y+14,MINT);
                    waypoint="";
                }
            }
        }
        int half=font.width(timer+waypoint)/2+18;
        bezel(mid-half,yy+24,2*half,18,tint);
        icon(Icon.CLOCK,mid-half+5,yy+27,12);
        center(timer+waypoint,mid+7,yy+29,tint);
    }
    private void alerts(){
        int heat=v.getInt("thermal"),gas=v.getInt("gas"),flux=v.getInt("flux"),dust=v.getInt("dust");
        int water=v.getInt("water"),toxin=v.getInt("toxin"),air=v.getInt("air");
        int left=v.getInt("left");
        boolean urgent=!home&&air<=15;
        int x=w-186,y=h-4;
        String warn="";
        boolean meal=false;
        int tone=GOLD;
        if(p.isUnderWater() && p.getAirSupply()<p.getMaxAirSupply() && (!urgent || p.getAirSupply()<=100)){
            int breath=Math.max(0,p.getAirSupply())*100/Math.max(1,p.getMaxAirSupply());
            warn=pick("NEFES ","BREATH ")+breath+"%"+(breath<=35?pick("  YÜZEYE ÇIK","  SURFACE"):"");
            tone=breath<=35?HOT:GOLD;
        }
        else if(urgent){warn=pick("GEMİYE DÖN","RETURN TO SHIP")+"  "+clock;tone=HOT;}
        else if(water<=15){warn=pick("SU İÇ","DRINK WATER")+"  "+ShipControls.DRINK.getTranslatedKeyMessage().getString();tone=HOT;}
        else if(toxin>=40||dust>=70){warn=toxin>=40?pick("ZEHİR ","TOXINS ")+toxin+"%":pick("TOZ ","DUST ")+dust+"%";tone=HOT;}
        else if(water<=35)warn=pick("SU AZALIYOR","LOW WATER")+"   "+water+"%";
        else if(low>=0){
            String label=(tr?ProvisionRules.TR:ProvisionRules.EN)[low];
            int n=v.getIntArray("diet")[low];
            if(!home&&n<=ProvisionRules.DEFICIT){
                tone=n<=ProvisionRules.CRITICAL?HOT:GOLD;
                warn=(mc.gui.getGuiTicks()/60)%2==0?label+"  "+n+"%":ProvisionRules.effect(low,v.getIntArray("diet"),tr);
            }else warn=label+pick(" düşük"," low");
            meal=true;
        }else if(!home&&tier>0){
            tone=tier==2?BLUE:MINT;
            warn=(tier==2?pick("DENGE II","BALANCE II"):pick("DENGE I","BALANCE I"))+"   "+bonusTime;
        }
        if(!warn.isEmpty()){
            y-=22;bezel(x,y,179,22,tone);
            icon(tone==HOT?Icon.ALERT:p.isUnderWater()||water<=35?Icon.WATER:Icon.FOOD,x+7,y+4,14);
            draw(font.plainSubstrByWidth(warn,meal?126:149),x+25,y+7,tone);
            if(meal)g.renderItem(suggestion,x+153,y+3);
        }
        if(heat!=0||(!home&&v.getInt("site")!=0)){
            y-=27;bezel(x,y,179,25,EDGE);
            icon(Icon.TEMP,x+7,y+4,16);
            draw(heat<0?pick("SOĞUK YÜKÜ","COLD LOAD"):pick("ISI YÜKÜ","HEAT LOAD"),x+27,y+4,WHITE);
            int color=Math.abs(heat)>=60?HOT:heat<0?BLUE:GOLD;
            right(Math.abs(heat)+"%",w-16,y+4,color);
            bar(x+27,y+15,142,Math.abs(heat),color);
        }
        if(flux>0||dust>0||toxin>0){
            y-=22;bezel(x,y,179,20,EDGE);
            String str=(flux>0?pick("Işınım ","Flux ")+flux+"/4  ":"")+(dust>0?pick("Toz ","Dust ")+dust+"%  ":"")+(toxin>0?pick("Zehir ","Toxin ")+toxin+"%":"");
            draw(font.plainSubstrByWidth(str,166),x+7,y+6,GOLD);
        }
        if(gas>0&&gas<GAS_TR.length){
            boolean sealed=v.getBoolean("sealed");
            int cost=SurfaceRules.filterCost(gas,sealed),max=sealed?300:120;
            int color=cost>0&&left>=cost?GOLD:HOT;
            y-=29;bezel(x,y,179,27,color);
            icon(Icon.MASK,x+6,y+6,15);
            draw((tr?GAS_TR:GAS_EN)[gas],x+27,y+5,color);
            right(cost==0?pick("TÜP GEREK","NEED TANK"):(sealed?pick("Tüp ","Tank "):pick("Filtre ","Filter "))+left+"/"+max,w-16,y+5,WHITE);
            bar(x+27,y+16,142,left*100/max,color);
        }else if(!home&&v.getBoolean("shield")){
            y-=21;bezel(x,y,179,19,EDGE);center(pick("KALKAN ETKİN","SHIELD ACTIVE"),x+89,y+6,MINT);
        }
    }
    private void slot(ItemStack stack,int x,int y,int index,boolean selected){
        int size=slotSize();
        icon(selected?Icon.SELECTED:Icon.SLOT,x,y,size);
        if(!stack.isEmpty()){
            int inset=(size-16)/2;
            g.renderItem(p,stack,x+inset,y+inset,index);
            g.renderItemDecorations(font,stack,x+inset,y+inset);
        }
        if(index<=9&&size>=28){
            g.pose().pushPose();
            g.pose().translate(x+3,y+3,220);
            g.pose().scale(.7f,.7f,1);
            draw(Integer.toString(index),0,0,selected?MINT:FAINT);
            g.pose().popPose();
        }
    }
    private int slotSize(){return Math.min(32,((w-392)/18)*2);}
    private void hotbar(){
        int size=slotSize(),span=size*9/2,y=h-size-11;
        var inv=p.getInventory();
        for(int i=0;i<9;i++)slot(inv.items.get(i),mid-span+size*i,y,i+1,i==inv.selected);
        if(!p.getOffhandItem().isEmpty())slot(p.getOffhandItem(),mid+(p.getMainArm()==HumanoidArm.RIGHT?-span:span-size),y-size-2,10,false);
        if(mc.options.attackIndicator().get()==AttackIndicatorStatus.HOTBAR){
            float pct=p.getAttackStrengthScale(0);
            if(pct<1)bar(mid-20,y-6,40,Math.round(pct*100),WHITE);
        }
        if(p.jumpableVehicle()==null){
            int length=span-20,fill=Math.round(p.experienceProgress*length);
            for(int side=-1;side<=1;side+=2){
                int x=mid+side*19;
                g.fill(x,h-6,x+side*length,h-3,0xe9032327);
                if(fill>0)g.fill(x+side*length,h-6,x+side*(length-fill),h-3,MINT);
            }
            if(p.experienceLevel>0)g.drawCenteredString(font,String.valueOf(p.experienceLevel),mid,h-9,MINT);
        }
    }
}
