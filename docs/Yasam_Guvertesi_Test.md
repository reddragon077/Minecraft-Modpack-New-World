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

## Araştırma ve geliştirme

**Tasarım önerisi.** Dört odalı önizleme ve .87 sürümündeki makineler değişmedi. Gemiye özgü cihazların blokları, modelleri, ekranları ve çalışma mantığı NewWorldCore'a taşınacak. Oyuncuların kurduğu AE2 ve diğer mod makineleri kendi işlevlerini koruyacak.

- **Revir.** Mekanik tarayıcı yalnızca muayenede çalışır. Zırh görüntüsünde ilgili parçayı işaretler. Tarama bitince görüntü söner ve kol tavana döner. Uyku gerektirmez.
- **Numune tarayıcı.** Sol çekmeceye malzeme konur. Hazne, örneği ve taramanın ilerlemesini gösterir. Sağ panelden araştırma seçilir. Yeni görsel düzen mevcut araştırma, süre ve FE kurallarını kullanır.
- **Donanım tezgâhı.** Araştırmaya uygun devre kartı ile sefer aleti takılır. Alet üzerindeki özel ad ve büyüler korunur. Mevcut kartlar sırasıyla güç, ME bağlantısı ve sentezdir.

### Yerleşim denemesi

Ölçüler [ARS laboratuvarı](../kubejs/data/dwm/structure/tardis/ars/rooms/new_world/recovery/laboratory.nbt) için yereldir. Başlangıç gemisinin köprü yanındaki alanı ayrıca ölçülmeli. Her iki makine için önerilen taban 3 × 2 blok, yükseklik 2 blok.

| Makine | X | Y | Z | Mevcut durum |
|---|---|---|---|---|
| Tarayıcı | 11–12 | 1–2 | 5–7 | Araştırma konsolu ve 11 hava bloğu. Kapının önündeki X 10 sırası korunur. |
| Tezgâh | 1–2 | 1–2 | 8–10 | 12 hava bloğu. Üç çalışma masası ve duvar paneli yerinde kalır. |

Ana geçiş X 6–8 arasında kalır. Eski odaları tanıyan `RecoveryRooms.checkRoom` bölme içinde merkez dışında hava ve düğme bekler. İki düzeni de tanıyacak uyumluluk kontrolü, çok oyunculu kullanım ve eski dünyada envanter koruması oyun içinde henüz denenmedi. Başlangıçtaki tek konsoldan yeni düzene geçiş ilk araştırmayı veya ilk sıçramayı kilitlememeli.

### CelesTech sınırı

.87'de ilk Köz hesabında doğrudan CelesTech şartı bulunmuyor. Ancak Holotablet, Stellar Fabricator tarifinin girdisi. “Yörünge atölyesi” görevi hem görev kitabında “İlk sinyal”in hem de seyir arşivindeki 1k ME hücresi doğrulamasının önkoşulu. “İlk sinyal” Yankı rotasında aranıyor.

Öneri, bu zinciri isteğe bağlı yan görevlere taşımak. Bunun için görev üreticisi, FTB önkoşulları ve arşiv kontrolü birlikte ele alınmalı. Eski görev kimlikleri ve kazanılmış ilerleme korunmalı. Modu kurulu bırakmak, eksik modla başlatma desteği sağlandığı anlamına gelmez. Önizlemedeki dört tank ve pompa da CelesTech'ten geliyor.
