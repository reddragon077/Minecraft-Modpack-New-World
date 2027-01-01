# Gemi mutfağı ve hidroponik tarım

**Güç** araştırmasından sonra JEI'de **Sefer ocağı**, **Su arıtma evyesi**, **Hidroponik tepsi** ve **Fidanlık ışığı** tariflerini bulabilirsin. Geminde bu bloklar zaten varsa doğrudan sağ tıkla. Hazır yerleşim için bir test kopyasında [nw_food şemasını](../structures/nw_kit/README.md) kullan. Güncelleme kendi gemine oda eklemez.

## JEI

**.106 sürümünde AE2 bağlantısı** henüz yok. Sefer ocağı, evye ve hidroponik tepsi malzemeleri çantandan alır. Hazırladığın yemek, topladığın hasat ve boş kaplar çantana döner. Tepsideki bitkiyi olgunlaşınca panelden hasat edersin. JEI simgeleri tarifi gösterir. Bu üç bloğa doğrudan eşya aktaramazsın.

**Köprü Sandviçi** üzerinde **R** tuşuna bas. Soldaki ocak simgesi hangi cihazı kullanacağını gösterir. Kartın üst kısmında mutfak sekmesini, alt kısmında enerji tüketimini, süreyi ve varsa ön koşulu görürsün. Tarifin malzemelerinden birinin üzerinde **R** ile o malzemenin yapılışına geçebilirsin.

**U** ile bir istasyonun işlemlerini veya malzemenin kullanım alanlarını aç. Örneğin **Fidanlık ışığı** üzerinden hidroponik ürünlere, mısır üzerinden hem ekim hem mutfak işlemlerine ulaşabilirsin. Birden çok sekme varsa üstteki makine simgesini seç. Tuşları değiştirdiysen JEI ayarındaki tarif ve kullanım tuşları geçerlidir.

| İstasyon | İşlem sayısı | Kartta ne göreceksin? |
|---|---:|---|
| Sefer ocağı | 143 | Kumanya, ocak, tencere, hazırlık ve kesim. Alternatifler aynı yuvada döner. Bıçağın dayanıklılık kaybı ve yan ürün şansı simgenin üzerinde görünür. |
| Hidroponik tarım | 13 | Ürün ve geri alınan ekimlik. Havuç gibi kendi ekilen ürünlerde sağdaki iki adetten biri sonraki ekim içindir. |
| Su arıtma evyesi | 2 | Matara dolumu ve su şişesi. Evye önce takılı veya eldeki eksik matarayı doldurur. |
| Saha laboratuvarı | 16 | Numune, ilk araştırma süresi ve temel FE maliyeti. Anında tekrar üretim mümkünse fiyatı alttadır. |
| Donanım tezgâhı | 12 | Dört sefer aleti için üçer kademe. Önceki alet ve kart gerekir. |
| Seyir arşivi | 7 | L2, L3 ve beş gezegene rota açma. Çipin kullanımı ile uçuş ayrı işlemlerdir. |
| WE beslemesi | 6 | Beş katalizörün sağladığı üretim hakkı ve 10 WE yedek dönüşümü. FE maliyeti matrisin birim fiyatına bağlıdır. |
| Revir ve arındırma | 2 | Bal şişesiyle tedavi ve suyla giysi temizliği. Alınmış radyasyon dozu yıkamayla silinmez. |

JEI tarifleri incelemek içindir. Araştırma, konum, enerji ve çanta kontrolünü işlemi yapacağın istasyon yürütür. Araştırma kartlarında beceri indirimi öncesindeki maliyet yazılıdır. Güncel tutarı istasyon panelinde görebilirsin. **Faz kristali** özel bir durumdur. Warp kararlılığı açılana kadar laboratuvarda mercek araştırmasını başlatır. Sonraki kristaller WE üretim hakkı sağlar.

Mutfak ve tepsi panelinde de ürünün veya malzemenin **simgesinin** üstündeyken R ve U kullanabilirsin. Soldaki satıra tıklayarak seçimini değiştirebilirsin.

| Sefer ocağı | Hidroponik tarım | Saha laboratuvarı |
|---|---|---|
| [![Köprü Sandviçi için malzemeler ve enerji](gorseller/tanik/jei-ocak.png)](gorseller/tanik/jei-ocak.png) | [![Mısır ekimi, hasat süresi ve ışık konumu](gorseller/tanik/jei-tarim.png)](gorseller/tanik/jei-tarim.png) | [![Köz hesabının ilk araştırma ve tekrar maliyeti](gorseller/tanik/jei-arastirma.png)](gorseller/tanik/jei-arastirma.png) |

## İlk öğün

Çantana bir ekmek, bir pişmiş somon ve bir havuç al. Sefer ocağına sağ tıkla. **Kumanya → Köprü Sandviçi → Hazırla** ile 450 FE karşılığında bir sandviç yap. Çiğ somonu önce **Ocak** sekmesinde pişirebilirsin. Enerji gemiden gelir. Acil durum rezervi korunur.

Sandviçi ye. Beş değerin de 50 ise ilk porsiyonla karbonhidrat 67, protein 68, yağ 62, vitamin 65, mineral 61 olur. Bu, saha sayacın sıfırdan başladığında **1 dakika 30 saniye Denge I** demek. Aynı koşullarda Sefer Kumanyası tek başına 8 dakika 15 saniye sağlar. Süre gemide durur. Son sekiz öğünde aynı yemeği sık tekrarlarsan katkı azalır. Pişirmeden önce sağdaki öngörüye bak.

