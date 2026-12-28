# New World — Oyuncu rehberi

28 Aralık 2026 • NewWorldCore `0.5.84.0-alpha-industry` • Minecraft 1.21.1 / NeoForge 21.1.268

New World bir alpha mod paketidir. Temel panel işlevleri laptopta, ilk bölüm masaüstünde ayrı test dünyalarında denendi. Güncellemeden önce dünyanı yedekle. [Proje](../README.md) · [Değişiklikler](../CHANGELOG.md) · [Bilinen sınırlar](Known%20Issues.md)

**.81’den devam ediyorsan** yeni dünya açman veya matrisleri yeniden kurman gerekmiyor. Alt güvertede FE, Motor ve Warp panellerinin modül sayfalarını aç. Bir modül değiştirirsen **Tara** düğmesini kullanıp modül listesine dön. FE ve Warp sıralamasında soldaki sayı Mk1, en sağdaki Mk8 adedini gösterir. Bu güncelleme gemi turunu ve görev ilerlemesini sıfırlamaz.

**JEI** envanterde sağdaki listede açılır. R ile tarife, U ile kullanım alanlarına bak. Ctrl + O listeyi gizler. EMI ve eklentileri pakette kalır. Sadece EMI için yazılmış görünümler JEI’de eksik olabilir.

[ARS maliyetleri ve Powah başlangıcı](20_Chapter_1_Kurtarma.md) • [Dökümhane kurulum çizimi](08_Production_Chamber.md)

JEI’de `@scguns` aramasıyla antralit cevherinin kullanım alanlarına bak. Mekanism zenginleştirme, arıtma ve enjeksiyon aşamalarını görebilirsin. Tükenmiş elmas çeliğini yenilemek için normal veya elektrikli preste bir Ars Nouveau deneyim taşı kullan. Chipped tezgâhında bir blok seçip çeşitleri arasında gezinebilirsin.

## İlk dünyanı kur

0.5.80 kaydını yedekleyip devam edebilirsin. Create içeren eski bir dünyanın tek kopyasını açma.

1. **Gemi Tanıtımı** sayfasını aç. **N → Sefer → Kask** ile Quantum donanımına bak. [Gemi turunda](21_Tanik_Sefer.md) madencilikten sonra alt güvertedeki üç matrisi gez. Girişe dönünce dışarı çıkabilirsin. **F6** beceri ağacını, **N → Sefer → Beceri günlüğü** altı sayfadaki puan kaynaklarını gösterir.
2. **Hayatta Kalma** sayfasındaki çalışma masası, fırın, kazma, meşale ve fıçı kayıtlarını al. **Overworld** izleri için açık havada kapıdan 32 ve 96 blok uzaklaş. [Kurtarma](20_Chapter_1_Kurtarma.md) odaları ve üretimi anlatır.
3. ARS → Rooms → New World → 01 • Kurtarma ile laboratuvar, seyir arşivi ve dökümhane ekle. Paneli sağda, merkez konsolu demir kapının arkasında bulacaksın. Kapı kapandıktan sonra laboratuvarda Girdi’ye bakır külçesi koy ve Baskı yap’a bas.
4. Metal ve yapıları Tarama ile doğrula. [Dökümhane](08_Production_Chamber.md), AE2, Mining ve Replication görevlerini takip et. [AE2 eklentileri](maintenance/2026-12-28-echo.md) ayrı listelenir.

## Oyuncu panelini açma

Envanterde **Tanık • Gemi tableti** adlı mavi ekranlı tableti bul. CelesTech’in Holotablet’i ayrı bir eşya. Tanık’ı eline alıp havaya sağ tıkla. Sekiz simge gemi panelini, seferleri, taramayı, keşifleri, seyri, madenciliği, beceri günlüğünü ve acil dönüş kontrollerini açar. Sağ kenardaki kareye basarak ana ekrana dön. Ana ekrandaki aynı tuş tableti kapatır. N ve F6 çalışmaya devam eder. FTB kısayollarına normal envanterden ulaşabilirsin. Oda ve matris ekranlarında başlığı kapatmamak için gizlenirler.

