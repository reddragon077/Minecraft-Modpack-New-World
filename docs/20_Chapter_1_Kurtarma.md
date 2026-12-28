# 01 • Kurtarma

**Hedefin gemini çalıştırmak, bir yapının kaydını çözmek ve sahadan çıkardığın bir metali üretim ağına bağlamak.** Sonunda seyir arşivine geri döneceksin. Bu rehber Minecraft 1.21.1, NeoForge 21.1.268 ve NewWorldCore 0.5.77.0 için.

## İlk beş dakika

1. **Yeni bir hayatta kalma dünyası aç.** Create kaldırıldığı için eski kayıtları orijinal kopyalarıyla açıp kaydetme.
2. Gemide **`/sefer beceri`** ile Nabız seç. **`/sefer inis`** ile çık. Odun bul, dört tahtadan çalışma masası yap ve **`/sefer don`** ile geri dön. Ağaç yoksa ilk dönüş görevinden dört kütük al. Otomatik dönüş ve rotalar için [Sefer rehberi](21_Tanik_Sefer.md).
3. Envanterde FTB Quests simgesini aç. **01 • Kurtarma** içinde 72 ana, 28 yan görev var. Elmas görevler sunucu kaydı, kareler isteğe bağlı deneyler. `/nw1` araştırmalarını gösterir.
4. Kontrollerden **Player Ship Interface** tuşunu ata. Tarif görüntüleyicide `@newworldcore`, `@kubejs`, `@newworldnetwork` ve `@dwm` ara. Tarif ve kullanım tuşlarını kontrol et. Laboratuvarda basılan kartların işlemi eşyanın açıklamasında yer alır.

## İlk gece ve yedek kapsül

Fırın kur. Demir, bakır, altın, kızıltaş, kömür ve cam topla. Ham demir ve ham bakırdan birkaç örneği eritmeden sakla. Ametist jeodunda tam büyümüş kümeleri kır. İki bakır ve bir ametistle dürbün yap.

- **Kuvars** için Nether'a gidebilirsin. Yüzeyde dört kum, dört cam ve bir ametistten iki kuvars numunesi yapıp yüksek fırında pişirebilirsin. Karşılaştırıcı ile gözlemci için birer kuvars gerekir.
- **Ender incisi** için Enderman avlayabilir veya iki lapis, iki ametist ve bir altın külçesi kullanabilirsin.
- **İlk gemi zaten senin.** Kapsül ve boş anahtar yalnızca yedek planıdır. Aktif geminin yanına ikinci kapsül yerleştirme. İlk sistemler köprüde, FE ve Warp alt kattadır.
- **Yalnız gemisiz eski kayıtlar için** kapsülü açık alanda düz zemine koy, girişini boş bırak. Anahtarla eşleştir, kilidi ve kapıyı aç. İçeri girince birkaç saniye bekle. Bağlantı satırında **ON BOARD** görmelisin. İlk sistemler köprüde, FE ve motor odaları alt kattadır.

## Geminin üç yeni odası

Girişin yanındaki ARS panelinde **Rooms → New World → 01 • Kurtarma** yolunu kullan. Önce laboratuvarı seç. Odanın arka panelinden zinciri uzatabilirsin. Şablon kabuğu hazırlar. Makine ve fırınları sen üretirsin. Odayı sökmeden önce makineleri ve eşyaları al.

| Oda | Merkezdeki ışığın üstüne koy | İçeri girdikten sonra |
|---|---|---|
| Turkuaz • Saha laboratuvarı | Saha laboratuvarı konsolu | Kapı kapandıktan sonra boş elle sağ tıkla. Ardından bir bakır külçesi kullan. |
| Mavi • Seyir arşivi | Seyir arşivi | Seçili saha yapısını önce kâğıt, sonra ametistle incele. Finalde hücreyi burada göstereceksin. |
| Turuncu • Dökümhane | Production Chamber Controller | Kontrolcünün arkasındaki iç zemine ayrıca en az bir yüksek fırın yerleştir. |

