# Production Chamber

## İlk odayı kurma

Önce [01 • Kurtarma](20_Chapter_1_Kurtarma.md) içinde laboratuvara bakır külçesi ver. Ziyaret ettiğin ve analiz ettiğin yatağın ham metaliyle üç kalıp bas.

**Hazır şablon** için ARS → Rooms → New World → 01 • Kurtarma → Dökümhane seç. Kontrolcü ve bir yüksek fırın hazır gelir. Sağ duvardaki panelden fırın sayısını kontrol et ve 4. adıma geç. Kendi odanı kuruyorsan kontrolcü tarifi için bir kalıp ve iki yüksek fırın, odanın içine de en az bir yüksek fırın gerekir.

1. Kendi TARDIS’inde dıştan **5 × 4 × 5** ölçülerinde tam bloklardan duvar, tavan ve taban yap. İç boşluk 3 × 2 × 3 olmalı.
2. Bir duvarın tam ortasında tek bir demir kapı bırak. İçeri girdikten sonra kapı kapalı olmalı. İçeride taş düğme kullanabilirsin.
3. Zeminin üstündeki orta kareye `kubejs:production_controller` yerleştir. Aynı iç katın kalan karelerine 1–3 adet yüksek fırın koy. Üst kat boş kalmalı.
4. Gemide FE depola. Ziyaret edip analiz ettiğin yatağın ham metalini hazırla. Kapı kapanınca kontrolcüye veya duvar paneline eğilmeden sağ tıkla. Ham metali **Girdi** yuvasına koy. Kapasiteyi ve FE maliyetini kontrol et. **Dökümü başlat** düğmesine bas. 60 sunucu tiki boyunca ekranda kal. İptal eder veya paneli erken kapatırsan girdi ve döküm enerjisi harcanmaz. Külçeleri **Ürün** yuvasından al.

| Kademe | Farklı analizli ve ziyaret edilmiş metal | Yüksek fırın | Tek işlemde en çok | Ham madde başına FE |
|---|---:|---:|---|---:|
| Mk I | 1 | 1 | 1 ham → 2 külçe | 4.000 |
| Mk II | 3 | 2 | 2 ham → 4 külçe | 3.000 |
| Mk III | 6 | 3 | 4 ham → 8 külçe | 2.000 |

Tablo temel maliyeti gösterir. Mühendislik sayfasındaki Fırın yalıtımı maliyeti %10, Kapalı döküm toplam %20 düşürür. Mk I bu iki beceriyle ham metal başına 3.200 FE harcar.

En düşük karşılanan sınır geçerlidir. Örneğin üç fırının ve bir analizli metalin varsa Mk I çalışır. Gemi acil enerji payı korunur. Oda her işlemde yeniden doğrulanır. Sökülürse bekleyen işlem veya gizli envanter kalmaz.

İlk katalog demir, bakır, altın, çinko, osmiyum, kalay, kurşun, uranyum, alüminyum, nikel ve gümüş içerir. Modların ham madde kimlikleri, cevher ailesindeki birincil kaynakla eşleşmelidir. Otomatik girdi/çıktı ve ek işlem aileleri gelecekte değerlendirilecek.

## Doğrulama

0.5.76.0 testinde ARS ile yerleştirilen odada FIELD demir kaydı ve metal araştırması sonrası bir ham demir 4.000 FE karşılığı iki külçe verdi. Laboratuvardaki otomasyon deneyi dökümden önce reddedildi, sonrasında açıldı.

27 Aralık 2026 tarihinde geçici istemci testi gemi içindeki kontrolcü işlevini hazırlanan araştırma kayıtlarıyla çalıştırdı. Demir girdisi 10 → 9 → 7 → 3 oldu. FE farkları tabloda gösterilen toplam 4.000, 6.000 ve 8.000 değerleriyle eşleşti. Araştırma veya enerji eksik olduğunda 10 ham demir korundu. Diğer metallerin tek tek üretimi ve çok oyunculu etkileşimler açık.

## Tasarım notları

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
