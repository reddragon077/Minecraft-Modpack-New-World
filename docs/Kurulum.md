# New World kurulumu

[New World](../README.md)  ·  [İlk sefer](21_Tanik_Sefer.md)  ·  [Bilinen sorunlar](Known%20Issues.md)

**Alpha 0.5.117.0** · Minecraft Java Edition 1.21.1 · NeoForge 21.1.268 · Java 21

**.116 → .117** Oyun kapalıyken profilini yedekle. Tek NewWorldCore JAR’ını, iki görev dilini (`config/ftbquests/quests/lang`) ve `kubejs/data/newworldcore/advancement/chapter1/` altındaki `locker.json`, `clay_mix.json`, `pmw_base.json`, `patterns.json`, `casing_p.json`, `wire_p.json`, `rod.json`, `quartz.json` ve `charger.json` dosyalarını birlikte güncelle. İlk .117 sürümünü kurduysan iki görev dilini ve `locker.json` dışındaki sekiz dosyayı yenile. Döküm rehberi güncelse iki görev dili ve son beş JSON yeterli. Mevcut dünyada bekleyen **Acil durum deposu** için yapı aletini çantana alıp geri koy.

**.115 → .116** Oyun kapalıyken profilini yedekle. Yalnızca NewWorldCore dosyasını değiştir. `mods` içinde tek NewWorldCore kalsın. Eski geminde **N → Sefer → Köz hazırlığı** ekranını kontrol et. Araştırmalar ve yüklü inci kredisi korunur.

**.114 → .115** Oyun kapalıyken profili ve dünyaları yedekle. Eski NewWorldCore dosyasını mods dışına alıp kilitteki tek sürümü kur. `config/ftbquests/quests/lang/` ve `kubejs/data/newworldcore/advancement/chapter1/` içindeki güncel açıklamaları aynı sürümden al. Önceki .114 saha güncellemesini atladıysan `kubejs/server_scripts/echo.js` dosyasını da güncelle. Kişisel dünyalarını, şemalarını ve ayarlarını koru. Kapı düzeltmesi eski kayıtlarla da çalışır.

**.113 → .114** Oyun kapalıyken profili ve dünyaları yedekle. Kilitteki tek NewWorldCore sürümünü kur. Aynı sürümden `config/ftbquests/quests/chapters/`, `config/ftbquests/quests/lang/` ve `kubejs/data/newworldcore/advancement/chapter1/` dosyalarını birlikte güncelle. Yeni gemide üç istasyon ara kata yerleşir. Önceki gemin, çantandaki ocak ve tamamladığın görevler korunur. Daha önce matara ödülünü aldıysan ikinci ödül gelmez. [Eski gemiye kurulum](Gemi_Mutfagi.md).

**.112 → .113** Görev sayfalarını, iki dil dosyasını ve başarım ağacını birlikte güncelle. Birden fazla sürüm atlıyorsan tüm adımları güncel paketin dosyalarıyla uygula.

**.111 → .112** Oyun kapalıyken dünyaları ve profili yedekle. Yalnız kilitteki .112 NewWorldCore JAR’ını kullan. Aynı sürümden `config/ftbquests/quests/chapters/`, `config/ftbquests/quests/lang/` ve `kubejs/data/newworldcore/advancement/chapter1/` dosyalarını güncelle. Yeni dünya gerekmez. İstasyon 11 yapıları, dünya içinde konumu kontrol edip onayladığında kurulur. Başlamış Köz hesabı sürer. Daha önce bitirdiysen tekrar açman gerekmez.

**.110 → .111** Oyunu kapatıp profili yedekle. Eski NewWorldCore'u mods dışına taşı. Kilitteki tek .111 sürümünü kur. Aynı sürümden `config/ftbquests/quests/` içindeki `chapters/02_overworld.snbt`, `chapters/03_ship.snbt`, `lang/en_us.snbt` ve `lang/tr_tr.snbt` dosyalarını al. `kubejs/data/newworldcore/advancement/chapter1/` içinde `horizon.json` dosyasını yenile, `echo_data.json` dosyasını ekle. Eski gemide konsolu veya Güç araştırmasını zaten açtıysan güverteye döndüğünde Tanık kaydı tamamlar. Yeni dünya gerekmez. Daha eski sürümlerden geçerken alttaki adımların verilerini de güncel paketten al ve yalnız son JAR'ı kur.

**.109 → .110** Oyun kapalıyken profili ve kayıtlarını yedekle. Eski NewWorldCore JAR dosyasını mods dışına taşı ve kilitteki tek .110 sürümünü kur. Aynı sürümden `config/neosync-common.toml`, `config/ftbquests/quests/chapters/00_bridge.snbt`, görevlerin `lang/en_us.snbt` ve `lang/tr_tr.snbt` dosyalarını güncelle. `kubejs/data/newworldcore/advancement/chapter1/` altındaki `clone_sample.json`, `clone_ready.json` ve `recover_item.json` dosyalarını ekle. NeoSync zaten pakette. Mevcut dünyanı ve görev ilerlemeni koru.