**Kendi tasarımın da çalışır.** Kendi geminde dıştan 5 × 4 × 5, içten 3 × 2 × 3 kapalı bölüm kur. Taban, duvar ve tavan tam blok olsun. Duvarın ortasında tek demir kapı kullan. Düğmeleri iki yöne koy. Konsol alt iç katın merkezindedir. İçeriyi boş tut. Taş düğmelere ve sadece dökümhanede alt katta 1–3 yüksek fırına izin var. İşlem için ana elini kullan, eğilme ve bir envanter yuvası boş bırak.

## Araştırma ağacı ve enerji

Gemi FE'si ile uçuşta kullanılan WE ayrı. Laboratuvara kömür veya odun kömürü verirsen **12.000 FE** yüklenir. Depoda bu kadar yer yoksa yakıt sende kalır. FE I/O uyarısı alırsan alt kattaki FE odasında depo ve I/O'yu kontrol et, **SCAN → INTEGRATE** yap. Acil enerji payının üstünde yeterli FE olmalı.

Her satır tek bir girdinin laboratuvardaki karşılığını gösterir. İhtiyacın oldukça aynı deneyi yeniden yap.

| Araştırma | Ön koşul ve ana eldeki girdi | Çıktı | FE | Başlıca kullanım |
|---|---|---|---:|---|
| I • Güç | Hazır oda + bakır külçesi | 4 güç devresi | 1.000 | Infuser, erken Oritech, bilgisayar, gemi ağı |
| II • Metal | Güç + yerinde doğruladığın yatağın ham metali | 3 döküm kalıbı | 3.000 | Dökümhane, Raw Replica alternatifi |
| III • ME | Metal + Basic Control Circuit | 6 ME bağlantı kartı | 5.000 | Inscriber, ME Drive, Terminal, alternatif kalıplar |
| IV • Örüntü | Metal + kızıltaş | 4 tanımlama kartı | 3.000 | Identification Chamber, Mining Module, Replication Terminal |
| V • Otomasyon | ME ve ilk döküm + Logic Processor | 6 otomasyon kartı | 8.000 | Pity Machine Frame, Stellar Fabricator, otomatik üretim, Replicator Motor |
| VI • Sentez | Örüntü, otomasyon ve Mining kazımı + Fluix Crystal | 4 sentez kartı | 10.000 | Replicator, Digital Miner, Ore Laser Base |

ME ve örüntü dallarını dilediğin sırada ilerletebilirsin. Güç devresi her makineye enerji sağlamaz. Dış makineler için bir jeneratör kurman gerekir.

## Bir yapı ve bir metal bul

1. Köprüde **Structure Radar** ile aday ara. `UNKNOWN STRUCTURE` uzaktan alınan bir sinyal olabilir. Dışarıda yapıya 48 blok yaklaş, **STRUCTURE SURVEY** yap. **DISCOVERIES** içinde yerinde doğrulanan `FIELD` yapısına **TARGET** ver. Hedef seçmek uçuş başlatmaz.
2. Hedefi değiştirmeden arşivde kâğıt kullan. L1 → L2 geçişi 2.000 FE tutar. Aynı hedefte ametist parçası L2 → L3 için 6.000 FE harcar. Aynı seviyeyi tekrar istemek ücretsizdir.
3. **Geology** taramasında başlangıç için demir veya bakır seç. Dışarıda yataktan en fazla 48 blok yatay ve 128 blok dikey uzaklıkta **Geological Survey** başlat. Normal hızda dört saniye bekle. Kaydın ziyaret edilmiş ve analizli olduğunu kontrol et.
4. Laboratuvara aynı tür ham metali getir, kalıp bas. Bir kalıp, iki yüksek fırın, FE I/O, Ship Computer Link, demir ve kızıltaşla kontrolcüyü üret. **Odada kullanmak için üçüncü bir yüksek fırın gerekli.** İlk dökümde bir ham metal 4.000 FE ile iki külçeye dönüşür. [11 metal ve yükseltmeler](08_Production_Chamber.md).

## Güçten ME ağına

