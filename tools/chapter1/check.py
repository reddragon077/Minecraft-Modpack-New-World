"""Validate generated progression against a real server's item and recipe exports."""
import gzip
import argparse
import zipfile
import json
import re
from pathlib import Path
from collections import defaultdict
from quests import ROOT, FTB, ADV, ROWS, NS, OPTIONAL, node, uid, full
from rooms import ROOMS, build

def crew_pages(items=None):
    from skills import PAGES
    source=ROOT/"kubejs/data/newworldcore/puffish_skills"
    load=lambda path:json.loads((source/(path+".json")).read_bytes())
    order=load("config")["categories"]
    assert order==["sefer","hareket","madencilik","kesif","saglik","muhendislik"]
    assert list(PAGES)==order[1:]
    for file,key in [("pack-lock.json","addons"),("manifest.json","files")]:
        projects={a["projectID"] for a in json.loads((ROOT/file).read_bytes())[key]}
        assert not {1397003,431725} & projects
    for page in order:
        data=lambda key:load("categories/"+page+"/"+key)
        skills=data("skills")
        defs=data("definitions")
        links=data("connections")["normal"]["bidirectional"]
        if page=="sefer":
            assert ["pulse","air"] in links and ["air","tank"] in links
            for key,minutes in zip(("pulse","air","tank"),(20,25,30)):
                assert "5 dakika ekler" in defs[key]["description"] and f" {minutes} dakika" in defs[key]["description"]
        category=data("category")
        assert category["unlocked_by_default"] and category["title"]
        assert len(skills)==7 and set(skills)==set(defs)
        assert len(set((s["x"],s["y"]) for s in skills.values()))==7
        seen={k for k,s in skills.items() if s["root"]}
        assert len(seen)==1 and len(links)==6
        for _ in range(6):
            seen.update(k for parent,k in links if parent in seen)
        assert seen==set(skills)
        scripted={"kesif":{"survey","decode"},"sefer":set(skills),"muhendislik":set(skills)}
        assert {k for k,v in defs.items() if not v["rewards"]}==scripted.get(page,set())
        for k,v in defs.items():
            assert skills[k]["definition"]==k and v["title"] and v["description"]
            if items is not None:
                assert v["icon"]["data"]["item"] in items and category["icon"]["data"]["item"] in items
    print("6 crew pages, 42 connected skills, old English pack absent")

