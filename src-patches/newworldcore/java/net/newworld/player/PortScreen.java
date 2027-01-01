package net.newworld.player;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import static net.newworld.player.TabletFrame.*;

@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class PortScreen extends AbstractContainerScreen<PortMenu>{
    static final String[] SIDE={"Alt","Üst","Kuzey","Güney","Batı","Doğu"};
    static final String[] MODE={"Giriş ve çıkış","Giriş","Ürün","İade","Kapalı"};
    static final int[] TINT={MINT,BLUE,GOLD,0xffc796ff,SUB};
    @SubscribeEvent public static void register(RegisterMenuScreensEvent e){e.register(PortMenu.type,PortScreen::new);}
    PortScreen(PortMenu menu,Inventory inv,Component name){
        super(menu,inv,name);imageWidth=236;imageHeight=218;
    }
    private int hit(int x,int y){
        x-=leftPos;y-=topPos;
        if(x>=162&&x<228&&y>=5&&y<23&&!menu.archive&&!menu.supply)return 6;
        if(x>=10&&x<226&&y>=105&&y<123)return (x-10)/36;
        return -1;
    }
    @Override public boolean mouseClicked(double x,double y,int b){
        int i=hit((int)x,(int)y);
        if(b==0&&i>=0&&minecraft.gameMode!=null){
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,i);return true;
        }
        return super.mouseClicked(x,y,b);
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float dt,int x,int y){
        int l=leftPos,t=topPos;
        int hit=hit(x,y);
        boolean small=menu.count==3;
        boolean on=menu.data.get(6)>0;
        box(g,l-1,t-1,238,220,LINE);box(g,l,t,236,218,BG);
        box(g,l,t,236,27,DEEP);box(g,l,t,3,27,MINT);
        TabletFrame.title(g,font,"G/Ç  /  "+title.getString(),l+10,t+10,149,INK);
        int state=menu.archive||menu.supply?BLUE:on?MINT:GOLD;
        box(g,l+162,t+5,66,18,hit==6?LINE:CARD);
        g.drawCenteredString(font,menu.archive||menu.supply?"İkmal":on?"Oto açık":"Durdu",l+195,t+10,state);
        g.drawString(font,"Girdi",l+(small?29:13),t+31,BLUE,false);
        if(!menu.archive){
            g.drawString(font,small?"Kart":"Ürün",l+(small?106:90),t+31,GOLD,false);
            g.drawString(font,small?"Ürün":"İade",l+(small?182:166),t+31,small?GOLD:TINT[3],false);
        }
        for(int i=0;i<menu.slots.size();i++){
            var s=menu.slots.get(i);
            if(!s.isActive())continue;
            int c=i>=menu.count?LINE:small?(i==2?GOLD:BLUE):i<9?BLUE:i<15?GOLD:TINT[3];
            box(g,l+s.x-1,t+s.y-1,18,18,c);box(g,l+s.x,t+s.y,16,16,DEEP);
        }
        TabletFrame.title(g,font,menu.status,l+11,t+125,214,SUB);
        if(menu.archive)TabletFrame.title(g,font,"Hedefi seyir panelinden seç.",l+68,t+69,160,SUB);
        for(int i=0;i<6;i++){
            int a=l+10+36*i;
            box(g,a,t+105,34,17,hit==i?LINE:CARD);
            box(g,a,t+121,34,2,TINT[menu.data.get(i)]);
            g.drawCenteredString(font,SIDE[i],a+17,t+109,INK);
        }
    }
    @Override public void render(GuiGraphics g,int x,int y,float dt){
        super.render(g,x,y,dt);renderTooltip(g,x,y);
        int i=hit(x,y);
        if(y>=topPos+124&&y<topPos+134&&font.width(menu.status)>214)
            g.renderTooltip(font,font.split(Component.literal(menu.status),195),x,y);
        if(i>=0)g.renderTooltip(font,Component.literal(i==6?"Otomatik işlemi aç veya durdur":
            SIDE[i]+" • "+MODE[menu.data.get(i)]+" • Tıkla ve değiştir"),x,y);
    }
}