Gemide asansörün dışında dur. Tokken, eksik bir gruba en az 10 puan sağlayan tanımlı yemekleri o grup 80'in altındaysa **Shift + sağ tık** ile yiyebilirsin. Sahada [acil beslenme kuralları](Nano_Vizor.md#besin-etkileri) geçerli.

![İlk sandviç için malzemeler, FE ve beş besin grubu](gorseller/tanik/mutfak.png)

## Beş mutfak sekmesi

| Sekme | İşlem | Harcama |
|---|---|---|
| Kumanya | Gemiye özel on yiyecek ve içecek ile soya üretimi | Aşağıdaki tablo |
| Ocak | Yumurta, et, balık, patates ve mısır dahil 22 tarif | 300 FE |
| Tencere | Farmer's Delight ve Corn Delight ile 38 tarif | En az 300 FE, tarif süresine göre değişir |
| Hazırlık | 39 tarif. Ekmek, sandviç, salata, hamur ve tatlılar | 150 FE |
| Kesim | 33 tarif. Lahana, pirinç, et, hamur ve diğer malzemeler | 100 FE ve bıçağın bir dayanıklılığı |

Malzemeleri ana envanterine veya hızlı erişim çubuğuna koy. Yanındaki dolaplar depolama içindir. Eksik malzemeler kırmızı görünür. Adı kısaltılan malzemenin üstüne gel. Tencere porsiyonunun kabını da yanında getir. Süt kovası gibi girdilerin boş kaplarını geri alırsın. Ürünün üzerindeyken **R** tuşuna basıp **Sefer ocağı** sekmesini seçebilirsin. Normal Farmer's Delight araçları da kullanılabilir.

| Kumanya | Malzemeler | Ön koşul | FE |
|---|---|---|---:|
| Köprü Sandviçi | Ekmek, pişmiş somon, havuç | Ocak | 450 |
| Nöbetçi Güveci | Biftek, kahverengi mantar, pişmiş patates, kâse | Ocak | 550 |
| Hidroponik Salata | Havuç, pancar, domates, kâse | Ocak | 350 |
| Mürettebat Kahvaltısı | Sahanda yumurta, ekmek, süt kovası, kâse | Ocak | 500 |
| Fidanlık Çorbası | Pişmiş patates, kırmızı mantar, pancar, kâse | Ocak | 450 |
| Vitamin Konsantresi | Elma, havuç, tatlı orman meyveleri, cam şişe | Örüntü | 450 |
| Enerji Barı | 2 buğday, bal şişesi, ayçiçeği | Örüntü | 600 |
| Sefer Kumanyası | Pişmiş tavuk, ekmek, lahana, ayçiçeği, havuç | Örüntü | 1.000 |
| Soya Fasulyesi | Lahana tohumu, kahverengi mantar, kemik tozu | Otomasyon | 2.400 |
| Kültür Proteini | 2 soya fasulyesi, pirinç, kahverengi mantar | Otomasyon | 2.000 |
| Nano Besin Kapsülü | Kültür Proteini, Enerji Barı, Vitamin Konsantresi, Hidroponik Salata, mısır ekmeği | Yankı numunesi | 12.000 |

Vitamin Konsantresi içildiğinde suya 10 puan ekler. Soya bir ekimliktir. Nano Besin Kapsülü ilk tüketimde beş gruba da 35'er puan verir.

## Dört etkin tepsi

![Dört etkin tepsiden birinde havuç yetişiyor](gorseller/tanik/hidroponik.png)

1. Tepsinin iki blok yukarısına bir Fidanlık ışığı koy. Arada bir hava bloğu kalsın.
2. Çantana bir ekimlik, bir su şişesi ve bir kemik tozu al. Evye önce matarayı doldurur. Ardından bir su kovası ve bir cam şişeyle 100 FE karşılığında su şişesi yapabilirsin.
3. Tepsiye veya lambasına sağ tıkla. Ürünü seçip **Ekim yap** düğmesine bas. Boş şişeyi geri alırsın.
4. İki büyüme aşaması toplam enerjinin yarısını ayrı ayrı çeker. Lamba veya kullanılabilir FE eksikken aşama ilerlemez. Tepsi hazır olunca **Hasat et** ile bir ürün ve bir ekimlik al. Havuç gibi kendi ekilen ürünlerde iki adet gelir.

| Ürün | Ön koşul | Süre | Toplam FE |
|---|---|---:|---:|
| Buğday | Tepsi | 2 dk | 400 |
| Havuç, patates | Tepsi | 3 dk | 600 |
| Pancar, lahana, soğan | Tepsi | 4 dk | 800 |
| Kırmızı ve kahverengi mantar | Örüntü | 5 dk | 1.200 |
| Domates, pirinç, mısır | Örüntü | 6 dk | 1.500 |
| Ayçiçeği, soya | Otomasyon | 8 dk | 2.000 |

Dört yer geminin tüm odalarında ortaktır. Beşinci tepsiyi dekor amacıyla yerleştirebilirsin. Dolu bir tepsi hasat edilene veya sökülene kadar yer tutar. Tepsiyi sökmek ekini kaybettirir. Oyun yeniden açıldığında ya da tepsinin bulunduğu bölge yüklenmediğinde yeri korunur. Eski sürümde ekili tepsiler buğday kabul edilir. Dörtten fazlası varsa sırayla hasat et.
