# Gemi dekoru · 54 parça

[Gemi donanımı](Gemi_Donanimi.md) · [WorldEdit rehberi](../structures/nw_kit/README.md) · [Yeni galeri](../structures/nw_kit/nw_dekor2.schem) · [İlk üç set](#ilk-üç-set)

## Birleşen yüzeyler

**0.5.99.0** sürümünde aynı panelleri yan yana veya üst üste koy. Çerçeve dış kenara taşınır. Ortadan bir blok aldığında, yeni boşluğun çevresinde de bir kenar oluşur. Kendi gemindeki panelleri söküp yeniden yerleştirmen gerekmez.

| Parça | Nasıl birleşir? |
|---|---|
| Ayaz A1, Köz B1, Yörünge C1 | Aynı bloğun duvar, zemin ve tavan yüzleri birleşir. Renk değiştiğinde kenar geri gelir. |
| Yörünge C2 | Aynı düzlemdeki füme camların arasındaki metal dikmeler kalkar. İki taraftan da kurabilirsin. |
| Gövde D2 | Aynı kaplamayı bitişik bloklarda aynı duvara, zemine veya tavana yerleştir. |
| Gövde D3 | Aynı kaplamadaki alt yarımlar kendi aralarında, üst yarımlar da kendi aralarında birleşir. |
| Eski gemi gövdesi ve matrisler | Aynı kimlikteki paneller, ızgaralar, camlar ve matris duvarları yan yana birleşir. |

Ana panellerin çözünürlüğü 256 × 256. [İç köşe örneğinde](gorseller/dekor/kose.png) kenarın eksik bloğu nasıl izlediğini görebilirsin.

Ek kaynak paketi gerekmez. Çekmece, basamak, dolap kapağı ve yön levhası gibi parçalar kendi çizgilerini korur.

54 dekor parçasını yaratıcı envanterde **Yapı Blokları** sekmesinde bulabilirsin. JEI’de adını veya kodunu ara. Örneğin `Köprü F4` ekran çerçevesini bulur. Hayatta kalmada tarifler **Güç** araştırmasıyla açılır. Blokları kazmayla geri al.

## İkinci galeri

[![Oyun içinde soldan sağa yaşam alanı, köprü ve makine katı](gorseller/dekor/galeri-2.png)](gorseller/dekor/galeri-2.png)

Yaratıcı test kopyasında güneye bak. İki yana 17’şer blok, önünde 3. sıradan 12. sıraya kadar boşluk bırak. Galeri **35 genişlik × 10 derinlik × 8 yükseklik** kaplar. Zemin ayaklarının bir blok altında başlar. `-a` yalnızca havayı atlar. Dolu bloklar mevcut yapının üzerine yazabilir.

```text
//schem load nw_dekor2
//paste -a
```

**Boş elle sağ tık** aynı bloğun seçenekleri arasında geçer. F1 bankosunda şekli değiştirmek için ayrıca Shift tuşunu basılı tut. Örneğin bir E1 sütununu üst köşeye dönüştürebilirsin. Aynı parçayı bitişiğine koyarken seçilen biçimi kopyalarsın. Shift ile varsayılan biçimden başla. S1 ve S2 her zaman otomatik modda yerleşir. Son yapıştırmayı geri almak için `//undo` kullan.

## D · Gövde

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| D1 | Pahlı köşe | İç ve dış köşe arasında geçiş yap. | 6 |
| D2 | İnce kaplama | Yere, duvara veya tavana tak. Üç kaplaması var. | 12 |
| D3 | Yarım panel | Üç kaplama seçeneği var. Alt veya üst yarıya yerleştir. | 6 |
| D4 | Eğimli cam | Camın eğimini ters çevirmek için tavana alttan tıkla. | 4 |
| D5 | Tavan omurgası | Beyaz ışık ya da bakır kelepçeli turkuaz ışık seç. | 6 |
| D6 | Geçiş çıtası | Açık ve koyu duvarların birleşimini kapat. | 12 |

## E · Geçit

[![Ayaz kapı kasası, yön işareti ve eşik](gorseller/dekor/gecit.png)](gorseller/dekor/gecit.png)

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| E1 | Kapı kasası | İki dikme kur. Üste sağ ve sol köşeleri, aralarına yatay kirişi koy. | 12 |
| E2 | Yön levhası | Üç kat işareti için sağ veya sol ok seç. | 6 |
| E3 | Gömme ışık hattı | Yan yana diz. Köşe, T ve kavşakları kendi oluşturur. İki renk seçebilirsin. | 8 |
| E4 | Uyarı feneri | Redstone sinyali gelince kırmızı ışığı yanar. | 4 |
| E5 | Basınç eşiği | Kapı önünde zeminle aynı hizada bir uyarı şeridi oluşturur. | 6 |
| E6 | Seyir hatırası | Duvar için altı gezegen görünümü var. | 4 |

## F · Köprü

[![Yörünge köprüsünde çerçeve ve kumanda bankosu](gorseller/dekor/kopru.png)](gorseller/dekor/kopru.png)

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| F1 | Eğimli banko | Sağ tıkla [köprü konsolunu](Gemi_Donanimi.md#köprü-konsolu) aç. Ana el boşken Shift + sağ tıkla orta bölüm ve iki kanat arasında geçiş yap. | 3 |
| F2 | Terminal ayağı | Üzerine bir terminal yerleştir. Ayak sinyal iletmez. | 4 |
| F3 | Fren muhafazası | Üretimde el freni kullanır. Gemide boş elle sağ tıklayarak mevcut fren panelini aç. | 1 |
| F4 | Ekran çerçevesi | Çerçeveyi ekranın önündeki dış sıraya yerleştir. Dört kenar ve dört köşe seçeneği var. | 12 |
| F5 | Kaptan koltuğu | İki blok yükseklik bırak. Koltuk dekoratiftir, oturma işlevi yok. | 1 |
| F6 | Tanık yuvası | Duvara monte edilen dekoratif yuva. | 1 |

## G · Makine

[![Köz makine katında tavalar, boru ve vana](gorseller/dekor/servis.png)](gorseller/dekor/servis.png)

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| G1 | Kablo tavası | Yan yana yerleştir. Komşu tavalara bağlanır. Enerji veya veri iletmez. | 8 |
| G2 | Flanşlı boru | Düz hat, dirsek, dikey boru, vana, yükselen dirsek ve tapa seç. Akışkan taşımaz. | 6 |
| G3 | Bakım kapağı | Zeminle aynı hizada sabit bir panel. Açılan kapak için S5 kullan. | 4 |
| G4 | Hava menfezi | Yatay kanatları olan duvar ızgarası. | 6 |
| G5 | Gözlem karosu | Alttaki tesisatı görmek için zemine yerleştir. | 6 |
| G6 | Servis merdiveni | Duvara dizip tırman. Köz B3 basamağıyla birlikte kullanılabilir. | 8 |

## H · Yaşam

[![Ayaz mutfak ve revir duvarında numune rafları](gorseller/dekor/numune.png)](gorseller/dekor/numune.png)

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| H1 | Hazırlık tezgâhı | Düz tezgâhı sağ ve sol bitişlerle tamamla. | 4 |
| H2 | Asma dolap | Alt aydınlatması çalışır. Eşya depolamaz. | 3 |
| H3 | Numune rafı | Fide ve deney tüpleri arasında geçiş yap. | 4 |
| H4 | Mahremiyet paneli | İki blok yüksekliğinde, üstü buzlu cam bölme. | 3 |
| H5 | Arındırma süzgeci | Arındırma kabininin zeminine yerleştir. Su çekmez. | 6 |
| H6 | Filtre kartuşu | Duvara takılan ikili kartuş. Hava temizleme işlevi yok. | 3 |

## S · Gemi

[![Köprünün holografik tavanında seçili gezegenler](gorseller/dekor/tavan.png)](gorseller/dekor/tavan.png)

S1 ve S2 her saniye gemi durumunu kontrol eder. Rengi veya gezegeni sabitlemek için boş elle sağ tıkla. Son görünümden bir kez daha ilerleyince **Gemiye bağlı** moduna dönersin. Galerinin tavanında karşılaştırma için farklı gezegenler sabitlendi.

| Kod | Parça | Kullanım | Tarif çıktısı |
|---|---|---|---:|
| S1 | Akıllı aydınlatma | Normalde turkuaz, yolculukta mor, arızada veya kritik FE ya da WE düzeyinde kırmızı yanar. | 6 |
| S2 | Holografik tavan | Dış gezegeni gösterir. Altı görünüm arasından seçim de yapabilirsin. | 4 |
| S3 | Gezegen kupası | Vitrinindeki kristal için altı renkten birini seç. Keşif kaydını değiştirmez. | 2 |
| S4 | Hasarlı panel | Kırık kaplama veya açıkta kalan kabloları seç. Gemiye hasar vermez. | 4 |
| S5 | Gizli servis kapağı | Boş elle sağ tıklayıp kapağı aç veya kapat. Kapatmak için çerçeveyi hedefle. | 2 |
| S6 | Gemi kimlik plakası | Yerleştirmeden önce örste ad ver. En çok 24 karakter gösterir. Üç kaplama seçeneği var. Sökünce özel ad sıfırlanır. | 4 |

## İlk üç set

[Ayaz, Köz ve Yörünge örnek şeması](../structures/nw_kit/nw_dekor.schem) · 18 parça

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
| B1 | Gövde kirişi | Bitişik bloklarla birleşen bakır kenarlı taşıyıcı | 12 |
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
