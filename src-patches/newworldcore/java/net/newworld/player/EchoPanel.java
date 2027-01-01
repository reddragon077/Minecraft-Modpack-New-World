package net.newworld.player;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import static net.newworld.player.TabletFrame.*;

final class EchoPanel {
    private static final String[] TIMES={"−11 sn","−4 sn","−1 sn"};
    private static final String[] SOUNDS={"Kapı sürgüsü","Havalandırma","Nefes"};
    private static final int[] TINT={BLUE,GOLD,MINT};

    static void render(Tanik ui,GuiGraphics g,int x,int y,CompoundTag v,IntConsumer send){
        boolean solved=v.getBoolean("decoded"),near=v.getBoolean("near");
        ui.start(g,x,y,4,"İSTASYON 11   /   ÖN YANKI",solved?"Veri arşivlendi":near?"Alıcı eşlendi":"Sinyal arama");
        try{
            ui.starfield(15,45,510,53);
            ui.text("YERYÜZÜ    /    TERK EDİLMİŞ ARAŞTIRMA İSTASYONU",28,56,481,MINT);
            ui.text(solved?"Tanık   /   Henüz almadığın nefesi nasıl kaydetmiş olabilirler?":
                    "Tanık   /   İstasyon gömülmüş. Alıcısı son 11 saniyeyi tekrarlıyor.",28,77,486,INK);
            if(solved){
                ui.empty(15,118,510,4,"Güç devresi şeması kurtarıldı","Cam üret ve Powah reaktörünü çalıştır. Gemiye dön.");
                ui.mid("Araştırma konsolu   /   Odun kömürü   /   2 dk   /   25.000 FE",15,236,510,MINT);
                return;
            }
            if(!v.getBoolean("horizon")){
                ui.empty(15,117,510,4,"Ufuk kaydı gerekiyor",v.getBoolean("pack")?
                        "Açık havada kapıdan önce 32, sonra 96 blok uzaklaş.":"Hayatta Kalma sayfasındaki saha çantasını tamamla.");
                return;
            }
            boolean signal=v.contains("site");
            int step=v.getInt("step"),metres=v.getInt("metres");
            ui.metric(15,106,165,"İstasyon izi",signal?v.getString("site"):"Ölçüm bekleniyor",BLUE);
            ui.metric(187,106,165,"Konumun",signal?v.getString("current"):"Yeryüzü",GOLD);
            ui.metric(359,106,166,"Uzaklık",signal?metres+" blok   /   "+step+" / 3":"—",MINT);
            ui.text(near?"Kayıtları en eskiden en yeniye sırala. Sıfır anı, senin nefesin.":
                    "Açık gökyüzü altında mavi izin 5 blok yakınına gel.",17,161,502,INK);
            for(int i=0;i<3;i++){
                int pulse=v.getInt("pulse"+i),a=15+i*172,key=1+i;
                ui.panel(a,180,166,57);
                ui.mid(signal?SOUNDS[pulse]:"Parazit",a,189,166,signal?TINT[pulse]:SUB);
                ui.button(a+7,204,152,25,!signal?"—":pulse<step?"Kaydedildi":TIMES[pulse],
                        TINT[pulse],near&&pulse>=step?()->send.accept(key):null);
            }
            ui.text("Başka bir açık alanda yeni iz için kapıdan 96 blok uzaklaş.",16,252,367,SUB);
            ui.button(390,244,135,24,"Yeniden ölç",GOLD,v.getBoolean("tune")?()->send.accept(4):null);
            ui.text(v.getString("hint"),16,278,508,MINT);
        }finally{ui.end();}
    }
}
