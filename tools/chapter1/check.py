"""Validate generated progression against a real server's item and recipe exports."""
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
        assert 1397003 not in projects
    for page in order:
        data=lambda key:load("categories/"+page+"/"+key)
        skills=data("skills")
        defs=data("definitions")
        links=data("connections")["normal"]["bidirectional"]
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
    # Stable opening progress across the .77 → .78 page split.
    for name, quest, task in (
        ("aboard","183040ECB7F7D8C1","18D931EFC872DB13"),
        ("return_home","16AC4F61E36D4561","1EE688F3ECC65B73"),
        ("bench","12066A6447D83EA2","12D9F931CABDA139"),
        ("stone","18CA03A46B0378D8","1E29F29BE38A9535"),
    ):
        assert uid(name)==quest and uid("task."+name)==task and {quest,task} <= set(ids)
    deps={k:set(parents.split()) for k,parents,*_ in ROWS}
    chain="aboard briefing suit me_tour matter_tour radar_tour mining_tour fe_tour engine_tour warp_tour clearance return_home".split()
    for first,second in zip(chain,chain[1:]):
        assert deps[second]=={first}
    assert 'id: "36AC010000000001"' in pages['01_kurtarma']
    assert 'hide_quest_until_deps_complete: true' in pages['01_kurtarma']
    assert all(uid(k) in pages['00_bridge'] for k in chain[:-1])
    assert deps["field_pack"]=={"tool","light","stash"}
    from industry import QUANTITIES
    assert {"pmw_cast","kiln"} <= deps["casting"] and "power" in deps["metals"]
    assert {"pmw_table","pmw_control","pmw_base"} <= deps["kiln"]
    assert all(len(grid.split())>=3 for _,group,_,grid in PAGES if group in {"tech","magic"})
    assert deps["trail"]=={"field_pack"} and deps["horizon"]=={"trail"}
    assert {p.stem for p in ADV.glob("*.json")}=={node(r[0]) for r in ROWS}
    for k, parents, x,y, icon, title, log, helptext, reward in ROWS:
        assert not set(parents.split())-keys and (x,y) not in rows
        rows.add((x,y))
        keys.add(k)
        adv=json.loads((ADV/(node(k)+".json")).read_bytes())
        if k in QUANTITIES:
            assert adv["criteria"]["verified"]["conditions"]["items"][0]["count"]=={"min":QUANTITIES[k]}
        assert adv["display"]["icon"]["id"]==full(icon.lstrip("!"))
        assert (adv["criteria"]["verified"]["trigger"]=="minecraft:impossible")==icon.startswith("!")
        assert title.encode() in en and log.encode() in en and helptext.encode() in en
        line=next(line for line in graph.splitlines() if f'advancement: "{NS+node(k)}"' in line)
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
    for name,(_,color,controller) in ROOMS.items():
        path=ROOT/"kubejs/data/dwm/structure/tardis/ars/rooms/new_world/recovery"/(name+".nbt")
        import gzip
        nbt=gzip.decompress(path.read_bytes())
        assert nbt==gzip.decompress(build(name,color))
        assert ("kubejs:"+controller).encode() in nbt and ("kubejs:"+name+"_panel").encode() in nbt
        assert b"minecraft:blast_furnace" not in nbt
    print(f"{len(keys)} quests and advancements, {len(ids)} unique IDs, {len(ROOMS)} ARS structures checked")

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
    assert len(parts)==156 and not parts-recipes.keys(), sorted(parts-recipes.keys())
    for _,_,_,_, icon,_,_,_, reward in ROWS:
        it=full(icon.lstrip("!"))
        assert it in items,it
        if not icon.startswith("!"):
            assert recipes.get(it), f"Missing acquisition recipe for {it}"
        if reward:
            assert full(reward.split()[0]) in items,reward
    for output, entries in recipes.items():
        for rid,kind,ingredients in entries:
            if rid.startswith("newworldcore:"):
                assert output in items and not set(ingredients)-items-{"_"},(rid,ingredients)
    cards={
        "grid_board":"mekanism:metallurgic_infuser mekanism:steel_casing oritech:machine_core_1 oritech:machine_core_2 oritech:machine_core_3 powah:energizing_orb pneumaticcraft:air_compressor immersiveengineering:workbench computercraft:computer_normal computercraft:computer_advanced",
        "network_board":"ae2:drive ae2:terminal ae2:inscriber",
        "pattern_board":"replication:disintegrator replication:identification_chamber replication:replication_terminal newworldcore:mining_module",
        "automation_board":"industrialforegoing:machine_frame_pity oritech:assembler_block ae2:controller celestech:stellar_fabricator replication:replicator_motor oritech:machine_core_4 oritech:machine_core_5 ae2:crafting_unit ae2:molecular_assembler ae2:wireless_access_point",
        "synthesis_board":"replication:replicator oritech:machine_core_6 oritech:machine_core_7 mekanism:digital_miner industrialforegoing:ore_laser_base",
        "metal_die":"kubejs:production_controller"
    }
    for card, outputs in cards.items():
        assert "kubejs:"+card in items and not recipes.get("kubejs:"+card)
        for out in outputs.split():
            count=2 if out in {"oritech:machine_core_2","oritech:machine_core_3","computercraft:computer_advanced"} else 1
            assert len(recipes[out])==count,(out,recipes[out])
            for rid,kind,slots in recipes[out]:
                if rid=="computercraft:computer_advanced_upgrade":
                    assert "computercraft:computer_normal" in slots
                else:
                    assert "kubejs:"+card in slots,(out,recipes[out])
                if out.startswith("oritech:machine_core_") and out[-1]!="1":
                    assert out[:-1]+str(int(out[-1])-1) in slots
    # Material closure. Only natural inputs and explicitly modeled machine transformations
    # may bootstrap a tier. Imported mod recipes with dynamic outputs are excluded.
    got={"minecraft:"+s for s in ("iron_ingot copper_ingot gold_ingot redstone amethyst_shard glass sand lapis_lazuli "
          "crafting_table furnace spyglass compass blast_furnace observer comparator piston book glass_pane chest hopper "
          "diamond redstone_block dark_oak_log oak_log stone smooth_stone oak_planks iron_trapdoor raw_iron").split()}
    # Check the actual starter recipes against the first exported tag representatives.
    # Quark's stone_tool_materials also accepts cobblestones in this pack.
    field={"minecraft:"+s for s in ("oak_planks","coal","andesite","cobblestone")}
    for key in ("stick","oak_slab","stone_pickaxe","torch","barrel"):
        item="minecraft:"+key
        assert any(t=="crafting" and set(inputs)-{"_"} <= field
                   for _,t,inputs in recipes[item]), (key,recipes[item][:2])
        field.add(item)
    got.update(field)
    got.update({"mekanism:ingot_osmium","oritech:adamant_ingot"})
    def resolve():
        old=-1
        while len(got)!=old:
            old=len(got)
            for out,choices in recipes.items():
                if any((r.startswith("newworldcore:") or (t=="crafting" and
                        r.split(":")[0] in {"ae2","replication","mekanism","mekanismgenerators","celestech","productivemetalworks"}
                        or r in {"matc:prudentium_essence","matc:inferium_crystal","projecte:alchemical_coal"}))
                        and set(i)-{"_"} and set(i)-{"_"}<=got for r,t,i in choices):
                    got.add(out)
    def need(*targets):
        resolve()
        assert not set(targets)-got, sorted(set(targets)-got)
    assert "kubejs:tanik_tablet" in items
    assert ("newworldcore:echo/tanik_tablet","crafting",[
        "minecraft:copper_ingot","minecraft:glass_pane","minecraft:copper_ingot",
        "minecraft:redstone","minecraft:compass","minecraft:redstone",
        "_","minecraft:copper_ingot","_"]) in recipes["kubejs:tanik_tablet"]
    need("kubejs:tanik_tablet","kubejs:research_console","dwm:tardis_key_1","dwm:tardis_exterior_capsule")
    assert {"powah:reactor_starter","powah:uraninite"} <= items
    got.update({"minecraft:clay_ball","minecraft:bucket"})
    need("productivemetalworks:fire_clay")
    assert any(t=="smelting" for _,t,_ in recipes["productivemetalworks:fire_brick"])
    got.add("productivemetalworks:fire_brick")
    need("productivemetalworks:black_foundry_controller","productivemetalworks:black_foundry_drain",
         "productivemetalworks:black_foundry_tank","productivemetalworks:liquid_heating_coil",
         "productivemetalworks:foundry_tap","productivemetalworks:casting_table")
    got.add("kubejs:grid_board")
    need("mekanism:metallurgic_infuser","kubejs:archive_console")
    got.update({"mekanism:basic_control_circuit","mekanism:alloy_infused","mekanism:ingot_steel","kubejs:metal_die"})
    assert any(r=="productivemetalworks:casting/cast/ingot" for r,_,_ in recipes["productivemetalworks:ingot_cast"])
    got.add("productivemetalworks:ingot_cast")
    need("replication:raw_replica","mekanism:steel_casing","kubejs:production_controller")
    got.update({"replication:replica_ingot","kubejs:network_board","kubejs:pattern_board"})
    need("replication:identification_chamber","replication:matter_tank","replication:chip_storage",
         "replication:memory_chip","replication:replication_terminal","replication:disintegrator",
         "replication:matter_network_pipe","mekanism:basic_universal_cable","newworldnetwork:fe_node_module")
    need("ae2:inscriber","ae2:certus_quartz_crystal","ae2:charger")
    # Only grant machine intermediates once their input, machine and press are available.
    for out, kind in [("charged_certus_quartz_crystal","charger"),("certus_quartz_dust","inscriber"),
                      ("fluix_crystal","transform"),("fluix_dust","inscriber"),("silicon","smelting"),
                      ("printed_silicon","inscriber"),("logic_processor","inscriber"),("engineering_processor","inscriber")]:
        assert any(t==("ae2:"+kind if kind!="smelting" else kind) for _,t,_ in recipes["ae2:"+out]),out
    got.update({"ae2:certus_quartz_dust","ae2:fluix_crystal","ae2:fluix_dust","ae2:silicon"})
    need("ae2:logic_processor_press","ae2:engineering_processor_press","ae2:silicon_press",
         "ae2:calculation_processor_press","ae2:energy_acceptor","ae2:fluix_glass_cable")
    got.update({"ae2:logic_processor","ae2:engineering_processor","ae2:printed_silicon"})
    need("ae2:terminal","ae2:drive","ae2:item_storage_cell_1k","celestech:holotablet")
    got.add("kubejs:automation_board")
    need("industrialforegoing:machine_frame_pity","celestech:stellar_fabricator","replication:replicator_motor")
    got.add("kubejs:synthesis_board")
    need("replication:replicator")
    # The non-crafting workstations must really exist on the running server.
    got.update({"minecraft:bone_meal","minecraft:wheat_seeds","minecraft:coal",
                "mysticalagriculture:prosperity_shard","mysticalagriculture:inferium_gemstone"})
    need("kubejs:infinity_1","matc:inferium_crystal","mysticalagriculture:prudentium_essence")
    for product,kind in [("botania:manasteel_ingot","botania:mana_infusion"),
                         ("botania:mana_diamond","botania:mana_infusion"),
                         ("neovitae:tabula_rasa","neovitae:ara_vitae_recipe"),
                         ("neovitae:tabula_robur","neovitae:ara_vitae_recipe")]:
        assert any(t==kind for _,t,_ in recipes[product]),product
        got.add(product)
    for i,world in enumerate(("koz","kiragi","arsiv","yarik","yanki"),1):
        target="kubejs:infinity_"+str(i)
        sample="kubejs:sample_"+world
        assert len(recipes[target])==1 and not recipes[sample]
        assert sample in items
        need(target)
        if i<5: assert "kubejs:infinity_"+str(i+1) not in got
        if i==3: assert "projecte:philosophers_stone" not in got
        got.add(sample)
    for out,material in [("philosophers_stone","arsiv"),("collector_mk1","yarik")]:
        options=recipes["projecte:"+out]
        assert len(options)==1 and "kubejs:sample_"+material in options[0][2]
    need(*(full(icon) for k,_,_,_,icon,*_ in ROWS if k not in OPTIONAL and not icon.startswith("!")))
    print(f"{len(parts)} project items, {sum(len(s.split()) for s in cards.values())} gated outputs, starter material closure checked")

