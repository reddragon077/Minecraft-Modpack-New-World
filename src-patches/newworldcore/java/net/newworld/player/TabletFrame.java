package net.newworld.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import static java.lang.Math.*;

/** Shared hardware, navigation key and pointer transform, in logical GUI pixels. */
@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class TabletFrame {
    private TabletFrame(){}
    static final int BG=0xff07141e, CARD=0xff102632, DEEP=0xff0a1c27, LINE=0xff254654,
            INK=0xffe3f5fa, SUB=0xff99b6c2, MINT=0xff63ebd1, GOLD=0xffffc978, BLUE=0xff80bfff, CORAL=0xffff8880;
    static float fit(Screen s,int w,int h){
        return min(1f,min(s.width/(w+38f),s.height/(h+28f)));
    }
    static void push(Screen s,GuiGraphics g,float scale){
        g.pose().pushPose();
        g.pose().translate(s.width/2f,s.height/2f,0);
        g.pose().scale(scale,scale,1);
        g.pose().translate(-s.width/2f,-s.height/2f,0);
    }
    static int local(double v,int whole,float k){
        return (int)floor((v-whole/2.0)/k+whole/2.0);
    }
    static void box(GuiGraphics g,int x,int y,int w,int h,int c){g.fill(x,y,x+w,y+h,c);}
    static void round(GuiGraphics g,int x,int y,int w,int h,int c){
        box(g,x+3,y,w-6,h,c);
        box(g,x+1,y+1,2,h-2,c);box(g,x+w-3,y+1,2,h-2,c);
        box(g,x,y+3,1,h-6,c);box(g,x+w-1,y+3,1,h-6,c);
    }
    static void title(GuiGraphics g,Font f,String text,int x,int y,int width,int color){
        if(f.width(text)>width)text=f.plainSubstrByWidth(text,max(0,width-f.width("…")))+"…";
        g.drawString(f,text,x,y,color,false);
    }
    static boolean home(int w,int h,int x,int y){
        return x>=w && x<w+16 && abs(y-h/2)<=15;
    }
    static void frame(GuiGraphics g,int x,int y,int w,int h,int accent,boolean hot){
        round(g,x-16,y-9,w+32,h+21,0xc0040910);
        round(g,x-16,y-10,w+32,h+20,0xff5a7888);
        round(g,x-15,y-9,w+30,h+18,0xff182b37);
        round(g,x-12,y-7,w+24,h+14,0xff050d14);
        box(g,x-1,y-1,w+2,h+2,LINE);
        box(g,x+w/2-19,y-7,38,3,0xff233e4d);
        box(g,x+w/2-2,y-7,4,3,accent);
        for(int i=-2;i<=2;i++)box(g,x-10,y+h/2+i*5,5,2,0xff324a59);
        box(g,x+9,y-9,34,2,accent);box(g,x+46,y-9,5,2,accent);
        box(g,x+w-42,y+h+7,30,2,accent);
        key(g,x+w,y+h/2,accent,hot);
    }
    static void key(GuiGraphics g,int x,int y,int accent,boolean hot){
        round(g,x+2,y-14,12,28,hot?accent:0xff213c4b);
        box(g,x+5,y-3,6,6,hot?BG:accent);
        box(g,x+6,y-2,4,4,hot?accent:BG);
    }
    static void homeScreen(Screen s){
        s.onClose();
        Minecraft.getInstance().setScreen(new TabletHome());
    }
    static final class Control extends Button {
        Control(Button.Builder b){super(b);}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta){
            boolean hot=isHoveredOrFocused() && active;
            int c=active?(hot?MINT:INK):SUB;
            round(g,getX(),getY(),getWidth(),getHeight(),hot?0xff205061:active?0xff143440:DEEP);
            box(g,getX()+3,getBottom()-2,getWidth()-6,2,active?MINT:LINE);
            var f=Minecraft.getInstance().font;
            String name=f.plainSubstrByWidth(getMessage().getString(),getWidth()-6);
            g.drawString(f,name,getX()+(getWidth()-f.width(name))/2,getY()+(getHeight()-8)/2,c,false);
        }
    }
    public static Button button(Button.Builder b){return new Control(b);}

    // The seven existing terminal screens keep their own menus, overlay ordering and protocol.
    record Size(int w,int h){}
    private static Size size(Screen s){
        return switch(s.getClass().getName()){
            case "net.newworld.navigation.StructureRadarScreen","net.newworld.navigation.NavigationTerminalScreen" -> new Size(760,430);
            case "net.newworld.navigation.RouteComputerScreen" -> new Size(560,480);
            case "net.newworld.mining.MiningTerminalScreen" -> new Size(620,300);
            case "net.newworld.mining.MiningModuleScreen" -> new Size(540,270);
            case "net.newworld.core.RoomControllerScreen","net.newworld.network.FENetworkNodeScreen" -> new Size(560,320);
            default -> null;
        };
    }
    public static double pointer(Screen s,double v,int axis){
        Size a=size(s);
        double pivot=(axis==0?s.width:s.height)/2.0;
        return (v-pivot)/fit(s,a.w,a.h)+pivot;
    }
    public static void begin(Screen s,GuiGraphics g){
        Size a=size(s);
        g.fill(0,0,s.width,s.height,0x8f020a10);
        push(s,g,fit(s,a.w,a.h));
    }
    public static void end(Screen s,GuiGraphics g,int mx,int my){
        Size a=size(s);
        int x=(s.width-a.w)/2,y=(s.height-a.h)/2;
        // Draw only the outside rim. Never cover slots or the filter dialog.
        rim(g,x,y,a.w,a.h,home(a.w,a.h,mx-x,my-y));
        g.pose().popPose();
    }
    private static void rim(GuiGraphics g,int x,int y,int w,int h,boolean hot){
        box(g,x-13,y-8,w+26,8,0xff142936);box(g,x-13,y+h,w+26,8,0xff142936);
        box(g,x-15,y-5,15,h+10,0xff142936);box(g,x+w,y-5,15,h+10,0xff142936);
        box(g,x-13,y-9,w+26,1,0xff5a7888);box(g,x-13,y+h+8,w+26,1,0xff5a7888);
        box(g,x-16,y-5,1,h+10,0xff5a7888);box(g,x+w+15,y-5,1,h+10,0xff5a7888);
        for(int i=-2;i<=2;i++)box(g,x-10,y+h/2+i*5,5,2,0xff527080);
        box(g,x+9,y-8,34,2,MINT);box(g,x+46,y-8,5,2,MINT);
        box(g,x+w/2-18,y-6,36,3,LINE);box(g,x+w/2-2,y-6,4,3,MINT);
        box(g,x+w-42,y+h+6,30,2,MINT);
        key(g,x+w,y+h/2,MINT,hot);
    }
    // DWM keeps its own texture, widget geometry and native screen handlers.
    private static Size shipPanel(Screen s){
        if(!s.getClass().getName().startsWith("net.drgmes.dwm.blocks.tardis.")
                || !(s instanceof net.drgmes.dwm.utils.base.screens.IBaseScreen b))return null;
        var area=b.getBackgroundSize();
        if(area.x<94 || area.y<60 || area.x+32>s.width || area.y>s.height)return null;
        return new Size(area.x,area.y);
    }
    @SubscribeEvent public static void shipRim(ScreenEvent.Render.Post e){
        var s=e.getScreen();
        var a=shipPanel(s);
        if(a==null)return;
        int x=(s.width-a.w)/2,y=(s.height-a.h)/2;
        rim(e.getGuiGraphics(),x,y,a.w,a.h,home(a.w,a.h,e.getMouseX()-x,e.getMouseY()-y));
    }
    @SubscribeEvent public static void homeKey(ScreenEvent.MouseButtonPressed.Pre e){
        var s=e.getScreen();
        if(e.getButton()!=0)return;
        var a=size(s);
        boolean scale=a!=null;
        if(!scale)a=shipPanel(s);
        if(a==null)return;
        int x=(int)(scale?pointer(s,e.getMouseX(),0):e.getMouseX())-(s.width-a.w)/2;
        int y=(int)(scale?pointer(s,e.getMouseY(),1):e.getMouseY())-(s.height-a.h)/2;
        if(!home(a.w,a.h,x,y))return;
        e.setCanceled(true);
        if(s instanceof AbstractContainerScreen<?> c && !c.getMenu().getCarried().isEmpty())return;
        homeScreen(s);
    }
}
