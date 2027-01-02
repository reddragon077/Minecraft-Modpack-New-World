"""Parallel lessons. Keep the existing main story IDs, gates and research times."""

def lessons(step,by):
    def task(key,deps,icon,title,text):
        step(key,deps,"!"+("kubejs:" if icon=="warp_lens" else "newworldcore:")+icon,title,text)

    by["suit"][7]+=" Kaskını incelediğinde mutfak, revir ve arındırma açılır. Ara katta Y 124’teki istasyonları şimdi veya turdan sonra deneyebilirsin."
    by["clearance"][7]+=" Dışarı çıkmadan Gemi Mutfağı’na uğra. İlk sandviçin malzemeleri çantanda."
    by["return_home"][7]+=" Su altında sefer süren olsa da nefesin biter. Dönüşte Revir ve Arındırma sayfasından giysi temizliğine bak."
    task("galley_water","suit","field_canteen","İçme suyu hattı",
         "Su yuvasındaki veya elindeki matarayla mutfak evyesini aç. Eksikse Matarayı doldur. Dört yudumun varsa paneli açman yeterli. Yeni gemide evye ara katta X −8 Y 124 Z 1. Ödülündeki balı revir için sakla.")
    by["galley_water"][8]="honey_bottle 1"
    task("galley_open","suit","galley_hob","Sıcak bir şeyler",
         "Sefer ocağına sağ tıkla. Yeni gemide asansörden Y 124’e in, güneye ilerle, sağındaki tezgâha bak. Ocak X −8 Z −1. Elle yemek yapabilirsin. Ek cihaz üretimi ve ocak otomasyonu Güç araştırmasıyla açılır.")
    task("galley_meal","galley_open","bridge_sandwich","Köprüde ilk öğün",
         "Ocakta ekmek, pişmiş somon ve havuçla köprü sandviçi hazırla. 450 FE. Bunları yediysen Kumanya menüsünden başka bir öğün de olur. Malzemeyi yuvaya bıraktıysan elle pişirmeden önce çantana al.")
    task("galley_balance","galley_meal","watch_stew","Tek çeşit yetmez",
         "N → Sefer → Beslenme ekranında beş grubu da en az %60’a çıkar. %80’de ikinci kademe açılır. Eksik gruplar için farklı yemekler seç. Gemide tokken de eğilip sağ tıkla takviye yiyebilirsin. Dengeyi gemide kontrol et.")
    task("galley_bottle","galley_water","galley_sink","Temiz su",
         "Matara doluyken bir kova su ve cam şişeyle evyeyi aç. Şişeyi doldur. 100 FE harcanır ve kovayı geri alırsın. İlk seferden önce su kovası ararsan bakım fıçısına bak.")
    task("galley_crop","galley_bottle grid","grow_bed","Dört tepsilik bahçe",
         "Tepsinin iki blok üstüne yetiştirme lambası koy. Arada hava bırak. Havuç, su şişesi ve kemik tozuyla ekim yap. Işığı ve FE’yi koru. Olgunlaşınca ilk hasadı panelden elle al. Gemide en fazla dört aktif tepsi çalışır.")
    by["grid"][7]+=" Ocak otomasyonu ve hidroponik tepsi üretimi açıldı. Köz Hazırlığı’nda karbon filtresini incele."
    by["metals"][7]+=" Konsolda Çevre → Isıl astar artık kullanılabilir."
    by["automation"][7]+=" Bitince Çevre → Çapa’yı incele."
    by["casting"][7]+=" Hazneye her yuvada tek parça olacak şekilde yükle. Kalan metali de dök. Masada çok az yabancı sıvı kalırsa boş kovayla eğilerek sağ tıkla."
    by["rod"][7]+=" Çubuk boşsa X 9 Y 110 Z −29 düğümünü Çıkış’a al. Önündeki kablo erişimi kapatıyorsa söküp ayardan sonra geri tak. Reaktörden gemiye güç vermek için Giriş’e dön."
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
    task("med_scan","suit","med_chair","Nabzımı tanıyor",
         "Yeni gemide ara katta X 8 Y 124 Z 2’de muayene koltuğuna sağ tıkla. Tanı kolu bağlıysa sağlık ve zırh değerlerin görüntülenir. Muayene ücretsiz. Sağlıklıysan tedaviye ihtiyacın yok.")
    task("med_heal","med_scan","med_arm","Doku onarımı",
         "Yaralı döndüğünde revir panelinden Tedaviyi başlat. Bir bal şişesi ve 800 FE ile en fazla iki kalp iyileşir. Şişeyi geri alırsın. Balı Gemi Mutfağı → İçme suyu hattı ödülünden alabilirsin. Kendini yaralama, bu görev bekleyebilir.")
    task("rinse_check","suit","rinse_column","Kabin kontrolü",
         "Ara katta X 8 Y 124 Z −5’te arındırma sütununa sağ tıkla. İki yıkama başlığı ve iki sütun bağlıysa giysindeki kir, zehir ve toz değerlerini inceleyebilirsin. Temiz giysiyle de kontrol yapabilirsin.")
    task("rinse_suit","rinse_check","rinse_jet","Tozu içeride bırakma",
         "Keşiften kirli döndüğünde su kovasını çantana al. Kabin panelinden Arındır’ı seç. 500 FE harcanır ve kova geri gelir. Kir, zehir ve yüzeydeki toz gider. Birikmiş radyasyon dozu kalır. Temizsen bu yan görevi sonraya bırak.")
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
