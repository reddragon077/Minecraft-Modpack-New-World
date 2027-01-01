package net.newworld.player;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import static net.newworld.player.TabletFrame.*;

final class FieldPanel {
    private static final String[] LOG={"“Çark yeniden dönerse ikinci kupayı da yıka.”",
            "“Makaraları silme. O gece iki farklı saat çalışıyordu.”",
            "“İlk yükselişte sondayı çekme. Bir kez daha nefes alıyor.”"};
    private static final String[] PROOF={"Su içilebilir. Son açılışta kolu kimse indirmemiş.",
            "İki kayıt. Tek kesinti. İkisini aynı çizgiye getir.",
            "İkinci gaz dalgası. Soğutma geç açılsaydı, dış kapının önünde…"};
    private static final String[] NEXT={"S1   /   Kömür • Laboratuvarda İst. 11’i seç.",
            "S2   /   Kâğıt • Ardından seyir arşivinde saatleri eşle.",
            "S4   /   Cam • Isı eğrisini çıkar. Köz hesabı bu ölçümü kullanır."};
    private final Tanik ui;
    private final IntConsumer send;
    private final CompoundTag v,j;
    private FieldPanel(Tanik ui,CompoundTag v,IntConsumer send){
        this.ui=ui;this.send=send;this.v=v;j=v.getCompound("record");
    }
    static void render(Tanik ui,GuiGraphics g,int x,int y,CompoundTag v,IntConsumer send){
        int i=v.getInt("section");
        ui.start(g,x,y,4,"İSTASYON 11","On bir saniye önce");
        try{
            ui.tabs(FieldSites.NAMES,i,n->send.accept(n+5));
            new FieldPanel(ui,v,send).draw(i);
            ui.text(v.getString("hint"),16,278,508,MINT);
        }finally{ui.end();}
    }
    private void button(int x,int y,int w,String label,int id,boolean active){
        ui.button(x,y,w,24,label,active?MINT:GOLD,id==0?null:()->send.accept(id));
    }
    private void line(String msg,int y,int tint){ui.text(msg,28,y,484,tint);}
    private void draw(int i){
        ui.starfield(15,77,510,47);
        line(LOG[i],86,INK);
        line(v.contains("where")?"Panel   "+v.getString("where")+"    /    "+v.getInt("remaining")+" blok":
                v.contains("base")?"İniş   "+v.getString("base")+"   /   "+v.getInt("range")+" blok   /   En az "+FieldSites.RADIUS[i]+" blok":
                "Önce gemiyi Yeryüzü’ne indir.",105,BLUE);
        ui.panel(15,132,510,135);
        if(!v.contains("where")){
            boolean candidate=v.contains("preview");
            line("Konumun    "+v.getString("current"),143,INK);
            line(candidate?"Merkez    "+v.getString("preview"):
                    "İlk inişten uzaklaş. Düz bir açıklıkta izi ölç. Önce baktığın yön taranır.",165,MINT);
            line(candidate?"Onayla, bu konuma kalıcı bir yapı kurulsun. Giriş güneyde.":
                    "Güç şeması sende. Cam ve çalışan Powah ile laboratuvarı açabilirsin.",185,SUB);
            line("Boyut    "+new String[]{"13 × 9","15 × 11","13 × 13"}[i]+"    /    Diğer sahalardan en az 64 blok uzakta",203,SUB);
            button(27,230,222,candidate?"Yeniden ölç":"İzi ölç",8,false);
            button(260,230,253,"Yapıyı ortaya çıkar",candidate?9:0,true);
            return;
        }
        if(!v.getBoolean("local")){
            line("Konumun    "+v.getString("current"),148,INK);
            line(v.getBoolean("missing")?"Merkeze oymalı tüf tuğlasını geri koy.":
                    "Merkezdeki oymalı tüf tuğlasına sağ tıkla veya 5 blok yakınına gel.",173,GOLD);
            line(v.getBoolean("solved")?PROOF[i]:"İşaret   /   Üst üste iki mavi çizgi",203,MINT);
            line(v.getBoolean("solved")?NEXT[i]:"Saha kalıcı. Gemi hareket etse de burada kalacak.",230,SUB);
        }else if(v.getBoolean("solved")){
            line("KANIT ARŞİVLENDİ",145,MINT);
            line(PROOF[i],167,INK);line(NEXT[i],192,BLUE);
            boolean taken=v.getBoolean("loot");
            button(27,227,223,taken?"Çekmece boş":"Çekmeceyi aç",taken?0:10,false);
            if(i==0)button(260,227,253,"Matarayı doldur   /   S1",v.getBoolean("clean")?11:0,true);
        }else if(i==0)pump();else if(i==1)relay();else well();
    }
    private void pump(){
        boolean tank=j.getBoolean("tank"),stream=j.getBoolean("creek");
        line("Halka   /   Sarnıç       Çentik   /   Dere       Yalnız sarnıçtan su al.",145,BLUE);
        button(27,167,235,"Halka    "+(tank?"Açık":"Kapalı"),12,tank);
        button(273,167,240,"Çentik    "+(stream?"Açık":"Kapalı"),13,stream);
        line(v.contains("boil")?"Su kaynıyor…":j.getBoolean("drained")?"Tortu boşaltıldı.":"Dipte koyu bir tortu var.",202,INK);
        button(27,227,235,"Tortuyu boşalt",14,false);
        button(273,227,240,"Kaynat    /    3 sn",15,true);
    }
    private void relay(){
        boolean fuse=j.getBoolean("fuse"),plate=j.getBoolean("plate"),zero=j.getBoolean("zero");
        line((plate?"Plaka    A 3    B 8":"Plaka    —")+"       "+(zero?"Sıfır   +2":"Sıfır   ?")+
                "       Makara   "+(j.getBoolean("a")?"A dolu":"A boş")+"    "+(j.getBoolean("b")?"B dolu":"B boş"),145,INK);
        button(27,169,151,fuse?"Sigorta takılı":"Sigortayı tak",fuse?0:16,true);
        button(190,169,153,"Plakayı oku",fuse?17:0,true);
        button(355,169,158,"Sıfırı ölç",plate?18:0,true);
        line("İbre   /   0–9    •    İki frekansı da ayrı ayrı kaydet.",204,BLUE);
        button(27,227,60,"−",zero?19:0,false);ui.mid(""+j.getInt("dial"),89,235,65,INK);
        button(156,227,60,"+",zero?20:0,false);button(230,227,283,"Kaydet",zero?21:0,true);
    }
    private void well(){
        if(!v.getBoolean("ready")){
            line("Sonda bağlantısı yok",151,GOLD);
            line("İki sahayı tamamla. S1 ve S2’yi araştır. Arşivde saatleri eşle.",178,INK);
            line("İlk dökümden sonra laboratuvara bir bakır külçesi ver. İst. 11 → S3.",202,SUB);
            return;
        }
        int t=v.getInt("trace");
        boolean fan=v.getBoolean("fan"),out=v.getBoolean("out");
        line(v.contains("trace")?(t<55?"İlk dalga":t<160?"Sessizlik. Bekle.":"İkinci dalga! Kaydediliyor…")+"    /    "+t/20+" sn":
                "Havayı dışarı at. Paneli ölçümün sonuna dek açık tut.",147,INK);
        ui.meter(27,169,486,v.contains("trace")?100*t/220:Math.min(100,100*v.getInt("vent")/60),MINT);
        button(27,184,235,fan?"Fan açık":"Fan kapalı",22,fan);
        button(273,184,240,out?"Dışarı":"İç devridaim",23,out);
        button(27,227,486,"Ölçümü başlat    /    11 sn",v.getInt("vent")>=60&&!v.contains("trace")?24:0,true);
    }
}
