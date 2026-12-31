# New World kurulumu

[New World](../README.md)  ·  [İlk sefer](21_Tanik_Sefer.md)  ·  [Bilinen sorunlar](Known%20Issues.md)

**Alpha 0.5.104.0** · Minecraft Java Edition 1.21.1 · NeoForge 21.1.268 · Java 21

.101, .102 veya .103 sürümünden geçişte yedek aldıktan sonra yalnızca NewWorldCore JAR dosyasını değiştir. Mürettebat kaydın varsa gemine dön ve **Curios → Su** yuvasını kontrol et. Mevcut besin değerlerini ve bonuslarını **N → Sefer → Beslenme / Matara → Besin etkileri** sayfasında görebilirsin. [Nano vizör](Nano_Vizor.md) için ek kaynak paketi gerekmez.

Bu sürümün ilk bölümü tek oyunculu bir dünyada deneniyor. Kurulumu ayrı bir CurseForge profilinde yap. Güncelleme yapıyorsan dünyalarını ve eski profilini önce yedekle. Özellikle ComputerCraft, Advanced Peripherals, Create veya ProjectE kullanılan eski kayıtların tek kopyasını yeni sürümde açma.

.98, .99 veya .100 sürümünden geçiyorsan oyun kapalıyken profilini yedekle ve yalnızca NewWorldCore JAR dosyasını yenile. [Birleşen yüzeyler](Kopru_Dekor.md) mevcut yapılarında otomatik görünür. [Köprü F1](Gemi_Donanimi.md#köprü-konsolu) doğrudan çalışır. Orijinal TARDIS konsolunu koru. [Çevre araştırmaları](Gezegen_Kosullari.md) mevcut numune tarayıcında açılır. Curios ve Mekanism zaten pakette var.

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