Alttaki üç oda kartına dokununca kullanım ipucu görünür. İşlem yapmak için kendi geminde ilgili duvar paneline veya merkez konsola yaklaş. Ekranda bir eşya taşıyorsan önce bir yuvaya bırak. Shift + tık uygun yuvaya aktarır. Kapatınca istasyondaki eşyalar sana döner. Çantanda yer yoksa yere düşebilecek eşyaları kontrol et.

Eski mürettebat gemiye döndüğünde boş bir çanta yuvasına bir kez tablet alır. Yedeğini yapmak için çalışma masasında üst sıraya bakır külçesi, ince cam, bakır külçesi diz. Ortaya pusula, iki yanına kızıltaş, alt ortasına bir bakır külçesi daha koy.

Üstteki Ship Link satırı bağlantıyı gösterir: `ON BOARD`, `CONNECTED`, `DIMENSIONAL` veya `LOST`. Varsayılan aynı-boyut menzili 5000 bloktur; boyutlar arası bağlantı config politikasına bağlıdır. Bağlantı kaybında güncel gemi verileri kullanılamayabilir ve uzaktan eylemler engellenir. Acil dönüşün ayrı güvenlik kuralları vardır.

## Özet ve uyarılar

**Özet** enerji, motor, el freni, Mining Shield, rota, matrix ve dış konumu özetler. `OUT` enerji çıkışını, `NET` net değişimi gösterir.

`ALERT HISTORY` ortak Overview uyarılarını ve Collection/drive kontrollerini izler. Varsayılan FE/WE eşikleri %20 uyarı, %5 kritiktir. Collection yüzdesi eşya sayısını değil kullanılan tür yuvalarını ölçer. Eksik veri, sağlıklı durum veya çözülmüş arıza sayılmaz.

Geçmiş varsayılan son 16 durum değişimini saklar ve sayfa başına 5 satır gösterir. GUI'yi kapatıp açınca korunur; dünyadan/sunucudan çıkınca sıfırlanır. `RESOLVED`, ilgili uyarının sona erdiğini gösterir. Küçük HUD bildirimleri aynı durumu sürekli tekrarlamaz; diğer modlarla action-bar alanını paylaşır. Bağlı geminin yeni yapı ve yatak keşifleri tür bazında gruplanır. Aynı kaydı yeniden taramak yeni uyarı üretmez.

## Tarama ve Keşifler

Radar uzak adayları bulur; **Tarama** bulunduğun çevrede yerinde doğrulama yapar. Structure Survey varsayılan 48 blok / 20 tick (normal hızda 1 saniye); Geological Survey 48 yatay, 128 dikey blok / 80 tick (4 saniye) kullanır. Sunucu yavaşsa gerçek süre uzayabilir.

`DISCOVERIES` içinden `ALL`, `STRUCTURES`, `GEOLOGY` filtrelerini kullan. Ayrıntılarda analiz seviyesi, koordinat, kaynak ve son görülme bulunur. `UNKNOWN STRUCTURE` henüz kesin aile tanımı olmayan aday olabilir; hata olduğunu tek başına göstermez.

- `FAV`: kaydı favorilere ekler/çıkarır.
- `TARGET`: ortak Navigation hedefini seçer; mevcut rotayı değiştirmez.
- `ROUTE`: seçilen kayıt için mevcut rota hazırlama yolunu kullanır; tek başına uçuş başlatmak değildir.

`EST RESERVE` başlangıç tahminidir. Yeni arazide tüm parçaları üretilen yatakta `REMAINING` kalan gerçek blok sayısını, `DEPLETED` tükenmeyi gösterir. Mining panelinde aynı bölgede seçili yatak için kalan yüzde gösterilir. Eski veya eksik kayıtlarda `RESERVE UNMEASURED` görülebilir. Yüzde için yüklenmemiş alanlar zorla açılmaz.

