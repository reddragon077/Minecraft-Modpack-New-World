"""Generate a stable FTB graph and survival evidence. The save remembers items even after use."""
from pathlib import Path
import hashlib
import json

ROOT = Path(__file__).resolve().parents[2]
FTB = ROOT / "config/ftbquests/quests"
ADV = ROOT / "kubejs/data/newworldcore/advancement/chapter1"
NS = "newworldcore:chapter1/"
CHAPTER = "36AC010000000001"
# key, parents (first is the visual advancement parent), grid, item or !server proof icon,
# title, log entry, field instructions, optional supplies.
ROWS = [
("aboard","",0,0,"!dwm:tardis_exterior_capsule","00 • On bir saniye","Gözlemcilerin araştırma gemisini çaldın. Son on bir saniyeyi hatırlamıyorsun.","Köprüde /sefer beceri ile Nabız seç. Ana elde sefer pusulasıyla havaya sağ tıkla. Sohbeti aç, yüzeye inmeyi seç. Süre bitince çantanla geri çekilirsin. Eski kayıtta kendi geminde /sefer basla kullan.","torch 8"),
("return_home","aboard",0,1,"!compass","Seni geri çeken ne?","Gemiye dönüş komutunu vermeden önce ekranda adın belirdi.","Dışarıda odun ve taş ara. Eğilerek sefer pusulasına sağ tıkla, /sefer don kullan veya süren dolsun. Gemide süre yeniden dolar. Ölürsen normal dünya kuralları geçerli.","oak_log 4"),
("bench","aboard",1,0,"crafting_table","Kurtarma • Yabancı bir gökyüzü","Kapının ötesindeki yıldızlar sana ait değil.","Dört tahtayla çalışma masası yap. Envanterde görev simgesi, /nw1 araştırma rehberi, /sefer ise saha bağlantın. Odun bulamazsan ilk dönüş ödülünü al.","bread 5"),
("stone","bench return_home",1,1,"furnace","İlk gece","Köprüde güvendesin. Önce güvenli bir çalışma alanı kur.","Sekiz kırık taştan fırın yap. Kömür bulamazsan kütük pişir. Bir yatak ve dışarıda açık bir iniş alanı bırak.","torch 12"),
("iron","stone",2,0,"iron_ingot","Sinyalin kaynağı","Gövdeyi tutan eski bir perçinin bileşimi tanıdık.","Demir erit. Kızıltaş, altın ve elmas için demir kazma ayır. Ham metallerden birer örnek sakla.","raw_iron 2"),
("copper","stone",2,-1,"copper_ingot","İletken damar","Bakır, ana devrenin ilk katmanını oluşturacak.","Bakır erit. Laboratuvar, dürbün ve kablolar için bir düzine külçe iyi bir başlangıç.","glass 4"),
("red","iron",3,0,"redstone","Sönen işaret","Sinyal yalnızca birkaç saniye sürüyor.","Demir kazmayla kızıltaş çıkar. Tekrarlayıcı, meşale, gözlemci ve pusula için ayır.","redstone 4"),
("gold","iron",3,1,"gold_ingot","Sahiplik izi","Kilit bir imza bekliyor.","Altın erit. İnci sentezi ve Warp parça tarifleri için birkaç külçe ayır.","bread 2"),
("amethyst","iron",3,-2,"amethyst_shard","Mor yankı","Kalsit tabakasının ardında çınlayan bir boşluk var.","Jeotta tam büyümüş ametist kümesini kır. Tomurcuklanan bloğu yerinde bırak. Başlangıç için birkaç parça sakla.","minecraft:glass 4"),
("glass","stone",2,-2,"glass","Gözlem penceresi","Yüzeydeki kum, eksik kuvarsı tamamlayabilir.","Kumu erit. Nether'a girmeden ilerlemek istersen kum, cam ve ametistten Kuvars numunesi yap. Yüksek fırında pişir.","sand 8"),
("quartz","red",4,0,"quartz","Keskin frekans","Sinyalde iki ayrı saat darbesi var.","Nether kuvarsı kaz veya Kuvars numunesini yüksek fırında pişir. Karşılaştırıcı ve gözlemci için toplam iki kuvars ayır.","smooth_stone 3"),
("pearl","gold",4,1,"ender_pearl","Uzaklık katlanıyor","İç mekân, dış gövdenin hacmine sığmıyor.","Enderman avla veya iki ametist, iki lapis ve altından bir inci yap. Bu yol barışçıl dünyalarda da kullanılabilir.","lapis_lazuli 2"),
("link","quartz copper",5,0,"newworldcore:ship_computer_link","İlk bağlantı","Karşılaştırıcının çıkışında eski bir çağrı işareti belirdi.","Üç taş, üç kızıltaş meşalesi ve kuvarsla karşılaştırıcı üret. Demir, kızıltaş ve bakırla Ship Computer Link yap.","copper_ingot 2"),
("key","red gold",5,2,"dwm:tardis_key_1","Yedek anahtar","Kilitte henüz bir gemi numarası yok.","Altın, iki demir ve kızıltaştan boş anahtar yap. Dışarıda kendi kapsülünle eşleştir. /sefer don anahtar gerektirmez.",""),
("capsule","link pearl glass",6,0,"dwm:tardis_exterior_capsule","Yedek kapsül • isteğe bağlı","Kayıp bir gövde için eski imalat planı.","Yeni dünyada gemin hazır. Bu yalnızca eski kayıtta gemin yoksa kullanılacak bir yedek. Aktif geminin yanına ikinci kapsül kurma.",""),
("scope","amethyst copper",5,-2,"spyglass","Optik hizalama","Optik yuva sağlam. Lens eksik.","İki bakır ve bir ametist parçasıyla dürbün yap. Saha laboratuvarının merceği olacak.","paper 3"),
("console","scope link glass",8,0,"kubejs:research_console","İlk oda","Girişin iki yanındaki ARS panelleri yeni bölmeler kurabiliyor.","Saha laboratuvarı konsolu üret. ARS menüsünde Rooms → New World → 01 • Kurtarma → Saha laboratuvarı seç. Odanın arka paneli bir sonraki odayı ekler.","coal 4"),
("lab","console",9,0,"!kubejs:research_console","Basınç testi","Lambanın altında bir enerji hattı var.","Demir kapıyı düğmeyle aç. İçeride zeminin ortasındaki ışığa konsolu koy. Kapı kapalıyken boş elle sağ tıkla. Odayı elle kurarsan dışı 5×4×5, içi 3×2×3 olmalı.","copper_ingot 2"),
("grid","lab",10,0,"!kubejs:grid_board","Araştırma I • Güç","İlk dört baskı için bin FE yeterli.","Konsola bakır külçesiyle sağ tıkla. Bir envanter yuvasını boş bırak. Kömür veya odun kömürü başına 12.000 FE yükleyebilirsin. Gerekirse FE Matrix kontrolcüsünü tarayıp entegre et.","coal 6"),
("power","grid",11,-2,"mekanismgenerators:heat_generator","Isı kaynağı","Kömürle elle şarj, uzun süreli üretime yetmeyecek.","Osmiyum erit. Heat Generator yap. Yakıtla veya yanlarına lav koyarak çalıştır. FE çıkışını önce Infuser'a doğrudan bağla.","bucket 1"),
("infuser","power",12,-2,"mekanism:metallurgic_infuser","Metalurji","Alaşımlar, kayıp bilgisayarın yeni devrelerine dönüşecek.","Güç devresiyle Metallurgic Infuser üret. Yan ayarlarda enerji girişini jeneratöre çevir. Kızıltaş haznesi ile malzeme girişini ayır.","redstone 6"),
("circuit","infuser",13,-2,"mekanism:basic_control_circuit","İki ayrı hat","Osmiyum devreyi, demir alaşımı veriyor.","Kızıltaşla osmiyum işle. Ayrı bir işlemde kızıltaşla demirden Infused Alloy yap. Sonra hazneyi boşaltıp kömürle demiri iki kez işle ve çelik tozunu erit.","iron_ingot 3"),
("bus","circuit",14,-3,"mekanism:basic_universal_cable","Kablo güzergâhı","Gemi ve dış makineler ayrı enerji depoları kullanıyor.","Çelik ve kızıltaştan temel kablo yap. Bir FE Node Module ve Ship Network Configurator ile gemi ağını kurabilirsin. İlk makineler için jeneratör yeterli.","redstone 4"),
("node","bus",15,-3,"newworldnetwork:fe_node_module","Servis noktası","Aynı kanaldaki düğümler bir hat oluşturur.","FE Node Module üret. Giriş, çıkış ve yüz seçimini Ship Network Configurator ile yap. Bir dış makinenin FE portuna bağlanmadan önce yönü kontrol et.","copper_ingot 2"),
("archive_room","grid",11,2,"kubejs:archive_console","Mavi oda","Ekranda ikinci bir veri türü belirdi. Yapı izleri.","Seyir arşivi üret. ARS → Kurtarma → Seyir arşivi ekle. Konsolu ışığın üzerine koy. Keşif için kontrollere girip Player Ship Interface tuşunu ata.","paper 4"),
("map","archive_room",12,2,"!map","Saha notları • L2","Uzak sinyal yapı tipini tek başına kanıtlamıyor.","Radar ile aday bul. Yapıya 48 blok yaklaş. STRUCTURE SURVEY yap. DISCOVERIES listesinden aynı FIELD yapısına TARGET ver. Arşive dönüp kâğıtla sağ tıkla. 2.000 FE.","amethyst_shard 1"),
("archive","map",13,2,"!amethyst_shard","Derin analiz • L3","Ametist, işaretin son yankısını ayırdı.","Aynı L2 yapısını hedefte tut. Arşivde ametist parçası kullan. 6.000 FE harcanır. Analiz yükselir, uçuş başlamaz.","gold_ingot 2"),
("metals","grid",12,0,"!kubejs:metal_die","Araştırma II • Metal","Radar bir olasılık veriyor. Saha ölçümü bu olasılığı kayda çevirir.","Köprüde Structure Radar → Geology ile demir veya bakır gibi bir metal bul. Dışarıda yatağa 48 blok yaklaş, Geological Survey yap ve dört saniye bekle. Laboratuvara kayıtla aynı ham metali getir. 3.000 FE ile üç kalıp bas.","coal 6"),
("kiln","metals",13,0,"kubejs:production_controller","Turuncu oda","Kayıtlı metal artık kontrollü ortamda işlenebilir.","ARS → Kurtarma → Dökümhane ekle. Bir kalıp, iki yüksek fırın ve FE I/O ile kontrolcüyü üret. Ortaya yerleştir, arkaya ayrıca bir yüksek fırın koy. Kapı önünü kapatma.","smooth_stone 3"),
("casting","kiln",14,0,"!kubejs:production_controller","İlk döküm","İki külçe ve ısı kaybı. İlk üretim döngüsü kararlı.","Kapı kapanınca araştırdığın ham metalle kontrolcüye sağ tıkla. İlk kademede 4.000 FE karşılığında iki külçe alırsın. Üç ve altı farklı metal ile ek fırınlar daha büyük partileri açar.","coal 4"),
("network","metals circuit",14,-2,"!kubejs:network_board","Araştırma III • ME","Gemi artık veri ve malzemeyi ayrı hatlarda taşıyabilir.","Laboratuvara Basic Control Circuit ver. 5.000 FE karşılığında altı ME bağlantı kartı alırsın. Kartlar tükenirse aynı işlemi tekrarla.","quartz 2"),
("charger","network",15,-2,"ae2:charger","Yüklü kristal","Bir pusula göktaşı arayabilir. Aynı makine kristalleri de yükler.","Charger yap ve FE bağla. Pusulayı şarj edip göktaşı bul. Certus için alternatif olarak kuvars, ametist ve ME kartı kullanabilirsin.","amethyst_shard 2"),
("fluix","charger",16,-2,"ae2:fluix_crystal","Suda birleşme","Suyun dibinde mor bir kristal büyüyor.","Yüklenmiş Certus, kızıltaş ve Nether kuvarsını aynı suya at. Kristallerden birkaçını kablo ve sentez için sakla.","redstone 3"),
("press","network",15,-1,"ae2:inscriber","İlk baskı","Kalıplar göktaşındaki çekirdekte saklı.","ME kartı, Infused Alloy ve pistonlarla Inscriber yap. Dört baskı kalıbını göktaşından bulabilir veya ME kartı, demir ve ilgili malzemeyle üretebilirsin. Certus tozunu eriterek silikon elde et.","iron_ingot 4"),
("logic","press",16,-1,"ae2:logic_processor","Mantık katmanı","Yazıcıda iki yüzü iletken bir devre belirdi.","Logic Press ile altını, Silicon Press ile silikonu bas. Üstte basılı mantık, ortada kızıltaş, altta basılı silikon. Birden fazla üret.","gold_ingot 2"),
("drive","logic fluix",17,-2,"ae2:drive","Bellek rafı","Bir ağın çalışması için büyük kontrolcü şart değil.","Elmasla Engineering Processor bas. ME Drive üret. Energy Acceptor, Fluix Glass Cable ve terminali bağla. Küçük ağı sekiz kanal içinde tut.","glass 6"),
("terminal","drive",18,-2,"ae2:terminal","Ortak ekran","İki çekirdek veri akışının yönünü belirliyor.","Formation Core ve Annihilation Core, iki mantık işlemcisi ve kartla ME Terminal yap. Kabloya tak. İlk testi yapana kadar Crafting Terminal yükseltmesini beklet.","redstone 4"),
("cell","terminal",19,-2,"ae2:item_storage_cell_1k","İlk veri hücresi","Bu hücre günlüklerin taşınabilir bir kopyasını tutabilir.","1k ME Item Storage Cell yap, sürücüde bir eşya depola ve geri al. Finalde aynı hücreyi arşive göstereceksin. Sıvı hücresi çalışmaz.","iron_ingot 2"),
("patterns","metals",14,3,"!kubejs:pattern_board","Araştırma IV • Örüntü","Madenci, bellekte karşılığı bulunmayan cevheri atlar.","Laboratuvarda kızıltaş kullan. Dört tanımlama kartı 3.000 FE tutar. İlk örüntü için ham demir veya bakır ayır.","coal 3"),
("replica","patterns",15,3,"replication:replica_ingot","Mor damar","Derin kayada farklı bir cevher var.","Deepslate Replica Ore bul veya döküm kalıbı, bakır ve kızıltaşla Raw Replica yap. Erit. Kalıpları aynı saha kaydıyla tekrar basabilirsin.","copper_ingot 4"),
("chip","replica",16,3,"replication:memory_chip","Boş bellek","Tanımlama odası öğrendiklerini bu çipte saklıyor.","Memory Chip üret. Chip Storage'ı köprüde Mining Module yakınında kur. ARS odaları uzakta olduğundan madenci oradaki bellekleri okuyamaz.","redstone 4"),
("store","chip",17,3,"replication:chip_storage","Çipi bağla","Bir örüntü, doğru yerde saklanırsa geminin bilgisine dönüşür.","Chip Storage üret ve çipi içine koy. Modülün 64 blok yatay ve 24 blok dikey sınırında kal. Matter Network Pipe ile Replication makinelerini birbirine bağla.","glass 4"),
("identify","store",18,3,"replication:identification_chamber","Adını öğren","Örüntü yalnızca doğal kaynaklara kaydedilebiliyor.","Identification Chamber üret. FE sağla. Çip deposuna bağla. Ham demir veya bakır örneğini tarat. Gerekirse aynı maddeden ekle. Örüntüyü ağda görmeden kazıma başlama.","raw_iron 3"),
("mined","identify",19,3,"!newworldcore:mining_module","Birinci kazım","Kayıt defteri ilk başarılı blok çıkarımını bekliyor.","Dış gövdeyi tanınan cevherin bulunduğu bölgeye getir. El frenini çek. Köprüde Mining Terminal ile tarama ve kazımı başlat. Collection Buffer'da yer bırak. MINED RESOURCES artınca gemide birkaç saniye bekle.","coal 8"),
("automation","casting logic",17,0,"!kubejs:automation_board","Araştırma V • Otomasyon","Döküm ve mantık devreleri aynı plan üzerinde birleşti.","Laboratuvarda Logic Processor kullan. 8.000 FE karşılığında altı otomasyon kartı al. Bu kartla ileri makineleri ve ME Controller'ı kurabilirsin.","iron_ingot 4"),
("factory","automation",18,1,"industrialforegoing:machine_frame_pity","Üretim hattı","Basit bir şasi, el işçiliğini azaltacak ilk adım.","Bir otomasyon kartıyla Pity Machine Frame yap. Fluid Extractor ve Latex Processing Unit üretim hattını buradan genişletebilirsin.","oak_log 4"),
("tablet","automation",18,0,"celestech:holotablet","Yıldız haritası","Kayıp yıldızların koordinatları hasarlı.","Başlangıç Holotablet’ini sakla. Kaybolursa kitap, bakır, cam ve kızıltaşla yenisini üret. Gök cismi verilerini incele. Bu tableti Stellar Fabricator tarifinde kullanabilirsin.","paper 4"),
("stellar","tablet",19,0,"celestech:stellar_fabricator","Yörünge atölyesi","Gelecek sefer için gerekli parçalar bu atölyede hazırlanacak.","Stellar Fabricator üret. Çelik, piston, Logic Processor ve otomasyon kartı kullanılır. İleri uzay görevleri sonraki bölüme ait.","gold_ingot 1"),
("synthesis","automation mined",20,2,"!kubejs:synthesis_board","Araştırma VI • Sentez","Artık gemi, çıkardığı maddeyi yeniden üretebilecek.","Laboratuvarda bir Fluix Crystal işle. 10.000 FE ile dört sentez kartı alırsın. Birini Replicator için ayır.","coal 6"),
("recycle","synthesis",21,2,"replication:disintegrator","Madde hesabı","Ham madde stoğu sınırsız değil.","Disintegrator ve Matter Tank üret. Boru ağına bağla. Matter değeri olan fazla ham maddeleri ayrıştır. İhtiyacın olan türü terminalde kontrol et.","glass 4"),
("replicator","recycle",22,2,"replication:replicator","Örüntüden maddeye","Motor ve sentez kartı kullanıma hazır.","Replicator Motor ve Replicator üret. Aynı ağa Chip Storage, Matter Tank ve Replication Terminal bağla. FE ve uygun Matter sağla. Çipteki ham metali iste.","redstone 4"),
("end","replicator cell archive factory stellar node pearl",23,0,"!ae2:item_storage_cell_1k","01 • İlk sinyal","Bozuk kaydın son satırı çözüldü. Bu koordinatlar yıldız haritamızda yok.","Seyir arşivine 1k ME Item Storage Cell ile sağ tıkla. Hücre sende kalır. /nw1 eksik araştırmaları gösterir. Yeni rota için geminin, ağın ve örüntü arşivin hazır.","golden_apple 1"),
]

