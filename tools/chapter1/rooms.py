"""Build commissioned ARS rooms with an enclosed process bay, a service desk and an onward socket."""
import gzip
import json
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2] / "kubejs"
ROOMS = {
    "laboratory": ("Saha laboratuvarı", "cyan", "research_console"),
    "archive": ("Seyir arşivi", "blue", "archive_console"),
    "foundry": ("Dökümhane", "orange", "production_controller"),
}

def encode(obj):
    def text(value):
        raw = value.encode("utf-8")
        return struct.pack(">H", len(raw)) + raw
    if isinstance(obj, str):
        return 8, text(obj)
    if isinstance(obj, int):
        return 3, struct.pack(">i", obj)
    if isinstance(obj, bytes):
        return 1, obj
    if isinstance(obj, list):
        entries = [encode(i) for i in obj]
        kind = entries[0][0] if entries else 10
        assert all(t == kind for t, _ in entries)
        return 9, struct.pack(">Bi", kind, len(entries)) + b"".join(data for _, data in entries)
    data = bytearray()
    for key, value in obj.items():
        kind, payload = encode(value)
        data.extend(bytes([kind]) + text(key) + payload)
    return 10, bytes(data) + b"\0"

def build(key, color):
    grid = {}
    palette = []
    def set_at(x, y, z, block, props=None, **nbt):
        state = {"Name": block if ":" in block else "minecraft:" + block}
        if props:
            state["Properties"] = props
        if state not in palette:
            palette.append(state)
        b = {"pos": [x, y, z], "state": palette.index(state)}
        if nbt:
            b["nbt"] = dict(id=state["Name"], **nbt)
        grid[x, y, z] = b

    light = "newworldmatrix:ship_light_panel"
    dark = "newworldshipdecor:ship_hull_dark_normal"
    pale = "newworldshipdecor:ship_hull_light_normal"
    tile = "newworldshipdecor:ship_floor_panel_normal"
    stripe = color + "_concrete"
    pane = color + "_stained_glass"
    # Preserve ARS socket spacing. Keep the entrance-to-socket line open, with a single
    # equipment counter on the right and one sealed glass bay against the opposite wall.
    for x in range(15):
        for y in range(6):
            for z in range(13):
                name = "air"
                if y == 0:
                    name = tile
                elif y == 5:
                    name = light if x in (2, 8) and 2 <= z <= 10 else dark
                elif x in (0,14) or z in (0,12):
                    name = dark if y in (1,4) else pale
                    if z == 0 and abs(x-7) <= 1 and y <= 3:
                        name = "air"
                    if z == 12 and x == 7 and y in (1,3):
                        name = dark
                    if x == 0 and 4 <= z <= 8 and y == 2:
                        name = stripe
                    if x == 0 and 5 <= z <= 7 and y == 3:
                        name = dark
                # No cavity or service ledge above the sealed volume.
                if x >= 9 and 4 <= z <= 8:
                    if y == 0:
                        name = light if (x,z)==(11,6) else tile
                    elif y == 3:
                        name = light if (x,z)==(11,6) else (stripe if x==9 or z in (4,8) else dark)
                    elif y >= 4:
                        name = dark
                    elif x >= 13 or (x==9 and z in (4,8)):
                        name = dark
                    elif x == 9 or z in (4,8):
                        name = pane
                set_at(x, y, z, name)
    set_at(7,0,0,"dwm:tardis_ars_destroyer",dict(facing="north",waterlogged="false"),tacIndex=0,tacIsInitial=b"\0")
    set_at(7,2,12,"dwm:tardis_ars_creator",dict(facing="north",waterlogged="false"),index=0,isInitial=b"\0")
    for y, half in [(1, "lower"), (2, "upper")]:
        set_at(9,y,6,"iron_door",dict(facing="east",half=half,hinge="left",open="false",powered="false"))
    set_at(9,2,5,stripe)
    for x, face in [(8,"west"), (10,"east")]:
        set_at(x,2,5,"stone_button",dict(face="wall",facing=face,powered="false"))
    set_at(11,1,6,"kubejs:"+ROOMS[key][2])
    set_at(0,2,6,"kubejs:"+key+"_panel")
    # Only functional work surfaces project into the room. The top of each is clear.
    for z,block in enumerate({
        "laboratory": ("crafting_table","smithing_table","ae2:cell_workbench"),
        "archive": ("cartography_table","crafting_table","lectern"),
        "foundry": ("stonecutter","smithing_table","crafting_table")
    }[key],5):
        props = dict(facing="east") if block in ("lectern","stonecutter") else None
        set_at(1,1,z,block,props)
    if key=="foundry":
        set_at(12,1,6,"blast_furnace",dict(facing="north",lit="false"))
    def block_at(x,y,z):
        return palette[grid[x,y,z]["state"]]["Name"]
    assert len(grid)==15*6*13
    assert all(block_at(x,y,z)=="minecraft:air" for x in range(6,9)
               for z in range(12) for y in range(1,4) if (x,y,z)!=(8,2,5))
    assert all(block_at(x,y,z)=="minecraft:air" for x in range(2,8)
               for y in range(1,5) for z in range(1,12))
    assert block_at(11,1,6)=="kubejs:"+ROOMS[key][2]
    assert block_at(0,2,6)=="kubejs:"+key+"_panel"
    assert all(block_at(1,2,z)=="minecraft:air" for z in (5,6,7))
    assert block_at(9,1,6)=="minecraft:iron_door"
    assert block_at(8,2,5)==block_at(10,2,5)=="minecraft:stone_button"
    if key=="foundry":
        assert block_at(12,1,6)=="minecraft:blast_furnace"
    ordered = sorted(grid.values(), key=lambda b: (int("nbt" in b), b["pos"][1], b["pos"][2], b["pos"][0]))
    nbt = dict(size=[15,6,13], entities=[], palette=palette, blocks=ordered, DataVersion=3955)
    return gzip.compress(b"\x0a\0\0" + encode(nbt)[1], mtime=0)

def write(path, data):
    p = ROOT / path
    p.parent.mkdir(parents=True, exist_ok=True)
    if isinstance(data, bytes):
        p.write_bytes(data)
    else:
        p.write_text(json.dumps(data, indent=2, ensure_ascii=False)+"\n", encoding="utf8", newline="\n")

def generate():
    path = "data/dwm/tardis/ars/rooms/new_world/recovery"
    keys = {"title.nw.recovery": "01 • Kurtarma", "title.nw.recovery.tag": "Gemi sistemleri"}
    write(path+"/_category.json", dict(title="title.nw.recovery", tag="title.nw.recovery.tag"))
    for i, (key, (title, color, controller)) in enumerate(ROOMS.items(), 1):
        ident = "tardis/ars/rooms/new_world/recovery/"+key
        keys["title.nw."+key] = title
        write(f"{path}/{i:05d}-{key}.json", dict(structure="dwm:"+ident, substitutes={}, title="title.nw."+key))
        write("data/dwm/structure/"+ident+".nbt", build(key, color))
    for lang in ("tr_tr", "en_us"):
        write("assets/newworldchapter/lang/"+lang+".json", keys)

if __name__ == "__main__":
    generate()
