package net.newworld.player;

import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.newworld.mining.MiningVeinRuntime;
import static net.newworld.player.TabletFrame.*;

/** A physical controller keeps its menu/session while the user changes tablet pages. */
final class MachinePanel {
    private static final String[] TABS={"Genel bakış","Yükseltmeler"};
    private static final String[] BANK_TABS={"Genel bakış","Yükseltmeler","Bakım"};
    private static final Locale TR=Locale.forLanguageTag("tr");
    private final DeckMenu menu;
    private final IntConsumer send;
    private final Tanik ui;
    private int page,selected=-1,selectedTier;
    MachinePanel(DeckScreen screen,DeckMenu menu,IntConsumer send){
        this.menu=menu;this.ui=new Tanik(screen);this.send=send;
    }
    boolean click(double x,double y,int b){return ui.click(x,y,b);}
    void render(GuiGraphics g,int x,int y){
        var v=menu.view;
        String device=v.getString("device");
        String title=v.getString("title").toUpperCase(TR);
        String[] tabs=menu.kind.equals("bank")?BANK_TABS:TABS;
        ui.start(g,x,y,device.equals("MINING")?5:0,title,tabs[page]);
        try{
            ui.tabs(tabs,page,id->{page=id;selected=-1;});
            if(title.isBlank()){ui.empty(15,115,510,0,"Bağlantı kuruluyor","Gemi verileri bekleniyor.");return;}
            if(page==0){overview(v);return;}
            if(page==2){service(v);return;}
            switch(device){
                case "ARC" -> arc(v);
                case "SHIELD","GRAVITY" -> coils(v);
                case "MINING" -> mining(v);
                default -> bank(v);
            }
        }finally{ui.end();}
    }
    private void overview(CompoundTag v){
        ui.starfield(15,80,510,60);
        int pct=v.getInt("pct");
        ui.text(v.getString("status"),29,92,420,INK);
        ui.text("%"+pct,477,92,44,MINT);
        for(int i=0;i<50;i++){
            box(ui.g,31+i*10-10,116,8,7,LINE);
            int n=Math.clamp((pct-2*i)*4,0,8);
            if(n>0)box(ui.g,21+i*10,116,n,7,MINT);
        }
        for(int j=1;j<=3;j++){
            int y=148+31*(j-1);
            ui.panel(15,y,510,26);
            ui.text("0"+j,26,y+9,19,j==1?MINT:BLUE);
            ui.text(v.getString("line"+j),53,y+9,458,INK);
        }
        String hint=v.getString("hint");
        if(menu.kind.equals("bank")){
            ui.text(v.getInt("remaining")>0?"Motor testi sürüyor":v.getBoolean("idle")?"İniş tamamlandı   /   Bakım açık":"Seyir sürüyor   /   Bakım kilitli",18,253,330,MINT);
            ui.text(hint.isEmpty()?"Kalıcı parça eklemek için bir yuva seç.":hint,18,273,330,SUB);
            ui.button(357,258,168,25,"Yükseltmeler  ›",MINT,()->page=1);
        }else{
            ui.text(hint.isEmpty()?v.getString("note"):hint,16,244,506,GOLD);
            var mode=v.getString("mode");
            ui.button(15,263,mode.isBlank()?510:252,24,v.getString("button"),MINT,v.getBoolean("locked")?null:()->send.accept(1));
            if(!mode.isBlank())ui.button(273,263,252,24,mode,BLUE,()->send.accept(2));
        }
    }
    private void service(CompoundTag v){
        int left=v.getInt("remaining");
        boolean engine=v.getBoolean("engine"),armed=v.getBoolean("armedTest");
        ui.starfield(15,80,510,55);
        ui.text("DENETLEYİCİ   /   "+(left>0?"Test sürüyor":"Bağlı"),28,91,320,left>0?GOLD:MINT);
        String report=v.getString("report");
        ui.text(report.isEmpty()?"Kasa ile yuvaları denetle ve bağlantıyı doğrula.":report,28,112,335,INK);
        ui.button(374,92,137,30,"Kasayı denetle",BLUE,()->send.accept(MatrixService.CHECK));
        ui.panel(15,143,510,52);
        if(!engine){
            ui.text(v.getString("status"),28,154,484,MINT);
            ui.text("Güç ve sıçrama depoları denetim sırasında çalışmaya devam eder.",28,174,484,INK);
            ui.text("Kesinti testi için motor matrisini aç.",20,214,490,SUB);
            ui.button(15,244,510,31,"Genel bakış",MINT,()->page=0);
            return;
        }
        ui.text("HEDEF   /   "+HelmPanel.dimension(v.getString("target")),28,154,484,INK);
        ui.text(v.contains("need")?v.getString("need"):"Hedef bilgisi bekleniyor.",28,174,484,v.getBoolean("missing")?CORAL:MINT);
        boolean ready=v.getBoolean("parked");
        ui.text(left>0?"Motor "+left+" sn sonra yeniden bağlanacak.":ready?
            "Uçuş 12 sn kilitlenir. Paneli kapatsan da motor otomatik bağlanır.":
            "Test için inişi tamamla ve el frenini çek.",18,207,505,ready?INK:GOLD);
        if(armed){
            ui.button(15,228,180,30,"Vazgeç",INK,()->send.accept(MatrixService.RESUME));
            ui.button(205,228,320,30,"Kesintiyi onayla",GOLD,()->send.accept(MatrixService.START));
        }else if(left>0)ui.button(15,228,510,30,"Şimdi bağla",MINT,()->send.accept(MatrixService.RESUME));
        else ui.button(15,228,510,30,"Motor kesintisini sına",GOLD,ready?()->send.accept(MatrixService.ARM):null);
        ui.text(v.getString("hint"),18,273,504,SUB);
    }
    private void arc(CompoundTag v){
        int stage=v.getInt("stage");
        for(int i=0;i<7;i++){
            int y=79+i*26;
            ui.panel(15,y,510,23);
            ui.text("MK "+(i+1),26,y+7,62,i<=stage?MINT:SUB);
            ui.text(v.getString("step"+i),101,y+7,290,i<=stage?INK:SUB);
            ui.text(i==stage?"Mevcut":i<stage?"Açıldı":"Araştırma",410,y+7,102,i<=stage?MINT:GOLD);
        }
        ui.text(v.getBoolean("connected")?"Araştırmalar sırasıyla açılır. Üretim üst sınırı 100.000 FE/t.":"Önce genel bakıştan gemiye bağla.",16,274,508,SUB);
    }
    private void coils(CompoundTag v){
        int n=v.getInt("stage"),stock=v.getInt("stock");
        ui.metric(15,79,166,"Temel tüketim",v.getInt("base")+" FE/t",BLUE);
        ui.metric(187,79,166,"Tasarruf","%"+10*n,MINT);
        ui.metric(359,79,166,"Güncel tüketim",v.getInt("draw")+" FE/t",GOLD);
        var part=MachineParts.item("warp_efficiency_coil");
        ui.panel(15,131,510,76);
        ui.g.renderItem(part.getDefaultInstance(),28,148);
        ui.text(part.getDescription().getString(),53,151,223,INK);
        ui.text("Çantada "+stock+"   /   Gereken 1",28,178,240,SUB);
        for(int i=0;i<3;i++){
            int x=281+i*78;
            round(ui.g,x,146,68,43,i<n?0xff184f52:BG);
            ui.mid("0"+(i+1),x,154,68,SUB);ui.mid(i<n?"Takılı":"Boş",x,171,68,i<n?MINT:SUB);
        }
        ui.text("Her bobin, temel tüketimi %10 düşürür. İşlem kalıcıdır.",17,218,505,INK);
        String hint=!v.getBoolean("connected")?"Önce gemiye bağla.":!v.getBoolean("idle")?"Geminin inişini bekle.":
                n==3?"Tüm bobinler takılı.":stock==0&&!net.minecraft.client.Minecraft.getInstance().player.isCreative()?"Çantada bobin yok.":"";
        ui.text(hint.isEmpty()?v.getString("hint"):hint,17,271,321,GOLD);
        ui.button(358,262,167,25,"Bobini kalıcı işle",MINT,hint.isEmpty()?()->send.accept(3):null);
    }
    private void mining(CompoundTag v){
        int[] lv=new int[5];for(int i=0;i<5;i++)lv[i]=v.getInt("level"+i);
        int size=1+lv[0]*2;
        String[] fx={size+"×"+size+" bölge",String.format(TR,"%.2f sn",v.getLong("ticks")/20.0),
                v.getLong("cost")+" FE/blok","Servet "+lv[3],MiningVeinRuntime.blocksPerPulse(lv[4])+" blok/darbe"};
        ui.upgrades(false,lv,fx,v.getBoolean("idle"),(i,add)->send.accept(10+2*i+(add?0:1)));
        if(!v.getString("hint").isEmpty()){
            box(ui.g,15,273,510,21,BG);ui.text(v.getString("hint"),16,278,507,GOLD);
        }
    }
    private void bank(CompoundTag v){
        if(selected>=0&&(v.getInt("mk"+selected/8)!=selectedTier||
                v.getInt("s"+(selected/8)+(selected%8))>=selectedTier))selected=-1;
        int focus=selected;
        for(int i=0;i<v.getInt("size");i++){
            int y=80+i*32,tier=v.getInt("mk"+i),max=v.getInt("max"+i);
            int count=v.getInt("count"+i);
            var stack=BuiltInRegistries.ITEM.get(ResourceLocation.parse(v.getString("part"+i))).getDefaultInstance();
            ui.panel(15,y,510,29);ui.g.renderItem(stack,24,y+6);
            if(ui.over(20,y,112,29))ui.tooltip=stack.getHoverName().getString();
            ui.text(v.getString("label"+i),48,y+10,77,INK);
            ui.text("MK "+tier,126,y+10,41,BLUE);
            for(int j=0;j<max;j++){
                int id=8*i+j,x=168+32*j;
                boolean full=v.getInt("s"+i+j)>=tier;
                if(ui.over(x,y+4,27,21))focus=id;
                ui.button(x,y+4,27,21,full?"◆":selected==id?"•":"+",full?MINT:INK,()->{
                    selected=full?-1:id;selectedTier=tier;
                });
                if(selected==id||full)box(ui.g,x+3,y+23,21,2,full?MINT:GOLD);
            }
            ui.text(count+" / "+max,432,y+10,45,count==max?MINT:SUB);
            ui.text("×"+v.getInt("stock"+i),480,y+10,41,SUB);
        }
        String hint=v.getString("hint"),help="Bir yuva seç. Çantandaki parça kalıcı olarak işlenir.";
        boolean idle=v.getBoolean("idle");
        if(focus>=0){
            int row=focus/8;
            String info=v.getString("info"+row);
            boolean full=v.getInt("s"+row+(focus%8))>=v.getInt("mk"+row);
            help=v.getString("label"+row)+"   /   "+(full?"Takılı   •   Sökülemez":info.equals("Hazır")?"Çantada "+v.getInt("stock"+row):info);
        }
        ui.text(idle?help:v.getInt("remaining")>0?"Motor testi bitince yükseltmeler açılır.":"İniş tamamlanana kadar bakım kilitli.",15,250,508,INK);
        ui.text(hint.isEmpty()?"Sağdaki sayı çantandaki uygun parçaları gösterir.":hint,15,275,340,SUB);
        int i=selected/8;
        boolean ok=selected>=0&&idle&&v.getInt("stock"+i)>0&&"Hazır".equals(v.getString("info"+i));
        ui.button(358,264,167,24,"Kalıcı işle",MINT,ok?()->{send.accept(80+selected);selected=-1;}:null);
    }
}
