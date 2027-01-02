# Proje altyapısı ve senkronizasyon durumu

Son güncelleme 1 Ocak 2027

İlk depo kurulumu tamamlanmış ve proje artık iki bilgisayarlı geliştirmeye uygun hale getirilmiştir.

## Tamamlanan altyapı

- GitHub `main` ortak ana kaynak olarak belirlendi.
- Laptop, `machines/laptop.json` ile çalışma/test noktası olarak kaydedildi.
- 275 CurseForge öğesi `manifest.json` ve `pack-lock.json` içinde sabitlendi.
- NewWorldCore ve DoctorWhoMod özel fork JAR’ları GitHub’a eklendi.
- Canlı `config`, `defaultconfigs` ve `kubejs` içeriği repoyla eşitlendi.
- Auth anahtarları, oturum verileri, cache, dünyalar, loglar ve yedekler senkronizasyon dışında bırakıldı.
- CurseForge içe aktarma ve iki yönlü yerel senkronizasyon araçları oluşturuldu.
- Proje belleği ve ajan yönergeleri repoya eklendi.

## Kayıtlı bilgisayarlar

| Makine | Durum | Rol |
|---|---|---|
| laptop | Test | Eşitleme kullanıcı isteğiyle duraklatıldı. |
| desktop | Geliştirme ve test | REDDRAGON07 üzerinde NewWorldCore .105 ve DoctorWhoMod 5.8.22. |

## Günlük çalışma

Çalışmaya başlamadan önce yerel değişiklikleri koruyarak temiz `main` üzerinde yalnız fast-forward senkronizasyon yapın. Kurulum farklarını doğrulayın; JAR/config uygulaması gerekiyorsa oyun kapalıyken yedekli ilerleyin. Yalnız belge değişikliği için yeniden kurulum gerekmez. Oyun içinde doğrulanan değişiklikleri tekrar repoya aktarın; ardından diff, commit ve push sırasını izleyin.

Teknik komutlar ve güvenlik sınırları [`docs/WORKSPACE_SYNC.md`](docs/WORKSPACE_SYNC.md) içinde açıklanır.

## Mevcut geliştirme kapısı

[Gemi mutfağı ve hidroponik tarım](docs/Gemi_Mutfagi.md) için NewWorldCore `0.5.116.0-alpha-roundtrip` kullan. İstasyon 11, Gemi Mutfağı ve Köz Hazırlığı için görev sayfalarını ve ilerleme kayıtlarını aynı sürümden kur. Klon güvertesi için [görev ve NeoSync dosyalarını](docs/Kurulum.md), Sefer için [beceri açıklamalarını](kubejs/data/newworldcore/puffish_skills/categories/sefer/definitions.json) da aynı sürümden al. .105 öncesinden geçiyorsan dört ek CurseForge dosyasını da kur. [Ayrıntılı geçiş adımları](docs/Kurulum.md) ve [güncel doğrulama kaydı](.codex/HANDOFF.md) bilgisayar değişiminde önceliklidir.

Toplam 320 CurseForge öğesi var. 311 modun 310'u etkin. Beş kaynak paketi, dört shader paketi ve repodaki iki özel fork ayrıca kullanılmaktadır.

[Oyuncu rehberi](docs/19_Oyuncu_Rehberi.md) · [Değişiklikler](CHANGELOG.md) · [Yol haritası](docs/12_Gelistirme_Yol_Haritasi.md).
