package net.newworld.player;

import java.util.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.item.crafting.RecipeHolder;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import static net.newworld.player.StationJei.*;
import static net.newworld.player.StationJei.Station.*;

/** Built once per JEI recipe registration, after the server's recipes have arrived. */
final class StationPages {
    private final EnumMap<Station,List<Page>> pages=new EnumMap<>(Station.class);
    private static final String NOW="Anında";
    private static Slot slot(String id){return new Slot(Galley.item(id));}
    private static Slot water(){return new Slot(PotionContents.createItemStack(Items.POTION,Potions.WATER));}
    private static String fe(int cost){return String.format(Locale.ROOT,"%,d FE",cost).replace(',','.');}
    private static String gate(String name){return name.isEmpty()?"Ek araştırma yok":"Gerekli • "+name;}
    private static String minutes(int n){return n+" dk";}
    private void add(Station station,String key,String action,List<Slot> inputs,List<Slot> outputs,
                     String effect,String cost,String time,String requirement,String hint){
        var id=ResourceLocation.fromNamespaceAndPath("newworldcore","station/"+station.type.getUid().getPath()+"/"+key.replace(':','/'));
        var page=new Page(id,action,List.copyOf(inputs),List.copyOf(outputs),effect,cost,time,requirement,hint);
        if(page.valid())pages.computeIfAbsent(station,k->new ArrayList<>()).add(page);
        else System.err.println("[NewWorld] Unavailable JEI ingredients for "+id);
    }
    static Map<Station,List<Page>> load(ClientLevel level){
        var book=new StationPages();
        book.galley(level);
        book.garden();
        book.laboratory();
        book.services();
        return book.pages;
    }
    private void galley(ClientLevel level){
        for(var e:Galley.BOOK){
            var recipe=e.own()==null?level.getRecipeManager().byKey(e.key()).map(RecipeHolder::value).orElse(null):null;
            var bill=Galley.bill(e,recipe,level.registryAccess());
            if(bill==null)continue;
            var inputs=new ArrayList<Slot>();
            for(int i=0;i<bill.needs().size();i++){
                String hint=i<bill.inputs()?"":recipe instanceof CuttingBoardRecipe?"Bıçak • 1 dayanıklılık":"Porsiyon kabı";
                inputs.add(new Slot(Arrays.asList(bill.needs().get(i).getItems()),hint));
            }
            var outputs=new ArrayList<Slot>();
            if(recipe instanceof CuttingBoardRecipe cut){
                for(var roll:cut.getRollableResults()){
                    float chance=roll.chance();
                    String tip=chance>=1?"":"Yan ürün • %"+new java.math.BigDecimal(Float.toString(chance))
                        .movePointRight(2).stripTrailingZeros().toPlainString().replace('.',',');
                    outputs.add(new Slot(roll.stack().copy(),tip));
                }
            }else outputs.add(new Slot(bill.output()));
            String note=switch(e.tab()){
                case 2 -> inputs.size()>bill.inputs()?"Her porsiyona bir kap":"Tencere • kap gerekmez";
                case 4 -> outputs.stream().anyMatch(o->!o.hint().isEmpty())?"Bıçak −1 • oranlar üründe":"Bıçak −1 dayanıklılık";
                default -> e.own()==GalleyFood.SOY?"Tepside çoğaltılabilir.":"Çanta veya G/Ç • AE2";
            };
            add(HOB,e.key().toString(),"Mutfak / "+GalleyPanel.TABS[e.tab()],inputs,outputs,"",fe(bill.cost()),NOW,
                e.own()==null||e.own().gate().isEmpty()?"Görev • İkinci deri":gate(e.own().gate()),note);
        }
    }
    private void garden(){
        for(var crop:Hydroponics.CROPS){
            var seed=new ItemStack(crop.input());
            var outputs=crop.input()==crop.output()
                ?List.of(new Slot(new ItemStack(crop.output(),2),"1 ürün + 1 ekimlik"))
                :List.of(new Slot(new ItemStack(crop.output())),new Slot(seed.copy(),"Geri alınan ekimlik"));
            String study=switch(crop.study()){case "patterns"->"Örüntü";case "automation"->"Otomasyon";default->"";};
            add(FARM,crop.seed(),"Hidroponik / Hasat",
                List.of(new Slot(seed),water(),slot("bone_meal")),outputs,"",fe(crop.fe()),minutes(crop.minutes()),
                gate(study),"Işık 2 blok üstte • "+Hydroponics.LIMIT+" tepsi");
        }
        add(WATER,"bottle","Su şişesi",List.of(slot("water_bucket"),slot("glass_bottle")),
            List.of(water(),new Slot(new ItemStack(Items.BUCKET),"Boş kova iade edilir.")),"",
            fe(DeckLife.WATER_FE),NOW,"Görev • İkinci deri","Önce matara dolar.");
        var full=new ItemStack(Canteen.item());
        Canteen.set(full,ProvisionRules.MAX_SIPS);
        add(WATER,"refill","Matara dolumu",List.of(new Slot(new ItemStack(Canteen.item()),"Boş veya eksik matara")),
            List.of(new Slot(full)),"",fe(0),NOW,"Görev • İkinci deri","Elde veya su yuvasında.");
    }
    private void laboratory(){
        for(var s:Research.ALL){
            var gear=FieldGear.from(s.node());
            String need=gear!=null?gate(gear.gate):switch(s.node()){
                case "grid" -> "İstasyon 11, cam ve Powah";
                case "metals" -> "Güç, Powah ve bu metalin yatağında saha analizi";
                case "patterns" -> "Önce metalürji";
                case "network" -> "Metalürji ve yoğunlaştırma";
                case "automation" -> "ME ağı, terminal ve döküm";
                case "synthesis" -> "Örüntü, elektronik ve ilk kazı";
                case "density" -> "Enerjili çelik üretimi";
                case "stability" -> "Önce elektronik";
                case "propulsion" -> "Önce Warp kararlılığı";
                case "jump_calc" -> "S4, sürücü, L2, örüntü, kazı, ayrıştırıcı ve terminal";
                default -> throw new IllegalArgumentException(s.node());
            };
            var alternatives=s.inputs().stream().map(Galley::item).filter(stack->!stack.isEmpty()).toList();
            var input=new Slot(alternatives,s.node().equals("metals")?"İncelediğin yatağın ham metalini kullan.":"");
            String repeat=s.node().equals("stability")?"Sonra kristal WE besler.":"Tekrar "+fe(s.repeatFe())+" • anında";
            add(STUDY,s.node(),"Ar-Ge / "+s.label(),List.of(input),
                List.of(new Slot(Galley.item(s.id()).copyWithCount(s.count()),"İlk araştırma • beceri indirimi öncesi")),
                "","İlk "+fe(s.fe()),minutes(s.seconds()/60),need,repeat);
        }
        String[] effects={"Pompa\ndolumu","Saat\neşleme","Gaz\nölçümü","Köz\nhesabı"};
        for(int i=0;i<FieldStudies.ALL.size();i++){
            var s=FieldStudies.ALL.get(i);
            add(STUDY,s.node(),"İst. 11 / S"+(i+1)+" "+s.label(),List.of(slot(FieldStudies.INPUT[i])),
                List.of(),effects[i],fe(s.fe()),minutes(s.seconds()/60),gate(FieldStudies.NEED[i]),
                "İst. 11 sekmesi • Tek sefer");
        }
        for(String tool:ExpeditionKit.TOOLS)for(int i=0;i<ExpeditionKit.CARDS.length;i++){
            String base=ExpeditionKit.TOOL+tool+"_";
            add(REFIT,tool+"_"+(i+1),"Alet / Mk "+(i+1)+" → "+(i+2),
                List.of(slot(base+(i+1)),slot(ExpeditionKit.CARDS[i])),List.of(slot(base+(i+2))),
                "",fe(0),NOW,gate(ExpeditionKit.STEPS[i]),"Ad ve büyüler korunur.");
        }
    }
    // State changes have no item output. Show the effect without creating fictitious products.
    private void service(Station st,String key,String label,String input,String effect,String cost,String need,String note){
        add(st,key,label,List.of(slot(input)),List.of(),effect,cost,NOW,need,note);
    }
    private void services(){
        service(MED,"heal","Doku onarımı","honey_bottle","+4 sağlık",fe(DeckLife.HEAL_FE),"İkinci deri • yara ve tanı kolu","Boş şişe geri döner.");
        service(RINSE,"clean","Zırh yıkama","water_bucket","Kir ve\nzehir gider",fe(DeckLife.RINSE_FE),
            "İkinci deri • 4 sütun, 2 başlık","Doz kalır. Kova iade edilir.");
        service(ARCHIVE,"map","Yapı analizi","paper","Analiz L2",fe(ChapterOne.MAP_FE),"Güç ve Powah • ziyaret edilmiş L1 saha kaydı","Keşif becerisiyle "+fe(ChapterOne.MAP_FE*80/100));
        service(ARCHIVE,"decode","Derin analiz","amethyst_shard","Analiz L3",fe(ChapterOne.DECODE_FE),"Güç ve Powah • aynı yapıda L2","Keşif becerisiyle "+fe(ChapterOne.DECODE_FE*80/100));
        for(int i=0;i<Expedition.ROUTES.size();i++){
            var r=Expedition.ROUTES.get(i);
            String pre=i==0?"İlk rota":Expedition.ROUTES.get(i-1).name()+" numunesi";
            service(ARCHIVE,r.key(),"Rota / "+r.name(),"kubejs:infinity_"+(i+1),"Rota açılır",fe(0),
                "Arşiv • "+Expedition.CHART_GATES.get(i),pre+" • çip tüketilir");
        }
        for(int i=0;i<WarpFeed.INPUT.length;i++){
            String band=WarpFeed.EDGE[i]+(i==4?"+":"–"+WarpFeed.EDGE[i+1])+" WE";
            service(WARP,"credit_"+i,"Katalizör / "+band,WarpFeed.INPUT[i],"+"+WarpFeed.PACK[i]+" WE\nkredi",
                "Yükleme 0 FE",i==1?"Önce Warp kararlılığı":"Yakıt toplamayı aç.","Üretim ayrıca FE tüketir.");
        }
        service(WARP,"reserve","Yedek dönüşüm","redstone_block","+10 WE","10 × birim FE",
            "10 WE boş yer ve güç","300 WE üstü kredi ister.");
    }
}
