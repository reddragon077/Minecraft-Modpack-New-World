# Gemi donanımı · Donanım Güvertesi

[29 WorldEdit şeması ve kurulum](../structures/nw_kit/README.md) · [Birleşen yüzeyler ve 54 dekor parçası](Kopru_Dekor.md) · [Oyun içi galeri](Galeri.md) · [Yaşam güvertesi](Yasam_Guvertesi_Test.md)

## Matris bakımı

Motor matrisini ve servis panelini kendi geminde, izleyici modundan çıkarak kullan. Ziyaretçi başka bir geminin motorunu bakıma alamaz. **N → Özet → Uyarı geçmişi** kendi geminin kayıtlarını gösterir. Bir arkadaşının gemisine geçtiğinde de bağlantın kendi gemine ait kalır.

Güç, motor veya Warp matrisini açıp **Bakım → Kasayı denetle** seç. Panel kasa ve yuvaları kontrol eder. Eksik parça varsa yerinde onar. Güç ve Warp depoları çalışmayı sürdürür.

[![Motor matrisinden kısa süreli bağlantı testi](gorseller/tanik/motor-bakim.png)](gorseller/tanik/motor-bakim.png)

Motor panelinde hedefin gerektirdiği sürücüyü görebilirsin. Bağlantıyı sınamak için kendi gemin tamamen indikten sonra el frenini çek. **Motor kesintisini sına** seçeneğini 10 saniye içinde onayla. Motor 240 oyun tiki boyunca uçuşa kapanır. Bu süre normal hızda 12 saniyedir. Panel kapansa da sayaç çalışır. **Şimdi bağla** ile erken bitirebilirsin. Sağlam motorun uyarısı ve çözümü N → Özet → Uyarı geçmişi sayfasına düşer. Bir parça hasar görmüşse onardıktan sonra el freni çekiliyken kasayı yeniden denetle.

## Köprü konsolu

JEI’de **Köprü F1** diye ara. Kendi geminde eğimli bankonun orta parçasına veya iki kanadından birine **sağ tıkla**. Tek bir parça yeterli. Görünümü değiştirmek için ana elin boşken **Shift + sağ tıkla**. Bankoya bitişik blok yerleştirirken bloğu eline alıp Shift tuşunu basılı tut.

**Orijinal TARDIS konsolunu gemide tut.** Monitör ve sonik tornavida yuvası o konsolda kalır. Yeni banko geminin mevcut kumandalarına bağlanır. Köprü tasarımında fiziksel konsolu bir servis bölmesiyle gözden saklayabilirsin. Aynı yüklü bölgede, örneğin köprünün hemen altındaki katta kalması iyi olur. Konsolu taşıma veya sökme işlemi otomatik yapılmaz. Bağlantı kesilirse konsolu kontrol et ve bankoyu yeniden aç.

| Uçuş | Koordinatlar |
| --- | --- |
| [![Yüzeydeki gemi ve sıçrama maliyeti](gorseller/tanik/ucus.png)](gorseller/tanik/ucus.png) | [![Üç eksen, adım, yön ve dikey tarama](gorseller/tanik/koordinatlar.png)](gorseller/tanik/koordinatlar.png) |
| **Kalkanlar** | **Sistemler** |
| [![Ana kalkan ve altı koruma](gorseller/tanik/kalkanlar.png)](gorseller/tanik/kalkanlar.png) | [![Monitör ve sonik tornavida yuvası](gorseller/tanik/sistemler.png)](gorseller/tanik/sistemler.png) |

### Kısa uçuş

1. Gemi turunu bitir. **Koordinatlar → Mevcut konum** ile başla. Adımı **×10** yapıp **X +** ile yakındaki bir noktayı hedefle. Dikey tarama güvenli iniş için yüksekliği değiştirebilir.
2. **Uçuş** sayfasında hedefi, motor menzilini ve WE deposunu kontrol et. El frenini bırakınca otomatik kazı durur.
3. **Sıçramayı incele** ile [onay ekranını](gorseller/tanik/onay.png) aç. **Sıçramayı başlat** komutunu vermeden uçuş başlamaz. Hedef veya iniş ayarları değişirse ya da 15 saniyelik onay süresi geçerse yeniden kontrol et.
4. **Faz dışına çık** dış gövdeyi bulunduğu yerden gizler. **Gövdeyi geri getir** ile aynı konumda yeniden belirmesini isteyebilirsin. Bu iki işlem de ayrı onay ister. Gövde geri geldiğinde hedef mevcut konuma döner. Uçuş öncesinde hedefini tekrar kontrol et.

