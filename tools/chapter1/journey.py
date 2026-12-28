"""Continuation of the in-game journal. Keep stable keys across releases."""
ROUTES = [
    ("koz","Köz","grid","Inferium Essence, Source Gem, iki bakır ve bir güç devresi","Kızıl kum","Kaydın ilk karesi bir mahkûm listesi. Son satırda iki kez aynı ad yazıyor.","Camın içindeki el izi senin. Fakat cam, kaçışından yıllar önce soğumuş."),
    ("kiragi","Kırağı","network","Köz numunesi, iki Manasteel, bir Fluix Crystal ve bir ME bağlantı kartı","Kar topu","Bir buz tabakasının altında iki ses üst üste konuşuyor.","İkinci ses, hücre kapısının kilit kodunu sayıyor. Sayılar kalp atışınla aynı hızda."),
    ("arsiv","Arşiv","map","Kırağı numunesi, iki Tabula Rasa, bir Logic Processor ve bir Prudentium Essence","Kum","Kayıp uygarlık anılarını kumun üzerine işlemiş.","Sana ait satırın altında küçük bir işaret var. Hücrenin kilidi içeriden açılmış."),
    ("yarik","Yarık","synthesis","Arşiv numunesi, iki Alchemical Coal, bir Engineering Processor ve bir sentez kartı","Kırık taş","Gözlemciler bu gezegenin kaydını her on bir saniyede bir silmiş.","Bu kez silinmeden önce okuyorsun. Kapıyı sen açmadın. Seni taşıyan gemi açtı."),
    ("yanki","Yankı","end","Yarık numunesi, iki Mana Diamond, Tabula Robur ve bir ME 1k Storage Component","Toprak","Evrendeki son yıldız sönmüyor. Göz kırpıyor.","Köprüdeki iki yaşam izi de gerçek. Geminin adı Tanık. Bu evrende ilk kez sana bir soru soruyor. «Sence bizi arıyorlar mı?»")
]
def journal():
    rows=[]
    parent="archive_room"
    for i,(key,name,gate,materials,local,story,reveal) in enumerate(ROUTES):
        x=11+i*3
        tier=str(i+1)
        deps=["source_gem inferium","mana fluix","vitae prudentium","philosopher","robur"][i]
        rows.extend([
            ("alloy_"+key,parent+" "+deps,x,6,"kubejs:infinity_"+tier,name+" • Sıçrama Çipi",story,
             materials+". Çalışma masasında "+name+" için sıçrama çipini programla. Çip, ışınlanma hesabını saklar."+(" İlk 500 WE gemide hazır. Harcadıysan Warp matrisini doldur." if i==0 else ""),""),
            ("route_"+key,"alloy_"+key+" "+gate,x+1,6,"!kubejs:archive_console",name+" • Frekansı sabitle","Bir kez eşleşen hedefi gemi unutmaz.",
             "Alt güvertedeki Warp matrisine kapasite ve FE sağla. "+("2.500" if i==4 else "500")+" WE depola. Seyir arşivinde Gezegenler’i aç. Çipi Girdi’ye koy ve Kaydet’e bas. Gemi paneli → Sefer → "+name+" ile in. Tekrar iniş ücretsiz.","bread 3"),
            ("sample_"+key,"route_"+key,x+2,6,"!kubejs:sample_"+key,name+" • Saha kaydı",reveal,
             local+" al. İnişten en az 96 blok uzaklaşıp açık havada yerde dur. Malzemeyi ana elinde tut. Gemi paneli → Sefer → Numune al. Aynı panelde Gemiye dön seçeneğini kullan.","golden_apple 1" if i==4 else "torch 8")
        ])
        parent="sample_"+key
    return rows

SCIENCE = [
    ("source_gem","grid",9,5,"ars_nouveau:source_gem","Işık sıkıştırma","Mor kristal, köprüdeki kesik sinyali saklayabiliyor.","Ars Nouveau Imbuement Chamber içinde lapis veya ametist işle. Alternatif tarif için ametist, lapis ve kızıltaş kullan.","wheat_seeds 4"),
    ("inferium","source_gem",10,5,"mysticalagriculture:inferium_essence","Yeşil iz","Bitki dokusu sinyali her hasatta kopyalıyor.","Inferium cevheri ara veya iki kemik tozu, iki buğday tohumu ve Source Gem kullan. Kemik tozu için kompost da çalışır. İlk çipten önce tohumluk ayır.","bone_meal 4"),
    ("mana","sample_koz",13,7,"botania:manasteel_ingot","Bir çiçeğin hafızası","Kızıl kumun titreşimi bir çiçeğin altında hızlandı.","Botania Pure Daisy ile Livingrock ve Livingwood hazırla. Endoflame ile yakıtı manaya çevir, Mana Spreader ile havuza aktar. Demiri havuza bırak.","coal 6"),
    ("prudentium","inferium",12,5,"mysticalagriculture:prudentium_essence","İkinci hasat","Bu öz, ısının olmadığı yerde de canlı kalıyor.","Inferium yetiştir. MATC Inferium Crystal veya uyumlu infüzyon kristalini Inferium ile kullan. Tarifi JEI üzerinden kontrol et.",""),
    ("vitae","sample_kiragi",16,7,"neovitae:tabula_rasa","Nabız kaydı","İkinci sesin de bir nabzı var.","Neo Vitae Ara Vitae sunağını kur. Kılavuzdan Essentia Vitae toplamayı öğren. Kırık derin kayrağı erit. Normal Deepslate bloğunu sunakta 1.000 EV ile işle. Arşiv çipi, Felsefe Taşı ve Tabula Robur için toplam beş levha ayır.",""),
    ("philosopher","sample_arsiv automation",19,7,"projecte:philosophers_stone","Eşdeğerlik","Kumun her tanesi başka bir nesnenin tarifini taşıyor.","İki Arşiv numunesi al. Biri Felsefe Taşı, biri Yarık çipi için. Taşı kömürle kullanıp Alchemical Coal yap. EMC, kişisel saha kaydının yerini tutmaz.","coal 8"),
    ("robur","vitae",21,5,"neovitae:tabula_robur","İkinci kalp","Gemi, canlı bir yolcu için ikinci bir dönüş bilekliği hazırlıyor.","Ara Vitae sunağını bir kademe yükselt. Tabula Rasa'yı 2.000 EV ile güçlendir. Mana havuzunda iki elmas dönüştür.","")
]

