package net.newworld.player;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import static net.newworld.player.TabletFrame.*;

@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public class DeckScreen extends AbstractContainerScreen<DeckMenu>{
    @SubscribeEvent public static void register(RegisterMenuScreensEvent e){e.register(DeckMenu.type,DeckScreen::new);}
    private EditBox edit;
    private boolean filled,upgrades;
    private int selected=-1;
    private Button overview,modules,mode;
    private Button action,prev,next;
    private final Button[] row=new Button[4];
    public DeckScreen(DeckMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=296;imageHeight=206;
    }
    private Button add(String name,int x,int y,int width,Button.OnPress press){
        return addRenderableWidget(TabletFrame.button(Button.builder(Component.literal(name),press)
            .bounds(leftPos+x,topPos+y,width,19)));
    }
    private void send(int id){
        if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    @Override protected void init(){
        super.init();
        add("×",258,9,25,b->onClose());
        if(menu.kind.equals("bank")){
            overview=add("Genel bakış",14,37,132,b->{upgrades=false;selected=-1;});
            modules=add("Yükseltmeler",150,37,132,b->{upgrades=true;selected=-1;});
            action=add("Kalıcı işle",189,162,92,b->{
                if(selected>=0)send(80+selected);
                selected=-1;
            });
            update();return;
        }
        if(menu.kind.equals("aux")||menu.kind.equals("mine")){
            action=add("",15,171,128,b->send(1));
            mode=add("",149,171,132,b->send(2));
            update();return;
        }
        if(menu.kind.equals("list")){
            for(int i=0;i<4;i++){
                int n=i;
                row[i]=add("",16,39+i*22,264,b->send(10+menu.view.getInt("start")+n));
            }
            prev=add("‹",16,172,36,b->send(1));next=add("›",56,172,36,b->send(2));
            action=add("Geçişi onayla",116,172,164,b->send(3));
        }else{
            if(menu.kind.equals("stop")){
                edit=new EditBox(font,leftPos+18,topPos+96,158,18,Component.literal("Oda adı"));
                edit.setMaxLength(24);edit.setHint(Component.literal("Oda adı"));
                filled=false;addRenderableWidget(edit);
                add("Kaydet",182,95,98,b->PacketDistributor.sendToServer(new DeckMenu.Rename(menu.containerId,edit.getValue())));
            }
            action=add("",16,172,264,b->{
                int page=menu.view.getInt("page");
                if(page>0){onClose();minecraft.setScreen(new PlayerShipScreen(page,false));}
                else send(1);
            });
        }
        update();
    }
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0 && home(imageWidth,imageHeight,(int)x-leftPos,(int)y-topPos)){
            homeScreen(this);return true;
        }
        if(button==0&&upgrades){
            int hit=slotAt((int)x-leftPos,(int)y-topPos);
            if(hit>=0){
                int i=hit/8;
                selected=menu.view.getInt("s"+i+(hit%8))<menu.view.getInt("mk"+i)?hit:-1;
                update();
                return true;
            }
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(edit!=null && edit.isFocused() && key!=256)return edit.keyPressed(key,scan,mods)||edit.canConsumeInput();
        return super.keyPressed(key,scan,mods);
    }
    private void update(){
        var v=menu.view;
        if(menu.kind.equals("bank")){
            overview.setMessage(Component.literal(upgrades?"Genel bakış":"• Genel bakış"));
            modules.setMessage(Component.literal(upgrades?"• Yükseltmeler":"Yükseltmeler"));
            int i=selected/8;
            if(selected>=0&&v.getInt("s"+i+(selected%8))>=v.getInt("mk"+i))selected=-1;
            action.visible=upgrades;
            action.active=selected>=0&&v.getBoolean("idle")&&v.getInt("stock"+i)>0&&"Hazır".equals(v.getString("info"+i));
            return;
        }
        if(menu.kind.equals("aux")||menu.kind.equals("mine")){
            action.setMessage(Component.literal(v.getString("button")));
            action.active=!v.getBoolean("locked");
            mode.setMessage(Component.literal(v.getString("mode")));
            mode.visible=!v.getString("mode").isBlank();
            return;
        }
        if(menu.kind.equals("list")){
            for(int i=0;i<4;i++){
                String name=v.getString("row"+i);
                row[i].visible=!name.isEmpty();
                row[i].setMessage(Component.literal((name.equals(v.getString("target"))?"›  ":"")+name));
            }
            prev.active=v.getInt("start")>0;next.active=v.getInt("start")+4<v.getInt("total");
            action.active=v.contains("target");
        }else{
            action.visible=!v.getString("button").isEmpty();
            action.setMessage(Component.literal(v.getString("button")));
            if(edit!=null&&!filled&&v.contains("name")){filled=true;edit.setValue(v.getString("name"));}
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float dt,int mx,int my){
        update();
        int x=leftPos,y=topPos;
        var v=menu.view;
        frame(g,x,y,imageWidth,imageHeight,MINT,home(imageWidth,imageHeight,mx-x,my-y));
        box(g,x,y,imageWidth,imageHeight,BG);
        box(g,x,y,imageWidth,34,DEEP);
        TabletFrame.title(g,font,v.getString("title"),x+16,y+15,231,INK);
        if(menu.kind.equals("bank")){
            if(upgrades)grid(g,x,y,mx-x,my-y);
            else readout(g,x,y,66,v.getBoolean("idle")?"İniş tamam   /   Bakım açık":"Seyir   /   Bakım kilitli");
            return;
        }
        if(menu.kind.equals("aux")||menu.kind.equals("mine")){
            readout(g,x,y,41,v.getString("hint").isBlank()?v.getString("note"):v.getString("hint"));return;
        }
        if(menu.kind.equals("list")){
            if(v.getInt("total")==0){
                TabletFrame.title(g,font,"Açık nokta yok.",x+18,y+55,260,INK);
                TabletFrame.title(g,font,"Tanık ile oda geri alma bloğuna tıkla.",x+18,y+74,260,SUB);
            }
            TabletFrame.title(g,font,v.getString("cost"),x+16,y+130,264,MINT);
        }else{
            round(g,x+14,y+40,268,86,DEEP);
            for(int i=0;i<3;i++)TabletFrame.title(g,font,v.getString("abc".substring(i,i+1)),x+20,y+51+i*23,256,i==0?INK:SUB);
        }
        TabletFrame.title(g,font,v.getString("hint"),x+16,y+142,264,GOLD);
        TabletFrame.title(g,font,v.getBoolean("demo")?"SERGİ   /   Enerji bedeli uygulanmaz":"TANIK   /   Gemi içi bağlantı",x+16,y+155,264,BLUE);
    }

    private void readout(GuiGraphics g,int x,int y,int top,String footer){
        var v=menu.view;
        int pct=v.getInt("pct");
        round(g,x+14,y+top,268,40,CARD);
        TabletFrame.title(g,font,v.getString("status"),x+22,y+top+8,210,INK);
        String n="%"+pct;
        g.drawString(font,n,x+273-font.width(n),y+top+8,MINT,false);
        for(int i=0;i<25;i++){
            int xx=x+23+10*i;
            box(g,xx,y+top+25,8,6,LINE);
            int fill=Math.clamp((pct-4*i)*2,0,8);
            if(fill>0)box(g,xx,y+top+25,fill,6,MINT);
        }
        for(int i=1;i<=3;i++){
            int yy=y+top+33+i*16;
            box(g,x+18,yy+1,2,6,i==1?GOLD:BLUE);
            TabletFrame.title(g,font,v.getString("line"+i),x+26,yy,254,i==1?INK:SUB);
        }
        box(g,x+16,y+top+98,264,1,LINE);
        TabletFrame.title(g,font,footer,x+17,y+top+106,263,GOLD);
    }
    private int slotAt(int x,int y){
        if(x<107||x>=251||y<61)return -1;
        int i=(y-61)/20,j=(x-107)/18;
        return i<menu.view.getInt("size")&&j<menu.view.getInt("max"+i)&&(y-61)%20<17&&(x-107)%18<16?8*i+j:-1;
    }
    private void grid(GuiGraphics g,int x,int y,int mx,int my){
        var v=menu.view;
        int hover=slotAt(mx,my),rows=v.getInt("size");
        int focus=hover>=0?hover:selected;
        String hint=v.getString("hint");
        String help="Yuva seç. İşlem kalıcıdır.";
        if(!v.getBoolean("idle"))help="Bakım için inişi bekle.";
        for(int i=0;i<rows;i++){
            int top=y+61+i*20,k=v.getInt("mk"+i),max=v.getInt("max"+i),n=v.getInt("count"+i);
            var stack=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                net.minecraft.resources.ResourceLocation.parse(v.getString("part"+i))).getDefaultInstance();
            String info=v.getString("info"+i);
            boolean locked=!info.equals("Hazır")&&!info.equals("Tamamlandı");
            round(g,x+12,top-1,271,19,focus>=0&&focus/8==i?LINE:CARD);
            g.renderItem(stack,x+13,top);
            TabletFrame.title(g,font,v.getString("label"+i),x+31,top+4,rows==5?74:55,INK);
            if(rows!=5)TabletFrame.title(g,font,"MK"+k,x+87,top+4,20,BLUE);
            for(int j=0;j<max;j++){
                int id=i*8+j,left=x+107+j*18;
                int mk=v.getInt("s"+i+j);
                boolean full=mk>=k;
                int color=id==selected?GOLD:id==hover?INK:full?MINT:locked?0xff8b6742:0xff386373;
                box(g,left,top,16,17,color);
                box(g,left+1,top+1,14,15,full?0xff165054:BG);
                if(full){
                    box(g,left+4,top+5,8,7,mk>k?GOLD:MINT);
                    box(g,left+6,top+7,4,3,DEEP);
                }else g.drawCenteredString(font,locked?"·":"+",left+8,top+4,color);
            }
            TabletFrame.title(g,font,n+"/"+max,x+257,top+4,24,locked?GOLD:n==max?MINT:INK);
            if(focus>=0&&focus/8==i){
                if(locked)help="Araştırma • "+info;
                else if(v.getInt("s"+i+(focus%8))>=k)help="İşlenmiş • Sökülemez";
                else if(v.getBoolean("idle"))help="Çantada "+v.getInt("stock"+i)+"  /  1 adet kalıcı";
                if(hint.isEmpty())hint=stack.getHoverName().getString()+"   •   "+info;
            }
        }
        TabletFrame.title(g,font,help,x+15,y+170,170,GOLD);
        TabletFrame.title(g,font,hint.isEmpty()?"Çantandaki uygun parça kullanılır.":hint,x+15,y+184,264,SUB);
    }
}
