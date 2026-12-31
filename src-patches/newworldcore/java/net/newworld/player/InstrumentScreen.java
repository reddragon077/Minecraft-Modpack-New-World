package net.newworld.player;

import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.*;
import net.neoforged.neoforge.network.PacketDistributor;
import net.newworld.navigation.Navigation0520GeologyClientState;
import net.newworld.navigation.Navigation0540GeologyClientProgress;
import net.newworld.navigation.Navigation0630GeologyAnalysis;
import net.newworld.navigation.Navigation0694WaypointFix;
import static net.newworld.player.TabletFrame.*;
import static java.lang.Math.*;

/** The locked chest is a read-only wire format. No client-side substitute inventories. */
public abstract class InstrumentScreen extends Screen {
    protected enum Kind {
        RADAR("YAPI RADARI",2,"Yapılar","Jeoloji","Filtreler","Yükseltmeler"),
        NAV("SEYİR TERMİNALİ",4,"Yapılar","Yataklar","Rota"),
        CPU("ROTA BİLGİSAYARI",4,"Uçuş planı","Sıçrama dizisi"),
        EXCAVATOR("MADENCİLİK MODÜLÜ",5,"Genel bakış","Kazı","Aktarım","Yükseltmeler"),
        RESOURCES("MADENCİLİK TERMİNALİ",5,"Kaynak yönetimi","Tarama ve aktarım");
        final String title;final int icon;final String[] tabs;
        Kind(String title,int icon,String... tabs){this.title=title;this.icon=icon;this.tabs=tabs;}
    }
    private final ChestMenu menu;
    private final Kind kind;
    private final Tanik ui=new Tanik(this);
    private int page,source,offset,pages=1;
    private final Set<Integer> deposits=new HashSet<>();
    private static final Pattern PIPE=Pattern.compile("\\s*\\|\\s*"),NUMBER=Pattern.compile("-?\\d+");
    protected InstrumentScreen(ChestMenu menu,Component title,Kind kind){
        super(title);this.menu=menu;this.kind=kind;
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){
        if(minecraft.player!=null&&minecraft.player.containerMenu==menu)minecraft.player.closeContainer();
        else super.onClose();
    }
    private String raw(int i){
        var item=menu.getSlot(i).getItem();
        return item.isEmpty()?"":item.getHoverName().getString();
    }
    private String[] parts(int i){return PIPE.split(raw(i),-1);}
    private static String at(String[] a,int i){return i<a.length?a[i]:"";}
    private String field(int i){return at(parts(i),1);}
    private String value(int i){String s=raw(i);return s.substring(s.indexOf(':')+1).trim();}
    private static int number(String s){
        var match=NUMBER.matcher(s);
        try{return match.find()?Integer.parseInt(match.group()):0;}catch(NumberFormatException ex){return 0;}
    }
    private void action(int id){
        if(minecraft.gameMode!=null&&minecraft.player.containerMenu==menu)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
    }
    private void slotClick(int id,int button){
        if(minecraft.gameMode!=null&&minecraft.player.containerMenu==menu)
            minecraft.gameMode.handleInventoryMouseClick(menu.containerId,id,button,ClickType.PICKUP,minecraft.player);
    }
    private void tab(int target){
        if(target<2)source=target;
        page=target;offset=0;pages=1;
    }
    @Override public boolean mouseClicked(double x,double y,int b){return ui.click(x,y,b);}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){
        if(pages<=1||dy==0)return false;
        offset=clamp(offset+(dy<0?1:-1),0,pages-1);return true;
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        renderBackground(g,mx,my,dt);
        ui.start(g,mx,my,kind.icon,kind.title,kind.tabs[page]);
        try{
            ui.tabs(kind.tabs,page,this::tab);
            switch(kind){
                case RADAR -> radar();
                case NAV -> {if(page==2)plan(false);else discoveries();}
                case CPU -> plan(true);
                case EXCAVATOR -> excavator();
                case RESOURCES -> resources();
            }
        }finally{ui.end();}
    }
    private void pager(int x,int y,int w,int size,int per){
        pages=max(1,(size+per-1)/per);offset=min(offset,pages-1);
        ui.button(x,y,39,20,"‹",MINT,offset>0?()->offset--:null);
        ui.button(x+w-39,y,39,20,"›",MINT,offset+1<pages?()->offset++:null);
        ui.mid((offset+1)+" / "+pages,x+40,y+6,w-80,INK);
    }
    private static String translated(String s){
        if(s.startsWith("CALCULATING"))return s.replace("CALCULATING","Hesaplanıyor");
        if(s.equalsIgnoreCase("campsite"))return "Kamp alanı";
        if(s.startsWith("READY_HOP")&&s.endsWith("_LOADED"))return "Sıçrama "+number(s)+" hazır";
        return switch(s.trim()){
            case "","-" -> "—";
            case "AÇIK","ACIK","ON" -> "Açık";
            case "KAPALI","OFF" -> "Kapalı";
            case "READY" -> "Hazır";
            case "NO ROUTE","NO_ROUTE" -> "Rota yok";
            case "ROUTE_COMPLETE","ROUTE COMPLETE" -> "Rota tamamlandı";
            case "PLAN_READY","ROUTE_READY" -> "Rota hazır";
            case "WAITING_FOR_BUFFER","WAITING FOR BUFFER" -> "Tampon bekleniyor";
            case "BUFFER_FULL","BUFFER FULL" -> "Tampon dolu";
            case "WAITING_FOR_RESEARCH","WAITING_RESEARCH" -> "Araştırma bekliyor";
            case "NO_TARGET","NO TARGET" -> "Hedef seçilmedi";
            case "TRIAL CHAMBERS" -> "Sınama odaları";
            case "BURIED TREASURE" -> "Gömülü hazine";
            case "STRONGHOLD" -> "Yeraltı kalesi";
            case "ANCIENT CITY" -> "Antik şehir";
            case "SCANNING" -> "Taranıyor";
            case "COMPLETE","COMPLETED" -> "Tamamlandı";
            case "EXTRACTION","MINING" -> "Çıkarılıyor";
            case "IDLE","WAITING" -> "Beklemede";
            case "NO SIGNAL" -> "Sinyal yok";
            case "NO EXTERIOR" -> "Dış konum yok";
            case "NO SHIP LINK" -> "Gemi bağlantısı yok";
            case "SCAN ERROR" -> "Tarama hatası";
            case "INSUFFICIENT FE","NO ENERGY" -> "Enerji yetersiz";
            case "COOLDOWN" -> "Soğutuluyor";
            case "LOCKED" -> "Çekili";
            case "BLOCKED" -> "Kilitli";
            case "RELEASED" -> "Serbest";
            case "UNKNOWN" -> "Bilinmiyor";
            case "UNKNOWN STRUCTURE" -> "Tanımsız yapı";
            case "CONNECTED" -> "Bağlı";
            case "SMART AUTO" -> "Akıllı aktarım";
            case "FORCE REPLICATION" -> "Yalnızca replikasyon";
            case "ROUTING PAUSED" -> "Aktarım durdu";
            case "REPLICATION" -> "Replikasyon";
            case "HOLD" -> "Beklet";
            case "AE TRANSFER" -> "AE ağı";
            case "AUTO" -> "Otomatik";
            case "WAITING RESEARCH","WAITING FOR RESEARCH" -> "Araştırma bekliyor";
            case "CROSS_DIM","DIFFERENT DIMENSION" -> "Farklı boyut";
            case "DISTANCE UNAVAILABLE" -> "Mesafe yok";
            case "minecraft:overworld","OVERWORLD","overworld" -> "Yeryüzü";
            case "minecraft:the_nether","THE_NETHER" -> "Nether";
            case "minecraft:the_end","THE_END" -> "End";
            default -> PanelText.label(s).replace(" items"," eşya").replace(" tur"," tür")
                    .replace(" staged"," hazır").replace(" pushed"," gönderildi")
                    .replace("CONNECTED","Bağlı").replace("WAITING","Bekliyor")
                    .replace("Chunks","bölge").replace("blocks/pulse","blok/darbe")
                    .replace("Fortune","Servet").replace(" BLOCKS"," blok").replace('_',' ');
        };
    }
    private record Signal(int button,String name,String dim,int dist,int x,int y,int z){
        String xyz(){return "X "+x+"   Y "+y+"   Z "+z;}
        String distance(){return translated(Navigation0694WaypointFix.distanceText(""+dist));}
    }
    private List<Signal> signals(boolean archive){
        List<Signal> rows=new ArrayList<>();
        if(source==1){
            int i=0;
            for(var hit:Navigation0520GeologyClientState.results()){
                int id=i++;
                if(!archive&&!deposits.isEmpty()&&(!deposits.contains(hit.type())||
                        Navigation0630GeologyAnalysis.resultAnalysisLevel(hit)<3))continue;
                rows.add(new Signal(600+id,translated(Navigation0630GeologyAnalysis.clientLabel(hit)),
                        "",hit.distance(),hit.x(),hit.y(),hit.z()));
            }
        }else if(archive){
            for(int i=10;i<16;i++){
                String data=raw(i);if(!data.startsWith("RECENTS"))continue;
                for(String line:data.split(";")){
                    String[] a=PIPE.split(line);
                    if(a.length<10||!a[0].equals("R")||a[2].isBlank()||a[2].endsWith("DEPOSIT")
                            ||a[4].isBlank()||a[4].equals("?"))continue;
                    int ix=number(a[1]),dist=number(a[5]),x=number(a[6]),y=number(a[7]),z=number(a[8]);
                    if(ix<0||ix>=128||dist<=0&&x==0&&y==0&&z==0)continue;
                    rows.add(new Signal(300+ix,translated(a[2]),translated(a[4]),dist,x,y,z));
                }
            }
            rows.sort(Comparator.comparingInt(Signal::button));
        }else{
            for(int i=16;i<48;i++){
                String[] a=parts(i);
                if(a.length>=7&&a[0].equals("RESULT"))rows.add(new Signal(0,translated(a[1]),a[3],number(a[2]),
                        number(a[4]),number(a[5]),number(a[6])));
            }
        }
        return rows;
    }
    private void radar(){
        boolean geo=source==1;
        var filter=parts(12);
        var picked=labels(at(filter,1));
        var types=Navigation0630GeologyAnalysis.clientAvailableTypes();
        deposits.retainAll(types);
        if(page==2){filters(geo,labels(at(filter,2)),picked,types);return;}
        if(page==3){
            var stats=parts(9);var code=at(stats,1).split(" ");
            int[] lv=new int[5];for(int i=0;i<5;i++)lv[i]=clamp(number(at(code,i)),0,3);
            String[] fx={field(5)+" blok",at(stats,2)+" sektör/sn",at(stats,3)+" blok",
                    "×"+at(stats,4).replace('.',','),"%"+at(stats,5)+" FE"};
            ui.upgrades(true,lv,fx,code.length==5&&stats.length>=6,(i,add)->action((add?710:720)+i));return;
        }
        var rows=signals(false);
        boolean busy=geo?Navigation0520GeologyClientState.scanning():field(2).equals("SCANNING");
        int pct=geo?Navigation0540GeologyClientProgress.progress():number(field(10));
        String status=geo?(Navigation0540GeologyClientProgress.error().isBlank()?
                Navigation0520GeologyClientState.status().split(" // ")[0]:Navigation0540GeologyClientProgress.error()):field(2);
        int chosen=geo?deposits.size():picked.size();
        int range=geo&&Navigation0540GeologyClientProgress.range()>0?Navigation0540GeologyClientProgress.range():number(field(5));
        ui.panel(15,78,166,178);
        ui.text(translated(status),26,88,111,busy?GOLD:MINT);
        ui.text(busy?"%"+pct:"",141,88,35,SUB);
        ui.meter(26,103,144,busy?pct:status.equals("COMPLETE")?100:0,MINT);
        scope(rows,range,busy);
        ui.mid(translated(field(3))+"  /  "+range+" blok",19,230,158,INK);
        ui.mid(geo?Navigation0540GeologyClientProgress.energyCost()+" FE  •  "+Navigation0540GeologyClientProgress.totalTicks()/20+" sn":field(7),19,243,158,SUB);
        ui.button(15,264,166,23,busy?"Tarama sürüyor":geo?"Yatakları tara":"Yapıları tara",MINT,busy?null:()->{
            offset=0;
            if(!geo)action(51);
            else{
                Navigation0540GeologyClientProgress.begin();Navigation0520GeologyClientState.beginScan();
                PacketDistributor.sendToServer(new PlayerFieldSurveyPayload(2));
            }
        });
        ui.text(geo?"Maden yatakları":"Yapı sinyalleri",195,85,146,INK);
        ui.text(rows.size()+" kayıt",342,85,99,BLUE);
        ui.button(435,79,90,20,chosen==0?"Tümü  ›":chosen+" filtre  ›",MINT,()->tab(2));
        pager(354,266,171,rows.size(),6);
        if(rows.isEmpty())ui.empty(191,132,334,2,busy?"Veriler işleniyor":chosen>0?"Eşleşen sinyal yok":"Henüz kayıt yok",
                busy?"Sonuçlar tarama bitince güncellenir.":chosen>0?"Filtreleri kontrol et.":"Soldan taramayı başlat.");
        for(int i=0;i<6&&offset*6+i<rows.size();i++){
            var r=rows.get(offset*6+i);int y=105+i*26;
            ui.panel(191,y,334,23);
            ui.text(r.name,199,y+7,183,INK);ui.text(r.distance(),385,y+7,84,MINT);ui.text("Y "+r.y,470,y+7,51,SUB);
            if(ui.over(191,y,334,23))ui.tooltip=r.xyz();
        }
        int total=geo?rows.size():number(field(6));
        ui.text(total>rows.size()?total+" sinyal • ilk "+rows.size():"Konum için satıra gel",193,272,158,SUB);
    }
    private static List<String> labels(String s){return s.isBlank()?List.of():Arrays.asList(s.split("~"));}
    private void scope(List<Signal> rows,int range,boolean busy){
        int x=98,y=167;
        var origin=NUMBER.matcher(field(7));int cx=origin.find()?number(origin.group()):0,cz=origin.find()?number(origin.group()):0;
        for(int r=16;r<=48;r+=16)for(int i=0;i<64;i++){
            double a=i*PI/32;
            box(ui.g,x+(int)round(r*cos(a)),y+(int)round(r*sin(a)),1,1,0xff508096);
        }
        box(ui.g,x-50,y,101,1,LINE);box(ui.g,x,y-50,1,101,LINE);
        if(busy){
            double a=minecraft.level.getGameTime()%120*PI/60;
            for(int i=5;i<=48;i++)box(ui.g,x+(int)round(i*cos(a)),y+(int)round(i*sin(a)),2,2,MINT);
        }
        for(var r:rows){
            double dx=(double)r.x-cx,dz=(double)r.z-cz;
            double factor=46/max(1,max(range,hypot(dx,dz)));
            box(ui.g,x+(int)round(dx*factor)-1,y+(int)round(dz*factor)-1,3,3,GOLD);
        }
        box(ui.g,x-2,y-2,5,5,MINT);
    }
    private void filters(boolean geo,List<String> labels,List<String> picked,List<Integer> types){
        int count=geo?types.size():labels.size();
        ui.button(15,78,118,21,"Yapılar",geo?SUB:MINT,()->{source=0;offset=0;});
        ui.button(139,78,118,21,"Jeoloji",geo?MINT:SUB,()->{source=1;offset=0;});
        ui.button(329,78,94,21,"Tümünü göster",GOLD,()->{if(geo)deposits.clear();else action(7990);});
        ui.button(429,78,96,21,"‹ Taramaya dön",INK,()->tab(source));
        pager(362,266,163,count,12);
        if(count==0)ui.empty(15,130,510,2,"Filtre listesi boş",geo?"Yatak türleri Seviye III analizle açılır.":"Keşif yaptıkça yeni yapı türleri açılır.");
        for(int j=0;j<12&&offset*12+j<count;j++){
            int id=offset*12+j,x=15+(j%2)*258,y=107+j/2*26;
            boolean selected=geo?deposits.contains(types.get(id)):picked.contains(labels.get(id));
            String label=geo?Navigation0630GeologyAnalysis.clientLabelForType(types.get(id)):labels.get(id);
            ui.button(x,y,252,22,(selected?"[×]  ":"[ ]  ")+translated(label),selected?MINT:INK,()->{
                if(!geo)action(7000+id);
                else if(!deposits.add(types.get(id)))deposits.remove(types.get(id));
            });
        }
        ui.text(geo?"Seçim, bu ekranda gösterilen yatakları süzer.":"Seçim sonraki yapı taramasına uygulanır.",16,272,340,SUB);
    }
    private void discoveries(){
        var rows=signals(true);
        ui.text("Keşif arşivi   /   "+rows.size()+" kayıt",18,84,314,SUB);
        pager(366,78,159,rows.size(),6);
        if(rows.isEmpty())ui.empty(15,128,510,3,"Henüz keşif yok",source==0?"Radar panelinden yapı taraması başlat.":"Jeoloji sayfasından yatakları tara.");
        for(int i=0;i<6&&offset*6+i<rows.size();i++){
            int y=105+i*30;
            var r=rows.get(offset*6+i);
            ui.panel(15,y,510,27);
            ui.text(r.name,24,y+9,158,INK);
            ui.text(source==0?r.dim:r.xyz(),189,y+9,164,SUB);
            ui.text(r.distance(),357,y+9,82,BLUE);
            ui.button(443,y+3,76,21,"Rota  ›",MINT,()->{action(r.button);tab(2);});
            if(ui.over(15,y,421,27))ui.tooltip=r.name+"    /    "+r.xyz();
        }
    }
    private static String xyz(String[] a,int i){
        return "X "+a[i]+"   Y "+a[i+1]+"   Z "+a[i+2];
    }
    private void plan(boolean cpu){
        String[] route=parts(cpu?30:50),t=parts(48);
        boolean target=!cpu&&t.length>=8&&t[0].equals("TARGET")&&!t[1].equals("NONE");
        boolean ready=route.length>=13&&route[0].equals("ROUTE")&&(cpu||target&&t[1].equals(route[2])&&
                t[3].equals(route[3])&&t[5].equals(route[10])&&t[7].equals(route[12]));
        if(cpu&&page==1){
            ui.text("Sıçrama",23,86,96,SUB);ui.text("Varış koordinatları",121,86,249,SUB);ui.text("Mesafe",405,86,106,SUB);
            int n=0;
            for(int i=31;i<=36&&ready;i++){
                String[] a=parts(i);if(a.length<6||!a[0].equals("HOP"))continue;
                int y=104+n++*26;
                ui.panel(15,y,510,23);ui.text("# "+a[1],23,y+7,96,BLUE);
                ui.text(xyz(a,2),121,y+7,270,INK);ui.text(a[5]+" blok",405,y+7,112,MINT);
            }
            if(n==0){
                boolean busy=ready&&route[1].startsWith("CALCULATING");
                ui.empty(15,127,510,4,busy?translated(route[1]):"Sıçrama verisi yok",
                    busy?"Duraklar hesaplama bitince görünecek.":"Seyir terminalinde bir hedef seçip rota hesapla.");
            }
            ui.text(ready&&n>0&&number(route[6])>n?"İlk "+n+" adım gösteriliyor   /   Toplam "+route[6]:"Her adım motor menziline göre hesaplanır.",16,276,508,SUB);
            return;
        }
        String destination=target?translated(t[1]):ready?translated(route[2]):"Hedef bekleniyor";
        String status=ready?translated(route[1]):target?"Hesaplamaya hazır":"Plan bekleniyor";
        ui.starfield(15,80,510,83);
        ui.text(destination,28,92,292,INK);
        ui.text(status,338,92,175,ready?MINT:GOLD);
        box(ui.g,59,121,418,1,0xff47768a);
        for(int i=0;i<3;i++){
            int x=59+i*209,c=i==0?BLUE:i==1?MINT:GOLD;
            round(ui.g,x-6,115,13,13,LINE);round(ui.g,x-3,118,7,7,c);
            ui.mid(i==0?"Kalkış":i==1?"Sıçramalar":"Varış",x-43,140,86,c);
        }
        ui.metric(15,171,166,"Toplam mesafe",target?translated(Navigation0694WaypointFix.distanceText(t[4])):
                ready?translated(Navigation0694WaypointFix.distanceText(route[4])):"—",BLUE);
        ui.metric(187,171,166,"Motor menzili",ready?route[5]+" blok":"—",MINT);
        ui.metric(359,171,166,"Sıçrama sayısı",ready?route[6]:"—",GOLD);
        if(ready||target){
            ui.text("Kalkış",20,227,59,SUB);ui.text(ready?xyz(route,7):"—",83,227,267,INK);
            ui.text("Varış",20,245,59,SUB);ui.text(ready?xyz(route,10):xyz(t,5),83,245,267,INK);
            ui.text(translated(target?t[3]:route[3]),357,227,167,MINT);
        }else ui.text(cpu?"Önce seyir terminalinde hedef seçip rotayı hesapla.":"Yapılar veya Yataklar sayfasından hedef seç.",17,234,508,INK);
        ui.text(cpu?"Menzil ve hız yükseltmeleri radar panelinde.":"Hesaplama tek başına uçuşu başlatmaz.",17,275,333,SUB);
        if(cpu)ui.button(359,267,166,22,"Sıçramaları göster  ›",MINT,()->tab(1));
        else ui.button(359,267,166,22,"Rotayı hesapla",MINT,target&&!(ready&&route[1].startsWith("CALCULATING"))?()->action(500):null);
    }
    private static final int[] MINE_SLOTS={46,48,50,52,44};
    private void excavator(){
        boolean brake=value(10).equals("LOCKED"),running=Set.of("AÇIK","ACIK","ON").contains(value(12));
        if(page==3){
            int[] levels=new int[5];
            // Empty upgrade slots report legacy base labels. Read active values
            // from the same ship profile used by the server tick, even at MK 0.
            var profile=PIPE.split(value(41));
            String[] effects={translated(at(profile,0)).replace("chunks","bölge").replace('x','×'),
                at(profile,1).replace("s"," sn").replace('.',','),at(profile,2).replace(" FE"," FE/blok"),
                translated(at(profile,3)),"1 blok/darbe"};
            for(int i=0;i<5;i++){
                String[] a=PIPE.split(value(MINE_SLOTS[i]));
                levels[i]=switch(a[0].split("/")[0]){case "III" -> 3;case "II" -> 2;case "I" -> 1;default -> 0;};
                if(i==4&&a.length>=2)effects[i]=translated(a[1]);
            }
            ui.upgrades(false,levels,effects,!running&&profile.length>=4,(i,add)->slotClick(MINE_SLOTS[i],add?0:1));return;
        }
        if(page==2){
            metricLine(0,"Aktarım modu",translated(value(45)),MINT);
            metricLine(1,"Toplama",translated(value(43)),BLUE);
            metricLine(2,"AE ağı",translated(value(49)),BLUE);
            metricLine(3,"Replikasyon",translated(value(53)),GOLD);
            ui.text("Öğe kuralları için madencilik terminalini aç.",16,270,337,SUB);
            ui.button(360,262,165,23,"Aktarım modunu değiştir",MINT,()->slotClick(45,0));return;
        }
        ui.starfield(15,80,510,62);
        ui.text(translated(value(4)),28,92,245,MINT);
        ui.text("Tarama   "+value(23),366,92,150,INK);ui.meter(28,117,484,number(value(23)),MINT);
        int[] ids=page==0?new int[]{10,12,14,19,21,30}:new int[]{28,30,32,34,35,37};
        String[] names=page==0?new String[]{"El freni","Kazı anahtarı","Güvenlik kilidi","Bölge","Boyut","Hedefler"}:
                new String[]{"Taranan","Bulunan","Çıkarılan","Tanımsız","Kuyruk","Temizlenen tehlike"};
        for(int j=0;j<6;j++)ui.metric(15+j%3*172,149+j/3*50,166,names[j],translated(value(ids[j])),j%3==2?GOLD:BLUE);
        ui.text("Gemi   "+value(39)+" FE",17,254,306,INK);
        ui.text(page==0?brake?"Kazı dış kalkandan bağımsız çalışır.":"Kazıya başlamak için el frenini çek.":
                translated(value(41)).replace("chunks","bölge"),17,273,325,SUB);
        if(page==0)ui.button(360,255,165,27,running?"Kazıyı durdur":"Kazıyı başlat",running?GOLD:MINT,brake?()->slotClick(12,0):null);
        else ui.button(360,255,165,27,"Aktarım ayarları  ›",MINT,()->tab(2));
    }
    private void metricLine(int i,String name,String value,int c){
        int y=80+i*43;ui.panel(15,y,510,37);
        ui.text(name,28,y+15,139,c);ui.text(value,170,y+15,343,INK);
    }
    private void resources(){
        String[] scan=parts(7);
        if(page==1){
            metricLine(0,"İşlem",translated(at(scan,1)),MINT);
            metricLine(1,"Tarama",translated(raw(52)).replace("SURVEY | ","").replace("IDENTIFIED","Tanımlı").replace("UNKNOWN","Tanımsız").replace("HAZARDS","Tehlike"),BLUE);
            metricLine(2,"Kazı",raw(53).replace("EXTRACTION | ","").replace("QUEUED","Sırada").replace("MINED","Çıkarılan").replace("HAZARDS CLEARED","Temizlenen"),GOLD);
            metricLine(3,"Geçici depolar","Toplama "+field(4)+"    /    AE "+field(5)+"    /    Replikasyon "+field(6),MINT);
            ui.text("Aktarım   /   "+translated(field(3)),17,265,330,SUB);
            ui.button(359,260,166,23,"‹ Kaynaklara dön",MINT,()->tab(0));return;
        }
        ui.text("Kaynak   /   "+field(2),19,85,175,SUB);
        ui.text("Öncelik",205,85,76,SUB);ui.text("Tut",301,85,54,SUB);
        ui.text("Hedef",385,85,66,SUB);ui.text("Koru",474,85,47,SUB);
        boolean empty=true;
        for(int i=0;i<5;i++){
            int slot=9+i*7,y=101+32*i;
            String[] a=parts(slot);
            if(a.length<2||!a[0].equals("RESOURCE"))continue;
            empty=false;ui.panel(15,y,510,29);
            ui.text(at(a,2).isBlank()?a[1]:a[2],21,y+4,150,INK);
            ui.text("Kalan "+at(a,4).replace("REMAIN=","")+" / "+at(a,3).replace("FOUND=",""),21,y+17,151,SUB);
            if(ui.over(16,y,159,28))ui.tooltip=a[1]+"   •   "+translated(at(a,5).replace("STATE=",""));
            for(int j=0;j<2;j++){
                int x=178+j*91,id=slot+1+j*2;
                ui.button(x,y+4,18,21,"−",SUB,()->slotClick(id,0));
                ui.mid(field(id),x+19,y+10,47,INK);
                ui.button(x+67,y+4,18,21,"+",BLUE,()->slotClick(id+1,0));
            }
            ui.button(361,y+4,96,21,translated(field(slot+5)),MINT,()->slotClick(slot+5,0));
            ui.button(462,y+4,57,21,translated(field(slot+6)),GOLD,()->slotClick(slot+6,0));
            if(ui.over(462,y,57,28))ui.tooltip="Açıkken bu kaynak parçalanmaz.";
        }
        if(empty)ui.empty(15,126,510,5,translated(at(scan,1)),at(scan,1).contains("RESEARCH")?
                "Tanımsız hedefler için araştırmayı tamamla.":"Tanımlanan kaynaklar burada listelenir.");
        ui.text(translated(field(3))+"   /   "+translated(at(scan,1)),16,273,299,MINT);
        int current=number(field(0)),total=number(at(field(0).split("/"),1));
        ui.button(329,265,60,21,"‹ Geri",INK,current>1?()->slotClick(0,0):null);
        ui.mid(field(0),390,272,70,INK);ui.button(462,265,63,21,"İleri ›",INK,current<total?()->slotClick(1,0):null);
    }
}