def check():
    crew_pages()
    from pages import PAGES,layout
    pages={p.stem:p.read_text("utf8") for p in (FTB/"chapters").glob("*.snbt")}
    assert set(pages)=={p[0] for p in PAGES}
    assert len(list(layout()))==len(set(pos for key,pos in layout()))==len(ROWS)
    for key,(page,x,y) in layout():
        assert f'id: "{uid(key)}"' in pages[page]
    graph="\n".join(pages.values())+(FTB/"chapter_groups.snbt").read_text("utf8")
    assert not (FTB/"chapters/1111.snbt").exists()
    en=(FTB/"lang/en_us.snbt").read_bytes()
    assert en==(FTB/"lang/tr_tr.snbt").read_bytes()
    keys=set()
    rows=set()
    ids=re.findall(r'\bid: "([0-9A-F]{16})"',graph)
    assert len(ids)==len(set(ids))
    for key in ("kiln","casting"):
        assert uid("reward."+key) in ids and uid("task."+key) in ids
    # The sample, Certus and first processor budgets in the guide rely on these rewards.
    rewards={row[0]:row[-1] for row in ROWS}
    for key,expected in (("map","amethyst_shard 1"),("network","quartz 2"),("charger","amethyst_shard 2"),
                         ("press","iron_ingot 4")):
        assert rewards[key]==expected,(key,rewards[key])
    # Stable opening progress across the .77 → .78 page split.
    for name, quest, task in (
        ("aboard","183040ECB7F7D8C1","18D931EFC872DB13"),
        ("return_home","16AC4F61E36D4561","1EE688F3ECC65B73"),
        ("bench","12066A6447D83EA2","12D9F931CABDA139"),
        ("stone","18CA03A46B0378D8","1E29F29BE38A9535"),
    ):
        assert uid(name)==quest and uid("task."+name)==task and {quest,task} <= set(ids)
    deps={k:set(parents.split()) for k,parents,*_ in ROWS}
    assert {"tablet","stellar","circuit_c","analysis_c","visor_c"} <= OPTIONAL
    assert "end" not in OPTIONAL and deps["end"]==set("replicator cell archive factory node pearl scope link".split())
    signal=next(line for line in pages["05_signal"].splitlines() if uid("end") in line)
    assert uid("stellar") not in signal and uid("tablet") not in signal
    chain="aboard briefing suit me_tour matter_tour radar_tour mining_tour fe_tour engine_tour warp_tour clearance return_home".split()
    for first,second in zip(chain,chain[1:]):
        assert deps[second]=={first}
    assert 'id: "36AC010000000001"' in pages['01_kurtarma']
    assert 'hide_quest_until_deps_complete: true' in pages['01_kurtarma']
    assert all(uid(k) in pages['00_bridge'] for k in chain[:-1])
    for key,parent in (("clone_sample","suit"),("clone_ready","clone_sample"),("recover_item","clone_ready")):
        assert key in OPTIONAL and deps[key]=={parent} and uid(key) in pages["00_bridge"]
    assert deps["field_pack"]=={"tool","light","stash"}
    for page in ("01_galley","01_care","08_preflight"):
        assert "\tdisable_toast: true" in pages[page], page
        for key,(name,x,y) in layout():
            if name==page:
                assert key in OPTIONAL and f'advancement: "{NS+key}"' in pages[page],key
    assert deps["galley_water"]==deps["galley_open"]==deps["med_scan"]==deps["rinse_check"]=={"suit"}
    assert deps["med_heal"]=={"med_scan"} and deps["rinse_suit"]=={"rinse_check"}
    assert deps["galley_meal"]=={"galley_open"} and deps["galley_balance"]=={"galley_meal"}
    assert deps["galley_bottle"]=={"galley_water"} and deps["galley_crop"]=={"galley_bottle","grid"}
    assert 'id: "'+uid("reward.galley_water")+'", item: { id: "minecraft:honey_bottle", count: 1 }' in pages["01_galley"]
    assert deps["suit_check"]=={"suit_air","suit_heat","suit_gravity"}
    # The AE2 tour can be incomplete even after a first flight in .112.
    assert deps["suit_gravity"]==deps["drive_ready"]==deps["return_stock"]=={"metals"}
    assert deps["warp_ready"]=={"drive_ready","return_stock"}
    assert deps["jump_calc"]==set("drive_install mined map recycle terminal heat_curve".split())
    from industry import QUANTITIES
    assert {"pmw_cast","kiln"} <= deps["casting"] and "power" in deps["metals"]
    assert {"pmw_table","pmw_control","pmw_base"} <= deps["kiln"]
    assert all(len(grid.split())>=3 for _,group,_,grid in PAGES if group in {"tech","magic"})
    assert deps["trail"]=={"field_pack"} and deps["horizon"]=={"trail"}
    assert deps["echo_data"]=={"horizon"} and deps["console"]=={"power","echo_data","glass"}
    assert "echo_data" not in OPTIONAL and uid("echo_data") in pages["02_overworld"]
    # Every field step is server evidence. The two lead sites remain independent.
    dependencies={k:set(parents.split()) for k,parents,*_ in ROWS}
    required={
        "pump_sample":{"echo_data"}, "relay_tapes":{"echo_data"},
        "water_loop":{"grid","pump_sample"}, "two_clocks":{"grid","relay_tapes"},
        "gas_probe":{"water_loop","two_clocks","metals","casting"},
        "time_shift":{"two_clocks","archive_room"},
        "well_trace":{"gas_probe","time_shift"}, "heat_curve":{"well_trace"},
    }
    for key,parents in required.items():
        assert key not in OPTIONAL and dependencies[key]==parents,key
        assert uid(key) in pages["07_station"] and f'advancement: "{NS+key}"' in pages["07_station"]
    assert "heat_curve" in dependencies["jump_calc"]
    assert uid("jump_calc")=="1280693D22621067" and uid("task.jump_calc")=="12B67B78C6C8C574"
    assert {p.stem for p in ADV.glob("*.json")}=={node(r[0]) for r in ROWS}
    for k, parents, x,y, icon, title, log, helptext, reward in ROWS:
        assert not set(parents.split())-keys and (x,y) not in rows
        rows.add((x,y))
        keys.add(k)
        adv=json.loads((ADV/(node(k)+".json")).read_bytes())
        assert adv["display"]["show_toast"] is False and adv["display"]["announce_to_chat"] is False, k
        if k in QUANTITIES:
            assert adv["criteria"]["verified"]["conditions"]["items"][0]["count"]=={"min":QUANTITIES[k]}
        assert adv["display"]["icon"]["id"]==full(icon.lstrip("!"))
        assert (adv["criteria"]["verified"]["trigger"]=="minecraft:impossible")==icon.startswith("!")
        assert title.encode() in en and log.encode() in en and helptext.encode() in en
        line=next(line for line in graph.splitlines() if uid("task."+k) in line)
        if reward:
            material,amount=reward.split()
            item=f'item: {{ id: "{full(material)}", count: {int(amount)} }}'
            assert f'id: "{uid("reward."+k)}", {item}' in line,(k,reward)
        if icon.startswith("!"):
            assert f'advancement: "{NS+node(k)}"' in line
            from workshop import GUIDES
            for ingredient in GUIDES.get(k,[]):
                assert uid("guide."+k+"."+ingredient) in line and f'item: {{ id: "{ingredient}"' in line
            assert line.count("optional_task: true")==len(GUIDES.get(k,[]))
        else:
            assert 'type: "item"' in line and f'item: {{ id: "{full(icon)}"' in line
            assert f'count: {QUANTITIES.get(k,1)}, consume_items: false' in line and "optional_task" not in line
        assert uid(k) in line and all(uid(d) in line for d in parents.split())
        assert ("optional: true" in line)==(k in OPTIONAL)
        if k not in OPTIONAL:
            assert not OPTIONAL.intersection(parents.split())
        if parents:
            assert adv["parent"]==NS+node(parents.split()[0])
    tablet=(ROOT/"kubejs/assets/kubejs/textures/item/tanik_tablet.png").read_bytes()
    assert tablet[:8]==bytes.fromhex("89504E470D0A1A0A")
    assert tablet[16:24]==bytes.fromhex("0000001000000010")
    for face in ["production_controller",*(room+"_panel" for room in ROOMS)]:
        sprite=ROOT/"kubejs/assets/kubejs/textures/block"/(face+".png")
        assert sprite.read_bytes()[:8]==bytes.fromhex("89504E470D0A1A0A")
    assert not list((ROOT/"kubejs/data/dwm/tardis/ars/rooms/new_world/recovery").glob("*.json"))
    for name,(_,color,controller) in ROOMS.items():
        path=ROOT/"kubejs/data/dwm/structure/tardis/ars/rooms/new_world/recovery"/(name+".nbt")
        nbt=gzip.decompress(path.read_bytes())
        assert nbt==gzip.decompress(build(name,color))
        assert ("kubejs:"+controller).encode() in nbt and ("kubejs:"+name+"_panel").encode() in nbt
        assert b"minecraft:blast_furnace" not in nbt
    from workshop import foundry
    art=ROOT/"src-patches/newworldcore/resources"
    assert gzip.decompress((art/"data/newworldcore/mbtool_structures/productive_metalworks/new_world_foundry.nbt").read_bytes())==gzip.decompress(foundry())
    evidence=(art/"newworld-item-evidence.txt").read_text("utf8").splitlines()
    assert evidence==[f"{uid('task.'+k)} {node(k)} {full(icon)} {QUANTITIES.get(k,1)}"
                     for k,_,_,_,icon,*_ in ROWS if not icon.startswith("!")]
    print(f"{len(keys)} quests and advancements, {len(ids)} unique IDs, {len(ROOMS)} legacy structures checked (no ARS entries)")

