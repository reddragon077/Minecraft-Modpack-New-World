# Yaşam güvertesi · Yapı denemesi

Minecraft Java 1.21.1 · NeoForge 21.1.268 · New World Casting .87

Bu veri paketi yalnızca beş yapı şablonu içerir. Normal gemiyi, ARS listesini, görevleri veya tarifleri değiştirmez. Oda tasarımları onaylanana kadar bunları ayrı bir yaratıcı dünyada deniyoruz.

## Yerleştirme

1. New World profilinde komutları açık, boş bir yaratıcı test dünyası oluştur. Dünyadan çık.
2. [nw_yasam](../structures/nw_yasam) klasörünü, içindeki `pack.mcmeta` ve `data` birlikte kalacak şekilde test dünyasının `datapacks` klasörüne kopyala. Dosyanın göreli yolu `datapacks/nw_yasam/pack.mcmeta` olmalı.
3. Dünyayı tekrar aç. Önündeki alan boşken kuzeye bak. Bu komut 15 × 15 blokluk alandaki döşemeyi ve üzerindeki dört katı değiştirebilir. **Mevcut gemide veya ana kayıtta çalıştırma.**

```mcfunction
/place template nw_yasam:guverte ~-7 ~-1 ~-14
```

Giriş güneyde. Üç blok genişliğindeki koridor kuzeye uzanır. Dış ölçüler 15 × 15 blok, yükseklik 5 bloktur. Oyuncu ilk iki bölümün arasından başlar.

| Konum | Bölüm | Kurulu parçalardan örnekler |
|---|---|---|
| Girişte sol | Mutfak | Industrial Hellscape evye ve çekmece, Supplementaries yemek sepeti, tütsü fırını |
| Girişte sağ | Arındırma | İki ızgara, tavanda iki boş dağıtıcı, sarı eşik, kol ve iki Celestech tankı |
| İleride sol | Revir | Industrial Hellscape ameliyat masası, gösterge, serum askısı ve ilk yardım kutusu |
| İleride sağ | Hidroponik | Dört Industrial Foregoing yetiştirme tepsisi, havuç, buğday, pancar ve patates, Celestech pompa ve tankları |

## Tek tek yerleştirme

Her biri 7 × 7 blokluk tabana ve 5 blok yüksekliğe sahip. Aşağıdaki her komut için ayrı boş bir alan seç. Mutfağı ve reviri görmek için batıya, diğer ikisi için doğuya bak.

```mcfunction
/place template nw_yasam:mutfak ~-8 ~-1 ~-3
/place template nw_yasam:arindirma ~2 ~-1 ~-3
/place template nw_yasam:hidroponik ~2 ~-1 ~-3
/place template nw_yasam:revir ~-8 ~-1 ~-3
```

## Tasarım sınırları

- Yarı biyonik karakter için uyku, yorgunluk sayacı ve yatakhane planlanmıyor. Revirdeki masa muayene için. Monitör kendi animasyonunu oynatıyor.
- Fidanlıkta yalnız dört tepsi var. Büyük tarım gezegen istasyonlarına ayrılacak. Ürünler yerleşimi görmek için önceden kondu.
- Bu denemede pompa, su ve FE hatları birbirine bağlı değil. Zırh temizliği, beslenme önerileri ve tedavi henüz uygulanmadı.
- Sonraki kontrolde iki oyuncunun ızgaraya yan yana sığmasını, koridor geçişini, mutfak tezgâhına erişimi ve fidanlıktaki arka sıraya ulaşmayı değerlendir. Ana geminin yerleşimi için ayrıca ölçü kontrolü gerekir.
