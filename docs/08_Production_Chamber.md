# Dökümhane • Productive Metalworks

Reaktör odasında malzemelerini hazırladığın yedi parçayı Multi Builder Tool bir araya getirir. Gerektiğinde elle de kurabilirsin. Önce [Metalürji](20_Chapter_1_Kurtarma.md) araştırmasını tamamla.

## Kurulum ve yükseltme

1. Bakım fıçısından aleti, iki bakım parçasını, kalıbı ve döküm konsolunu al. Aşağıdaki yedi bloğu üret. Tümü ana envanterde ya da hızlı erişim çubuğunda olmalı.
2. Alet ana eldeyken havaya eğilerek sağ tıkla. **Yapı seç → Productive Metalworks → Gemi Dökümhanesi** yolunu izle. Aramada `productive` de yazabilirsin. Aleti kullanırken ön izlemeye bak. Isıtıcıyı X 3 Y 109 Z −30 zemin bloğunun üstüne getir ve sağ tıkla. Yedi parça oyuncunun çantasından alınır. Eksik parça, engel ya da araştırma kilidi varsa ödeme yapılmaz. Seçim yoksa aynı zemine eğilerek sağ tıklamak eski hızlı kurulumu çalıştırır. Hızlı kurulumda musluk kuzeye bakar.
3. Paneli en fazla 10 blok uzağa, kontrolcünün en fazla iki blok altına veya üstüne yerleştir. En yakın bağlı hazne kullanılır. Kontrolcünün yapıyı tanıması birkaç saniye sürebilir.
4. Elektronik araştırmasından sonra ikinci, Köz’e indikten sonra üçüncü kat açılır. İşin bitmesini bekle. Dört Black Fire Bricks alıp aletle eğilerek haznenin kontrolcüsüne sağ tıkla. Var olan alt kat yerinde kalır.

## En küçük sıvı yakıtlı hazne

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

1. JEI’de `@productivemetalworks` ara. Kil ve kumdan Fire Clay yapıp pişir. Siyah kontrolcünün ortasına bir bakım parçası koy. İkinci parçayı bobine ayır.
2. Bobinin üstündeki tek hücreyi boş bırak. Kontrolcü bağlanınca turuncu panelde **Hazne hacmi 1** görünür. Tanınması birkaç saniye sürebilir. Önce lavı tanka koy.
3. **Kalıp** için fıçıdaki Ingot Cast’i masaya koy. Yedeğini sekiz tuğla ile ortadaki bir kil topundan üret.
4. Analizli ham demiri istasyon girdisine koyup **PMW’ye gönder** düğmesine bas. Bir tıklama bir ham metal aktarır. Ücret 500 FE, Besleme hattı ile 450 FE, Kapalı döküm ile 400 FE. Gönderdikten sonra paneli kapatabilirsin.
5. Bir ham demir 180 mB sıvı verir. Musluğu aç. Külçe soğuyunca panelin girdisini boşalt ve **Külçeyi al** düğmesine bas. Ürünü çantana taşı. İkinci 90 mB için tekrarla. İlk döküm görevini panelden teslim alarak bitir.

**Sorun giderme.** Tank dolu, hazne bağlı ve masa kalıplı olmalı. Musluk ile masa aynı düşey çizgide ve musluk doğru tahliyede olmalı. Metal türü ile ziyaret edilmiş saha analizi eşleşmeli. Diğer metallerin verimi ve gereken sıcaklık PMW tarifine bağlıdır. Eski yüksek fırınlar içeride kalabilir.
