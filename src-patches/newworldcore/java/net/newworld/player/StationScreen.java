package net.newworld.player;

import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import static net.newworld.player.StationMenu.*;
import static net.newworld.player.TabletFrame.*;

@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class StationScreen extends AbstractContainerScreen<StationMenu> {
    @SubscribeEvent public static void register(RegisterMenuScreensEvent event){
        event.register(StationProtocol.menu,StationScreen::new);
        // Reserve the tablet header only. Inventory/quest sidebar preferences are untouched.
        dev.ftb.mods.ftblibrary.api.client.FTBLibraryClientApi.get().addSidebarScreenBlacklist(
                StationScreen.class.getName(), DeckScreen.class.getName(), "net.newworld.core.RoomControllerScreen");
    }
    private static final int W=400,H=250;
    private static final String[] RESEARCH={"Güç","Metal","Örüntü","ME ağı","Otomasyon","Sentez","Yoğunluk","Kararlılık","Motor","Hesap"};
    private static final String[] MATERIAL={"Odun kömürü","Analizli ham metal","Kızıltaş","Enerjili çelik","Logic Processor","Fluix Crystal","Dielektrik kasa","Faz kristali","Warp merceği","Hasarlı seyir kartı"};
    private static final String[] GATES={"Cam ve Powah gerekli.","Powah ve yatak analizi.","Metal araştırması gerekli.","Yoğunluk araştırması gerekli.","ME ve ilk döküm gerekli.","Örüntü, otomasyon ve ilk kazım.","Önce enerjili çelik üret.","Önce Elektronik araştır.","Önce Kararlılık araştır.","S4, sürücü, L2, örüntü ve kazım."};
    private static final String[] PLANETS={"Köz","Kırağı","Arşiv","Yarık","Yankı"};
    private static final String[] REQUIRE={"Sıçrama","ME ağı","L2 analizi","Sentez","İlk sinyal"};
    private final List<Hit> buttons=new ArrayList<>();
    private record Hit(int x,int y,int w,int h,int id){
        boolean hit(int a,int b){return a>=x && a<x+w && b>=y && b<y+h;}
    }
    private int mx,my,detail;
    private String lastInput="";
    private boolean evidence;
    private int study;
    private static int recipe(String item){
        return Research.indexOfInput(item);
    }
    private String tip;
    private boolean buttonDown;
    private final int tint;
    public StationScreen(StationMenu m,Inventory inv,Component name){
        super(m,inv,name);
        imageWidth=W;imageHeight=H;
        tint=switch(m.kind){case REFIT -> 0xffcd9bff; case SCAN -> 0xff60ecff; case LAB -> MINT; default -> BLUE;};
    }
    // Leave room above the frame for HUD shortcuts and below it for the recipe bar.
    // Budget both strips in logical GUI pixels before mapping slots and mouse coordinates.
    private float scale(){
        return Math.min(fit(this,W,H),Math.max(1,height-98)/(H+20f));
    }
    dev.emi.emi.api.widget.Bounds recipeBounds(){
        float k=scale();
        int w=(int)Math.ceil((W+32)*k),h=(int)Math.ceil((H+20)*k);
        return new dev.emi.emi.api.widget.Bounds((width-w)/2,(height-h)/2,w,h);
    }
    private int x(double x){return local(x,width,scale());}
    private int y(double y){return local(y,height,scale());}
    private String amount(long v){return String.format(Locale.ROOT,"%,d",v).replace(',','.');}
    private void txt(GuiGraphics g,String s,int a,int b,int w,int c){
        title(g,font,s,a,b,w,c);
        if(font.width(s)>w && new Hit(a,b,w,10,0).hit(mx,my))tip=s;
    }
    private void bar(GuiGraphics g,int x,int y,int w,double ratio,int c){
        box(g,x,y,w,3,LINE);
        box(g,x,y,(int)(w*Math.clamp(ratio,0,1)),3,c);
    }
    private void btn(GuiGraphics g,String name,int x,int y,int w,int h,int id,boolean enabled,boolean active){
        Hit a=new Hit(x,y,w,h,id);
        boolean hot=enabled && a.hit(mx,my);
        if(enabled)buttons.add(a);
        round(g,x,y,w,h,hot?tint:active?0xff1c4654:enabled?0xff153544:DEEP);
        if(active)box(g,x+3,y+h-2,w-6,2,tint);
        txt(g,name,x+Math.max(3,(w-font.width(name))/2),y+(h-8)/2,w-5,hot?BG:!enabled?0xff738893:active?tint:INK);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float d){
        int sx=x(mouseX),sy=y(mouseY);
        mx=sx-leftPos;my=sy-topPos;tip=null;buttons.clear();
        g.fill(0,0,width,height,0x99040a10);
        // NeoForge renders inventory extensions inside super.render. Keep them, the
        // carried item and the real mouse position in ordinary GUI coordinates.
        super.render(g,mouseX,mouseY,d);
        if(tip!=null && menu.getCarried().isEmpty())g.renderTooltip(font,Component.literal(tip),mouseX,mouseY);
        else renderTooltip(g,mouseX,mouseY);
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float d){
        push(this,g,scale());
        try{renderBg(g,d,x,y);}finally{g.pose().popPose();}
    }
    private void pushSlots(GuiGraphics g){
        // The slot pass is already translated to the top-left of the inventory.
        float cx=width/2f-leftPos,cy=height/2f-topPos,k=scale();
        g.pose().pushPose();
        g.pose().translate(cx,cy,0);
        g.pose().scale(k,k,1);
        g.pose().translate(-cx,-cy,0);
    }
    @Override protected void renderSlot(GuiGraphics g,Slot slot){
        pushSlots(g);
        try{super.renderSlot(g,slot);}finally{g.pose().popPose();}
    }
    @Override protected void renderSlotHighlight(GuiGraphics g,Slot slot,int x,int y,float delta){
        pushSlots(g);
        try{super.renderSlotHighlight(g,slot,x,y,delta);}finally{g.pose().popPose();}
    }
    @Override protected boolean isHovering(int left,int top,int w,int h,double x,double y){
        return super.isHovering(left,top,w,h,x(x),y(y));
    }
    @Override protected boolean hasClickedOutside(double x,double y,int l,int t,int button){
        int a=x(x)-l,b=y(y)-t;
        return a < -16 || a >= W+16 || b < -10 || b >= H+10;
    }
    @Override protected void renderLabels(GuiGraphics g,int x,int y){}
    @Override protected void renderBg(GuiGraphics g,float d,int x,int y){
        g.pose().pushPose();g.pose().translate(leftPos,topPos,0);
        try{
            frame(g,0,0,W,H,tint,home(W,H,mx,my));
            box(g,0,0,W,H,BG);
            box(g,0,0,W,30,DEEP);
            TabletHome.icon(g,11,6,menu.kind==ARCHIVE?3:6,tint);
            txt(g,"TANIK    /    "+TITLES[menu.kind],37,11,159,INK);
            var v=menu.view;
            boolean online=v.getInt("machines")>0;
            btn(g,"G/Ç",199,6,33,18,IO,online,false);
            box(g,237,12,5,5,online?MINT:CORAL);
            if(menu.kind!=REFIT)btn(g,evidence?"‹ Cihaz":"İst. 11",247,6,62,18,41,online,evidence);
            else txt(g,v.isEmpty()?"Bağlanıyor":online?"Bağlı":"Çevrimdışı",247,11,71,online?MINT:SUB);
            btn(g,"Ana ekran",315,6,57,18,-1,true,false);
            btn(g,"×",375,6,17,18,-2,true,false);
            round(g,10,37,193,82,CARD);round(g,10,125,193,101,CARD);
            round(g,210,37,180,82,CARD);round(g,210,125,180,101,DEEP);
            txt(g,"ENVANTER",22,130,65,SUB);
            txt(g,"Shift + tık • aktar",98,130,99,SUB);
            for(int i=0;i<menu.slots.size();i++){
                var s=menu.slots.get(i);
                if(!s.isActive())continue;
                int a=i<3?3:1;
                box(g,s.x-a,s.y-a,16+2*a,16+2*a,i<3?tint:LINE);
                box(g,s.x-a+1,s.y-a+1,14+2*a,14+2*a,BG);
            }
            txt(g,"Girdi",231,46,43,SUB);
            if(new Hit(230,43,31,42,0).hit(mx,my) && menu.tray.input().isEmpty())
                tip=menu.kind==REFIT?"Sefer kazması, baltası, küreği veya kılıcı":
                        menu.kind==SCAN?"Numune, araştırma malzemesi veya Warp katalizörü":
                        menu.kind==LAB?"Araştırma, Warp katalizörü veya Sefer aleti":
                        "Kâğıt, ametist parçası, sıçrama çipi veya 1k ME hücresi";
            if(menu.hasCardSlot())txt(g,"Kart",285,46,36,SUB);
            if(menu.kind!=ARCHIVE){
                txt(g,"Ürün",335,46,41,SUB);
                if(menu.hasCardSlot())txt(g,"+",267,68,14,tint);
                else box(g,269,71,46,1,tint);
                txt(g,"→",318,68,14,tint);
            }
            if(menu.kind==ARCHIVE){
                txt(g,"Kâğıt • Ametist • Çip",266,49,118,INK);
                txt(g,"Final • 1k ME hücresi",266,65,119,SUB);
            }
            boolean ready=online && !menu.tray.input().isEmpty() && menu.tray.output().isEmpty();
            var id=StationMenu.key(menu.tray.input());
            boolean chip=id.startsWith("kubejs:infinity_");
            int index=(menu.kind==LAB || menu.kind==SCAN)?recipe(id):-1;
            if(!id.equals(lastInput)){
                if((menu.kind==LAB||menu.kind==SCAN) && FieldStudies.accepts(id) && (evidence||index<0)){
                    evidence=true;
                    study=List.of(FieldStudies.INPUT).indexOf(id);
                }
                if(index>=0)detail=index;
                if(menu.kind==ARCHIVE){
                    if(chip)detail=Math.clamp(Character.digit(id.charAt(id.length()-1),10),1,5);
                    else if(id.equals("minecraft:paper") || id.equals("minecraft:amethyst_shard"))detail=0;
                }
                lastInput=id;
            }
            boolean preview=!evidence && index>=0 && detail!=index && menu.tray.output().isEmpty();
            String label=menu.kind==ARCHIVE?(chip?"Kaydet • "+PLANETS[Math.clamp(Character.digit(id.charAt(id.length()-1),10)-1,0,4)]:id.contains("storage_cell")?"Hücreyi doğrula":"Analiz et"):
                    (menu.kind==REFIT || id.startsWith("kubejs:expedition_"))?"Yükselt":id.equals("minecraft:redstone_block")?"WE yükle":preview?"Girdiyi gör":
                    index>=0 && !v.getBoolean(Research.ALL.get(index).node())?"Araştır":
                    WarpFeed.accepts(id)?"Yükle":"Baskı yap";
            if(evidence){
                if(menu.kind!=ARCHIVE)btn(g,"İncele",221,91,75,20,FIELD+study,ready&&!v.getBoolean(FieldStudies.ALL.get(study).node()),true);
                else txt(g,"Makaralar • Dahili kayıt",222,95,155,BLUE);
            }else btn(g,label,221,91,menu.hasCardSlot()?75:158,20,preview?40:APPLY,ready,true);
            if(menu.hasCardSlot())btn(g,"Zırhı şarj et",302,91,78,20,CHARGE,online,false);
            long energy=v.getLong("energy");
            txt(g,"ENERJİ",220,134,49,SUB);
            txt(g,amount(energy)+" FE",270,134,115,tint);
            if(new Hit(220,144,160,9,0).hit(mx,my))tip=amount(energy)+" / "+amount(v.getLong("capacity"))+" FE";
            bar(g,220,147,160,(double)energy/Math.max(1,v.getLong("capacity")),tint);
            txt(g,"Rezerv   "+amount(v.getLong("reserve"))+" FE",220,156,163,SUB);
            box(g,220,170,160,1,LINE);
            if(evidence)evidence(g,v);else switch(menu.kind){
                case LAB, SCAN -> laboratory(g,v,id);
                case REFIT -> refit(g,v,id);
                case ARCHIVE -> archive(g,v);
            }
            String text=v.getString("status");
            if(!evidence&&index<0&&FieldStudies.accepts(id)&&(menu.kind==LAB||menu.kind==SCAN))text="İst. 11 sekmesinden inceleme seç.";
            if(preview)text="Tarif önizlemesi • Girdi yuvasında "+(index<RESEARCH.length?RESEARCH[index]:FieldGear.ALL[index-RESEARCH.length].label)+" malzemesi var.";
            if(text.isBlank())text=online?"Eşyalar cihazda kalır. G/Ç ile aktarımı ayarla.":"İstasyon bağlantısını kontrol et.";
            txt(g,text,13,234,377,online?INK:GOLD);
        }finally{g.pose().popPose();}
    }
    private void evidence(GuiGraphics g,CompoundTag v){
        if(menu.kind==ARCHIVE){
            txt(g,"İKİ SAAT   /   Ortak kesinti",18,45,180,BLUE);
            txt(g,v.getBoolean("two_clocks")?"A  00:04      B  00:15":"Önce S2 • İki saat",18,62,178,INK);
            txt(g,"B’ye ne kadar ekleyelim?",18,76,178,SUB);
            String[] offsets={"+2 sn","−11 sn","+11 sn"};
            for(int i=0;i<3;i++)btn(g,offsets[i],17+i*61,91,57,20,ALIGN+i,v.getBoolean("two_clocks")&&!v.getBoolean("time_shift"),false);
            txt(g,v.getBoolean("time_shift")?"−11 sn   Su devresi açık":"A   /   Darbe kaydı",220,178,165,MINT);
            txt(g,v.getBoolean("time_shift")?"   0 sn   Çarpma":"B   /   Su devresi",220,193,165,INK);
            txt(g,v.getBoolean("time_shift")?"Kim açtı?":"Kesintileri çakıştır.",220,209,165,SUB);
            return;
        }
        txt(g,"İSTASYON 11    /    Saha",18,44,177,MINT);
        for(int i=0;i<4;i++){
            var s=FieldStudies.ALL.get(i);
            int x=17+i%2*91,y=59+i/2*26;
            btn(g,"S"+(i+1)+" "+s.label(),x,y,88,22,42+i,true,i==study);
            if(v.getBoolean(s.node()))box(g,x+3,y+2,5,2,MINT);
        }
        var s=FieldStudies.ALL.get(study);
        txt(g,FieldStudies.MATERIAL[study]+"   /   "+s.seconds()/60+" dk",220,178,166,tint);
        txt(g,amount(s.fe()*v.getInt("studyRate")/100)+" FE",220,193,164,INK);
        txt(g,v.getBoolean(s.node())?FieldStudies.EFFECT[study]:FieldStudies.NEED[study],220,209,166,SUB);
    }
    private void refit(GuiGraphics g,CompoundTag v,String item){
        txt(g,"SEFER ALETLERİ",20,46,170,tint);
        int level=item.startsWith("kubejs:expedition_")?Character.digit(item.charAt(item.length()-1),10):0;
        String[] cards={"Güç devresi","ME bağlantı kartı","Sentez kartı"};
        String[] stages={"grid","network","synthesis"};
        String[] tier={"I › II","II › III","III › IV"};
        for(int i=0;i<3;i++){
            int y=65+16*i;
            txt(g,tier[i],20,y,43,level==i+1?tint:SUB);
            txt(g,cards[i],64,y,99,level==i+1?INK:SUB);
            boolean ok=v.getBoolean(stages[i]);
            txt(g,ok?"Açık":"Kilitli",164,y,37,ok?MINT:GOLD);
        }
        boolean result=!menu.tray.output().isEmpty();
        txt(g,result?"ÜRÜN HAZIR":"BAKIM",220,179,165,tint);
        txt(g,result?menu.tray.output().getHoverName().getString():
            level==4?"Son kademe":level>0 && level<4?cards[level-1]:"Önce bir Sefer aleti koy.",220,195,164,INK);
        txt(g,"Ad ve büyüler korunur.",220,209,164,SUB);
    }
    private void laboratory(GuiGraphics g,CompoundTag v,String item){
        boolean field=detail>=RESEARCH.length;
        int start=field?RESEARCH.length:detail<6?0:6;
        int count=start==6?4:6, cols=count/2;
        btn(g,"Temel",17,41,58,16,20,true,start==0);
        btn(g,"Sıçrama",78,41,58,16,26,true,start==6);
        btn(g,"Çevre",139,41,58,16,50,true,field);
        for(int j=0;j<count;j++){
            int i=start+j;
            int a=17+(j%cols)*(cols==3?61:91);
            int b=59+(j/cols)*26;
            btn(g,field?FieldGear.ALL[j].label:RESEARCH[i],a,b,cols==3?58:87,22,field?50+j:20+i,true,detail==i);
            if(v.getBoolean(Research.ALL.get(i).node()))box(g,a+4,b+3,4,2,MINT);
        }
        if(field && menu.tray.output().isEmpty()){
            var gear=FieldGear.ALL[detail-RESEARCH.length];
            boolean known=v.getBoolean(gear.key);
            txt(g,gear.material+"  ›  "+gear.label,220,178,164,tint);
            txt(g,known?"Yenile • "+amount(gear.fe/10)+" FE":gear.minutes+" dk / "+amount(gear.fe*v.getInt("studyRate")/100)+" FE",220,193,164,INK);
            txt(g,v.getString("active").equals(gear.key)?"Araştırma sürüyor":known?"Curios • "+gear.label:"Gerekli • "+gear.gate,220,209,164,known?MINT:SUB);
            return;
        }
        String extra=Research.advanced(item);
        if(menu.tray.output().isEmpty() && !extra.isEmpty() && recipe(item)==detail && !(extra.equals("stability") && v.getBoolean("stability"))){
            var study=Research.ALL.stream().filter(z->z.node().equals(extra)).findFirst().orElseThrow();
            txt(g,study.label(),220,179,164,tint);
            txt(g,v.getBoolean(extra)?"Tekrar üretim • "+amount(study.fe()/10)+" FE":study.seconds()/60+" dk • "+amount(study.fe()*v.getInt("studyRate")/100)+" FE",220,195,164,INK);
        }else if(WarpFeed.accepts(item)){
            txt(g,"KATALİZÖR • Bir adet yükle",220,179,164,tint);
            txt(g,"Yakıt toplama açık olmalı.",220,195,164,INK);
            txt(g,"Dönüştürücü FE tüketir.",220,209,164,SUB);
        }else if(!menu.tray.output().isEmpty()){
            var result=menu.tray.output();
            txt(g,"ÜRÜN HAZIR",220,179,165,tint);
            txt(g,result.getCount()+" × "+result.getHoverName().getString(),220,195,165,INK);
            txt(g,"Shift + tık ile çantana aktar.",220,210,165,SUB);
        }else if(item.startsWith("kubejs:expedition_")){
            int i=Character.digit(item.charAt(item.length()-1),10);
            txt(g,"ALET YÜKSELTME",220,179,165,tint);
            txt(g,switch(i){case 1->"Güç devresi";case 2->"ME bağlantı kartı";case 3->"Sentez kartı";default->"Son kademe";},220,195,165,INK);
            txt(g,i==4?"Yükseltme tamamlandı":"Bir kart • Mevcut ad korunur",220,210,165,SUB);
        }else if(item.equals("minecraft:redstone_block")){
            txt(g,"1 kızıltaş bloğu • Warp",220,179,163,tint);
            txt(g,amount(v.getInt("convert"))+" FE  →  10 WE",220,196,164,INK);
        }else{
            int i=detail;
            txt(g,MATERIAL[i]+"  ›  "+RESEARCH[i],220,178,164,tint);
            var row=Research.ALL.get(i);
            boolean unlocked=v.getBoolean(row.node());
            int repeat=i<6?row.repeatFe()*v.getInt("press")/100:row.repeatFe();
            txt(g,unlocked?row.count()+" adet / "+amount(repeat)+" FE":row.seconds()/60+" dk / "+amount(row.fe()*v.getInt("studyRate")/100)+" FE",220,193,164,INK);
            String hint=v.getString("active").equals(row.node())?"Araştırma sürüyor":
                    unlocked?"Araştırıldı • Tekrar basılabilir":
                    i==0&&v.getBoolean("surveyed")?"Araştırma hazır":
                    i==0&&!v.getBoolean("echo_data")?"Sefer → İstasyon 11":GATES[i];
            txt(g,hint,220,209,164,unlocked?MINT:SUB);
        }
    }
    private void archive(GuiGraphics g,CompoundTag v){
        int pages=Math.max(1,(v.getInt("records")+2)/3);
        btn(g,detail==0 && pages>1?"Kayıt "+(v.getInt("page")+1)+"/"+pages:"Kayıtlar",16,42,68,17,30,true,detail==0);
        btn(g,"Gezegenler",87,42,71,17,31,true,detail!=0);
        if(detail==0){
            int page=v.getInt("page"),n=v.getInt("records");
            btn(g,"‹",161,42,16,17,PREV,page>0,false);
            btn(g,"›",180,42,16,17,NEXT,n>3*(page+1),false);
            if(n==0){
                txt(g,"Saha kaydı bulunamadı.",21,73,170,INK);
                txt(g,"Yapının yanında tarama yap.",21,90,174,SUB);
            }
            for(int i=0;i<3;i++){
                String row=v.getString("row"+i);
                if(row.isEmpty())continue;
                btn(g,row,16,62+18*i,180,16,SELECT+i,true,v.getInt("selected")==i+1);
                if(new Hit(16,62+18*i,180,16,0).hit(mx,my))tip=row+" • "+v.getString("xyz"+i);
            }
        }else{
            for(int i=0;i<5;i++){
                int a=16+(i%3)*61,b=63+24*(i/3);
                btn(g,PLANETS[i],a,b,58,21,32+i,true,detail==i+1);
                if(v.getBoolean("route"+i))box(g,a+3,b+3,4,3,MINT);
            }
        }
        if(detail!=0){
            int i=detail-1;
            txt(g,PLANETS[i]+"   /   "+amount(v.getLong("we"))+" WE",220,178,163,tint);
            txt(g,v.getBoolean("route"+i)?"Kayıtlı • Sefer ile uç":REQUIRE[i]+"  •  "+(i==4?"2.500":"1.000")+" WE",220,193,164,INK);
            txt(g,i==0?"İlk sıçrama":PLANETS[i-1]+" numunesi "+(v.getBoolean("sample"+(i-1))?"✓":"gerekli"),220,209,165,SUB);
        }else{
            txt(g,v.contains("target")?v.getString("target"):"Soldan hedef seç",220,178,164,tint);
            txt(g,"L2  •  Kâğıt  /  "+amount(v.getInt("paper"))+" FE",220,193,164,INK);
            txt(g,"L3  •  Ametist  /  "+amount(v.getInt("crystal"))+" FE",220,209,164,SUB);
        }
    }
    @Override public boolean mouseClicked(double x,double y,int b){
        int sx=x(x),sy=y(y),a=sx-leftPos,c=sy-topPos;
        buttonDown=false;
        if(home(W,H,a,c)){
            if(b==0 && menu.getCarried().isEmpty())homeScreen(this);
            return true;
        }
        if(b==0 && menu.getCarried().isEmpty()){
            for(var btn:buttons)if(btn.hit(a,c)){
                buttonDown=true;
                int id=btn.id;
                if(id==41)evidence=!evidence;
                else if(id>=42&&id<=45)study=id-42;
                else if(id==40)detail=Math.max(0,recipe(StationMenu.key(menu.tray.input())));
                else if(id==-2)onClose();
                else if(id==-1)homeScreen(this);
                else if(id>=50)detail=RESEARCH.length+id-50;
                else if(id>=30)detail=id==30?0:Math.max(1,id-31);
                else if(id>=20)detail=id-20;
                else minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);
                return true;
            }
        }
        return super.mouseClicked(x,y,b);
    }
    @Override public boolean mouseReleased(double x,double y,int b){
        if(buttonDown){buttonDown=false;return true;}
        return super.mouseReleased(x,y,b);
    }
    @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){
        return buttonDown || super.mouseDragged(x,y,b,dx,dy);
    }
}
