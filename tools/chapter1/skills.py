"""Generate the five specializations beside the stable Sefer category."""
# Tree order: root, then two nodes on each of three branches.
# Numeric stats use the pinned Pufferfish attribute reward. The ship bonuses live in CrewSkills.
PAGES = {
    "hareket": ("Hareket","leather_boots","polished_deepslate",[
        ("stride","İlk adım","Yürüme ve koşma hızın %3 artar.","rabbit_foot","generic.movement_speed",.03),
        ("pace","Tempolu yürüyüş","Hareket hızına %4 daha ekler.","sugar","generic.movement_speed",.04),
        ("sprint","Uzun koşu","Hareket hızına %5 daha ekler.","golden_boots","generic.movement_speed",.05),
        ("balance","Denge","Eğilerek ilerleme katsayına 0,10 ekler.","leather_boots","player.sneaking_speed",.10),
        ("ledge","Yüksek basamak","Bir blok yüksekliğindeki basamakları yürüyerek çık.","smooth_stone_slab","generic.step_height",.41),
        ("landing","Yumuşak iniş","Güvenli düşüş mesafene 1 blok ekler.","feather","generic.safe_fall_distance",1),
        ("spring","Yaylı taban","Zıplama gücün %8 artar.","slime_ball","generic.jump_strength",.08)
    ]),
    "madencilik": ("Madencilik","iron_pickaxe","deepslate_bricks",[
        ("edge","Bilenmiş uç","Blok kırma hızın %5 artar.","flint","player.block_break_speed",.05),
        ("cut","Düz kesim","Blok kırma hızına %8 daha ekler.","iron_pickaxe","player.block_break_speed",.08),
        ("deep","Derin kazı","Blok kırma hızına %12 daha ekler.","diamond_pickaxe","player.block_break_speed",.12),
        ("leverage","Kaldıraç","Doğru aletle kazı verimliliğine 1 ekler.","lever","player.mining_efficiency",1),
        ("vein","Damar takibi","Doğru aletle kazı verimliliğine 2 daha ekler.","raw_gold","player.mining_efficiency",2),
        ("reach","Uzun sap","Bloklara erişimin 0,5 blok artar.","stick","player.block_interaction_range",.5),
        ("seabed","Deniz tabanı","Su altında kazı hızı katsayına 0,20 ekler.","prismarine_shard","player.submerged_mining_speed",.2)
    ]),
    "kesif": ("Keşif","spyglass","polished_blackstone",[
        ("trail","İz sürücü","Güvenli düşüş mesafene 1 blok ekler.","map","generic.safe_fall_distance",1),
        ("swim","Akıntı","Sudaki hareket verimliliğine 0,20 ekler.","cod","generic.water_movement_efficiency",.2),
        ("breath","Nefes","Su altı oksijen bonusuna 1 ekler.","nautilus_shell","generic.oxygen_bonus",1),
        ("survey","Haritacı","Arşivde L2 yapı analizi %20 az FE harcar.","paper",None,0),
        ("decode","Şifre çözücü","Arşivde L3 yapı analizi %20 az FE harcar.","amethyst_shard",None,0),
        ("mud","Bataklık yürüyüşü","Yavaşlatan zeminlerde hareket verimliliğine 0,20 ekler.","lily_pad","generic.movement_efficiency",.2),
        ("luck","Şanslı buluntu","Şans değerine 1 ekler. Şansı kullanan ganimet tablolarında etkilidir.","emerald","generic.luck",1)
    ]),
    "saglik": ("Sağlık","golden_apple","cracked_deepslate_bricks",[
        ("heart","Güçlü nabız","En yüksek canın 1 kalp artar.","apple","generic.max_health",2),
        ("stamina","Dayanıklılık","En yüksek canına 1 kalp daha ekler.","golden_carrot","generic.max_health",2),
        ("vitality","Yaşam gücü","En yüksek canına 1 kalp daha ekler.","golden_apple","generic.max_health",2),
        ("brace","Sağlam duruş","Geri savrulma direncine 0,10 ekler.","shield","generic.knockback_resistance",.10),
        ("blast","Şok emici","Patlama kaynaklı savrulma direncine 0,20 ekler.","obsidian","generic.explosion_knockback_resistance",.2),
        ("heat","Isı yalıtımı","Yanma süren %20 azalır.","magma_cream","generic.burning_time",-.2),
        ("impact","Darbe dağılımı","Düşme hasarın %20 azalır.","hay_block","generic.fall_damage_multiplier",-.2)
    ]),
    "muhendislik": ("Mühendislik","redstone","deepslate_tiles",[
        ("fuel","Reaktör bağlantısı","Powah yardımcı hattının aktarım tavanı %10 artar.","coal",None,0),
        ("press","Hassas baskı","Araştırma kartları ve kalıplar %10 az FE harcar.","copper_ingot",None,0),
        ("yield","Seri baskı","Kart ve kalıp baskı maliyetindeki indirim %20 olur.","comparator",None,0),
        ("charge","Akım denetimi","Aynı FE ile Quantum parçalarına %25 daha fazla AE yükle.","redstone_torch",None,0),
        ("regulator","Akım düzenleyici","Şarj kazancı %50 olur. Rezerv korunur.","repeater",None,0),
        ("kiln","Verimli araştırma","Süreli araştırmalar %10 az FE harcar.","book",None,0),
        ("casting","Düşük tüketim","Süreli araştırmalardaki FE indirimi toplam %20 olur.","comparator",None,0)
    ])
}

def generate(emit,icon):
    layout=[(0,0,None),(-62,-32,0),(-124,-64,1),(62,-32,0),(124,-64,3),(0,48,0),(0,96,5)]
    for key,(title,image,background,rows) in PAGES.items():
        path="newworldcore/puffish_skills/categories/"+key+"/"
        emit(path+"category",dict(title=title,unlocked_by_default=True,icon=icon(image),
             background=dict(texture="minecraft:textures/block/"+background+".png",width=16,height=16,position="tile")))
        skills,definitions,links={},{},[]
        for (node,name,desc,sprite,stat,value),(x,y,parent) in zip(rows,layout,strict=True):
            rewards=[]
            if stat:
                op="multiply_base" if stat in ("generic.movement_speed","generic.jump_strength","player.block_break_speed",
                                               "generic.burning_time","generic.fall_damage_multiplier") else "addition"
                rewards.append(dict(type="puffish_skills:attribute",data=dict(attribute=stat,value=value,operation=op)))
            skills[node]=dict(definition=node,x=x,y=y,root=parent is None)
            frame=dict(type="advancement",data=dict(frame="goal" if parent is None else "task"))
            definitions[node]=dict(title=name,description=desc,icon=icon(sprite),size=1.25,frame=frame,rewards=rewards)
            if parent is not None:
                links.append([rows[parent][0],node])
        emit(path+"skills",skills)
        emit(path+"definitions",definitions)
        emit(path+"connections",dict(normal=dict(bidirectional=links)))
