# 01 • Kurtarma

Gözünü açtığında gemi seni mürettebattan biri sayıyor. Sen ise köprüdeki tek bir düğmeyi bile hatırlamıyorsun. Eski seyir kartında okunabilen tek parça bir sıcaklık ölçümü. Bu ölçümü bir koordinata çevireceksin.

## İlk güverte

1. **N → Sefer** ile [tanıtımı](21_Tanik_Sefer.md) tamamla. Üç matrisin de yerini öğren. İlk çipten önce de Overworld içinde gemiyle uçabilirsin. Menzil, enerji, fren ve stabilizasyon kuralları geçerli.
2. Hayatta Kalma sayfasındaki çalışma masası, fırın, kazma, meşale ve fıçıyı tamamla. Açık havada dış kapıdan önce 32, sonra 96 blok uzaklaş. N → Sefer → [İstasyon 11](21_Tanik_Sefer.md#istasyon-11) ile sinyalin üç kaydını sırala. Kumdan cam yap ve geri dön. Süre biterse otomatik dönüş devreye girer.
3. **Ara kat, X −4 Y 124 Z −21.** Bakım fıçısını bul. Zeminde engel varsa birkaç blok yanına bak. Araştırma ve seyir konsolları, hafıza çipi, külçe kalıbı, iki bakım parçası, hasarlı seyir kartı, Multi Builder Tool, kovalar ve ilk yakıt burada. Depo oyuncu başına bir kez hazırlanır.
4. **X 7 Y 110 Z −27.** Kurulu Powah Starter’a su, uraninit, kömür ve kızıltaş ver. Çalışırken kontrol et. Köprü yanındaki boş odaya araştırma konsolunu ve seyir arşivini yerleştir. Reaktör odasına [döküm haznesini](08_Production_Chamber.md) kuracaksın.
5. **Hazır cihazları kullan.** X 13 Y 125 civarında ME beslemesini, kabloyu ve sürücüyü denetle. Köprüde ME terminaline eşya bırakıp geri al. X −13 Y 125 Z −1’deki Tanımlama Odası’na (Identification Chamber) boş hafıza çipini ve ham metali birlikte koy. Okuma tamamlanınca çipi alıp Z 1’deki Chip Storage’a taşı. Replication terminalini, boruyu, tankı ve ayrıştırıcıyı kontrol et. Görevler cihazlara sağ tıklamanı izler. Numune tanımlama ve kazımın gerçekten çalıştığını ayrıca kontrol et.

## Araştırma konsolu

**Güç** sonrasında [iki ayrı makine](../structures/nw_lab/README.md) kurabilirsin. Numune tarayıcı araştırma ve baskı işlerini, donanım tezgâhı sefer aletlerini ve zırh şarjını yönetir. Tek konsol iki işi de yapmaya devam eder.

[![Saha laboratuvarında dört araştırma, girdiler ve kalan süre](gorseller/tanik/istasyon-11-laboratuvar.png)](gorseller/tanik/istasyon-11-laboratuvar.png)

**İstasyon 11** için laboratuvar veya numune tarayıcı üst satırından **İst. 11** sekmesini aç. Malzemeyi Girdi’ye koy, incelemeyi seç ve **İncele** düğmesine bas. Normal sekmede bakır hâlâ güç kartı basar. Dört inceleme bilgi olarak kaydedilir. Kuyudan önce [seyir arşivinde saatleri eşle](21_Tanik_Sefer.md#on-bir-saniye-önce).

**ME ile üretim.** Örneğin laboratuvar kasasını üretmek için önce Güç araştırmasını bitir. Ardından JEI’de tarifi görebilir, ME terminalinde üretebilir ve örüntüsünü kaydedebilirsin. Eski bir örüntüyle sipariş verdiğinde Tanık kilitli parçayı bildirirse ilgili araştırmayı tamamlayıp siparişi yeniden ver. Bu kontrol, oyuncunun başlattığı siparişin ara üretimlerini de kapsar.

**İlk sinyal** için CelesTech'in beş yan görevini atlayabilirsin. Yapı analizi, sentez, ayrıştırıcı, Replicator, ME Drive, ME Terminal, Pity Machine Frame ve FE Node Module görevlerinden sonra seyir arşivinde 1k ME hücreni doğrula. Hücre sende kalır.

**Yatak doğrulama.** N → Tarama ile jeolojik tarama yaparken yatağın en fazla 48 blok yatay ve 128 blok dikey uzağında ol. Yüksek bir dağda sonuç çıkmazsa yatağın hizasında güvenli bir iniş yolu bulup daha aşağıdan yeniden dene.

Bir araştırma çalışırken araziye çıkabilirsin. Enerji saniyelik çekilir. Bağlantı ya da güç yetmezse sayaç durur. Süre aktif oyun süresidir. Araştırma sırasında paneli kapatabilirsin. İlk ürün çantana gelir. Sonraki baskılar için girdi ve FE gerekir.

**Örüntü bitti ama görev hâlâ kilitli mi?** Metalürjiden sonra ilk dökümü beklemeden bir kızıltaşla araştırmaya başlayabilirsin. Beş dakika sonra dört kart gelir. Birini Köz çipine ayır. Görev kitabı önce **İlk külçe**, ardından demir ve **Kızıltaş** adımlarını bekler. İlk demir külçeni masadan alıp birkaç saniye bekle. Daha önce topladığın kızıltaş ve bitirdiğin araştırma da sayılır.

Tablo temel enerji maliyetlerini gösterir. Mühendislik ağacındaki **Verimli araştırma** tüketimi %10, **Düşük tüketim** toplam %20 azaltır. Örneğin Metalürji 50.000 yerine sırasıyla 45.000 veya 40.000 FE harcar. Çalışma süresi ve tekrar baskı maliyeti değişmez.

| Konu | Girdi | Süre | Toplam FE |
|---|---|---:|---:|
| Güç | Odun kömürü | 2 dk | 25.000 |
| Metalürji | Sahada analiz ettiğin yatakla eşleşen ham metal | 3 dk | 50.000 |
| Örüntü | Kızıltaş | 5 dk | 100.000 |
| Yoğunlaştırma | Enerjili çelik ürettikten sonra dielektrik kasa | 8 dk | 250.000 |
| ME ağı | Powah küresinden enerjili çelik | 5 dk | 150.000 |
| Elektronik | İlk döküm ve ME terminalinden sonra Logic Processor | 10 dk | 500.000 |
| Warp kararlılığı | Faz kristali | 15 dk | 1.000.000 |
| Gezegensel motor | Warp merceği | 20 dk | 2.000.000 |
| S1 • Arıtma | Güç ve pompa örneğinden sonra kömür | 2 dk | 25.000 |
| S2 • İki saat | Güç ve iki makaradan sonra kâğıt | 3 dk | 75.000 |
| S3 • Gaz sondası | S1, S2, metalürji ve ilk dökümden sonra bakır külçesi | 3 dk | 50.000 |
| S4 • Isı eğrisi | Saat eşlemesi ve kuyu ölçümünden sonra cam | 5 dk | 200.000 |
| Köz hesabı | S4, sürücü, L2, kazım ve cihaz kontrollerinden sonra hasarlı seyir kartı | 30 dk | 3.000.000 |
| Sentez | Elektronik, örüntü ve kazımdan sonra Fluix Crystal | 15 dk | 1.000.000 |

Köz’e kadar dokuz ana araştırma 98 dakika ve 7.075.000 FE, İstasyon 11’in dört saha incelemesi 13 dakika ve 350.000 FE tutar. Yeni bir kayıtta toplam **111 dakika** çalışma ve indirimsiz **7.425.000 FE** gerekir. Keşif, üretim ve yolculuk sırasında araştırma sürebilir. Güç kesintisinde geçen süre bu toplamın dışındadır. Sentez ilk uçuş için isteğe bağlıdır.

İstersen ilk iniş için [karbon filtresi, ısıl astar ve çekim çapasını](Gezegen_Kosullari.md) toplam 10 dakikada ayrıca araştır. Bu sırada keşif yap, kalıpları hazırla ve reaktörü besle. Güç devresiyle ilk kazmanı yükselt. Kızıltaş topla. Fırınlar külçe vermez. İlk demir, bakır ve altını PMW’de dök. Kuvars için kum, cam ve ametistten yaptığın kuvars numunesini yüksek fırında pişirebilirsin.

**Sefer hazırlığı.** Yaşam desteği su altında nefes almanı sağlamaz. Uzun kazılarda su seviyesini ve nefes baloncuklarını ayrı izle. Gemide matarayı doldur. Ekmekle karnın doysa da [besin gruplarını](Nano_Vizor.md) kontrol et. İkinci deri görevinden sonra [Sefer ocağında](Gemi_Mutfagi.md) ekmek, pişmiş somon ve havuçla Köprü Sandviçi hazırlayabilirsin.

### Küreye güç verme

İlk dökümden sonra ayırdığın lav kovasını, iki kil topunu ve üç kömürü çalışma masasında birleştir. Dökümhanenin tankındaki lav bu tarifte kullanılamaz.

**24 macunla üç parti çubuk üret.** Orta sıraya üç demir parmaklık, kalan altı yuvaya macun koy. İki kez yapınca 16 yatay çubuk çıkar. Son partide parmaklıkları orta sütuna dizerek sekiz dikey çubuk üret. Toplam dokuz parmaklık ve 18 macun harcarsın. Altı macun kalır.

| Parça | Yatay çubuk | Dikey çubuk | Diğer malzemeler |
| --- | ---: | ---: | --- |
| Üç dielektrik kasa | 6 | 6 | 12 demir külçesi |
| Enerji küresi | 2 | 0 | Bir kasa, dört cam, bir kızıltaş, bir güç devresi |
| 12 başlangıç kablosu | 6 | 0 | İki demir parçası, bir küçük kapasitör |
| Başlangıç enerji çubuğu | 0 | 1 | Bir kasa, bir kuvars, iki küçük kapasitör |
| Artan | 2 | 1 | Yoğunlaştırma için bir kasa |

**Demir hesabı.** Parmaklıklar hazırsa ve yüksek fırının yoksa 23 külçe ayır. On ikisi kasalara, beşi yüksek fırına, dördü kapasitörlere, biri demir parçalarına, biri de ilk çeliğe gider. Dökümhanede 12 ham demirden 24 külçe alabilirsin. Parmaklıklar da eksikse altı külçe daha gerekir.

**Kapasitörler.** On kızıltaşın dokuzunu blok yap, sonuncusunu küreye ayır. Bloğu dört demir külçesi ve iki macunla işle. Çıkan dört temel kapasitörün ikisini dört küçük kapasitöre çevir. Kablo ve enerji çubuğundan sonra bir küçük kapasitörle dört macun yedekte kalır.

**İlk kuvars.** Bir yapının saha taramasını tamamla. Seyir arşivinde kâğıtla L2 analizi yap ve görev kitabındaki **Saha notları • L2** ödülünü al. Ametisti merkeze, dört kumu köşelere, dört camı kenarlara koy. İki numuneyi yüksek fırında pişir. Çubuk bir kuvars tüketir. L3 için tekrar ametist bulman gerekir. Elinde Nether kuvarsı varsa ödülü saklayabilirsin.

**Üç dielektrik kasa** için 12 demir külçesi, altı yatay ve altı dikey çubuk ayır. Her kasanın dört köşesine demir koy. Üst ve alt sıranın ortasına yatay, kalan iki yana dikey çubuk yerleştir. Ortayı boş bırak. Kasaların birini küreye, birini başlangıç çubuğuna tak. Üçüncüyü araştırma konsoluna ayır. Isıl astar için bir dielektrik macun sakla. Karbon filtresi için gereken dokuz kömürü fırın yakıtından ayrı tut.

Powah çubuğu boşken geminin FE deposu dolu görünüyorsa reaktör odasındaki **X 9 Y 110 Z −29** düğümünün yönünü kontrol et. Giriş modunda reaktör gemiyi besler. Ark reaktöründen güç çekmek için düğümü çıkışa al ve kabloyu çubuğun tabanına bağla. Panelin önünü kablo kapatıyorsa kabloyu söküp ayardan sonra geri tak. Gemiyi bu hattan yeniden beslemek istediğinde giriş moduna dön. Küreye bir demir ve bir altın koy, işlem bitince iki enerjili çeliği al. Biri ME araştırmasına, diğeri baskı makinesine gider.

[![Kürede iki enerjili çelik ve sağda kabloya bağlı çubuk](gorseller/tanik/powah-celik.png)](gorseller/tanik/powah-celik.png)

### İlk mantık işlemcisi

1. **Önce kasayı, sonra çeliği ver.** Enerjili çeliği çantana aldığında Yoğunlaştırma açılır. Ayırdığın kasayı konsola ver. Sekiz dakikada iki faz kristali alırsın. Ardından bir çelikle ME ağını araştır. Beş dakika sonra altı ME kartın olur. Kristallerden biri Warp kararlılığına, diğeri Köz çipine gider.
2. **Ödüllerden ilk Certus kristallerini üret.** ME araştırması tamamlanınca **ME bağlantısı** görevinden iki kuvarsı al. Beş demir ve iki bakırla AE2 şarj cihazını (Charger) yap. Üst ve alt sıraya demir, bakır, demir diz. Ortadaki sırada yalnızca soldaki yuvaya demir koy. **Yüklü kristal** görevinden iki ametist al. Masanın ortasına bir ME kartı, sağına ve soluna ametist, üstüne ve altına kuvars koy. Dört kristal çıkar. İkisini silikon için ayır.
3. **Baskı makinesini kur.** Inscriber için dört köşeye demir, üst ortaya bakır, alt ortaya ME kartı koy. Ortadaki ikinci enerjili çeliğin iki yanına piston yerleştir. Makineyi FE hattına bağla.
4. **Silikonu hazırla.** Ayırdığın iki kristali kalıpsız Inscriber’ın orta yuvasında öğüt. Tozu fırında silikona dönüştür.
5. **Kalıpları ayır.** Göktaşından bulamadığın her kalıp için üç demir ve bir ME kartı gerekir. Merkeze mantık kalıbı için altın, silikon kalıbı için silikon koy. Her kalıpla aynı malzemeden bir tane daha bas. Kalıpları sakla.
6. **Son baskıyı al.** Kalıbı çıkardıktan sonra üste basılı mantık devresini, ortaya kızıltaşı ve alta basılı silikonu yerleştir. Köprüdeki ME terminalini açıp ilk dökümü tamamladıysan işlemciyi Elektronik araştırmasına ver. On dakika sonra altı otomasyon kartı alırsın. [Çekim çapası](Gezegen_Kosullari.md) için bir pusula ayır.

**Şarj cihazı görünmüyorsa** önce ME ağı araştırmasını bitir. Malzemeler çalışma masasında kaldıysa masayı kapatıp yeniden aç. Cihazı, gemiden güç alan Powah kablosunun üzerine koy. Kristalleri tek tek yerleştir ve boş elle geri al.

| ME araştırması bitmeden | ME araştırması tamamlanınca |
| --- | --- |
| [![Beş demir ve iki bakır dizili, sonuç yuvası boş](gorseller/tanik/ae2-chpre.png)](gorseller/tanik/ae2-chpre.png) | [![Aynı dizilimle sonuç yuvasında şarj cihazı](gorseller/tanik/ae2-chpost.png)](gorseller/tanik/ae2-chpost.png) |

**İlk işlemci için sefer hesabı.** Şarj cihazını kurduysan, elinde bir enerjili çelik varsa ve kalıpları kendin yapacaksan sekiz demir külçesiyle dönebilirsin. İkisi pistonlara, dördü baskı makinesine gider. Kalan iki demiri **Baskı makinesi** ödülündeki dört demirle birleştirip kalıplara ayır. Ayrıca bir bakır, iki altın, üç kızıltaş, altı tahta ve sekiz kırık taş gerekir. Certus tarifinden sonra kalan beş ME kartının üçünü kullanırsın.

| Certus'u öğüt | Mantık işlemcisini al |
| --- | --- |
| ![Baskı makinesinden çıkan dört Certus tozu](gorseller/tanik/ilk-certus-115.png) | ![Son baskıda üretilen beş mantık işlemcisi](gorseller/tanik/ilk-islemci-115.png) |

Görüntüler toplu üretimden. Elektronik için **bir** işlemci yeterli. Araştırmayı başlattıktan sonra konsoldan ayrılabilir, bu sırada pusula ve kömür bloğu hazırlayabilirsin.

## Köz hazırlığı

Görev kitabındaki **Köz Hazırlığı** sayfası araştırmaların ilerledikçe açılır. Önce [filtre, astar ve çapayı](Gezegen_Kosullari.md) incele. 30 dakikalık hesap sürerken [ocakta](Gemi_Mutfagi.md) bir yedek öğün hazırla, matarayı doldur ve dönüş incilerini ayır. Bu yan görevler ana yolu kilitlemez.

**N → Sefer → Köz hazırlığı** güncel durumu gösterir. Sürücüyü işlediğinde motorun etkin olduğunu doğrula. Bir görev tamamlandıktan sonra ekipmanını çıkarırsan veya inci harcarsan panel tekrar eksik gösterir. Dolu depo yalnızca gidişi karşılar. Dönüş için önceden yüklediğin inci kredisi ve çantandaki inciler sayılır. ME ağı ve sandıklar hesaba girmez. Her yönde 1.000 WE gerekir. İnişte Yakıt Toplama’yı kontrol et. Boş depoyu yeniden doldurmak temel verimde 10 milyon FE harcar.

**Üçlü kontrol** için parçaları gemide Curios'a tak. Karbon filtresini **Solunum**, ısıl astarı **İklim**, çekim çapasını **Saha** yuvasına yerleştir. Tam karbon filtresi Köz'de yoğun gazda bir dakika dayanır. Yedek filtre al.

![Üç koruma takılıyken 300 WE ve 14 eksik inci gösteren hazırlık ekranı](gorseller/tanik/koz-koruma-115.png)

![Köz uçuşunda dolu deponun yanında eksik olan 7 inci ve tükenmiş filtre](gorseller/tanik/koz-hazirlik.png)

Köz’e indiğinde aynı panel yalnız dönüşü hesaplar. Yeryüzü’nde temel depoyla 300 WE ve yüklü kredi yoksa iki uçuş için toplam 14 inci gerekir. Depoyu 1.000 WE’ye doldurduğunda geriye yedi inci kalır. O yediyi önceden yüklediysen 700 WE üretim hakkın vardır ve yanında inci taşıman gerekmez.

- Döküm masası tıkanırsa önce ürünü al. Sadece 1–10 mB kalıntı varsa gemide boş kovayla eğilerek sağ tıkla. Kalıntı atılır. Kalıp korunur. Soğuyan döküm temizlenemez.

- Powah kablosu, küre ve çubuk kur. X 9 Y 110 Z −29 enerji düğümünü **Çıkış** olarak ayarla. Demir ve altını enerjili çeliğe çevir. Raw Replica ve kızıltaşı aynı kürede işleyebilirsin.
- Inscriber ile işlemci üret. Güç devresini, ME kartını ve örüntü kartını karıştırma. Tanımladığın cevheri gemiyle kaz. Bir yapının yanında tarama yap. Arşivde kaydı seçip kâğıtla L2 analizi yap.

### Elektronikten ilk sıçramaya

Yoğunlaştırmadan gelen iki faz kristalinin **birini çip için sakla**. Diğerini Elektronik tamamlandıktan sonra araştırma konsoluna ver. Üç araştırma aynı konsolu sırayla kullanır. Sonuçlar çantana gelir.

| Araştırma | Girdi | Süre | Temel FE | Çıktı |
| --- | --- | ---: | ---: | --- |
| Warp kararlılığı | 1 faz kristali | 15 dk | 1.000.000 | Warp merceği |
| Gezegensel motor | Warp merceği | 20 dk | 2.000.000 | Gezegensel sürücü anahtarı |
| Köz hesabı | Hasarlı seyir kartı | 30 dk | 3.000.000 | Köz • Onarılmış seyir kartı |

Bu üç işlem toplam **65 dakika** sürer. Aradaki üretim ve enerji kesintileri bu süreye eklenir. Konsoldan uzaklaşabilirsin. Motor araştırılırken stabilizatör için dört obsidyen, iki elmas, iki ametist parçası ve bir Warp kapasitörü hazırla. Kapasitöre dört altın, iki kuvars, iki Ender incisi ve bir FE depolama hücresi gider.

Elektronik araştırmasında harcadığın ilk işlemciden sonra aşağıdaki malzemeleri ayır. Kürede üç işlemle altı çelik alabilirsin.

| Parça | Enerjili çelik | Mantık işlemcisi | Fluix kristali | Diğer malzemeler |
|---|---:|---:|---:|---|
| Gezegensel sürücü | 3 | 2 | 2 | Motor anahtarı, stabilizatör |
| Köz çipi | 2 | 2 | 1 | Örüntü kartı, hesap verisi, faz kristali, otomasyon kartı |
| **Toplam** | **5** | **4** | **3** | |

- Gezegensel sürücüyü üretip motor matrisinde **Yükseltmeler → Gezegen → boş yuva → Kalıcı işle** yolunu izle. İşlemden sonra [motor ekranında](gorseller/tanik/gezegen-surucusu-115.png) **Gezegensel sürücü** ve **Gezegen 1/1** yazılarını kontrol et. Üstteki yüzde, tüm modül yuvalarının doluluk oranıdır. Eski oda düzenini kullanıyorsan sürücüyü yerleştir, tara ve bütünleştir.
- Köz hesabı başlamıyorsa L2 yapı analizini, Örüntü araştırmasını, ilk kazımı, ayrıştırıcıyı, ME terminalini ve İstasyon 11’in S4 ısı eğrisini kontrol et. Hasarlı seyir kartını **araştırma konsoluna** ver. Seyir arşivine girecek olan eşya, bu araştırmanın çıktısıyla üreteceğin çip.
- Çipi kaydettiğin hâlde görev kitabı geride kaldıysa Replikasyon sayfasını kontrol et. Standart köprüde önce terminale (X −12 Y 129 Z −2), sonra açıkta kalan madde borusuna (X −13 Y 128 Z 2), ardından metal tankına (X −9 Y 125 Z 5) sağ tıkla. Daha önce tamamladığın adımlar sırayla işlenir. Yeni cihaz ya da çip üretmen gerekmez.
- Motor ve Köz araştırmaları sürerken [Warp üretimini](11_Warp.md) kontrol et. Yakıt Toplama açıkken 300 WE’ye kadar FE yeter. 300’den 1.000 WE’ye çıkmak için 7 Ender incisi ve temel verimde 7.000.000 FE gerekir. Bu bedel araştırma bütçesine eklenir. Gemiden ayrılmadan önce WE dolumunu kontrol et.
- Stabilizatördeki Warp kapasitörü için 2, ilk dolum için 7 inci ayır. Dokuz inciyi alternatif tarifle üretmek için 18 lapis, 18 ametist parçası ve 9 altın külçesi gerekir. Dönüş için 7 inci daha ayır. Toplam 16 inciyi üretmek için 32 lapis, 32 ametist ve 16 altın gerekir. Ark reaktörü yakıtsız çalışır. **Gidiş için dolu bir depo dönüşü karşılamaz.**
- Köz hesabı bitince [İlk sıçrama hesabı](21_Tanik_Sefer.md) bölümündeki tarifle çipi üretip kaydet. El frenini bırakıp **N → Sefer → Köz** ile uç. Geminin dış kapısı hedefe bağlandığında inebilirsin.

Köz’de doğal çekim 1,25 g, ilk çekim çapasıyla 1,12 g olur. [İlk numune için](21_Tanik_Sefer.md#közde-ilk-numune) kumu aldıktan sonra yüksek ve açık bir yere çık.

![Köz’de ilk iniş. Vizörde 1,25 g ve iki metre ilerideki gemi görünüyor.](gorseller/tanik/koz-ilk-inis.png)

## Void Miner

**Köz’e indikten sonra** Immersive Engineering çelik levhası ve PneumaticCraft baskılı devresi üret. Örüntü kartını ayır. Teknoloji grubundaki **Void Miner • Madde Özleri** sayfası isteğe bağlıdır. İlk gezegen değişimi için madenci gerekmez.

1. Rubetine Miner, 20 Rubetine Frame ve 9 Glass Panel hazırla. Görevdeki parçaya tıklayarak JEI tarifini aç.
2. Yüzeyde denetleyicinin altına ana kayaya veya boşluğa kadar açık bir kuyu hazırla. Boş elle eğilerek denetleyiciye sağ tıkla ve ön izlemeye göre parçaları yerleştir. İlk kademe 300 FE/t tüketir. Yükseltmesiz bir çevrim 1.000 tick, normal hızda 50 saniyedir.
3. Özleri topla. Gemideki Disintegrator’a ver, ağ bağlantısını ve boş tank kapasitesini kontrol et. Özler çipe taranamaz. Kristal yükseltmeleri için bir kısmını sakla.
4. Bir sonraki kristal, mevcut kademede çıkabilen özlerle üretilir. Eski denetleyiciyi yükseltme tarifine koy. Yeni boyuta göre çerçeveleri de yükselt.

| İlk kademe | Eklenen öz | Ayrıştırıcıda bir özün değeri | Gereken ilk iniş |
|---|---|---|---|
| 1 • Rubetine | Toprak / Metal | 4 Earth / 2 Metallic | Köz |
| 2 • Aurantium | Organik | 3 Organic | Köz |
| 3 • Citrinetine | Canlı | 2 Living | Köz |
| 4 • Verdium | Değerli | 1 Precious | Köz |
| 5 • Azurine | Nether | 1 Nether | Kırağı |
| 6 • Caerium | Ender | 1 Ender | Kırağı |
| 7 • Amethystine | Kuantum | 1 Quantum | Arşiv |
| 8 • Rosarium | Önceki sekiz tür | Aynı değerler | Yarık |
| 9 • Ultimate | Önceki sekiz tür | Aynı değerler | Yankı |

Üst kademeler alt kademelerin özlerini de çıkarabilir. Madenci Overworld, Nether, End ve beş sefer dünyasında çalışır. Gemi iç boyutu bu listeye dahil değildir.

## Genişletme

Hayatta kalmada Elektronik araştırması ve ilgili gezegene **geminin inişi** gerekir. Bedel ana envanterden ve geminin kullanılabilir enerjisinden ödenir. Yeni hazır kurtarma odaları listelenmez. Eski kayıtların yerleşmiş blokları otomatik sökülmez.

| Boyut | İlk iniş | FE | WE | Enerjili çelik | Bakır | Kızıltaş |
|---|---|---:|---:|---:|---:|---:|
| Koridor veya merdiven | Köz | 100.000 | 25 | 16 | 8 | 4 |
| Küçük | Köz | 1.000.000 | 150 | 64 | 32 | 16 |
| Orta | Kırağı | 5.000.000 | 500 | 128 | 64 | 32 |
| Büyük | Arşiv | 25.000.000 | 1.500 | 192 | 96 | 48 |
| En büyük | Yarık | 100.000.000 | 5.000 | 256 | 128 | 64 |

[Oyuncu rehberi](19_Oyuncu_Rehberi.md) · [Bilinen sınırlar](Known%20Issues.md)
