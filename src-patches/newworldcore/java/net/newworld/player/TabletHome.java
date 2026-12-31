package net.newworld.player;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import static net.newworld.player.TabletFrame.*;

/** The field tablet is a launcher. A station always requires physical access. */
public final class TabletHome extends Screen {
    private static final int W=WIDTH,H=HEIGHT;
    private static final String[] LABEL={"Gemi","Sefer","Tarama","Keşifler","Seyir","Madencilik","Beceriler","Acil dönüş"};
    private static final int[] PAGE={0,6,1,2,3,4,6,5};
    private static final int[] TINT={MINT,BLUE,GOLD,0xffc1a1ff,BLUE,GOLD,MINT,CORAL};
    private static final String[] HELP={"Enerji durumu","Yaşam desteği","Yapı ve jeoloji","Kayıt defteri","Rota ve hedef","Üretim durumu","Altı uzmanlık","Kurtarma"};
    private static final String[] ROOMS={"Laboratuvar","Seyir arşivi","Dökümhane"};
    private static final String[] NOTE={"Araştırma, şarj ve aletler","Yapı analizi ve rota çipleri","Cevher işleme ve kapasite"};
    private long requested;
    private int info=-1;
    public TabletHome(){super(Component.literal("Tanık • Gemi tableti"));}
    @Override public boolean isPauseScreen(){return false;}
    private static boolean hit(int mx,int my,int x,int y,int w,int h){return mx>=x && my>=y && mx<x+w && my<y+h;}
    private int x(double x){return local(x,width,fit(this,W,H))-(width-W)/2;}
    private int y(double y){return local(y,height,fit(this,W,H))-(height-H)/2;}
    @Override public void render(GuiGraphics g,int mx,int my,float d){
        if(System.nanoTime()-requested>1_000_000_000L){
            requested=System.nanoTime();
            PacketDistributor.sendToServer(new PlayerFieldSurveyPayload(ExpeditionStatus.REQUEST));
        }
        renderBackground(g,mx,my,d);
        int x=x(mx),y=y(my);
        push(this,g,fit(this,W,H));
        g.pose().translate((width-W)/2,(height-H)/2,0);
        try {
            frame(g,0,0,W,H,MINT,home(W,H,x,y));
            g.fillGradient(0,0,W,H,0xff102a39,BG);
            box(g,0,0,W,34,BG);
            icon(g,16,8,0,MINT);
            title(g,font,"T A N I K    /    GEMİ TABLETİ",44,13,242,INK);
            var v=ExpeditionStatus.current();
            String state=v==null?"Bağlanıyor…":(v.home()?"Gemide":"Sahada")+"   /   "+String.format(java.util.Locale.ROOT,"%02d:%02d",v.air()/60,v.air()%60);
            title(g,font,state,385,13,106,MINT);
            title(g,font,"×",512,12,16,hit(x,y,502,4,32,26)?CORAL:SUB);
            round(g,15,44,510,48,0xff16384a);
            for(int j=0;j<75;j++){
                int xx=267+(j*89)%252, yy=47+(j*61)%41;
                box(g,xx,yy,1,1,j%4==0?0xff648e99:0xff2c5362);
            }
            String hover=null;
            for(int j=0;j<5;j++){
                int px=307+j*44,py=67+(j%2==0?4:-5);
                boolean open=v!=null && v.unlocked(j);
                if(hit(x,y,px-16,py-12,32,24))
                    hover=Expedition.ROUTES.get(j).name()+(open?"  /  Geçişe hazır":"  /  Kilitli rota");
                int c=open?MINT:0xff7091a0;
                for(int i=-7;i<=7;i++){
                    int r=(int)Math.sqrt(53-i*i);
                    box(g,px-r,py+i,2*r+1,1,i<0?c:0xff375e70);
                }
                for(int i=-12;i<=12;i++)box(g,px+i,py-i/4,1,1,c);
            }
            title(g,font,hover!=null?hover:v!=null&&v.induction()>0?"Gemi tanıtımı   "+v.induction()+" / 10":"Köprü bağlantısı",28,55,215,MINT);
            title(g,font,v!=null&&v.induction()>0?"Sıradaki durak için Sefer’i aç.":"Sefer günlüğün ve gemi sistemlerin",28,72,231,INK);
            for(int i=0;i<8;i++){
                int a=15+(i%4)*129,b=102+(i/4)*54;
                boolean hot=hit(x,y,a,b,123,48);
                round(g,a,b,123,48,hot?0xff21465a:CARD);
                round(g,a+6,b+8,30,31,BG);
                icon(g,a+12,b+14,i,TINT[i]);
                title(g,font,LABEL[i],a+42,b+11,79,hot?TINT[i]:INK);
                title(g,font,HELP[i],a+42,b+27,79,SUB);
                if(hot)box(g,a+4,b+46,115,2,TINT[i]);
            }
            title(g,font,"GEMİ İSTASYONLARI",16,217,139,SUB);
            round(g,390,210,134,20,hit(x,y,390,210,134,20)?LINE:CARD);
            title(g,font,"Oda noktaları  ›",405,217,115,MINT);
            for(int i=0;i<3;i++){
                int a=15+i*172,c=i==0?MINT:i==1?BLUE:GOLD;
                round(g,a,233,166,38,info==i || hit(x,y,a,233,166,38)?0xff1a3d4e:CARD);
                box(g,a+5,241,2,22,c);
                title(g,font,ROOMS[i],a+14,240,145,c);
                title(g,font,NOTE[i],a+14,255,149,INK);
            }
            String[] help={"Laboratuvar • Aleti girişe, yükseltme kartını yanına yerleştir.",
                    "Seyir arşivi • Kâğıtla L2, ametistle L3. Çipi yerleştirip rotayı kaydet.",
                    "Dökümhane • PMW haznesine metal koy. Musluğu aç ve külçeyi masadan al."};
            title(g,font,info<0?"Bakım fıçısı • Ara kat   /   X −4  Y 124  Z −21     •     Konsolları boş güverteye kur.":help[info],16,281,509,info<0?SUB:INK);
        }finally{g.pose().popPose();}
    }
    // 9x9 glyphs share the same two-pixel grid on all tablet surfaces.
    private static final String[][] GLYPH={
        {"000010000","000111000","000101000","001101100","011101110","110101011","110111011","000000000","000101000"},
        {"001111100","010000010","100000101","100011001","100111001","100110001","101000001","010000010","001111100"},
        {"001111100","010010010","100010101","100011001","111110111","100010001","100010101","010010010","001111100"},
        {"111100111","100111001","100010001","101010101","100010001","101010101","100010001","111010111","000111000"},
        {"001111000","010000100","100110010","100110010","100000010","010000100","001001000","000110000","000100000"},
        {"011110000","000011100","000011110","000101110","001000110","010000010","100000000","000001111","000001001"},
        {"000111000","000101000","000111000","000010000","011111110","010000010","111000111","101000101","111000111"},
        {"000111000","000101000","000101000","111101111","100000001","111101111","000101000","000101000","000111000"}};
    static void icon(GuiGraphics g,int x,int y,int i,int color){
        for(int r=0;r<9;r++)for(int c=0;c<9;c++)if(GLYPH[i][r].charAt(c)=='1')box(g,x+c*2,y+r*2,2,2,color);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(button!=0)return false;
        int x=x(mx),y=y(my);
        if(home(W,H,x,y)||hit(x,y,502,4,32,26)){onClose();return true;}
        if(hit(x,y,390,210,134,20)){
            PacketDistributor.sendToServer(new DeckMenu.OpenStops());
            return true;
        }
        for(int i=0;i<8;i++)if(hit(x,y,15+(i%4)*129,102+(i/4)*54,123,48)){
            minecraft.setScreen(new PlayerShipScreen(PAGE[i],i==6));return true;
        }
        for(int i=0;i<3;i++)if(hit(x,y,15+i*172,233,166,38)){info=info==i?-1:i;return true;}
        return false;
    }
}