def audit(folder):
    items=set((folder/"items.txt").read_text("utf8").splitlines())
    crew_pages(items)
    for kind in ("sword","pickaxe","axe","shovel"):
        for tier in range(1,5):
            assert f"kubejs:expedition_{kind}_{tier}" in items
    for kind in ("helmet","chestplate","leggings","boots"):
        assert "advanced_ae:quantum_"+kind in items
    for room,(_,_,controller) in ROOMS.items():
        assert "kubejs:"+controller in items and "kubejs:"+room+"_panel" in items
    recipes=defaultdict(list)
    for line in (folder/"recipes.txt").read_text("utf8").splitlines():
        out, rid, kind, *ingredients=line.split()
        recipes[out].append((rid,kind,ingredients))
    parts={it for it in items if it.startswith(("newworldcore:","newworldnetwork:","newworldmatrix:","newworldshipdecor:"))}
    fittings={"newworldcore:"+k for k in ("lab_housing","lab_drawer","lab_display","sample_scanner","refit_arm")}
    import deck
    legacy={"newworldcore:"+k for k in deck.LEGACY}
    fittings.update("newworldcore:"+k for k in deck.NAMES if k not in deck.LEGACY)
    from wall import PANELS
    fittings.update("newworldcore:"+k for k in PANELS)
    from decor import NAMES as DECOR
    assert len(DECOR)==54
    for name in DECOR:
        item="newworldcore:"+name
        assert len(recipes[item])==1 and recipes[item][0][:2]==("newworldcore:chapter1/newworldcore/"+name,"crafting"),item
        fittings.add(item)
    assert fittings <= parts
    for part in sorted(fittings):
        for _,kind,slots in recipes[part]:
            if kind=="crafting":
                same=[out for out,entries in recipes.items() if out!=part and
                      any(t==kind and s==slots for _,t,s in entries)]
                assert not same,(part,same)
    from hardware import GEAR, GALLEY
    galley={"newworldcore:"+k for k in GALLEY}
    assert len(galley)==11 and galley<=parts
    java=ROOT/"src-patches/newworldcore/java/net/newworld/player"
    menu=(java/"Galley.java").read_text("utf8")
    dishes=(java/"GalleyFood.java").read_text("utf8")
    required=[namespace+":"+key for namespace,names in re.findall(r'section\(list,\d,"([^"]+)","([^"]+)"\)',menu) for key in names.split()]
    assert len(required)==len(set(required))==132
    live={rid for entries in recipes.values() for rid,_,_ in entries}
    assert not set(required)-live,sorted(set(required)-live)
    own=re.findall(r'\("([^"]+)",\d+,\d+,"[^"]*","([^"]+)"\)',dishes)
    assert {name for name,_ in own}==set(GALLEY)
    for name,materials in own:
        for material in materials.split():
            assert full(material) in items,(name,material)
    crops=re.findall(r'new Crop\("([^"]+)","([^"]+)"',(java/"Hydroponics.java").read_text("utf8"))
    assert len(crops)==13 and all(full(i) in items for crop in crops for i in crop)
    # Resolve every catalyst against the actual profile. A missing optional item must not
    # silently turn a station into an empty JEI tab.
    stations=(java/"StationJei.java").read_text("utf8").split("final RecipeType<Page>",1)[0]
    groups=re.findall(r'\b[A-Z]+\("([a-z_]+)","[^"]+",0x[0-9a-f]+,([^)]*)\)',stations)
    assert len(groups)==len({key for key,_ in groups})==9,groups
    catalysts={key:[s if ":" in s else "newworldcore:"+s for s in re.findall(r'"([^"]+)"',parts)]
               for key,parts in groups}
    for key,blocks in catalysts.items():
        assert blocks and set(blocks)<=items, (key,set(blocks)-items)
    for tool in ("pickaxe","axe","sword","shovel"):
        assert all(f"kubejs:expedition_{tool}_{tier}" in items for tier in range(1,5))
    assert all(f"kubejs:infinity_{n}" in items for n in range(1,6))
    print(f"JEI: {len(groups)} station categories and {sum(map(len,catalysts.values()))} catalyst links checked against item registry")
    print(f"Galley: {len(required)} live recipes, {len(own)} ship preparations, {len(crops)} seed/produce pairs verified")
    lab_only={"newworldcore:"+k for k in GEAR}
    assert len(lab_only)==6 and lab_only <= parts
    flask="newworldcore:field_canteen"
    assert flask in parts and len(recipes[flask])==1
    rid,kind,inputs=recipes[flask][0]
    assert rid==flask and kind=="crafting" and sorted(i for i in inputs if i!="_")==["minecraft:leather","minecraft:leather","minecraft:string"]
    assert not [out for out,entries in recipes.items() if out!=flask and
                any(t==kind and s==inputs for _,t,s in entries)], "canteen recipe collision"
    # A spare is personal starting equipment, separate from the grid-locked ship fittings.
    assert len(parts)==156+len(fittings)+len(legacy)+len(lab_only)+1+len(galley) and parts-recipes.keys()==legacy|lab_only|galley, sorted(parts-recipes.keys())
    for _,_,_,_, icon,_,_,_, reward in ROWS:
        it=full(icon.lstrip("!"))
        assert it in items,it
        if it=="mekanism:pellet_polonium":
            assert "mekanism:processing/lategame/polonium_pellet/from_reaction\tmekanism:reaction" in (folder/"recipe-types.tsv").read_text("utf8")
        elif it=="kubejs:void_earth":
            assert "voidminersremastered:essence/overworld/earth" in (folder/"recipe-types.tsv").read_text("utf8")
        elif not icon.startswith("!"):
            assert recipes.get(it), f"Missing acquisition recipe for {it}"
        if reward:
            assert full(reward.split()[0]) in items,reward
    for output, entries in recipes.items():
        for rid,kind,ingredients in entries:
            if rid.startswith("newworldcore:"):
                assert output in items and not set(ingredients)-items-{"_"},(rid,ingredients)
    assert not [i for i in items if i.split(":")[0] in {"projecte","projectexpansion","projectextended","appliede","computercraft","advancedperipherals"}]
    assert not [(out,rid) for out,entries in recipes.items() for rid,t,_ in entries
                if t in ("smelting","blasting") and "ingot" in out], "vanilla ingot bypass"
    # Validate the exact recipe identifiers consumed by AStages. KubeJS
    # replaces native recipes under our namespace, so mod-wide rules alone
    # do not cover the starter machines or the five jump calculations.
    player=ROOT/"src-patches/newworldcore/java/net/newworld/player"
    restrictions=(player/"ResearchStages.java").read_text("utf8")
    mods=restrictions.split("String[][] MODS={",1)[1].split("};",1)[0]
    native={}
    for record in re.findall(r"\{([^{}]+)\}",mods):
        stage,*names=re.findall(r'"([^"]+)"',record)
        for name in names:
            assert name not in native,name
            native[name]=stage
    assert native["powah"]=="grid" and native["ae2"]=="network",native
    custom=restrictions.split("String[][] CUSTOM={",1)[1].split("};",1)[0]
    gates={}
    known={node(k) for k,*_ in ROWS}
    for record in re.findall(r"\{([^{}]+)\}",custom):
        key,*paths=re.findall(r'"([^"]+)"',record)
        assert key in known and key not in gates,key
        gates[key]={"newworldcore:"+name for name in paths}
    assert {"newworldcore:chapter1/"+k.replace(":","/") for k in fittings}<=gates["grid"]
    assert all(flask not in ids for ids in gates.values())
    assert all(not ingredient.startswith("celestech:") for part in fittings for _,_,slots in recipes[part] for ingredient in slots)
    # MatrixBank appends these to the existing AStages recipe groups on reload.
    bank=(player/"MatrixBank.java").read_text("utf8")
    assert "MatrixBank.recipes(row[0],recipes);" in restrictions
    studies=re.findall(r'"(\w+)"',bank.split("String[] STUDY={",1)[1].split("};",1)[0])
    bays=re.findall(r'new Bay\("[^"]+","(\w+)",(\d+),',bank)
    assert len(studies)==len(set(studies))==8 and len(bays)==13
    for tier,study in enumerate(studies,1):
        for name,n in bays:
            if n=="8" or n=="5" and tier==1:
                gates[study].add("newworldcore:"+name+("_mk"+str(tier) if tier>1 else ""))
    crafting={rid for entries in recipes.values() for rid,t,_ in entries if t=="crafting"}
    for key,ids in gates.items():
        assert ids and ids<=crafting,(key,ids-crafting)
    for i,gate in enumerate(["jump_calc","sample_koz","sample_kiragi","sample_arsiv","sample_yarik"],1):
        assert f"newworldcore:echo/alloy_{i}" in gates[gate]
    assert "newworldcore:engine_dimensional_drive" in gates["propulsion"]
    assert "newworldcore:engine_universal_drive" in gates["sample_yarik"]
    # Check actual server outputs, including the entire pool and the first usable crystal path.
    mod="voidminersremastered:"
    kinds="earth metallic organic living precious nether ender quantum".split()
    dimensions="overworld the_nether the_end koz kiragi arsiv yarik yanki".split()
    by_type=dict(line.split("\t") for line in (folder/"recipe-types.tsv").read_text("utf8").splitlines())
    pool={name for name,t in by_type.items() if t==mod+"miner"}
    expected={f"{mod}essence/{d}/{k}":"kubejs:void_"+k for d in dimensions for k in kinds}
    assert pool==expected.keys(),pool^expected.keys()
    actual={name:out for out,entries in recipes.items() for name,_,_ in entries if name in pool}
    assert actual==expected,actual.items()^expected.items()
    for k in kinds:
        assert by_type["newworld:void_matter/"+k]=="replication:matter_value"
    chain={o:[set(parts) for _,t,parts in rows if t=="crafting"] for o,rows in recipes.items() if o.startswith(mod)}
    available=set()
    for level,name in enumerate("rubetine aurantium citrinetine verdium azurine caerium amethystine rosarium ultimate".split(),1):
        while True:
            before=set(available)
            for output,options in chain.items():
                if any(all(not item.startswith((mod,"kubejs:void_")) or item in available for item in option) for option in options):
                    available.add(output)
            if before==available:break
        for kind in ("_miner","_frame"):
            assert mod+name+kind in available,(level,name+kind)
        if level==1:available.add("kubejs:void_earth")
        if level<=7:available.add("kubejs:void_"+kinds[level])
    assert not set(chain)-available,set(chain)-available
    assert not any(k.startswith(mod+"solar_") for k in chain)
    for k,stage in zip(["start","azure","amethyst","rose","ultimate"],["koz","kiragi","arsiv","yarik","yanki"]):
        assert "newworldcore:void/"+k in gates["arrived_"+stage]
    print(f"{len(pool)} essence-only drops, 8 matter types, {len(chain)} Void Miner craft outputs, 9 tiers connected")
    assert "molecularmanipulator:event_horizon_singularity_hub" in items
    print(f"{sum(map(len,gates.values()))} custom crafting locks resolved against the registered recipes")
    cards={
        "grid_board":"mekanism:metallurgic_infuser mekanism:steel_casing oritech:machine_core_1 oritech:machine_core_2 oritech:machine_core_3 powah:energizing_orb pneumaticcraft:air_compressor immersiveengineering:workbench newworldcore:wall_ship newworldcore:wall_mine newworldcore:wall_nav",
        "network_board":"ae2:drive ae2:terminal ae2:inscriber",
        "pattern_board":"replication:disintegrator replication:identification_chamber replication:replication_terminal newworldcore:mining_module",
        "automation_board":"industrialforegoing:machine_frame_pity oritech:assembler_block ae2:controller celestech:stellar_fabricator replication:replicator_motor oritech:machine_core_4 oritech:machine_core_5 ae2:crafting_unit ae2:molecular_assembler ae2:wireless_access_point",
        "synthesis_board":"replication:replicator oritech:machine_core_6 oritech:machine_core_7 mekanism:digital_miner industrialforegoing:ore_laser_base",
        "metal_die":"newworldcore:mining_fortune_upgrade"
    }
    for card, outputs in cards.items():
        assert "kubejs:"+card in items and not recipes.get("kubejs:"+card)
        for out in outputs.split():
            count=2 if out in {"oritech:machine_core_2","oritech:machine_core_3"} else 1
            assert len(recipes[out])==count,(out,recipes[out])
            for rid,kind,slots in recipes[out]:
                assert "kubejs:"+card in slots,(out,recipes[out])
                if out.startswith("oritech:machine_core_") and out[-1]!="1":
                    assert out[:-1]+str(int(out[-1])-1) in slots
    # Only grant genuine field materials, ship supplies and tested machine steps.
    got={"minecraft:"+s for s in ("oak_planks oak_log dark_oak_log coal charcoal andesite cobblestone clay_ball "
         "redstone amethyst_shard glass sand lapis_lazuli obsidian diamond raw_iron raw_copper raw_gold "
         "glass_pane bucket lava_bucket stone smooth_stone furnace chest crafting_table book string "
         "observer comparator hopper iron_trapdoor wheat_seeds bone_meal").split()}
    # Lost locker parts must be craftable before the first pour, even without ingots.
    recovery="newworldcore:echo/salvage_recovery"
    assert all(recovery not in ids for ids in gates.values())
    assert {"newworldcore:echo/starter_controller","newworldcore:echo/starter_coil"}<=gates["metals"]
    assert by_type[recovery]=="kubejs:shaped"
    slots="raw_iron raw_copper raw_iron glass redstone glass raw_iron raw_copper raw_iron"
    assert (recovery,"crafting",["minecraft:"+s for s in slots.split()]) in recipes["kubejs:salvage"]
    got.update({"mbtool:mbtool","kubejs:damaged_nav","replication:memory_chip",
                "productivemetalworks:ingot_cast","kubejs:research_console","kubejs:archive_console"})
    for retired in ("kubejs:production_controller","kubejs:foundry_panel"):
        assert not recipes.get(retired) and retired not in str(ROWS)
    def resolve():
        old=-1
        while old!=len(got):
            old=len(got)
            for output,entries in recipes.items():
                if output in got:continue
                for rid,t,ingredients in entries:
                    inputs=set(ingredients)-{"_"}
                    if inputs and inputs<=got and (rid.startswith("newworldcore:") or
                         (rid=="quark:tweaks/crafting/utility/misc/charcoal_to_black_dye" and t=="crafting"
                          and output=="minecraft:black_dye" and inputs=={"minecraft:charcoal"}) or
                         t=="crafting" and rid.split(":")[0] in {"powah","minecraft","ae2","replication","mekanism",
                         "oritech","productivemetalworks","immersiveengineering","matc","pneumaticcraft","celestech"}):
                        got.add(output)
                        break
    def need(*outputs):
        resolve()
        assert not set(outputs)-got, sorted(set(outputs)-got)
    need("minecraft:torch","minecraft:barrel","productivemetalworks:fire_clay","kubejs:salvage")
    assert any(t=="smelting" for _,t,_ in recipes["productivemetalworks:fire_brick"])
    got.update({"kubejs:grid_board","productivemetalworks:fire_brick","kubejs:metal_die"})
    need(*("productivemetalworks:"+s for s in ("black_foundry_controller black_foundry_drain black_foundry_tank "
          "liquid_heating_coil foundry_tap casting_table black_fire_bricks").split()))
    got.update({"minecraft:"+s for s in ("iron_ingot","copper_ingot","gold_ingot")})
    need(*fittings)
    need("powah:dielectric_casing","powah:energizing_orb","powah:energizing_rod_starter","powah:energy_cable_starter",
         "minecraft:ender_pearl","newworldcore:engine_stabilizer","replication:raw_replica","replication:replica_ingot")
    # The first production line must work before Electronics, even with no meteorite.
    # Verify the actual grids taught in the book, not a later machine with the same output.
    def workbench(output, rid, slots, kind="minecraft:crafting_shaped"):
        assert by_type.get(rid)==kind,(rid,by_type.get(rid))
        expected=[full(it) if it!="_" else "_" for it in slots.split()]
        if kind=="minecraft:crafting_shapeless":
            assert any(key==rid and t=="crafting" and sorted(inputs)==sorted(expected)
                       for key,t,inputs in recipes[output]),(rid,expected)
        else:
            assert (rid,"crafting",expected) in recipes[output],(rid,expected)
    def early_grid(output, stage, slots):
        rid="newworldcore:chapter1/"+output.replace(":","/")
        assert rid in gates[stage] and all(rid not in ids for other,ids in gates.items() if other!=stage), rid
        workbench(output,rid,slots,"kubejs:shaped")
    # The first rod must be reachable with the L2 reward, without Nether ore.
    need("minecraft:blast_furnace","kubejs:quartz_sample","minecraft:quartz","minecraft:redstone_block","minecraft:piston")
    for rid in ("newworldcore:chapter1/kubejs/quartz_sample","newworldcore:chapter1/quartz"):
        assert all(rid not in ids for ids in gates.values()),rid
    workbench("minecraft:blast_furnace","minecraft:blast_furnace",
              "iron_ingot iron_ingot iron_ingot iron_ingot furnace iron_ingot smooth_stone smooth_stone smooth_stone")
    workbench("kubejs:quartz_sample","newworldcore:chapter1/kubejs/quartz_sample",
              "sand glass sand glass amethyst_shard glass sand glass sand","kubejs:shaped")
    workbench("minecraft:iron_bars","minecraft:iron_bars","iron_ingot "*6)
    workbench("minecraft:iron_nugget","minecraft:iron_nugget","iron_ingot","minecraft:crafting_shapeless")
    workbench("minecraft:redstone_block","minecraft:redstone_block","redstone "*9)
    paste="powah:dielectric_paste"
    h,v="powah:dielectric_rod_horizontal","powah:dielectric_rod"
    tiny="powah:capacitor_basic_tiny"
    workbench(paste,"powah:crafting/dielectric_paste","coal coal coal clay_ball clay_ball lava_bucket",
              "minecraft:crafting_shapeless")
    workbench(h,"powah:crafting/dielectric_rod_h",f"{paste} "*3+"iron_bars "*3+f"{paste} "*3)
    workbench(v,"powah:crafting/dielectric_rod",f"{paste} iron_bars {paste} "*3)
    workbench("powah:dielectric_casing","powah:crafting/dielectric_casing",
              f"iron_ingot {h} iron_ingot {v} _ {v} iron_ingot {h} iron_ingot")
    workbench("powah:capacitor_basic","powah:crafting/capacitor_basic",
              f"_ iron_ingot {paste} iron_ingot redstone_block iron_ingot {paste} iron_ingot _")
    workbench(tiny,"powah:crafting/capacitor_basic_tiny","powah:capacitor_basic","minecraft:crafting_shapeless")
    workbench("powah:energy_cable_starter","powah:crafting/cable_starter",
              f"{h} {h} {h} iron_nugget {tiny} iron_nugget {h} {h} {h}")
    workbench("powah:energizing_rod_starter","powah:crafting/energizing_rod_starter",
              f"_ quartz _ {tiny} powah:dielectric_casing {tiny} _ {v} _")
    early_grid("powah:energizing_orb","grid",
               "glass powah:dielectric_casing glass powah:dielectric_rod_horizontal redstone powah:dielectric_rod_horizontal glass kubejs:grid_board glass")
    workbench("ae2:charger","ae2:network/blocks/crystal_processing_charger",
              "iron_ingot copper_ingot iron_ingot iron_ingot _ _ iron_ingot copper_ingot iron_ingot")
    early_grid("ae2:inscriber","network",
               "iron_ingot copper_ingot iron_ingot piston powah:steel_energized piston iron_ingot kubejs:network_board iron_ingot")
    early_grid("ae2:certus_quartz_crystal","network",
               "_ quartz _ amethyst_shard kubejs:network_board amethyst_shard _ quartz _")
    for press,center in [("logic_processor_press","gold_ingot"),("silicon_press","ae2:silicon")]:
        early_grid("ae2:"+press,"network",f"_ iron_ingot _ iron_ingot {center} iron_ingot _ kubejs:network_board _")
    assert ("newworldcore:chapter1/quartz","blasting",["kubejs:quartz_sample"]) in recipes["minecraft:quartz"]
    assert any(rid=="powah:energizing/energized_steel" and t=="powah:energizing"
               for rid,t,_ in recipes["powah:steel_energized"])
    got.update({"powah:steel_energized","kubejs:network_board","kubejs:pattern_board","kubejs:phase_crystal"})
    need("ae2:inscriber","ae2:certus_quartz_crystal","ae2:charger","ae2:logic_processor_press")
    for out,kind in [("charged_certus_quartz_crystal","charger"),("certus_quartz_dust","inscriber"),
                     ("fluix_crystal","transform"),("silicon","smelting"),("printed_silicon","inscriber"),
                     ("printed_logic_processor","inscriber"),("logic_processor","inscriber")]:
        assert any(t==("ae2:"+kind if kind!="smelting" else kind) for _,t,_ in recipes["ae2:"+out]),out
    got.update({"ae2:certus_quartz_dust","ae2:fluix_crystal","ae2:fluix_dust","ae2:silicon"})
    need("ae2:silicon_press")
    got.update({"ae2:logic_processor","kubejs:automation_board","kubejs:drive_key"})
    need("newworldcore:engine_dimensional_drive")
    assert "kubejs:infinity_1" not in got
    got.add("kubejs:course_data")
    for tier,(world,stage) in enumerate(zip(("koz","kiragi","arsiv","yarik","yanki"),[
        [],["immersiveengineering:plate_steel","pneumaticcraft:ingot_iron_compressed","pneumaticcraft:printed_circuit_board"],
        ["enderio:conductive_alloy_ingot","ae2:engineering_processor"],
        ["mysticalagriculture:inferium_gemstone","mysticalagriculture:prosperity_shard","botania:manasteel_ingot","neovitae:tabula_rasa"],
        ["mekanism:ingot_osmium","mekanism:alloy_atomic","mekanism:pellet_polonium","kubejs:synthesis_board"]
    ]),1):
        got.update(stage)
        target="kubejs:infinity_"+str(tier)
        sample="kubejs:sample_"+world
        assert len(recipes[target])==1 and sample in items and not recipes.get(sample)
        need(target)
        if tier<5: assert "kubejs:infinity_"+str(tier+1) not in got
        got.add(sample)
    need("newworldcore:engine_universal_drive","mekanism:metallurgic_infuser")
    print(f"{len(parts)} project items, {sum(len(s.split()) for s in cards.values())} gated outputs, starter material closure checked")