**.105–.108 → .110** Yukarıdaki dosyalara ek olarak aynı sürümden `kubejs/data/newworldcore/puffish_skills/categories/sefer/definitions.json` dosyasını da al. F6 beceri açıklamaları bu dosyadan gelir. Ek mod veya yeni dünya gerekmiyor. [JEI denemesi](Gemi_Mutfagi.md#jei) için Köprü Sandviçi üzerinde **R** tuşuna bas.

.104 ve öncesinden geçerken oyun kapalıyken yedek al. NewWorldCore JAR dosyasını yenile ve [kilitteki](../pack-lock.json) dört yeni dosyayı aynı güncellemede kur. [Gemi mutfağı](Gemi_Mutfagi.md) için Farmer's Delight 1.3.4, Corn Delight 1.2.10, Mysterious Mountain Lib 1.2.15 ve Storage Delight 26.09.17 pakete eklendi. Önceki NewWorldCore kopyasını mods klasörü dışında tut. .104'ten geçerken DoctorWhoMod değişmez. Mürettebat kaydın varsa gemine dön ve **Curios → Su** yuvasını kontrol et. Mevcut besin değerlerini ve bonuslarını **N → Sefer → Beslenme / Matara → Besin etkileri** sayfasında görebilirsin. [Nano vizör](Nano_Vizor.md) için ek kaynak paketi gerekmez.

Bu sürümün ilk bölümü tek oyunculu bir dünyada deneniyor. Kurulumu ayrı bir CurseForge profilinde yap. Güncelleme yapıyorsan dünyalarını ve eski profilini önce yedekle. Özellikle ComputerCraft, Advanced Peripherals, Create veya ProjectE kullanılan eski kayıtların tek kopyasını yeni sürümde açma.

.98, .99 veya .100 sürümünden geçiyorsan oyun kapalıyken profilini yedekle ve yukarıdaki dört modla birlikte NewWorldCore JAR dosyasını yenile. [Birleşen yüzeyler](Kopru_Dekor.md) mevcut yapılarında otomatik görünür. [Köprü F1](Gemi_Donanimi.md#köprü-konsolu) doğrudan çalışır. Orijinal TARDIS konsolunu koru. [Çevre araştırmaları](Gezegen_Kosullari.md) mevcut numune tarayıcında açılır. Curios ve Mekanism zaten pakette var.

[29 WorldEdit şeması](../structures/nw_kit/README.md) paketle gelir. Kendiliğinden yerleştirilmez. Özel dünyanda denemeden önce bir test kopyası aç.

## Elinde hazır mod paketi varsa

1. ZIP dosyasını açmadan CurseForge'da **Minecraft → Import** seçeneğini kullan. Dil ve arayüz sürümüne göre **İçe aktar** olarak görünebilir.
2. Paketin ZIP dosyasını seç. Modların indirilmesini bekle. İsteğe bağlı **Reliable EMI (REMI)** sorulursa kapalı bırak. Tarifi gösteren mod JEI'dir. EMI ve eklentileri de profilde kalır.
3. Yeni profilin Minecraft **1.21.1** ve NeoForge **21.1.268** kullandığını kontrol et. Oyunu aç ve dili **Türkçe** seç.
4. **Tek Oyunculu → Yeni Dünya Oluştur → Hayatta Kalma** ile başla. Envanterdeki görev kitabından **Gemi Tanıtımı** sayfasını, sonra **N → Sefer** ekranını aç.

Doğru arşivin en üstünde `manifest.json` ve `overrides/` bulunur. En üstte `Minecraft-Modpack-New-World-main/` görüyorsan aşağıdaki adımları izle.

## GitHub'dan indiriyorsan

GitHub'ın **Code → Download ZIP** seçeneği proje dosyalarını indirir. Mevcut paketleme aracı bu dosyalardan CurseForge'un okuyacağı arşivi oluşturur.

1. [Kaynak ZIP'ini indir](https://github.com/reddragon077/Minecraft-Modpack-New-World/archive/refs/heads/main.zip) ve boş bir klasöre çıkar. Bu bağlantı güncel `main` dalını izler.
2. Kaynak klasöründe iki proje JAR dosyasının bulunduğunu kontrol et. Paketlemeyi yerel dosyalardan yapabilirsin.
3. Windows'ta `manifest.json` ile `tools` klasörünün yan yana olduğu dizinde **PowerShell 7** aç. Şu komutu çalıştır.

```powershell
pwsh -NoProfile -File .\tools\build-curseforge-package.ps1
```

4. Oluşan **`dist\New-World-development.zip`** dosyasını yukarıdaki adımlarla CurseForge'a aktar. Bu arşivi tekrar açma.

Paketleme aracı NewWorldCore ve DoctorWhoMod dosyalarını projeden alır. CurseForge kalan modları içe aktarma sırasında indirir. [Sürüm listesi](../pack-lock.json) ve [paketleme betiği](../tools/build-curseforge-package.ps1) herkese açık.

## İlk açılışta takılırsan

| Belirti | İlk kontrol |
|---|---|
| CurseForge arşivi kabul etmiyor | İçe aktardığın dosyanın kökünde `manifest.json` ve `overrides/` var mı? |
| Birden çok mod NeoForge sürüm hatası veriyor | Profilin yükleyici sürümünü **21.1.268** ile karşılaştır. |
| Dış kapı açılmıyor | **N → Sefer** ekranındaki sıradaki durağa git. Alt kattaki üç matrisi gezip girişe dön. |
| Eşyanın tarifini göremiyorum | Görev ayrıntısında **Görevler** altındaki eşya simgesine tıkla. İlgili araştırmanın veya gezegenin açıldığını kontrol et. |

[Hata bildirirken](https://github.com/reddragon077/Minecraft-Modpack-New-World/issues/new) sürümü, görev adını, ne yaptığını ve ekranda ne gördüğünü yaz. Ekran görüntülerindeki kişisel bilgileri gizle.