- Osmiyum erit. Heat Generator'ı önce doğrudan Metallurgic Infuser'a bağla. Kızıltaşla osmiyumdan Basic Control Circuit, demirden Infused Alloy yap. İnfüzyon türünü değiştirirken hazneyi kontrol et. Kömürle demiri iki kez işle ve çelik tozunu erit.
- Basic Universal Cable ve FE Node Module üret. Ship Network Configurator ile yön ve kanalı ayarlayabilirsin.
- Laboratuvarda ME kartlarını bas. Charger'a FE ver. Certus için göktaşı ara veya ME kartı, iki kuvars ve iki ametist kullan. Yüklü Certus, kızıltaş ve Nether kuvarsını birlikte suya atarak Fluix elde et.
- Inscriber kur. Dört baskı kalıbını göktaşından çıkarabilir veya ME kartı, demir ve ilgili malzemeyle yapabilirsin. Certus tozunu eritip silikon elde et. Basılı mantık devresi, kızıltaş ve basılı silikondan Logic Processor üret. Engineering Processor için elmas kullan.
- ME Drive, Energy Acceptor, kablo ve ME Terminal bağla. İlk küçük ağını sekiz kanal içinde tut. **1k ME Item Storage Cell** tak, bir eşya sakla ve geri al. Finalde hücreyi çıkarıp arşive götüreceksin.

## Örüntüden ilk kazıma

1. Tanımlama kartlarını bas. Replica cevheri bul veya kalıp, iki bakır ve iki kızıltaşla altı Raw Replica yapıp erit.
2. Memory Chip ve Chip Storage üret. **Çip deposunu köprüde Mining Module yakınında tut.** Arama mesafesi yatayda 64, dikeyde 24 blok. Uzaktaki ARS odasına yerleştirirsen modül çipi göremeyebilir.
3. Çipi depoya tak. Matter Network Pipe ile Identification Chamber'ı bağla ve enerji ver. Ham demir veya bakır örüntüsünü tamamla. Yeterli örnek kullan. Sadece izinli doğal kaynaklar öğrenilebilir.
4. Dış gövde tanınan cevherin bulunduğu bölgede ve el freni çekili olsun. Mining Terminal'de tarama ve kazımı başlat. Collection Buffer'da yer bırak. **MINED RESOURCES** arttığında gemide birkaç saniye bekle. Başarım gelene kadar yeni tarama açma.

## İlk sinyal

İlk döküm ve ME araştırmasından sonra otomasyon kartlarını bas. Pity Machine Frame üret. Holotablet'i Stellar Fabricator için kullanabilirsin. Kaybolursa kitap, cam, altı bakır ve kızıltaşla tekrar yap.

Kazım ve otomasyon tamamlanınca laboratuvarda Fluix kullan. Disintegrator, Matter Tank, Replicator Motor, Replicator ve Replication Terminal'i aynı ağa bağla. FE ve uygun Matter sağlayıp öğrendiğin ham metali iste.

**Ana teknoloji görevlerini bitirip seyir arşivine 1k ME eşya hücresiyle sağ tıkla.** Hücre sende kalır. FTB Quests üzerinden ilk sinyal ödülünü al. [Infinity V ile Yankı yolculuğu](21_Tanik_Sefer.md) artık araştırma açısından mümkün. Basınçlı hava, kimyasal ve Matter hücreleri, kablosuz erişim ve ileri madenci gibi yan görevler finali engellemez.

## Takılırsan

| Belirti | İlk kontrol |
|---|---|
| FTB görev zinciri bekliyor | Önceki bağlantılı görevleri ve Başarımlar ekranını kontrol et. Eşya görevlerinde doğru parçayı envanterine al. Makineyi çalıştırma adımları uygulama önerileridir. |
| Konsol kapalı oda istiyor | Demir kapının kapanmasını bekle. Merkez, tavan ve iç boşluğu kontrol et. İçerideki meşale veya fazladan bir blok odayı bozabilir. |
| Metal kabul edilmiyor | Yatak türü ve ham eşya aynı olmalı. Radarda bulunmuş bir aday için yerinde Geological Survey yap. |
| Arşiv hedef bulamıyor | Geology yerine ziyaret edilmiş bir FIELD yapısını seçip TARGET ver. |
| Kazım başlamıyor | Çipteki örüntüyü, dış gövdenin konumunu, el frenini, FE rezervini ve boş tür yuvasını kontrol et. |

[Panel ve rota rehberi](19_Oyuncu_Rehberi.md) · [Bilinen sınırlar](Known%20Issues.md) · [AE2 eklentileri ve profil ayarları](maintenance/2026-12-27-ae2.md)
