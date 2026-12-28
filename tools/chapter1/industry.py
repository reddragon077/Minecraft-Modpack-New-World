"""Chapter 1 workshops. Each row is an actual inventory or server event.
Keep the original task IDs when moving a workshop to another page.
"""
# Required steps are linked to the expedition through AFTER below.
MAIN = [
    ("steel","infuser","mekanism:ingot_steel","İki kez karbon","Önce demiri karbonla zenginleştir. Aynı işlemi zengin demire uygula, çelik tozunu erit. Kalıp için dört çelik külçesi, şablon için bir demir külçesi ayır."),
    ("alloy","infuser","mekanism:alloy_infused","Hazneyi değiştir","Karbonu bitir veya boşalt. Kızıltaş ve demiri birleştir. Bir alaşımı kablo işleri için sakla."),
    ("shell","steel","mekanism:steel_casing","Bir makinenin iskeleti","Çelik, cam ve osmiyumla kasayı tamamla. Harcamadan önce stoktaki güç devrelerini say."),
    ("clay_mix","metals","productivemetalworks:fire_clay","Isıya dayanıklı harç","Kıyıdan kil ve kum topla. Beş kil topuyla dört kumu dama düzeninde birleştir. Seri üretim için birkaç parti hazırla."),
    ("refractory","clay_mix","productivemetalworks:fire_brick","Su buharı kesilene kadar","Harçları fırınla. Tuğlaları hemen blok yapma. Kontrolcü, tahliye ve tank için tekli tuğla gerekiyor."),
    ("pmw_control","refractory","productivemetalworks:black_foundry_controller","İkinci hayat","Yüksek fırını ateş tuğlalarıyla çevrele. Siyah kontrolcüyü üret. Yüksek fırın burada yalnızca tarif bileşeni."),
    ("pmw_tank","refractory","productivemetalworks:black_foundry_tank","Yakıtı ayır","Camı sekiz ateş tuğlasıyla çevrele. Siyah tank lav içindir. Erimiş cevher haznede kalacak."),
    ("pmw_base","refractory","productivemetalworks:liquid_heating_coil","Sıcak taban","Boş kova, bakır ve ateş tuğlasıyla sıvı ısıtma bobini yap. Atölyenin açık kısmında konsola en fazla 10 blok uzakta yere koy."),
    ("pmw_out","pmw_tank","productivemetalworks:black_foundry_drain","Akış yönü","Sekiz tuğladan siyah tahliye oluştur. Bobinin bir üstündeki hava bloğunu dört yandan kontrolcü, tank, tahliye ve ateş tuğlası bloğuyla sar. Üstü açık kalsın."),
    ("pmw_tap","pmw_out","productivemetalworks:foundry_tap","Bir damla bile kaybolmasın","Tahliyenin dış yüzüne musluğu tak. Musluğun hemen altında masa için boşluk bırak. Lavı tanka doldur."),
    ("pmw_table","pmw_tap","productivemetalworks:casting_table","Kalıp tezgâhı","Musluğun tam altına döküm masası koy. Küvet blok döker, ilk işin için masa gerekiyor."),
    ("pmw_cast","kiln steel","productivemetalworks:ingot_cast","İlk negatif","Boş masaya bir külçe koy. Haznede dört çelik külçesini erit. Sıvı 360 mB olunca musluğu aç. Soğuma bitince şablon külçe tüketilir. Kalıbı eline alıp tekrar masaya yerleştir."),
    ("ae_feed","press","ae2:energy_acceptor","Enerji sınırı","Enerji kabul birimi üret. Bir yüzünü FE kaynağına, diğerini ME hattına ayır. Gemi turunda gördüğün hattı örnek al."),
    ("ae_silicon","press","ae2:silicon","Kristal külü","Inscriber içinde kuvarsı toza çevir. JEI’de silikonun eritme tarifini aç ve uygun tozu fırınla. Bir kısmını cam için sakla."),
    ("ae_trace","ae_silicon","ae2:printed_silicon","Kalıbın izi","Silikon kalıbı ve silikonu Inscriber’a koy. Çıkan baskıyı ayır. İşlemciyi kapatırken kalıbı çıkarman gerekecek."),
    ("ae_wire","ae_feed fluix","ae2:fluix_glass_cable","Mor hat","Fluix cam kablosu hazırla. Enerji kabul birimini sürücüye bağlayacak kadar üret. Ağın açık renkli ışığı bağlantıyı gösterir."),
    ("ae_part","logic","ae2:cell_component_1k","Veri henüz kutusuz","Dört Certus kristali, dört kızıltaş ve mantık işlemcisini birleştir. Bileşeni gövdeye takmadan önce çantana al."),
    ("r_pipe","replica","replication:matter_network_pipe","İkinci şebeke","Bir madde borusu üret. FE kablosu ve madde borusu için iki ayrı yüz bırak. Tanımlama odasıyla depoya ortak bir hat çek."),
    ("r_tank","r_pipe","replication:matter_tank","Kapasite önce gelir","Madde tankını ağa ekle. Önce boş kapasiteyi kontrol et. Deneme için değersiz bir ham madde seç."),
    ("r_terminal","identify r_tank","replication:replication_terminal","Aradaki dil","Replication terminalini çip deposunun ağına bağla. Tanımlama odasında örnek bir nesne okut, adını terminalde ara."),
    ("r_motor","recycle","replication:replicator_motor","Hareketli çekirdek","Replicator motorunu üret. Ayrıştırıcıyı boşaltmadan önce hedef nesnenin madde dağılımını terminalde kontrol et."),
]

