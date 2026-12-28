# Warp ve gemi seyahati

Durum: DoctorWhoMod fork + NewWorldCore üzerinde deneysel alpha

## Sefer ve motor

Seyir arşivi çipi bir kez okur. **N → Sefer** ile hedefe uçunca geminin dış konumu değişir. **Dış kapıdan in** bu konumun yanına çıkarır. Gemiye dönmek gezegen değiştirmez. Dönüş uçuşunu gemide **Overworld’e uç** ile başlat.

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

Warp üretimi saniyelik döngüyle ele alınır; temel Converter 1 WE/sn üretir. Başarılı seyahat sonrası stabilizasyon/cooldown gemi verisinde kalıcı tutulur. Düşük enerji hesap veya taramayı ilerleme kaybetmeden duraklatmalıdır.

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

Yerel, gezegensel ve evrensel seyahat ayrı ayrı; enerji düşümü, sürücü gereksinimi, cooldown kalıcılığı, güvenli iniş ve sunucu yeniden başlatma senaryolarıyla doğrulanmalıdır.
