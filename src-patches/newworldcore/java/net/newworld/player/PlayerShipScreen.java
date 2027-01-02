package net.newworld.player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.newworld.config.NewWorldTuning;

/** The original six panel indices are part of the survey and emergency handlers. */
public final class PlayerShipScreen extends Screen implements HudText.Localizer {
    private static final int W=TabletFrame.WIDTH,H=TabletFrame.HEIGHT, TEAL=0xff69eed0, LIGHT=0xffdaeaf2, MUTED=0xff9ebac7, GOLD=0xffffce64;
    private static final String[] TAB_EN={"Overview","Survey","Discoveries","Navigation","Mining","Emergency","Voyage"};
    private static final String[] TAB_TR={"Özet","Tarama","Keşifler","Seyir","Madencilik","Acil dönüş","Sefer"};
    private static final String[] NAMES={"Köz","Kırağı","Arşiv","Yarık","Yankı"};
    private static final String[] KEYS={"koz","kiragi","arsiv","yarik","yanki"};
    private static final String[] SAMPLES={"Kızıl kum","Kar topu","Kum","Kırık taş","Toprak"};
    private static final String[] SAMPLES_EN={"Red sand","Snowball","Sand","Cobblestone","Dirt"};
    private final List<Action> actions=new ArrayList<>();
    private record Action(int x,int y,int w,int h,String key) {
        boolean hit(double mx,double my) { return mx>=x && mx<x+w && my>=y && my<y+h; }
    }
    private int tab;
    private String status="Ready.";
    private long requested;
    private boolean tr, journal;
    public PlayerShipScreen(){this(0);}
    PlayerShipScreen(int initial){this(initial,false);}
    PlayerShipScreen(int initial,boolean diary) {
        super(Component.translatable("key.newworldcore.player_ship_interface"));
        tab=initial;
        journal=diary;
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public String localize(String value){return HudText.translate(value,tr);}
    private String pick(String turkish,String english){return tr?turkish:english;}
    private float scale(){return TabletFrame.fit(this,W,H);}
    private int left(){return (width-W)/2;}
    private int top(){return (height-H)/2;}
    private int px(double x){return (int)Math.floor((x-width/2f)/scale()+width/2f);}
    private int py(double y){return (int)Math.floor((y-height/2f)/scale()+height/2f);}
    private void text(GuiGraphics g,String s,int x,int y,int color){
        g.drawString(font,s,x,y,color,false);
    }
    private void put(GuiGraphics g,String s,int x,int y,int color,int w){
        text(g,font.plainSubstrByWidth(s,w),left()+x,top()+y,color);
    }
    private void rect(GuiGraphics g,int x,int y,int w,int h,int color){
        if(w>=16&&h>=14)TabletFrame.round(g,left()+x,top()+y,w,h,color);
        else g.fill(left()+x,top()+y,left()+x+w,top()+y+h,color);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        tr="tr_tr".equals(minecraft.getLanguageManager().getSelected());
        PlayerShipLink0680.beforeRender(this);
        super.render(g,mx,my,partial);
        g.fill(0,0,width,height,NewWorldTuning.guiPlayerBackdropArgb());
        int x=px(mx)-left(), y=py(my)-top();
        actions.clear();
        g.pose().pushPose();
        g.pose().translate(width/2f,height/2f,0);
        g.pose().scale(scale(),scale(),1);
        g.pose().translate(-width/2f,-height/2f,0);
        try {
            TabletFrame.frame(g,left(),top(),W,H,TEAL,TabletFrame.home(W,H,x,y));
            g.fillGradient(left(),top(),left()+W,top()+H,0xff102a39,TabletFrame.BG);
            TabletFrame.box(g,left(),top(),W,34,TabletFrame.BG);
            TabletHome.icon(g,left()+16,top()+8,0,TEAL);
            put(g,pick("T A N I K    /    GEMİ PANELİ","T A N I K    /    SHIP PANEL"),44,13,LIGHT,178);
            rect(g,225,5,57,24,x>=225&&x<282&&y>=5&&y<29?0xff235568:0xff193d4c);
            put(g,pick("‹ Ana","‹ Home"),236,13,TEAL,43);
            rect(g,501,5,25,24,x>=501&&x<526&&y>=5&&y<29?0xff235568:0xff193d4c);
            put(g,"×",510,13,TabletFrame.CORAL,14);
            for(int i=0;i<TAB_EN.length;i++){
                int id=PlayerDiscoveries0650.tabAtIndex(i), start=10+i*75;
                boolean active=id==tab, hover=x>=start && x<start+70 && y>=44 && y<68;
                rect(g,start,44,70,24,hover?0xff26576a:0xff193d4c);
                if(active) rect(g,start+4,66,62,2,TEAL);
                String name=(tr?TAB_TR:TAB_EN)[id];
                put(g,name,start+(70-font.width(name))/2,53,active?TEAL:LIGHT,70);
            }
            rect(g,10,76,520,212,TabletFrame.DEEP);
            switch(tab) {
                case 0 -> PlayerOverview0670.render(this,g,left(),top());
                case 1 -> survey(g,x,y);
                case 6 -> voyage(g,x,y);
                default -> PlayerDiscoveries0650.renderContent(this,g,left(),top(),x+left(),y+top());
            }
            PlayerShipLink0680.afterRender(this,g);
        } finally { g.pose().popPose(); }
    }
    private void survey(GuiGraphics g,int x,int y) {
        put(g,pick("SAHA TARAMASI","FIELD SURVEY"),26,91,TEAL,484);
        put(g,pick("Yakındaki bulgular geminin keşif defterine işlenir.","Nearby finds are recorded in the ship database."),26,112,LIGHT,484);
        put(g,localize(NewWorldTuning.playerSurveyDetailLine()),26,132,MUTED,484);
        for (int i=0;i<2;i++) {
            int start=26+240*i;
            rect(g,start,158,220,42,x>=start && x<start+220 && y>=158 && y<200?0xff205365:0xff122f3d);
            put(g,i==0?pick("Yapı taraması","Structure scan"):pick("Jeolojik tarama","Geological scan"),start+12,167,LIGHT,195);
            put(g,i==0?pick("Yakındaki yapıları tanı","Identify structures"):pick("Maden yataklarını tanı","Identify deposits"),start+12,183,TEAL,195);
        }
        rect(g,26,220,460,34,0xff102633);
        put(g,localize(status),36,230,LIGHT,440);
        PlayerFieldSurvey0507Progress.renderProgress(this,g,left(),top(),status);
    }
    private void button(GuiGraphics g,int x,int y,int w,int h,String title,String key,int mx,int my){
        Action a=new Action(x,y,w,h,key);
        boolean enabled=key!=null;
        if(enabled) actions.add(a);
        rect(g,x,y,w,h,enabled?(a.hit(mx,my)?0xff246273:0xff16404e):0xff132731);
        rect(g,x,y,2,h,enabled?TEAL:0xff35505d);
        put(g,title,x+9,y+(h-8)/2,enabled?LIGHT:MUTED,w-14);
    }
    private String time(int t){return String.format(Locale.ROOT,"%02d:%02d",t/60,t%60);}
    static net.minecraft.nbt.CompoundTag environment;
    private boolean conditions,provisions,dietDetails,preflight;
    private int dietColor(int n){
        return n<=ProvisionRules.CRITICAL?TabletFrame.CORAL:n<=ProvisionRules.DEFICIT?0xffffad70:n<ProvisionRules.LOW?GOLD:TEAL;
    }
    private String bonusLine(int[] diet,boolean home){
        int tier=ProvisionRules.balance(diet);
        if(tier==0)return pick("Beş grubu da 60'a çıkar.","Raise all five groups to 60.");
        String name=tier==2?pick("Denge II","Balance II"):pick("Denge I","Balance I");
        return name+(home?pick("  /  Hazır  ","  /  Ready  "):pick("  /  Kalan  ","  /  Left  "))
                +time(ProvisionRules.remaining(diet,environment.getInt("mealSeconds")));
    }
    private void dietReport(GuiGraphics g,int[] diet,boolean home){
        int tier=ProvisionRules.balance(diet),low=ProvisionRules.least(diet);
        int goal=tier==0?ProvisionRules.BALANCED:ProvisionRules.OPTIMAL;
        int accent=tier==2?TabletFrame.BLUE:TEAL;
        String[] headers=tr?new String[]{"BESİN","DÜZEY","SAHA ETKİSİ","ÖNERİLEN ÖĞÜN"}:
                new String[]{"NUTRIENT","LEVEL","FIELD EFFECT","SUGGESTED FOOD"};
        int[] offsets={34,127,243,371};
        for(int j=0;j<4;j++)put(g,headers[j],offsets[j],116,MUTED,130);
        for(int i=0;i<ProvisionRules.SIZE;i++){
            int n=diet[i],yy=130+i*21,tint=tier>0?accent:dietColor(n);
            rect(g,24,yy,491,19,i%2==0?0xff142f3c:0xff102732);
            put(g,(tr?ProvisionRules.TR:ProvisionRules.EN)[i],34,yy+6,LIGHT,89);
            rect(g,127,yy+8,65,4,0xff354e5c);
            if(n>0)rect(g,127,yy+8,Math.max(1,65*n/100),4,tint);
            if(tier<2)rect(g,127+65*goal/100,yy+6,1,8,LIGHT);
            put(g,n+"%",199,yy+6,tint,40);
            String effect=ProvisionRules.effect(i,diet,tr);
            if(effect.isEmpty())effect=n<ProvisionRules.LOW?pick("Uyarı","Warning"):"Normal";
            put(g,effect,243,yy+6,tint,122);
            String item=Component.translatable("item.minecraft."+ProvisionRules.IDEAS[i]).getString();
            put(g,item,371,yy+6,n<goal?LIGHT:MUTED,137);
        }
        if(diet[low]<=ProvisionRules.DEFICIT){
            put(g,pick("0–10 ağır   /   11–25 hafif   /   26'da ceza kalkar   /   Beşi de 60 olursa Denge I",
                    "0–10 severe   /   11–25 mild   /   26 clears penalties   /   All at 60 for Balance I"),26,242,LIGHT,487);
        }else{
            put(g,bonusLine(diet,home),26,242,accent,198);
            String next=tier==2?pick("Süre bitince Denge I'e geçersin.","Balance I follows when time runs out."):
                    (tr?ProvisionRules.TR:ProvisionRules.EN)[low]+"  +"+(goal-diet[low])+pick("  /  Hedef  ","  /  Goal  ")+goal;
            put(g,next,243,242,LIGHT,266);
        }
        String tip=home?pick("Tokken 80'in altındaki gruplar için önerilen yemekle eğil ve sağ tıkı basılı tut.",
                "If full, sneak and hold Use with the suggested food for a group below 80."):
                diet[low]<=ProvisionRules.DEFICIT?pick("Tokken eksik besin için önerilen yemeği eline al, eğil ve sağ tıkı basılı tut.",
                "If full, hold the suggested food for a deficiency, sneak and hold Use."):
                pick("En düşük grup kademeyi belirler. Denge I için 60, Denge II için 80 gerekir.",
                "The lowest group sets the tier. Balance I needs 60, Balance II needs 80.");
        put(g,tip,26,259,MUTED,487);
    }
    private void supplies(GuiGraphics g,int x,int y){
        var v=environment;
        boolean home=v!=null&&v.getBoolean("home");
        String title=home?pick("GEMİDE  /  ETKİLER ASKIDA","ABOARD  /  EFFECTS PAUSED"):pick("SAHADA  /  BESİN DENGESİ","FIELD  /  NUTRITION");
        put(g,dietDetails?title:pick("SU VE BESLENME","WATER AND NUTRITION"),26,91,TEAL,235);
        button(g,271,86,127,18,dietDetails?pick("‹ Beslenme","‹ Nutrition"):pick("Besin etkileri ›","Diet effects ›"),"diet",x,y);
        button(g,406,86,108,18,pick("‹ Sefer","‹ Voyage"),"supplies",x,y);
        if(v==null||v.getIntArray("diet").length!=ProvisionRules.SIZE){put(g,pick("Bağlanıyor…","Connecting..."),26,122,MUTED,200);return;}
        if(dietDetails){dietReport(g,v.getIntArray("diet"),home);return;}
        int water=v.getInt("water"),sips=v.getInt("sips");
        rect(g,24,111,219,164,0xff102732);
        rect(g,251,111,264,164,0xff102732);
        int blue=0xff59dfff;
        put(g,pick("İÇME SUYU","HYDRATION"),35,122,LIGHT,120);
        put(g,water+"%",196,122,water<=35?GOLD:blue,40);
        rect(g,35,137,195,4,0xff354e5c);
        if(water>0)rect(g,35,137,195*water/100,4,blue);
        put(g,sips<0?pick("Su yuvası boş","Water slot empty"):pick("Matara   ","Canteen   ")+sips+pick(" / 4 yudum"," / 4 sips"),35,152,LIGHT,193);
        for(int i=0;i<4;i++)rect(g,35+49*i,166,46,5,i<sips?blue:0xff354e5c);
        String key=ShipControls.DRINK.getTranslatedKeyMessage().getString();
        button(g,35,180,194,21,pick("Bir yudum iç  +20   ","Drink  +20   ")+key,sips>0&&water<100?"su":null,x,y);
        button(g,35,206,194,21,home?pick("Matarayı doldur","Refill canteen"):pick("Dolum için gemiye dön","Refill aboard"),home&&sips>=0&&sips<4?"doldur":null,x,y);
        put(g,pick("Curios → Su veya elde matara","Water slot or held canteen"),35,238,MUTED,196);
        put(g,pick("Su şişesi de 20 puan verir.","Bottled water also gives 20."),35,254,MUTED,196);
        int[] diet=v.getIntArray("diet");
        int low=ProvisionRules.least(diet);
        for(int i=0;i<ProvisionRules.SIZE;i++){
            int yy=123+i*18,n=diet[i],color=dietColor(n);
            put(g,(tr?ProvisionRules.TR:ProvisionRules.EN)[i],262,yy,LIGHT,84);
            rect(g,350,yy+2,112,5,0xff354e5c);
            if(n>0)rect(g,350,yy+2,n*112/100,5,color);
            put(g,n+"%",471,yy,color,39);
        }
        int meal=v.getInt("meal");
        put(g,meal>0?pick("Son öğünün katkısı   ","Last meal benefit   ")+meal+"%":pick("İlk öğün bekleniyor","Waiting for first meal"),262,219,MUTED,241);
        if(diet[low]>=ProvisionRules.BALANCED){
            put(g,bonusLine(diet,home),262,236,TEAL,244);
            put(g,ProvisionRules.effect(ProvisionRules.MINERALS,diet,tr)+pick("  /  4 ek bonus","  /  4 other bonuses"),262,254,LIGHT,244);
            return;
        }
        if(diet[low]<ProvisionRules.LOW){
            String item=Component.translatable("item.minecraft."+ProvisionRules.IDEAS[low]).getString();
            put(g,pick("Öneri   ","Try   ")+item,262,236,GOLD,244);
        }else put(g,pick("En düşük   ","Lowest   ")+(tr?ProvisionRules.TR:ProvisionRules.EN)[low],262,236,TEAL,244);
        if(diet[low]<=ProvisionRules.DEFICIT)
            put(g,home?pick("Gemide etkiler askıda","Effects paused aboard"):ProvisionRules.effect(low,diet,tr),262,254,dietColor(diet[low]),243);
        else put(g,bonusLine(diet,home),262,254,MUTED,243);
    }
    private void gauge(GuiGraphics g,int y,String name,int value,int color){
        put(g,name,32,y,LIGHT,119);
        put(g,value+"%",169,y,value>=70?GOLD:color,54);
        rect(g,32,y+13,181,3,0xff365262);
        rect(g,32,y+13,Math.clamp(value,0,100)*181/100,3,color);
    }
    private void checkLine(GuiGraphics g,int x,int y,String label,String value,boolean good){
        put(g,label,x,y,MUTED,124);
        put(g,value,x+127,y,good?TEAL:GOLD,96);
    }
    private void checklist(GuiGraphics g,ExpeditionStatus s,int x,int y){
        button(g,406,86,108,18,pick("‹ Sefer","‹ Voyage"),"preflight",x,y);
        put(g,pick("KÖZ   /   UÇUŞ ÖNCESİ","EMBER   /   PREFLIGHT"),26,91,TEAL,350);
        var v=environment;
        if(v==null||!v.contains("jumpWE")){
            put(g,pick("Gemi bağlantısı bekleniyor","Waiting for ship link"),26,120,MUTED,450);return;
        }
        rect(g,22,111,242,118,0xff102732);
        rect(g,270,111,244,118,0xff102732);
        int we=v.getInt("jumpWE"),need=v.getInt("needPearls"),gas=v.getInt("gasSeconds");
        int sips=v.getInt("sips");
        String ok=pick("Hazır","Ready"),no=pick("Eksik","Missing");
        boolean back=v.getBoolean("atKoz");
        put(g,back?pick("YERYÜZÜ’NE DÖNÜŞ","RETURN TO EARTH"):pick("GİDİŞ VE DÖNÜŞ","ROUND TRIP"),32,119,LIGHT,220);
        checkLine(g,32,137,pick("Sürücü","Drive"),v.getBoolean("driveReady")?ok:no,v.getBoolean("driveReady"));
        checkLine(g,32,155,pick("Uçuş · 1000 WE","Jump · 1000 WE"),we+" WE",we>=1000);
        checkLine(g,32,173,pick("Yakıt toplama","Fuel harvesting"),v.getBoolean("fuelOn")?pick("Açık","On"):pick("Kapalı","Off"),v.getBoolean("fuelOn"));
        checkLine(g,32,191,pick("İnci / kredi","Pearls / credit"),v.getInt("pearls")+" / "+v.getInt("pearlWE")+" WE",true);
        checkLine(g,32,209,pick("Eksik inci","Pearls needed"),String.valueOf(need),need==0);
        put(g,pick("KORUMA VE KUMANYA","PROTECTION AND SUPPLIES"),280,119,LIGHT,220);
        checkLine(g,280,137,pick("Yoğun gaz · Y ≤ 68","Gas · Y ≤ 68"),time(gas),gas>=60);
        checkLine(g,280,155,pick("Isıl astar","Thermal liner"),v.getBoolean("liner")?ok:no,v.getBoolean("liner"));
        checkLine(g,280,173,pick("Yerçekimi","Gravity"),v.getInt("anchor")>0?ok:no,v.getInt("anchor")>0);
        checkLine(g,280,191,pick("Matara","Canteen"),sips<0?no:sips+" / 4",sips==4);
        checkLine(g,280,209,pick("Gemi yemeği","Ship meal"),v.getBoolean("packed")?ok:no,v.getBoolean("packed"));
        put(g,pick("Her yön 1000 WE. ME ve sandıklar sayılmaz.","1000 WE each way. ME and chests excluded."),26,238,LIGHT,300);
        String tip;
        int seconds=ExpeditionStatus.chargeSeconds(we,v.getInt("warpRate"));
        if(need>0)tip=pick("Eksik incileri tamamla. Konsoldan yükle.","Gather missing pearls. Load at the console.");
        else if(ExpeditionStatus.missingPearls(we,v.getInt("pearlWE"),0,back)>0)
            tip=pick("Çantadaki incileri araştırma konsoluna yükle.","Load carried pearls at the research console.");
        else if(we<1000&&!v.getBoolean("fuelOn"))tip=pick("Dolum için Yakıt Toplama’yı aç.","Enable fuel harvesting to recharge.");
        else if(seconds>0)tip=pick("FE yeterliyse en az ","With FE, allow at least ")+time(seconds)+pick(" • dk/sn"," • min/sec");
        else if(seconds<0)tip=pick("Warp çeviricisini kontrol et.","Check the warp converter.");
        else if(back)tip=pick("Dönüş enerjisi hazır.","Return energy ready.");
        else tip=pick("İnişte FE ile yeniden doldur. Yedek filtre al.","Recharge with FE on landing. Pack spare filters.");
        put(g,tip,26,254,MUTED,305);
        int cooling=v.getInt("coolingSeconds");
        boolean can=cooling==0&&s.home()&&(back||s.unlocked(0))&&s.air()>=60&&s.induction()==0&&we>=1000&&v.getBoolean("driveReady");
        String label=!back&&!s.unlocked(0)?pick("Çip gerekli","Chip needed"):!v.getBoolean("driveReady")?pick("Sürücü gerekli","Drive needed"):
            we<1000?pick("1000 WE gerekli","1000 WE needed"):cooling>0?pick("Soğuma ","Cooldown ")+time(cooling):!can?pick("Uçuş kapalı","Flight locked"):
            back?pick("Yeryüzü’ne dön","Return to Earth"):v.getBoolean("prepared")?pick("Köz’e uç","Fly to Ember"):pick("Eksiklerle uç","Fly anyway");
        button(g,338,238,176,28,label,can?(back?"dunya":"koz"):null,x,y);
    }
    private void climate(GuiGraphics g,int x,int y){
        var v=environment;
        button(g,406,86,108,18,pick("‹ Sefer","‹ Voyage"),"environment",x,y);
        if(v==null)return;
        int site=v.getInt("site"),heat=v.getInt("thermal"),air=v.getInt("left");
        String place=site==0?pick("Güvenli iklim","Normal climate"):SurfaceRules.WORLDS.get(site).name();
        put(g,pick("ÇEVRE   /   ","ENVIRONMENT   /   ")+place+"   •   "+v.getInt("gravity")+"% g"+
            (v.getBoolean("shield")?pick("   •   Kalkan etkin","   •   Shield on"):""),22,91,TEAL,375);
        rect(g,20,110,205,169,0xff102732);
        gauge(g,120,heat<0?pick("Soğuk","Cold"):pick("Isı","Heat"),Math.abs(heat),heat<0?0xff96ceff:GOLD);
        gauge(g,144,pick("Zehir","Toxins"),v.getInt("toxin"),0xffa1e688);
        gauge(g,168,pick("Işınım tozu","Fallout"),v.getInt("dust"),0xffff9768);
        String filter=air==0?pick("Filtresiz","No filter"):(v.getBoolean("sealed")?pick("Tüp ","Tank "):pick("Karbon ","Carbon "))+air;
        int gas=v.getInt("gas");
        put(g,(tr?Atmosphere.gas(gas):switch(gas){case 1->"Spores";case 2->"Gas";case 3->"Steam";default->"Clear";})+"  /  "+filter,32,194,LIGHT,181);
        put(g,(v.getBoolean("liner")?pick("Astar","Liner"):"—")+"   /   "+switch(v.getInt("anchor")){
            case 1->pick("Çapa","Anchor");case 2->pick("Atalet kafesi","Frame");default->pick("Serbest","Free");},32,210,LIGHT,181);
        put(g,pick("Gezegen ışınımı   ","Planetary flux   ")+v.getInt("flux")+" / 4",32,227,GOLD,181);
        if(v.contains("dose")){
            put(g,String.format(Locale.ROOT,pick("Ortam  %.3g Sv/h","Local  %.3g Sv/h"),v.getDouble("ambient")),32,243,LIGHT,181);
            put(g,String.format(Locale.ROOT,pick("Kişisel  %.3g Sv","Personal  %.3g Sv"),v.getDouble("dose")),32,259,LIGHT,181);
        }else put(g,pick("Ölçüm için doz ölçer tak.","Equip a dosimeter."),32,248,MUTED,181);
        put(g,pick("YÜZEY REHBERİ","SURFACE GUIDE"),240,113,TEAL,270);
        for(int k=1;k<SurfaceRules.WORLDS.size();k++){
            var world=SurfaceRules.WORLDS.get(k);
            int yy=128+(k-1)*23;
            if(k==site)rect(g,235,yy-4,285,20,0xff164450);
            put(g,world.name(),241,yy,k==site?TEAL:LIGHT,49);
            put(g,k==5?"70–130%":world.gravity()+"%",292,yy,GOLD,49);
            String risk=tr?world.hazard():switch(k){
                case 1->"Heat and heavy gas";case 2->"Cold and steam";
                case 3->"Spores and radiation";case 4->"High radiation";default->"Gravity waves and radiation";};
            put(g,risk,345,yy,LIGHT,176);
        }
        String tip=tr?SurfaceRules.WORLDS.get(site).advice():switch(site){
            case 1->"Stay above Y 68. Cool down in shade.";case 2->"Stay above Y 72 or use a sealed filter.";
            case 3->"Open air clears spores. Cover lowers flux.";case 4->"Stay above Y 64 under cover.";
            case 5->"Stay above Y 68. Equip an inertial frame.";default->"No planet hazards here.";};
        put(g,tip,240,246,GOLD,280);
        put(g,pick("Lab → Çevre • Curios   /   Toz için arındırma","Lab → Environment • Curios   /   Rinse fallout"),240,263,MUTED,280);
    }
    private void voyage(GuiGraphics g,int x,int y){
        long now=System.nanoTime();
        if (now-requested>=1_000_000_000L) {
            requested=now;
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new PlayerFieldSurveyPayload(ExpeditionStatus.REQUEST));
        }
        var s=ExpeditionStatus.current();
        if(s==null){put(g,pick("Sefer verileri alınıyor…","Receiving telemetry..."),26,95,MUTED,470);return;}
        if(!s.crew()){
            put(g,pick("Kendi geminde süreli keşfi etkinleştir.","Enable timed expeditions aboard your ship."),26,95,LIGHT,480);
            button(g,26,132,212,26,pick("Sefere katıl","Join crew"),"basla",x,y);
            return;
        }
        if(preflight){checklist(g,s,x,y);return;}
        if(provisions){supplies(g,x,y);return;}
        if(conditions){climate(g,x,y);return;}
        if(journal){drawJournal(g,x,y);return;}
        String here=minecraft.level.dimension().location().toString();
        int site=-1;
        for(int i=0;i<KEYS.length;i++) if(here.equals((i==4?"ikincievren:":"sefer:")+KEYS[i])) site=i;
        rect(g,24,88,224,187,0xff102732);
        button(g,162,94,74,18,pick("Çevre","Climate"),"environment",x,y);
        put(g,pick("YAŞAM DESTEĞİ","LIFE SUPPORT"),36,100,TEAL,195);
        put(g,time(s.air())+" / "+time(s.capacity()),36,119,s.air()<60?GOLD:LIGHT,196);
        rect(g,36,134,200,4,0xff35505d);
        rect(g,36,134,s.air()*200/s.capacity(),4,s.air()<60?GOLD:TEAL);
        String support=s.home() ? (s.air()<s.capacity() ? pick("Gemide  /  Doluyor","Aboard  /  Recharging")
                : s.capacity()<ExpeditionStatus.MAX ? pick("Sefer becerisi  /  +5 dk","Expedition skill  /  +5 min")
                : pick("Tam dolu  /  En üst kademe","Full  /  Maximum tier"))
                : pick("Sahada  /  Süre bitince dönüş","Outside  /  Auto-return");
        put(g,support,36,146,MUTED,201);
        boolean training=s.home() && s.induction()>0;
        boolean ready=s.air()>=60 && (!training || s.replay());
        button(g,36,163,200,26,training && !s.replay()?pick("Tanıtım • Kapı kilitli","Induction in progress"):s.home()?(ready?pick("Dış kapıdan in","Land outside"):pick("1 dk dolum gerekli","Charge to 1 min")):pick("Gemiye dön","Return to ship"),
                s.home()?(ready?"inis":null):"don",x,y);
        if(s.home() && (!training || s.replay())) {
            button(g,36,196,91,26,s.replay()?pick("Turu bitir","End tour"):pick("Gemi turu","Ship tour"),"tur",x,y);
            button(g,131,196,105,26,pick("Köz hazırlığı","Preflight"),"preflight",x,y);
        } else if(!s.home()&&here.equals("minecraft:overworld")){
            button(g,36,196,200,26,pick("İstasyon 11  /  Saha","Station 11  /  Field"),"sinyal",x,y);
        } else button(g,36,196,200,26,pick("Numune al","Seal sample"),site>=0 && s.unlocked(site)?"numune":null,x,y);
        button(g,36,229,111,26,pick("Beceri günlüğü","Skill log"),"journal",x,y);
        button(g,151,229,85,26,pick("Ağaç ","Tree ")+ShipControls.SKILLS.getTranslatedKeyMessage().getString(),"beceri",x,y);
        button(g,36,258,116,19,pick("Beslenme / Matara","Diet / Canteen"),"supplies",x,y);
        button(g,156,258,80,19,pick("Kurtarma","Recovery"),"kurtarma",x,y);
        if (training) {
            int step=s.induction();
            put(g,pick("GEMİ TANITIMI","SHIP TOUR")+"    "+step+"/"+TOUR_TR.length,264,94,TEAL,244);
            String[] lines=(tr?TOUR_TR:TOUR_EN)[step-1].split("/");
            for(int i=0;i<lines.length;i++) put(g,lines[i],264,114+i*15,i==0?GOLD:LIGHT,245);
            suit(g,x,y,173);
            return;
        }
        put(g,pick("SIÇRAMA","JUMP"),264,94,TEAL,94);
        button(g,368,88,144,20,pick("Overworld’e uç","Fly to Overworld"),s.home()?"dunya":null,x,y);
        for(int i=0;i<KEYS.length;i++){
            boolean open=s.unlocked(i);
            String caption=i==site?pick("Buradasın","Here"):!open?pick("Çip gerekli","Chip needed")
                    :!s.home()?pick("Gemiden başlat","Board first"):!ready?pick("Dolum","Recharging"):pick("Gemiyle uç","Fly ship");
            button(g,264,110+i*26,248,22,(i+1)+"   "+NAMES[i]+"   /   "+caption,
                    open && s.home() && ready?(i==0&&(environment==null||environment.getBoolean("firstKoz"))?"preflight":KEYS[i]):null,x,y);
        }
        if(site>=0) {
            put(g,pick("Ana el • ","Main hand • ")+(tr?SAMPLES:SAMPLES_EN)[site],264,247,GOLD,250);
            put(g,(s.closeRange()?48:96)+pick(" blok uzaklaş, gökyüzü açık olsun."," blocks away, under open sky."),264,261,MUTED,250);
        } else if (s.home()) {
            suit(g,x,y,240);
        } else {
            put(g,pick("Çipi seyir arşivinde konsola okut.","Use the chip at the archive console."),264,247,GOLD,250);
            put(g,pick("Açılan rotalar kalıcıdır.","Unlocked routes stay available."),264,261,MUTED,250);
        }
    }
    private static final String[] LEVELS={
        "Köprü, lab, güç, ME, L2, sentez, ilk sinyal",
        "Yol (m) • 100, 400, 1000, 2500, 5000, 10000, 20000",
        "Taş kaz • 16, 64, 192, 512, 1024, 2048, 4096",
        "İki iz, L2, L3, Köz, Kırağı ve Arşiv numuneleri",
        "Dönüş, hazırlık, demir, altın, inci, Köz ve Yarık",
        "FE, motor, Warp, güç, metal, ME ve sentez"
    };
    private void drawJournal(GuiGraphics g,int mx,int my){
        put(g,"BECERİ GÜNLÜĞÜ   /   Her seviye o sayfaya bir puan verir.",24,86,TEAL,394);
        button(g,421,81,94,18,pick("‹ Sefer","‹ Voyage"),"journal",mx,my);
        for(int i=0;i<SkillJournal.PAGES.length;i++){
            int y=105+i*29;
            rect(g,24,y,491,26,i%2==0?0xff102732:0xff10212d);
            int level=SkillJournal.level(i);
            put(g,SkillJournal.NAMES[i],30,y+5,LIGHT,91);
            for(int j=0;j<7;j++)rect(g,30+10*j,y+18,8,3,j<level?TEAL:0xff385766);
            put(g,level+"/7",111,y+9,GOLD,28);
            put(g,LEVELS[i],142,y+9,LIGHT,293);
            button(g,439,y+3,72,20,pick("Aç  ›","Open  ›"),"beceri"+SkillJournal.PAGES[i],mx,my);
        }
    }
    private static final String[] TOUR_TR={
        "Köprüye bağlan/Sefer verilerini kontrol et.",
        "Quantum zırhını kontrol et/Aşağıdan bir zırh yuvası aç./Envanterin doluysa yer ayır.",
        "ME üretim terminali • X 13/Orta konsolun doğusuna git./Z -2 veya 2 • Üst güverte",
        "Replication • X -12/Batıdaki mor terminallere yaklaş./Z -2 veya 2 • Üst güverte",
        "Yapı radarı • X 14   Z -1/Doğu paneline yaklaş./Seyir terminali hemen yanında.",
        "Madencilik • X -14   Z -1/Batıdaki kazı terminaline yaklaş./Toplama tamponuna göz at.",
        "FE matrisi • X 0   Z -15/Asansör X 0 Z -20 • İki kez eğil./Y 110'da güney kapısına yaklaş.",
        "Motor • X -5   Z -20/Alt katta asansörün batısına git./Y 110 • Motor kapısına yaklaş.",
        "Warp • X 12   Z -20/Doğu koridorunun sonuna yürü./Y 110 • Sıçrama enerjisi burada.",
        "Giriş • X 0   Z -20/Asansörde iki kez zıpla./Y 128'de kapı açılacak."
    };
    private static final String[] TOUR_EN={
        "Connect to the ship/Check expedition data.",
        "Inspect Quantum armor/Open an armor slot below./Leave space in your inventory.",
        "ME crafting terminal • X 13/East of the main console./Z -2 or 2 • Upper deck",
        "Replication • X -12/Approach the western terminals./Z -2 or 2 • Upper deck",
        "Radar • X 14   Z -1/Approach the east panel./Navigation is next to it.",
        "Mining • X -14   Z -1/Approach the west panel./Check the collection buffer.",
        "FE matrix • X 0   Z -15/Lift X 0 Z -20 • Sneak twice./Approach the south door at Y 110.",
        "Engine • X -5   Z -20/Walk west of the lift at Y 110./Approach the engine door.",
        "Warp • X 12   Z -20/Walk east at Y 110./Go to the end of the hall.",
        "Entrance • X 0   Z -20/Jump twice on the lift./The door will unlock at Y 128."
    };
    private void suit(GuiGraphics g,int mx,int my,int y){
        String[] label=tr?new String[]{"Kask","Gövde","Bacak","Bot","Şarj"}:new String[]{"Head","Body","Legs","Feet","Charge"};
        put(g,pick("QUANTUM  /  Takılı zırh","QUANTUM  /  Equipped armor"),264,y,TEAL,240);
        for(int i=0;i<5;i++) button(g,264+i*50,y+13,48,19,label[i],i==4?"zirhsarj":"zirh"+(3-i),mx,my);
        if(y<200) {
            put(g,pick("Kartları parça ekranında tak.","Install cards in the armor menu."),264,y+45,MUTED,243);
            put(g,pick("Şarj • Gemiden en çok 4.000 FE","Charge • Up to 4,000 ship FE"),264,y+61,MUTED,244);
        }
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if(button!=0) return false;
        int sx=px(mx),sy=py(my),x=sx-left(),y=sy-top();
        try {
            if(x>=501&&x<526&&y>=5&&y<29){onClose();return true;}
            if(TabletFrame.home(W,H,x,y)||(x>=225&&x<282&&y>=5&&y<29)){ TabletFrame.homeScreen(this);return true; }
            if(PlayerDiscoveries0650.selectHeader(this,x,y>=44&&y<46?46:y)){
                actions.clear(); journal=false; conditions=false; provisions=false; dietDetails=false; preflight=false; requested=0; return true;
            }
            if (tab==6) {
                for(Action a:actions) if(a.hit(x,y) && ExpeditionStatus.current()!=null) {
                    if(a.key().equals("preflight")){preflight=!preflight;actions.clear();return true;}
                    if(a.key().equals("environment")){conditions=!conditions;actions.clear();return true;}
                    if(a.key().equals("supplies")){provisions=!provisions;dietDetails=false;actions.clear();return true;}
                    if(a.key().equals("diet")){dietDetails=!dietDetails;actions.clear();return true;}
                    if(provisions&&minecraft.getConnection()!=null){
                        minecraft.getConnection().sendCommand("sefer "+a.key());actions.clear();return true;
                    }
                    if(a.key().equals("journal")){journal=!journal;actions.clear();return true;}
                    onClose();
                    if (minecraft.getConnection()!=null) minecraft.getConnection().sendCommand("sefer "+a.key());
                    return true;
                }
                return true;
            }
            if(PlayerShipLink0680.blockContentClick(this,sx,sy)) return true;
            if(tab==0) return PlayerAlerts0720.mouseClicked(this,sx,sy,button);
            if(tab==1) {
                boolean geo=PlayerGeologicalSurveyGui0620.isGeologyButton(this,sx,sy);
                if (!geo && !(x>=26 && x<246 && y>=158 && y<200)) return false;
                status=geo?"SCANNING // Geological survey in progress...":"SCANNING // Survey in progress...";
                PlayerGeologicalSurveyGui0620.sendSurveyMode(geo?1:0);
                return true;
            }
            return PlayerDiscoveries0650.mouseClicked(this,sx,sy,button);
        } catch(Exception err) {
            System.err.println("[NewWorld] ship panel interaction failed "+err);
            return true;
        }
    }
}
