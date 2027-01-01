"""Ship plan, JEI material hints and the optional post-Köz extraction branch."""
from pathlib import Path
import gzip
from rooms import encode

# Actual ingredients only. Inspecting installed devices never requires carrying them.
GUIDES = {
    "galley_open":["newworldcore:galley_hob"],
    "med_scan":["newworldcore:med_chair","newworldcore:med_arm"],
    "med_heal":["minecraft:honey_bottle"],
    "rinse_suit":["newworldcore:rinse_column","newworldcore:rinse_jet","minecraft:water_bucket"],
    "galley_meal":["newworldcore:bridge_sandwich","minecraft:bread","minecraft:cooked_salmon","minecraft:carrot"],
    "galley_bottle":["newworldcore:galley_sink","minecraft:glass_bottle","minecraft:water_bucket"],
    "galley_crop":["newworldcore:grow_bed","newworldcore:grow_lamp","minecraft:bone_meal"],
    "suit_air":["minecraft:coal_block"], "suit_heat":["powah:dielectric_paste"],
    "suit_gravity":["minecraft:compass"],
    "return_stock":["minecraft:ender_pearl","minecraft:lapis_lazuli","minecraft:amethyst_shard","minecraft:gold_ingot"],
    "return_supplies":["newworldcore:field_canteen","newworldcore:bridge_sandwich"],
    "water_loop":["minecraft:coal"], "two_clocks":["minecraft:paper"],
    "gas_probe":["minecraft:copper_ingot"], "heat_curve":["minecraft:glass"],
    "lab":["minecraft:charcoal"], "grid":["minecraft:charcoal"],
    "patterns":["minecraft:redstone"], "network":["powah:steel_energized"],
    "density":["powah:dielectric_casing"], "stability":["kubejs:phase_crystal"],
    "propulsion":["kubejs:warp_lens"], "automation":["ae2:logic_processor"],
    "synthesis":["ae2:fluix_crystal"], "casting":["productivemetalworks:ingot_cast"],
    "kiln":["mbtool:mbtool","productivemetalworks:black_fire_bricks",
            "productivemetalworks:black_foundry_controller","productivemetalworks:black_foundry_tank",
            "productivemetalworks:liquid_heating_coil","productivemetalworks:black_foundry_drain",
            "productivemetalworks:foundry_tap","productivemetalworks:casting_table"],
    **{"route_"+k:["kubejs:infinity_"+str(i)] for i,k in enumerate(("koz","kiragi","arsiv","yarik","yanki"),1)}
}

def foundry():
    # Coordinates relative to the north-west corner of the unrotated preview.
    pieces = [
        ("liquid_heating_coil", [1,0,2], None),
        ("casting_table", [1,0,0], None),
        ("black_foundry_drain", [1,1,1], "north"),
        ("black_foundry_tank", [0,1,2], "west"),
        ("black_fire_bricks", [1,1,3], None),
        ("foundry_tap", [1,1,0], "north"),
        ("black_foundry_controller", [2,1,2], "east"),
    ]
    palette, blocks = [], []
    for name, pos, face in pieces:
        state = {"Name":"productivemetalworks:"+name}
        if face:
            state["Properties"] = {"facing":face}
        blocks.append(dict(pos=pos,state=len(palette)))
        palette.append(state)
    template = dict(DataVersion=3955,StructureGroup="Productive Metalworks",size=[3,2,4],
                    palette=palette,blocks=blocks,entities=[])
    return gzip.compress(b"\x0a\0\0"+encode(template)[1],mtime=0)

def miner_steps(step):
    step("void_ruby","pcb steel_plate recycle arrived_koz","voidminersremastered:rubetine_miner","Boşluğu dinle",
         "Köz’e indikten sonra iki çelik levha, baskılı devre ve örüntü kartıyla ilk denetleyiciyi yap. Yüzeyde ana kayaya veya boşluğa kadar açık bir kuyu seç. Geminin içinde çalışmaz.")
    step("void_frame","void_ruby","voidminersremastered:rubetine_frame","Kırmızı iskelet",
         "Denetleyiciye boş elle eğilerek sağ tıkla. Ön izlemeyi 20 Rubetine Frame ve 9 Glass Panel ile tamamla. 300 FE/t bağla. Bir çevrim 50 saniye sürer. İlk kademe Toprak Özü ve Metal Özü çıkarır. Çıkışı bir sandığa yönlendir.")
    step("void_panel","void_ruby","voidminersremastered:glass_panel","Işığın yolu",
         "Yapı panellerine cam ekle. Dokuz Glass Panel, alt halkadaki çerçevelerin içine yerleşir. Merkezdeki ışının aşağıya ulaşmasına izin ver.")
    step("void_earth","void_frame void_panel","kubejs:void_earth","Toprağın özü",
         "Bir Toprak Özü al. Gemideki Disintegrator girişine koy. Her biri depoda dört birim Earth sağlar. Özü çipe kaydedemezsin. Çipteki ham maddeler için doğru tankları bağla.")
    step("void_orange","void_frame void_panel","voidminersremastered:aurantium_miner","İkinci frekans",
         "Toprak ve Metal özlerini redstone ile birleştirerek turuncu kristal yap. Üst kademeler alt kademelerin özlerini de çıkarır. Sırayla Organik, Canlı, Değerli, Nether, Ender ve Kuantum özleri açılır.")
    step("void_blue","void_orange arrived_kiragi","voidminersremastered:azurine_miner","Soğuk hat",
         "Her yeni kristali bir önceki kademede elde ettiğin özlerle yap. Kırağı’da Oritech ve Ender IO ile mavi denetleyiciye geç. Önceki çerçeveleri de yükselt.")
    step("void_purple","void_blue arrived_arsiv","voidminersremastered:amethystine_miner","Arşivin yankısı",
         "Arşivde mana çeliğini özlerle birleştir. Mor denetleyiciye giden kristal zincirinde Ender özünü kullan.")
    step("void_rose","void_purple arrived_yarik","voidminersremastered:rosarium_miner","Kuantum akısı",
         "Yarık’taki atomik alaşım ve Kuantum Özü ile pembe kristalleri üret. Bir üst denetleyici için yıldız ve polonyum ayır.")
    step("void_last","void_rose arrived_yanki","voidminersremastered:ultimate_miner","Son kademe",
         "Yankı’da polonyumla son denetleyiciyi yap. Son depo yükseltmesi için Kuantum ve Ender özleriyle yıldız çekirdeği bas. Bu seviyede de çıkış yalnızca özdür. Tankları, enerji tüketimini ve ayrıştırma hızını dengele.")