SIDE = [
("cc","grid",10,-2,"computercraft:computer_normal","Köprü bilgisayarı","Bir ekran, gemi verisini yerinde okumayı kolaylaştırır.","ComputerCraft bilgisayarını bir güç devresiyle kur. Gemi bilgisayarının bağlantı bloğunu deneyebilir, yükseltirken normal bilgisayarı kullanarak kimliğini koruyabilirsin.","redstone 2"),
("orb","grid",10,-3,"powah:energizing_orb","Yükleme halkası","Enerjiyi bir malzemenin içine yönlendir.","Powah için dielektrik macun hazırla. Energizing Orb yap ve FE verdiğin Energizing Rod ile eşleştir. İlk jeneratör araştırma gerektirmez.","coal 3"),
("workshop","grid",9,-3,"immersiveengineering:workbench","Mühendislik tezgâhı","Bir yüzey atölyesi, gemi kapalıyken de çalışabilir.","Kok fırınından çıkan kreozotla işlenmiş tahta yap. İşlenmiş ahşap basamak, çit ve Immersive Engineering üretim masasını devreyle birleştir.","iron_ingot 2"),
("air","grid",11,4,"pneumaticcraft:air_compressor","Basınç hattı","İlk kompresör, havayı taşınabilir bir kaynağa dönüştürür.","PneumaticCraft ile sıkıştırılmış demir elde et, basınç borusu ve güçlendirilmiş tuğla hazırla. Kompresörün çıkışına bir manometre ekle. Basıncı takip et.","glass 4"),
("core","grid",11,1,"oritech:machine_core_1","Modüler çekirdek","Her yeni kademe önceki şasiyi kullanır.","Tahta, bakır ve güç devresiyle Oritech Machine Core 1 üret. İkinci kademe bakır veya demirle yükselir.","copper_ingot 2"),
("service","node",16,-3,"newworldnetwork:ship_network_configurator","Ağı yönlendir","Bir kanalın iki ucu farklı görevler üstlenir.","Ship Network Configurator üret. Bağlantı yüzünü, kanalı ve aktarım yönünü test et. Ortak bir kanalda iki çıkış tek başına güç üretemez.","iron_ingot 2"),
("analyser","drive",17,-3,"ae2netanalyser:network_analyser","Kanal tanısı","Hatların doluluğunu izle.","ME Network Analyser üret. Depolama ve terminalden sonra kanalları kontrol et. Sky Dust için göktaşı malzemesini işle.","redstone 3"),
("chemical","cell",20,-3,"appmek:chemical_storage_cell_1k","Kimya bölmesi","Mekanism kimyasallarını ayrı bir hücrede tutabilirsin.","Osmiyum, Quartz Glass ve kızıltaşla Chemical Cell Housing yap. 1k bileşenle Applied Mekanistics hücresini tamamla.","glass 4"),
("matter","cell replica",20,-2,"apprep:matter_cell_1k","Madde bölmesi","İki ağ arasında madde depolama kapasitesi açılıyor.","Applied Replicatics için Replica Ingot, Quartz Glass, kızıltaş ve 1k bileşen kullan. Bu hücre eşya hücresinin yerine geçmez.","redstone 3"),
("compressed","cell air",20,-1,"appliedpneumatics:air_cell_1k","Hava bölmesi","Basınçlı hava için de bir ME hücresi var.","Applied Pneumatics Air Cell Shell için basınç odasında iki boru, üç basınç camı, iki sıkıştırılmış demir ve manometre kullan. 4 bar tarifini görüntüleyicide kontrol et. Kabuğu 1k bileşenle birleştir.","iron_ingot 2"),
("cpu","automation",17,1,"ae2:crafting_unit","İş emri","Siparişleri depolamak için bir işlem birimi gerekir.","Otomasyon kartı ile Crafting Unit yap. Ardından 1k Crafting Storage üret. İşlemciyi ME ağına bağla.","redstone 3"),
("assembler","cpu",18,2,"ae2:molecular_assembler","İlk otomatik tarif","Yazılmış bir tarif, ME ağına üretim yeteneği kazandırır.","Molecular Assembler üret. Yanına Pattern Provider koy. Basit bir örüntü kodla, malzemeleri sürücüye yerleştir ve terminalden iste.","glass 4"),
("wireless","automation",19,1,"ae2:wireless_access_point","Kablosuz erişim","Terminali taşıyabilmek köprüde alan kazandırır.","Wireless Access Point üret. Önce ME ağının gücünü ve boş kanal sayısını kontrol et, sonra kablosuz terminalini eşleştir.","redstone 2"),
("controller","automation",19,-1,"ae2:controller","Sekiz kanalın ötesi","Büyük ağlarda enerji ve kanal yönü birlikte planlanır.","Göktaşından Sky Stone topla, düz blokları hazırla. Steel Casing, mühendislik işlemcisi ve otomasyon kartıyla Controller üret.","gold_ingot 1"),
("oretech","core automation",16,1,"oritech:assembler_block","İkinci atölye","Köprü ile dış atölye arasında yeni bir üretim yolu var.","Adamant, iki motor ve Machine Plating hazırlayıp Oritech Assembler yap. Eklentileri yerleştirmeden önce makine çevresinde boşluk bırak.","copper_ingot 4"),
("miner","synthesis",21,3,"mekanism:digital_miner","Uzak saha","Artık sabit bir endüstriyel madenci de kurabilirsin.","İlk gemi kazımından sonra Robit, atomik alaşım, lojistik sıralayıcı, ışınlanma çekirdeği ve sentez kartıyla Digital Miner yap.","gold_ingot 2")
]
from journey import journal, SCIENCE, BRANCHES
for index,(key,parents,item,title,hint) in enumerate(BRANCHES):
    SIDE.append((key,parents,11+index,9,item,title,"Tanık • İsteğe bağlı deney",hint,""))
