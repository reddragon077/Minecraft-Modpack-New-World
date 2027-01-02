# Dökümhane • Productive Metalworks

Reaktör odasında malzemelerini hazırladığın yedi parçayı Multi Builder Tool bir araya getirir. Gerektiğinde elle de kurabilirsin. Önce [Metalürji](20_Chapter_1_Kurtarma.md) araştırmasını tamamla.

## İlk döküm için malzemeler

- Bir demir veya bakır yatağını yerinde doğrula. Eşleşen ham metalin birini Metalürjiye ver. Bir tane de eritmek için ayır.
- **15 kil bloğu ve 45 kum** topla. Sadece döküm için 14 kil bloğu yeter ama 56 kil topunun 55’i harca gider. Fazladan bir blok kazarsan [Powah macunu](20_Chapter_1_Kurtarma.md#küreye-güç-verme) için iki kil topu ayırabilirsin. Metalürji bitince 55 kil topu ve 44 kumla 11 parti harç yap. Çıkan 44 ateş kilinin 41’ini pişir. Kalan bir kumu tank için cama dönüştür.
- **37 ateş tuğlasını** tekli tut. Kontrolcü, tank ve tahliyeye sekizer, masaya yedi, musluğa ve ısıtıcıya üçer tane gider. Diğer dört tuğlayı 2×2 diz. Çıkan dört siyah ateş tuğlası bloğundan birini kurulumda kullan ve üçünü sakla.
- Isıtıcı için beş kırık taş getir. Fıçıdaki iki bakım parçasının birini ısıtıcıya, birini kontrolcüye ayır.

**Lav seferine çıkmadan önce** iki boş kova al. Su altında nefesin, vizördeki sefer süresinden önce tükenebilir. Derin bir mağarada lav bulursan sağlam bir zeminde durup iki ayrı kaynak bloğundan lav al. İlk kovayı yakıt tankına boşalt. İkinci kovayı Powah için gemide sakla. Lav ararken [Örüntü araştırmasını](20_Chapter_1_Kurtarma.md#araştırma-konsolu) da yürütebilirsin.

**Kayıp parçalar.** Yapı aletini, kalıbı ve bakım parçalarını lav ararken gemide bırak. Kovayı lavın kaynağından doldur. Bakım parçasını kaybettiysen çalışma masasında dört köşeye ham demir, üst ve alt ortaya ham bakır, sağa ve sola cam, merkeze kızıltaş koy. Bir bakım parçası çıkar. Bu yedek tarif ilk külçeden önce de çalışır. Kontrolcü ve ısıtıcı için yine Metalürji gerekir. Yapı aletini kaybettiysen aşağıdaki şemayı elle kurabilirsin.

## Kurulum ve yükseltme

1. Bakım fıçısından aleti, iki bakım parçasını ve külçe kalıbını al. Aşağıdaki yedi bloğu üret. Tümü ana envanterde ya da hızlı erişim çubuğunda olmalı.
2. Alet ana eldeyken havaya eğilerek sağ tıkla. **Yapı seç → Productive Metalworks → Gemi Dökümhanesi** yolunu izle. Aramada `productive` de yazabilirsin. Aleti kullanırken ön izlemeye bak. Isıtıcıyı X 3 Y 109 Z −30 zemin bloğunun üstüne getir ve sağ tıkla. Yedi parça oyuncunun çantasından alınır. Eksik parça, engel ya da araştırma kilidi varsa ödeme yapılmaz. Seçim yoksa aynı zemine eğilerek sağ tıklamak eski hızlı kurulumu çalıştırır. Hızlı kurulumda musluk kuzeye bakar.
3. **Yedi parça** görevi kurulumla ilerler. Elle kurduysan veya eski bir kayıt kullanıyorsan Metalürji araştırmasını tamamladıktan sonra çalışan **Black Foundry Controller** bloğuna sağ tıkla.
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
2. Bobinin üstündeki hücreyi boş bırak. Hazne tanınınca tanka lav doldur. Fıçıdaki **Ingot Cast** kalıbını musluğun altındaki masaya yerleştir. Kaybedersen sekiz tuğla ve bir kil topuyla yenileyebilirsin.
3. **Black Foundry Controller** bloğuna sağ tıklayıp hazneye ham demir veya ham bakır koy. Metalin erimesini bekle. Bu işlemde lav kullanılır. Gemiden ayrıca FE çekilmez.
4. Musluğu aç. Külçe tamamen soğuduğunda **masaya boş elle sağ tıkla**. İlk külçe görevini bu işlem tamamlar. Kalıp masada kalır. Kalan sıvı için musluğu tekrar aç.

[![Reaktör odasındaki küçük dökümhane](gorseller/essence/dokumhane.png)](Galeri.md)

**İlk dökümde ne görmelisin?** Önce tanka lav ver. Kontrolcüde ham metal simgesi kaybolup soldaki haznede sıvı göründüğünde musluğu aç. Masada “Soğutma” yazarken bekle. İlk külçeyi aldıktan sonra musluğu tekrar aç. Bir ham demirden iki demir külçesi, bir ham bakırdan iki bakır külçesi alabilirsin. İlk seferde iki metal için de aynı lav kovası yetti.

| Kalıpta soğuyan 90 mB demir | Külçeyi aldıktan sonra açılan görevler |
|---|---|
| [![Soğutma sırasında döküm masası](gorseller/tanik/saha-flowing.png)](gorseller/tanik/saha-flowing.png) | [![İlk külçe ve Demir dökümü](gorseller/tanik/saha-first.png)](gorseller/tanik/saha-first.png) |

**Musluğu açtığında külçe gelmiyorsa** üstteki bilgi kutusunu oku. Masa az önce boş olsa bile haznede metalin altında başka bir sıvı kalmış olabilir. Örneğin aşağıdaki masada 10 mB et sıvısı demirin akmasını engelliyor. Soğutma bittikten sonra varsa ürünü al. **Boş kovayla eğilip masaya sağ tıkla.** Bu işlem yalnızca 1–10 mB kalıntıyı temizler. Kalıp yerinde kalır. Temizlik mesajından sonra musluğu yeniden aç.

| Dökümü engelleyen 10 mB kalıntı | Temizlikten sonra aynı kalıp |
|---|---|
| [![Masada 10 mB et sıvısı](gorseller/tanik/dokum-kalinti.png)](gorseller/tanik/dokum-kalinti.png) | [![Boş kovayla temizlenmiş masa](gorseller/tanik/dokum-temiz.png)](gorseller/tanik/dokum-temiz.png) |

**Görev ilerlemiyorsa** kendi geminde olduğunu, Metalürji araştırmasını, haznenin duvarlarını ve musluğun tahliyeye bağlı olduğunu kontrol et. Masa doğrudan musluğun altında olmalı. Yalnızca kalıbı almak veya çantanda külçe taşımak sayılmaz. Farklı metallerin sıcaklıklarını ve verimlerini JEI’den kontrol edebilirsin.

**Eski kayıtlar** için ayrı döküm konsolu ve duvar paneli pasif olarak korunur. Bunları kullanman gerekmez. Döküm için harcadığın beceri puanları artık [araştırma maliyetini azaltır](20_Chapter_1_Kurtarma.md#araştırma-konsolu).
