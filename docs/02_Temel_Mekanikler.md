# Temel mekanikler

Güncel sürüm NewWorldCore `0.5.82.0-alpha-maintenance` • 28 Aralık 2026 • [01 • Kurtarma](20_Chapter_1_Kurtarma.md)

| Mekanik | Durum | Uygulama |
|---|---|---|
| Gemi Tanıtımı | Alpha | Quantum kart yuvaları, ME ve Replication, radar, madencilik, üç matris ve ilk çıkış kilidi |
| Tanık | Alpha | Tablet ve N paneli ortak gemi verisini kullanır. Üretim için bağlı oda paneline yaklaş. |
| Donanım | Alpha | Bağlı Quantum seti ve laboratuvarda ayrı ayrı geliştirilen dört isteğe bağlı Sefer aleti |
| Oda kontrolü ve matrix | Alpha | Kapalı oda kabukları, modül sayımı, bütünleştirme ve koruma |
| Gemi ağı | Alpha | FE/eşya/sıvı/gaz taşıma, oda bağlantıları, öncelik ve telemetri |
| Mining M1 | Alpha | Scan → Extraction, FE tüketimi, yükseltmeler, derin depolama ve güvenlik koşulları |
| Geological deposits | Alpha | Deterministik worldgen, Accuracy 0/I/II/III kademeli tanımlama, aile bazlı config eşikleri, fiziksel blok doğrulamalı Geological Field Survey ve kalıcı deposit verisi |
| Structure Radar | Alpha | Canlı structure registry üzerinden vanilla/modlu yapı taraması, family filtreleri ve şema-v3 keşif veritabanı |
| Navigasyon | Alpha | Hedef seçimi, geçmiş/favoriler, rota hesabı ve çok duraklı ilerleme |
| Player Navigation | Temel kabul geçti | Hedef/rota/sonraki hop, WE tahmini, manuel konum kaydı, favoriden SEND TO SHIP |
| Player Mining | Temel kabul geçti | Canlı alan/ilerleme/buffer görünümü, tarama alanına bağlı kalıcı kaynak sayacı, onaylı STOP MINING |
| Emergency | Temel kabul geçti | Normal portalın getirdiği iç kapı önüne dönüş; başarı sonrası 30 gerçek dakika bekleme, çıkış/girişte korunma |
| Ship Alerts | Temel FE/geçmiş/HUD kabulü geçti | Ortak Overview uyarıları ve sınırlı oturum geçmişi; veri bilinmiyorken arıza sahte biçimde çözülmez |
| Replikasyon | Alpha | Doğal kaynak bilgisi, Matter değerleri ve tarama kısıtları |
| Warp/engine | Deneysel | Oda bileşenleri, Engine Matrix ve DoctorWhoMod seyahat bağlantıları |
| Araştırma | Chapter 1 | Altı laboratuvar işlemi, FIELD yapıları için L2 ve L3, FTB Quests ile 127 başarım |
| [Sefer](21_Tanik_Sefer.md) | Alpha | Kendi köpründe uyanış, 8–14 dakika saha süresi, altı sayfada 42 beceri, 5 kalıcı rota |
| Production Chamber | Chapter 1 | ARS dökümhanesi veya elle inşa edilen oda, 11 metal, üç kademe |
| Genetik | Tasarım | Oynanabilir uygulama henüz tamamlanmadı |

## Sistem bağlantıları

```text
Radar/Jeoloji
      ↓
Keşif ve bilgi kaydı
      ↓
Mining veya Replication
      ↓
Gemi ağı ve depolama
      ↓
Oda, motor ve navigasyon yükseltmeleri
      ↓
Daha uzak keşif
```

## Teknik sınırlar

- Gemi verisi sunucu tarafında ve gemi/TARDIS kapsamlı tutulmalıdır.
- İstemci yalnızca görüntü ve kullanıcı girdisi sağlamalıdır.
- Aynı custom modun birden fazla JAR sürümü birlikte yüklenmemelidir.
- Radar, navigasyon, deposit ve replikasyon isimleri ortak kaynak kimlikleri kullanmalıdır.
- Discovery kayıtlarında `discoveredAt` ilk keşfi, `lastSeenAt` son tekrar gözlemini temsil eder; analiz seviyesi 0-3 arasında kalıcıdır ve düşürülemez.
- Alpha özellikler varmış gibi belgelenmeden önce mevcut JAR ve oyun testiyle doğrulanmalıdır.
- Konum kaydetme, hedef seçme, rota hesaplama ve gemiyi uçurma farklı işlemlerdir; tek düğmeyle aynı işlem sayılmazlar.
- Mining kaynak adetleri kazılan blok sayısıdır; düşen eşya sayısı veya gerçek deposit remaining yüzdesi değildir.
- Favori/konum ve acil dönüş beklemesi kalıcıdır; Ship Alerts geçmişi yalnız mevcut oturum içindir.