# Optional work orders have no repeatable material payouts.
SIDE = [
    ("enrich","shell","mekanism:enrichment_chamber","Kuru zenginleştirme","Bir zenginleştirme odası kur. İki ham demirin toplam çıktısını dökümhanenin iki ham demirden aldığı sıvı miktarıyla karşılaştır."),
    ("buffer","circuit","mekanism:basic_energy_cube","Fazla gücü tut","Enerji küpü yap. Girişi Powah tarafına, çıkışı makinelerine yönlendir. Reaktör dururken hat beslenebilmeli."),
    ("advanced","enrich buffer","mekanism:advanced_control_circuit","İkinci nesil devre","Temel devreyi alaşımlarla yükselt. Sonraki makine hattını ayrı bir enerji küpünden besle."),
    ("paste","power","powah:dielectric_paste","Yalıtım","Dielektrik macun hazırla. İlk reaktör gemide kurulu, bu parçaları onun dağıtım hattı için kullan."),
    ("casing_p","paste","powah:dielectric_casing","Sızdırmaz gövde","Macunla yalıtım çubuklarını üret, ardından dielektrik kasayı birleştir. Çubuk yönü için JEI’deki tarife bak."),
    ("wire_p","paste","powah:energy_cable_starter","İlk dal","Başlangıç kablosu yap. Kurulu reaktörden güç alan kabloya bir dal ekle. FE depolarının çalışmasını kesmeden bir makine besle."),
    ("hotsteel","rod wire_p","powah:steel_energized","Aynı anda iki metal","Enerji verilen çubukların menzilindeki küreye demir ve altın bırak. Dönüşüm bitene kadar küreyi boşaltma."),
    ("pattern_blank","cpu","ae2:blank_pattern","Boş örüntü","Boş örüntü üret. İlk kayıt için ağında malzemeleri bulunan basit bir tahta tarifi seç."),
    ("pattern_term","pattern_blank","ae2:pattern_encoding_terminal","Kaydı mühürle","Örüntü kodlama terminali üret. Bir üretim tarifi yaz ve çıktı adedini denetle."),
    ("provider","assembler pattern_term","ae2:pattern_provider","Sipariş teslimi","Örüntü sağlayıcıyı moleküler birleştiricinin yanına koy. Kodlanmış örüntüyü tak, terminalden küçük bir sipariş ver."),
    ("craft_term","terminal","ae2:crafting_terminal","Çalışma masası ağda","ME üretim terminali yap. Elindeki üretim masasından bir tarifi ağa taşı. Yanlışlıkla ağdaki tüm stoğu kullanma."),
    ("cell_glass","ae_part","ae2:quartz_glass","Kasayı gör","Kuvars tozunu camla birleştir. Sıradaki hücreler için boş gövdeleri yedekte tut."),
    ("cell_four","cell cell_glass","ae2:item_storage_cell_4k","Büyük yığınlar","4k eşya hücresi üret. Bir maddeye ayrılmış yüksek hacimli stokla küçük karışık stokları farklı hücrelere dağıt."),
    ("cell_format","cell_four","ae2:cell_workbench","Neyi tutacağını seç","Hücre tezgâhı kur. Bir boş hücreyi sadece sık gelen kazı ürünleriyle bölümle. Mevcut dolu hücreyi biçimlendirme."),
    ("r_shell","r_motor","replication:replicator_enclosure","Kapalı üretim","Replicator muhafazası üret. Boru hattını sonradan sökmemek için makinenin servis yüzünü boş bırak."),
    ("r_print","replicator","replication:matter_blueprint","Yedek desen","Madde planını hazırla. Önce ucuz bir örnekle doğrula, sonra nadir malzemenin kaydını sakla."),
    ("circuit_c","tablet","celestech:basic_circuit","Yedek devre","Temel Celestech devresini üret. Baskı devrelerini kopyalamadan önce hangi makinenin hangi devreyi kabul ettiğini JEI’de incele."),
    ("analysis_c","circuit_c","celestech:basic_analysis_chip","Numune günlüğü","Bir temel analiz çipi yap. Saha taramasını tabletin kayıtlarıyla karşılaştır."),
    ("visor_c","stellar analysis_c","celestech:advanced_analysis_chip","İkinci okuma","Gelişmiş analiz çipini üret. Aynı örneği iki aşamada izleyebilmek için temel çipten bir yedek bırak."),
    ("motor_o","core","oritech:motor","Dönüş mili","Oritech motoru üret. Bir makineye ayır, ikincisinin bileşenlerini JEI’ye sabitle."),
    ("core_o","motor_o","oritech:machine_core_2","İkinci çekirdek","İkinci seviye makine çekirdeğini hazırla. İlk devrenin yerini yeni çekirdeğin hangi parçalarının aldığını karşılaştır."),
    ("electrum_o","oretech","oritech:electrum_ingot","İki iletken","Elektrum külçesi hazırla. Envanterinde Oritech külçesini doğrula, diğer modların varyantlarını ayrı tut."),
    ("cut_ie","hammer","immersiveengineering:wirecutter","Keskin uç","Tel makası üret. Bakır levhayı ilk telin için kullan. Makası tezgâhta kaybetmemek için dayanıklılığını izle."),
    ("coil_ie","cut_ie","immersiveengineering:wirecoil_copper","Tel makarası","Bakır tel makarası hazırlayıp iki direk arasında bir boşluk bırak. Kabloyu yürüme hizasının üzerinden geçir."),
    ("conn_ie","coil_ie","immersiveengineering:connector_lv","Alçak gerilim","Alçak gerilim konnektörü hazırla. İki konnektörü makarayla bağla. Aktarımı küçük bir yükle dene."),
    ("tube","air","pneumaticcraft:pressure_tube","Basınç hattı","Basınç borusu üret. Kompresör ile hazne arasındaki hattı kısa tut. Basınç uyarısını izle."),
    ("gauge","tube","pneumaticcraft:pressure_gauge","İbreyi oku","Manometre üret ve hattın basıncını izle. İlk denemede kompresöre az yakıt koy."),
    ("valve","pressure_wall gauge","pneumaticcraft:pressure_chamber_valve","Odaya giriş","Basınç odası vanasını bir yüzün ortasına yerleştir. Duvarı tamamladıktan sonra boruyu bağla."),
    ("access_air","valve","pneumaticcraft:pressure_chamber_interface","Hava kilidi","Arayüz üret. Hazneyi açmadan malzemeyi içeri göndermek ve ürünü almak için yönleri ayrı ayarla."),
    ("modem","cc","computercraft:wired_modem","Makinenin sesi","Kablolu modem yap. Birini bilgisayara, diğerini uzaktaki envantere tak. Envanter tarafındaki modemi etkinleştir."),
    ("data_wire","modem","computercraft:cable","Veri yolu","İki modem arasına ağ kablosu döşe. Bilgisayardaki peripherals komutuyla bağlı cihazları gör."),
    ("speaker","monitor data_wire","computercraft:speaker","Sesli uyarı","Hoparlör üret ve bilgisayara bağla. Ekranda görülen düşük stok için kısa bir sesli uyarı tasarla."),
    ("pack_comp","automation","packagedauto:package_component","İş emri","Paket bileşeni üret. İlk toplu iş için üçten fazla malzeme isteyen bir tarif seç."),
    ("encoder","pack_comp","packagedauto:encoder","Satır satır","Kodlayıcı üret. Girdi miktarlarıyla çıktı adedini önce tek üretim için kaydet."),
    ("packager","encoder","packagedauto:packager","Paketle","Paketleyici üret. Ağdan gelen aynı tarife ait parçaları tek iş emrinde birleştir."),
    ("unpack","packager","packagedauto:unpackager","İstasyon teslimi","Paket açıcıyı hedef makineye bağla. Dolu paketin üretime tek seferde gittiğini izle."),
    ("jar_a","imbuement","ars_nouveau:source_jar","Kaynağı sakla","Kaynak kavanozu üret. İmbuement odasına yakın konumda boş kapasite ayır."),
    ("field_a","jar_a","ars_nouveau:agronomic_sourcelink","Tarlanın ritmi","Tarımsal kaynak bağını ekinlerin ve kavanozun yakınına kur. Büyüme sırasında kavanozu gözle."),
    ("ped_a","field_a","ars_nouveau:arcane_pedestal","Çemberin ilk taşı","Büyülü kaideyi yap. Merkezin çevresinde sekiz bileşene yer bırak."),
    ("altar_a","ped_a","ars_nouveau:enchanting_apparatus","Daireyi tamamla","Büyü aygıtını üret. Merkezin altına gerekli çekirdeği ekle ve tek bir tarifle çemberi dene."),
    ("ink","spell","irons_spellbooks:common_ink","Okunabilir satırlar","Sıradan mürekkep hazırla. İlk parşömenin okulunu seçerken mananı ve bekleme süresini incele."),
    ("scribe","scroll ink","irons_spellbooks:inscription_table","Kitaba işle","Yazı masası üret. Parşömeni kalıcı kitabına işlemeden önce boş bir yuva ayır."),
    ("cauldron","scribe","irons_spellbooks:alchemist_cauldron","Rengi yoğunlaştır","Simyacı kazanını kur. Mürekkep dönüştürme tarifinin gerektirdiği sıvıyı JEI’de kontrol et."),
    ("seed_base","inferium","mysticalagriculture:prosperity_seed_base","İlk tohum tabanı","Prosperity parçaları ve buğday tohumuyla tabanı hazırla. İlk hasadı yeniden ekim için ayır."),
    ("farm","inferium","mysticalagriculture:inferium_seeds","Tarla deneyi","Inferium tohumu yap. Yanındaki sıraya normal buğday ek ve iki ürünün gelişimini izle."),
    ("dais","altar seed_base","mysticalagriculture:infusion_pedestal","Sekiz yön","İnfüzyon kaidelerini üret. Sunağın gösterdiği noktalara yerleştir ve merkezdeki tohum için yolu açık tut."),
    ("tier3","farm prudentium","mysticalagriculture:tertium_essence","Üçüncü katman","Kristalin kalan kullanımlarını kontrol et. Tertium özü üretip daha yüksek seviye tohumlar için sakla."),
    ("basin","sample_koz","botania:apothecary_default","Taş çanak","Taç yaprağı çanağını hazırla. Su ve tohumla ilk saf papatyayı yetiştir."),
    ("living","basin","botania:livingwood","Odunun nabzı","Saf papatyanın çevresine kütükler yerleştir. Dönüşünce yaşayan odunu topla. Taşla ikinci turu yap."),
    ("pool","living","botania:mana_pool","Sığ göl","Yaşayan taşla mana havuzu yap. Üretici çiçekler için yanına alan bırak."),
    ("spreader","pool","botania:mana_spreader","Yeşil atış","Mana yayıcısı kur. Orman asasıyla havuza yönlendir ve ilk atışın hedefine ulaştığını gör."),
    ("rune","mana spreader","botania:runic_altar","Rün çizgileri","Rün sunağını yap. Mana beslemesini ayrı yayıcıya bağla. İlk rün için yaşayan taşı yanında tut."),
    ("vita_altar","sample_kiragi","neovitae:ara_vitae","Yaşam sunağı","Ara Vitae üret. Kaynağın boşalma hızını küçük bir denemeyle izle ve geri dönüş için sağlığını koru."),
    ("vita_orb","vita_altar","neovitae:blood_orb_weak","Zayıf küre","İlk kan küresini üret. Kişisel ağın ile sunak deposunun farklı olduğunu kontrol et."),
    ("vita_tier","robur vita_orb","neovitae:tabula_animata","Canlı levha","Canlı levhayı üret. Geliştirmeye başlamadan önce sunak seviyesini ve gereken kaynağı kontrol et."),
    ("dust_e","philosopher","projecte:low_covalence_dust","Bağ tozu","Düşük kovalans tozunu hazırla. Bir sonraki saklama ve dönüşüm tarifleri için bir kısmını ayır."),
    ("chest_e","dust_e","projecte:alchemical_chest","Dönüşüm öncesi","Simya sandığı üret. Nadir eşyalarla yakıt adaylarını ayrı tut."),
    ("mobius","fuel","projecte:mobius_fuel","Sıkıştırılmış ısı","Simya kömürünü felsefe taşıyla Mobius yakıtına dönüştür. Toplam EMC değerini denetle."),
    ("aeter","mobius","projecte:aeternalis_fuel","Bir çevrim daha","Aeternalis yakıtı üret. İlk yüksek maliyetli deneyden önce bir yedek sakla."),
    ("gemcut","gem_case","apotheosis:gem_cutting_table","Taşın yüzleri","Mücevher kesme masası kur. Birbirinin aynı iki taşı ayır ve yükseltme için eksik parçaları kontrol et."),
    ("reforge","salvage","apotheosis:simple_reforging_table","İkinci şans","Basit yeniden dövme masasını kur. İlk deneyi yedek bir aletle yap. Sefer zırhına dokunma."),
    ("sigil","gemcut reforge","apotheosis:sigil_of_withdrawal","Geri al","Sökme mührü üret. Yedek eşyadaki taşı hasarsız geri almak için JEI’de malzeme sırasını incele."),
    ("if_extract","factory","industrialforegoing:fluid_extractor","Ağacı kesmeden","Sıvı çıkarıcıyı bir kütüğe bakacak şekilde yerleştir. Lateks birikene kadar kütüğün ön yüzünü değiştirme."),
    ("if_latex","if_extract","industrialforegoing:latex_processing_unit","İki ayrı sıvı","Lateks işleme birimini kur. Su ile lateksi ayrı hatlardan besle ve küçük kauçuk parçalarını biriktir."),
    ("if_plastic","if_latex","industrialforegoing:plastic","Esnek gövde","Küçük parçaları kuru kauçuk hâline getir ve erit. İlk plastik levhayı ilerideki makine kasasına ayır."),
]

