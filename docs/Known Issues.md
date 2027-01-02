# Bilinen sorunlar ve doğrulama listesi

## 0.5.117 • İlk iniş ve keşif

- [Aynı kaydın iki kopyasında](../.codex/conversations/2027-01-02_desktop_approach.md) ilk Köz uçuşunda görülen iki uzun duraklama .117 denemesinde tekrarlanmadı. Hazırlık 30 saniyelik geçici bir yükleme kullanıyor. Hemen kalkış, uzun bekleme, farklı arazi ve bağımsız sunucu için sonuç henüz doğrulanmadı.
- İlk sinyal bir nehre düşebilir. Suyun yüzeyinde kal veya açık bir kıyıya yanaş. Gökyüzünü kapatan bir çatı ölçümü engeller.

## 0.5.116 • İlk Köz yolculuğu

- [Test kaydında](../.codex/conversations/2027-01-02_desktop_roundtrip.md) Köz’e ilk uçuş sırasında sunucu iki kez geride kaldı. Dış kapı bağlanana kadar gemide bekle. İlk inişteki gecikmenin nedeni henüz belirlenmedi.
- [Dolum tahmini](11_Warp.md#enerji-ve-stabilizasyon) gemi çalışırken gereken en kısa süredir. Yüzeyde uzaktayken Warp üretimi durabilir. Dönüşte gemide FE ve Yakıt Toplama’yı kontrol et.

## 0.5.107 • AE2 ile makine bağlantısı

- Her ocağa tek tarif seç. Başka bir örüntü için önce girişleri boşalt. Ocağa bağlı sağlayıcıda seçili tarifin örüntüsünü tut.
- Sahip çevrimdışıyken ve makine bölgesi çalışmıyorken yeni üretim bekler. İlk araştırma veya oyuncu onayı isteyen işlemleri AE2 üretim planına koyma.
- Eşli oyun, ayrı sunucu ve üretim sürerken veri paketi yenileme doğrulanmadı. JEI yer imi uyarısı .107 testinde de görüldü.

## 0.5.106 • JEI istasyonları

- [İstasyon kartları](Gemi_Mutfagi.md#jei) sabit temel maliyetleri gösterir. Kişisel beceri indirimleri ve mevcut FE/WE kuru istasyonda hesaplanır. Kartlar otomatik malzeme aktarmaz. Bir kartın görünmesi, araştırma koşulunu tamamladığın anlamına gelmez.
- Çok oyunculu sunucu ve oyun sırasında veri paketi yenileme ayrıca sınanacak.
- .111 tek oyunculu testinde gemi yüklenirken kısa süre **Motor matrisi bilinmiyor** göründü. Gemi verileri gelince uyarı kendiliğinden kayboldu. Devam ederse [kasayı denetle](Gemi_Donanimi.md#matris-bakımı).
- .105, .106, .111 ve .115 testlerinde AE2 Useful Utilities, JEI yer imleri için `BookmarkOverlayMixin` uyumsuzluğu bildirdi. İstasyon tarifleri açıldı. Bu eklentinin yer imi davranışı doğrulanmadı.

## 0.5.105 • Mutfak ve hidroponik tarım

- [Sefer ocağı](Gemi_Mutfagi.md) ana envanterdeki ve hızlı erişim çubuğundaki malzemeleri kullanır. Dolap ve ME deposundan çekmez. Dört etkin tepsi sınırı NewWorldCore hidroponik tepsileri içindir. Normal tarım alanlarını kapsamaz.
- Eski ekimlerde ürün buğday kabul edilir. Eski kayıtta dörtten fazla dolu tepsinin geçişi ve aynı gemide eşli kullanım henüz sınanmadı.
- Mysterious Mountain Lib başlangıçta bir ses dosyasını bulamadığını bildiriyor. Bu uyarı tek oyunculu testte mutfağı veya büyümeyi durdurmadı.

## 0.5.104 • Dengeli beslenme

- [Denge I ve II](Nano_Vizor.md#dengeli-beslenme) için ilk oranlar belirlendi. Normal seferlerde erzak tüketimi ve eşli oyun dengesi ayrıca izlenecek. İyileşme bonusu, NeoForge iyileşme olayını kullanan can kazanımlarına uygulanır.

## 0.5.103 • Besin etkileri

- [Besin etkileri](Nano_Vizor.md#besin-etkileri) için sınır değerleri ayrı test dünyasında denendi. Eşli oyun, uzun seferlerde denge ve can değerini doğrudan değiştiren modlar ayrıca kontrol edilmeli. Vitamin etkisi NeoForge iyileşme olayını kullanan can kazanımlarında çalışır.

## 0.5.102 • Nano vizör

- [Beslenme](Nano_Vizor.md) için modlu yemekler etiket ve tokluk değerine göre yaklaşık puan alır. Her modun özel tüketim yöntemi, tam sefer dengesi ve eşli oyun henüz doğrulanmadı.
- Vizör yalnızca mürettebatın güncel sefer verisi geldiğinde açılır. Yaratıcı modda ve izleyicide standart arayüzü görmen normal.

## 0.5.101 • Gezegen koşulları

- Yankı’da bir mantar köyü oluşturulurken CTOV silahçı şablonundaki SC Guns tezgâhı, boş eşya yuvaları için günlükte 11 adet `Item must not be minecraft:air` hatası verdi. .100 sürümündeki karşılaştırma testi de aynı sonucu verdi. İki testte de oyun açık kaldı. .82’deki tamirci dükkânı düzeltmesi bu tezgâhı kapsamıyor.
- [Çevre donanımının](Gezegen_Kosullari.md) uzun sefer dengesi ve çok oyunculu kullanım henüz doğrulanmadı.

## 0.5.88 • Gemi atölyesi

- Eski dünyalarda ve çok oyunculu kullanımda [iki makine](../structures/nw_lab/README.md) henüz sınanmadı. Üst ön parçaların üçü de aynı yöne bakmalı. Sonuçları panelden takip et. Görseldeki kol ve hazne hareketleri bu sürümde yok.
- CelesTech görevleri isteğe bağlı. Eski önizlemede ve yan görevlerde CelesTech blokları bulunduğu için modu profilden kaldırma.
- Testte önceki sürümde de görülen Curios örnek yuvası, üçüncü taraf kaynak ve GeckoLib günlük kayıtları sürdü. Yeni dünyada ilk yüklemede DWM kayıt dosyasını bulamadığını bildirdi. Dosya sonradan oluştu ve gemi içi test tamamlandı.

## 0.5.87 • İlk külçe

- Eski dünyada kalmış döküm konsolu ve duvar paneli artık bir ekran açmaz. **Black Foundry Controller** haznenin gerekli parçası. Metalürji tamamlanınca hazneyi aç. İlk külçeyi otomasyona vermeden önce kendi gemindeki masadan elle al.
- Eski kayıt ve çok oyunculu görev ilerleyişi henüz oyuncu testinden geçmedi. Önceki sürümdeki AE2 Useful Utilities yer imi ve bazı üçüncü taraf kaynak uyarıları sürüyor.

## 0.5.86 • Dökümhane ve madde özleri

- JEI bağlantısı görev ayrıntılarındaki eşya simgesindedir. Bir tarifin araştırma kilidi açılana kadar JEI’de görünmemesi beklenir. Gemi turu gibi eylem görevleri, yalnız eşya taşımakla tamamlanmaz.
- İlk Void Miner için Köz’e in. Yüzeyde ana kayaya veya boşluğa kadar açtığın kuyuda dene. Gemi içinde üretim tablosu yok. İleri kademelerdeki hız ve enerji dengesi, devam eden eski kayıt ve çok oyunculu kullanım henüz oyuncu testinden geçmedi.
- Gerçek kayıtla denemeden önce yedek al. İki bilgisayar kendi dünyalarını kullanır. CurseForge'un yerel eklenti listesini yenilemesi gerekebilir.

## 0.5.85 • İlk uçuş

- ProjectE ailesi kaldırıldı. İçeriğini kullanan eski dünya önceki sürümle birlikte yedeklenmeli. Eski görevler otomatik olarak silinmez. Kaldırılan görev sayfasının geçmişi yeni bir hedef sayılmaz.
- JEI’de AE2 Useful Utilities’in yer imi bölmesindeki stok düğmesi için uyumsuz mixin uyarısı var. Normal JEI arama ve tarif işlevlerinden bağımsız. Bazı üçüncü taraf ikon, kılavuz, model ve animasyon kayıtları hâlâ uyarı veriyor.
- Araştırma zamanlayıcısı sunucu çalışırken ve oyuncu çevrimiçiyken ilerler. Güç, bağlantı ve simülasyon hızı süreyi etkiler. Tek oyunculu dünya duraklatıldığında sayaç da durur.
- Yükleme sırasında yüksek bellek kullanımı devam edebilir. Ölçümler kısa test dünyalarındandır. Kalabalık bir gemide saatlerce oyun testi bekliyor.
- Modların tüm üretim otomasyonları için oyuncuya özgü kilitler sınanmadı. Görev ve rotalarda ayrıca gerçek numune, sürücü ve sunucu ilerleme kontrolleri var.

## Önceki gözlemler

**0.5.84 • Atölyeler** — JEI listesi ve tarif ekranı açıldı. EMI eklentileri kurulu, yalnızca EMI’ye özgü ekranlar JEI’ye otomatik aktarılmıyor. JEI ilk yüklemede beş saniyelik süre uyarısı ve AStages yeniden yükleme iletileri kaydedildi. Uzun oyun belleği, gerçek oyuncu ilerlemesi, çok oyunculu kullanım ve tüm metal çeşitleri açık testler. [Test ayrıntıları](../.codex/conversations/2026-12-28_desktop_industry.md)

**0.5.83 • Tarif ve portal uyumu** — .82.1 sürümündeki 45 bozuk tariften 30’u yükleniyor. Pakette bulunmayan içerikler için 15 kayıt koşullu. Ortak alet ve GeodeJEI etiketlerindeki zorunlu başvurular düzeltildi. Geçerli şablonu olmayan Quark boş rün tarifi zırh önizlemesinde atlanıyor. [Kontrol kaydı](../.codex/conversations/2026-12-28_desktop_compat.md) kapsamı ve tekrar deneme adımlarını içerir.

**Diğer mod kayıtları** — Bazı özel makineler vanilla tarif kitabında kendi kategorisini tanıtmıyor. Örneğin Avaritia’nın uç portalı çerçevesi kaydı bir tarif kitabı uyarısıdır. Ender IO bazı boş sonuçlu GeOre pişirme tariflerini içe aktaramıyor. EMI arama takma adlarında eksik çeviriler, Wares ile SC Guns ganimet tablolarında eski biçimler ve bazı sürüm denetimi uyarıları sürüyor. Bunlar ayrı takip edilmeli.

**0.5.82 • Bakım** — Yankı’daki CTOV tamirci dükkânının masa ve raflarında yeni üretilen yapılar için boş eşya hatası düzeltildi. Önceden üretilmiş köylere işlem uygulanmaz. GUI ölçeği 3 iken görev bildirimleri geçici olarak tabletin sağ üstünü kapatabiliyor.

**0.5.81 • Tanık** — Tableti almak için gemide bir envanter yuvası boşalt. Paneli açmak üretimi başlatmaz. Elinde imleçle taşıdığın eşyayı yuvaya geri bırak. Döküm tamamlanmadan ekranı kapatırsan işlem durur. New World dışındaki modların kendi ekranları farklı görünebilir. Doctor ekranlarında yeterli boşluk varsa dış çerçeve ve dönüş tuşu görünür.

**0.5.80 • Mürettebat** — Yeni hayatta kalma kaydında ilk çıkış için on adımı tamamla. .79’da aldığın çıkış izni korunur. Matris derslerini görmek için **N → Sefer → Gemi turunu tekrarla** seç. Yeni oda planı yalnızca yeni kurduğun ARS odalarında görünür. İngilizce ağaçtaki seçimler taşınmaz. Sefer puanları korunur. Beş yeni sayfa kendi istatistiklerin ve görevlerinden hesaplanır.

Eski odada yükseltme için ARS girişine yaklaş, demir kapıyı kapat ve oda yüklüyken dört saniye bekle. Merkez ya da panel konumu doluysa düzen korunur. Elle kurulmuş bölmeler otomatik değişmez. Yeni dekor yeni kurulan odalarda görünür. Tek oyunculu testler diğer modların tüm ekipman taşıma yöntemlerini ve çok oyunculu senaryoları kapsamıyor.

28 Aralık 2026 • NewWorldCore .80.0

## Güncel açık sınırlar

- Ayrı test dünyasında eski SCGuns bıçak etiketi ile Phasorite başvuruları çözülemedi. Bunlar ortak alet etiketlerini ve bazı tarif görüntüleyici girdilerini etkileyebilir. Açılışı, gemi panelini ve ilk malzeme tariflerini engellemedi.

- [Sefer](21_Tanik_Sefer.md) tek oyunculu hayatta kalma hedefler. Farklı tohumlarda arazi ve denge, korumalı bölgeler, çok oyunculu ve ölümden sonraki davranış ayrı test ister. Kapı önünü açık bırak. Sefer geri çağırması, fiziksel motor uçuşundan ayrıdır.
- EMI ve JEI uyumluluk katmanında bazı dış tarifler ve çeviri takma adları, bazı dış modeller ve etiketler yükleme günlüğünde hata verebilir. Kontrol listesi tüm dış modların her tarifini kapsamaz.

- Alpha sürüm; genişletilmiş çok oyunculu, koruma modu, yük/gecikme, config ve bağlantı uç durum kabulü tamamlanmış değil.
- Kapsül kurmadan önce günlükte “no owned ship” mesajı görülebilir. Gemi kurulduktan sonra sürerse Ship Link durumuna bak.
- Yeni keşif olayları ve dolu Collection Buffer ile son blok davranışı otomatik testten geçti. HUD, drive, bağlantı kaybı ve logout uç durumları açık.
- Navigation/Mining/Emergency temel akışları kabul edildi. Deneme dünyasında tek atlamalı rota, hedef ve 4.321 WE acil dönüşte değişmedi. Çok oyunculu ve özel izin kombinasyonları açık.
- Eski veya bazı parçaları henüz oluşmamış yataklarda güvenilir ilk blok sayısı yok. EST RESERVE tahmindir. Oyuncu veya başka makinelerin yaptığı değişiklikler yükleme ya da ölçüm sırasında doğrulanır.
- Radar placement sonucu adaydır; yanlış pozitif olabilir. UNKNOWN STRUCTURE tek başına hata değildir; yerinde Survey kanıtı gerekir.
- [01 • Kurtarma](20_Chapter_1_Kurtarma.md) entegre sunucuda kurulan test senaryolarıyla doğrulandı. Baştan sona yardımsız oyun süresi ve denge ölçülmedi. Eşya görevleri edinmeyi izler. Odaya ait araştırmalar sunucuda, FTB ilerlemesi takım düzeyinde izlenir. Konsollar gemi sahibine bağlıdır. Eski Create dünyasını ayrı tut.
- REMI kapalı. EMI/JEI tarif, Smithing Template Viewer ve model uyarıları, Wares ve SCGuns ganimet tablosu hataları gözlendi. Neo ECO rehber sayfasında biçim sorunu ve Better P2P için eksik isteğe bağlı Modern AE2 desteği var. Türkçe JVM ile FTB Stuff başlangıç hatası için [profil ayarları](maintenance/2026-12-27-ae2.md).
- NewWorldCore'un tam tarihsel kaynak ağacı eksiktir; yeniden üretilebilir geliştirmeler src-patches altında tutulur.

[Oyuncu rehberi](19_Oyuncu_Rehberi.md) · [Aşama/kabul ayrıntıları](12_Gelistirme_Yol_Haritasi.md)

## Tarihsel sorunlar ve düzeltmeler

Aşağıdaki sürüm notları geçmiş kanıttır, güncel iş listesi değildir. Structure Survey'nin eski 80 tick değeri güncel ortak ayarda 20 tick'tir; Geological Survey 80 tick kalır.

- Oyuncu Structure Field Survey `0.5.60.2` altında sabit 96 blokta 13x13/169 yüklü chunk konumunu aynı tickte kontrol ederek sekiz yapıyı yaklaşık 38 ms içinde döndürdü. `0.5.60.4` bunu 48 blok (7x7/49 konum) ve 80 tick gecikmeye indirdi. Runtime logunda tek tarama 4074 ms'de tamamlandı, `ARCHEOLOGIST CAMP` tanındı ve dinamik filtrede görsel olarak doğrulandı; sorun kapandı.
- Laptop `0.5.60.0-alpha-config-suite` tarama kabulünde Radar `ALL` 102 görevi yaklaşık 9,98 saniyede tamamlayıp 101 karışık sonuç, Geology ise yaklaşık 9,00 saniyede 48 deposit verdi. Geology filtre paneli açıldığında sonuç satırları, koordinatlar, scrollbar ve sarı vurgu panelin üstüne çizildi. `0.5.60.1` paneli `Z=1000` katmanına taşıdı fakat ertelenmiş GUI buffer'ları sonradan çizildiği için ekran görüntüsü kabulü başarısız oldu. `0.5.60.2-alpha-config-geology-flush` önce sonuç buffer'larını, sonra son katman popup'ını açıkça flush eder; ekran görüntüsü kabulünde panel tamamen temiz kaldı ve sorun kapandı.
- İlk `0.5.59.0` denemesinde namespace toplu sorgusu 40 saniyeyi aşan server tick'e yol açtı. `0.5.59.1` sorguları tick'lere yaydı fakat tekil locate çağrıları yine 2–8 saniyelik takılmalar üretti. `0.5.59.2`, modlu yapılar için chunk/worldgen yükleyen locate yolunu kaldırıp yalnızca placement koordinat matematiğini kullanır.
- Placement tabanlı radar koordinatı bir yapı için olası üretim noktasıdır; biyom/structure-set seçimi nedeniyle yanlış pozitif ihtimali vardır. Gerçek keşif, oyuncunun yerinde kullandığı Structure Field Survey ile doğrulanır.
- `0.5.59.4`te birden fazla structure ailesinin aynı placement kaydını paylaşması gerçek olmayan `MODDED STRUCTURE` etiketi üretiyordu. `0.5.59.5` kabulünde bu kayıt listeden kalktı ve ortak adaylar `UNKNOWN STRUCTURE` olarak göründü.
- `0.5.59.2` taraması 128 sonuç korumasına ulaştığında ilerleme indeksini artırmadığı için tarama tamamlanmıyordu. `0.5.59.3`, taramayı sonuna kadar ilerletirken yalnızca mesafe olarak en yakın 128 sonucu tutar.
- `0.5.59.3` bitiş filtresi eski 13 vanilla etiketi dışında kalan modlu aileleri sildi ve legacy vanilla locate döngüsü bazı tick'lerde 8–13 saniyelik gecikme üretti. `0.5.59.4`, modlu aileleri bitişte korur ve vanilla yapıları da random-spread/concentric-rings placement verisinden hesaplar.
- `0.5.56.0-alpha-radar-navigation-mining-recovery` konuşma geçmişinde bilinen iyi geri dönüş noktası olarak geçer; yerel binary/source bulunmadan otomatik geri dönüş yapılmamalıdır.
- REMI kapalı. EMI/JEI tarif, Smithing Template Viewer ve model uyarıları, Wares ve SCGuns ganimet tablosu hataları gözlendi. Neo ECO rehber sayfasında biçim sorunu ve Better P2P için eksik isteğe bağlı Modern AE2 desteği var. Türkçe JVM ile FTB Stuff başlangıç hatası için [profil ayarları](maintenance/2026-12-27-ae2.md).
- Araştırma, Production Chamber, genetik ve tam hikâye progression’ı henüz tamamlanmış oynanış sistemi değildir.
- NewWorldCore'un tam tarihsel kaynak ağacı henüz bulunamadı. `src-patches/newworldcore/` genişletilmiş jeoloji değişikliğini yeniden üretilebilir tutar; ileride tam kaynak projeye katlanmalıdır.

## Doğrulanan Discovery Database v3

- `0.5.61.0`, `analysisLevel` ve `lastSeenAt` alanlarını ekler; global kayıt şeması `NWDiscoverySchema=3`tür.
- Eski kayıtta ilk keşif zamanı korunur, tekrar tarama yalnız son görülmeyi ilerletir. FIELD kaynağı, visited/favorite durumu ve daha yüksek analiz seviyesi sonraki RADAR kaydıyla düşürülemez.
- Laptop save kabulünde 449 kaydın tamamında iki yeni alan vardı: 342 kayıt seviye 0, 107 kayıt seviye 1; eksik metadata yoktu.
- `ARCHEOLOGIST CAMP` tekrar Field Survey kabulünde ilk keşif `307066`, son görülme `397848`, kaynak `FIELD`, analiz seviyesi `1` ve visited `1` olarak doğrulandı.
- Structure Radar 102, Geology 48 sonuçla tamamlandı; `Navigation0610`, discovery, Field Survey veya NewWorldCore kaynaklı ilgili exception görülmedi.

## Doğrulanan Geological Field Survey

- `0.5.62.0`, Player GUI'deki eski çevrimdışı Geological Scan kartını ayrılmış mode-1 ağ yolu üzerinden etkinleştirir.
- Tarama uzun menzilli Radar adayını kanıt saymaz; yalnız yüklü chunk'lardaki deterministik depozit şablonunun gerçek bloklarını doğrular.
- Varsayılan profil `48` yatay, `128` dikey blok, `80` tick gecikme, en fazla `8` sonuç, aday başına `4096` kontrol ve en az `3` eşleşmedir; tamamı `player.properties` içinde Türkçe açıklamalıdır.
- Laptop kabulünde boş alan taraması 0 sonuçla tamamlandı. TIN merkezindeki tarama `[-2696, 32, -728]` konumunu 3/4 blok eşleşmesiyle 4016 ms'de doğruladı.
- Kapanan save dosyasında TIN kaydı `GEOLOGY`, `FIELD`, `Visited=1`, `AnalysisLevel=2` ve güncellenmiş `LastSeenAt` ile bulundu; `discoveredAt` korunmuştur. İlgili hata veya exception yoktur.

## Doğrulanan kademeli Geological Analysis

- `0.5.64.0`, Radar Accuracy seviyesini her sonuç için ayrı uygular. Henüz açılmayan aileler Accuracy boyunca anomaly, metallic ve resource-rich biçiminde maskelenirken, kendi eşiğine ulaşan aile L3 exact adına yükselir.
- `config/newworldcore/discovery.properties` içinde 21 deposit ailesinin her biri için `reveal.required_accuracy.*=0..3` anahtarı bulunur. Tanımsız gelecek aileler güvenli biçimde Accuracy III varsayımını kullanır.
- Varsayılan kümülatif aile dağılımı Accuracy 0/I/II/III için `3/10/18/21`dir. Field Survey bir kaydı erkenden exact açabilir ve kalıcı merge kuralı bu kaydı sonraki Radar gözlemleriyle düşürmez.
- Laptop kabulünde dört tarama `24/32/40/48` sonuç kapasitesiyle yaklaşık dokuzar saniyede tamamlandı. Kullanıcı kademeli yazıları ve filtre panelinin sonuç satırlarının üzerinde temiz kaldığını doğruladı.
- Save denetimi 47 `GEOLOGY/RADAR` L3 ve bir korunmuş `GEOLOGY/FIELD` L3 kaydı gösterdi; 66 taranmamış eski Radar kaydı L0 kaldı. Test sonrasında ilgili NewWorldCore exception görülmedi.

## Doğrulanan Player Discoveries ve Navigation eylemleri

- `0.5.65.2`, Player Ship Interface içindeki `DISCOVERIES` sekmesini ortak gemi Discovery Database'ine bağlar; `ALL`, `STRUCTURES` ve `GEOLOGY` filtreleri, sayfalama ve seçili kayıt ayrıntıları çalışır.
- İlk genel 64-kayıt kotası son jeoloji taramaları tarafından doldurularak Structure filtresini boş bırakıyordu. Kota kategori başına 64 olarak ayrıldı; kabul logu `synced=128 total=464 perCategory=64` gösterdi.
- Detay panelindeki eski gemi-tarama mesafesi kaldırıldı. Aynı boyutta oyuncunun canlı 3B mesafesi, farklı boyutta `DIFFERENT DIMENSION` gösterilir.
- Kullanıcı görsel/işlevsel kabul verdi. Dünya/runtime başlangıcından sonra Discoveries render, snapshot, paket yönlendirme veya ilgili exception kaydı oluşmadı.
- `0.5.66.1` ayrıntı paneline göreli `LAST SEEN`, jeoloji kayıtlarına `EST RESERVE`, ayrıca `TARGET`, `ROUTE` ve `FAV` eylemlerini ekledi. Üç eylem de ortak kalıcı Discovery/Navigation verisini kullanır ve `gui.properties` üzerinden ayrı ayrı kapatılabilir.
- Runtime kabulünde Archeologist Camp ve Trial Chambers hedefleri seçildi, favoriye yazıldı ve tek-hop rota olarak TARDIS hedef state'ine uygulandı; Trial Chambers rotası tamamlandı. İlgili action/route exception görülmedi.
- Superseded `.66.0` adayında pozitif eylem modları eski köprü tarafından istemci durum kodu sanılıyordu. `.66.1`, C2S eylemlerini negatif ve testle korunan aralıklara taşıdı.
- Açılıştaki SCGuns tarif şeması ve EMI/JEI ingredient hataları bu değişiklikten önce de bulunan üçüncü taraf uyumluluk kayıtlarıdır; Discoveries kabulünü etkilemedi.

## Doğrulanan radar düzeltmeleri

- Masaüstü oyun ve mevcut dünya `0.5.59.4` ile açıldı.
- Kullanıcı ekranında `Discoveries 101`, `Visited 6` ve dörtten çok erişilebilir satır görüldü; eski dört-kayıt ekran sınırı bu testte doğrulandı.
- Explorify, Better Dungeons ve Structory sınıfları sonuç listesinde görüldü; dinamik modlu adayların bitiş filtresinde kaybolması düzeltildi.
- Birçok `UNKNOWN STRUCTURE` satırı beklenen placement-adayı durumudur; gerçek üretim ve aile adı Field Survey ile ayrıca doğrulanmalıdır.
- `MODDED STRUCTURE` satırları doğrulanmış yapı değildir ve mevcut buildde gerçek hedef gibi kullanılmamalıdır.
- Field Survey gerçek `ABANDONED CAMP` yapısını tanıdı; ancak iki ardışık testte aynı sonuç listesine `COPPER SULFIDE DEPOSIT` de eklendi. Bu, `GEOLOGY` kaydının structure sonucu olarak sızdığını doğrular.
- `0.5.59.5`, NewWorldCore `*_deposit` jigsaw kayıtlarını radar/Field Survey’den dışladı; Field Survey beş gerçek yapı buldu ve jeoloji sızıntısı görülmedi. `0.5.59.6` kabulünde Deposits görünümünde 28 gerçek kayıt ve iki görünür `COPPER-RICH DEPOSIT` satırı korunmuştu.
- `0.5.59.5` temizlik sırasında silinen seçili hedefi `null` yaparak rota varış kontrolünde sürekli `InvocationTargetException` üretti. `0.5.59.6` boş metin sentinelini kullanır; 20 dakikadan uzun oyun oturumunda her iki ilgili hata sayısı da sıfır kaldı.
- `explorify:campsite` gerçek yapısı bulunup yerinde `CAMPSITE` olarak tanındı; dinamik `CAMPSITE` filtresi de ekranda doğrulandı.
- Filtre penceresi açıkken radar sonuçları ve telemetri metinleri panelin üzerine çiziliyordu. `0.5.59.7` paneli ayrı bir ön plan pose katmanında çizdi; takip ekran görüntüleri panel içeriğinin temiz kaldığını doğruladı.
- Yalnız `CAMPSITE` seçiliyken ilk tarama 96 karışık sonuç döndürdü. `0.5.59.8` kesin aile eşleşmesiyle bunu 96 ham adaydan sıfır sonuca indirdi ve seçilmeyen ailelerin elendiğini doğruladı.
- Sıfır sonuç, GUI'nin 5000 blok göstermesine rağmen placement hesabının 100 chunk (~1600 blok) ile sınırlı olduğunu açığa çıkardı; bilinen kamp yaklaşık 3037 blok uzaktaydı. `0.5.59.9` gerçek menzili bağladı ancak random-spread bölge koordinatını Minecraft metoduna zaten bölünmüş halde vererek spacing'i iki kez böldü. `0.5.59.10` her bölgeyi `regionIndex * spacing` chunk koordinatıyla örnekler; oyun kabulünde bir Campsite görevi 5000 blokta bir sonuç döndürdü.
- Laptop `0.5.60.0` `ALL` taraması 102 placement görevini yaklaşık 9,98 saniyede bitirip 101 karışık aile sonucu döndürdü; gönderilen `scan.batch_interval_ticks=8` profilinin yaklaşık yarı-hız hedefi doğrulandı. Geology aynı oturumda 48 depositi yaklaşık 9,00 saniyede tamamladı. `0.5.60.2` yalnız Geology GUI çizim sırasını düzeltir ve scan/config davranışını korur.
- `ARCHEOLOGIST CAMP` yerinde tanıma ve dinamik filtre kabulü daha sonra tamamlandı; kalan test değildir.

## Senkronizasyon sınırları

- `manifest.json` üçüncü taraf eklentileri sabitler; iki custom fork `mods/` altında tutulur.
- KubeJS web server auth anahtarı, WorldEdit oturumları, cache, log, dünya ve kişisel seçenekler GitHub’a alınmaz.
- Her CurseForge örneğinde yalnızca bir NewWorldCore ve bir DoctorWhoMod fork JAR’ı bulunmalıdır.
- Masaüstü bilgisayar `machines/desktop.json` ile kaydedildi; `0.5.59.10` repo/instance tek-JAR ve hash eşleşmesi geçti.

## Tarihsel geniş regresyon referansı

`uraninite_pocket` için Radar → Navigation → TARDIS rota → fiziksel yatak zinciri 1 Eylül 2026'da doğrulandı. Aşağıdaki liste o dönemin geniş regresyon kapsamıdır; kabul edilmiş maddelerin tekrar istenmesi veya tamamının son sürümde yeniden geçtiği anlamına gelmez. Güncel açık kontroller için yukarıdaki sınırlar ve yol haritası esas alınır:

1. FE Matrix kayıt kararlılığı ve mod çakışması için tekrar açılış kontrolü.
2. Gemi verisinin yeniden başlatma sonrası kalıcılığı.
3. Geological Radar ile fiziksel deposit eşleşmesi.
4. Osmium, Tin, Lead, Uranium ve Fluorite depositleri.
5. Aluminum, ortak Nickel, Silver, Zinc, Platinum, ayrı Uraninite ve Certus Quartz depositleri.
6. Lead/Uranium/Nickel için tek aile ve çoklu mod palette kuralları.
7. Navigation `DEPOSITS`, geçmiş ve yeniden başlatma kalıcılığı.
8. Replication tarama bilgisi ve duplicate mineral kuralları.
9. Çok-aileli placement sonucunun `MODDED STRUCTURE` adlı sahte hedef yerine doğrulanmamış aday olarak gösterilmesi.
10. Field Survey runtime yolunun `COPPER SULFIDE DEPOSIT` gibi `GEOLOGY` kayıtlarını structure sonucuna eklememesi.
11. `explorify:campsite`, `structory:abandoned_camp` ve `betterarcheology:archeologist_camp_grassy` için Radar → UNKNOWN → yerinde Field Survey → family adı zinciri.
12. Düzeltme sonrası Structure Field Survey sonucunun hiçbir `GEOLOGY` kaydını structure olarak işaretlemediği regresyon kontrolü.
