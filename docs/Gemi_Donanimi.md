# Gemi donanımı · Donanım Güvertesi

[15 WorldEdit şeması ve kurulum](../structures/nw_kit/README.md) · [Oyun içi galeri](Galeri.md) · [Yaşam güvertesi](Yasam_Guvertesi_Test.md)

## Elle yerleşim · .92

[Ölçüler, komutlar ve dört oyun içi görüntü](../structures/nw_kit/README.md) ile yeni köprüyü bir test kopyasında kurabilirsin. Üçlü dizilimi tek seferde yerleştirmek için güneye bakıp önce `//schem load nw_mx_set`, sonra `//paste -a` kullan.

![Önden görülen Warp, motor ve FE matris istasyonları](gorseller/donanim/kit-matris.png)

Bu istasyonlar aşağıdaki makinelere erişir. Denetleyicileri, kasaları ve kabloları koru. Mutfak ile fidanlık için `nw_food`, revir ile arındırma için `nw_care`, iki tezgâh ve arşiv için `nw_lab` kullan. Arındırma dört ızgarayı zeminle aynı hizaya yerleştirir.

## Köprünün alt katı · .91

Yeni gemide köprü asansörüne bin ve iki kez eğilerek Y=110'a in. Asansörün merkezi X=0, Z=−20. Güneyde turkuaz güç hücreleri, batıda bakır motor, doğuda mor Warp halkası var. Gemi turunda güç, motor ve Warp sırasını izle. İlgili makineye yaklaşabilir veya kasasına sağ tıklayabilirsin.

| Makine | En × derinlik × yükseklik | Güvertedeki sınır (X / Z) | Geliştirmeler |
|---|---|---|---|
| Güç | 5 × 5 × 5 | −2…2 / −15…−11 | Depolama, giriş ve çıkış, dağıtıcı, acil rezerv. Her birinden altı tane. |
| Motor | 7 × 5 × 5 | −9…−5 / −22…−16 | Beşer menzil, verim ve dengeleyici yuvası. Birer gezegensel ve evrensel sürücü. |
| Warp | 5 × 5 × 5 | 12…16 / −22…−18 | Kondansatör, dönüştürücü, verim bobini ve katalizör. Her birinden altı tane. |

Üç odanın tabanı toplam 265 bloktu. Makineler 85 blok kaplıyor. Aradaki **180 blok** geçiş yolları dahil brüt kazanç. WorldEdit ile plan yaparken Y=110…114 arasındaki kasaları, asansörü, kabloları ve reaktör bağlantılarını koru. Makine bağlantıları bu konumlara sabit. Eski dünyalarda odalar ve eski paneller çalışmaya devam eder. Yeni düzeni görmek için yeni bir gemiyle başla.

### Paneli kullan

Gemi inmişken kasaya sağ tıkla. İstediğin parçayı ana eline al. Elin boşsa panel envanterindeki kullanabildiğin en yüksek kademeyi seçer.

- **Tak** bir sonraki boş yuvayı doldurur. **Yükselt** en düşük kademeli parçayı değiştirir ve eskisini geri verir. **Sök** son takılan parçayı çıkarır. Başlangıç için gereken parçaları yükseltebilirsin.
- Bir depoyu söktüğünde kalan kapasite mevcut enerjiyi karşılamıyorsa önce enerji harca. Değişimde eski parçaya envanterde yer bırak.
- Temel modüller için Güç araştırmasını tamamla. FE ve Warp modüllerinde MK3 için ME, MK5 için Köz ve MK7 için Kırağı örneği de gerekir. Gezegensel sürücü için Gezegensel itki, evrensel sürücü için Yarık örneğini tamamla.

### Köprü monitörü

**ENGINE DISPLAY LINK MISSING** yazısı, köprü bilgisayarının motor verisini alamadığını gösterir. .91.1 kurulduktan sonra aynı dünyaya gir ve gemide yaklaşık 10 saniye bekle. Monitörde gemi kimliğinin yanında **ÇEVRİMİÇİ** veya **ONLINE** görünmeli. FE, Warp ve motor değerleri yenilenir. Takılı parçaların korunur.

WorldEdit ile güverteyi düzenlerken motor kontrolcüsünü (−5, 112, −20), veri bağlantısını sağlayan `newworldmatrix:engine_room_display` bloğunu (−10, 113, −14) ve ona kuzeye doğru bakan kablolu modemi (−10, 113, −13) koru. .91.0 onarımı yalnızca eksik bağlantı bloğunu orijinal kablo hattında geri koyar. Yerine başka bir blok koyduysan üzerine yazmaz. Gemiyi yeniden kurmana gerek yok.

[![Onarılan .91 test gemisinin köprü ekranı](gorseller/donanim/matris-telemetri.png)](gorseller/donanim/matris-telemetri.png)

### Oyun içi görüntüler

| Güç hücreleri | Motor |
|---|---|
| [![Güç matrisi](gorseller/donanim/matris-fe.png)](gorseller/donanim/matris-fe.png) | [![Motor ve sürücüler](gorseller/donanim/matris-motor.png)](gorseller/donanim/matris-motor.png) |
| **Warp halkası** | **Yükseltme paneli** |
| [![Warp matrisi](gorseller/donanim/matris-warp.png)](gorseller/donanim/matris-warp.png) | [![Parça seçimi](gorseller/donanim/matris-panel.png)](gorseller/donanim/matris-panel.png) |

Bu dört kare NeoForge testlerinden. [İlk taslakta](gorseller/donanim/matris-taslak.png) farklı doluluk seviyelerini karşılaştırabilirsin. Yeni gemi temel parçalarla başlar.

## Diğer istasyonlar · .90

[İki laboratuvar ve altı güverte şeması](../structures/nw_deck/README.md) aynı ölçülerde. Eski dünyada bu makineleri yeniden kurman gerekmez. Tanık ile ulaşımı yine oda geri alma bloğundan açabilirsin.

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
