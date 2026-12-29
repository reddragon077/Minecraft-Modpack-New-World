# New World

> Bilgi, bu evrendeki en değerli kaynaktır.

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.268-blue)
![Durum](https://img.shields.io/badge/Durum-Alpha-orange)
![Ana%20Dal](https://img.shields.io/badge/GitHub-main-black)

New World; keşif, araştırma, jeoloji, otomasyon ve yaşayan bir uzay gemisi etrafında şekillenen hikâye odaklı bir Minecraft mod paketidir. Oyuncunun amacı yalnızca daha büyük makineler kurmak değil; bilinmeyen bir evrende bilgi toplayarak gemisini, üretim altyapısını ve seyahat yeteneklerini aşamalı biçimde geri kazanmaktır.

## 01 • Kurtarma

**Yeni hayatta kalma dünyasında geminin içinde uyanırsın.** **FTB Quests → Gemi Tanıtımı** ile başla. **N → Sefer → Kask** üzerinden Quantum zırhını incele. ME, Replication, radar ve madencilik istasyonlarını gez. Ardından alt güvertedeki FE, Motor ve Warp matrislerini bul. Girişe dönünce kapı açılır. **F6** altı beceri sayfasını açar. Puan koşullarını **N → Sefer → Beceri günlüğü** gösterir. İlk iniş, Pufferfish becerileri, numuneler ve evren geçişi için [Tanık • Sefer rehberi](docs/21_Tanik_Sefer.md). Envanterde FTB Quests simgesi günlük, `/nw1` araştırma özetidir. [01 • Kurtarma](docs/20_Chapter_1_Kurtarma.md) odaları ve üretimi anlatır.

**Köz’e ilk uçuş.** Köprü yanına konsolları kur. Hazır Powah, ME ve Replication sistemlerini kullan. Reaktör odasında Multi Builder Tool ile döküm haznesini kurduktan sonra motoru geliştir. İlk çipi kaydet ve 1.000 WE ile gemiyi Köz’e uçur. ARS genişletmeleri inişten sonra açılır. ProjectE içeren eski dünyalarını açmadan önce yedekle.

## Güncel teknik temel

- Minecraft `1.21.1`
- NeoForge `21.1.268`
- 308 CurseForge modu (307 etkin), 5 kaynak paketi ve 4 shader paketi
- CC: Tweaked ve iki proje JAR dosyasıyla toplam 310 etkin mod dosyası. REMI kapalı.
- Projeye ait iki özel fork: NewWorldCore ve DoctorWhoMod
- **Tanık tableti** ile havaya sağ tıkla. Sağ kenardaki kare ana ekrana döndürür. [İstasyonları kullanma](docs/20_Chapter_1_Kurtarma.md)
- Güncel alpha `0.5.86.0-alpha-essence` • 29 Aralık 2026. [Süreli araştırma, ARS fiyatları ve 231 görev](docs/20_Chapter_1_Kurtarma.md) · [AE2 karşılaştırması ve kurulum](docs/maintenance/2026-12-28-echo.md) · [Üretim odası](docs/08_Production_Chamber.md) · [Void Miner](docs/20_Chapter_1_Kurtarma.md#void-miner). **0.5.80 ve 0.5.81 kayıtlarına yedek aldıktan sonra devam edebilirsin.** Create içeren daha eski dünyaların tek kopyasını açma.
- Runtime-kabul edilen `DISCOVERIES` sekmesi ortak Structure/Geology geçmişini, analiz/kaynak/rezerv/son-görülme ayrıntılarını ve canlı oyuncu mesafesini gösterir; kayıtlar favoriye alınabilir, aktif Navigation hedefi yapılabilir ve gerçek TARDIS rota/hop planına bağlanabilir.
- Aktif DoctorWhoMod fork buildi: `1.0.16-NewWorld-EngineTravel-v5.8.21-Voyage`

30 Kasım 2026 bakımında 126 mod güncellendi ve üç zorunlu kütüphane eklendi. CelesTech ile Immersive Portals CE ortak kayda alındı ve SecurityCraft kaldırıldı. Kullanıcı dünyaya girip tablet ana ekranını açtı. CelesTech kenar yumuşatması kapatıldıktan sonra gemi koridoru görünür oldu. Uzatılan portal görüşü kullanıcı testinden geçti ve her iki oda portalından gidiş ve dönüş logda doğrulandı. FPS ayarı açık. [Ayrıntılı bakım kaydı](docs/maintenance/2026-11-30-mod-updates.md).

Kesin eklenti sürümleri [`manifest.json`](manifest.json) ve [`pack-lock.json`](pack-lock.json) içinde tutulur. CC: Tweaked, CurseForge yayını sonlandığı için lock dosyasının `externalMods` bölümünden Modrinth sürüm kimliği ve SHA-512 ile kurulur; paket oluşturucu bunu `overrides/mods` içine ekler. Üçüncü taraf JAR dosyaları GitHub’a eklenmez; yalnızca projeye ait iki fork JAR’ı repoda saklanır.

NewWorldCore çalışma ayarları [`config/newworldcore/`](config/newworldcore/) altında sistemlere ayrılmıştır. Radar hızı dahil çalışan denge ve performans değerleri bu dizinden yönetilir; her ayarın birimi, etkisi ve artırıp azaltmanın sonucu dosya içindeki Türkçe yorumlarda açıklanır.

## Bugün çalışan ana sistemler

İlk kez bakıyorsanız [oyuncu rehberinden](docs/19_Oyuncu_Rehberi.md) başlayın. Son gelişmeler [değişiklik özetinde](CHANGELOG.md); henüz tamamlanmayan işler [bilinen sınırlarda](docs/Known%20Issues.md) açıklanır.

| Sistem | Durum | Kısa açıklama |
|---|---|---|
| Gemi oda/matrix altyapısı | Alpha | Oda kabukları, kontrolcüler, koruma, gemi panel aileleri ve dekor blokları |
| Gemi ağı | Alpha | FE, eşya, sıvı ve gaz modülleri; oda bağlantıları, öncelik ve telemetri |
| Mining M1 | Alpha | İki aşamalı tarama/çıkarma, kalkan ve el freni koşulları, yükseltmeler ve derin depolama |
| Jeoloji | Alpha | Fiziksel deposit worldgen, radar eşleşmesi, kalıcılık ve modlu maden genişletmesi |
| Navigasyon | Alpha | Dinamik vanilla/modlu yapı radarı, keşif veritabanı, geçmiş/favoriler, rota hesaplama ve çok duraklı seyahat |
| Player Ship Interface | Alpha; temel akışlar doğrulandı | Özet, Sefer, Tarama, Keşifler, Seyir, Madencilik ve Acil dönüş |
| Overview / Ship Link | Temel tek oyunculu kabulü geçti | FE/WE, motor, kalkan, rota ve Matrix durumu; canlı bağlantı, mesafe ve kayıp/geri dönüş |
| Konumlar ve favoriler | Temel kabulü geçti | Konum kaydetme, kopya önleme, yeniden girişte kalıcılık, SEND TO SHIP; hedef ve mevcut rota ayrı tutulur |
| Player Mining | Temel kabulü geçti; genişletilmiş testler açık | Tarama/çıkarma bilgisi, çıkarılan kaynak sayıları, onaylı STOP MINING; yeniden başlatma fiziksel terminalde |
| Emergency Return | Temel kabulü geçti; genişletilmiş testler açık | Kendi gemisinin iç giriş kapısına dönüş; başarı sonrası 30 gerçek dakika kalıcı bekleme. Beacon yok |
| Ship Alerts | Temel FE/geçmiş/HUD kabulü geçti | Overview uyarıları, Collection/drive kontrolleri, sınırlı oturum geçmişi; çözülenler RESOLVED |
| Replikasyon | Alpha | Doğal kaynak tarama bilgisi, ham madde Matter değerleri ve üretim kısıtları |
| TARDIS/gemi seyahati | Deneysel | DoctorWhoMod fork’u ile fiziksel seyahat ve NewWorldCore rota/engine bağlantıları |
| Araştırma ve görev ilerlemesi | Chapter 1 | 88 ana ve 39 yan görev, altı laboratuvar araştırması, yapı analizi ve arşiv finali |
| Production Chamber | Alpha | 11 metal, saha analizi, 3 kademe, FE tüketimi ve sahip kontrolü |
| Genetik gelişim | Tasarım | Uzun vadeli ilerleme katmanı; oynanabilir sistem henüz tamamlanmadı |

## Ana oyun döngüsü

1. Bir bölgeyi, yapıyı veya jeolojik kaynağı keşfet.
2. Radar, terminal veya laboratuvar yoluyla veriyi analiz et.
3. Bilgiyi araştırma ve ilerleme kaydı olarak aç.
4. Gerekli kaynağı çıkar, taşı veya replikasyonla yeniden üret.
5. Gemi odalarını, ağı, motoru ve navigasyonu geliştir.
6. Daha uzak ve daha tehlikeli hedeflere ulaş.

Detaylı akış için [`docs/01_Oyun_Döngüsü.md`](docs/01_Oyun_Döngüsü.md) belgesine bakın.

## Depo düzeni

```text
config/          Paylaşılan mod paketi ayarları
defaultconfigs/  Yeni dünyalara uygulanacak sunucu ayarları
kubejs/          Replikasyon ve paket davranış betikleri
mods/            İki özel fork JAR’ı ve teknik analizler
docs/            Vizyon, mekanikler, hikâye ve teknik tasarım
machines/        Geliştirme bilgisayarlarının bağlantı kayıtları
tools/           CurseForge ↔ GitHub senkronizasyon araçları
src-patches/     Özel JAR’lar için yeniden üretilebilir kaynak yamaları
manifest.json    CurseForge içe aktarma manifesti
pack-lock.json   Kesin eklenti/sürüm/hash kaydı
```

## Belgeler

Belge haritası ve durumları için [`docs/README.md`](docs/README.md) dosyasını kullanın. Güncel mod listesi [`mods/00_kullanılan modlar .md`](mods/00_kullan%C4%B1lan%20modlar%20.md) içinde manifestten üretilir.

## Sıradaki geliştirme odağı

Ana sıra [`docs/12_Gelistirme_Yol_Haritasi.md`](docs/12_Gelistirme_Yol_Haritasi.md) belgesidir.

1. Yeni keşif bildirimlerini gerçek HUD ve geçmiş üzerinde toplu dene. Önceki temel FE kabulü geçerli.
2. Navigation, Mining ve Emergency'nin açık izin/bağlantı/çok oyunculu uç durumlarını takip etmek; kabul edilmiş temel akışları tekrar yapılacak iş gibi listelememek.
3. Yeni yatakta fiziksel Mining Module çalışırken seçili yatak yüzdesini, üretim odasını ve ilerleme dengesini doğrula.

Yeni arazide tüm parçaları üretilen yatakların fiziksel blok sayısı kaydedilir. Eski veya eksik ölçümlerde `EST RESERVE` tahmini korunur. [Oyuncu rehberi](docs/19_Oyuncu_Rehberi.md).

## Proje durumu

Bu repo yayınlanmış son kullanıcı sürümünden çok aktif geliştirme çalışma alanıdır. Dünyalar, kişisel seçenekler, loglar, yedekler ve launcher kimlik bilgileri GitHub’a alınmaz.
