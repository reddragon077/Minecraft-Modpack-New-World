"""Reading order and layout. Page moves never change a quest, task or reward ID."""
# Space-separated columns. Commas put parallel tasks in separate rows.
PAGES = [
    ("00_bridge", "", "Gemi Tanıtımı", "aboard briefing suit me_tour matter_tour radar_tour mining_tour fe_tour engine_tour warp_tour clearance"),
    ("01_kurtarma", "", "Hayatta Kalma", "return_home bench stone tool,light,stash field_pack"),
    ("02_overworld", "", "Overworld", "trail horizon iron,copper,glass red,gold,amethyst quartz,pearl,scope"),
    ("03_ship", "", "Geminin Hafızası", "link console lab grid archive_room map archive"),
    ("04_rooms", "", "Gemi Donanımı", "key,capsule metals,refit kiln casting bus node service"),
    ("05_signal", "", "İlk Sinyal", "automation factory,synthesis end"),
    ("11_koz", "worlds", "Köz", "alloy_koz route_koz sample_koz"),
    ("12_kiragi", "worlds", "Kırağı", "alloy_kiragi route_kiragi sample_kiragi"),
    ("13_arsiv", "worlds", "Arşiv", "alloy_arsiv route_arsiv sample_arsiv"),
    ("14_yarik", "worlds", "Yarık", "alloy_yarik route_yarik sample_yarik"),
    ("15_yanki", "worlds", "Yankı • Evren II", "alloy_yanki route_yanki sample_yanki"),
    ("20_mekanism", "tech", "Mekanism", "power infuser circuit miner"),
    ("21_ae2", "tech", "Applied Energistics 2", "network charger,press fluix,logic drive terminal cell"),
    ("22_ae_auto", "tech", "AE2 • Otomasyon", "analyser,cpu wireless,assembler controller"),
    ("23_ae_cells", "tech", "AE2 • Hücreler", "chemical,compressed matter,source_cell bot_cell,bio_cell"),
    ("24_replication", "tech", "Replication", "patterns replica chip store identify mined recycle replicator"),
    ("25_celestech", "tech", "Celestech", "tablet stellar"),
    ("26_oritech", "tech", "Oritech", "core oretech"),
    ("27_aux", "tech", "Immersive Engineering", "workshop hammer"),
    ("27_air", "tech", "PneumaticCraft", "air pressure_wall"),
    ("27_cc", "tech", "CC: Tweaked", "cc monitor"),
    ("27_orb", "tech", "Powah", "orb rod"),
    ("28_packaged", "tech", "Packaged • Üretim", "extended fusion extreme"),
    ("30_ars", "magic", "Ars Nouveau", "source_gem imbuement"),
    ("30_ink", "magic", "Iron’s Spells", "spell scroll"),
    ("31_mystical", "magic", "Mystical Agriculture", "inferium prudentium,altar"),
    ("32_botania", "magic", "Botania", "mana blue"),
    ("33_vitae", "magic", "Neo Vitae", "vitae robur"),
    ("34_projecte", "magic", "ProjectE", "philosopher emc_link,emc_me,fuel"),
    ("35_apoth", "magic", "Apotheosis", "salvage gem_case"),
]
GROUPS={"worlds":"Gezegenler","tech":"Teknoloji","magic":"Büyü"}

def layout():
    for filename,_,_,grid in PAGES:
        if filename=="00_bridge":
            # Follow the tour downstairs after mining. The return path ends under the bridge.
            for i,key in enumerate(grid.split()):
                col=i if i<=6 else 12-i
                yield key,(filename,1.5*(col-3),-1.0 if i<=6 else 1.0)
            continue
        for col,names in enumerate(grid.split()):
            keys=names.split(",")
            for row,key in enumerate(keys):
                yield key,(filename, round(1.75*(col-1),2), 1.75*(row-(len(keys)-1)/2))
