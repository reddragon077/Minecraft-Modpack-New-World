package net.newworld.player;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import static net.newworld.player.TabletFrame.*;

/** One tablet coordinate system. Buttons and their hit rectangles are emitted together. */
final class Tanik {
    private record Target(int x,int y,int w,int h,Runnable act){
        boolean hit(int a,int b){return a>=x&&b>=y&&a<x+w&&b<y+h;}
    }
    private final List<Target> controls=new ArrayList<>();
    private final Screen owner;
    final Font f=Minecraft.getInstance().font;
    GuiGraphics g;
    int mx,my;
    String tooltip;
    Tanik(Screen owner){this.owner=owner;}
    private int x(double x){return local(x,owner.width,fit(owner,WIDTH,HEIGHT))-(owner.width-WIDTH)/2;}
    private int y(double y){return local(y,owner.height,fit(owner,WIDTH,HEIGHT))-(owner.height-HEIGHT)/2;}
    boolean click(double x,double y,int b){
        if(b!=0)return false;
        int u=x(x),v=y(y);
        if(home(WIDTH,HEIGHT,u,v)){homeScreen(owner);return true;}
        for(var hit:controls)if(hit.hit(u,v)){
            controls.clear();hit.act.run();return true;
        }
        return false;
    }
    void start(GuiGraphics graphics,int mouseX,int mouseY,int icon,String name,String detail){
        controls.clear();tooltip=null;
        g=graphics;mx=x(mouseX);my=y(mouseY);
        push(owner,g,fit(owner,WIDTH,HEIGHT));
        g.pose().translate((owner.width-WIDTH)/2,(owner.height-HEIGHT)/2,0);
        frame(g,0,0,WIDTH,HEIGHT,MINT,home(WIDTH,HEIGHT,mx,my));
        g.fillGradient(0,0,WIDTH,HEIGHT,0xff102a39,BG);
        box(g,0,0,WIDTH,34,BG);
        TabletHome.icon(g,16,8,icon,MINT);
        text("T A N I K    /    "+name,44,13,277,INK);
        text(detail,326,13,169,MINT);
        button(501,5,25,24,"×",CORAL,owner::onClose);
    }
    void end(){
        if(tooltip!=null){
            int w=Math.min(508,f.width(tooltip)+16),x=Math.clamp(mx-w/2,10,530-w),y=my>246?my-24:my+14;
            g.pose().pushPose();g.pose().translate(0,0,300);
            round(g,x,y,w,20,LINE);round(g,x+1,y+1,w-2,18,BG);
            title(g,f,tooltip,x+8,y+6,w-16,INK);
            g.pose().popPose();
        }
        g.pose().popPose();g=null;
    }
    boolean over(int x,int y,int w,int h){return mx>=x&&my>=y&&mx<x+w&&my<y+h;}
    void text(String message,int x,int y,int width,int color){
        title(g,f,message,x,y,width,color);
        if(over(x,y,width,10)&&f.width(message)>width)tooltip=message;
    }
    void mid(String message,int x,int y,int width,int color){
        text(message,x+Math.max(0,(width-f.width(message))/2),y,width,color);
    }
    void panel(int x,int y,int w,int h){round(g,x,y,w,h,CARD);}
    void meter(int x,int y,int w,int pct,int c){
        box(g,x,y,w,4,LINE);int v=Math.clamp(pct,0,100)*w/100;
        if(v>0)box(g,x,y,v,4,c);
    }
    void metric(int x,int y,int w,String label,String value,int tint){
        panel(x,y,w,44);box(g,x+7,y+9,2,26,tint);
        text(label,x+15,y+9,w-22,SUB);text(value,x+15,y+25,w-22,INK);
    }
    void button(int x,int y,int w,int h,String label,int tint,Runnable action){
        boolean hot=action!=null&&over(x,y,w,h);
        if(action!=null)controls.add(new Target(x,y,w,h,action));
        round(g,x,y,w,h,hot?0xff26576a:action==null?DEEP:0xff193d4c);
        mid(label,x+3,y+(h-8)/2,w-6,action==null?0xff718b99:hot?INK:tint);
        if(hot)box(g,x+4,y+h-2,w-8,2,tint);
    }
    void tabs(String[] names,int selected,java.util.function.IntConsumer onChange){
        for(int i=0;i<names.length;i++){
            int x=15+516*i/names.length,w=516*(i+1)/names.length-x+9,id=i;
            button(x,44,w,24,names[i],i==selected?MINT:INK,()->onChange.accept(id));
            if(i==selected)box(g,x+4,66,w-8,2,MINT);
        }
    }
    void starfield(int x,int y,int w,int h){
        round(g,x,y,w,h,0xff143345);
        for(int j=0;j<w/4;j++)box(g,x+4+(j*89)%(w-8),y+4+(j*61)%(h-8),1,1,j%4==0?0xff648e99:0xff2c5362);
    }
    void empty(int x,int y,int w,int icon,String heading,String note){
        starfield(x,y,w,99);
        TabletHome.icon(g,x+w/2-9,y+15,icon,BLUE);
        mid(heading,x+8,y+47,w-16,INK);
        mid(note,x+8,y+68,w-16,SUB);
    }
    void upgrades(boolean nav,int[] levels,String[] effects,boolean edit,java.util.function.BiConsumer<Integer,Boolean> change){
        String[] labels=nav?new String[]{"Menzil","Tarama hızı","Hassasiyet","Rota işlemcisi","Enerji verimi"}:
                new String[]{"Kazı alanı","Çıkarma hızı","Enerji verimi","Servet","Damar kazısı"};
        text("Bileşen",24,83,105,SUB);text("Kademe",165,83,95,SUB);
        text("Etkin değer",269,83,124,SUB);text("Çanta",389,83,46,SUB);
        var player=Minecraft.getInstance().player;
        for(int i=0;i<5;i++){
            int y=100+i*33,id=i,l=levels[i];
            var item=MachineParts.item(MachineParts.part(nav,i));
            int stock=player.getInventory().countItem(item);
            panel(15,y,510,29);g.renderItem(item.getDefaultInstance(),24,y+6);
            if(over(19,y,135,29))tooltip=item.getDescription().getString();
            text(labels[i],49,y+10,106,INK);
            for(int j=0;j<3;j++)round(g,165+j*18,y+10,15,9,l>j?MINT:LINE);
            text(l+" / 3",226,y+10,42,INK);
            text(effects[i],269,y+10,117,BLUE);mid(""+stock,384,y+10,37,stock>0?INK:SUB);
            button(438,y+4,35,21,"−",GOLD,edit&&l>0?()->change.accept(id,false):null);
            button(480,y+4,35,21,"+",MINT,edit&&l<3&&(stock>0||player.isCreative())?()->change.accept(id,true):null);
        }
        text(edit?"Parçanın adını görmek için simgesine gel.   + Tak    − Çıkar":"Bakım için inişi tamamla ve işlemi durdur.",16,278,507,edit?SUB:GOLD);
    }
}
