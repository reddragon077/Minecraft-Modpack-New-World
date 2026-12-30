# Gemi donanımı · Donanım Güvertesi

[WorldEdit şemaları ve kurulum](../structures/nw_deck/README.md) · [Oyun içi galeri](Galeri.md) · [Yaşam güvertesi](Yasam_Guvertesi_Test.md)

## Oyun içinden · .90

[İki laboratuvar ve altı güverte şeması](../structures/nw_deck/README.md) aynı ölçülerde. Eski dünyada bu makineleri yeniden kurman gerekmez. Tanık ile ulaşımı yine oda geri alma bloğundan açabilirsin.

**FE, Warp ve motor orijinal odalarında kalıyor.** .89 test dünyasının kuzeyinde üç küçük örnek görürsen bunlar önceki denemeden kalma. Yeni paket bu odaları kurmaz. Eski enerji, yükseltme ve menzil kuralları geçerli.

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
| [Hidroponik fidanlık](gorseller/donanim/02-fidanlik.png) | 2 × 2 × 3 | Dört tepsinin üstünde ortak aydınlatma. Servis deposunu duvara al. Toplu üretim gezegen istasyonlarında kalır. |
| [Arındırma](gorseller/donanim/03-arindirma.png) | 4 × 1 × 3 | İki ızgarayı zeminle aynı hizada göm. Yanlara temiz su ve atık filtresi için birer blok daha ayır. Acil dönüş yolu hep açık kalır. |
| [Revir](gorseller/donanim/04-revir.png) | 3 × 3 × 3 | Kısa muayene masası, tavandan katlanan kol ve zırh üzerinde bölgesel işaret. Uyumaya gerek yok. |
| [Numune tarayıcı](gorseller/donanim/05-numune.png) | 3 × 2 × 2 | Önde çekmece, tarama başlığı ve ekran. Mevcut araştırmaları ve FE kurallarını kullanır. Oyundaki ilk model sabit. |
| [Donanım tezgâhı](gorseller/donanim/06-donanim.png) | 3 × 2 × 2 | Aleti ve kartı tak. Güç, ME ve sentez olmak üzere üç yükseltme var. Oyundaki ilk model sabit. |
| [Seyir arşivi](gorseller/donanim/07-arsiv.png) | 4 × 1 × 3 | Harita tablası, üstünde rota izdüşümü, yanda kayıt rafı. Seyir çipini ve araştırma numunesini farklı simgelerle göster. |
| [Köprü](gorseller/donanim/12-kopru.png) | 5 × 1 × 2 | Radar, seyir ve kazı ekranlarını tek bankoda birleştir. El frenini diğer kontrollerden fiziksel olarak ayır. |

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
