# Dökümhane • Productive Metalworks

Gemi paneli, atölyedeki gerçek eritme haznesine malzeme gönderir ve masadan soğuyan külçeyi alır. Kontrolcü, yakıt ve döküm masası **oyuncunun kurduğu makinelerdir**. Mevcut bir odada da aynı adımları izleyebilirsin.

## En küçük sıvı yakıtlı hazne

[Metal araştırması ve ARS ücretini](20_Chapter_1_Kurtarma.md) tamamla. Kapalı konsol bölmesinin **dışındaki** atölyede yer seç. En yakın PMW kontrolcüsü merkez konsoldan en fazla **10 blok**, düşeyde en fazla 2 blok uzakta olsun. İki kontrolcü kullanıyorsan yakın olanı bağlanır.

Aşağıdaki çizimde her harf bir blok, nokta boşluktur. İki katın ortası aynı hizadadır. Tahliye kuzeye bakıyor.

```text
       Zemin               Bir üst kat
       . M .               . U .
       . . .               . D .
       . B .               T . K
       . . .               . A .
```

| İşaret | JEI adı | İşlev |
|---|---|---|
| B | Liquid Heating Coil | Isı tabanı |
| M | Casting Table | Kalıbı ve külçeyi tutan masa |
| U | Foundry Tap | Tahliyeye takılan, masanın üstündeki musluk |
| D | Black Foundry Drain | Musluğa bakan tahliye |
| K | Black Foundry Controller | Doğuya bakan kontrolcü |
| T | Black Foundry Tank | Batıya bakan lav tankı |
| A | Black Fire Bricks | Arka duvar |

1. JEI’de `@productivemetalworks` ara. Kil ve kumdan Fire Clay yapıp pişir. Üç ana gövdenin her birine sekizer ateş tuğlası ayır. Yüksek fırını siyah kontrolcünün tarifinde kullan.
2. Bobinin üstündeki tek hücreyi boş bırak. Kontrolcü bağlanınca turuncu panelde **Hazne hacmi 1** görünür. Tanınması birkaç saniye sürebilir. Önce lavı tanka koy.
3. **Kalıp** için masaya bir demir külçesi yerleştir. Dört Mekanism çelik külçesini doğrudan PMW kontrolcüsünde sırayla erit. 360 mB çelik biriktiğinde musluğu aç. Soğumayı bekle. Ingot Cast kalıbını çantana al ve tekrar masaya koy.
4. Analizli ham demiri istasyon girdisine koyup **PMW’ye gönder** düğmesine bas. Bir tıklama bir ham metal aktarır. Ücret 500 FE, Besleme hattı ile 450 FE, Kapalı döküm ile 400 FE. Gönderdikten sonra paneli kapatabilirsin.
5. Bir ham demir 180 mB sıvı verir. Musluğu aç. Külçe soğuyunca panelin girdisini boşalt ve **Külçeyi al** düğmesine bas. Ürünü çantana taşı. İkinci 90 mB için tekrarla. İlk döküm görevini panelden teslim alarak bitir.

**Sorun giderme.** Tank dolu, hazne bağlı ve masa kalıplı olmalı. Musluk ile masa aynı düşey çizgide ve musluk doğru tahliyede olmalı. Metal türü ile ziyaret edilmiş saha analizi eşleşmeli. Diğer metallerin verimi ve gereken sıcaklık PMW tarifine bağlıdır. Eski yüksek fırınlar içeride kalabilir.

## İlerideki istasyonlar için tasarım notları

## Amaç

Production Chamber, tek blokluk sihirli makine yerine gemiye fiziksel olarak yerleştirilen uzmanlaşmış üretim odasıdır. Oda kontrolcüsü, yapı bileşenleri, enerji/ağ bağlantıları ve araştırma aşaması birlikte geçerlilik oluşturur.

## Mevcut altyapı

- NewWorldCore oda kontrolcüleri ve kapalı oda/matrix modeli
- Gemi FE/eşya/sıvı/gaz ağı
- Custom Machinery ve Ars/EMI/Mekanism/PneumaticCraft entegrasyonları
- KubeJS ile tarif ve bilgi kapısı düzenleme imkânı
- Building Gadgets/WorldEdit şemalarıyla modüler oda üretimi

## Hedef oda modeli

1. Oyuncu ilgili teknolojiyi araştırır.
2. Standart bağlantı ölçülerine uygun oda kurar.
3. Controller gerekli modülleri ve sınırları tarar.
4. Oda gemi ağına bağlanır.
5. Üretim yalnız geçerli yapı, yeterli enerji ve doğru girdilerle çalışır.

## Mk gelişimi

- **Mk-I:** tek işlem ailesi, sınırlı hız ve basit I/O
- **Mk-II:** daha iyi enerji verimi, paralel işlem veya ek sıvı/gaz kanalları
- **Mk-III:** ileri malzemeler, akıllı yönlendirme ve gemi telemetrisi

## Tasarım sınırları

- Oda dekoratif kabuktan ibaret olmamalıdır.
- Her mod için ayrı oda açmak yerine üretim işlevi esas alınmalıdır.
- Oda söküldüğünde kalıcı verinin ve ağ bağlantılarının güvenli kapanması gerekir.
- Nihai tarifler araştırma sistemi tamamlanmadan “bitmiş” kabul edilmez.

## Sıradaki iş

İlk metal kataloğunun uzun oyun maliyetleri ve izin kontrolleri tamamlandıktan sonra otomasyon ve yeni oda şablonları değerlendirilecek.
