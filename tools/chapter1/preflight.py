"""Parallel lessons. Keep the existing main story IDs, gates and research times."""

def lessons(step,by):
    def task(key,deps,icon,title,text):
        step(key,deps,"!"+("kubejs:" if icon=="warp_lens" else "newworldcore:")+icon,title,text)

    by["clearance"][7]+=" İlk dönüşte yemek yapacağız. Birer ekmek, pişmiş somon ve havuç ayır."
    by["return_home"][7]+=" Su altında sefer süren olsa da nefesin biter. Dönüşte Gemi Mutfağı sayfasından ocağını al."
    task("galley_water","return_home","field_canteen","Eve dönünce",
         "İlk dönüşünde matarayı Su yuvasına tak veya eline al. N → Sefer → Beslenme / Matara ile 4 yuduma tamamla. Görev ödülündeki tek seferlik ocağı al. Yeni ocak ve otomasyon için Güç araştırması gerekir.")
    by["galley_water"][8]="newworldcore:galley_hob 1"
    task("galley_open","galley_water","galley_hob","Sıcak bir şeyler",
         "Sefer ocağını gemide boş bir yere yerleştir ve sağ tıkla. Enerjiyi gemiden çeker. Malzemeleri çantanda tut. İlk yemek için makine hattı kurmana gerek yok.")
    task("galley_meal","galley_open","bridge_sandwich","Köprüde ilk öğün",
         "Ocakta ekmek, pişmiş somon ve havuçla köprü sandviçi hazırla. 450 FE. Bunları yediysen Kumanya menüsünden başka bir öğün de olur. Malzemeyi yuvaya bıraktıysan elle pişirmeden önce çantana al.")
    task("galley_balance","galley_meal","watch_stew","Tek çeşit yetmez",
         "N → Sefer → Beslenme ekranında beş grubu da en az %60’a çıkar. %80’de ikinci kademe açılır. Eksik gruplar için farklı yemekler seç. Gemide tokken de eğilip sağ tıkla takviye yiyebilirsin. Dengeyi gemide kontrol et.")
    task("galley_bottle","galley_water grid","galley_sink","Temiz su",
         "Güç araştırmasından sonra mutfak lavabosunu kur. Önce matarayı doldur. Bir kova su ve cam şişeyle lavaboda su şişesi hazırla. Kovayı geri alırsın.")
    task("galley_crop","galley_bottle","grow_bed","Dört tepsilik bahçe",
         "Tepsinin iki blok üstüne yetiştirme lambası koy. Arada hava bırak. Havuç, su şişesi ve kemik tozuyla ekim yap. Işığı ve FE’yi koru. Olgunlaşınca ilk hasadı panelden elle al. Gemide en fazla dört aktif tepsi çalışır.")
    by["grid"][7]+=" Gemi Mutfağı’nda su ve tarım, Köz Hazırlığı’nda karbon filtresi açıldı."
    by["metals"][7]+=" Konsolda Çevre → Isıl astar artık kullanılabilir."
    by["automation"][7]+=" Bitince Çevre → Çapa’yı incele."
    by["casting"][7]+=" Hazneye her yuvada tek parça olacak şekilde yükle. Kalan metali de dök. Masada çok az yabancı sıvı kalırsa boş kovayla eğilerek sağ tıkla."
    by["rod"][7]+=" Gemide X 9 Y 110 Z −29 enerji düğümünü Çıkış’a getirip çubuğu besle. İlk deneme için küreye birer demir ve altın koy."
    task("suit_air","grid","carbon_filter","Nefes payı",
         "Araştırma konsolu → Çevre → Karbon. Bir kömür bloğu, 2 dk ve 50.000 FE. Filtreyi Curios → Solunum’a tak. Köz’de Y 68 ve altında tam karbon filtresi yaklaşık 60 saniye dayanır. Bu süre sefer sayacından bağımsızdır. Yedek taşı.")
    task("suit_heat","metals","thermal_liner","Isıyı kes",
         "Çevre → Isıl astar. Bir Powah dielektrik macunu, 3 dk ve 90.000 FE. Astarı İklim yuvasına tak. İstasyon 11 ısı eğrisi astarın yerini tutmaz. Isı yükselirse gemiye çekil.")
    # Older saves can finish Electronics through an existing network without
    # the optional equipment walkthrough. Let players see the plan in advance.
    # Preflight verifies the real research flags and installed components.
    task("suit_gravity","metals","gravity_anchor","Ağır adımlar",
         "Elektronik araştırması bittikten sonra Çevre → Çapa. Normal pusula, 5 dk ve 200.000 FE. Yerçekimi çapasını Saha yuvasına tak. Köz’ün 1,25 g çekimi normale yaklaşır. Sıçramadan önce düşüş payı bırak.")
    task("suit_check","suit_air suit_heat suit_gravity","carbon_filter","Üçlü kontrol",
         "Gemide astarı, çapayı ve en az 60 saniyelik yoğun gaz süresi kalan filtreyi aynı anda tak. N → Sefer → Köz hazırlığı anlık değerleri gösterir. Kirlenen giysini arındır. Bu hazırlıkları 30 dakikalık seyir hesabından önce yap.")
    task("rinse_suit","metals","rinse_jet","Tozu içeride bırakma",
         "İki blok arayla ikişer blok yüksekliğinde iki arındırma sütunu dik. Boşluğun üstüne iki yıkama başlığı tak. Kirli giysiyi bir su kovası ve 500 FE ile panelden arındır. Kişisel radyasyon dozu kalır. Temizsen bu yan görevi dönüşe bırak.")
    by["pearl"][7]+=" İki kapasitör incisine ek olarak gidişe 7, dönüşe 7 inci ayır. 16 inci için toplam 32 ametist, 32 lapis ve 16 altın gerekir."
    by["stability"][7]+=" N → Sefer → Köz hazırlığı, gidişi ayırdıktan sonra kalan dönüş payını gösterir."
    task("return_stock","metals","warp_lens","Dönüşü de hesapla",
         "Warp kararlılığı araştırmasını bitir. Önce gidişin 1.000 WE’sini karşıla. Ardından 7 inci daha ayır. Bunları çantanda taşı veya konsola yükle. Sandık ve ME sayılmaz. 7 inci için 14 ametist, 14 lapis ve 7 altın yeter. İnci enerji vermez, 300 WE üstünde üretime izin verir.")
    task("drive_ready","metals","engine_dimensional_drive","Sürücü gerçekten bağlı mı?",
         "Gezegensel itki araştırmasından sonra sürücüyü üret. Çantada çalışmaz. Park hâlindeyken motor matrisinde Yükseltmeler → Gezegensel → boş yuva → Kalıcı işle. Etkin motoru Köz hazırlığı ekranından kontrol et.")
    task("warp_ready","drive_ready return_stock","warp_lens","İki yön, tek depo",
         "Yakıt Toplama’yı aç. Gemide 1.000 WE dolmasını ve dönüş payının korunmasını bekle. Köz’e inince toplamanın açık olduğunu kontrol et. Boş depodan yeniden 1.000 WE için 10 milyon FE üretmek gerekir. Ark reaktörü çalışabilir, Powah yedektir.")
    task("return_supplies","return_stock","bridge_sandwich","Yola çıkmadan",
         "Dönüş payı hazırken yanına ocaktan bir öğün al ve matarayı dört yuduma tamamla. N → Sefer → Köz hazırlığı ile son kez kontrol et. Görevler geçmişi, panel şu an üzerindekileri gösterir.")
    by["jump_calc"][7]=by["jump_calc"][7].split("Köprüde")[0]+"Önce Çevre araştırmalarını bitir. Hesap sürerken laboratuvar meşguldür. Bu sırada gemiyi şarj et, dönüş incilerini ve yemeği hazırla. Köz Hazırlığı sayfasına bak."
    by["route_koz"][7]+=" Gemiyle uçmadan N → Sefer → Köz hazırlığı üzerinden dönüş payını ve takılı korumaları kontrol et."
    by["arrived_koz"][7]+=" Önce Yakıt Toplama’yı kontrol et ve gerekiyorsa dönüş incilerini yükle. Dönüş için N → Sefer → Overworld’e uç."
