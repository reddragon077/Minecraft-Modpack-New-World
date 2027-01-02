"""One progression graph. Inventory events are for acquired products, station events for installed hardware."""
from industry import expand

def revise(rows,optional):
    original=expand(rows,optional)
    by={r[0]:list(r) for r in original}
    def step(key,deps,item,title,hint):
        if key in by:
            r=by[key]
            r[1],r[4],r[5],r[6],r[7]=deps,item,title,"Tanık • "+title,hint
        else:
            by[key]=[key,deps,100+len(by),101,item,title,"Tanık • "+title,hint,""]
    def gate(key,deps):
        by[key][1]=deps
    step("locker","field_pack","mbtool:mbtool","Acil durum deposu","Ara kattaki bakım fıçısını aç (X −4 Y 124 Z −21). Saha çantan hazır olunca Multi Builder Tool’u çantana al. Görev tamamlanınca aleti fıçıya geri koy. Kalıp, iki bakım parçası ve Memory Chip de gemide kalsın. Araştırma ve seyir konsollarını ara kata yerleştir. Bakım parçasını kaybedersen dört ham demir, iki ham bakır, iki cam ve bir kızıltaşla yenileyebilirsin.")
    step("power","locker","!powah:reactor_starter","Karanlıktan çıkış","Alt katta X 0 Z −29 ark reaktörü yakıtsız çalışır. Ana FE matrisinden gemi ve makineleri birlikte besler. Araştırmalarla 2.000’den en fazla 100.000 FE/t üretime çıkar. Ek üretim için X 7 Y 110 Z −27 konumundaki Powah Starter’a depodan aldığın uraninit, kömür, kızıltaş ve suyu ver. Çalışırken enerjiyi kontrol et.")
    step("console","power echo_data glass","!kubejs:research_console","Köprünün yanı","Bakım fıçısından aldığın araştırma konsolunu köprüye komşu ara kat odasına yerleştir. Dürbün gerekmiyor. Sağ tıkla.")
    step("lab","console","!kubejs:research_console","İlk kayıt","Panelin Girdi yuvasına odun kömürü koy. Çalışma sürerken kapanabilir. Tek bir araştırma çalışır. Güç kesilirse ilerleme korunur.")
    step("grid","lab","!kubejs:grid_board","İlk devre","Odun kömürünü laboratuvarda işle. 2 dakika ve 25.000 FE. Sonuç çantana gelir. Sonraki baskılar anlıktır.")
    step("archive_room","grid","!kubejs:archive_console","Seyir arşivi","Depodaki seyir arşivini araştırma masasının yanına yerleştir. Kayıtlar sekmesinden Tarama ile yerinde incelediğin bir yapıyı seç.")
    step("metals","grid power","!kubejs:metal_die","Cevherin hafızası","Radarla bir demir veya bakır yatağı bul. Yatağın yatayda 48 blok yakınına gel ve N → Tarama ile jeolojik kaydı doğrula. Güç devresiyle Sefer kazmanı yükseltebilirsin. Yatakla eşleşen ham metalden iki tane ayır. Birini konsolda araştır (3 dakika, 50.000 FE), diğerini ilk döküm için sakla.")
    step("pmw_control","refractory","productivemetalworks:black_foundry_controller","Ergitme gözü","Bakım parçalarından birini sekiz ateş tuğlasıyla çevrele. Bu sayede ilk kontrolcü için külçe gerekmez.")
    step("pmw_base","refractory","productivemetalworks:liquid_heating_coil","Sıcak taban","İkinci bakım parçası, beş kırık taş ve üç ateş tuğlasıyla ısıtıcı yap. Isıtıcıyı gemide bırak. Yanına iki boş kova al. Lav gölünde iki ayrı kaynak bloğuna sağ tıkla. Bir kovayı tanka boşalt, diğerini Powah macunu için sakla. Akan lav kovaya girmez.")
    step("pmw_out","pmw_tank","productivemetalworks:black_foundry_drain","Tahliye","Siyah tahliyeyi hazırla. Bobin, kontrolcü ve diğer parçalar kurulum için çantanda kalsın.")
    step("pmw_tap","pmw_out","productivemetalworks:foundry_tap","Akış denetimi","Bir musluk üret. Kurulum aleti bunu tahliyenin kuzey yüzüne takacak.")
    step("pmw_table","pmw_tap","productivemetalworks:casting_table","Döküm masası","Bir döküm masası üret. Küvet blok döker. İlk külçe için masaya ve bakım deposundaki kalıba ihtiyacın var.")
    step("kiln","metals pmw_control pmw_table pmw_base","!productivemetalworks:black_foundry_controller","Yedi parça","Reaktör odasında düz 3×4 yer ayır. Önerilen zemin X 3 Y 109 Z −30. Yedi parçayı çantana al. Multi Builder Tool ile havaya eğilerek sağ tıkla. Yapı seç → Productive Metalworks → Gemi Dökümhanesi planını seç. Ön izlemeyi zemine oturt ve sağ tıkla. Elle kurduysan siyah kontrolcüyü aç. Tanka lav doldur. Elektronik araştırmasından sonra ve Köz’de birer kat ekleyebilirsin. Her kat için dört Black Fire Bricks taşı ve aletle kontrolcüye eğilerek sağ tıkla.")
    step("pmw_cast","kiln","productivemetalworks:ingot_cast","Kaza öncesinden","Depodaki külçe kalıbını döküm masasına koy. Kalıbı kaybettiysen sekiz tuğla ve bir kil topuyla yenileyebilirsin.")
    step("casting","kiln pmw_cast","!productivemetalworks:casting_table","İlk külçe","Tanka lav doldur. Musluğun altındaki masaya külçe kalıbını yerleştir. Siyah kontrolcüye ham bakır veya ham demir koy. Metal eriyince musluğu aç. Soğuyan külçeyi almak için döküm masasına boş elle sağ tıkla. Kalıp masada kalır.")
    for key,label in [("iron","Demir"),("copper","Bakır"),("gold","Altın")]:
        step(key,"casting","minecraft:"+key+"_ingot",label+" dökümü","PMW haznesinde ham metali erit. Musluktan kalıba dök ve soğumuş külçeyi al. Fırın ve yüksek fırın külçe üretmez.")
    step("red","iron","redstone","Kızıltaş","Kazmanı güç devresiyle geliştir. Kızıltaşı örüntü ve elektronik için sakla.")
    step("density","hotsteel","!powah:dielectric_casing","Enerjiyi yoğunlaştır","Enerjili çeliği aldıktan sonra ayırdığın dielektrik kasayı araştırma konsoluna ver. 8 dakika ve 250.000 FE karşılığında iki faz kristali alırsın. Birini Warp kararlılığına, diğerini Köz çipine sakla.")
    step("network","metals density","!kubejs:network_board","ME bağlantısı","Yoğunlaştırma bitince bir enerjili çeliği laboratuvara ver. 5 dakika ve 150.000 FE karşılığında altı ME kartı alırsın. Kurulu ME ağını kullan. Kartları baskı makinesi, kalıplar ve Certus kristalleri için sakla.")
    step("patterns","metals red","!kubejs:pattern_board","Maddeyi tanı","Metalürjiden sonra araştırma konsoluna bir kızıltaş ver. Örüntü araştırması 5 dakika sürer ve temel maliyeti 100.000 FE’dir. Gemiden çıkabilirsin. Dört karttan birini Köz çipi için sakla. Erken bitirdiysen ilk demir külçeni döküp Kızıltaş görevini aç. Araştırmayı tekrarlaman gerekmez.")
    uses=[
        ("ae_feed","network","ae2:energy_acceptor","ME beslemesini denetle","X 13 Y 125 Z 0 konumundaki enerji kabulcüsünü kontrol et."),
        ("ae_wire","ae_feed","ae2:fluix_glass_cable","ME hattını izle","Kabulcünün hemen yanındaki hazır ME kablosunu incele."),
        ("drive","ae_wire","ae2:drive","Hücreyi bul","X 13 Y 125 Z 1 konumundaki sürücüyü aç. Takılı hücreyi ve doluluk ışığını incele."),
        ("terminal","drive","ae2:crafting_terminal","Ağı kullan","Köprüde X 13 Y 129 Z ±2 konumundaki ME üretim terminalini aç. Bir eşya depola ve geri al."),
        ("store","chip","replication:chip_storage","Boş çipi yerleştir","X −13 Y 125 Z 1 konumundaki Chip Storage’ı aç. Depodan aldığın ilk çipi içine yerleştir."),
        ("identify","store","replication:identification_chamber","İlk örüntü","X −13 Y 125 Z −1 konumundaki tanımlama odasını aç. Ham demir veya bakırı örüntü tamamlanana kadar okut."),
        ("r_terminal","identify","replication:replication_terminal","Kayıt doğrulama","Köprüdeki Replication terminalini aç. Analiz ettiğin ham metalin listede olduğunu doğrula."),
        ("r_pipe","r_terminal","replication:matter_network_pipe","Boruyu izle","Alt kattaki Chip Storage yanındaki madde borusunu kontrol et."),
        ("r_tank","r_pipe","replication_tanks:metallic_tank_t1","Tanktaki madde","Kurulu tanklardan birini incele. Ayrıştırmadan sonra doluluk değişimini kontrol et."),
        ("recycle","r_tank","replication:disintegrator","Ayrıştırıcı","X −13 Y 125 Z 0 konumundaki ayrıştırıcıyı aç. Ucuz bir ham maddeyle dene. Çoğaltıcıyı daha sonra ekleyeceksin.")]
    for k,d,item,title,text in uses:step(k,d,"!"+item,title,text+" Kurulu bloğa sağ tıkla.")
    step("chip","patterns","replication:memory_chip","İlk bellek","Bakım fıçısındaki tek boş Memory Chip’i al. İlk tarama için kullan.")
    step("replica","patterns orb","replication:replica_ingot","Örüntü malzemesi","Raw Replica ve kızıltaşı Powah küresinde işle. İkinci çipi gerektiğinde kendin üretebilirsin.")
    step("press","network","ae2:inscriber","Baskı makinesi","Kalan enerjili çeliği ortaya, iki pistonu yanlarına koy. Dört köşeye demir, üst ortaya bakır, alt ortaya ME kartı yerleştir. Inscriber’ı FE hattına bağla. Kalıpları göktaşında bulabilir veya üretebilirsin.")
    step("automation","casting logic terminal","!kubejs:automation_board","Elektronik","İlk külçeyi döküp köprüdeki ME terminalini açtıktan sonra laboratuvara bir Logic Processor ver. 10 dakika ve 500.000 FE karşılığında altı otomasyon kartı alırsın.")
    step("stability","automation density","!kubejs:warp_lens","Dalgalanmayı bastır","Faz kristali ile Warp kararlılığını araştır. 15 dakika ve 1 milyon FE. 300 WE üzerindeki her 100 WE için aynı Girdi yuvasına bir Ender incisi yükle.")
    step("propulsion","stability","!kubejs:drive_key","Gezegensel itki","Warp merceğini laboratuvara koy. 20 dakika ve 2 milyon FE. Depo küçükse reaktörü çalışır bırak.")
    step("drive_install","propulsion fluix","newworldcore:engine_dimensional_drive","Gezegensel sürücü","Anahtar, enerjili çelik, işlemci, Fluix ve stabilizatörle sürücüyü üret. İnişten sonra motor kasasına sağ tıkla. Yükseltmeler → Gezegensel satırındaki boş yuvayı seç ve Kalıcı işle’ye bas. Sürücü çantandan alınır. Genel bakışta etkin olduğunu doğrula. Eski gemilerde sürücüyü motor odasına yerleştir, tara ve bütünleştir. Aktif sürücü olmadan uçuş başlamaz.")
    step("pump_sample","echo_data","!minecraft:water_bucket","İkinci kupa","N → Sefer → İstasyon 11. Yeryüzü’nde ilk inişten 112 blok ötede düz bir açıklıkta izi ölç. Konumu kontrol et ve yapıyı ortaya çıkar. Oymalı tüf paneline yaklaş. Sarnıcı ayır, tortuyu boşalt, suyu kaynat. Çekmeceyi açmayı unutma.")
    step("relay_tapes","echo_data","!minecraft:note_block","Sessiz Röle","İlk inişten en az 208 blok uzaklaş. İstasyon 11’de Sessiz Röle izini ölçüp yapıyı aç. Sigortayı tak. Plakadaki iki değeri ibrenin sıfırına göre düzelt. İki makarayı da kaydet.")
    step("water_loop","grid pump_sample","!minecraft:coal","S1 • Arıtma","Laboratuvarda İst. 11 sekmesini seç. Bir kömürle arıtmayı incele. 2 dk ve 25.000 FE. Artık pompa evinde matarayı doldurabilirsin.")
    step("two_clocks","grid relay_tapes","!minecraft:paper","S2 • İki saat","Laboratuvar → İst. 11. Bir kâğıt, 3 dk ve 75.000 FE. Arşivde yaşayan iki farklı saatin aynı kesintisini bul.")
    step("time_shift","two_clocks archive_room","!minecraft:clock","Kesinti çizgisi","Seyir arşivinde İst. 11’i aç. A ve B’de aynı anda elektrik kesilmiş. B’nin saatini A’ya göre düzelt. İbrenin sıfırıyla karıştırma.")
    step("gas_probe","water_loop two_clocks casting metals","!minecraft:copper_ingot","S3 • Gaz sondası","Laboratuvarda İst. 11’i seç. Bir bakır külçesiyle sondayı incele. 3 dk ve 50.000 FE. Bu, normal güç kartı baskısından ayrı bir işlem.")
    step("well_trace","time_shift gas_probe","!minecraft:iron_bars","On Bir Kuyusu","İlk inişten en az 384 blok ötede İstasyon 11’den kuyu izini ölç ve aç. Havayı dışarı ver. 3 sn sonra ölçümü başlat. 11 sn boyunca paneli açık tut. İlk yükselişte sondayı çekme.")
    step("heat_curve","well_trace","!minecraft:glass","S4 • Isı eğrisi","Laboratuvar → İst. 11. Bir cam, 5 dk ve 200.000 FE. Isıl astar daha hızlı dengelenir. Çalışan filtre toksin yükünü azaltır. Tanık artık Köz rotasını hesaplayabilir.")
    step("jump_calc","drive_install mined map recycle terminal heat_curve","!kubejs:course_data","Kayıp koordinatlar","İstasyon 11 ısı eğrisi, ME terminali, ayrıştırıcı, ilk gemi kazımı ve L2 analizinden sonra hasarlı seyir kartını araştırma konsoluna ver. 30 dakika ve 3 milyon FE. Köprüde Yakıt Toplama’yı aç. Her yönde 1.000 WE gerekir. Hedefte yeniden dolum için de 7 inci, reaktör yakıtı ve su götür.")
    step("coke_brick","sample_koz","immersiveengineering:cokebrick","Sıcak taş","Köz’deki kilden ve kumdan kok fırını tuğlalarını hazırla. Gemiye ilk ek odayı artık alabilirsin.")
    step("coke","coke_brick","immersiveengineering:coal_coke","Kömürü işle","3×3×3 kok fırınını mühendis çekiciyle kur. Kömürden kok ve kreozot elde et.")
    step("workshop","coke","immersiveengineering:workbench","Sanayi tezgâhı","Kreozot ile işlenmiş tahta üret. Köz numunesi ve güç devresiyle tezgâhı yap.")
    step("steel_plate","workshop hammer","immersiveengineering:plate_steel","Çelik levha","Kok ve demirle IE yüksek fırınında çelik üret. Çekiç veya metal presle iki levha hazırla.")
    step("air","steel_plate","pneumaticcraft:air_compressor","İlk basınç","Basınç borusu, güçlendirilmiş tuğla, Köz numunesi ve güç devresiyle kompresörü kur.")
    step("pcb","air pressure_wall","pneumaticcraft:printed_circuit_board","Hassas devre","Basınç odasını kur. UV ve asit işlemlerini tamamla. Transistör ve kapasitörle devre kartını bitir. Kırağı çipinde kullan.")
    step("core","sample_kiragi","oritech:machine_core_1","Modüler çekirdek","Kırağı numunesini, tahta ve bakırı bir güç devresine bağla.")
    step("alloy_e","sample_kiragi","enderio:conductive_alloy_ingot","İletken alaşım","Ender IO alaşım fırınında iletken alaşımı hazırla. Arşiv için ayır.")
    step("polonium","sample_yarik advanced","mekanism:pellet_polonium","İkinci evren","Mekanism yakıt zincirini kur. Radyoaktif atığı güvenli şekilde işleyerek polonyum peleti üret. Sürücü ve çip için ayrı stok tut.")
    gate("infuser","sample_yarik")
    step("infuser","sample_yarik","mekanism:metallurgic_infuser","Metale yeni özellikler","Yarık numunesi, demir, osmiyum ve güç devresiyle ilk Metallurgic Infuser’ı üret.")
    step("steel","infuser","mekanism:ingot_steel","Karbonu bağla","Demiri iki kez karbonla işle. Çelik tozunu kömürle birlikte Powah küresine koy.")
    gate("source_gem","sample_arsiv")
    gate("mana","sample_arsiv")
    gate("vitae","sample_arsiv")
    gate("synthesis","automation mined")
    gate("mined","identify r_terminal recycle")
    gate("cell","terminal ae_part")
    gate("r_motor","recycle replica synthesis")
    gate("factory","automation shell")
    gate("stellar","tablet shell")
    gate("end","replicator cell archive factory node pearl scope link")
    gate("paste","power casting")
    gate("orb","grid casing_p")
    gate("hotsteel","rod wire_p")
    gate("hammer","sample_koz")
    gate("motor_o","core")
    gate("core_o","motor_o")
    gate("enrich","shell")
    gate("advanced","enrich buffer")
    gate("buffer","circuit")
    # All non-optional steps must be reachable from the same final objective.
    from workshop import miner_steps
    miner_steps(step)
    from preflight import lessons
    lessons(step,by)
    required=set()
    def visit(k):
        if k in required:return
        required.add(k)
        for dep in by[k][1].split():visit(dep)
    visit("sample_yanki")
    optional.clear()
    optional.update(set(by)-required)
    ordered=[]
    seen=set()
    while len(ordered)<len(by):
        ready=[tuple(r) for r in by.values() if r[0] not in seen and set(r[1].split())<=seen]
        assert ready,[(k,r[1]) for k,r in by.items() if k not in seen]
        ordered.extend(ready)
        seen.update(r[0] for r in ready)
    return ordered
