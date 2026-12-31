# Gemi dekoru · Ayaz, Köz ve Yörünge

[Gemi donanımı](Gemi_Donanimi.md) · [WorldEdit rehberi](../structures/nw_kit/README.md) · [Örnek şema](../structures/nw_kit/nw_dekor.schem)

**0.5.97.0** sürümünde üç setin 18 parçasını aynı gemide kullanabilirsin. Yaratıcı envanterde Yapı Blokları sekmesine bak. JEI’de set adını veya parça kodunu ara, örneğin `Ayaz A4`. Hayatta kalmada üretim tarifleri **Güç** araştırmasına bağlı. Bir kazmayla söküp yerini değiştirebilirsin. Şeritler ve lambalar ek enerji harcamaz.

## Üçünü yan yana dene

Yaratıcı bir test kopyasında güneye bak. Önünde 3–9 blok arasında sağa ve sola 14’er blok yer bırak. Örnek 29 × 7 × 7 blok kaplar. Şemadaki zemin, ayaklarının altındaki blokla aynı hizaya gelir. `-a` havayı atlar, dolu bloklar mevcut yapının üzerine yazabilir.

```text
//schem load nw_dekor
//paste -a
```

[![Şemayı oyunda güney yönünde görünce soldan sağa Ayaz, Köz ve Yörünge](gorseller/dekor/galeri.png)](gorseller/dekor/galeri.png)

Fare tekerleğine basarak baktığın parçayı seçebilirsin. Son yapıştırmayı `//undo` ile geri alabilirsin. Başlangıç gemisi ve eski köprüler otomatik değişmez.

## A · Ayaz

Mutfak ve revir için beyaz seramik, grafit basamaklar ve turkuaz hatlar. [Konsept çizimine bak](gorseller/dekor/ayaz.png).

[![Oyun içinde Ayaz merdiveni ve turkuaz aydınlatma](gorseller/dekor/oyun-ayaz.png)](gorseller/dekor/oyun-ayaz.png)

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| A1 | Zırh paneli | Duvar, zemin ve tavan için tam blok | 12 |
| A2 | Eğimli destek | Merdiven yanı veya ters takılabilen tavan desteği | 12 |
| A3 | Işıklı basamak | İki kademeli merdiven | 6 |
| A4 | Şerit LED | Zemin, tavan veya duvar. Duvarda Shift ile dikey yerleştir | 12 |
| A5 | Köşe karosu | Yerdeki A4 hattını 90° döndür | 8 |
| A6 | Çift tavan lambası | Tavanın altına tak. Işığı aşağı bakar | 6 |

## B · Köz

Makine katı için ızgara, kehribar işaretler ve bakır korkuluklar. [İlk çizimdeki Kor seti](gorseller/dekor/kor.png) oyunda Köz adını taşıyor.

[![Oyun içinde Köz servis geçidi](gorseller/dekor/oyun-koz.png)](gorseller/dekor/oyun-koz.png)

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| B1 | Gövde kirişi | Bakır kilitleri sana bakan taşıyıcı | 12 |
| B2 | Izgara platform | Yarım blok. Yan yüzün üst kısmına takarsan üst yarıya oturur | 6 |
| B3 | Servis merdiveni | Dört küçük basamak | 6 |
| B4 | Bakır korkuluk | Yan yana uzayan alçak korkuluk | 8 |
| B5 | Kılavuz karosu | Kesikli turuncu zemin çizgisi | 8 |
| B6 | Işıklı çapraz kiriş | Tavan köşesinde veya korkuluk dibinde çapraz destek | 6 |

## C · Yörünge

Köprü için koyu lacivert paneller, füme cam ve mor çift hat. [Konsept çizimine bak](gorseller/dekor/yorunge.png).

[![Oyun içinde Yörünge kemeri, camı ve okları](gorseller/dekor/oyun-yorunge.png)](gorseller/dekor/oyun-yorunge.png)

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| C1 | Titanyum panel | Lacivert tam blok | 12 |
| C2 | Füme bölme | İnce çerçeveli yarı saydam panel | 8 |
| C3 | Çift şerit LED | Zeminde kaideli, yanda yatay, Shift ile dikey | 8 |
| C4 | Kemer dirseği | Dikey ve yatay C3 çizgilerini birleştirir | 4 |
| C5 | Gizli tavan ışığı | Kademeli tavanın altından beyaz ışık verir | 6 |
| C6 | Yön karosu | Füme cam üstünde çift ok | 8 |

**Yerleştirme ipucu** · A4 ve C3 şeritlerinin uçlarına aynı parçayla tıklayınca yön korunur. A2, A3, B2, B3, B6 ve C4 parçalarını ters takmak için tavana alttan veya bir bloğun yan yüzünün üst yarısına tıkla. Kemerin karşı köşesini yerleştirmek için ters yönden bak.
