# Gemi içi için 15 WorldEdit şeması

New World 0.5.93.0 ve WorldEdit ile yaratıcı bir test kopyasında çalış. Şemalar profilin `config/worldedit/schematics` klasöründe. Mevcut köprüyü, duvarları ve oda ölçülerini sen belirleyebilirsin.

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

Kendi geminde kasaya boş elle sağ tıklayıp durumunu incele. Ana makineler yerinde ve yüklüyken bütün istasyonlar aynı [fiziksel yuvaları](../../docs/Gemi_Donanimi.md#fiziksel-yuvalar) kullanır. Elindeki parçayla boş yuvaya sağ tıklarsan parça ana makineye kalıcı olarak işlenir. İstasyonun yerleşimini `//undo` ile geri almak bu işlemi geri almaz. Şemalarda gemi kimliği, enerji veya takılı parça saklanmaz. Gemi dışında yerleşim önizlemesi yapabilirsin.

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

## Test gemisinden görüntüler

![Warp, motor ve FE istasyonları](../../docs/gorseller/donanim/kit-matris.png)

![Hidroponik fidanlık ve mutfak](../../docs/gorseller/donanim/kit-mutfak.png)

![Revir ve arındırma kemeri](../../docs/gorseller/donanim/kit-revir.png)

![Seyir arşivi, donanım tezgâhı ve numune tarayıcı](../../docs/gorseller/donanim/kit-lab.png)

[Yaşam desteği ve köprü işlemleri](../nw_deck/README.md) · [Laboratuvar kullanımı](../nw_lab/README.md) · [Matris yükseltmeleri ve monitör](../../docs/Gemi_Donanimi.md)
