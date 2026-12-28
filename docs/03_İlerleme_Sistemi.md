# İlerleme sistemi

[01 • Kurtarma](20_Chapter_1_Kurtarma.md) 88 ana ve 39 isteğe bağlı görev içerir. Altı karar noktası güç → metal → ME ve örüntü → otomasyon → sentez sırasını izler. ME ve örüntü paralel çalışır. İlk kazım sentez, ilk döküm otomasyon için gerekir. Arşivde L3 yapı analizi ve ana teknoloji dalları tamamlandığında Girdi yuvasına 1k ME eşya hücresi yerleştirilip Hücreyi doğrula seçilir. Aşağıdaki uzun vadeli tasarım aşamaları görev kitabındaki bölüm numaralarından bağımsızdır.

[Sefer](21_Tanik_Sefer.md) dalında her sıçrama çipi bir önceki saha kaydını ve yeni bir araştırmayı gerektirir. Uyanıştan ilk sinyale kadar Sefer için yedi puan kazanılır. Hareket, Madencilik, Keşif, Sağlık ve Mühendislik puanları kendi sayfalarında birikir. Dersler ve açılmış rotalar oyuncuya aittir.

**Gemi Tanıtımı → Hayatta Kalma → Overworld** sırasını izle. İlk çıkışı FE, Motor ve Warp matrislerini de içeren on adımlı gemi turu açar. Saha laboratuvarında güç, ME ve sentez araştırmalarıyla dört aleti ayrı ayrı geliştirebilirsin. Zırh kartlarına N → Sefer üzerinden ulaşırsın. [Başlangıç rotası](21_Tanik_Sefer.md).

## İlerleme eksenleri

Oyuncu tek bir seviye yerine dört paralel eksende gelişir:

- **Bilgi:** tanımlanan kaynaklar, yapılar ve teknolojiler
- **Gemi:** oda, ağ, enerji, depolama, motor ve navigasyon kapasitesi
- **Üretim:** çıkarma, işleme, replikasyon ve Production Chamber yetenekleri
- **Oyuncu:** beceri, ekipman ve gelecekte genetik/implant gelişimi

## Aşamalar

### 1. Kurtarma

Gemi çalışmıyor veya sınırlı çalışıyor. Oyuncu temel kaynak, enerji ve güvenli oda altyapısı kurar.

### 2. Tanımlama

Radar ve laboratuvar araçlarıyla yakın çevredeki yapılar ve kaynaklar kayıt altına alınır. Replikasyon bilgisi sınırlıdır.

### 3. Madencilik ve ağ

Mining M1, gemi ağı ve derin depolama açılır. Kaynak taşıma elle yapılan görevden gemi sistemine dönüşür.

### 4. Üretim ve replikasyon

Araştırılmış ham maddeler Matter ve enerji karşılığında üretilebilir. Production Chamber prototipleri uzmanlaşmış üretim sağlar.

### 5. Navigasyon

Radar filtreleri, geçmiş, favoriler, Engine Matrix ve çok duraklı rota planlama açılır.

### 6. Uzak keşif

Menzil ve güvenilirlik yükseltmeleri daha tehlikeli yapılar/boyutlar için kullanılır. Hikâye ve nadir teknoloji bu aşamada yoğunlaşır.

### 7. İleri dönüşüm

Genetik, implantlar, gelişmiş warp ve nihai eve dönüş teknolojileri uzun vadeli hedeftir.

## Açılım araçları

- Pufferfish Skills altı Türkçe sayfayı yönetir. AStages pakette kalır. Chapter 1 üretim kapılarında fiziksel kartlar kullanılır.
- Minecraft başarımları oyuncunun edindiği eşyaları ve sunucunun doğruladığı araştırma işlemlerini kaydeder.
- FTB Quests: görev, anlatı ve yönlendirme
- NewWorldCore kalıcı verisi: gemi, radar, navigasyon ve deposit durumu
- KubeJS: replikasyon ve paket düzeyi kurallar

## Tasarım kuralı

Bir aşama yalnızca yeni tarif açmamalıdır. Oyuncuya yeni bir soru sorma, yeni veriyi okuma veya gemiyi farklı biçimde kullanma yeteneği vermelidir.
