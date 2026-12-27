"""Build original, empty ARS modules. No player NBT or pre-equipped machines."""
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
    # Central equipment bay, service aisle on both sides and one straight ARS continuation.
    for x in range(15):
        for y in range(6):
            for z in range(13):
                dx, dz = abs(x - 7), abs(z - 6)
                name = "air"
                if y == 0:
                    name = stripe if dx == 3 or (dz == 3 and dx < 3) else tile
                elif y == 5:
                    name = light if dx in (0, 4) and dz < 5 else dark
                elif dz == 6 or dx == 7:
                    name = dark if y in (1, 4) else pale
                    if ((dz == 6 and dx in (2, 6)) or (dx == 7 and dz in (0, 4))):
                        name = light if y == 3 else stripe
                    if dz == 6 and dx < 2 and y <= 3:
                        name = "air"
                elif dx == 6 and dz in (2, 3) and y == 1:
                    name = tile
                elif dx == 6 and dz == 0:
                    name = light if y < 4 else dark
                elif dx == 5 and dz == 0 and y < 4:
                    name = pane
                if dx <= 2 and dz <= 2 and y <= 3:
                    if y == 0:
                        name = light if dx == dz == 0 else tile
                    elif y == 3:
                        name = light if dx == dz == 0 else pale
                    elif dx == 2 or dz == 2:
                        name = pane if (dx + dz <= 3) else dark
                set_at(x, y, z, name)
    for y, half in [(1, "lower"), (2, "upper")]:
        set_at(7, y, 4, "iron_door", dict(facing="south", half=half, hinge="left", open="false", powered="false"))
    # Both buttons strongly power the solid block beside the upper door.
    set_at(6, 2, 4, stripe)
    for z, face in [(3, "north"), (5, "south")]:
        set_at(6, 2, z, "stone_button", dict(face="wall", facing=face, powered="false"))
    set_at(7, 0, 0, "dwm:tardis_ars_destroyer", dict(facing="north", waterlogged="false"), tacIndex=0, tacIsInitial=b"\0")
    set_at(7, 2, 12, "dwm:tardis_ars_creator", dict(facing="north", waterlogged="false"), index=0, isInitial=b"\0")
    # Like the bridge, equipment is placed onto the lit center tile. Furnaces are player supplied.
    assert len(grid) == 15*6*13
    assert palette[grid[7, 1, 6]["state"]]["Name"] == "minecraft:air"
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
