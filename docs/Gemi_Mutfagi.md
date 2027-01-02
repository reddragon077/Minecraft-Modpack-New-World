# Gemi mutfağı ve hidroponik tarım

**Gemi Tanıtımı → İkinci deri** görevinde **N → Sefer → Kask** ekranını incele. Artık araştırma beklemeden mutfağı, reviri ve arındırma kabinini kullanabilirsin. İlk seferden önce uğrayabilir veya turu bitirip dönebilirsin. Yeni gemide üçü de ara katta, Y 124’te.

* **Sefer ocağı** (X −8, Z −1). Çantandaki ekmek, pişmiş somon ve havuçla **Kumanya → Köprü Sandviçi → Hazırla** seç. İlk öğün 450 FE harcar. Beş besin grubunu da %60’a getirmek için öğünlerini çeşitlendir.
  İlk sandviçi dönüş için ayırabilirsin. Ara kattaki bakım fıçısına (X −4 Y 124 Z −21) bırak. Köz hazırlığını kontrol etmeden önce tekrar çantana al. Panel fıçıdaki yemeği saymaz.

  [![Sefer ocağında Köprü Sandviçi](gorseller/tanik/ilk-ogun-116.png)](gorseller/tanik/ilk-ogun-116.png)

* **Su arıtma evyesi** (X −8, Z 1). Mataranı eline al veya **Su** yuvasına tak. Evyeyi aç, eksikse dört yuduma tamamla. **Gemi Mutfağı → İçme suyu hattı** ödülündeki balı revir için sakla. Matara doluyken bir kova su, cam şişe ve 100 FE ile şişeyi doldurabilirsin.
* **Revir** (X 8, Z 2). Muayene koltuğundan sağlık durumuna ücretsiz bak. Yaralıysan bir bal şişesi ve 800 FE ile en fazla iki kalp iyileşir.
* **Arındırma** (X 8, Z −5). Kabin sütunundan giysini kontrol et. Temizlik bir kova su ve 500 FE harcar. Kir, zehir ve yüzey tozu temizlenir, birikmiş radyasyon dozu kalır. **Revir ve Arındırma** sayfasındaki tedavi ve temizlik görevlerini ihtiyaç duyduğunda yap.

**Güç** araştırması ek cihaz üretimini, hidroponik tepsiyi ve ocak otomasyonunu açar. Önceden kurulmuş gemilere otomatik blok eklenmez. Elindeki cihazlar aynı görevle çalışır. Tasarım yapıyorsan [Yaşam Güvertesi şemalarından](../structures/nw_deck/README.md) `nw_galley`, `nw_infirmary` ve `nw_wash` bölümlerini bir dünya kopyasında yerleştirebilirsin. Görevler cihazları taşımana izin verir.

## AE2 ile 64 sandviç

