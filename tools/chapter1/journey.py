"""Continuation of the in-game journal. Keep stable keys across releases."""
ROUTES = [
    ("koz","Köz","jump_calc","Enerjili çelik, iki mantık işlemcisi, Fluix, faz kristali, örüntü ve otomasyon kartları, onarılmış seyir kartı","Kızıl kum","Kaydın ilk karesi bir mahkûm listesi. Son satırda iki kez aynı ad yazıyor.","Camdaki parmak izi senin. Fakat cam, kaçışından yıllar önce soğumuş."),
    ("kiragi","Kırağı","network","Köz numunesi, iki çelik levha, sıkıştırılmış demir ve baskılı devre kartı","Kar topu","Bir buz tabakasının altında iki ses üst üste konuşuyor.","İkinci ses hücre kapısının kilit kodunu sayıyor. Sayılar kalp atışınla aynı hızda."),
    ("arsiv","Arşiv","map","Kırağı numunesi, iki Oritech II çekirdeği, Conductive Alloy ve Engineering Processor","Kum","Kayıp uygarlık anılarını kumun üzerine işlemiş.","Sana ait satırın altında küçük bir işaret var. Hücrenin kilidi içeriden açılmış."),
    ("yarik","Yarık","synthesis","Arşiv numunesi, iki Manasteel, Tabula Rasa ve Prudentium Essence","Kırık taş","Gözlemciler bu gezegenin kaydını her on bir saniyede bir silmiş.","Bu kez silinmeden önce okuyorsun. Kapıyı sen açmadın. Seni taşıyan gemi açtı."),
    ("yanki","Yankı","end","Yarık numunesi, iki atomik alaşım, sentez kartı ve polonyum peleti","Toprak","Evrendeki son yıldız sönmüyor. Göz kırpıyor.","Köprüdeki iki yaşam izi de gerçek. Tanık ilk kez sana bir soru soruyor. «Sence bizi arıyorlar mı?»")
]
def journal():
    rows=[]
    parent="archive_room"
    for i,(key,name,gate,materials,local,story,reveal) in enumerate(ROUTES):
        x=11+i*4
        tier=str(i+1)
        deps=["jump_calc","steel_plate pcb","core_o alloy_e","vitae mana prudentium synthesis","robur end polonium"][i]
        rows.extend([
            ("alloy_"+key,parent+" "+deps,x,6,"kubejs:infinity_"+tier,name+" • Sıçrama Çipi",story,
             materials+". Çalışma masasında "+name+" için çipi programla. Seyir arşivi bu hesabı kalıcı olarak saklayacak.",""),
            ("route_"+key,"alloy_"+key+" "+gate,x+1,6,"!kubejs:archive_console",name+" • Frekansı sabitle","Bu yolun izini bir daha kaybetmeyeceksin.",
             "Çipi arşivde Girdi’ye koy ve Kaydet’e bas. Kalkış için "+("evrensel sürücü ve 2.500" if i==4 else "gezegensel sürücü ve 1.000")+" WE hazırla. Çip sadece ilk kayıt sırasında harcanır.","bread 3"),
            ("arrived_"+key,"route_"+key,x+2,6,"!newworldcore:engine_room_controller",name+" • Gemiyi indir","Güvertedeki her şey seninle geliyor.",
             "El frenini bırak. N → Sefer → "+name+" ile motoru çalıştır. İniş tamamlanınca yerel rota seçebilir veya Dış kapıdan in ile yüzeye geçebilirsin. Dönüş uçuşu için de enerji ayır.",""),
            ("sample_"+key,"arrived_"+key,x+3,6,"!kubejs:sample_"+key,name+" • Saha kaydı",reveal,
             local+" al. Gemiden en az 96 blok uzaklaşıp açık havada yere bas. Malzemeyi ana elinde tut. N → Sefer → Numune al. Gemiye dön ile içeri geç. Yeni çip ve araştırmalar için tekrar örnek toplayabilirsin.","golden_apple 1" if i==4 else "torch 8")
        ])
        parent="sample_"+key
    return rows

