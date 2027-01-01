package net.newworld.player;

import java.util.*;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;
import static net.newworld.player.TabletFrame.*;

/** Select a fixed server entry. The client never provides costs, inventory slots or output. */
final class GalleyPanel {
    static final String[] TABS={"Kumanya","Ocak","Tencere","Hazırlık","Kesim"};
    private final DeckMenu menu;
    private final DeckScreen owner;
    record Icon(ItemStack item,Rect2i bounds){}
    private final List<Icon> targets=new ArrayList<>();
    private final ItemStack water=PotionContents.createItemStack(Items.POTION,Potions.WATER);
    Icon iconAt(double mx,double my){
        for(var icon:targets)if(icon.bounds.contains((int)mx,(int)my))return icon;
        return null;
    }
    // JEI expects absolute GUI coordinates. Use the same pivot and scale as the tablet.
    private void icon(ItemStack stack,int x,int y){
        ui.g.renderItem(stack,x,y);
        float k=fit(owner,WIDTH,HEIGHT);
        int left=Math.round(owner.width/2f+((owner.width-WIDTH)/2+x-owner.width/2f)*k);
        int top=Math.round(owner.height/2f+((owner.height-HEIGHT)/2+y-owner.height/2f)*k);
        int size=Math.round(k*16);
        targets.add(new Icon(stack,new Rect2i(left,top,size,size)));
    }
    private final Tanik ui;
    private final IntConsumer send;
    private final Map<String,ItemStack> icons=new HashMap<>();
    private int tab,page;
    private CompoundTag v;
    private ListTag book;
    GalleyPanel(DeckScreen screen,DeckMenu menu,IntConsumer send){
        owner=screen;this.menu=menu;ui=new Tanik(screen);this.send=send;
    }
    boolean click(double x,double y,int b){return ui.click(x,y,b);}
    private List<Integer> visible(){
        var ids=new ArrayList<Integer>();
        if(menu.garden()){
            for(int i=0;i<Hydroponics.CROPS.size();i++)ids.add(i);
        }else for(int i=0;i<book.size()&&i<Galley.BOOK.size();i++)
            if(Galley.BOOK.get(i).tab()==tab&&!book.getString(i).isEmpty())ids.add(i);
        return ids;
    }
    private void open(int section,int n){
        tab=section;page=n;
        var list=visible();
        if(list.size()>page*6)send.accept(Galley.SELECT+list.get(page*6));
    }
    private ItemStack stack(String key){return key.isEmpty()?ItemStack.EMPTY:icons.computeIfAbsent(key,Galley::item);}
    private ItemStack output(int i){
        return stack(menu.garden()?Hydroponics.CROPS.get(i).produce():book.getString(i));
    }
    private static String time(long seconds){return seconds/60+":"+(seconds%60<10?"0":"")+seconds%60;}
    void render(GuiGraphics g,int x,int y){
        targets.clear();
        v=menu.view;boolean garden=menu.garden();
        book=v.getList("book",Tag.TAG_STRING);
        ui.start(g,x,y,4,garden?"HİDROPONİK TARIM":"GEMİ MUTFAĞI",
            garden?"Etkin tepsi   "+v.getInt("active")+" / "+Hydroponics.LIMIT:"Çanta veya G/Ç • AE2");
        try{
            if(!v.contains("selected"))return;
            boolean growing=garden&&v.getInt("stage")>0;
            int sel=growing?v.getInt("crop"):v.getInt("selected");
            if(garden){
                ui.text(growing?"EKİLİ ÜRÜN":"EKİM SEÇİMİ",16,50,200,MINT);
                boolean lit=v.getBoolean("lit");
                ui.text(lit?"Yetiştirme ışığı bağlı":"Yetiştirme ışığı yok",235,50,280,lit?MINT:CORAL);
                if(growing)page=sel/6;
            }else ui.tabs(TABS,tab,i->open(i,0));
            var ids=visible();
            int pages=Math.max(1,(ids.size()+5)/6);
            page=Math.min(page,pages-1);
            boolean shown=false;
            for(int j=0;j<6&&page*6+j<ids.size();j++){
                int i=ids.get(page*6+j),top=76+26*j;
                var value=output(i);
                boolean marked=i==sel;
                shown|=marked;
                ui.button(15,top,199,23,"",MINT,growing?null:()->send.accept(Galley.SELECT+i));
                if(marked)box(g,15,top+2,3,19,MINT);
                icon(value,22,top+3);
                ui.text(value.getHoverName().getString(),44,top+8,165,marked?MINT:growing?SUB:INK);
            }
            ui.button(15,238,60,22,"‹ Geri",INK,page==0||growing?null:()->open(tab,page-1));
            ui.mid((page+1)+" / "+pages,76,245,77,SUB);
            ui.button(154,238,60,22,"İleri ›",INK,page+1>=pages||growing?null:()->open(tab,page+1));
            if(!shown){
                ui.empty(224,110,300,4,"Seçim bekleniyor","Listeden bir satır seç.");
                return;
            }
            ui.panel(224,76,300,153);
            var value=output(sel);
            icon(value,233,81);
            ui.text((garden?"":v.getInt("amount")+" × ")+value.getHoverName().getString(),254,85,196,INK);
            int cost=garden?Hydroponics.CROPS.get(sel).fe():v.getInt("cost");
            ui.text(cost+" FE",455,85,66,GOLD);
            if(garden)bed(sel);else meal();
            int action=Galley.PREPARE+v.getInt("selected");
            ui.button(224,236,143,24,garden?(growing?(v.getInt("stage")==3?"Hasat et":"Büyüyor"):"Ekim yap"):"Hazırla",
                MINT,v.getBoolean("can")?()->send.accept(action):null);
            ui.button(371,236,153,24,garden?"G/Ç • Otomasyon":"G/Ç • Bu tarifi seç",GOLD,()->send.accept(240));
            ui.text(v.getString("hint"),16,275,506,v.getBoolean("can")?MINT:GOLD);
        }finally{ui.end();}
    }
    private void ingredient(int x,int y,ItemStack s,String label,boolean ok,String note){
        if(!s.isEmpty())icon(s,x,y);
        ui.text(label,x+18,y+4,73,ok?MINT:CORAL);
        if(ui.over(x,y,92,17))ui.tooltip=label+(ok?"  •  Var":"  •  Eksik")+note;
    }
    private void bed(int sel){
        var crop=Hydroponics.CROPS.get(sel);
        int n=v.getInt("stage");
        var seed=stack(crop.seed());
        if(n==0){
            ui.text("Birer adet gerekli",234,111,275,SUB);
            ingredient(234,130,seed,seed.getHoverName().getString(),v.getBoolean("seed"),"");
            ingredient(330,130,water,"Su şişesi",v.getBoolean("water"),"");
            ingredient(426,130,stack("bone_meal"),"Kemik tozu",v.getBoolean("bone"),"");
        }else{
            ui.text(n==3?"Hasada hazır":"Büyüme  "+n+" / 2     •     Kalan  "+time(v.getLong("left")),234,115,280,MINT);
            ui.meter(234,137,279,n==3?100:(int)(100-100*v.getLong("left")/(crop.minutes()*60)),MINT);
        }
        ui.text("Süre  "+crop.minutes()+" dk    /    İki aşamada "+crop.fe()/2+" FE",234,161,280,SUB);
        ui.text("Hasat   1 ürün + 1 ekimlik",234,183,280,INK);
        ui.text("Hasada kadar bir tepsi ayrılır.",234,204,280,SUB);
    }
    private void meal(){
        var rows=v.getList("needs",Tag.TAG_COMPOUND);
        for(int i=0;i<rows.size();i++){
            var r=rows.getCompound(i);
            var s=stack(r.getString("item"));
            int other=r.getInt("alternatives");
            String note=r.getBoolean("knife")?"  •  Bir dayanıklılık harcar":other>0?"  •  "+other+" alternatif":"";
            ingredient(234+i%3*96,104+i/3*19,s,s.isEmpty()?"Malzeme":s.getHoverName().getString(),r.getBoolean("ok"),note);
        }
        int[] a=v.getIntArray("before"),b=v.getIntArray("after");
        if(a.length!=5||b.length!=5){
            ui.text(tab==4?"Bıçağın bir dayanıklılığı kullanılır.":"Hazırlık malzemesi veya servis ürünü",234,188,278,SUB);
            return;
        }
        int t=v.getInt("tier");
        ui.text(t==0?"Bir porsiyon sonrası":"Bir porsiyon   /   Denge "+(t==2?"II":"I")+"   "+time(v.getInt("duration")),234,166,277,t==0?SUB:GOLD);
        for(int i=0;i<5;i++){
            int x=234+56*i;
            ui.text(i==0?"Karb.":ProvisionRules.TR[i],x,182,53,SUB);
            ui.text(a[i]+"›"+b[i],x,197,53,b[i]>a[i]?MINT:INK);
            ui.meter(x,211,48,b[i],b[i]>=60?MINT:b[i]<=25?CORAL:GOLD);
        }
    }
}