Elinde ekmek, pişmiş somon ve havuç varsa tek ocak yeter. Buğday ve çiğ somonla başlamak için [beş tarifli kuruluma](#hammaddeden-tek-sipariş) geç.

**Boş ana elle Shift + sağ tık** makinenin G/Ç panelini açar. Eşyalar panel kapanınca cihazda kalır. Ocağın normal **Hazırla** düğmesi çantanı kullanmaya devam eder.

1. Gemide **Sefer ocağı → Kumanya → Köprü Sandviçi → G/Ç • Bu tarifi seç** yolunu izle. Başlıkta sandviçin adını ve **Oto açık** durumunu kontrol et. Her ocak aynı anda bir tarif uygular. Tarifi değiştirmeden önce girişleri boşalt.
2. Çalışan ME ağına üretim işlemcisi ve boş depolama alanı bağla. **Pattern Provider** bloğunu ocağın bir yüzüne, **Import Bus** parçasını başka bir yüzüne koy. İkisini de aynı ağa bağla. Testte 4k üretim deposu ve 4k eşya hücresi kullandık.
3. **Processing Pattern** olarak tek porsiyon kodla. Girdiler birer ekmek, pişmiş somon ve havuç. Çıktı bir Köprü Sandviçi. Örüntüyü sağlayıcıya yerleştir.
4. Ağa her malzemeden 64 adet koy. Ocağı kapatmadan panelden çık. ME terminalinde sandviçi seç, miktarı **64** yap ve üretim planını onayla. Ocak toplam **28.800 FE** harcar. AE2 kendi ağından ayrıca güç çeker.

| Üretim planı | Ürünler ME deposunda | Ocağın G/Ç paneli |
|---|---|---|
| [![64 sandviçlik plan](gorseller/tanik/ae2-plan.png)](gorseller/tanik/ae2-plan.png) | [![ME terminalinde 64 sandviç](gorseller/tanik/ae2-teslim.png)](gorseller/tanik/ae2-teslim.png) | [![Girdi, ürün, iade ve yönler](gorseller/tanik/ae2-gc.png)](gorseller/tanik/ae2-gc.png) |

### Bağlantı ve bekleme durumları

Her yüz başlangıçta hem giriş hem çıkışa açıktır. Yön düğmesine tıklayarak **giriş ve çıkış → giriş → ürün → iade → kapalı** arasında geç. Üzerine gelince seçili modu görürsün. Sadece ürün almak istiyorsan Import Bus yüzünü **Ürün** yap ve boş kaplar için başka bir yüze **İade** bağlantısı kur. Girdi yuvalarını dışarıdan çekemezsin. **Durdu** işlemi bekletir, aktarımı kapatmak için ilgili yüzü de kapat.

Gemi sahibi çevrimiçiyken ve makinenin bulunduğu bölge çalışırken üretim sürer. Malzeme, FE veya çıkış yeri eksikse panelin durum satırına bak. Otomasyon yeni bölge yüklemez. Kesim bıçağı dayanıklılık kaybederek iadeye gelir. Şansa bağlı yan ürünleri AE2 örüntüsünde zorunlu çıktı olarak belirtme.

| Cihaz | Ağın yapabildiği iş |
|---|---|
| Evye | Bir su kovası ve cam şişeden 100 FE ile su şişesi üretir. Boş kovayı iadeye yollar. Eksik matara önce dolar. |
| Tepsi | Ekimlik, su şişesi ve kemik tozu ver. İki blok yukarıda ışık ve arada hava olmalı. Ekimde şişe, hasatta ekimlik iadeye gider. Gemide en fazla dört ekim etkin olur. Elle ekilen ürünü panelden topla. |
| Laboratuvar ve başlıkları | Sahibi gemideyken açılmış baskılar, WE beslemesi ve doğru kartla alet yükseltmesi yapılabilir. İlk araştırmayı oyuncu başlatır. Normal istasyon ekranından çıkınca otomatik işlem devam eder. |
| Arşiv, revir, arındırma | Malzemeyi ağ sağlar. Rota, analiz, tedavi ve yıkamayı ilgili panelde sen başlatırsın. Şişe ve kovayı iade yüzünden al. |
| FE, Warp, motor, radar, kazı, kalkan ve yer çekimi | Kasaya uygun modülleri gönder. Kurulumu cihaz panelinden onayla. Madenlerin mevcut AE ve Replication tamponları ayrı çalışır. Yakıtsız Ark reaktörüne eşya beslemesi gerekmez. |

## Hammaddeden tek sipariş

ME terminalinde **64 Köprü Sandviçi** iste. Ağda ekmek, pişmiş somon, havuç, su şişesi ve sandviç stoku sıfırken de üretim planı çıkmalı. Testte 4k üretim işlemcisi, 4k eşya hücresi, ME denetleyicisi, üç Sefer ocağı, bir evye ve dört ışıklı tepsi kullandık. İlk iki denemede AE ağlarını yaratıcı enerji hücreleriyle besledik. Kesinti testinde kömür kullandık. Cihazlar enerjiyi geminin FE deposundan çekti.

**Ana depoya koy** — 192 buğday, 64 çiğ somon, 64 su kovası, 64 boş cam şişe ve 64 kemik tozu. Her tepsinin girişine bir havuç koy. Bu dört havuç ekimlik olarak tepsilerde dönecek.

Her satırı ayrı bir **Processing Pattern** olarak kodla. Su şişesini iki örüntüde de aynı şekilde seç. Denetleyiciden mutfak sağlayıcılarına, mutfak çıkışlarına, tepsilere ve şişe iadelerine ayrı kablo kolları çek. Üç ocağın her birinde ilgili tarifi **G/Ç • Bu tarifi seç** ile sabitle. Ürünleri Import Bus ile aynı ağa döndür. Evyeden hem su şişesini hem boş kovayı al.

| Cihaz | Bir işlem için girdi | Örüntüdeki çıktı | 64 işlem için FE |
|---|---|---|---:|
| Ekmek ocağı | 3 buğday | 1 ekmek | 9.600 |
| Balık ocağı | 1 çiğ somon | 1 pişmiş somon | 19.200 |
| Evye | 1 su kovası, 1 cam şişe | 1 su şişesi | 6.400 |
| Dört tepsinin ortak sağlayıcısı | 1 su şişesi, 1 kemik tozu | 1 havuç | 38.400 |
| Sandviç ocağı | 1 ekmek, 1 pişmiş somon, 1 havuç | 1 Köprü Sandviçi | 28.800 |

### Ekimlik nasıl korunur?

Dört tepsiyi tek bir Pattern Provider’ın kuzey, doğu, güney ve batı yüzlerine yerleştir. Sağlayıcıda **Blocking Mode** açık olsun. Beslemeyi alttan bağla. Her tepsinin iki blok üstüne Fidanlık ışığı koy, aradaki bloğu boş bırak.

| Tepsiye göre konum | G/Ç modu | Bağlantı |
|---|---|---|
| Ortak sağlayıcıya bakan yüz | Giriş | Ana ağdan su şişesi ve kemik tozu gelir. |
| Alt | Ürün | Ana ağın Import Bus bağlantısı her hasatta bir havuç alır. |
| Dışa bakan yüz | İade | Sadece havuca ayarlı Import Bus ekimliği alır. |
| Yan yüz | Giriş | Aynı tepsinin ekimlik hattındaki Storage Bus sadece yazma modunda çalışır. |
| Üst | İade | Işığın üstündeki Import Bus yalnızca boş cam şişeleri ana ağa yollar. |

Her tepside dıştaki Import Bus ile yan yüzdeki Storage Bus’ı kendi güç kaynağı olan ayrı bir kabloyla birleştir. Bu dört küçük ağı ana ağdan ve birbirinden ayrı tut. Böylece bir havuç tekrar ekilirken diğeri siparişe gider. Ekimliği havuç örüntüsüne girdi olarak eklersen AE2 aynı ürünü kendi üretimi için arar.

**Şişe filtresini bağlantıyı açmadan önce ayarla.** Fidanlık ışığı tepsiyle aynı envanteri kullanır. Filtreyi kaldırırsan ekimlik havuç da ana depoya gidebilir.

### Test sonucu

Tek siparişte ana ağa **64 sandviç, 64 boş cam şişe ve 64 boş kova** döndü. Her tepsi 16 havuç üretti ve bir ekimlikle kaldı. İşlemci boşta kaldığında üç ocak ve evye boştu. Üretim planı 1.168 bayt, gemideki cihazların toplam tüketimi **102.400 FE** oldu. AE ağlarının ve geminin diğer sistemlerinin enerjisi bu toplama dahil değil.

| Sipariş öncesi | Beş tarifli plan | Teslim ve iadeler |
|---|---|---|
| [![Ham malzemeler](gorseller/tanik/ae2-ham-stok.png)](gorseller/tanik/ae2-ham-stok.png) | [![ME planı](gorseller/tanik/ae2-ham-plan.png)](gorseller/tanik/ae2-ham-plan.png) | [![Sandviç, şişe ve kovalar](gorseller/tanik/ae2-ham-teslim.png)](gorseller/tanik/ae2-ham-teslim.png) |

**Süreyi havuç belirliyor.** Dört tepside 16 tur gerekir. Havuç üç dakikada büyür. Test dünyasında ilk 300 sunucu adımından sonra Minecraft’ın hızlandırmasını kullandık. Teslimi 58.700 adımda doğruladık. Bu, normal hızda yaklaşık **48 dakika 55 saniye** eder. AE2 Crafting Time hasatlar arasında “Havuç is delayed” uyarısı verebilir. Testte 15 kez çıktı ve sipariş devam etti. Sonraki hasat gelmezse ışığı, ekimliği, suyu, kemik tozunu ve FE’yi kontrol et.

### Sipariş sırasında elektrik kesilirse

Önce ana ME ağının gücünü geri getir. Terminal açılınca üretim işlemcisini kontrol et. Ağ yeniden bağlanırken depodaki ürün sayısı kısa süreliğine sıfır görünebilir. Mevcut iş sürüyorsa ikinci sipariş verme. Havuç bekliyorsa dört ekimlik hattının gücünü ve tepsilerin ışığını da kontrol et.

Hayatta kalma denemesinde ana ağı üç **Vibration Chamber** ile, dört ekimlik hattının her birini de kendi jeneratörü ve enerji hücresiyle besledik. Ana ağ 4 sandviçten sonra kapandı. Geminin FE deposu ve ekimlik hatları çalışmaya devam etti. Dünyayı bu halde kaydettik.

Yeniden açıp ana ağa güç verdiğimizde aynı işlemci işi 60 ekmek ve 60 pişmiş somonla devam etti. Sonuç yine 64 sandviç, 64 boş şişe, 64 kova ve tepsi başına bir ekimlik oldu. [Deneme kaydı](../.codex/conversations/2027-01-01_desktop_me_restart.md) bu kesintinin sınırlarını açıklıyor.

## JEI

**Köprü Sandviçi** üzerinde **R** tuşuna bas. Soldaki ocak simgesi hangi cihazı kullanacağını gösterir. Kartın üst kısmında mutfak sekmesini, alt kısmında enerji tüketimini, süreyi ve varsa ön koşulu görürsün. Tarifin malzemelerinden birinin üzerinde **R** ile o malzemenin yapılışına geçebilirsin.

**U** ile bir istasyonun işlemlerini veya malzemenin kullanım alanlarını aç. Örneğin **Fidanlık ışığı** üzerinden hidroponik ürünlere, mısır üzerinden hem ekim hem mutfak işlemlerine ulaşabilirsin. Birden çok sekme varsa üstteki makine simgesini seç. Tuşları değiştirdiysen JEI ayarındaki tarif ve kullanım tuşları geçerlidir.

| İstasyon | İşlem sayısı | Kartta ne göreceksin? |
|---|---:|---|
| Sefer ocağı | 143 | Kumanya, ocak, tencere, hazırlık ve kesim. Alternatifler aynı yuvada döner. Bıçağın dayanıklılık kaybı ve yan ürün şansı simgenin üzerinde görünür. |
| Hidroponik tarım | 13 | Ürün ve geri alınan ekimlik. Havuç gibi kendi ekilen ürünlerde sağdaki iki adetten biri sonraki ekim içindir. |
| Su arıtma evyesi | 2 | Matara dolumu ve su şişesi. Evye önce takılı veya eldeki eksik matarayı doldurur. |
| Saha laboratuvarı | 20 | Dört İstasyon 11 incelemesi, numune, ilk araştırma süresi ve temel FE maliyeti. Anında tekrar üretim mümkünse fiyatı alttadır. |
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