### Diğer kumandalar

- **Uçuş** sayfasından kapıyı ve dış ışığı yönet. Gezegen değişimi için gereken araştırma, çip, sürücü ve enerji koşulları geçerlidir.
- **Koordinatlar** sayfasında araştırmaya açık boyutlar arasında ilerle. Önceki konuma dönebilir veya rastgele bir hedef seçebilirsin. Bu ayarlar yalnızca hedefi değiştirir.
- **Kalkanlar** sayfasında ana kalkanı çalıştırarak altı korumayı ayrı ayrı aç. TARDIS madencilik kalkanı otomatik kazıyı başlatmaz.
- **Sistemler** sayfasından orijinal monitörü açabilir, fiziksel ekranın iki sayfasını değiştirebilir ve yakıt toplamayı yönetebilirsin. Sonik tornavidayı elinde tutup **Yuvaya tak** seçeneğini kullan. **Geri al** aynı yuvadaki aleti geri verir.
- **Seyir terminali** mevcut navigasyonu açar. Elinde dolu harita varsa TARDIS haritadaki konumu veya işaretleri okur. Normal seyir için haritayı iki elinden de kaldır.

## Tanık panelleri

**.96** · Köprü terminalleri, gemi özeti ve aşağıdaki sistem kasaları Tanık ana ekranının 540 × 300 birimlik çerçevesinde açılır. Sağ kenardaki küçük kare Tanık ana sayfasına döner. Sağ üstteki çarpı ekranı kapatır.

| Gemi paneli | Radar yükseltmeleri |
| --- | --- |
| [![FE ve WE göstergeleri](gorseller/tanik/ozet.png)](gorseller/tanik/ozet.png) | [![Beş seyir yükseltmesi](gorseller/tanik/radar.png)](gorseller/tanik/radar.png) |

1. Radarda **Yapılar** veya **Jeoloji** sekmesini aç. **Filtreler** kendi sayfasındadır. Sonuçları kaydırarak veya oklarla gez. Bir satırın üzerine geldiğinde koordinatları görürsün.
2. **Seyir terminalinde** bir yapı veya yatak seç. **Rota** sayfasında hedefi kontrol edip rotayı hesapla. Bu işlem uçuş başlatmaz.
3. **Rota bilgisayarında** uçuş planını incele. **Sıçrama dizisi** her adımın varış noktasını ve mesafesini gösterir. Uzun rotalarda ilk altı adım ve toplam adım sayısı görünür.
4. **Radar → Yükseltmeler** sayfasından menzil, tarama hızı, hassasiyet, rota işlemcisi ve enerji verimini değiştir. Köprüdeki radar ve alt güvertedeki radar aynı geminin parçalarını gösterir.

| Uçuş planı | Sıçrama dizisi |
| --- | --- |
| [![849 blokluk örnek rota](gorseller/tanik/plan.png)](gorseller/tanik/plan.png) | [![İki durak ve mesafeleri](gorseller/tanik/sicrama.png)](gorseller/tanik/sicrama.png) |

### Makine bakımı

Gemi indikten sonra makinenin kasasına sağ tıkla. **Genel bakış** mevcut durumu, **Yükseltmeler** takılı parçaları veya araştırma kademelerini gösterir.

| Sistem | Yükseltme biçimi |
| --- | --- |
| Güç, Warp ve motor matrisleri | Boş yuva seçip parçayı kalıcı işle. Mevcut kademe ve araştırma koşulları geçerli. |
| Madencilik | Kazıyı durdur. Alan, hız, verim, servet ve damar kazısı parçalarını artı ve eksi ile yönet. **Kaynaklar** düğmesi öncelik, koruma ve aktarım kurallarını açar. |
| Dış kalkan, yer çekimi | Her sistemde en fazla üç kalıcı Warp Verimlilik Bobini kullanılabilir. Her bobin temel FE/t bedelini %10 düşürür. Örneğin 1.000 FE/t tüketen kalkan üç bobinle 700 FE/t harcar. |
| Ark reaktörü | Yedi kademeyi ve araştırma koşullarını incele. Araştırma tamamlanınca güç otomatik artar. Üst sınır 100.000 FE/t. |