AFTER = {
    "circuit":"alloy", "metals":"power", "archive_room":"power",
    "kiln":"pmw_control pmw_table pmw_base", "casting":"pmw_cast",
    "logic":"ae_trace", "drive":"ae_wire", "cell":"ae_part",
    "mined":"r_terminal", "replicator":"r_motor", "automation":"shell",
    "orb":"casing_p", "oretech":"core_o", "miner":"advanced",
    "extended":"unpack", "scroll":"ink", "blue":"spreader", "gem_case":"reforge",
}
QUANTITIES={"refractory":8,"steel":4,"r_pipe":2,"ae_wire":2,"alloy":2,"paste":4,"tube":2,"dais":8,"data_wire":2,"mobius":4}

def expand(original, optional):
    rows=list(original)
    for index,(key,parents,item,title,hint) in enumerate(MAIN+SIDE):
        amount=QUANTITIES.get(key,1)
        goal=f"Tek yığında {amount} adet" if amount>1 else "Bir adet edin"
        rows.append((key,parents,index,90,item,title,goal,hint,""))
    optional.update(r[0] for r in SIDE)
    pending=[(k,(parents+" "+AFTER.get(k,"")).strip(),*rest) for k,parents,*rest in rows]
    ordered=[]
    seen=set()
    while pending:
        ready=[r for r in pending if set(r[1].split())<=seen]
        assert ready, [r[:2] for r in pending]
        for r in ready:
            assert r[0] not in seen
            ordered.append(r)
            seen.add(r[0])
            pending.remove(r)
    return ordered
