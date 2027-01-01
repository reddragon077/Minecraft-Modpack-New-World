package net.newworld.player;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import static net.newworld.player.Helm.Key.*;
import static net.newworld.player.TabletFrame.*;

final class HelmPanel {
    private static final String[] TABS={"Uçuş","Koordinatlar","Kalkanlar","Sistemler","Kurtarma"};
    private static final String[] DIRECTIONS={"Kuzey","Doğu","Güney","Batı"};
    private static final String[] SCAN={"Yukarı doğru","Aşağı doğru","Tam konum","Kapalı"};
    private final DeckMenu menu;
    private final Tanik ui;
    private final IntConsumer send;
    private int page;
    private CompoundTag v;

    HelmPanel(DeckScreen screen,DeckMenu menu,IntConsumer send){
        this.menu=menu;ui=new Tanik(screen);this.send=send;
    }
    boolean click(double x,double y,int b){return ui.click(x,y,b);}
    private String state(){
        if(!v.getBoolean("linked"))return "Bağlantı bekleniyor";
        if(v.getBoolean("offline"))return "Servis dışı";
        if(Fly.on(v))return "Uçuşta";
        if(v.getBoolean("busy"))return "Gövde geçişi";
        if(v.getBoolean("tour"))return "Gemi turu";
        if(v.getLong("cool")>0)return "Motor soğuyor  /  "+v.getLong("cool")+" sn";
        return v.getBoolean("landed")?"Yüzeyde":"Faz dışında";
    }
    void render(GuiGraphics g,int x,int y){
        v=menu.view;
        if(menu.kind.equals("echo")){EchoPanel.render(ui,g,x,y,v,send);return;}
        boolean rescue=menu.kind.equals("recovery");
        ui.start(g,x,y,4,rescue?"KLON VE KURTARMA":"KÖPRÜ KONSOLU",
                rescue?(v.getBoolean("aboard")?"Gemide":"Sahada"):state());
        try{
            if(rescue){recovery(true);return;}
            if(!v.getBoolean("linked")){
                if(!v.getBoolean("checked"))ui.empty(15,102,510,4,"Bağlantı kuruluyor","Gemi verileri bekleniyor.");
                else{
                    ui.empty(15,102,510,4,"TARDIS konsoluna ulaşılamıyor","Orijinal konsol geminin yüklü bir bölümünde olmalı.");
                    ui.mid("Konsolu kontrol edip bankoyu yeniden aç.",15,218,510,GOLD);
                }
                return;
            }
            if(v.getInt("request")!=0){confirmation();return;}
            ui.tabs(TABS,page,n->page=n);
            switch(page){
                case 0 -> flight();
                case 1 -> target();
                case 2 -> shields();
                case 3 -> systems();
                case 4 -> {recovery(false);return;}
            }
            String hint=v.getString("hint");
            box(g,15,267,510,1,LINE);
            ui.text(hint.isEmpty()?note():hint,19,278,502,hint.isEmpty()?SUB:GOLD);
        }finally{ui.end();}
    }
    private String note(){
        if(v.getBoolean("offline"))return "Gemi hasarlı veya konsol odası yenileniyor.";
        if(v.getBoolean("busy"))return "Devam eden geçiş tamamlanınca uçuş kumandaları açılır.";
        if(page==2)return !v.getBoolean("shields")?"Bu gemide kalkan sistemi etkin değil.":
                Shield.on(v)?"Madencilik kalkanı kazıyı başlatmaz. Kazı için madencilik panelini kullan.":"Alt sistemleri kullanmak için ana kalkanı etkinleştir.";
        if(page==1)return "Adım her üç eksende de geçerli. Hedefi Uçuş sayfasından onayla.";
        if(v.getBoolean("tour"))return "Kalkış ve dış kapı için gemi turunu tamamla.";
        if(page==3)return v.getBoolean("map")?"Seyir, elindeki haritadan konum veya işaret okur.":
                "Sonik tornavidayı takmak için elinde tut. Yuva orijinal konsolla ortaktır.";
        if(v.getInt("distance")>v.getInt("range"))return "Hedef menzil dışında. Daha yakın bir konum seç veya seyirden rota oluştur.";
        if(v.getInt("cost")>v.getLong("we"))return "Sıçrama enerjisi yetersiz. Warp matrisini kontrol et.";
        if(Brake.on(v))return "Kalkış için el frenini bırak. Freni bırakınca kazı durur.";
        if(!v.getBoolean("hull")||!v.getBoolean("flight"))return "Gövde ve uçuş sistemlerinin kurulu olduğunu kontrol et.";
        return "Kalkışta motor menzili, enerji ve rota izni yeniden denetlenir.";
    }
    private void button(Helm.Key key,int x,int y,int w,String label,int tint){
        ui.button(x,y,w,25,label,tint,key.enabled(v)?()->send.accept(key.id()):null);
    }
    static String dimension(String id){
        for(var route:Expedition.ROUTES)if(route.id().equals(id))return route.name();
        return switch(id){
            case "minecraft:overworld" -> "Yeryüzü";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> id;
        };
    }
    private void position(int x,int y,String key,String label,int tint){
        ui.text(label,x,y,204,tint);
        ui.text(dimension(v.getString(key)),x,y+16,210,INK);
        ui.text("X "+v.getInt(key+"X")+"   Y "+v.getInt(key+"Y")+"   Z "+v.getInt(key+"Z"),x,y+31,220,INK);
    }
    private void path(int y){
        ui.starfield(15,y,510,60);
        position(29,y+10,"from","MEVCUT KONUM",BLUE);
        position(297,y+10,"to","HEDEF",MINT);
        for(int i=0;i<3;i++){
            int x=249+9*i;
            for(int d=-4;d<=4;d++)box(ui.g,x-Math.abs(d),y+30+d,2,1,i==2?MINT:BLUE);
        }
    }
    private void energy(int y){
        ui.metric(15,y,166,"Sıçrama deposu",v.getLong("we")+" WE",BLUE);
        int cost=v.getInt("cost");
        ui.metric(187,y,166,"Tahmini tüketim",cost>0?cost+" WE":"Hesaplanamadı",cost>v.getLong("we")?CORAL:GOLD);
        int dist=v.getInt("distance"),range=v.getInt("range");
        ui.metric(359,y,166,dist<0?"Geçiş":"Mesafe / menzil",
                dist<0?"Boyutlar arası":dist+" / "+range+" blok",dist>range?CORAL:MINT);
    }
    private void flight(){
        path(78);energy(144);
        button(Brake,15,196,166,Brake.on(v)?"El frenini bırak":"El frenini çek",Brake.on(v)?GOLD:INK);
        button(Doors,187,196,166,v.getBoolean("locked")?"Kapı kilitli":Doors.on(v)?"Kapıyı kapat":"Kapıyı aç",INK);
        button(Lamp,359,196,166,Lamp.on(v)?"Dış ışığı söndür":"Dış ışığı yak",INK);
        button(Nav,15,230,166,v.getBoolean("map")?"Haritayı oku":"Seyir terminali",BLUE);
        button(Hull,187,230,166,v.getBoolean("landed")?"Faz dışına çık":"Gövdeyi geri getir",GOLD);
        button(Fly,359,230,166,"Sıçramayı incele  >",MINT);
    }
    private void confirmation(){
        boolean launch=v.getInt("request")==Fly.id();
        String action=launch?"Sıçramayı başlat":v.getBoolean("landed")?"Faz dışına çık":"Gövdeyi geri getir";
        ui.text("ONAY  /  "+action,19,51,504,GOLD);
        if(launch){
            path(76);energy(143);
            ui.mid("İniş yönü   "+DIRECTIONS[v.getInt("face")]+"      /      Dikey tarama   "+SCAN[v.getInt("scan")],15,204,510,INK);
        }else{
            ui.starfield(15,76,510,60);position(30,86,"from","GÖVDE KONUMU",MINT);
            ui.text(v.getBoolean("landed")?"Dış gövde bu konumdan kaybolacak.":"Gövde mevcut konumda yeniden belirecek.",22,158,490,INK);
            ui.text("Bu işlem seyir hedefine sıçrama yapmaz.",22,177,490,SUB);
        }
        ui.button(15,232,250,28,"Vazgeç",INK,()->send.accept(Helm.BACK));
        ui.button(271,232,254,28,action,GOLD,()->send.accept(Helm.ACCEPT));
        ui.mid("Onay 15 saniye geçerli. Hedef değişirse işlem iptal edilir.",15,276,510,SUB);
    }
    private void pair(int x,int y,String label,String value,Helm.Key less,Helm.Key more){
        ui.panel(x,y,252,37);
        ui.text(label,x+9,y+7,161,SUB);ui.text(value,x+9,y+21,161,INK);
        button(less,x+173,y+6,33,less==Smaller?"÷10":less==Left||less==Above?"<":"−",BLUE);
        button(more,x+212,y+6,33,more==Larger?"×10":more==Right||more==Below?">":"+",MINT);
    }
    private void target(){
        ui.panel(15,78,510,31);
        ui.text("Hedef boyut",24,89,80,SUB);ui.text(dimension(v.getString("to")),110,89,234,INK);
        button(Prev,352,81,81,"< Önceki",BLUE);button(Next,440,81,80,"Sonraki >",BLUE);
        pair(15,115,"X ekseni",""+v.getInt("toX"),XDown,XUp);
        pair(15,157,"Y ekseni",""+v.getInt("toY"),YDown,YUp);
        pair(15,199,"Z ekseni",""+v.getInt("toZ"),ZDown,ZUp);
        pair(273,115,"Adım",v.getInt("step")+" blok",Smaller,Larger);
        pair(273,157,"İniş yönü",DIRECTIONS[v.getInt("face")],Left,Right);
        pair(273,199,"Dikey tarama",SCAN[v.getInt("scan")],Above,Below);
        button(Here,15,240,166,"Mevcut konum",MINT);
        button(Last,187,240,166,"Önceki konum",BLUE);
        button(Random,359,240,166,"Rastgele hedef",GOLD);
    }
    private void toggle(Helm.Key key,String label,int x,int y){
        ui.panel(x,y,252,39);
        ui.text(label,x+11,y+16,164,INK);
        button(key,x+174,y+7,70,key.on(v)?"Açık":"Kapalı",key.on(v)?MINT:SUB);
    }
    private void shields(){
        ui.starfield(15,78,510,44);
        ui.text("TARDIS  /  Ana kalkan",28,96,290,INK);
        button(Shield,350,87,163,Shield.on(v)?"Kalkanı kapat":"Kalkanı aç",MINT);
        toggle(Oxygen,"Oksijen",15,129);toggle(Heat,"Isı ve alev",273,129);
        toggle(Med,"Tıbbi destek",15,174);toggle(Gravity,"Yer çekimi",273,174);
        toggle(Mine,"Madencilik",15,219);toggle(Special,"Özel koruma",273,219);
    }
    private void recovery(boolean standalone){
        if(standalone){
            ui.text("KURTARMA  /  Kişisel kayıt",19,52,290,INK);
            ui.text("Otomatik dönüş için yedek hazırla",301,52,219,SUB);
        }
        var loss=v.getCompound("loss");
        boolean known=loss.contains("world"),armed=v.getBoolean("armed");
        int count=v.getInt("bodies"),progress=v.getInt("growth");
        ui.panel(15,78,200,130);
        ui.text("KLON GÜVERTESİ",27,91,174,BLUE);
        ui.text(armed?count+" yedek hazır":count>0?"Otomatik geçiş kapalı":"Hazır klon yok",27,109,174,armed?MINT:GOLD);
        ui.meter(27,126,175,progress>=0?progress:armed?100:0,armed?MINT:BLUE);
        ui.text(progress>=0?"Üretim   %"+progress:"X −1, 0, 1   Y 124   Z 14",27,139,174,INK);
        ui.text("Boş kapsüle sağ tıkla.",27,159,174,SUB);
        ui.text("FE ile dolar. Her ölümde",27,174,174,SUB);
        ui.text("bir yedek kullanılır.",27,188,174,SUB);
        ui.starfield(221,78,304,130);
        ui.text("SON ÖLÜM",234,91,95,GOLD);
        ui.text(!known?"Kayıt yok":loss.getBoolean("inside")?"Gemi içi":dimension(loss.getString("world")),330,91,180,INK);
        if(known){
            ui.text("X "+loss.getInt("x")+"    Y "+loss.getInt("y")+"    Z "+loss.getInt("z"),234,112,276,INK);
            ui.text(loss.getBoolean("found")?"En az bir eşya geri alındı":loss.getBoolean("dropped")?
                    "Eşyalar düştü. Lav ve boşluğa dikkat.":"Yerde eşya kaydı yok.",234,132,276,SUB);
        }else{
            ui.text("Ölünce konumun buraya kaydedilir.",234,112,276,INK);
            ui.text("Klonun hazırsa gemide uyanırsın.",234,132,276,SUB);
        }
        var pad=v.getIntArray("landing");
        String blocker=v.getString("blocker");
        String hint=v.getString("hint");
        if(pad.length==3){
            int price=v.getInt("price"),we=v.getInt("supply");
            ui.text("İNİŞ   X "+pad[0]+"   Y "+pad[1]+"   Z "+pad[2],234,157,276,MINT);
            ui.text("Uçuş  "+price+" WE     /     Depo  "+we+" WE",234,178,276,price>we?CORAL:INK);
            ui.button(15,219,200,35,"Vazgeç",INK,()->send.accept(CloneRecovery.CANCEL));
            ui.button(221,219,304,35,"Gemiyle uç   /   "+v.getInt("left")+" sn",MINT,
                    v.getBoolean("brake")||we<price?null:()->send.accept(CloneRecovery.FLY));
            if(hint.isEmpty())hint=v.getBoolean("brake")?"Kalkış için el frenini bırak.":we<price?"Warp matrisini doldur.":
                    "İnişten sonra N → Sefer → Dış kapıdan in. Son ölüm koordinatına yürü.";
        }else{
            ui.text("Önceki uçuş hedefin onaya kadar",234,157,276,SUB);
            ui.text("korunur. Motor ve WE kuralları geçerli.",234,174,276,SUB);
            ui.button(15,219,510,35,"Kurtarma rotasını incele",MINT,
                    known&&blocker.isEmpty()?()->send.accept(CloneRecovery.PLAN):null);
            if(hint.isEmpty())hint=blocker.isEmpty()?"İniş alanı son konumun yakınında aranır.":blocker;
        }
        ui.mid(hint,15,275,510,GOLD);
    }
    private void systems(){
        ui.starfield(15,78,510,57);
        ui.text("ORİJİNAL KONSOL",28,90,230,MINT);
        ui.text("Fiziksel ekran  /  "+(v.getInt("page")+1)+" / 2",28,111,210,INK);
        button(PageBack,260,94,34,"<",BLUE);button(PageNext,300,94,34,">",BLUE);
        button(Monitor,343,94,169,"TARDIS monitörü  >",MINT);
        ui.panel(15,142,510,53);
        ui.text("Sonik tornavida",28,152,254,INK);
        ui.text(v.getBoolean("socket")?"Yuvada":v.getBoolean("tool")?"Takılmaya hazır":"Yuva boş",28,173,255,SUB);
        button(Sonic,343,156,169,v.getBoolean("socket")?"Geri al":"Yuvaya tak",BLUE);
        toggle(Fuel,"Yakıt toplama",15,212);
        button(Nav,273,219,252,v.getBoolean("map")?"Haritadan hedef al":"Seyir terminali  >",MINT);
    }
}