# Interleave the branches with the discoveries that enable them.
pending=SCIENCE+journal()
while pending:
    ready=[r for r in pending if set(r[1].split())<={row[0] for row in ROWS}]
    assert ready, pending
    ROWS.extend(ready)
    for r in ready: pending.remove(r)
OPTIONAL={r[0] for r in SIDE}|{"key","capsule"}
ROWS.extend(SIDE)

def uid(name):
    return "1" + hashlib.sha256(("nw.chapter1."+name).encode()).hexdigest()[:15].upper()

def full(item):
    return item if ":" in item else "minecraft:"+item

def snbt(value):
    if isinstance(value, list):
        return "[ " + ", ".join(snbt(x) for x in value) + " ]"
    if isinstance(value, dict):
        return "{ " + ", ".join(k+": "+snbt(v) for k,v in value.items()) + " }"
    if isinstance(value, float):
        return str(value)+"d"
    return json.dumps(value,ensure_ascii=False)

def node(key):
    return "complete" if key=="end" else key

def generate():
    ADV.mkdir(parents=True,exist_ok=True)
    titles={f"chapter.{CHAPTER}.title":"01 • Kurtarma"}
    quests=[]
    seen=set()
    cells=set()
    for key, parents, x, y, icon, title, log, hint, reward in ROWS:
        assert key not in seen and (x,y) not in cells
        deps=parents.split()
        assert all(dep in seen for dep in deps)
        seen.add(key)
        cells.add((x,y))
        item=full(icon.lstrip("!"))
        server=icon.startswith("!")
        criterion={"trigger":"minecraft:impossible"} if server else {
            "trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":item}]}}
        display={"title":{"text":title},"description":{"text":hint},"icon":{"id":item},
                 "frame":"challenge" if key=="end" else "goal" if server else "task",
                 "announce_to_chat":False,"show_toast":server,"hidden":False}
        adv={"display":display,"criteria":{"verified":criterion}}
        if deps:
            adv["parent"]=NS+node(deps[0])
        else:
            display["background"]="minecraft:textures/block/deepslate_tiles.png"
        (ADV/(node(key)+".json")).write_text(json.dumps(adv,indent=2,ensure_ascii=False)+"\n",encoding="utf8",newline="\n")
        qid=uid(key)
        titles["quest."+qid+".title"]=title
        titles["quest."+qid+".quest_subtitle"]=("Yan görev • " if key in OPTIONAL else "")+log
        titles["quest."+qid+".quest_desc"]=[hint]
        # FTB opens at (0,0). Leave space for the chapter sidebar and show the first tasks.
        q=dict(id=qid, x=round((x-2)*1.6,2),y=float(y*2),icon=dict(id=item,count=1),
               tasks=[dict(type="advancement",id=uid("task."+key),advancement=NS+node(key))])
        if deps:
            q["dependencies"]=[uid(d) for d in deps]
        if server:
            q["shape"]="diamond"
        if key in OPTIONAL:
            q["optional"]=True
            q["shape"]="square"
            q["hide_dependency_lines"]=True
        if key in {"bench","end"}:
            q["size"]=1.25
        if key=="end":
            q["hide_dependency_lines"]=True
        if reward:
            material, amount=reward.split()
            q["rewards"]=[dict(type="item",id=uid("reward."+key),item=dict(id=full(material),count=int(amount)))]
        quests.append(q)
    paths=set()
    def visit(name):
        if name in paths:return
        paths.add(name)
        for dep in next(row[1] for row in ROWS if row[0]==name).split():visit(dep)
    visit("sample_yanki")
    assert paths==seen-OPTIONAL,seen-paths
    for k in OPTIONAL:
        visit(k)
    assert paths==seen
    chapter=dict(filename="01_kurtarma",group="",id=CHAPTER,order_index=0,
                 default_hide_dependency_lines=False,default_quest_shape="circle",quest_links=[])
    content="{\n"+"".join("\t"+k+": "+snbt(v)+"\n" for k,v in chapter.items())
    content+="\tquests: [\n"+"".join("\t\t"+snbt(q)+"\n" for q in quests)+"\t]\n}\n"
    (FTB/"chapters/01_kurtarma.snbt").write_text(content,encoding="utf8",newline="\n")
    for loc in ["en_us","tr_tr"]:
        (FTB/f"lang/{loc}.snbt").write_text("{\n"+"".join("\t"+k+": "+snbt(v)+"\n" for k,v in titles.items())+"}\n",encoding="utf8",newline="\n")
    print(len(quests),"quests,",len(cells),"unique positions, all connected")
if __name__=="__main__":
    generate()
