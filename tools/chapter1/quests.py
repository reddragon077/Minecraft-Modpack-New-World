"""Generate a stable FTB graph and survival evidence. The save remembers items even after use."""
from pathlib import Path
from workshop import GUIDES, foundry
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
("aboard","",0,0,"!dwm:tardis_exterior_capsule","00 • On bir saniye","Saat on bir saniye geri gidiyor. Adını söylemeyi deniyorsun. Sesin çıkmıyor.","Tanık tabletini eline alıp havaya sağ tıkla. Sefer’de yaşam desteğine bak. N ile gemi panelini, F6 ile becerileri açabilirsin. Tuşlar Kontroller → New World altında.","torch 2"),
("briefing","aboard",-1,1,"!newworldcore:ship_computer_link","Bir • Tanık","Ses seni adınla çağırmayı deniyor. Ekranda bir boşluk kalıyor.","Gemi ekranında FE makine enerjisini, WE sıçrama enerjisini gösterir. Sağ kenardaki kareyle tablete dön. Sefer’i aç. Yaşam desteğin içeride dolar. Beceriler’de altı dal var. Puan koşullarını Sefer → Beceri günlüğü’nde bulabilirsin.",""),
("suit","briefing",-1,2,"!advanced_ae:quantum_helmet","İki • İkinci deri","Kask kilidinin içindeki çizikler sana ait. Bu giysiyle daha önce de uyanmışsın.","Gemide N → Sefer altında Kask düğmesine bas. Kart yuvalarını inceleyip ekranı kapat. Dört Quantum parçası sana bağlı. Şarj düğmesi gemiden enerji çeker. Kazma, balta, kürek ve kılıcı ise değiştirebilirsin.",""),
("me_tour","suit",-1,3,"!ae2:crafting_terminal","Üç • Hatırlayan raf","Boş görünen bir duvarın içinden bir çekmece sesi geliyor.","Merkez konsolun doğusunda X 13, Y 129, Z -2 veya 2 konumundaki ME üretim terminaline yaklaş. Terminali aç. Bir eşyayı depolayıp geri almayı dene. Sürücü ve enerji kabulcüsü alt katta.",""),
("matter_tour","me_tour",-1,4,"!replication:replication_terminal","Dört • Maddenin izi","Karşı duvar aynı çizgiyi tersinden yazıyor.","Batıya geç. X -12, Y 129, Z -2 veya 2 konumundaki Replication terminaline yaklaş. Alt katta tanımlama odası örüntüyü okur, çip saklar, ayrıştırıcı maddeyi tanklara yollar. İleride doğal kaynakları çoğaltacaksın.",""),
("radar_tour","matter_tour",-1,5,"!newworldcore:structure_radar","Beş • Ufkun ötesi","Geminin penceresi yok. Yine de ormanın altını görebiliyor.","Doğu tarafında X 14, Y 129, Z -1 konumundaki radara yaklaş. Alt güvertede X 15 Z -14 radar kasası da aynı ekranı açar. Radar uzaktaki adayları bulur. Yüzeyde N → Tarama ile doğrulayacaksın. Hemen yanındaki seyir terminali rota seçer.",""),
("mining_tour","radar_tour",-1,6,"!newworldcore:mining_terminal","Altı • Ambar","Paslı bir ses. Boş bir hazne. Bir zamanlar burada çalışan biri vardı.","Batıda X -14, Y 129, Z -1 konumundaki madencilik terminaline yaklaş. Alt güvertede X 6 Z -14 kazı kasası da aynı ekranı açar. Kaynaklar sayfasından toplama tamponunu kontrol et. Kazı enerji ister ve el freni çekiliyken çalışır. Makineyi çalıştırmadan girişin önündeki asansöre dön.",""),
("fe_tour","mining_tour",-2,7,"!newworldcore:fe_room_controller","Yedi • Akım","Asansör ikinci kez durunca ayaklarının altında bir uğultu başlıyor.","X 0 Z -20'deki asansörde iki kez eğil. Her katta tuşu bırak. Y 124 ara katını geçip Y 110'a in. Güneye yürü, X 0 Z -15'te FE matrisine yaklaş. Kasaya sağ tıkla. Genel bakışta depoyu ve acil rezervi kontrol et. Güç araştırmasından sonra Yükseltmeler sayfasında boş yuva seç ve Kalıcı işle’ye bas. Parça çantandan alınır ve sökülemez. Her sırada sekiz yuva var. Hepsi dolunca ve Metalürji bitince yuvalar MK2 için açılır. Eski katkı korunur.",""),
("engine_tour","fe_tour",-2,8,"!newworldcore:engine_room_controller","Sekiz • İtki","Motor titreşirken elin kendiliğinden fren kolunu arıyor.","Y 110'da asansöre dön ve batıdaki motor matrisine yaklaş. X -5 Z -20. Genel bakışta menzili incele. Yükseltmeler sayfasında menzil, verim ve dengeleyici için beşer yuva var. Son iki satır sürücülere ayrıldı. N → Özet altında motor durumunu incele. Madencilik için fren çekili, uçuş için serbest olmalı.",""),
("warp_tour","engine_tour",-2,9,"!newworldcore:warp_room_controller","Dokuz • Katlanan mesafe","Son istasyonda iki sayaç var. Biri gücü, diğeri geride bırakabileceğin mesafeyi ölçüyor.","Asansörü geç ve Y 110'da doğu koridorunun sonuna yürü. X 12 Z -20. Warp matrisi sıçrama enerjisini WE olarak tutar. Dönüştürücü FE harcar. 300 WE üzeri için inci gerekir. Kondansatör, dönüştürücü, bobin ve katalizör bağımsız gelişir. Yükseltmeler sayfasında sıranın üstüne gelerek beklenen araştırmayı gör. Kalıcı işle, seçilen yuvaya bir parça ekler. Köz uçuşuna 1.000 WE ayır.",""),
("clearance","warp_tour",-1,7,"!dwm:tardis_ars_creator","On • Basınç dengesi","Kapının üstündeki lamba nefesinle aynı ritme giriyor. Ses ilk kez susuyor.","X 0 Z -20'deki asansöre dön. İki kez zıplayıp Y 128'e çık. Ara kattaki bakım fıçısında araştırma ve seyir konsolları var. Oda genişletmesi Köz’e indikten sonra açılır. Dış kapı açılınca Hayatta Kalma sayfasına geç.",""),
("return_home","clearance",0,1,"!compass","01 • Eşiğin ötesi","Kapının dışında bir ağacın kokusunu tanıyorsun. Adını henüz hatırlamıyorsun.","N → Sefer → Dış kapıdan in. Birkaç kütük topla. Sefer → Gemiye dön. Süren biterse gemi seni geri çeker. Ölürsen Quantum zırhı korunur, diğer eşyalar normal ölüm kurallarına tabidir.","oak_log 4"),
("bench","return_home",1,0,"crafting_table","02 • Ellerim biliyor","Bir tahtayı çevirince ellerin gerisini kendiliğinden yapıyor.","Dört tahtadan çalışma masası yap. Girişin önünü boş bırak. Sefer aletlerini saklayabilir veya kendi yaptığın aletlerle keşfe çıkabilirsin.","bread 2"),
("stone","bench return_home",1,1,"furnace","03 • İlk gece","Kapının iki yanında da gece. Yalnız birinde nefesini sayman gerekiyor.","Sefer kazmasıyla sekiz kırık taş topla ve fırın kur. Yakıtın yoksa alt yuvaya tahta, üst yuvaya kütük koy.","torch 2"),
("tool","stone",1,2,"!stone_pickaxe","Daha derine","Sapın üzerinde başparmağının oturduğu yerde eski bir oyuk var.","Fırın kaydından sonra ana elinde Sefer kazması veya kendi yaptığın bir kazma tut. Bir saniye bekle. İlk yükseltmeyi laboratuvarda yapabilirsin.",""),
("light","stone",1,3,"torch","Işığı takip et","Kapının üstündeki küçük ışık her dönüşünde bir kez yanıyor.","Kömür veya odun kömürü ve bir çubukla meşale yap. Zaten meşalen varsa envanterinde bir kez taşı. Dönüş yolunu işaretle.",""),
("stash","stone",1,4,"barrel","Sana ayrılmış yer","Etiketin yazısı silinmiş. İlk harf senin mi?","Altı tahta ve iki ahşap basamakla fıçı yap. İçine yedeklerini koy. Bir sonraki sayfa Overworld. Orada ilk izi ara.",""),
("field_pack","tool light stash",1,5,"!minecraft:bundle","Dışarıdan gelen ses","Kendi sesin sandın. Kayıt, senden bir saniye önce nefes aldı.","Kazma, meşale ve fıçı kayıtları tamam. Overworld sayfasını aç. Kapıdan 32 blok ötede ilk izi dinle. Dönüş için Sefer ekranını kullan.",""),
("trail","field_pack",1,6,"!minecraft:oak_sapling","Bir • Kapı gözden kaybolunca","İlk kez arkanı döndüğünde kapı görünmüyor. Pusula hâlâ aynı yeri gösteriyor.","Sefer ile Overworld yüzeyine çık. Açık gökyüzü altında geminin dış kapısından yatayda 32 blok uzaklaş. Bir saniye bekle. Süreyi kontrol et. Ufuk kaydı için aynı yönde biraz daha ilerle.",""),
("horizon","trail",1,7,"!spyglass","İki • Ufuk","Sinyal gökyüzünden gelmiyor. En parlak iz taşın altında.","Geminin dış kapısından yatayda 96 blok uzaklaş. Suda yüzüyorsan kıyıya çık. Gökyüzünü doğrudan görebildiğin bir yerde bir saniye bekle. Tanık sinyali yakalayınca N → Sefer → İstasyon 11’i aç.",""),
("echo_data","horizon",1,8,"!minecraft:amethyst_shard","Üç • Ön yankı","İstasyon 11 terk edilmiş. Alıcısı hâlâ senin nefesini kaydediyor.","Yeryüzü’nde N → Sefer → İstasyon 11’e bak. Mavi izlere yaklaş. Açık havada işaretin 5 blok yakınında üç kaydı en eskiden en yeniye doğru seç. Yanlış sırada kayıtlar başa döner. Ulaşamazsan kapıdan en az 96 blok uzakta başka bir açık alanda yeniden ölç. Veri Tanık’ta kalır. Cam ve çalışan Powah ile ilk araştırmayı açar.",""),
("iron","horizon",2,0,"iron_ingot","Sinyalin kaynağı","Gövdeyi tutan eski bir perçinin bileşimi tanıdık.","Demir erit. Kızıltaş, altın ve elmas için demir kazma ayır. Ham metallerden birer örnek sakla.","raw_iron 2"),
("copper","horizon",2,-1,"copper_ingot","İletken damar","Bakır, ana devrenin ilk katmanını oluşturacak.","Bakır erit. Laboratuvar, dürbün ve kablolar için bir düzine külçe iyi bir başlangıç.","glass 4"),
("red","iron",3,0,"redstone","Sönen işaret","Sinyal yalnızca birkaç saniye sürüyor.","Demir kazmayla kızıltaş çıkar. Tekrarlayıcı, meşale, gözlemci ve pusula için ayır.","redstone 4"),
("gold","iron",3,1,"gold_ingot","Sahiplik izi","Kilit bir imza bekliyor.","Altın erit. İnci sentezi ve Warp parça tarifleri için birkaç külçe ayır.","bread 2"),
("amethyst","iron",3,-2,"amethyst_shard","Mor yankı","Kalsit tabakasının ardında çınlayan bir boşluk var.","Jeotta tam büyümüş ametist kümesini kır. Tomurcuklanan bloğu yerinde bırak. Başlangıç için birkaç parça sakla.","minecraft:glass 4"),
("glass","horizon",2,-2,"glass","Gözlem penceresi","Yüzeydeki kum, eksik kuvarsı tamamlayabilir.","Kumu erit. Nether'a girmeden ilerlemek istersen kum, cam ve ametistten Kuvars numunesi yap. Yüksek fırında pişir.","sand 8"),
("quartz","red",4,0,"quartz","Keskin frekans","Sinyalde iki ayrı saat darbesi var.","Saha notları • L2 ödülündeki ametisti dört kum ve dört camla birleştir. İki numuneyi yüksek fırında pişir. Bir kuvarsı Powah çubuğuna ayır. Karşılaştırıcı ve gözlemci için toplam iki kuvars, L3 analizi için yeni bir ametist gerekecek.","smooth_stone 3"),
("pearl","gold",4,1,"ender_pearl","Uzaklık katlanıyor","İç mekân, dış gövdenin hacmine sığmıyor.","Enderman avla veya iki ametist, iki lapis ve altından bir inci yap. Bu yol barışçıl dünyalarda da kullanılabilir.","lapis_lazuli 2"),
("link","quartz copper",5,0,"newworldcore:ship_computer_link","İlk bağlantı","Karşılaştırıcının çıkışında eski bir çağrı işareti belirdi.","Üç taş, üç kızıltaş meşalesi ve kuvarsla karşılaştırıcı üret. Demir, kızıltaş ve bakırla Ship Computer Link yap.","copper_ingot 2"),
("key","red gold",5,2,"dwm:tardis_key_1","Yedek anahtar","Kilitte henüz bir gemi numarası yok.","Altın, iki demir ve kızıltaştan boş anahtar yap. Dışarıda kendi kapsülünle eşleştir. Sefer panelinden anahtarsız dönebilirsin.",""),
("capsule","link pearl glass",6,0,"dwm:tardis_exterior_capsule","Yedek kapsül • isteğe bağlı","Kayıp bir gövde için eski imalat planı.","Yeni dünyada gemin hazır. Bu yalnızca eski kayıtta gemin yoksa kullanılacak bir yedek. Aktif geminin yanına ikinci kapsül kurma.",""),
("scope","amethyst copper",5,-2,"spyglass","Optik hizalama","Optik yuva sağlam. Lens eksik.","İki bakır ve bir ametist parçasıyla dürbün yap. Uzakta gördüğün yapıyı incele. Sahada N → Tarama ile yapıyı kayda geçir.","paper 3"),
("console","scope link glass",8,0,"!kubejs:research_console","Saha ölçümü","Dürbün, bağlantı, cam ve ufuk kaydı oda planını açar.","ARS onay düğmesinin üzerine gel. Saha laboratuvarı için çantanda 6 demir, 4 bakır külçesi ve 2 kızıltaş bulundur. 5.000 FE ve 15 WE ayrılır. ARS → Kurtarma → Saha laboratuvarı kur ve paneli aç. Mevcut oda da geçerli.","coal 4"),
("lab","console",9,0,"!kubejs:research_console","Basınç testi","Lambanın altında bir enerji hattı var.","Demir kapıyı düğmeyle aç. Kapı kapanınca panelde Bağlı ışığını ara. Bölmeyi elle kurarsan dışı 5×4×5, içi 3×2×3 olmalı.","copper_ingot 2"),
("grid","lab",10,0,"!kubejs:grid_board","Araştırma I • Güç","İlk dört baskı bin FE harcar.","Girdi’ye bakır külçesi koy, Baskı yap’a bas. Kartları al. FE için alttaki Powah reaktörüne in. WE için Warp matrisini çalıştır. Laboratuvarda bir kızıltaş bloğu ve matrisin gösterdiği FE tutarıyla yedek 10 WE basabilirsin.","coal 6"),
("power","grid",11,-2,"!powah:reactor_starter","Sessiz makine güvertesi","Makine güvertesinin ilk yakıtı çantanda.","Alt katta 7 / 110 / −27 konumundaki hazır Powah Starter reaktörüne uraninit koy. Kömür, kızıltaş ve su verimi destekler. Üretimi aç ve yanında bekle. Görev aktif üretimi okur. Sonraki yük için ham uraniniti erit.","bucket 1"),
("infuser","power",12,-2,"mekanism:metallurgic_infuser","Metalurji","Alaşımlar, kayıp bilgisayarın yeni devrelerine dönüşecek.","Bir güç devresiyle Metallurgic Infuser üret. Enerji girişini Powah hattına çevir. Kızıltaş haznesi ile malzeme girişini ayır.","redstone 6"),
("circuit","infuser",13,-2,"mekanism:basic_control_circuit","İki ayrı hat","Osmiyum devreyi, demir alaşımı veriyor.","Kızıltaşla osmiyum işle. Ayrı bir işlemde kızıltaşla demirden Infused Alloy yap. Sonra hazneyi boşaltıp kömürle demiri iki kez işle ve çelik tozunu erit.","iron_ingot 3"),
("bus","circuit",14,-3,"mekanism:basic_universal_cable","Kablo güzergâhı","Gemi ve dış makineler ayrı enerji depoları kullanıyor.","Çelik ve kızıltaştan temel kablo yap. Bir FE Node Module ve Ship Network Configurator ile gemi ağını kurabilirsin. İlk makineler için jeneratör yeterli.","redstone 4"),
("node","bus",15,-3,"newworldnetwork:fe_node_module","Servis noktası","Aynı kanaldaki düğümler bir hat oluşturur.","FE Node Module üret. Giriş, çıkış ve yüz seçimini Ship Network Configurator ile yap. Bir dış makinenin FE portuna bağlanmadan önce yönü kontrol et.","copper_ingot 2"),
("archive_room","grid",11,2,"!kubejs:archive_console","Mavi oda","Ekranda ikinci bir veri türü belirdi. Yapı izleri.","Çalışan reaktörü doğrula. ARS → Kurtarma → Seyir arşivi için 9.000 FE, 25 WE, 8 demir, 6 bakır ve 4 kızıltaş ayır. Mavi paneli aç.","paper 4"),
("map","archive_room",12,2,"!map","Saha notları • L2","Uzak sinyal yapı tipini tek başına kanıtlamıyor.","Radarda aday bul. Yapıya 48 blok yaklaş. Tarama → Yapı taraması yap. Seyir arşivinde Kayıtlar’dan aynı hedefi seç. Girdi’ye kâğıt koy. Analiz et’e bas. 2.000 FE gerekir.","amethyst_shard 1"),
("archive","map",13,2,"!amethyst_shard","Derin analiz • L3","Ametist, işaretin son yankısını ayırdı.","Kayıtlar’da aynı L2 yapısını seç. Kâğıdın yerine ametist parçası koyup Analiz et’e bas. 6.000 FE harcanır. Analiz yükselir, uçuş başlamaz.","gold_ingot 2"),
("metals","grid",12,0,"!kubejs:metal_die","Araştırma II • Metal","Radar bir olasılık veriyor. Saha ölçümü bu olasılığı kayda çevirir.","Jeoloji sekmesinde demir veya bakır gibi bir metal bul. Dışarıda yatağa 48 blok yaklaş, Tarama → Jeolojik tarama yap ve dört saniye bekle. Laboratuvarda Girdi’ye aynı ham metali koy. ARS dökümhanesi için 12 demir, 8 bakır, 6 kızıltaş, 15.000 FE ve 40 WE ayır. 3.000 FE ile üç kalıp bas.","coal 6"),
("kiln","metals",13,0,"!productivemetalworks:black_foundry_controller","Yedi parça","Gemi metal haznesinin sinyalini bekliyor.","Reaktör odasında Gemi Dökümhanesi planını kur. Elle kurduysan siyah kontrolcüyü aç.","smooth_stone 3"),
("casting","kiln",14,0,"!productivemetalworks:casting_table","İlk külçe","Metalin soğumasını bekle.","Haznede ham demiri erit. Musluğu aç ve soğuyan külçeyi masadan boş elle al.","coal 4"),
("network","metals circuit",14,-2,"!kubejs:network_board","Araştırma III • ME","Gemi artık veri ve malzemeyi ayrı hatlarda taşıyabilir.","Laboratuvarda Girdi’ye Basic Control Circuit yerleştir. Baskı yap ile 5.000 FE karşılığında altı ME bağlantı kartı alırsın. Kartlar tükenirse tekrarla.","quartz 2"),
("charger","network",15,-2,"ae2:charger","Yüklü kristal","Bir pusula göktaşı arayabilir. Aynı makine kristalleri de yükler.","ME araştırmasından sonra beş demir ve iki bakır külçesiyle Charger yap. Bu görevin iki ametistini ve ME bağlantısı ödülündeki iki kuvarsı bir ME kartıyla birleştir. Dört Certus kristali çıkar. İkisini silikon için sakla. Diğerlerini FE hattına bağlı Charger’da tek tek yükle.","amethyst_shard 2"),
("fluix","charger",16,-2,"ae2:fluix_crystal","Suda birleşme","Suyun dibinde mor bir kristal büyüyor.","Yüklenmiş Certus, kızıltaş ve Nether kuvarsını aynı suya at. Kristallerden birkaçını kablo ve sentez için sakla.","redstone 3"),
("press","network",15,-1,"ae2:inscriber","İlk baskı","Kalıplar göktaşındaki çekirdekte saklı.","ME kartı, Infused Alloy ve pistonlarla Inscriber yap. Dört baskı kalıbını göktaşından bulabilir veya ME kartı, demir ve ilgili malzemeyle üretebilirsin. Certus tozunu eriterek silikon elde et.","iron_ingot 4"),
("logic","press",16,-1,"ae2:logic_processor","Mantık katmanı","Yazıcıda iki yüzü iletken bir devre belirdi.","Mantık kalıbın yoksa üç demir, bir altın ve bir ME kartıyla yap. Bu kalıpla bir altın bas. Kalıbı çıkar. Üste basılı mantık devresini, ortaya kızıltaşı, alta basılı silikonu yerleştir. İlk işlemciyi Elektronik için ayır.","gold_ingot 2"),
("drive","logic fluix",17,-2,"ae2:drive","Bellek rafı","Bir ağın çalışması için büyük kontrolcü şart değil.","Elmasla Engineering Processor bas. ME Drive üret. Energy Acceptor, Fluix Glass Cable ve terminali bağla. Küçük ağı sekiz kanal içinde tut.","glass 6"),
("terminal","drive",18,-2,"ae2:terminal","Ortak ekran","İki çekirdek veri akışının yönünü belirliyor.","Formation Core ve Annihilation Core, iki mantık işlemcisi ve kartla ME Terminal yap. Kabloya tak. İlk testi yapana kadar Crafting Terminal yükseltmesini beklet.","redstone 4"),
("cell","terminal",19,-2,"ae2:item_storage_cell_1k","İlk veri hücresi","Bu hücre günlüklerin taşınabilir bir kopyasını tutabilir.","1k ME Item Storage Cell yap, sürücüde bir eşya depola ve geri al. Finalde aynı hücreyi arşive göstereceksin. Sıvı hücresi çalışmaz.","iron_ingot 2"),
("patterns","metals",14,3,"!kubejs:pattern_board","Araştırma IV • Örüntü","Madenci, bellekte karşılığı bulunmayan cevheri atlar.","Laboratuvarda kızıltaş kullan. Dört tanımlama kartı 3.000 FE tutar. İlk örüntü için ham demir veya bakır ayır.","coal 3"),
("replica","patterns",15,3,"replication:replica_ingot","Mor damar","Derin kayada farklı bir cevher var.","Deepslate Replica Ore bul veya döküm kalıbı, bakır ve kızıltaşla Raw Replica yap. Erit. Kalıpları aynı saha kaydıyla tekrar basabilirsin.","copper_ingot 4"),
("chip","replica",16,3,"replication:memory_chip","Boş bellek","Tanımlama odası öğrendiklerini bu çipte saklıyor.","Memory Chip üret. Chip Storage'ı köprüde Mining Module yakınında kur. ARS odaları uzakta olduğundan madenci oradaki bellekleri okuyamaz.","redstone 4"),
("store","chip",17,3,"replication:chip_storage","Çipi bağla","Bir örüntü, doğru yerde saklanırsa geminin bilgisine dönüşür.","Chip Storage üret ve çipi içine koy. Modülün 64 blok yatay ve 24 blok dikey sınırında kal. Matter Network Pipe ile Replication makinelerini birbirine bağla.","glass 4"),
("identify","store",18,3,"replication:identification_chamber","Adını öğren","Örüntü yalnızca doğal kaynaklara kaydedilebiliyor.","Identification Chamber üret. FE sağla. Çip deposuna bağla. Ham demir veya bakır örneğini tarat. Gerekirse aynı maddeden ekle. Örüntüyü ağda görmeden kazıma başlama.","raw_iron 3"),
("mined","identify",19,3,"!newworldcore:mining_module","Birinci kazım","Kayıt defteri ilk başarılı blok çıkarımını bekliyor.","Dış gövdeyi tanınan cevherin bulunduğu bölgeye getir. El frenini çek. Köprüdeki madencilik terminalinde veya alt güvertedeki kazı makinesinde Kazıyı başlat düğmesine bas. Kalkan gerekmez. Freni bırakırsan kazı durur. Tekrar park edince düğmeden başlat. Collection Buffer'da yer bırak. MINED RESOURCES artınca gemide birkaç saniye bekle.","coal 8"),
("automation","casting logic",17,0,"!kubejs:automation_board","Araştırma V • Otomasyon","Döküm ve mantık devreleri aynı plan üzerinde birleşti.","Laboratuvarda Logic Processor kullan. 8.000 FE karşılığında altı otomasyon kartı al. Bu kartla ileri makineleri ve ME Controller'ı kurabilirsin.","iron_ingot 4"),
("factory","automation",18,1,"industrialforegoing:machine_frame_pity","Üretim hattı","Basit bir şasi, el işçiliğini azaltacak ilk adım.","Bir otomasyon kartıyla Pity Machine Frame yap. Fluid Extractor ve Latex Processing Unit üretim hattını buradan genişletebilirsin.","oak_log 4"),
("tablet","automation",18,0,"celestech:holotablet","Yıldız haritası","Kayıp yıldızların koordinatları hasarlı.","Başlangıç Holotablet’ini sakla. Kaybolursa kitap, bakır, cam ve kızıltaşla yenisini üret. Gök cismi verilerini incele. Bu tableti Stellar Fabricator tarifinde kullanabilirsin.","paper 4"),
("stellar","tablet",19,0,"celestech:stellar_fabricator","Yörünge atölyesi","Tanık bu atölyeyi ayrı bir deney olarak kaydetti.","Stellar Fabricator üret. Çelik, piston, Logic Processor ve otomasyon kartı kullanılır. İlk sinyal ve Yankı rotası için bu atölye gerekmez.","gold_ingot 1"),
("synthesis","automation mined",20,2,"!kubejs:synthesis_board","Araştırma VI • Sentez","Artık gemi, çıkardığı maddeyi yeniden üretebilecek.","Laboratuvarda bir Fluix Crystal işle. 10.000 FE ile dört sentez kartı alırsın. Birini Replicator için ayır.","coal 6"),
("recycle","synthesis",21,2,"replication:disintegrator","Madde hesabı","Ham madde stoğu sınırsız değil.","Disintegrator ve Matter Tank üret. Boru ağına bağla. Matter değeri olan fazla ham maddeleri ayrıştır. İhtiyacın olan türü terminalde kontrol et.","glass 4"),
("replicator","recycle",22,2,"replication:replicator","Örüntüden maddeye","Motor ve sentez kartı kullanıma hazır.","Replicator Motor ve Replicator üret. Aynı ağa Chip Storage, Matter Tank ve Replication Terminal bağla. FE ve uygun Matter sağla. Çipteki ham metali iste.","redstone 4"),
("end","replicator cell archive factory node pearl",23,0,"!ae2:item_storage_cell_1k","01 • İlk sinyal","Bozuk kaydın son satırı çözüldü. Bu koordinatlar yıldız haritamızda yok.","Seyir arşivinin Girdi yuvasına 1k ME Item Storage Cell koy. Hücreyi doğrula’ya bas. Hücre sende kalır. /nw1 eksik araştırmaları gösterir. Yeni rota için gemin, ağın ve örüntü arşivin hazır.","golden_apple 1"),
]

