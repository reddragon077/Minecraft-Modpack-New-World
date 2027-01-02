# Tanık • Gemi uyarıları

## 2 Ocak 2027 • .114 iki oyunculu motor ve sürücü testi

New World profilinin iki ayrı kopyasıyla aynı yerel oyuna bağlandık. İkinci oyuncu da kendi gemisiyle başladı. İlk denemede gemi turu tamamlanmadan yapılan ziyaret kesildi. Oyun ziyaretçiyi kendi gemisine geri götürdü. Sonraki iki denemede test aracı ziyaretçiye tur bitiş izni verdi, karakterleri taşıdı ve yalnızca test dünyasına bir servis istasyonu kurdu.

| İşlem | Gemi sahibi | Ziyaretçi |
|---|---|---|
| 03.01.56 · Ana motor denetleyicisi | Bakım ekranı açıldı, kasa tam | Panel açılmadı |
| 03.02.01 · Servis istasyonu | Panel açıldı, kasa tam | Panel açılmadı |
| 03.02.04 · Onaylı motor kesintisi | 12 saniyelik bakım başladı, uçuş kilitlendi | Paneli açamadı, sahibin açık menüsünden de işlem yapamadı |
| 03.02.05 · Motor uyarısı | İlk kayıt ve Türkçe HUD bildirimi geldi | Motor uyarısı gelmedi |
| 03.02.09 · Şimdi bağla | İkinci kayıt ilk arızayı kapattı | Kendi geçmişi boş kaldı |

Sahip izleyici moduna geçince hem denetleyici hem servis paneli kapalı kaldı. Ziyaretçinin tableti kendi gemisine bağlıydı. Sağ tıklamanın işlendiğini bildiren oyun sonucu tek başına yeterli sayılmadı. Sunucuda hangi menünün açıldığı, bakım yetkisi ve iki istemcinin aldığı kayıtlar karşılaştırıldı.

### İki ayrı tablette ne göründü?

Üçüncü denemede motor uyarısı 03.06.58’de, çözümü 03.07.04’te geldi. Ziyaretçi kendi gemisine dönünce test aracı hedefi Nether olarak ayarladı. İkinci tablette 03.07.13’te kritik sürücü uyarısı belirdi. Hedef geminin bulunduğu boyuta dönünce 03.07.21’de uyarı kapandı. Uçuş yapılmadı. 03.07.30’da iki sunucu kaydını karşılaştırdık. Her geçmişte yalnızca ilgili geminin arızası ve çözümü vardı.

| İlk oyuncu · 03.07.07 | İkinci oyuncu · 03.07.23 |
|---|---|
| [![Motor matrisinin kesintisi ve çözümü](gorseller/tanik/iki-oyuncu-motor.png)](gorseller/tanik/iki-oyuncu-motor.png) | [![Hedef için eksik sürücü uyarısı ve çözümü](gorseller/tanik/iki-oyuncu-surucu.png)](gorseller/tanik/iki-oyuncu-surucu.png) |

Bu deneme tek bilgisayarda, oyunun yerleşik sunucusunda yapıldı. Ortak mürettebat yetkileriyle tek gemide başlama ve bağımsız sunucu kabulü açık.

## 1 Ocak 2027 • .111 hedef, bakım ve analiz

