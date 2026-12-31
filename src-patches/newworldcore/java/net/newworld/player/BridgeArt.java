package net.newworld.player;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import static java.lang.Math.*;

/** Artwork is drawn at native resolution on a changed reading only. No world access. */
final class BridgeArt {
    private static final int WHITE=0xf0faff,MINT=0x77fad4,CYAN=0x54e8ff,GOLD=0xffc35c,
        BLUE=0x91ccff,PURPLE=0xd59aff,RED=0xff796d,GRAY=0x95afbd,LINE=0x386677,BLACK=0x04121b;
    final Graphics2D g;
    final CompoundTag t;
    final boolean tr;
    final int w,h;
    final Font face=new Font("SansSerif",Font.BOLD,24);

    static CompoundTag select(CompoundTag state,int page){
        if(state.isEmpty())return state;
        var out=new CompoundTag();
        for(String s:state.getAllKeys())if(switch(s){
            case "room","dim","pos"->true;
            case "brake"->page!=3;
            case "route","count","target","ore","distance","hop","cost","dx","dz"->page==3;
            case "phase","switch","status","scan","dug","ae","yield0","yield1","yield2"->page==4;
            default->page==0;
        })out.put(s,state.get(s));
        return out;
    }
    private BridgeArt(BufferedImage img,CompoundTag t,boolean tr){
        this.w=img.getWidth();this.h=img.getHeight();this.g=img.createGraphics();this.t=t;this.tr=tr;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }
    static void paint(BufferedImage img,int page,CompoundTag data,boolean tr){
        var a=new BridgeArt(img,data,tr);
        try{a.frame(page);}finally{a.g.dispose();}
        for(int x=0;x<3;x++)for(int y=0;y<3;y++)img.setRGB(x,y,-1);
    }
    private String l(String a,String b){return tr?a:b;}
    private String s(String key){return t.getString(key);}
    private String upper(String s){return s.toUpperCase(tr?Locale.forLanguageTag("tr"):Locale.ROOT);}
    private void color(int c){g.setColor(new Color(c));}
    private void line(int x,int y,int xx,int yy,int color,float size){
        color(color);g.setStroke(new BasicStroke(size));g.drawLine(x,y,xx,yy);
    }
    private void rect(int x,int y,int width,int height,int color){
        color(color);g.fillRect(x,y,width,height);
    }
    private void poly(int c,int... xy){
        var p=new Polygon();for(int i=0;i<xy.length;i+=2)p.addPoint(xy[i],xy[i+1]);
        color(c);g.fill(p);
    }
    private void disc(int x,int y,int r,int c){color(c);g.fillOval(x-r,y-r,2*r,2*r);}
    private void circle(int x,int y,int r,int c,float stroke){
        color(c);g.setStroke(new BasicStroke(stroke));g.drawOval(x-r,y-r,r*2,r*2);
    }
    private void label(String text,int x,int y,int size,int width,int color){
        if(text==null||text.isEmpty())return;
        var f=face.deriveFont((float)size);
        var metrics=g.getFontMetrics(f);
        int len=metrics.stringWidth(text);
        if(len>width){
            f=f.deriveFont(max(15f,(float)size*width/len));metrics=g.getFontMetrics(f);
            while(f.getSize2D()>15f&&metrics.stringWidth(text)>width){
                f=f.deriveFont(max(15f,f.getSize2D()-1));metrics=g.getFontMetrics(f);
            }
            if(metrics.stringWidth(text)>width){
                while(text.length()>1&&metrics.stringWidth(text+"…")>width)text=text.substring(0,text.length()-1);
                text+="…";
            }
        }
        g.setFont(f);color(color);
        g.drawString(text,x-metrics.stringWidth(text)/2,y+(metrics.getAscent()-metrics.getDescent())/2);
    }
    private String amount(long n){
        if(n<0)return "—";
        String value=PlayerOverview0670.amount(n).replaceFirst("\\.00(?=[KMBT]$)","");
        return tr?value.replace('.',','):value;
    }
    private void frame(int page){
        rect(0,0,w,h,0x131f27);
        for(int i=0;i<10;i++)rect(3+i,3+i,w-6-i*2,h-6-i*2,i==0?0x7796a4:i==1?0x3a5261:0x1e3242);
        g.setPaint(new GradientPaint(0,0,new Color(0x0b202b),0,h,new Color(0x020a11)));
        g.fillRoundRect(10,10,w-20,h-20,24,24);
        for(int x:new int[]{15,w-15})for(int y:new int[]{15,h-15}){
            disc(x,y,8,0x17222b);disc(x,y,5,0xb08d54);line(x-2,y+2,x+2,y-2,BLACK,2);
        }
        rect(w/2-23,4,46,5,t.isEmpty()?RED:MINT);
        for(int i=0;i<3;i++){
            int x=30+i*17;poly(MINT,x,61,x+12,61,x+29,36,x+17,36);
        }
        label("NEW WORLD",156,49,21,124,WHITE);
        line(234,26,234,73,LINE,2);
        label(switch(page){
            case 0->l("GEMİ DURUMU","SHIP STATUS");
            case 3->l("NAVİGASYON","NAVIGATION");
            default->l("MADENCİLİK","EXCAVATION");},w/2+42,48,40,w-440,WHITE);
        disc(w-144,49,8,t.isEmpty()?RED:MINT);
        label(t.isEmpty()?l("KOPUK","OFFLINE"):l("BAĞLI","LINKED"),w-79,48,25,101,t.isEmpty()?RED:MINT);
        line(22,87,w-22,87,MINT,2);line(22,h-69,w-22,h-69,LINE,2);
        for(int y=104;y<h-176;y+=22)for(int x=33;x<w-30;x+=22)rect(x,y,2,2,0x1a3744);
        if(t.isEmpty()){
            circle(w/2,h/2-50,57,RED,4);label("!",w/2,h/2-52,70,30,RED);
            label(l("GEMİ BAĞLANTISI YOK","NO SHIP LINK"),w/2,h/2+62,46,w-90,RED);
            label(l("Gemi sahibinin bağlantısı bekleniyor","Waiting for the ship owner"),w/2,h/2+126,27,w-100,GRAY);
            return;
        }
        String dim=s("dim");
        if(dim.equals("minecraft:overworld"))dim=l("YERYÜZÜ","OVERWORLD");
        else dim=upper(dim.substring(dim.indexOf(':')+1).replace('_',' '));
        circle(45,h-41,8,MINT,4);poly(MINT,39,h-34,51,h-34,45,h-25);
        label(dim,173,h-40,24,215,MINT);
        label(s("pos").replace("="," "),w-222,h-40,25,360,WHITE);
        if(page==0)ship();else if(page==3)nav();else mine();
    }
    private void dial(int x,int y,String title,long value,long cap,int c){
        double pct=cap<=0||value<0?-1:min(100,100.*value/cap);
        if(pct<5)c=RED;
        circle(x,y,122,LINE,1.5f);
        for(int i=0;i<25;i++){
            color(i*4<pct?c:0x233f4d);
            g.setStroke(new BasicStroke(17,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER));
            g.draw(new Arc2D.Double(x-105,y-105,210,210,234-i*11.52,-9.6,Arc2D.OPEN));
        }
        label(title,x,y-39,21,155,WHITE);
        label(pct<0?"—":(tr?"%":"")+round(pct)+(tr?"":"%"),x,y+5,46,172,c);
        label(amount(value)+" / "+amount(cap),x,y+49,18,154,WHITE);
    }
    private void cube(int x,int y,int r,int top,int left,int right){
        int a=r/2;
        poly(top,x-r,y-a,x,y-r,x+r,y-a,x,y);
        poly(left,x-r,y-a,x,y,x,y+r,x-r,y+a);
        poly(right,x,y,x+r,y-a,x+r,y+a,x,y+r);
        line(x-r,y-a,x,y,0x93cfd3,1);line(x,y,x+r,y-a,0x93cfd3,1);
    }
    private void ship(){
        dial(167,285,l("ENERJİ","POWER")+" FE",t.getLong("fe"),t.getLong("cap"),CYAN);
        dial(673,285,l("SIÇRAMA","WARP")+" WE",t.getLong("we"),t.getLong("limit"),PURPLE);
        circle(420,285,118,LINE,1);
        for(int y:new int[]{205,372}){
            for(int i=2;i>=0;i--){
                int a=y+i*6;
                poly(i==0?0x397275:0x142e40,322,a,420,a-46,518,a,420,a+46);
                line(322,a,420,a+46,i==1?MINT:0x568791,2);line(420,a+46,518,a,i==1?MINT:0x568791,2);
            }
            for(int k=0;k<3;k++){
                int a=72-k*14;
                poly(k==2?0x315558:BLACK,420-a,y,420,y-a/2,420+a,y,420,y+a/2);
                line(420-a,y,420,y-a/2,MINT,1);line(420,y-a/2,420+a,y,MINT,1);
            }
        }
        for(int x:new int[]{337,503}){
            rect(x-11,213,22,169,0x1d3e49);rect(x-7,216,6,164,0x65909b);rect(x+3,219,4,151,MINT);
            for(int y:new int[]{223,235,345,357})rect(x-12,y,24,7,0x142734);
        }
        cube(420,285,20,MINT,0x2caa90,0x257f85);
        String engine=s("motor");
        String status=switch(engine){
            case "READY"->l("MOTOR HAZIR","ENGINE READY");
            case "BROKEN"->l("MOTOR ARIZASI","ENGINE FAULT");
            case "IN FLIGHT"->l("UÇUŞTA","IN FLIGHT");
            default->engine.startsWith("COOLDOWN")?l("SOĞUMA ","COOLDOWN ")+engine.substring(9):l("MOTOR BEKLİYOR","ENGINE IDLE");
        };
        line(34,467,198,467,LINE,2);line(w-198,467,w-34,467,LINE,2);
        label(status,420,466,46,422,engine.equals("READY")?MINT:engine.equals("BROKEN")?RED:GOLD);
        line(24,515,w-24,515,MINT,2);
        for(int x:new int[]{283,558})line(x,533,x,631,LINE,2);
        label(l("ARK REAKTÖRÜ","ARC REACTOR"),152,553,24,237,WHITE);
        label(l("ACİL REZERV","RESERVE"),421,553,24,235,WHITE);
        label(l("EL FRENİ","HANDBRAKE"),686,553,24,235,WHITE);
        int arc=t.getInt("arc");
        label(arc<0?l("KAPALI","OFF"):amount(arc)+" FE/t",152,601,33,232,GOLD);
        label(amount(t.getLong("reserve"))+" FE",421,601,33,228,MINT);
        label(brake(),686,601,33,230,GOLD);
    }
    private String brake(){
        return switch(s("brake")){
            case "LOCKED"->l("ÇEKİLİ","LOCKED");
            case "RELEASED"->l("SERBEST","FREE");
            default->"—";
        };
    }
    private void nav(){
        int x=248,y=274;
        for(int i=1;i<=5;i++)circle(x,y,i*36,i==5?CYAN:LINE,i==5?2:1);
        for(int i=0;i<72;i++){
            double a=i*PI/36;
            int r=i%6==0?163:174;
            line(x+(int)(r*cos(a)),y+(int)(r*sin(a)),x+(int)(189*cos(a)),y+(int)(189*sin(a)),CYAN,i%6==0?2:1);
        }
        line(x-180,y,x+180,y,LINE,1);line(x,y-180,x,y+180,LINE,1);
        label(l("K","N"),x,119,16,26,MINT);
        boolean target=t.contains("target");
        if(t.contains("dx")){
            double dx=t.getInt("dx"),dz=t.getInt("dz"),d=hypot(dx,dz);
            double radius=d==0?0:min(157,40+13*log1p(d));
            int u=x+(int)round(radius*dx/max(1,d)),v=y+(int)round(radius*dz/max(1,d));
            for(int i=1;i<12;i++)disc(x+(u-x)*i/12,y+(v-y)*i/12,3,GOLD);
            circle(u,v,15,GOLD,3);disc(u,v,6,GOLD);
        }
        poly(MINT,x,y-15,x-11,y+12,x,y+7,x+11,y+12);
        line(463,103,463,461,LINE,2);
        label(l("HEDEF","TARGET"),625,129,28,247,BLUE);
        String name=s("target");
        if(!target){
            circle(625,223,39,BLUE,2);circle(625,223,24,LINE,2);
            line(625,175,625,271,BLUE,2);line(577,223,673,223,BLUE,2);
            name=l("HEDEF YOK","NO TARGET");
        }else if(t.getBoolean("ore")){
            cube(625,220,52,GOLD,0xab703d,0x73522e);
        }else if(name.toLowerCase(Locale.ROOT).contains("camp")){
            if(tr&&name.equalsIgnoreCase("campsite"))name="Kamp alanı";
            poly(0x473f29,514,244,610,210,734,229,651,270);
            poly(0xc87f2c,552,240,600,167,642,256);
            poly(GOLD,600,167,661,153,707,235,642,256);
            poly(BLACK,573,246,600,182,620,250);
            line(600,166,641,256,WHITE,2);
        }else{
            for(int i=0;i<3;i++)cube(580+i*43,232-i*15,33,BLUE,0x286b87,0x15436a);
        }
        label(upper(name),623,305,33,284,WHITE);
        String d=s("distance").replace("SHIP DIST ","").replace(" BLOCKS",l(" blok"," blocks"));
        if(d.equals("DIFFERENT DIMENSION"))d=l("BAŞKA BOYUT","OFF WORLD");
        label(target?d:l("Keşiflerden seç","Select a discovery"),623,350,29,282,target?GOLD:GRAY);
        line(481,379,761,379,LINE,1);
        String hop=s("hop");
        if(hop.startsWith("LOADED HOP "))hop=hop.substring(11);
        else if(hop.startsWith("HOPS "))hop=hop.split(" ")[1];
        else hop="—";
        label(l("Adım","Hop"),535,400,21,104,GRAY);label(hop,694,400,23,146,WHITE);
        String we=s("cost");
        label(l("Maliyet","Cost"),535,440,21,104,GRAY);
        label(we.endsWith(" / NEXT HOP")?we.split(" / ")[0]:"—",694,440,23,153,PURPLE);
        String route=s("route");
        boolean loaded=s("hop").startsWith("LOADED HOP ")&&!we.equals("DESTINATION CHANGED");
        String state=route.isEmpty()?l("VERİ YOK","NO DATA"):route.equals("ROUTE_COMPLETE")?l("VARILDI","ARRIVED"):
            loaded?l("ROTA HAZIR","ROUTE READY"):we.equals("DESTINATION CHANGED")?l("HEDEF DEĞİŞTİ","TARGET CHANGED"):
            target?l("HEDEF SEÇİLDİ","SELECTED"):l("ROTA YOK","NO ROUTE");
        band(state,loaded?MINT:GRAY,(t.contains("route")?t.getInt("count")+" ":"— ")+l("KEŞİF","FOUND"),BLUE);
    }
    private void band(String a,int ac,String b,int bc){
        line(23,476,w-23,476,MINT,2);
        line(w/2,493,w/2,554,LINE,2);
        label(a,210,522,35,346,ac);label(b,590,522,35,348,bc);
    }
    private String resource(String id){
        var key=ResourceLocation.tryParse(id);
        if(key==null)return id;
        for(String prefix:new String[]{"item.","block."}){
            String name=prefix+key.getNamespace()+"."+key.getPath();
            if(I18n.exists(name))return I18n.get(name);
        }
        return key.getPath().replace('_',' ');
    }
    private void mine(){
        String phase=s("phase"),status=s("status");
        boolean on=s("switch").equals("ON"),busy=on&&(status.equals("SCANNING")||status.equals("MINING"));
        int beam=busy?GOLD:GRAY;
        for(int y=334;y>=276;y-=29){
            poly(0x273846,48,y,225,y+78,404,y,404,y+27,225,y+105,48,y+27);
            poly(0x182c3e,225,y+78,404,y,404,y+27,225,y+105);
            line(48,y+27,225,y+105,0x69909e,1);line(225,y+105,404,y+27,0x69909e,1);
        }
        poly(0x435b68,48,276,225,200,404,276,225,354);
        poly(0x172935,107,276,225,229,347,276,225,327);
        poly(BLACK,151,306,225,279,303,306,225,337);
        for(int i=0;i<5;i++){
            cube(80+30*i,322+14*i,14,0xa4b0c1,0x597182,0x2f4b5d);
            cube(372-29*i,349+13*i,14,0xfbb965,0xba672e,0x904529);
        }
        cube(321,226,54,0x8ca6b4,0x47596e,0x253d4d);
        line(324,239,352,225,MINT,6);
        for(int[] v:new int[][]{{317,209,285,146},{285,146,228,176}}){
            line(v[0],v[1],v[2],v[3],BLACK,36);
            line(v[0],v[1],v[2],v[3],0x91a3ad,28);
            line(v[0],v[1],v[2],v[3],0x31424d,18);
            line(v[0],v[1],v[2],v[3],beam,4);
            disc(v[0],v[1],17,BLACK);circle(v[0],v[1],13,GRAY,6);disc(v[0],v[1],6,beam);
        }
        rect(203,164,49,41,0x526e7e);rect(212,164,26,41,0x223541);
        rect(202,193,52,6,beam);poly(0xa4bcc5,208,206,248,206,236,222,220,222);
        if(busy){line(228,219,228,334,GOLD,3);disc(228,334,7,WHITE);}
        boolean scan=phase.equals("SCANNING");
        String prog=s(scan?"scan":"dug");
        float pct=-1;
        if(prog.contains("%"))try{pct=Float.parseFloat(prog.substring(0,prog.indexOf('%')));}catch(NumberFormatException ignored){}
        label(scan?l("TARAMA","SCAN"):l("KAZI","MINED"),99,448,21,119,WHITE);
        for(int i=0;i<16;i++)rect(162+i*13,438,11,22,pct>i*6.25?GOLD:0x294152);
        label(pct<0?"—":(tr?"%":"")+round(pct)+(tr?"":"%"),418,448,23,72,GOLD);
        line(463,103,463,461,LINE,2);
        label(l("ÇIKARILAN","EXTRACTED"),624,129,28,270,GOLD);
        for(int i=0;i<3;i++){
            int y=195+i*68;
            line(482,y-34,760,y-34,LINE,1);
            String[] pair=s("yield"+i).split(" BLOCKS / ",2);
            if(pair.length<2){label("—",626,y,22,260,LINE);continue;}
            cube(508,y,16,i==0?WHITE:i==1?GOLD:BLUE,0x577285,0x304254);
            label(resource(pair[1]),607,y,21,144,WHITE);label(pair[0],727,y,23,68,WHITE);
        }
        line(482,366,760,366,LINE,1);
        boolean linked=s("ae").contains(" ITEMS / ");
        label(linked?l("AE2 TAMPONU BAĞLI","AE2 BUFFER LINKED"):l("AE2 TAMPONU YOK","NO AE2 BUFFER"),
            624,397,21,280,linked?MINT:GRAY);
        String detail=switch(status){
            case "BUFFER FULL"->l("Tampon dolu","Buffer full");
            case "NO ENERGY"->l("Enerji yok","No energy");
            case "WAITING FOR MODULE"->l("Modül bekleniyor","No module");
            case "WAITING FOR BUFFER"->l("Tampon bekleniyor","No buffer");
            default->switch(phase){
                case "WAITING RESEARCH"->l("Araştırma gerekli","Study needed");
                case "COMPLETED"->l("Saha tamamlandı","Area complete");
                default->busy?(scan?l("Taranıyor","Scanning"):l("Çıkarılıyor","Extracting")):l("Beklemede","Idle");
            };
        };
        label(detail,624,438,22,275,busy?MINT:GRAY);
        band(l("FREN ","BRAKE ")+brake(),GOLD,on?l("KAZI AÇIK","MINER ON"):l("KAZI KAPALI","MINER OFF"),on?MINT:GRAY);
    }
}
