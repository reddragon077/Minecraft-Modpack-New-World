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
    private boolean filled;
    private MachinePanel machine;
    private HelmPanel helm;
    private GalleyPanel galley;
    GalleyPanel.Icon galleyIcon(double mx,double my){
        return galley==null?null:galley.iconAt(mx,my);
    }
    private Button action,prev,next;
    private final Button[] row=new Button[4];
    public DeckScreen(DeckMenu menu,Inventory inv,Component title){
        super(menu,inv,title);
        if(menu.kind.equals("galley_hob")||menu.garden()){
            imageWidth=WIDTH;imageHeight=HEIGHT;
            galley=new GalleyPanel(this,menu,this::send);
        }else if(menu.kind.equals("helm")||menu.kind.equals("recovery")||menu.kind.equals("echo")){
            imageWidth=WIDTH;imageHeight=HEIGHT;
            helm=new HelmPanel(this,menu,this::send);
        }else if(menu.kind.equals("bank")||menu.kind.equals("aux")||menu.kind.equals("mine")){
            imageWidth=WIDTH;imageHeight=HEIGHT;
            machine=new MachinePanel(this,menu,this::send);
        }else{imageWidth=296;imageHeight=206;}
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
        if(machine!=null||helm!=null||galley!=null)return;
        add("×",258,9,25,b->onClose());
        if(java.util.Set.of("galley_sink","med_arm","med_chair","rinse_column","rinse_jet").contains(menu.kind))
            add("G/Ç",218,9,36,b->send(240));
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
        if(galley!=null)return galley.click(x,y,button);
        if(helm!=null)return helm.click(x,y,button);
        if(machine!=null)return machine.click(x,y,button);
        if(button==0 && home(imageWidth,imageHeight,(int)x-leftPos,(int)y-topPos)){
            homeScreen(this);return true;
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(edit!=null && edit.isFocused() && key!=256)return edit.keyPressed(key,scan,mods)||edit.canConsumeInput();
        return super.keyPressed(key,scan,mods);
    }
    private void update(){
        var v=menu.view;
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

    @Override public void render(GuiGraphics g,int x,int y,float dt){
        if(machine==null&&helm==null&&galley==null){super.render(g,x,y,dt);return;}
        renderBlurredBackground(dt);
        g.fill(0,0,width,height,0x95020910);
        if(galley!=null)galley.render(g,x,y);
        else if(helm!=null)helm.render(g,x,y);else machine.render(g,x,y);
    }
}