SIDE = [
("clone_sample","suit",-2,2,"!neosync:shell_constructor","Yedek bir kalp","Camın arkasında seninle aynı boyda bir gölge var.","Girişteki asansörde bir kez eğilip Y 124 ara katına in. Güneye, X −1, 0 veya 1 ve Z 14 konumundaki üç klon kapsülüne git. Canın bir kalpten fazlayken boş elinle boş bir kapsüle sağ tıkla. Örnek alımı bir kalbe kadar can götürür. Üretim başlayınca yanında bekle.",""),
("clone_ready","clone_sample",-3,2,"!minecraft:heart_of_the_sea","İkinci nabız","Bir kalp atışı daha duyuyorsun. Bu kez yankı değil.","N → Sefer → Kurtarma ekranını aç. Üretim için 102.400 FE gerekir. Yüzde ilerlemiyorsa arkadaki FE düğümünü kontrol et. Gemide yedek hazır olunca otomatik dönüş etkinleşir. Bir ölüm bir klon kullanır. Yedek kalmazsa normal doğuş kuralları geçerlidir. Çıkmadan ikinci bir kapsül hazırlayabilirsin.",""),
("recover_item","clone_ready",-4,2,"!minecraft:recovery_compass","Geride kalanlar","Tanık son sinyalini sakladı.","İsteğe bağlı. Bilerek ölmen gerekmiyor. Ölürsen N → Sefer → Kurtarma altında son boyut ve koordinatları oku. Kapsülü yenile. El frenini bırak, rotayı incele, WE bedelini kontrol edip gemiyle uç. Zaten yakındaysan doğrudan dış kapıdan in. Son ölümünde düşürdüğün bir eşyayı yerden al. Lav ve boşluk eşyaları yok edebilir. Gemi içinde öldüysen kayıtlı konuma yürü.",""),
("refit","grid",-1,8,"!kubejs:expedition_pickaxe_2","Başlık değişimi","Sapın içindeki kılcal kanallar yeniden parlıyor.","Laboratuvarda Girdi’ye sefer aletini, Kart’a bir güç devresi koy. Yükselt’e basıp Ürün’ü al. Demir başlık açılır. Sonraki seviyelerde ME bağlantı kartı ve sentez kartı gerekir. Kazma, balta, kürek ve kılıcı ayrı ayrı yükseltebilirsin.",""),
("cc","grid",10,-2,"newworldcore:wall_glass","Işığı yakala","İlk üç ekran gemide hazır. Yeni bir duvar için ekran camı üret.","Camları yan yana diz. Alt sıranın ortasını tek bir kontrol paneline ayır. Ekranı 3 × 2 boyutundan 11 × 8 boyutuna kadar genişletebilirsin. Genişlik tek sayı olmalı.","redstone 2"),
("orb","grid",10,-3,"powah:energizing_orb","Yükleme halkası","Enerjiyi bir malzemenin içine yönlendir.","Dört cam, bir dielektrik kasa, iki yatay yalıtım çubuğu, bir kızıltaş ve bir güç devresiyle Energizing Orb yap. Küreyi reaktörün yanına yerleştir. FE kablosu enerji çubuğuna bağlanır.","coal 3"),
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
from pages import PAGES, GROUPS, layout
for index,(key,parents,item,title,hint) in enumerate(BRANCHES):
    SIDE.append((key,parents,11+index,9,item,title,"Tanık • İsteğe bağlı deney",hint,""))
ROWS.extend(SCIENCE+journal())
OPTIONAL={r[0] for r in SIDE}|{"key","capsule"}
ROWS.extend(SIDE)
from industry import expand, QUANTITIES
from voyage import revise
ROWS=revise(ROWS,OPTIONAL)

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
    positions=dict(layout())
    assert len(list(layout()))==len(positions) and set(positions)=={r[0] for r in ROWS}
    group_ids={name:uid("group."+name) for name in GROUPS}
    groups=[dict(id=group_ids[name]) for name in GROUPS]
    titles={f"chapter_group.{group_ids[k]}.title":name for k,name in GROUPS.items()}
    quests={filename:[] for filename,*_ in PAGES}
    evidence=[]
    seen=set()
    cells=set()
    for key, parents, x, y, icon, title, log, hint, reward in ROWS:
        filename,x,y=positions[key]
        assert key not in seen and (filename,x,y) not in cells
        deps=parents.split()
        assert all(dep in seen for dep in deps)
        seen.add(key)
        cells.add((filename,x,y))
        item=full(icon.lstrip("!"))
        server=icon.startswith("!")
        criterion={"trigger":"minecraft:impossible"} if server else {
            "trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":item}]}}
        if key in QUANTITIES:
            criterion["conditions"]["items"][0]["count"]={"min":QUANTITIES[key]}
        # FTB Quests announces these same objectives. Keep vanilla evidence silent.
        display={"title":{"text":title},"description":{"text":hint},"icon":{"id":item},
                 "frame":"challenge" if key=="end" else "goal" if server else "task",
                 "announce_to_chat":False,"show_toast":False,"hidden":False}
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
        task_id=uid("task."+key)
        if server:
            tasks=[dict(type="advancement",id=task_id,advancement=NS+node(key))]
            for link in GUIDES.get(key,[]):
                tasks.append(dict(type="item",id=uid("guide."+key+"."+link),
                             item=dict(id=link,count=1),consume_items=False,optional_task=True))
            if key in GUIDES:
                titles["quest."+qid+".quest_desc"].append("Tarif için eşya simgesine tıkla. Ek simgeler bilgi amaçlıdır ve malzeme tüketmez.")
        else:
            tasks=[dict(type="item",id=task_id,item=dict(id=item,count=1),
                        count=QUANTITIES.get(key,1),consume_items=False)]
            evidence.append(f"{task_id} {node(key)} {item} {QUANTITIES.get(key,1)}")
        q=dict(id=qid, x=x,y=y,icon=dict(id=item,count=1),tasks=tasks)
        if deps:
            q["dependencies"]=[uid(d) for d in deps]
        if server:
            q["shape"]="diamond"
        if key in OPTIONAL:
            q["optional"]=True
            q["shape"]="square"
            if filename not in {"01_galley","01_care","08_preflight"}:
                q["hide_dependency_lines"]=True
        if key in {"bench","end"}:
            q["size"]=1.25
        if key=="end":
            q["hide_dependency_lines"]=True
        if reward:
            material, amount=reward.split()
            q["rewards"]=[dict(type="item",id=uid("reward."+key),item=dict(id=full(material),count=int(amount)))]
        quests[filename].append(q)
    assets=ROOT/"src-patches/newworldcore/resources"
    plan=assets/"data/newworldcore/mbtool_structures/productive_metalworks/new_world_foundry.nbt"
    plan.parent.mkdir(parents=True,exist_ok=True)
    plan.write_bytes(foundry())
    (assets/"newworld-item-evidence.txt").write_text("\n".join(evidence)+"\n",encoding="utf8",newline="\n")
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
    (FTB/"chapter_groups.snbt").write_text("{\n\tchapter_groups: "+snbt(groups)+"\n}\n",encoding="utf8",newline="\n")
    for order,(filename,group,label,_) in enumerate(PAGES):
        chapter_id=CHAPTER if filename=="01_kurtarma" else uid("chapter."+filename)
        titles[f"chapter.{chapter_id}.title"]=label
        page=quests[filename]
        chapter=dict(filename=filename,group=group_ids.get(group,""),id=chapter_id,order_index=order,
                     icon=page[0]["icon"],hide_quest_details_until_startable=True,
                     hide_quest_until_deps_complete=order>0,hide_quest_until_deps_visible=True,
                     default_hide_dependency_lines=False,default_quest_shape="circle",quest_links=[])
        # FTB considers a page with only optional lessons complete on the first action.
        # Keep the individual quest notifications without announcing a premature finish.
        if filename in {"01_galley","01_care","08_preflight"}:
            assert all(q.get("optional") for q in page)
            chapter["disable_toast"]=True
        content="{\n"+"".join("\t"+k+": "+snbt(v)+"\n" for k,v in chapter.items())
        content+="\tquests: [\n"+"".join("\t\t"+snbt(q)+"\n" for q in page)+"\t]\n}\n"
        (FTB/f"chapters/{filename}.snbt").write_text(content,encoding="utf8",newline="\n")
    for loc in ["en_us","tr_tr"]:
        (FTB/f"lang/{loc}.snbt").write_text("{\n"+"".join("\t"+k+": "+snbt(v)+"\n" for k,v in titles.items())+"}\n",encoding="utf8",newline="\n")
    print(len(quests),"pages,",len(ROWS),"quests,",len(cells),"unique positions, all connected")
if __name__=="__main__":
    generate()