def check_tablet(core):
    """Check the finished jar including the inherited screens patched after javac."""
    root="net/newworld/"
    terminals=("core/RoomControllerScreen","network/FENetworkNodeScreen","mining/MiningTerminalScreen",
               "mining/MiningModuleScreen","navigation/NavigationTerminalScreen",
               "navigation/StructureRadarScreen","navigation/RouteComputerScreen")
    with zipfile.ZipFile(core) as jar:
        def cls(name):
            return jar.read(root+name+".class")
        frame=cls("player/TabletFrame")
        for name in terminals:
            assert ("net.newworld."+name.replace("/",".")).encode() in frame,name
            data=cls(name)
            for marker in (b"net/newworld/player/TabletFrame",b"begin",b"end",b"pointer"):
                assert marker in data,(name,marker)
        for name in ("StationScreen","PlayerShipScreen","TabletHome"):
            assert b"net/newworld/player/TabletFrame" in cls("player/"+name)
        station=cls("player/StationScreen")
        for marker in (b"addSidebarScreenBlacklist", b"net.newworld.core.RoomControllerScreen", b"recipeBounds"):
            assert marker in station,marker
        assert b"addGuiContainerHandler" in cls("player/TabletJei")
        assert b"ShipConstruction" in cls("mixin/ArsPaymentMixin")
        assert b"foundry_tap" in cls("player/ProductionChamber")
        assert b"getMultiblockData" in cls("player/ProductionChamber")
        assert b"powah:reactor_starter" in cls("player/StarterPower")
        assert b"getMultiblockData" in cls("player/StationMenu")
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
        assert {"VillageTemplateMixin", "MatrixMenuMixin"} <= set(json.loads(jar.read(config))["mixins"])
        assert b"net/newworld/core/MatrixOrigin" in cls("core/MatrixDisplayScan")
        assert b"addDataSlots" in cls("mixin/MatrixMenuMixin")
        assert b"loadFromResource" in cls("mixin/VillageTemplateMixin")
        for block in (b"pneumaticcraft:display_table", b"pneumaticcraft:display_shelf"):
            assert block in cls("core/VillageTables"), block
        assert not any(p.startswith("probe/") for p in jar.namelist())
    print("Tablet, ship, station and seven terminal hooks checked")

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