SCIENCE = [
    ("source_gem","grid",9,5,"ars_nouveau:source_gem","Işık sıkıştırma","Mor kristal, köprüdeki kesik sinyali saklayabiliyor.","Ars Nouveau Imbuement Chamber içinde lapis veya ametist işle. Alternatif tarif için ametist, lapis ve kızıltaş kullan.","wheat_seeds 4"),
    ("inferium","source_gem",10,5,"mysticalagriculture:inferium_essence","Yeşil iz","Bitki dokusu sinyali her hasatta kopyalıyor.","Inferium cevheri ara veya iki kemik tozu, iki buğday tohumu ve Source Gem kullan. Kemik tozu için kompost da çalışır. Tohumluk ayır.","bone_meal 4"),
    ("mana","sample_koz",13,7,"botania:manasteel_ingot","Bir çiçeğin hafızası","Kızıl kumun titreşimi bir çiçeğin altında hızlandı.","Botania Pure Daisy ile Livingrock ve Livingwood hazırla. Endoflame ile yakıtı manaya çevir, Mana Spreader ile havuza aktar. Demiri havuza bırak.","coal 6"),
    ("prudentium","inferium",12,5,"mysticalagriculture:prudentium_essence","İkinci hasat","Bu öz, ısının olmadığı yerde de canlı kalıyor.","Inferium yetiştir. MATC Inferium Crystal veya uyumlu infüzyon kristalini Inferium ile kullan. Tarifi JEI üzerinden kontrol et.",""),
    ("vitae","sample_kiragi",16,7,"neovitae:tabula_rasa","Nabız kaydı","İkinci sesin de bir nabzı var.","Neo Vitae Ara Vitae sunağını kur. Kılavuzdan Essentia Vitae toplamayı öğren. Kırık derin kayrağı erit. Normal Deepslate bloğunu sunakta 1.000 EV ile işle. Yarık çipi ve Tabula Robur için levha ayır.",""),
    ("robur","vitae",21,5,"neovitae:tabula_robur","İkinci kalp","Gemi, canlı bir yolcu için ikinci bir dönüş bilekliği hazırlıyor.","Ara Vitae sunağını bir kademe yükselt. Tabula Rasa'yı 2.000 EV ile güçlendir. Mana havuzunda iki elmas dönüştür.","")
]

BRANCHES = [
    ("source_cell","source_gem cell","arseng:source_storage_cell_1k","Kaynak ağı","Ars Énergistique ile Source depolamasını ME ağına bağla."),
    ("bot_cell","mana cell","appliedbotanicalmachinery:mana_cell_1k","Mana arşivi","Applied Botanical Machinery ile mana kasasını ve 1k bileşeni birleştir. Gaia hazırlığı gerektiren ileri bir dal."),
    ("bio_cell","vitae automation","bmaddon:life_essence_storage_cell_1m","Yaşam ağı","Neo Vitae ve BM Addon ile yaşam özü depola. İleri ME hücrelerini gerektirir."),
    ("salvage","sample_koz","apotheosis:salvaging_table","Enkaz","Apotheosis ile ganimetleri parçala. Yeniden dövme için parçaları sakla."),
    ("spell","source_gem","irons_spellbooks:inscription_table","Kayıp alfabe","Iron's Spells ile büyü kitabına bir parşömen işle."),
    ("extended","automation cell","packagedexcrafting:basic_crafter","Paketli reçete","Extended Crafting ile ilk masayı kur. PackagedAuto üzerinden kalıp tanımla. Exact Inputs ile girdi sayısını kontrol et."),
    ("fusion","extended sample_yarik","packageddraconic:fusion_crafter","Yıldız ocağı","Draconic Evolution füzyon üretimini paketleme ağına bağla."),
    ("extreme","extended sample_yanki","packagedavaritia:extreme_crafter","Dokuz sıra","Re:Avaritia üretimini dokuz sıralı bir hatta taşı. Bu uzun vadeli proje evren geçişini kilitlemez."),
    ("hammer","workshop","immersiveengineering:hammer","Bir ses daha","Mühendis çekicini hazırla. Sakladığın demirden bir levha döv. Olukları, gemideki ilk onarım izlerine benziyor."),
    ("pressure_wall","air","pneumaticcraft:pressure_chamber_wall","Sızdırmaz","Sekiz güçlendirilmiş tuğlayı halka şeklinde diz. Bu duvarlar bir basınç odasının başlangıcı. Kompresörü bağlamadan önce valf ve cam için yer ayır."),
    ("monitor","cc","newworldcore:wall_ship","Kalp atışı","Bir yedek gemi durum paneli üret. Alt orta yuvaya tak ve yanlarını eşit sayıda camla doldur. Üstüne tam bir sıra daha ekle. FE, WE ve motor durumunu karşılaştır."),
    ("rod","orb","powah:energizing_rod_starter","Kıvılcım","Kasanın üstüne kuvars, altına dikey çubuk, iki yanına küçük kapasitör koy. Enerji çubuğunu kürenin yanına kur. Powah kablosunu çubuğun tabanına bağla."),
    ("imbuement","source_gem","ars_nouveau:imbuement_chamber","Mor kristaller","Archwood kalasları ve iki altınla bir Imbuement Chamber kur. İçine ametist koy ve ilk Source Gem kristalini gözle."),
    ("scroll","spell","irons_spellbooks:scroll_forge","Kayıp satır","Cilalı derin kayrak ve ağlayan obsidiyenle Scroll Forge yap. Yola çıkmadan önce bir kâğıt ve mürekkep ayır."),
    ("altar","inferium","mysticalagriculture:infusion_altar","Tohum odası","İki altın, kırmızı yün ve taşla Infusion Altar yap. Etrafında sekiz kaideye yer bırak. İlk tohum için malzemeleri tarif ekranından kontrol et."),
    ("blue","mana","botania:mana_diamond","Mavi ışık","Havuzda manayı biriktir. Bir elması havuza bırak ve çıkan mana elmasını al. Bu örneği seyir bilgisayarından uzakta sakla."),
    ("gem_case","salvage","apotheosis:ender_gem_case","Yıldız tozu","Bir Ender Gem Case yap. Enkazdan topladığın taşları çantanda ayrı ayrı taşımak zorunda kalmayacaksın."),
]