BRANCHES = [
    ("source_cell","source_gem cell","arseng:source_storage_cell_1k","Kaynak ağı","Ars Énergistique ile Source depolamasını ME ağına bağla."),
    ("bot_cell","mana cell","appliedbotanicalmachinery:mana_cell_1k","Mana arşivi","Applied Botanical Machinery ile mana kasasını ve 1k bileşeni birleştir. Gaia hazırlığı gerektiren ileri bir dal."),
    ("bio_cell","vitae automation","bmaddon:life_essence_storage_cell_1m","Yaşam ağı","Neo Vitae ve BM Addon ile yaşam özü depola. İleri ME hücrelerini gerektirir."),
    ("emc_me","philosopher terminal","appliede:transmutation_terminal","Eşdeğer terminal","AppliedE ile dönüşüm terminalini kur. Kendi öğrendiğin EMC bilgisini dene."),
    ("emc_link","philosopher","projectexpansion:basic_emc_link","Enerji bağlayıcısı","Project Expansion ile bir EMC kaynağını üretim hattına bağla."),
    ("salvage","sample_koz","apotheosis:salvaging_table","Enkaz","Apotheosis ile ganimetleri parçala. Yeniden dövme için parçaları sakla."),
    ("spell","source_gem","irons_spellbooks:inscription_table","Kayıp alfabe","Iron's Spells ile büyü kitabına bir parşömen işle."),
    ("extended","automation cell","packagedexcrafting:basic_crafter","Paketli reçete","Extended Crafting ile ilk masayı kur. PackagedAuto üzerinden kalıp tanımla. Exact Inputs ile girdi sayısını kontrol et."),
    ("fusion","extended sample_yarik","packageddraconic:fusion_crafter","Yıldız ocağı","Draconic Evolution füzyon üretimini paketleme ağına bağla."),
    ("extreme","extended sample_yanki","packagedavaritia:extreme_crafter","Dokuz sıra","Re:Avaritia üretimini dokuz sıralı bir hatta taşı. Bu uzun vadeli proje evren geçişini kilitlemez."),
    ("hammer","workshop","immersiveengineering:hammer","Bir ses daha","Mühendis çekicini hazırla. Sakladığın demirden bir levha döv. Olukları, gemideki ilk onarım izlerine benziyor."),
    ("pressure_wall","air","pneumaticcraft:pressure_chamber_wall","Sızdırmaz","Sekiz güçlendirilmiş tuğlayı halka şeklinde diz. Bu duvarlar bir basınç odasının başlangıcı. Kompresörü bağlamadan önce valf ve cam için yer ayır."),
    ("monitor","cc","computercraft:monitor_normal","İkinci ekran","Bir normal monitör kur ve bilgisayarın sağ yanına yerleştir. Bilgisayarda monitor right hello yaz. Ekranın ilk selamını sakla."),
    ("rod","orb","powah:energizing_rod_starter","Kıvılcım","Başlangıç düzeyinde bir Energizing Rod yap. Kürenin yakınına koyup FE ver. Halkanın içine bıraktığın malzemenin değişimini izle."),
    ("imbuement","source_gem","ars_nouveau:imbuement_chamber","Mor kristaller","Archwood kalasları ve iki altınla bir Imbuement Chamber kur. İçine ametist koy ve ilk Source Gem kristalini gözle."),
    ("scroll","spell","irons_spellbooks:scroll_forge","Kayıp satır","Cilalı derin kayrak ve ağlayan obsidiyenle Scroll Forge yap. Yola çıkmadan önce bir kâğıt ve mürekkep ayır."),
    ("altar","inferium","mysticalagriculture:infusion_altar","Tohum odası","İki altın, kırmızı yün ve taşla Infusion Altar yap. Etrafında sekiz kaideye yer bırak. İlk tohum için malzemeleri tarif ekranından kontrol et."),
    ("blue","mana","botania:mana_diamond","Mavi ışık","Havuzda manayı biriktir. Bir elması havuza bırak ve çıkan mana elmasını al. Bu örneği seyir bilgisayarından uzakta sakla."),
    ("fuel","philosopher","projecte:alchemical_coal","Küçük bir güneş","Felsefe taşıyla dört kömürü tek bir simya kömürüne dönüştür. Bir sonraki sefer için yakıt ayır."),
    ("gem_case","salvage","apotheosis:ender_gem_case","Yıldız tozu","Bir Ender Gem Case yap. Enkazdan topladığın taşları çantanda ayrı ayrı taşımak zorunda kalmayacaksın."),
]