def check_tablet(core):
    """Check the finished jar including the inherited screens patched after javac."""
    root="net/newworld/"
    terminals=("core/RoomControllerScreen","network/FENetworkNodeScreen")
    instruments={"mining/MiningTerminalScreen":b"RESOURCES","mining/MiningModuleScreen":b"EXCAVATOR",
                 "navigation/NavigationTerminalScreen":b"NAV","navigation/StructureRadarScreen":b"RADAR",
                 "navigation/RouteComputerScreen":b"CPU"}
    with zipfile.ZipFile(core) as jar:
        def cls(name):
            return jar.read(root+name+".class")
        frame=cls("player/TabletFrame")
        for name in terminals:
            assert ("net.newworld."+name.replace("/",".")).encode() in frame,name
            data=cls(name)
            for marker in (b"net/newworld/player/TabletFrame",b"begin",b"end",b"pointer"):
                assert marker in data,(name,marker)
        # The five instruments now own their transform. A second ASM transform
        # would offset mouse hits and shrink them twice at high GUI scale.
        for name,kind in instruments.items():
            data=cls(name)
            assert b"net/newworld/player/InstrumentScreen" in data and kind in data,(name,kind)
            assert ("net.newworld."+name.replace("/",".")).encode() not in frame,name
        for name in ("InstrumentScreen","MachinePanel"):
            data=cls("player/"+name)
            for marker in (b"net/newworld/player/Tanik",b"tabs",b"upgrades",b"click"):
                assert marker in data,(name,marker)
        # Check the shipped tablet, the server dispatch and both sides of each mapped control.
        from hardware import GEAR,SOCKETS,slot_items
        def manifest(path):
            return json.loads(jar.read(path+".json"))
        badges=manifest("data/newworldcore/curios/entities/expedition")
        assert badges==dict(entities=["minecraft:player"],slots=list(SOCKETS))
        for slot in SOCKETS:
            spec=manifest("data/newworldcore/curios/slots/"+slot)
            assert spec["size"]==1 and not spec["add_cosmetic"]
            tags=manifest("data/curios/tags/item/"+slot)["values"]
            assert tags==["newworldcore:"+k for k in slot_items(slot)]
        assert slot_items("nw_water")==["field_canteen"]
        assert manifest("assets/newworldcore/models/item/field_canteen")["textures"]["layer0"]=="newworldcore:item/field_canteen"
        assert jar.read("assets/newworldcore/textures/item/field_canteen.png")[16:24]==(64).to_bytes(4,"big")*2
        for icon in "health bolt water food temp target alert slot selected flask empty mask clock".split():
            assert jar.read("assets/newworldcore/textures/gui/nano/"+icon+".png")[16:24]==(64).to_bytes(4,"big")*2
        for lang in ("tr_tr","en_us"):
            labels=manifest("assets/newworldcore/lang/"+lang)
            assert all(labels[k] for k in ("item.newworldcore.field_canteen","curios.identifier.nw_water","key.newworldcore.drink"))
        gear=cls("player/FieldGear")
        for key in GEAR:
            assert key.encode() in gear
            assert manifest("data/newworldcore/advancement/chapter1/"+key)["criteria"]["verified"]["trigger"]=="minecraft:impossible"
            assert manifest("assets/newworldcore/models/item/"+key)["textures"]["layer0"]=="newworldcore:item/"+key
            raw=jar.read("assets/newworldcore/textures/item/"+key+".png")
            assert raw[16:24]==(64).to_bytes(4,"big")*2
            for lang in ("tr_tr","en_us"):
                words=manifest("assets/newworldcore/lang/"+lang)
                assert words["item.newworldcore."+key] and words["item.newworldcore."+key+".hint"]
        atmosphere=cls("player/Atmosphere")+cls("player/SurfaceRules")
        for key in (b"sefer:koz",b"sefer:kiragi",b"sefer:arsiv",b"sefer:yarik",b"ikincievren:yanki",
                    b"protectedAt",b"IRadiationManager",b"surfaceFallout",b"surfaceToxin",b"surfaceHeat"):
            assert key in atmosphere,key
        for unit in ("Auxiliary","Expedition","BridgeFeed","DeckLife","PlayerShipScreen"):
            assert b"Atmosphere" in cls("player/"+unit)
        print("Verified five planet profiles, five Curios sockets, canteen, six lab studies and their assets")
        helm=cls("player/Helm")
        panel=cls("player/HelmPanel")
        keys=cls("player/Helm$Key")
        assert b"HelmPanel" in cls("player/DeckScreen") and b"Helm" in cls("player/DeckMenu")
        assert b"decor_console" in cls("player/DeckMenu")
        for marker in (b"Tanik",b"tabs",b"confirmation",b"click"):
            assert marker in panel,marker
        for marker in (b"useControl",b"estimateCost",b"hasChunkAt",b"getConsoleTiles",b"getOwner",b"expired"):
            assert marker in helm,marker
        for forbidden in (b"setDestinationPosition",b"setDestinationDimension",b"setHandbrakeLockState",b"teleportTo"):
            assert forbidden not in helm,forbidden
        roles=("MONITOR TELEPATHIC_INTERFACE SONIC_SCREWDRIVER_SLOT MATERIALIZATION MONITOR_PAGE_PREV "
               "MONITOR_PAGE_NEXT DIM_PREV DIM_NEXT RESET_TO_PREV RESET_TO_CURR SHIELDS_OXYGEN "
               "SHIELDS_FIRE_PROOF SHIELDS_MEDICAL SHIELDS_MINING SHIELDS_GRAVITATION SHIELDS_SPECIAL "
               "XSET YSET ZSET XYZSTEP SHIELDS DOORS LIGHT VERTICAL_SCANNING RANDOMIZER FACING STARTER "
               "HANDBRAKE FUEL_HARVESTING").split()
        for role in roles:
            name=role.encode()
            assert b"\x01"+len(name).to_bytes(2,"big")+name in keys,role
        controls=("Brake Fly Hull Doors Lamp Fuel Monitor Nav Sonic PageBack PageNext XDown XUp YDown YUp "
                     "ZDown ZUp Smaller Larger Left Right Above Below Prev Next Here Last Random Shield Oxygen "
                     "Heat Med Mine Gravity Special").split()
        for name in controls:
            assert name.encode() in panel and name.encode() in keys,name
        print(f"F1 helm wiring checked for {len(roles)} console roles and {len(controls)} controls")
        assert b"MachinePanel" in cls("player/DeckScreen")
        assert b"changeMining" in cls("player/DeckMenu")
        for marker in (b"TabletFrame",b"fit",b"local",b"frame",b"homeScreen"):
            assert marker in cls("player/Tanik"),marker
        for suffix,action in (("$LockedChestMenu",b"dispatchCpuButton"),("$NavigationContainer",b"stats")):
            data=cls("navigation/NavigationGuiBootstrap"+suffix)
            assert b"net/newworld/player/RadarAccess" in data and action in data,suffix
        assert b"entityCutoutNoCull" in cls("player/BridgeRenderer")
        assert b"warp_efficiency_coil" in cls("player/Auxiliary")
        for name in ("StationScreen","PlayerShipScreen","TabletHome"):
            assert b"net/newworld/player/TabletFrame" in cls("player/"+name)
        for name in ("player/ResearchStages","player/Research","player/WarpFeed","player/BridgeWorkshop","player/Voyage",
                     "mixin/ConsoleModelMixin","mixin/SpinnerModelMixin","mixin/VoyageBalanceMixin",
                     "mixin/VoyageGateMixin","mixin/WarpFeedMixin","mixin/SequenceKeyMixin"):
            assert cls(name),name
        assert b"stellar" not in cls("player/ChapterOne")
        from hardware import machine, model, schematic, NAMES
        assert cls("player/LabAssembly") and b"LabAssembly" in cls("player/RecoveryRooms")
        tag=json.loads(jar.read("data/minecraft/tags/block/mineable/pickaxe.json"))
        assert not tag["replace"] and "newworldcore:mining_collection_buffer" in tag["values"]
        for key in NAMES:
            assert "newworldcore:"+key in tag["values"]
            assert json.loads(jar.read("assets/newworldcore/models/block/"+key+".json"))==model(key)
            for lang in ("tr_tr","en_us"):
                assert "block.newworldcore."+key in json.loads(jar.read("assets/newworldcore/lang/"+lang+".json"))
        for head in ("sample_scanner","refit_arm"):
            assert gzip.decompress(jar.read("data/newworldcore/structure/lab/"+head+".nbt"))==gzip.decompress(machine(head))
            assert gzip.decompress((ROOT/"structures/nw_lab"/("nw_"+head+".schem")).read_bytes())==gzip.decompress(schematic(head))
        import deck
        assert cls("player/DeckBlocks") and cls("player/RoomStops")
        for key in deck.NAMES:
            assert "newworldcore:"+key in tag["values"]
            assert json.loads(jar.read("assets/newworldcore/models/block/"+key+".json"))==deck.model(key)
        import industrial
        import decor
        decor.verify(jar, tag["values"])
        industrial.verify(jar, {**NAMES, **deck.NAMES}.keys()-deck.LEGACY)
        from wall import PANELS,build_panels
        assert not any(path.startswith("data/computercraft/") for path in jar.namelist())
        def verify_panel(path,expected):
            assert json.loads(jar.read(path.as_posix()))==expected,path
        build_panels(verify_panel,Path("assets/newworldcore"),Path("data/newworldcore"))
        for name in PANELS:
            assert "newworldcore:"+name in tag["values"]
            assert "block.newworldcore."+name in json.loads(jar.read("assets/newworldcore/lang/tr_tr.json"))
        assert len(json.loads(jar.read("assets/newworldcore/blockstates/deck_stairs.json"))["variants"])==40
        assert len(json.loads(jar.read("assets/newworldcore/blockstates/deck_slope.json"))["variants"])==8
        assert len(deck.plans())==6
        for key in ("fe","warp","engine"):
            assert "data/newworldcore/structure/deck/"+key+".nbt" not in jar.namelist()
            assert not (ROOT/"structures/nw_deck"/("nw_"+key+".schem")).exists()
        for key,plan in deck.plans().items():
            assert gzip.decompress(jar.read("data/newworldcore/structure/deck/"+key+".nbt"))==gzip.decompress(plan.nbt())
            assert gzip.decompress((ROOT/"structures/nw_deck"/("nw_"+key+".schem")).read_bytes())==gzip.decompress(plan.schem())
        station=cls("player/StationScreen")
        for marker in (b"addSidebarScreenBlacklist", b"net.newworld.core.RoomControllerScreen", b"recipeBounds"):
            assert marker in station,marker
        jei=cls("player/TabletJei")
        for hook in (b"addGuiContainerHandler",b"addRecipeCategories",b"addRecipeCatalysts",b"addRecipes"):
            assert hook in jei,hook
        for name in ("StationJei","StationJei$Station","StationPages"):
            assert cls("player/"+name)
        assert b"addItemStacks" in cls("player/StationJei")
        assert b"bill" in cls("player/StationPages")
        for name in ("ShipPorts","ShipPorts$Port","PortMenu","PortScreen","PortWork","PortWork$Draft"):
            assert cls("player/"+name)
        face=cls("player/ShipPorts$Port$Face")
        for marker in (b"items/IItemHandler", b"insertItem", b"extractItem", b"isItemValid"):
            assert marker in face,marker
        for marker in (b"newworld_machine_io", b"RegisterCapabilitiesEvent", b"loadAllItems", b"saveAllItems"):
            assert marker in cls("player/ShipPorts"),marker
        assert b"prepareBill" in cls("player/PortWork")
        for name in ("Expedition","DeckMenu","DeckLife","ShipPorts$Port"):
            assert b"LifeDeck" in cls("player/"+name),name
        assert b"ShipPorts" in cls("mixin/MachineRemovalMixin")
        assert b"RadarAccess" in cls("mixin/RadarSupplyMixin")
        assert b"ShipConstruction" in cls("mixin/ArsPaymentMixin")
        assert b"collected" in cls("mixin/CastingTableMixin")
        assert b"echo_data" in cls("player/ShipConstruction") and b"echo_data" in cls("player/EchoSurvey")
        assert b"FieldPanel" in cls("player/EchoPanel") and b"FieldWork" in cls("player/EchoSurvey")
        assert b"newworld_station11" in cls("player/FieldSites") and b"mayInteract" in cls("player/FieldSites")
        for cl in ("Research","StationMenu","StationPages","StationScreen"):
            assert b"FieldStudies" in cls("player/"+cl),cl
        assert b"canCalculate" in cls("player/Research")
        assert b"player/Doorway" in cls("player/Expedition")
        assert b"landingPad" in cls("player/Voyage")
        assert b"EchoPanel" in cls("player/HelmPanel") and b"sinyal" in cls("player/PlayerShipScreen")
        assert b"MatrixService" in cls("player/Voyage") and b"MatrixService" in cls("player/DeckMenu")
        mixins=json.loads(jar.read("newworldcore.mixins.json"))["mixins"]
        for hook in ("MeCraftingMixin","MeEncodingMixin","MeOrderMixin"):
            assert hook in mixins and b"MeResearch" in cls("mixin/"+hook)
        assert b"getRestriction" in cls("player/MeResearch")
        assert b"production_controller" not in cls("player/Research")
        assert b"foundry_tap" in cls("player/ProductionChamber")
        assert b"getMultiblockData" in cls("player/ProductionChamber")
        assert b"setMultiBlockData" in cls("player/BridgeWorkshop")
        assert b"powah:reactor_starter" in cls("player/StarterPower")
        assert b"getMultiblockData" not in cls("player/StationMenu")
        assert b"studyRate" in cls("player/StationMenu") and b"studyRate" in station
        plugin=cls("player/TabletRecipes")
        for marker in (b"EmiEntrypoint", b"addScreenBoundsProvider", b"recipeBounds"):
            assert marker in plugin,marker
        assert b"kubejs:tanik_tablet" in cls("player/ShipControls")
        assert b"tanik_station" in cls("player/StationProtocol")
        assert b"station_view" in cls("player/StationProtocol$Snapshot")
        assert b"net/newworld/navigation/ArchiveRecords" in cls("player/StationMenu")
        assert b"discoveries" in cls("navigation/ArchiveRecords")
        assert b"net/newworld/core/MatrixDisplayScan" in cls("core/FETierDisplay")
        assert b"getChunkNow" in cls("core/MatrixDisplayScan")
        for name in ("navigation/Navigation0471gFix", "player/PlayerOverview0670",
                     "player/PlayerDiscoveries0650", "player/PlayerFieldSurvey0581Fix",
                     "player/PlayerGeologicalFieldSurvey0620"):
            assert b"net/newworld/core/MethodIndex" in cls(name), name
        config = "newworldcore.mixins.json"
        assert config.encode() in jar.read("META-INF/neoforge.mods.toml")
        resources=ROOT/"src-patches/newworldcore/resources"
        evidence="newworld-item-evidence.txt"
        assert jar.read(evidence).decode("utf8").splitlines()==(resources/evidence).read_text("utf8").splitlines()
        plan="data/newworldcore/mbtool_structures/productive_metalworks/new_world_foundry.nbt"
        assert gzip.decompress(jar.read(plan))==gzip.decompress((resources/plan).read_bytes())
        assert {"VillageTemplateMixin", "MatrixMenuMixin","FoundryPlanMixin","CastingTableMixin"} <= set(json.loads(jar.read(config))["mixins"])
        assert b"net/newworld/core/MatrixOrigin" in cls("core/MatrixDisplayScan")
        assert b"addDataSlots" in cls("mixin/MatrixMenuMixin")
        assert b"loadFromResource" in cls("mixin/VillageTemplateMixin")
        for block in (b"pneumaticcraft:display_table", b"pneumaticcraft:display_shelf"):
            assert block in cls("core/VillageTables"), block
        from hardware import GALLEY
        for name in GALLEY:
            art="assets/newworldcore/"
            model=json.loads(jar.read(art+"models/item/"+name+".json"))
            assert model["textures"]["layer0"]=="newworldcore:item/"+name
            assert jar.read(art+"textures/item/"+name+".png").startswith(b"\x89PNG")
            for loc in ("en_us","tr_tr"):
                assert "item.newworldcore."+name in json.loads(jar.read(art+"lang/"+loc+".json"))
        assert not any(p.startswith("probe/") for p in jar.namelist())
    print("Tablet, ship, station, two legacy hooks, five instruments and machine controls checked")

if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("--export",type=Path)
    parser.add_argument("--core",type=Path)
    args=parser.parse_args()
    check()
    if args.core:
        check_tablet(args.core)
    if args.export:
        audit(args.export)