[Tek oyunculu test kaydı](../.codex/conversations/2027-01-01_desktop_diagnostics.md) • [Bakım düğmeleri](Gemi_Donanimi.md#matris-bakımı)

| Deneme | Gözlenen sonuç |
|---|---|
| Köz → Nether | 17.50.07 kritik sürücü uyarısı. 17.50.14 gerçek uçuş denetimi evrensel sürücü istedi. Hedef Köz olunca geçmişte 1 numaralı uyarı 4 numaralı kayıtla kapandı. |
| Motor → Bakım | İlk onaysız deneme reddedildi. Panelden onaylı kesintide 17.50.28 HUD uyarısı, ardından 5 ve 6 numaralı uyarı ve çözüm kayıtları. Panel kapalıyken iki ölçümde uçuş kilitliydi. 240 tikte kendiliğinden bağlandı. |
| Köz → Yeryüzü | 17.50.47 uçuş denetimi gezegensel sürücü istedi. İki reddin ardından da 300 WE vardı. Fren serbestken kesinti başlamadı. |
| Şimdi bağla | Fren çekilince ikinci testi başlattık. Daha 10 saniye varken yeniden bağladık. 17.51.04 itibarıyla 8 ve 9 numaralı kayıtlar göründü. Sürücü uyarısı 7 numarada kaldı. |
| Kasa denetimi | Güç, Warp ve motor denetleyicilerinde sağlam kasa ve yuvalar doğrulandı. İlk denemede parça kırılmadı. |
| Hasarlı motor | Ayrı kopyada kesinti testi sırasında X −5 Y 114 Z −16 konumundaki kasa parçasını kaldırdık. Sayaç sıfırlandığında 18.21.23’te panel hâlâ eksik kasa bildirdi. Parçayı yerine koyup 18.21.27’de denetlediğimizde motor hazırdı. |
| El freni | İkinci testte freni bırakınca kesinti sona erdi. 18.21.35’te motor hazırdı, yerel uçuş izni geri geldi. |
| Dünyayı yeniden açma | Kesinti bitmeden 10 saniye önce dünyayı normal biçimde kapattık. Aynı kaydın kopyasını yeniden açtık. 18.25.11’deki geçici bilinmiyor uyarısının ardından 18.25.12’de motor hazır ve depo 300/1.000 WE oldu. 60. ve 120. tiklerde kasa sağlam, bağlantı ve yerel uçuş izni açıktı. |
| Servis ekranı | Kopyaya kurulan motor servis istasyonunda kasayı denetledik. Eksik gövdeyle işlem, kapanmış menüden onay ve menzil dışından tıklama reddedildi. İzleyici ekranı açamadı. Tam istasyonda 18.25.44’te uçuş izni kapandı, elle yeniden bağlanınca geri geldi. |
| Saha kaydı | Test aracı 17.57.22’de tek bir L1 yapı kaydı ekledi. 17.57.31 ve 17.57.44’te L2 ve L3 güncellemeleri, 17.57.51’de tekrar görüldü olayı geldi. 17.58.46’da tek keşif bildirimi vardı. |

[![Motor testinde uçuş kilidi ve yeniden bağlama](gorseller/tanik/motor-bakim.png)](gorseller/tanik/motor-bakim.png)

## 1 Ocak 2027 • Motor matrisi ve sıçrama enerjisi

[.109 test koşulları](../.codex/conversations/2027-01-01_desktop_expedition.md) • Tek oyunculu test dünyasının ayrı kopyalarını kullandık.

| Tablet kapalıyken | N → Özet → Uyarı geçmişi |
|---|---|
| [![Motor matrisi bağlantısı kesilince gelen uyarı](gorseller/tanik/motor-matrisi-uyari.png)](gorseller/tanik/motor-matrisi-uyari.png) | [![Sıçrama enerjisi uyarısı ve kritik duruma geçiş](gorseller/tanik/we-uyari.png)](gorseller/tanik/we-uyari.png) |

Motor matrisini eski oda menüsünün sunucu işlemiyle ayırdık. 15.39.30’da tek uyarı geldi. Tekrar tara ve bütünleştir işlemlerinden sonra 15.39.40’ta aynı tür için çözüm kaydı oluştu. Geçmişte sıra numaraları 4 ve 5’ti. Yeryüzü’ne çıkıp gemiye döndüğümüzde geçmiş değişmedi. Bu eski sürümde süreli bakım testi yoktu.

1.000 WE kapasitede, test aracı geminin tüketim işlevini kullanarak depoyu 300’den 190’a, sonra 40’a indirdi. 15.43.45’te uyarı, 15.43.53’te kritik bildirim geldi. Tablet iki kaydı ayrı gösterdi. 40 WE’de beklerken yeni bir düşük enerji kaydı oluşmadı. İlk yüklemede matris bilgileri gelmeden görülen geçici veri uyarıları ayrı olaylar.

Ayrı bir denemede yakıt toplama kapalıyken depo 35 WE’de kaldı. Yakıt toplamayı açınca 45 WE’ye çıktı. Eşik üstündeki davranışı görmek için test kopyasında depoyu 300 WE’ye tamamladık. Geçmişe kritik olaydan sonra tek çözüm kaydı geldi. Bu deney doğal dolumun tamamlanma süresini ölçmüyor.

## 1 Ocak 2027 • Tampon doluyken kazı

[![Depo ve kazı uyarılarının ayrı ayrı çözüldüğü tablet geçmişi](gorseller/tanik/tampon-kazi.png)](gorseller/tanik/tampon-kazi.png)

- 205/256 türde uyarı, 256/256 türde kritik uyarı geldi. Dolu depoya aynı türden bir eşya daha eklenebildi. Yeni tür eklenemedi.
- Test aracı Köz’de bir demir cevheri ve bilinen ham demir kaydı hazırladı. El freni çekiliyken kazıyı açtık. Makine yeni türü sığdıramadığı için **BUFFER_FULL** verdi. Cevher yerinde kaldı, kazı ve ham demir sayaçları sıfırdı.
- Tampondan 70 türü çıkarınca makine kendiliğinden devam etti. Makine tek cevheri kazdı ve depoya bir ham demir aktardı. Son durum 188/256 tür ve **COMPLETED**. Hem doluluk hem kazı engeli için ayrı çözüm kaydı oluştu.

## 1 Ocak 2027 • Menzil

Köz’de gemiden 240 blok uzakta geçmiş okunabildi. [5.206 blokta bağlantı kesildi](gorseller/tanik/menzil-5206.png) ve tablet eski olayları gizledi. Gemiye dönünce aynı sıra numaralarıyla aynı kayıtlar geri geldi. Önceki uyarılar tekrarlanmadı. Dünyadan çıkıp aynı kayda yeniden girdiğimizde önceki on olay temizlendi. Yalnız süren eksik uçuş motoru uyarısı 1 numaralı yeni kayıt olarak göründü.

## 1 Ocak 2027 • Yeryüzü

.107 sürümünde tek bir eksik motor olayı gemide, yüzeye inince ve otomatik dönüşte toplam üç kez göründü. Aynı keşif de dönüşte yeniden duyuruldu. .108, oturum sürerken oyuncu veya boyut değişse de gösterilen uyarıların sıra numarasını ve bekleme süresini korur. Bağlantı değiştiğinde geçmiş sıfırlanır.

| Yapı taraması | Yatak taraması |
|---|---|
| [![İki yeni yapı için tek uyarı](gorseller/tanik/sefer-kesif.png)](gorseller/tanik/sefer-kesif.png) | [![Çinko yatağı bildirimi](gorseller/tanik/sefer-yatak.png)](gorseller/tanik/sefer-yatak.png) |

Aynı tek oyunculu seferde 48 blok menzille iki tarama da **Exploration Mushroom** ve **Tower Main** yapılarını buldu. İki jeolojik tarama da **568, 20, 456** merkezindeki çinko yatağını L3 düzeyinde doğruladı. İlk keşifler için birer bildirim çıktı. Tekrar taramaları ve gemiye dönüş, aynı keşifleri tekrar duyurmadı.

Arayüz ölçeği 2 ve 3’te son görülme süresi 8 saniyeden 25 saniyeye ilerledi. İki ölçekte de Keşifler 781, Madencilik 781/781 gösterdi. Test aracı madencilik bölgesini yatağa ayarladı. Bu kontrolde gemiyi uçurmadık, cevher çıkarmadık.

[Dönüşte uyarı geçmişi](gorseller/tanik/sefer-gecmis.png) • [Çinko yatağı](gorseller/tanik/sefer-cinko.png) • [Madencilik paneli](gorseller/tanik/sefer-rezerv.png)

[Deney koşulları](../.codex/conversations/2027-01-01_desktop_alerts.md) • [Sekiz dakikalık önceki sefer](Nano_Vizor.md#bir-sandviçle-sekiz-dakika). Bu .108 denemesi düşük WE, tampon, menzil, yetki, yeniden giriş ve eşli oyunu kapsamıyordu.

## Önceki kabul • .72.1

Durum: **temel .72.1 oyun kabulü geçti (29 Eylül 2026).** Kullanıcının ekranında FE LEVEL LOW ve telemetri/matrix uyarıları RESOLVED olarak geçmişte görünüyor; 0 ACTIVE / 0 UNKNOWN ve sayfalama mevcut. Kullanıcı ayrıca HUD bildirimi ve GUI kapat-aç kontrolünün düzeldiğini bildirdi. Bu kanıtlar tüm uyarı türlerinin, çok oyunculu veya yük testlerinin tamamlandığı anlamına gelmez. Bu tarihte yeni keşif bildirimleri henüz sınanmamıştı. Kabul edilmiş Navigation/Mining/Emergency temel testleri tekrarlanmaz.

### .72.1 kapsamı

- Sunucu sahiplik ve Ship Link menzil/dimension politikasını her örneklemede doğrular. Oyuncu GUI'si kapalıyken de 40 tick varsayılan sorgu çalışır; yalnız veri okur.
- FE ve WE <= %20 uyarı, <= %5 kritik. Ortak eşikler `overview.properties`; eski Ship Alerts WE eşikleri kaldırıldı. Bilinmeyen kapasite LOW sayılmaz, ayrı telemetri uyarısıdır.
- Collection tür slotları >= %80 uyarı, %100 kritik. Bu, mevcut türden daha fazla eşya alınamaz demek değildir. Gerçek Mining `BUFFER_FULL` ayrı olaydır; seviyesi Overview ile aynı WARNING.
- Kayıtlı FE/WARP/ENGINE Matrix offline WARNING, motor broken CRITICAL. Kayıt eksikse UNKNOWN ve ayrı veri uyarısı, yanlış OFFLINE veya sahte RESOLVED değil.
- Overview'daki Mining NO_ENERGY, kalkan açıkken WAITING durumları; FE tüketim sayacı/enerji/matrix/motor/madencilik/navigation/dış konum/kısmi telemetri hataları da kapsanır. Motor UNKNOWN ve motor telemetri hatası tek türe birleşir; WAITING nedenleri tek bekleme türüdür. Üç görünür satır sınırı bu kaynağı kırpmaz. Collection/drive kontrolleri korunur; yeni keşif olayları bu talebin kapsamı değildir.
- Gemi uçuş hedefi başka dimension gerektiriyorsa mevcut Doctor kuralıyla drive kontrolü: gezegensel için slot3 veya slot4, evrenler arası için slot4. Oyuncunun yalnız seçili Navigation hedefi mevcut uçuş hedefinin yerine kullanılmaz.
- Overview → ALERT HISTORY: son 16 durum değişimi, 5 satırlı sayfalar. Sunucu oyuncu oturumu geçmişidir; kalıcı dünya günlüğü değildir. Çıkışta sıfırlanır, GUI kapat-açta korunur. Yeni Structure/Geology keşif bildirimleri bu dilimde yok.
- Vanilla action-bar küçük bildirimi; aynı durum tekrarlanmaz. Aynı tür için 60 saniye, bildirimler arasında 4 saniye varsayılan aralık; kritik yükseliş tekrar süresini beklemez. Kuyruk 3, eskimiş/çözülmüş/bilinmeyen olay bildirimi iptal edilir. Diğer modların action-bar mesajlarıyla aynı alanı paylaşır.
- Config canlı okunur. Save, hedef, rota, uçuş, enerji, madencilik kontrolü veya cooldown yazılmaz.

### .72.1 temel kontrolü

Düşük FE/geçmiş/çözülme ekran kanıtıyla; HUD bildirimi ve GUI yeniden açılışı kullanıcı beyanıyla geçti. Son derlemede 16 otomatik grup ve gerçek Doctor portal/WE fixture kontrolleri geçti; bu belge güncellemesinde yeni derleme yapılmadı.

## Kalan genişletilmiş kontrol

1. Diğer uyarı türleri için doğal oyun durumunda Overview/History eşleşmesini karşılaştır; kabul edilen temel FE/HUD/reopen kontrolünü sırf bu liste için tekrarlama.
2. Aynı motor denemelerini bağımsız sunucuda tekrarla. Ziyaretçiyi gemi sahibinden ve ileride davet edilecek mürettebattan ayrı değerlendir.
3. WE ve toplama eşiğini doğal oyun koşullarında fiziksel terminalle karşılaştır. .111 denemesinde gerçekten uçulmadı. Çalışan sürücüyle tam uçuşu ve yakıtı ayrıca ölç.
4. [.110 tek oyuncu denemesinde](../.codex/conversations/2027-01-01_desktop_clone.md) aynı bağlantı ve önceki uyarı hem NeoSync klonuna geçiş hem klonsuz yeniden doğuş sonrasında korundu. .109 yeniden giriş ve menzil denemeleri de geçti. Eşli oyun açık.

Bu kontrollerin tümü otomatik test geçişiyle oyun içinde geçti sayılmaz. Çok oyunculu, mod-protection etkileşimi, diğer HUD uyarı türleri ve gecikme/yük ölçümü ayrıca bekleniyor. Ekran ve ilgili log zamanı birlikte kaydedilir.
