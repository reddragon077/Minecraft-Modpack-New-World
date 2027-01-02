# New World teknik özeti

[Oyuncu tanıtımı](../README.md) · [Kurulum](Kurulum.md) · [Belge haritası](README.md) · [Geliştirme sırası](12_Gelistirme_Yol_Haritasi.md)

## Keşif ve gemi sistemleri 0.5.116.0

**Dönüş enerjisi.** [Köz hazırlığı](11_Warp.md#enerji-ve-stabilizasyon) geminin mevcut WE değerini, harcanmamış inci kredisini ve çantadaki incileri ayrı gösterir. Tahmin, çeviricinin saniyelik üst sınırını kullanır. 300 WE öncesi ve sonrası için gereken çevrimler ayrı ayrı yukarı yuvarlanır. Uçuş, motor beklemesi ve gemi içinin yüklenmediği süre bu hesaba girmez.

**Dış kapı.** Sefer çıkışı geminin bulunduğu yükseklikten başlar. Her katta gemi hariç 7 × 7 alanda 48 konum kontrol edilir. Sıra kapı seviyesi, bir üst, bir alttır. Geçerli zemin bulunamazsa oyuncu gemide kalır. İlk gemi kurulumu ve gezegen değişimi kendi iniş alanı aramasını korur. [Aynı kapıda iki sürüm](../.codex/conversations/2027-01-02_desktop_doorway.md).

[İstasyon 11](21_Tanik_Sefer.md#on-bir-saniye-önce) ölçüm ve kurulumda yalnızca yüklü alanlara bakar. Yeryüzü kaydındaki `newworld_station11` ilk referans noktasını, üç panelin konumunu ve çekmeceleri saklar. Bulgular ve araştırmalar kişiye aittir. Saha arayüzünü kapattığında yalnızca devam eden kaynatma veya havalandırma ölçümü sıfırlanır.

[Sefer](21_Tanik_Sefer.md) kapasitesi 15, 20, 25 ve 30 dakika. Tam dolum 60 saniye, Hızlı dolum ile 30 saniye.

[Aynı oturumda boyut değiştirme](18_Ship_Alerts_Runtime_Kabul.md) önceki uyarıları yeniden oynatmaz. Keşif defteri, oyun zamanı tutan eski kayıtları ve gerçek zamanla kaydedilen saha taramalarını destekler. Sunucu ikinci grupta son görülmeden beri geçen saniyeleri yollar. Dünya kayıt biçimi değişmedi.

Minecraft Java 1.21.1 ve NeoForge 21.1.268 üzerinde çalışan alpha sürümü. [Sürüm kilidinde](../pack-lock.json) CurseForge üzerinden gelen 311 modun 310'u etkin. Beş kaynak paketi ve dört shader paketiyle toplam 320 CurseForge kaydı var. NewWorldCore ve DoctorWhoMod ile 312 etkin JAR kullanılıyor.

| Bileşen | Paketteki rolü |
|---|---|
| NewWorldCore `0.5.116.0-alpha-roundtrip` | Tanık, görev ilerlemesi, araştırma, keşifler, gemi ağı ve istasyonlar |
| DoctorWhoMod `1.0.16-NewWorld-EngineTravel-v5.8.22-Bridge` | Gemi içi, dış kapı, hareket, motor ve gezegen yolculuğu |
| FTB Quests ve JEI | 37 sayfa, 261 görev. 169 eşya ve 92 eylem hedefi. Ek 53 tarif bağlantısı isteğe bağlıdır. |
| KubeJS ve AStages | Tarifler, malzeme dönüşümleri ve araştırmaya bağlı açılımlar |
| JEI ve EMI | Ana tarif görüntüleyici JEI. EMI eklentileri kurulu, Reliable EMI kapalı. |

[Gemi atölyesi](../structures/nw_lab/README.md) iki farklı paneli tek bir 3 × 2 × 2 düzende destekler. Parçalar yeni bir sürekli dünya taraması başlatmaz. Sunucu, etkileşimde ve açık menünün geçerlilik kontrolünde yerel blokları doğrular. CelesTech'in beş görevi isteğe bağlıdır. Mod hâlâ kurulu ve yan görevlerde kullanılıyor.

## Sistemlerin durumu

- [Gemi mutfağı](Gemi_Mutfagi.md) 132 kayıtlı tarifi ve gemiye özgü 11 işlemi sunar. Dört etkin tepsinin ekimleri gemi boyutunda saklanır. Fidanlık yalnızca planlanmış blok güncellemelerinde büyür.

- **Keşif ve seyir.** Yapılar ve cevher yatakları ortak keşif geçmişinde tutulur. Favoriler ve kayıtlı konumlar hedefe dönüştürülebilir. Hedef gönderme, rotayı hesaplama ve uçuş ayrı adımlardır. [Seyir testleri](15_Player_Navigation_Runtime_Kabul.md)
- **Madencilik.** El freni, kalkan, iki aşamalı tarama, çıkarma ve depolama gemi panelinden takip edilir. Ölçümü eksik kalan eski yataklarda tahmini rezerv gösterilir. [Madencilik testleri](16_Player_Mining_Runtime_Kabul.md)
- **Gemi ağı.** Enerji, eşya, sıvı ve gaz modülleri odaları bağlar. Panelde enerji, kalkış durumu ve uyarı geçmişi görünür. [Gemi bağlantısı](14_Ship_Link_Runtime_Kabul.md) · [Uyarılar](18_Ship_Alerts_Runtime_Kabul.md)
- **Geri dönüş.** Sefer menüsünün normal dönüşü ile [acil kurtarma](17_Player_Emergency_Runtime_Kabul.md) ayrı çalışır. Başarılı acil kurtarmanın 30 dakikalık bekleme süresi vardır.
- **Üretim.** [Productive Metalworks](08_Production_Chamber.md) için gemide büyütülebilir bir dökümhane kurulur. Replikasyon ham kaynaklarla sınırlıdır. Köz sonrası [Void Miner](20_Chapter_1_Kurtarma.md#void-miner) bu sisteme sekiz çeşit öz sağlar.

Tek oyunculu testlerin kapsamı [bilinen sorunlar](Known%20Issues.md) ve [değişiklik günlüğünde](../CHANGELOG.md) açıklanıyor. Genetik gelişim tasarım aşamasında. Oynanabilir sürümdeki beceriler için [mürettebat rehberine](21_Tanik_Sefer.md#mürettebat-becerileri) bak.

## Kaynaklar

| Dizin | İçerik |
|---|---|
| [config](../config) ve [defaultconfigs](../defaultconfigs) | Ortak ayarlar ve yeni dünya varsayılanları |
| [kubejs](../kubejs) | Betikler, tarifler, ilerlemeler ve beceri sayfaları |
| [mods](../mods) | İki özel mod, mod listesi ve teknik incelemeler |
| [src-patches](../src-patches) | Özel mod yamaları |
| [tools](../tools) | Paketleme, görev üretimi ve doğrulama araçları |

[AE2 karşılaştırması](maintenance/2026-12-28-echo.md) · [Önceki bakım kaydı](maintenance/2026-11-30-mod-updates.md) · [Güncel manifest](../manifest.json)
