# Gemi atölyesi

[Oyun içi galeri](../../docs/Galeri.md) · [Araştırma süreleri ve maliyetler](../../docs/20_Chapter_1_Kurtarma.md#araştırma-konsolu) · [Donanım tasarımları](../../docs/Gemi_Donanimi.md)

![Sol tarafta donanım tezgâhı, sağ tarafta numune tarayıcı](../../docs/gorseller/donanim/oyun-makineler.png)

İki makine de **3 blok genişliğinde, 2 blok derinliğinde, 2 blok yüksekliğinde**. Önlerinde oyuncunun duracağı bir sıra boş bırak. Ekranlar kendi geminde çalışır. Odayı, duvarı ve zemini kendin tasarlayabilirsin. Yakında bir oda kontrolcüsü gerekmez.

## WorldEdit ile deneme

1. WorldEdit kurulu New World .88 veya .89 profilinde bir **test kopyası** aç. Profil güncellemesiyle gelmediyse [tarayıcıyı](nw_sample_scanner.schem) ve [tezgâhı](nw_refit_arm.schem) `config/worldedit/schematics` içine koy.
2. Boş alanda **alt ön konsolun** gelmesini istediğin blokta dur. Makine kuzeye bakar, arkası güneye uzanır. İlk denemede güneye bakarak kur. Ön tarafta geri çıkabileceğin boşluk bırak.
3. Aşağıdaki iki komuttan **birini** çalıştır. İstersen yapıştırmadan önce `//rotate 90` ile döndür. `//paste -a` dolu blokları da değiştirebilir. Gerekirse hemen `//undo` kullan.
4. Ön sıradan geri çık. Üstteki üç parçadan birine veya alt ortadaki konsola boş elle sağ tıkla. Diğer makine için başka bir boş konuma geç.

| Makine | Komut | İşlev |
|---|---|---|
| Numune tarayıcı | `//schem load nw_sample_scanner` | Araştırma, tekrar baskı ve Warp katalizörü |
| Donanım tezgâhı | `//schem load nw_refit_arm` | Sefer aleti yükseltme ve zırh şarjı |

WorldEdit olmadan yaratıcı test için `/place template newworldcore:lab/sample_scanner` ve `/place template newworldcore:lab/refit_arm` da var. Bunların başlangıç noktası kuzeybatıdaki alt köşedir. Yalnızca boş test alanında kullan.

## Hayatta kalmada kurulum

İlk araştırmayı tek başına çalışan **Araştırma konsolu** ile yap. **Güç** araştırması beş yeni parçanın tarifini açar. JEI'den malzemeleri kontrol et. Gövde tarifi tek seferde sekiz adet verir. Her makinenin kendi konsolu gerekir.

| Önden bakış | Sol | Orta | Sağ |
|---|---|---|---|
| Üst sıra | Numune çekmecesi | Numune tarama başlığı veya Donanım kolu | TANIK işlem paneli |
| Alt sıra | Laboratuvar gövdesi | Araştırma konsolu | Laboratuvar gövdesi |

Arka iki sıranın altı bloğu da laboratuvar gövdesi. Ön üstteki üç parçayı aynı tarafa bakacak şekilde yerleştir. Makinenin üst parçalarına etkileşim yapmadan blok koymak için eğil.

- **Tarayıcı** açık araştırmaları ve mevcut FE maliyetlerini kullanır. Süreli araştırmayı başlatıp ekranı kapatabilirsin.
- **Tezgâh** sefer aletini ve sıradaki kartı alır. I → II için güç devresi, II → III için ME bağlantı kartı, III → IV için sentez kartı gerekir. Yükseltme özel adı ve büyüleri korur.
- **Üst panel açılmıyorsa** sekiz gövdeyi, konsolu ve üç ön parçanın yönünü kontrol et. Eksik düzende alt konsol eski birleşik ekrana döner. İlk sıçrama için iki makineyi kurmak zorunlu değil.

| [Numune tarayıcı](../../docs/gorseller/donanim/oyun-tarayici.png) | [Donanım tezgâhı](../../docs/gorseller/donanim/oyun-tezgah.png) |
|---|---|
| ![Örüntü araştırması çalışıyor](../../docs/gorseller/donanim/oyun-tarayici.png) | ![Kuzey adlı kazma yükseltildi](../../docs/gorseller/donanim/oyun-tezgah.png) |

Görüntüler ayrı tek oyunculu testte çekildi. WorldEdit 7.3.8 ile her iki şema da dört yönde yapıştırıldı. Her seferinde makine tanındı ve geri alma işlemi alanı boşalttı. Dört aletin üçer yükseltmesi ile Quantum kask şarjı da denendi. Eski kaydında denemeden önce yedek al.
