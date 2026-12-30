# Donanım Güvertesi · .92

[Konseptler ve görüntüler](../../docs/Gemi_Donanimi.md) · [Tarayıcı ve tezgâh](../nw_lab/README.md)

## Sekiz yerleşim

Yeni geminin [FE, motor ve Warp makineleri](../../docs/Gemi_Donanimi.md) alt güverteye otomatik kurulur. [Yedi yeni WorldEdit düzeni](../nw_kit/README.md) bu makinelere bağlı istasyonları ve birleşik oda donanımlarını ekler. Ana denetleyicileri ve kasaları yerinde tut. Eski gemilerde üç orijinal oda ve .89 sergisindeki eski örnekler korunur.

## .89 ile oluşturulan yaratıcı test dünyası

**New World - Donanım Güvertesi [TEST]** ana kayıttan ayrı bir tasarım alanı. Giriş konumu `0 201 15`. Kuzeye bakınca solda yaşam desteği, sağda laboratuvar ve köprü, karşıda üç matris var. Başlangıcın arkasındaki fıçılarda Tanık tableti, tohum, yiyecek, su, bal ve test iksiri bulunur. Malzeme tüketilir. Sergide FE ve WE harcanmaz. Testi sıfırlamak için temiz kopyayı farklı kayıt klasörüne çıkar. Dünyanın oyun içindeki adını değiştirme.

İki bakır işaret arasındaki oda geri alma bloğuna **ana elinde Tanık varken sağ tıkla**. Adını kaydet ve ulaşımı aç. Normal oda işlemi için tableti elinden bırak. Havaya sağ tıkla ve Tanık'ta **Oda noktaları** seçeneğini aç. Adı seç, mesafe ile iki maliyeti incele ve geçişi onayla. Giriş ve Matrisler noktaları başlangıçta açık.

### Ölçüler ve testler

Ölçüler genişlik × derinlik × yükseklik. Kuzey ön yüz. Her makine için önünde bir servis sırası bırak. Arındırmada en alttaki sıra döşemenin içine girer.

| Birim | Şema adı | Ölçü | Kullanım |
|---|---|---|---|
| Mutfak | `nw_galley` | 5×1×2 | Ocak envanter sırasına göre bir et, balık veya patates pişirir (300 FE). Evye bir su kovası ve cam şişeden su şişesi hazırlar (100 FE). Kovayı geri verir. |
| Fidanlık | `nw_nursery` | 2×2×3 | Tepsiyi aç, buğday tohumu ek. Lamba ve tepsiyi aynı yöne çevir, aralarında bir blok boşluk bırak. Arkadaki taşıyıcılar görseldir. İki 60 saniyelik aşama 200'er FE harcar. Hasatta bir buğday ve bir tohum al. Tepsiler bağımsızdır. |
| Arındırma | `nw_wash` | 4×1×4 | İki sütun ve iki başlık birlikte çalışır. Zehir veya yüzey kiri için bir su kovası ve 500 FE kullan. Kova geri gelir. Radyasyon ve gaz takibi henüz yok. |
| Revir | `nw_infirmary` | 3×3×3 | Koltuğun iki blok üstünde tanı kolu bulunur. Eksik sağlık için bir bal şişesi ve 800 FE ile 4 sağlık yenile. Yaratıcı modda tam sağlık normaldir. |
| Numune tarayıcı | `nw_sample_scanner` | 3×2×2 | Gemide numune inceleme ve kart basımı |
| Donanım tezgâhı | `nw_refit_arm` | 3×2×2 | Gemide sefer aletleri ve zırh şarjı |
| Seyir arşivi | `nw_archive` | 4×1×3 | İki yıldız haritasından alttaki arşiv konsoluna erişim |
| Köprü | `nw_bridge` | 5×1×2 | Alt sırada kazı, navigasyon ve radar. Üstte özetler ve el freni. |

Sergi dünyasında TARDIS yok. Laboratuvar, seyir, el freni ve matrislerin gemiye bağlanan işlemleri kendi geminde çalışır. Gemide yeni parçaların tarifleri Güç araştırmasından sonra açılır. Uzun seferde zırhın yüzey kiri 30 saniyede 5 puan artar. Kirin henüz cezası yok.

## Kendi düzenini kurarken

1. WorldEdit kurulu .92 profilinde bir test kopyası aç. Örnek olarak `//schem load nw_galley` çalıştır. Şemalar profilin `config/worldedit/schematics` klasörüne gelir.
2. Kuzeye bakan makine için alt ön sıradaki bağlantı noktasına geç. Yönü çevirmek için `//rotate 90` kullan. `//paste -a` ile yapıştır. Hatalı yerleşim için `//undo` kullan. Mevcut gemideki dolu blokların üstüne yapıştırma.
3. WorldEdit olmadan boş test alanına `/place template newworldcore:deck/galley` ile yerleştirebilirsin. Diğer şemalar için adın başındaki `nw_` bölümünü kaldır. Laboratuvarın iki şablonu `newworldcore:lab/` altındadır. Bu komut alt kuzeybatı köşesinden başlar.

Köprü v2 şablonundaki 11×11, 9×9 ve 7×9 tabanların toplamı 265 blok. Üç yeni taban 75 blok tutar. Aradaki 190 blok farklı katlara dağılır. İç donanım ve kapasite, eski büyük odalarla bire bir aynı olmayabilir. Geçiş, kablo, personel ve yükseltme payı bırak. Önce yeni koordinatları netleştir. Mevcut gemi turu, otomatik bağlama ve eski kayıtlar için taşıma ayrı test gerektirir. Entegre bir matrisi WorldEdit ile sökme.

## Gemide ulaşım maliyeti

Mesafe oyuncunun ayak bloğundan hedef bloğa üç boyutlu ölçülüp yukarı yuvarlanır. Temel bedel **300 + 25 × mesafe FE** ve **5 + yukarı yuvarlanmış (mesafe / 8) WE**. ME kartı %10, sentez toplam %25 indirim sağlar. İndirimli FE yukarı, WE aşağı yuvarlanır. Her sekiz blokta bir WE kademesi değişir. Örneğin 15 blokta 675 FE ve 7 WE, ME kartıyla 608 FE ve 6 WE, sentezle 507 FE ve 5 WE gerekir. Acil FE kullanılmaz.

Hedefin etkin, aynı gemide ve yüklü olması gerekir. Uçuşta, güvensiz inişte veya yetersiz enerjide geçiş yapılmaz. Oda geri alma bloğu değiştirilirse yeniden ad verip aç. Mesafe veya hedef değiştiğinde seçimi yenile. En fazla 64 nokta kaydedilebilir.
