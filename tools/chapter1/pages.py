"""Reading order and layout. Page moves never change a quest, task or reward ID."""
# Space-separated columns. Commas put parallel tasks in separate rows.
PAGES = [
    ("00_bridge", "", "Gemi Tanıtımı", "aboard briefing suit me_tour matter_tour radar_tour mining_tour fe_tour engine_tour warp_tour clearance"),
    ("01_kurtarma", "", "Hayatta Kalma", "return_home bench stone tool,light,stash field_pack locker"),
    ("01_galley", "", "Gemi Mutfağı", "galley_open,galley_water galley_meal,galley_bottle galley_balance,galley_crop"),
    ("01_care", "", "Revir ve Arındırma", "med_scan,rinse_check med_heal,rinse_suit"),
    ("02_overworld", "", "Overworld", "trail horizon echo_data iron,copper,glass red,gold,amethyst quartz,pearl,scope"),
    ("03_ship", "", "Geminin Hafızası", "console lab grid link archive_room map archive"),
    ("04_rooms", "", "Gemi Donanımı", "key,capsule metals,refit bus node service"),
    ("05_signal", "", "İlk Sinyal", "automation factory,synthesis end"),
    ("06_motor", "", "İlk uçuş", "stability propulsion drive_install jump_calc"),
    ("07_station", "", "İstasyon 11", "pump_sample,relay_tapes water_loop,two_clocks gas_probe,time_shift well_trace heat_curve"),
    ("08_preflight", "", "Köz Hazırlığı", "suit_air,suit_heat,suit_gravity suit_check,return_stock,drive_ready return_supplies,warp_ready"),
    ("11_koz", "worlds", "Köz", "alloy_koz route_koz arrived_koz sample_koz"),
    ("12_kiragi", "worlds", "Kırağı", "alloy_kiragi route_kiragi arrived_kiragi sample_kiragi"),
    ("13_arsiv", "worlds", "Arşiv", "alloy_arsiv route_arsiv arrived_arsiv sample_arsiv"),
    ("14_yarik", "worlds", "Yarık", "alloy_yarik route_yarik arrived_yarik sample_yarik"),
    ("15_yanki", "worlds", "Yankı • Evren II", "alloy_yanki route_yanki arrived_yanki sample_yanki"),
    ("19_foundry", "tech", "Productive Metalworks", "clay_mix refractory pmw_control,pmw_base,pmw_tank pmw_out pmw_tap pmw_table kiln pmw_cast casting"),
    ("20_mekanism", "tech", "Mekanism", "infuser alloy,steel circuit,shell buffer,enrich advanced miner polonium"),
    ("21_ae2", "tech", "Applied Energistics 2", "network charger,press fluix,ae_silicon,ae_feed ae_wire,ae_trace logic drive,ae_part terminal cell"),
    ("22_ae_auto", "tech", "AE2 • Otomasyon", "analyser,cpu,craft_term wireless,assembler,pattern_blank controller,pattern_term provider"),
    ("23_ae_cells", "tech", "AE2 • Hücreler", "cell_glass chemical,compressed,cell_four matter,source_cell,cell_format bot_cell,bio_cell"),
    ("24_replication", "tech", "Replication", "patterns chip store identify r_terminal r_pipe,r_tank recycle mined replica r_motor r_shell,replicator r_print"),
    ("24_void", "tech", "Void Miner • Madde Özleri", "void_ruby void_frame,void_panel void_earth,void_orange void_blue void_purple void_rose void_last"),
    ("25_celestech", "tech", "CelesTech • Yan görevler", "tablet stellar,circuit_c analysis_c visor_c"),
    ("26_oritech", "tech", "Oritech", "core motor_o core_o oretech electrum_o alloy_e"),
    ("27_aux", "tech", "Immersive Engineering", "coke_brick coke workshop hammer steel_plate cut_ie coil_ie conn_ie"),
    ("27_air", "tech", "PneumaticCraft", "air pressure_wall,tube gauge valve access_air pcb"),
    ("27_cc", "tech", "Köprü ekranları", "cc monitor,modem data_wire speaker"),
    ("27_orb", "tech", "Powah", "power paste casing_p,wire_p orb rod hotsteel density"),
    ("28_packaged", "tech", "Packaged • Üretim", "pack_comp encoder packager unpack extended fusion,extreme"),
    ("29_foregoing", "tech", "Industrial Foregoing", "if_extract if_latex if_plastic"),
    ("30_ars", "magic", "Ars Nouveau", "source_gem imbuement jar_a field_a ped_a altar_a"),
    ("30_ink", "magic", "Iron’s Spells", "spell ink scroll scribe cauldron"),
    ("31_mystical", "magic", "Mystical Agriculture", "inferium prudentium,altar,seed_base farm,dais tier3"),
    ("32_botania", "magic", "Botania", "basin living pool spreader mana blue,rune"),
    ("33_vitae", "magic", "Neo Vitae", "vita_altar vitae,vita_orb robur vita_tier"),
    ("35_apoth", "magic", "Apotheosis", "salvage reforge gem_case gemcut sigil"),
]
GROUPS={"worlds":"Gezegenler","tech":"Teknoloji","magic":"Büyü"}

def layout():
    for filename,_,_,grid in PAGES:
        if filename=="00_bridge":
            # Follow the tour downstairs after mining. The return path ends under the bridge.
            for i,key in enumerate(grid.split()):
                col=i if i<=6 else 12-i
                yield key,(filename,1.5*(col-3),-1.0 if i<=6 else 1.0)
            for i,key in enumerate(("clone_sample","clone_ready","recover_item")):
                yield key,(filename,1.5*(i-3),3.0)
            continue
        for col,names in enumerate(grid.split()):
            keys=names.split(",")
            for row,key in enumerate(keys):
                yield key,(filename, round(1.75*(col-1),2), 1.75*(row-(len(keys)-1)/2))
