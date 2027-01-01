# New World belge haritası

Bu klasör ürün vizyonu ile uygulama durumunu birbirinden ayırır. Eski konuşma kararları bağlam sağlar; çalışan özellikler yalnızca mevcut dosya ve testlerle doğrulanır.

[Kurulum](Kurulum.md) · [Oyun içi galeri](Galeri.md) · [Teknik özet](Teknik_Ozet.md) · [English guide](../README_EN.md)

2 Ocak 2027 • 0.5.114.0 • [Gemi mutfağı](Gemi_Mutfagi.md) • [Tanık • Sefer](21_Tanik_Sefer.md) • [01 • Kurtarma](20_Chapter_1_Kurtarma.md) · [Oyuncu paneli](19_Oyuncu_Rehberi.md) · [Değişiklikler](../CHANGELOG.md)

[Gemi donanımı](Gemi_Donanimi.md) · [8 şema ve oda ulaşımı](../structures/nw_deck/README.md)

| Belge | Konu | Güncel durum |
|---|---|---|
| [00_Vizyon.md](00_Vizyon.md) | Projenin amacı ve tasarım ilkeleri | Aktif |
| [01_Oyun_Döngüsü.md](01_Oyun_D%C3%B6ng%C3%BCs%C3%BC.md) | Keşif → analiz → araştırma → üretim → gelişim | Aktif |
| [02_Temel_Mekanikler.md](02_Temel_Mekanikler.md) | Sistemlerin uygulama durumu | Aktif |
| [03_İlerleme_Sistemi.md](03_%C4%B0lerleme_Sistemi.md) | Aşamalar ve açılım kapıları | Tasarım + alpha |
| [04_Hikaye.md](04_Hikaye.md) | Oyuncunun ana hikâyesi | Taslak |
| [05_LORE.md](05_LORE.md) | Evren kuralları | Taslak |
| [06_Gezegenler.md](06_Gezegenler.md) | Dünya ve boyut planı | Tasarım |
| [07_Teknolojiler.md](07_Teknolojiler.md) | Teknoloji katmanları ve mod rolleri | Aktif tasarım |
| [08_Production_Chamber.md](08_Production_Chamber.md) | PMW çoklu bloğu ve külçe dökümü | Chapter 1 |
| [09_Replikatör.md](09_Replikat%C3%B6r.md) | Matter ve bilgi tabanlı üretim | Alpha |
| [10_Genetik.md](10_Genetik.md) | Biyolojik gelişim | Gelecek tasarımı |
| [11_Warp.md](11_Warp.md) | Seyahat, motor ve rota sistemi | Deneysel alpha |
| [12_Gelistirme_Yol_Haritasi.md](12_Gelistirme_Yol_Haritasi.md) | Radar, discovery, Player Ship Interface ve deposit geliştirme sırası | Aktif roadmap |
| [13_Overview_Runtime_Kabul.md](13_Overview_Runtime_Kabul.md) | Overview kanıtı ve test kapsamı | Temel tek oyunculu kabul geçti |
| [14_Ship_Link_Runtime_Kabul.md](14_Ship_Link_Runtime_Kabul.md) | Bağlantı kaybı, geri dönüş ve eski SYNCING sorunu | Temel kabul geçti; genişletilmiş testler açık |
| [15_Player_Navigation_Runtime_Kabul.md](15_Player_Navigation_Runtime_Kabul.md) | Hedef/rota, favoriler, konum kaydı ve terminal | Temel kabul geçti; genişletilmiş testler açık |
| [16_Player_Mining_Runtime_Kabul.md](16_Player_Mining_Runtime_Kabul.md) | Tarama, kaynak sayacı ve onaylı durdurma | Temel kabul geçti; rezerv entegrasyonu ayrı |
| [17_Player_Emergency_Runtime_Kabul.md](17_Player_Emergency_Runtime_Kabul.md) | İç kapıya dönüş ve 30 dakika bekleme | Temel dönüş/yeniden giriş kabulü geçti |
| [18_Ship_Alerts_Runtime_Kabul.md](18_Ship_Alerts_Runtime_Kabul.md) | Uyarı geçmişi ve HUD | FE/çözülme/HUD/kapat-aç temel kabulü geçti |
| [19_Oyuncu_Rehberi.md](19_Oyuncu_Rehberi.md) | Sekmeler ve günlük kullanım | Güncel |
| [01 • Kurtarma](20_Chapter_1_Kurtarma.md) | Yeni dünya, görev ağacı, oda yerleşimi, maliyetler ve final | Chapter 1 |
| [Known Issues.md](Known%20Issues.md) | Bilinen riskler ve doğrulama ihtiyaçları | Aktif |
| [21 • Tanık](21_Tanik_Sefer.md) | Gemide uyanış, süreli saha, beceriler, beş rota ve evren geçişi | Alpha |
| [Yaşam güvertesi](Yasam_Guvertesi_Test.md) | Dört odanın tek tek veya birlikte yerleştirilmesi | Ayrı yaratıcı dünya denemesi |
| [WORKSPACE_SYNC.md](WORKSPACE_SYNC.md) | GitHub ve iki bilgisayar iş akışı | Aktif |

Teknik fork incelemeleri ve geniş regresyon listeleri `mods/` klasöründe tutulur; tarihsel test listesi, aynı testleri her gün yeniden yapma talimatı değildir:

- [Güncel mod listesi](../mods/00_kullan%C4%B1lan%20modlar%20.md)
- [DoctorWhoMod fork JAR analizi](../mods/New_World_DoctorWhoMod_JAR_Analizi.md)
- [Özel JAR alpha test rehberi](../mods/New_World_Room_Controller_Alpha_Test_Rehberi.md)

Kesin mod sürümleri için Markdown tablolarından önce `pack-lock.json` esas alınır.
