# Gemi içi için 29 WorldEdit şeması

New World 0.5.100.0 ve WorldEdit ile yaratıcı bir test kopyasında çalış. Şemalar profilin `config/worldedit/schematics` klasöründe. Mevcut köprüyü, duvarları ve oda ölçülerini sen belirleyebilirsin.

## İkinci dekor galerisi

[36 yeni parça ve yerleştirme rehberi](../../docs/Kopru_Dekor.md) · [nw_dekor2.schem](nw_dekor2.schem)

Yaratıcı modda boş bir test alanında **güneye** bak. Galeri 35 blok genişliğinde, 10 blok derinliğinde ve zeminle birlikte 8 blok yüksekliğinde. Ayaklarının bir blok altından başlar, iki yana 17’şer blok uzanır. İlk sıra üç, son sıra on iki blok ileride. `-a` havayı atlar. Şemadaki dolu bloklar zemini ve mevcut yapıları değiştirebilir.

```text
//schem load nw_dekor2
//paste -a
```

Soldan sağa **Ayaz yaşam alanı, Yörünge köprüsü, Köz makine katı**. Ortadaki fare tuşu baktığın parçayı seçer. Boş elle sağ tık, seçenekli parçaların görünümünü değiştirir. [F1 bankosunda](../../docs/Gemi_Donanimi.md#köprü-konsolu) sağ tık kumandayı açar. Şekil için ana el boşken Shift + sağ tıkla. Orijinal TARDIS konsolunu gemide ve yüklü tut. Denemeden sonra son yapıştırmayı `//undo` ile geri alabilirsin.

## Üç dekor seti

[18 parça ve oyun içi görüntüler](../../docs/Kopru_Dekor.md) · [nw_dekor.schem](nw_dekor.schem)

Yaratıcı test kopyasında boş ve düz bir alanda **güneye** bak. Ayak hizanın bir blok altından başlayan 29 genişlik × 7 derinlik × 7 yükseklikteki alanı boş bırak. İlk sıra üç blok ileride, son sıra dokuz blok ileride. İki yana 14’er blok uzanır. Dolu bloklar zemini de değiştirebilir.

```text
//schem load nw_dekor
//paste -a
```

Soldan sağa **Ayaz, Köz, Yörünge**. Ortadaki fare tuşuyla bir parçayı seç. İstersen `//undo` ile yerleştirmeyi geri al. Örnek, hiçbir makine veya gemi bağlantısı gerektirmez.

## Köprü ekranları

[Oyun içi örnekler ve ekran kullanımı](../../docs/Gemi_Donanimi.md#köprü-ekranları)

Gemi içinde yaratıcı bir kopyada güneye bak. Önünde 4 blok, her iki yanında 10 blok ve ayaklarından itibaren 8 blok yüksekliğinde boşluk bırak. İki komutu sırayla kullan.

```text
//schem load nw_bridge_demo
//paste -a
```

**Önce boş alanda dene.** `-a` şemadaki havayı atlar. Şemadaki dolu bloklar mevcut makinelerin üzerine yazabilir. Son yapıştırmayı geri almak için `//undo` kullan.

| Şema | Genişlik × derinlik × yükseklik | Kullanım |
|---|---|---|
| `nw_bridge_demo` | 21×3×8 | Üç ekran, ışıklı çerçeve, güverte merdiveni ve eğimli destekler |
| `nw_walls` | 19×1×6 | Solda kazı, ortada gemi durumu, sağda seyir |
| `nw_wall_ship` | 7×1×6 | Gemi durumu |
| `nw_wall_nav` | 5×1×4 | Navigasyon |
| `nw_wall_mine` | 5×1×4 | Madencilik |
| `nw_lights` | 7×1×1 | Yatay şerit ışık |

İlk sıra iki blok ileride başlar. Şerit ışığı uzatmak için yan yüzüne yenisini ekle. Eğimin ince kenarı sana bakar. Tavana alttan yerleştirerek ters çevir. Ekran camlarını değiştirirken alttaki orta paneli yerinde bırak. Geminin dışında canlı bağlantı kurulmaz.

## İlk yerleşim

1. F3 ile güneye (South, +Z) dön. Düz zeminde, istediğin ön yüzün ortasından iki blok geride dur. Üçlü matris için sağında ve solunda dokuzar blok, önünde altı blok, yukarıda toplam beş blok yer ayır.
2. İki komutu **ayrı ayrı** çalıştır.

```text
//schem load nw_mx_set
//paste -a
```

3. Yönü değiştirmek için yükledikten sonra, yapıştırmadan önce `//rotate 90` kullan. Ön yüz doğuya döner, düzen batı tarafına yerleşir. Varsayılan yöne dönmek için şemayı yeniden yükle.
4. Beğenmezsen hemen `//undo` kullan. **`-a` yalnız şemadaki havayı atlar. Dolu parçalar duvarı, makineleri ve kabloları değiştirebilir.** Önce boş bir alanda dene.

## Tek hamlede kurulan düzenler

Ölçüler **genişlik × derinlik × yükseklik**. Bu yedi şema kuzeye bakar. İlk sırayla senin aranda bir blok boşluk kalır. Çift genişlikte sol tarafta bir blok daha fazla yer bırak. Matrislerin arasındaki servis boşluğunu ve fidanlığın lamba altını açık tut.

| Şema | Ölçü | Karşıdan görünüm |
|---|---|---|
| `nw_mx_set` | 19×5×5 | Soldan sağa Warp, motor, FE. Aralarında birer blok boşluk. |
| `nw_mx_warp` | 5×5×5 | Mor Warp halkası |
| `nw_mx_motor` | 7×5×5 | Bakır bobinli motor |
| `nw_mx_fe` | 5×5×5 | Turkuaz güç hücreleri |
| `nw_food` | 8×2×3 | Hidroponik fidanlık ve mutfak |
| `nw_care` | 8×3×4 | Revir ve arındırma. Dört ızgara zemin bloklarının yerine geçer, üstünde üç blok gerekir. |
| `nw_lab` | 10×2×3 | Seyir arşivi, donanım tezgâhı ve numune tarayıcı |

## Matrisleri kullanırken

Kendi geminde kasaya sağ tıkla. Ana makineler yerinde ve yüklüyken tüm istasyonlar aynı [tablet yuvalarını](../../docs/Gemi_Donanimi.md#tablet) kullanır. Yükseltmeler sekmesinde boş yuva seçip **Kalıcı işle** düğmesine bas. İstasyonu `//undo` ile kaldırmak parçayı iade etmez. Şemalar gemi kimliği, enerji veya takılı parça içermez. Gemi dışında yerleşimi önizleyebilirsin.

**Alt güvertedeki üç asıl makineyi, kontrolcüleri, motor veri bloğunu ve kablolamayı koru.** Şemayı yapıştırmak bunları taşımaz. Köprü monitörü için özellikle `-10 113 -14` konumundaki veri bloğunu ve `-10 113 -13` konumundaki modemi yerinde bırak. Şemaları tam boy yapıştır, kasayı kırparak kopyalama.

## Sekiz bağımsız parça

Bu şemalarda **ön sıranın üzerinde** dur, yapıştırdıktan sonra bir adım geriye çık. Aşağıdaki konumlar güneye bakarken soldan sayılır. Arındırmada normal zemin kotunda dur.

| Şema | Ölçü | Ayak hizasındaki başlangıç |
|---|---|---|
| `nw_galley` | 5×1×2 | Mutfak, ortadaki blok |
| `nw_nursery` | 2×2×3 | Fidanlık, sağ ön tepsi |
| `nw_infirmary` | 3×3×3 | Revir, koltuğun bir blok önü |
| `nw_wash` | 4×1×4 | Arındırma, soldan üçüncü ızgaranın üzeri. Zeminde dört blok değişir. |
| `nw_sample_scanner` | 3×2×2 | Tarayıcı, alt orta konsol |
| `nw_refit_arm` | 3×2×2 | Tezgâh, alt orta konsol |
| `nw_archive` | 4×1×3 | Seyir arşivi, soldan ikinci blok |
| `nw_bridge` | 5×1×2 | Köprü kumandaları, ortadaki navigasyon terminali |

## Beş yeni makine

Boş bir test güvertesinde güneye bak. `//schem load nw_systems` ve ardından `//paste -a` ile beşini aralarında birer blok bırakarak yerleştir. Toplam 19 × 3 × 3 blok yer gerekir. Ön sıra iki blok öteden başlar. Her makineyi tek başına da yükleyebilirsin.

| Şema | Boyut | İşlev |
|---|---|---|
| `nw_arc` | 3×3×3 | Ana FE matrisine yakıtsız üretim |
| `nw_shield` | 3×3×3 | Dış koruma ve menzil seçimi |
| `nw_gravity` | 3×3×3 | Gemi ve kalkan alanı için çekim profili |
| `nw_radar` | 3×3×3 | Yapı ve jeoloji terminali |
| `nw_mining` | 3×3×3 | Kazı düğmesi ve kaynak terminali |

Kendi geminde ark, kalkan ve yer çekimi kasalarını **Gemiye bağla** ile devral. Aynı türde yalnızca son bağlanan makine çalışır. Yer değiştirme sırasında kalkan ve çekimi tekrar aç. Radar ve madencilik eski istasyonlarla aynı veriyi kullanır. Köprüdeki kazı modülünü, toplama tamponunu, aktarım hatlarını ve bellekleri koru. Ayrıntılar [donanım rehberinde](../../docs/Gemi_Donanimi.md#sistemler).

![Test gemisine WorldEdit ile yerleştirilen beş makine](../../docs/gorseller/donanim/sistemler-94.png)

## Test gemisinden görüntüler

![Warp, motor ve FE istasyonları](../../docs/gorseller/donanim/kit-matris.png)

![Hidroponik fidanlık ve mutfak](../../docs/gorseller/donanim/kit-mutfak.png)

![Revir ve arındırma kemeri](../../docs/gorseller/donanim/kit-revir.png)

![Seyir arşivi, donanım tezgâhı ve numune tarayıcı](../../docs/gorseller/donanim/kit-lab.png)

[Yaşam desteği ve köprü işlemleri](../nw_deck/README.md) · [Laboratuvar kullanımı](../nw_lab/README.md) · [Matris yükseltmeleri ve monitör](../../docs/Gemi_Donanimi.md)
