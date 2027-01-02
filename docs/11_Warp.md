# Warp ve gemi seyahati

Durum: DoctorWhoMod fork + NewWorldCore üzerinde deneysel alpha

## Sefer ve motor

Seyir arşivi çipi bir kez okur. **N → Sefer** ile hedefe uçunca geminin dış konumu değişir. **Dış kapıdan in** bu konumun yanına çıkarır. Gemiye dönmek gezegen değiştirmez. Köz’den dönüş için **N → Sefer → Köz hazırlığı → Yeryüzü’ne dön** yolunu izle.

İlk Köz rotası açık, motor uygun ve depoda en az 990 WE varsa gemi, motorun soğumasının son 10 saniyesinden itibaren hedef çevresini kısa süreliğine yükleyebilir. Bu hazırlık enerji harcamaz. 1.000 WE dolsa bile motorun soğuması bitene kadar bekle. Uçuşu **N → Sefer** üzerinden onayla. Hazırlık süresi dolduysa ilk iniş sırasında kısa bir bekleme yaşayabilirsin.

| Rota | Gereken sürücü ve enerji |
|---|---|
| Aynı gezegende hareket | Normal motor, menzil ve mesafeye bağlı WE. İlk çipten önce açık. |
| Overworld, Köz, Kırağı, Arşiv ve Yarık arası | Gezegensel veya evrensel sürücü, uçuş başına 1.000 WE |
| Yankı’ya gidiş ve oradan dönüş | Evrensel sürücü, 2.500 WE hazırla |

Yakıt Toplama açıkken bağlı, duran gemide dönüştürücü FE tüketir. İlk 300 WE için FE yeterlidir. Üst kademelerde araştırma konsolunun Girdi yuvasından katalizör yükle. Her bant kendi kredisini tüketir. Faz kristali ilk seferinde Kararlılık araştırmasına ayrılır. Depoyu büyütmek için Warp Capacitor kullan.

| Doluluk aralığı | Bir eşyanın sağladığı üretim hakkı |
|---|---|
| 300–1.000 | Ender incisi • 100 WE |
| 1.000–2.500 | Faz kristali • 250 WE |
| 2.500–5.000 | Termal kristal • 500 WE |
| 5.000–10.000 | Kriyojenik çekirdek • 1.000 WE |
| 10.000 üzeri | Kuantum katalizörü • 2.000 WE |

[Görevler ve rota malzemeleri](21_Tanik_Sefer.md)

## Aktif bileşenler

- Engine Room Controller
- Range Coil, Efficiency Module ve Stabilizer
- Dimensional/Universal Drive bileşenleri
- Warp Room Controller
- Warp Capacitor, Converter, Efficiency Coil ve Catalyst Chamber kademeleri
- Engine Matrix menzil bağlantısı
- Route Calculation Computer ve çok duraklı rota planı

## Enerji ve stabilizasyon

Warp matrisi her 20 oyun adımında bir üretir. Temel çeviricinin sınırı **1 WE/sn**. Güç ve katalizör yeterliyken 300 WE’den 1.000 WE’ye çıkmak 11 dakika 40 saniye, sıfırdan doldurmak 16 dakika 40 saniye sürer. Dönüşe yedi inci veya 700 WE üretim hakkı ve temel verimde 10 milyon FE ayır. Kredi, FE tüketiminin yerini tutmaz.

**Köz hazırlığı** ekranında eksik inci sayısı sıfırken çantandaki incileri hâlâ yüklemen gerekebilir. Alt satır bunu bildirir. Yeterli kredi yüklüyse ve Yakıt Toplama açıksa panel kalan en kısa dolum süresini gösterir. Çevirici 300 WE eşiğinde bir çevrimi tamamlar. FE kısıtı, duraklama veya uçuş süreyi uzatabilir. İniş sonrası motorun yeniden hazır olmasını bekle.

**Köz’de 459 WE, çantada 0 inci ve 541 WE kredi görüyorsan** yeni inci gerekmez. Gemi çalışırken kalan 541 WE, temel çeviriciyle en az 9 dakika 1 saniye sürer. Uzun bir yüzey gezisinde gemi içi yüklü kalmayabilir. Sayaç ilerlemiyorsa gemiye dön, Yakıt Toplama’yı ve FE kaynağını kontrol et.

![Köz dönüşünde kalan süre ve yüklü kredi](gorseller/tanik/koz-donus-116.png)

## Navigasyon bağlantısı

Radar hedefi doğrudan uçuş başlatmaz. Hedef seçilir, Route CPU rota hesaplar, Engine Matrix menzili değerlendirilir ve gerekirse ara duraklar oluşturulur. Gerçek dış gövde varışı bir sonraki hop’a geçişi tetikler.

## Oyuncu panelinde hedef ve rota

`NAVIGATION` sol tarafta seçili hedefi, sağ tarafta mevcut gemi rotasını gösterir. `FAVORITES → SEND TO SHIP` yalnız hedefi değiştirir; eski rota korunur. Yeni rota, Discoveries `ROUTE` veya fiziksel Navigation Terminal `CALCULATE ROUTE` ile hazırlanır. Uçuşun mevcut güvenlik/enerji koşulları ayrıca geçerlidir.

`EST ... WE / NEXT HOP` yalnız yüklenmiş sonraki durağın tahminidir; toplam rota maliyeti veya uçuş izni değildir. Kaydedilmiş manuel konumun Y değeri son rota noktasında korunur. Structure/Geology iniş politikası bu manuel konum kuralından ayrıdır.

## Acil dönüş, gemi seyahati değildir

`EMERGENCY RETURN TO SHIP` oyuncuyu kendi gemisinin içinde, normal portalın getirdiği ana kapı önüne döndürür; gemiyi uçurmaz. Beacon/Navigation hedefi yazımı kaldırılmıştır. Başarılı dönüşten sonra varsayılan 30 gerçek dakika beklenir; çevrimdışı süre sayılır ve çıkış/giriş beklemeyi silmez. Başarısız dönüş yeni süre başlatmaz. Güvenli, yüklü giriş ve sahiplik kontrolleri vardır; normal uzaktan bağlantı menzili acil dönüşe uygulanmaz. [Kapsam ve kabul](17_Player_Emergency_Runtime_Kabul.md).

## DoctorWhoMod fork rolü

Fork; fiziksel starter davranışı, merkezi engine travel kuralları, başlangıç motor bileşenleri, New World ana köprüsü, koridor/oda yapıları ve TARDIS flight/materialization altyapısını sağlar.

## Test kapısı

Gemi, sıçramadan sonra motorun yeniden hazır olacağı zamanı saklar. Yerel, gezegensel ve evrensel seyahatleri ayrı dene. Enerji düşümünü, gereken sürücüyü ve güvenli inişi kontrol et. Sunucu yeniden başladığında bekleme süresinin korunduğunu doğrula. Enerji yetersizse hesaplama ve tarama duraklamalı, ilerleme korunmalı.