## Konum kaydetme ve Seyir

1. Geminin dışında istediğin noktada `NAVIGATION → SAVE CURRENT LOCATION` kullan.
2. `FAVORITES` listesini aç. Aynı bloktaki tekrar kayıt kopya oluşturmaz; farklı konum ayrı kayıt olur. Konumlar dünyadan çıkıp girdikten sonra da kalır.
3. Bir favoriyi seçip `SEND TO SHIP` kullan. Yalnız ortak hedef değişir; kayıt yapmak veya hedef göndermek gemiyi uçurmaz, WE harcamaz.
4. Yeni rota gerekiyorsa fiziksel Navigation Terminal'de `CALCULATE ROUTE` kullan. Discoveries kayıtlarında `ROUTE` da kullanılabilir. Uçuşun normal enerji ve güvenlik koşulları ayrıca geçerlidir.

Sol kart **seçili hedef**, sağ kart **mevcut rota** olduğu için farklı yerleri göstermeleri normal olabilir. Yeni hedef seçmek eski rotayı otomatik silmez. `NEXT HOP` WE tahmini yalnız yüklenmiş sonraki durak içindir, toplam rota maliyeti değildir. Manuel konumun Y değeri son rota noktasında korunur.

## Madencilik

`MINING` durum, tarama alanı, Scan/Extraction ilerlemesi, Collection/AE Transfer/Replication Feed buffer'ları ve aktarım sayaçlarını gösterir. `WAITING FOR HANDBRAKE` el freni koşulunu beklediğini belirtir; ayrıntılı kontrol fiziksel terminaldedir.

`MINED RESOURCES` çıkarılan **blokları** sayar; düşen eşya/stack sayısı değildir. Eski, izlenmemiş kazımlar ayrıca gösterilir ve kaynaklara uydurma dağıtılmaz. Sayaçlar aynı tarama alanında kaydedilir; yeni alanla sıfırlanır. Scan ve Extraction yüzdeleri bir depositin kalan rezerv yüzdesi değildir.

`STOP MINING` iki tıklamayla onaylanır ve Mining Shield'ı kapatır. Yeniden başlatma, routing, öncelik, Keep ve upgrade ayarları fiziksel terminaldedir.

## Acil dönüş

`EMERGENCY RETURN TO SHIP` ve ardından onay, seni **kendi geminin içinde, normal portalın getirdiği ana kapı önüne** döndürür. Ayrı Teleporter Room'a göndermez. Eski DISTRESS BEACON işlevi kaldırıldı; geçmiş kayıtlar silinmedi.

Başarılı dönüş varsayılan **30 gerçek dakika** bekleme başlatır. Çıkış/giriş süreyi sıfırlamaz, çevrimdışı zaman da sayılır. Başarısız veya engellenmiş dönüş yeni bekleme tüketmez. Navigation hedefi, rota, gemi uçuşu ve WE değiştirilmez.

Normal Ship Link menzili dışında da kurtarma isteği yapılabilir; ancak sahiplik, canlı/yaya oyuncu, gemi durumu ve yüklü/güvenli giriş kontrolleri devam eder. Zaten kendi gemindeyken veya başka TARDIS içindeyken dönüş reddedilir. Güvensiz girişte başka noktaya rastgele ışınlanma yapılmaz.

## Henüz tamamlanmayanlar

Gerçek rezerv ve tükenme kaydı yeni arazide çalışır. HUD, Mining yüzdesi ve görev ekranlarının farklı ölçeklerde okunabilirliği, uzun oyun dengesi, multiplayer ve koruma izinleri için açık kontroller [yol haritasında](12_Gelistirme_Yol_Haritasi.md) tutulur.
