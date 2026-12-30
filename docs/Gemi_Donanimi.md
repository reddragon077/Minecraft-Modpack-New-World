# Gemi donanımı · Tasarım şablonu

[WorldEdit şemaları ve kurulum](../structures/nw_lab/README.md) · [Oyun içi galeri](Galeri.md) · [Yaşam güvertesi](Yasam_Guvertesi_Test.md)

## Oyunda çalışan ilk iki makine

[![Deneme alanında tezgâh ve tarayıcı](gorseller/donanim/oyun-makineler.png)](gorseller/donanim/oyun-makineler.png)

**.88 test görüntüsü.** Solda mor kollu [donanım tezgâhı](gorseller/donanim/oyun-tezgah.png), sağda turkuaz hazneli [numune tarayıcı](gorseller/donanim/oyun-tarayici.png) var. Bu sürümde model sabit, işlem durumu panelden okunuyor. Çekmece, başlık, ekran ve gövde blokları NewWorldCore'a ait. Mevcut KubeJS araştırma konsolu her makinenin temelini oluşturuyor.

## Ortak tasarım

Grafit taşıyıcıların üstünde açık renk seramik kapaklar kullan. Sarı mandallar servis noktalarını, turkuaz ışıklar çalışan sistemi işaretlesin. Cihazı gövdesinden de tanıyabilmeliyiz. Tarayıcıda bir numune haznesi, tezgâhta bir kol, arındırmada suyun aktığı iki ızgara var. Gereksiz boru ve düğmeleri azalt. Geçiş alanına makine, duvara erişilemeyen panel koyma.

**Oda ve gemi yerleşimini oyuncu WorldEdit ile yapacak.** Ölçüler genişlik × derinlik × yükseklik. Laboratuvar makineleri dışındaki biçim ve ölçüler yer ayırmak için öneri. Mevcut matris ve köprü düzenlerini bu çizimlere bakarak sökme.

| Çizim | Blok ölçüsü | Yerleşim notu |
|---|---|---|
| [Mutfak](gorseller/donanim/01-mutfak.png) | 5 × 1 × 2 | Erzak, evye, hazırlık yüzeyi, ocak ve sefer kutusu. Öndeki sırayı boş bırak. |
| [Hidroponik fidanlık](gorseller/donanim/02-fidanlik.png) | 2 × 2 × 3 | Dört tepsinin üstünde ortak aydınlatma. Servis deposunu duvara al. Toplu üretim gezegen istasyonlarında kalır. |
| [Arındırma](gorseller/donanim/03-arindirma.png) | 4 × 1 × 3 | İki ızgarayı zeminle aynı hizada göm. Yanlara temiz su ve atık filtresi için birer blok daha ayır. Acil dönüş yolu hep açık kalır. |
| [Revir](gorseller/donanim/04-revir.png) | 3 × 3 × 3 | Kısa muayene masası, tavandan katlanan kol ve zırh üzerinde bölgesel işaret. Uyumaya gerek yok. |
| [Numune tarayıcı](gorseller/donanim/05-numune.png) | 3 × 2 × 2 | Önde çekmece, tarama başlığı ve ekran. Mevcut araştırmaları ve FE kurallarını kullanır. Oyundaki ilk model sabit. |
| [Donanım tezgâhı](gorseller/donanim/06-donanim.png) | 3 × 2 × 2 | Aleti ve kartı tak. Güç, ME ve sentez olmak üzere üç yükseltme var. Oyundaki ilk model sabit. |
| [Seyir arşivi](gorseller/donanim/07-arsiv.png) | 4 × 1 × 3 | Harita tablası, üstünde rota izdüşümü, yanda kayıt rafı. Seyir çipini ve araştırma numunesini farklı simgelerle göster. |
| [FE matrisi](gorseller/donanim/08-fe.png) | 3 × 3 hücre yüzü | Acil kapasitörü kırmızı mandallarla ayır. Sarı pencere normal depoyu gösterir. Mevcut matrisin sınırlarını değiştirme. |
| [Warp matrisi](gorseller/donanim/09-we.png) | 5 × 2 × 4 | İki depo arasında alan halkası. Alt çekmece katalizöre ayrılır. Önünü kapatma. |
| [Sıçrama motoru](gorseller/donanim/10-motor.png) | 7 × 3 × 4 | Mor bobinleri tek mil boyunca sırala. Sürücü kartuşuna ve kontrolcüye erişim bırak. |
| [Gemi içi geçit](gorseller/donanim/11-gecit.png) | 2 × 2 × 3 | Döşemeye gömülü plaka ve duvar paneli. Geçiş için mesafeye bağlı FE ve WE, araştırmayla indirim planlanıyor. |
| [Köprü](gorseller/donanim/12-kopru.png) | 5 × 1 × 2 | Radar, seyir ve kazı ekranlarını tek bankoda birleştir. El frenini diğer kontrollerden fiziksel olarak ayır. |

## Konsept çizimleri

Aşağıdaki 12 çizim görsel hedefi gösteriyor. Diğer on tasarımın yeni donanım modelleri henüz uygulanmadı. Görselleri büyütmek için üzerlerine tıkla. Yerel kopyada [Galeri.html](gorseller/donanim/Galeri.html) dosyasını tarayıcıda açıp sağ ve sol oklarla gezebilirsin. 05 ve 06'da **Çalışan panel** seçeneği gerçek oyuna geçer.

| 01 · Mutfak | 02 · Hidroponik fidanlık |
|---|---|
| [![Mutfak konsepti](gorseller/donanim/01-mutfak.png)](gorseller/donanim/01-mutfak.png) | [![Hidroponik fidanlık konsepti](gorseller/donanim/02-fidanlik.png)](gorseller/donanim/02-fidanlik.png) |

| 03 · Arındırma | 04 · Revir |
|---|---|
| [![Arındırma konsepti](gorseller/donanim/03-arindirma.png)](gorseller/donanim/03-arindirma.png) | [![Revir konsepti](gorseller/donanim/04-revir.png)](gorseller/donanim/04-revir.png) |

| 05 · Numune tarayıcı | 06 · Donanım tezgâhı |
|---|---|
| [![Numune tarayıcı konsepti](gorseller/donanim/05-numune.png)](gorseller/donanim/05-numune.png) | [![Donanım tezgâhı konsepti](gorseller/donanim/06-donanim.png)](gorseller/donanim/06-donanim.png) |

| 07 · Seyir arşivi | 08 · FE matrisi |
|---|---|
| [![Seyir arşivi konsepti](gorseller/donanim/07-arsiv.png)](gorseller/donanim/07-arsiv.png) | [![FE matrisi konsepti](gorseller/donanim/08-fe.png)](gorseller/donanim/08-fe.png) |

| 09 · Warp matrisi | 10 · Sıçrama motoru |
|---|---|
| [![Warp matrisi konsepti](gorseller/donanim/09-we.png)](gorseller/donanim/09-we.png) | [![Sıçrama motoru konsepti](gorseller/donanim/10-motor.png)](gorseller/donanim/10-motor.png) |

| 11 · Gemi içi geçit | 12 · Köprü |
|---|---|
| [![Gemi içi geçit konsepti](gorseller/donanim/11-gecit.png)](gorseller/donanim/11-gecit.png) | [![Köprü konsepti](gorseller/donanim/12-kopru.png)](gorseller/donanim/12-kopru.png) |

[Görsel üretim komutları](gorseller/donanim/Gorsel-Komutlari.md) · Yerleşik ImageGen ile hazırlanan konseptler mod paketinden ayrı tutulur. Üç oyun görüntüsü Türkçe test istemcisinden alındı.