| Madencilik | Kalkan |
| --- | --- |
| [![Madencilik etkileri](gorseller/tanik/kazi.png)](gorseller/tanik/kazi.png) | [![Kalkan bobinleri](gorseller/tanik/kalkan.png)](gorseller/tanik/kalkan.png) |

[Yakın çekim radar](gorseller/tanik/tarama.png) · [Yer çekimi](gorseller/tanik/cekim.png) · [Ark reaktörü](gorseller/tanik/ark.png) · [Köprü için dekor seçenekleri](Kopru_Dekor.md)

## Köprü ekranları

![WorldEdit ile tek parça kurulmuş ışıklı deneme duvarı](gorseller/kopru/oyun-walls.png)

**.95 oyun içi denemesi.** Örnek duvarı kendi geminde boş bir alanda denemek için [yerleşim kılavuzunu](../structures/nw_kit/README.md#köprü-ekranları) aç. Yeni gemide üç canlı ekran eski duvarlarında gelir. Çerçeve ve eğimli parçalar isteğe bağlıdır. Bu karedeki kamp, yön ve mesafe kontrolü için test kaydına eklenmiş örnek hedeftir.

| Gemi durumu · 7 × 6 | Navigasyon · 5 × 4 | Madencilik · 5 × 4 |
|---|---|---|
| [![Gemi](gorseller/kopru/oyun-main.png)](gorseller/kopru/oyun-main.png) | [![Seyir](gorseller/kopru/oyun-nav.png)](gorseller/kopru/oyun-nav.png) | [![Kazı](gorseller/kopru/oyun-mine.png)](gorseller/kopru/oyun-mine.png) |
| FE, WE, motor, fren, rezerv ve anlık ark üretimi | Hedef yönü, uzaklık, keşif sayısı ve yüklü adımın maliyeti | Tarama, kazı, fren, AE2 tamponu ve ilk üç çıktı |

Boş elle ekranın herhangi bir karosuna sağ tıkla. Tablet sırasıyla **Özet**, **Seyir** veya **Madencilik** sekmesine açılır. Ark satırındaki FE/t değeri o anda matrise giren güçtür. Depo dolduğunda azalır. Seyir halkası yönü gösterir. Mesafe için blok sayısını oku. Yüklü durak yoksa maliyet boş kalır.

Kendi ekranını yapmak için en alt sıranın ortasına tek panel koy. Diğer kareleri **Ekran camı** ile doldur. Genişlik 3, 5, 7, 9 veya 11 blok, yükseklik 2–8 blok olabilir. Çizimin oranı korunur. Geminin sahibi 48 blok içindeyken ekranlar ortak veriyi alır. [Bağlantı kesildiğinde](gorseller/kopru/oyun-off.png) kayıtlı değerler gizlenir.

## Taslak 01

[Tam boy görseller ve yerel galeri](gorseller/kopru/) · [Üretim komutları](gorseller/kopru/Gorsel-Komutlari.md)

Bu üç çizim, NewWorldCore ekranları için örnek verilerle hazırlandı. Galeriyi bilgisayarında açmak için klasördeki görsellerle birlikte `Galeri.html` dosyasını indir. Gemide navigasyon ile madencilik karşı duvarlarda. Ortadaki panel köprünün ana duvarında.

| Navigasyon · 5 × 4 | Gemi durumu · 7 × 6 | Madencilik · 5 × 4 |
|:--:|:--:|:--:|
| [![Kamp alanına rota](gorseller/kopru/02-navigasyon.png)](gorseller/kopru/02-navigasyon.png) | [![Motor, FE ve WE](gorseller/kopru/01-gemi-durumu.png)](gorseller/kopru/01-gemi-durumu.png) | [![Kazı ve aktarım](gorseller/kopru/03-madencilik.png)](gorseller/kopru/03-madencilik.png) |

Gemi durumu ekranında FE ile WE ayrı kadranlarda. Navigasyon ekranı seçilen keşfin yönünü, mesafeyi ve hesaplanan maliyeti gösteriyor. Madencilik ekranında sayılar kazılan blokları ifade ediyor. Fren çekili olsa bile kazı anahtarı kapalı kalabilir. Geçerli veri yoksa ekran, son okunan değerin yerine bağlantı durumunu gösterecek.

## Elle yerleşim · .94

[Ölçüler, komutlar ve dört oyun içi görüntü](../structures/nw_kit/README.md) ile yeni köprüyü bir test kopyasında kurabilirsin. Üçlü dizilimi tek seferde yerleştirmek için güneye bakıp önce `//schem load nw_mx_set`, sonra `//paste -a` kullan.

![Önden görülen Warp, motor ve FE matris istasyonları](gorseller/donanim/kit-matris.png)

Bu istasyonlar aşağıdaki makinelere erişir. Denetleyicileri, kasaları ve kabloları koru. [Mutfak ve fidanlık](Gemi_Mutfagi.md) için `nw_food`, revir ile arındırma için `nw_care`, iki tezgâh ve arşiv için `nw_lab` kullan. Arındırma dört ızgarayı zeminle aynı hizaya yerleştirir.

## Köprünün alt katı · .91

Yeni gemide köprü asansörüne bin ve iki kez eğilerek Y=110'a in. Asansörün merkezi X=0, Z=−20. Güneyde turkuaz güç hücreleri, batıda bakır motor, doğuda mor Warp halkası var. Gemi turunda güç, motor ve Warp sırasını izle. İlgili makineye yaklaşabilir veya kasasına sağ tıklayabilirsin.

| Makine | En × derinlik × yükseklik | Güvertedeki sınır (X / Z) | Geliştirmeler |
|---|---|---|---|
| Güç | 5 × 5 × 5 | −2…2 / −15…−11 | Depolama, giriş ve çıkış, dağıtıcı, acil rezerv. Her tür için sekiz yuva. |
| Motor | 7 × 5 × 5 | −9…−5 / −22…−16 | Beşer menzil, verim ve dengeleyici yuvası. Birer gezegensel ve evrensel sürücü. |
| Warp | 5 × 5 × 5 | 12…16 / −22…−18 | Kondansatör, dönüştürücü, verim bobini ve katalizör. Her tür için sekiz yuva. |

Üç odanın tabanı toplam 265 bloktu. Makineler 85 blok kaplıyor. Aradaki **180 blok** geçiş yolları dahil brüt kazanç. WorldEdit ile plan yaparken Y=110…114 arasındaki kasaları, asansörü, kabloları ve reaktör bağlantılarını koru. Makine bağlantıları bu konumlara sabit. Eski dünyalarda odalar ve eski paneller çalışmaya devam eder. Yeni düzeni görmek için yeni bir gemiyle başla.

<a id="fiziksel-yuvalar"></a>

### Tablet

Kasaya sağ tıklayınca **Genel bakış** açılır. Depo, doluluk ve aktarımı buradan kontrol et. **Yükseltmeler** sayfasında parçanın satırından boş bir yuva seç. Tablet çantandaki uygun parça sayısını ve gereken araştırmayı gösterir. Gemiyi indir ve **Kalıcı işle** düğmesine bas. Sunucu doğru kademeden bir parça alır. Kurulum kalıcıdır. Kasaya elinde parçayla tıklamak tek başına eşya harcamaz.

| Genel bakış | Yükseltmeler |
|---|---|
| [![Güç ve rezerv](gorseller/tanik/guc.png)](gorseller/tanik/guc.png) | [![Yuva seçimi](gorseller/tanik/yuvalar.png)](gorseller/tanik/yuvalar.png) |

**Sekizli sıralar nasıl çalışır?** FE ve Warp'ta her parça türü kendi hızında ilerler. Örneğin acil rezervde bir MK1 hazır gelir. Yedi tane daha yerleştirince 8/8 olur. Metalürji araştırıldıysa tabletteki sıra MK2 için boşalır. Araştırman eksikse 8/8 kalır ve araştırmayı bitirip gemideyken kendiliğinden açılır. İniş ve gemi bağlantısı gerekir. MK8 dolunca sıra tamamlanır.

Yükseltmeler sekmesi mevcut kademeyi, Genel bakış toplam kapasiteyi gösterir. Bir MK1 depolama hücresi 1 milyon FE, bir MK2 hücresi 4 milyon FE kapasite sağlar. Sekiz MK1 hücresi kasaya 8 milyon FE ekler. İlk MK2 ile bu katkı 11 milyona çıkar. Depolanmış FE korunur. Acil rezerv ve taban kapasitesi ayrıca sayılır. Eski bir kayıttaki üst kademe parçalar ilgili kademeye gelince de dolu görünür.

| Kademe | Tarif ve kurulum için gerekli çalışma |
|---|---|
| MK1 | Güç |
| MK2 | Metalürji |
| MK3 | ME ağı |
| MK4 | Elektronik |
| MK5 | Köz örneği |
| MK6 | Kırağı örneği |
| MK7 | Arşiv örneği |
| MK8 | Yarık örneği |

Her üst kademeye geçmek için alt kademenin sekiz yuvasını da doldur. Güç matrisinde depolama, giriş ve çıkış, dağıtıcı, acil rezerv var. Warp matrisinde kondansatör, dönüştürücü, verim bobini ve katalizör var.

**Motorun** menzil, verim ve dengeleyici sıralarında beşer kalıcı yuva bulunur. Güç araştırmasıyla açılırlar. Gezegensel ve evrensel sürücülerin ayrı satırları var. İlkini Gezegensel itki, ikincisini Yarık örneği açar. Eski oda tipi sistemde tarama ve bütünleştirme korunur.

### Sistemler

![Beş makinenin test güvertesinde önden görünüşü](gorseller/donanim/sistemler-94.png)

Yeni gemilerde Y 110 katında her kasa 3 × 3 × 3 blok kaplar. Aşağıda merkezlerin X ve Z konumları var. Mevcut gemilere otomatik blok eklenmez. Kendi düzenin için [WorldEdit şemalarını](../structures/nw_kit/README.md#beş-yeni-makine) kullan.

| Makine | X / Z | Panelin işlevi |
|---|---|---|
| Ark reaktörü | 0 / −29 | Üretim, anlık aktarım ve sıradaki araştırma |
| Kalkan jeneratörü | −5 / −29 | Dış alanı açma, kapatma ve menzil |
| Yer çekimi düzenleyici | −10 / −29 | Standart, hafif veya ağır çekim |
| Yapı radarı | 15 / −14 | Mevcut yapı ve jeoloji taramaları |
| Madencilik | 6 / −14 | Kazı düğmesi, ilerleme ve Kaynaklar ekranı |

**Ark reaktörü** yakıt istemez. Ana FE matrisine enerji verir. Gemi ile bağlı mod makineleri aynı depoyu kullanır. Mevcut çıkış, öncelik ve acil rezerv kuralları geçerlidir. Depo dolunca üretim boş yer kadar düşer. Gemi başına bir ark çalışır. Başka modlardan gelen enerji bu sınıra dahil olmaz. Gemi sahibi çevrimdışıyken üretim durur.

| Araştırma | Tavan (FE/t) |
|---|---:|
| Başlangıç | 2.000 |
| Güç | 5.000 |
| Elektronik | 10.000 |
| Köz örneği | 20.000 |
| Kırağı örneği | 40.000 |
| Arşiv örneği | 65.000 |
| Yarık örneği | 100.000 |

**Dış kalkan** inmiş geminin dış konumunu merkez alır. Bobinsiz 12, 20, 32 ve 48 blok yarıçap için sırasıyla 1.000, 3.500, 14.200 ve 46.000 FE/t harcar. Alandaki oyuncularda ateş, lav ve sıcak zemin hasarını önler, zehir etkisini temizler ve düşmanları dışarı iter. Kalkan içindeyken [gezegen kaynaklı sıcaklık, gaz ve ışınım](Gezegen_Kosullari.md) kesilir. Giysindeki filtre harcanmaz. Biriken tozu arındırma kabininde temizle.

**Yer çekimi düzenleyici** bobinsiz 500 FE/t harcar. 0,5 g, 1 g veya 1,5 g seç. Ayar güvertelerde ve etkin dış kalkanın içinde geçerlidir. Alan dışına çıktığında kendi çekim değerin geri gelir.

**Kazı** için köprü terminalini veya alt güvertedeki kasayı aç. El frenini çek ve **Kazıyı başlat** düğmesine bas. **Kazıyı durdur** veya freni bırak. Yeniden park etmek tek başına kazıyı başlatmaz. **Kaynaklar** ayrıntılı terminali açar. Tarama %100’de kalıyor ve çıkarma başlamıyorsa Replication tanımlama odasında cevheri öğret ve belleği kazı modülünün yakınında sakla. Enerji ve toplama tamponunu da kontrol et. Mining Shield oyuncuya dışarıda kazma hızı sağlar ve otomatik kazıdan bağımsızdır.

![Madencilik paneli](gorseller/donanim/kazi-94.png)

### Köprü monitörü

Güncellemeden önce eski profili ve dünyayı yedekle. .95 ilk yüklemede standart konumlardaki gelişmiş monitörleri dönüştürür. Taşınmış ekranlar, eski modların blokları ve eşya yuvaları için bu güvence yok. Kendi düzenin varsa kopyada dene, gerekirse panel şemalarını kullan. Alt güvertedeki matrisleri, kontrolcüleri, enerji hatlarını ve kazı tamponunu yerinde bırak. Ekranlar için modem gerekmez.

### Önceki düzen · .91

| Güç hücreleri | Motor |
|---|---|
| [![Güç matrisi](gorseller/donanim/matris-fe.png)](gorseller/donanim/matris-fe.png) | [![Motor ve sürücüler](gorseller/donanim/matris-motor.png)](gorseller/donanim/matris-motor.png) |
| **Warp halkası** | **Yükseltme paneli** |
| [![Warp matrisi](gorseller/donanim/matris-warp.png)](gorseller/donanim/matris-warp.png) | [![Parça seçimi](gorseller/donanim/matris-panel.png)](gorseller/donanim/matris-panel.png) |

Bu dört kare eski sürümü gösterir. .93 sürümündeki ön yüz yuvaları .94 ile tablete taşındı. [İlk taslakta](gorseller/donanim/matris-taslak.png) farklı doluluk seviyelerini karşılaştırabilirsin. Yeni gemi temel parçalarla başlar.

## Diğer istasyonlar · .90

[İki laboratuvar ve altı güverte şeması](../structures/nw_deck/README.md) aynı ölçülerde. Eski dünyada bu makineleri yeniden kurman gerekmez. Tanık ile ulaşımı yine oda geri alma bloğundan açabilirsin.

Aşağıdaki kareler NeoForge istemcisinde çekildi. Ekranın çizimi komşu bloğa göre seçilir. Grafikler sabit. Fidanlık fotoğrafında büyüme aşamaları yan yana gösteriliyor. Güncel değerler için etkileşim panelini aç.

| Numune tarayıcı | Donanım tezgâhı |
|---|---|
| [![Tarama haznesi](gorseller/donanim/deneme-numune.png)](gorseller/donanim/deneme-numune.png) | [![Kıskaçlı kol](gorseller/donanim/deneme-donanim.png)](gorseller/donanim/deneme-donanim.png) |
| **Revir** | **Arındırma** |
| [![Tanı kolu](gorseller/donanim/deneme-revir.png)](gorseller/donanim/deneme-revir.png) | [![Su sütunları](gorseller/donanim/deneme-arindirma.png)](gorseller/donanim/deneme-arindirma.png) |
| **Mutfak** | **Hidroponik fidanlık** |
| [![Ocak ve evye](gorseller/donanim/deneme-mutfak.png)](gorseller/donanim/deneme-mutfak.png) | [![Tepsiler](gorseller/donanim/deneme-fidanlik.png)](gorseller/donanim/deneme-fidanlik.png) |
| **Seyir arşivi** | **Köprü** |
| [![Yörünge ekranı](gorseller/donanim/deneme-arsiv.png)](gorseller/donanim/deneme-arsiv.png) | [![Köprü bankosu](gorseller/donanim/deneme-kopru.png)](gorseller/donanim/deneme-kopru.png) |

## Ortak tasarım

Grafit taşıyıcıların üstünde açık renk seramik kapaklar kullan. Sarı mandallar servis noktalarını, turkuaz ışıklar çalışan sistemi işaretlesin. Cihazı gövdesinden de tanıyabilmeliyiz. Tarayıcıda bir numune haznesi, tezgâhta bir kol, arındırmada suyun aktığı iki ızgara var. Gereksiz boru ve düğmeleri azalt. Geçiş alanına makine, duvara erişilemeyen panel koyma.

**Oda ve gemi yerleşimini oyuncu WorldEdit ile yapacak.** Ölçüler genişlik × derinlik × yükseklik. Tablodaki çizimler ilk taslakları gösteriyor. Yer ayırırken yukarıdaki şema ölçülerini kullan. Mevcut matris ve köprü düzenlerini bu çizimlere bakarak sökme.

| Çizim | Blok ölçüsü | Yerleşim notu |
|---|---|---|
| [Mutfak](gorseller/donanim/01-mutfak.png) | 5 × 1 × 2 | Erzak, evye, hazırlık yüzeyi, ocak ve sefer kutusu. Öndeki sırayı boş bırak. |
| [Hidroponik fidanlık](gorseller/donanim/02-fidanlik.png) | 2 × 2 × 3 | Her tepsinin iki blok üzerinde bir Fidanlık ışığı bulunur. Servis deposunu duvara al. Toplu üretim gezegen istasyonlarında kalır. |
| [Arındırma](gorseller/donanim/03-arindirma.png) | 4 × 1 × 3 | İki ızgarayı zeminle aynı hizada göm. Yanlara temiz su ve atık filtresi için birer blok daha ayır. Acil dönüş yolu hep açık kalır. |
| [Revir](gorseller/donanim/04-revir.png) | 3 × 3 × 3 | Kısa muayene masası, tavandan katlanan kol ve zırh üzerinde bölgesel işaret. Uyumaya gerek yok. |
| [Numune tarayıcı](gorseller/donanim/05-numune.png) | 3 × 2 × 2 | Önde çekmece, tarama başlığı ve ekran. Mevcut araştırmaları ve FE kurallarını kullanır. Oyundaki ilk model sabit. |
| [Donanım tezgâhı](gorseller/donanim/06-donanim.png) | 3 × 2 × 2 | Aleti ve kartı tak. Güç, ME ve sentez olmak üzere üç yükseltme var. Oyundaki ilk model sabit. |
| [Seyir arşivi](gorseller/donanim/07-arsiv.png) | 4 × 1 × 3 | Harita tablası, üstünde rota izdüşümü, yanda kayıt rafı. Seyir çipini ve araştırma numunesini farklı simgelerle göster. |
| [Köprü](gorseller/donanim/12-kopru.png) | 5 × 1 × 2 | Radar, seyir ve kazı ekranlarını tek bankoda birleştir. Bu eski şema ayrı el freni içerir. F1 bankosunda fren panelin içindedir. |

## Konsept çizimleri

Aşağıdaki sekiz çizim ilk taslakları gösteriyor. Numaralar ilk taslaktaki sırayı koruyor. Görselleri büyütmek için üzerlerine tıkla. Yerel kopyada [Galeri.html](gorseller/donanim/Galeri.html) dosyasını tarayıcıda açıp sağ ve sol oklarla gezebilirsin. 05 ve 06'da **Çalışan panel** seçeneği gerçek oyuna geçer.

| 01 · Mutfak | 02 · Hidroponik fidanlık |
|---|---|
| [![Mutfak konsepti](gorseller/donanim/01-mutfak.png)](gorseller/donanim/01-mutfak.png) | [![Hidroponik fidanlık konsepti](gorseller/donanim/02-fidanlik.png)](gorseller/donanim/02-fidanlik.png) |

| 03 · Arındırma | 04 · Revir |
|---|---|
| [![Arındırma konsepti](gorseller/donanim/03-arindirma.png)](gorseller/donanim/03-arindirma.png) | [![Revir konsepti](gorseller/donanim/04-revir.png)](gorseller/donanim/04-revir.png) |

| 05 · Numune tarayıcı | 06 · Donanım tezgâhı |
|---|---|
| [![Numune tarayıcı konsepti](gorseller/donanim/05-numune.png)](gorseller/donanim/05-numune.png) | [![Donanım tezgâhı konsepti](gorseller/donanim/06-donanim.png)](gorseller/donanim/06-donanim.png) |

| 07 · Seyir arşivi | 12 · Köprü |
|---|---|
| [![Seyir arşivi konsepti](gorseller/donanim/07-arsiv.png)](gorseller/donanim/07-arsiv.png) | [![Köprü konsepti](gorseller/donanim/12-kopru.png)](gorseller/donanim/12-kopru.png) |

[Görsel üretim komutları](gorseller/donanim/Gorsel-Komutlari.md) · Yerleşik ImageGen ile hazırlanan konseptler mod paketinden ayrı tutulur. Oyun görüntüleri Türkçe test istemcisinden alındı.
