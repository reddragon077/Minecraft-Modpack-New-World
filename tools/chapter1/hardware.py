"""Build original static cuboid models, drops and machine-only templates into a staging tree."""
import gzip
import json
import sys
import struct
from pathlib import Path
from rooms import encode
import deck
import industrial
from industrial import model

NAMES = {
    "lab_housing": ("Laboratuvar gövdesi", "Laboratory housing"),
    "lab_drawer": ("Numune çekmecesi", "Sample drawer"),
    "lab_display": ("TANIK işlem paneli", "TANIK station display"),
    "sample_scanner": ("Numune tarama başlığı", "Specimen scanner head"),
    "refit_arm": ("Donanım kolu", "Refit arm"),
}
FACING = ["north", "east", "south", "west"]


def layout(head):
    body="newworldcore:lab_housing"
    palette=[dict(Name=body),dict(Name="kubejs:research_console")]
    for key in ("lab_drawer",head,"lab_display"):
        palette.append(dict(Name="newworldcore:"+key,Properties=dict(facing="north")))
    # First three positions are the front row, viewed while facing south.
    indices=[0,1,0,0,0,0,4,3,2,0,0,0]
    return palette,indices


def schematic(head):
    # Sponge v2. The paste anchor is the lower front centre (console).
    states,indices=layout(head)
    palette={st["Name"]+("[facing=north]" if "Properties" in st else ""):i
             for i,st in enumerate(states)}
    def name(key):
        return struct.pack(">H",len(key))+key.encode("ascii")
    fields=bytearray(b"\x0a"+name("Schematic"))
    for key,n in (("Version",2),("DataVersion",3955),("PaletteMax",len(palette))):
        fields.extend(b"\x03"+name(key)+struct.pack(">i",n))
    for key,n in (("Width",3),("Height",2),("Length",2)):
        fields.extend(b"\x02"+name(key)+struct.pack(">h",n))
    fields.extend(b"\x0b"+name("Offset")+struct.pack(">iiii",3,-1,0,0))
    fields.extend(b"\x0a"+name("Metadata")+encode(dict(WEOffsetX=-1,WEOffsetY=0,WEOffsetZ=0))[1])
    fields.extend(b"\x0a"+name("Palette")+encode(palette)[1])
    fields.extend(b"\x07"+name("BlockData")+struct.pack(">i",len(indices))+bytes(indices))
    fields.extend(b"\x09"+name("BlockEntities")+struct.pack(">Bi",10,0)+b"\x00")
    return gzip.compress(bytes(fields),mtime=0)


def machine(head):
    palette,indices=layout(head)
    cells=[dict(pos=[i%3,i//6,(i//3)%2],state=state) for i,state in enumerate(indices)]
    obj=dict(DataVersion=3955,size=[3,2,2],palette=palette,blocks=cells,entities=[])
    return gzip.compress(b"\x0a\0\0"+encode(obj)[1],mtime=0)


def build(root):
    def save(path,value):
        target=root/path
        target.parent.mkdir(exist_ok=True,parents=True)
        if isinstance(value,bytes):target.write_bytes(value)
        else:target.write_text(json.dumps(value,ensure_ascii=False,indent=2)+"\n",encoding="utf8",newline="\n")
    art=Path("assets/newworldcore")
    data=Path("data/newworldcore")
    # Same base plate for every tier. The bridge renderer supplies removable equipment.
    save(art/"blockstates/matrix_bank.json",{"variants":{"":{"model":"newworldcore:block/matrix_bank"}}})
    save(art/"models/block/matrix_bank.json",{"parent":"minecraft:block/cube_all",
        "textures":{"all":"newworldcore:block/industrial/carbon"}})
    # WorldEdit fixtures use one render anchor, a solid footing and an invisible hit envelope.
    for name in ("station_fe","station_warp","station_engine","matrix_shell","matrix_plinth",
                 "system_arc","system_shield","system_gravity","system_radar","system_mining","system_shell","system_base"):
        save(art/"blockstates"/(name+".json"),{"variants":{"":{"model":"newworldcore:block/matrix_bank"}}})
    for name, content in industrial.textures():
        save(art/"textures/block/industrial"/name, content)
    from finishes import matrix_metals
    save(art/"textures/entity/matrix_metals.png",matrix_metals())
    for name in industrial.TERMINALS:
        save(art/"models/block"/(name+".json"), industrial.terminal(name))
    fittings={**NAMES,**deck.NAMES}
    for i,loc in enumerate(["tr_tr","en_us"]):
        path=art/"lang"/(loc+".json")
        actual=json.loads((root/path).read_bytes())
        actual.update({"block.newworldcore."+k:v[i] for k,v in fittings.items()})
        for k,tr,en in (("arc","Ark reaktörü","Arc reactor"),("shield","Kalkan jeneratörü","Shield generator"),
                        ("gravity","Yer çekimi düzenleyici","Gravity regulator"),("radar","Yapı radarı","Structure radar"),
                        ("mining","Madencilik","Mining"),("base","Sistem tabanı","System base"),("shell","Sistem kasası","System housing")):
            actual["block.newworldcore.system_"+k]=(tr,en)[i]
        save(path,actual)
    for key in fittings:
        name="newworldcore:block/"+key
        variants={"":{"model":name}} if key=="lab_housing" else {
            "facing="+f:dict(model=name,y=i*90) for i,f in enumerate(FACING)}
        if key=="grow_bed":
            variants={}
            for stage in range(4):
                suffix="" if stage==0 else "_"+str(stage)
                for i,f in enumerate(FACING):
                    variants[f"facing={f},stage={stage}"]=dict(model=name+suffix,y=i*90)
                if stage:save(art/"models/block"/(key+suffix+".json"),deck.model(key,stage))
        save(art/"blockstates"/(key+".json"),dict(variants=variants))
        save(art/"models/block"/(key+".json"),deck.model(key) if key in deck.NAMES else model(key))
        save(art/"models/item"/(key+".json"),dict(parent=name))
        save(data/"loot_table/blocks"/(key+".json"),dict(type="minecraft:block",pools=[
            dict(rolls=1,conditions=[dict(condition="minecraft:survives_explosion")],
                 entries=[dict(type="minecraft:item",name="newworldcore:"+key)])]))
    tag=Path("data/minecraft/tags/block/mineable/pickaxe.json")
    mining=json.loads((root/tag).read_bytes())
    for name in fittings:
        if "newworldcore:"+name not in mining["values"]:
            mining["values"].append("newworldcore:"+name)
    save(tag,mining)
    for key,plan in deck.plans().items():
        save(data/"structure/deck"/(key+".nbt"),plan.nbt())
    for head in ("sample_scanner","refit_arm"):
        save(data/"structure/lab"/(head+".nbt"),machine(head))


def fit_dashboard(root):
    """Keep whole telemetry values visible on the bridge in both locales."""
    path=root/"data/computercraft/lua/rom/programs/newworld.lua"
    code=path.read_text("utf8")
    start=code.index("local function pair(")
    end=code.index("\nend",start)
    code=code[:start]+"""local compactLabels = {
    ["GEMI ENERJISI"]="ENERJI", ["ACIL KAPASITOR"]="REZERV", ["WARP ENERJISI"]="WARP",
    ["SHIP ENERGY"]="POWER", ["EMERGENCY CAPACITOR"]="RESERVE", ["WARP ENERGY"]="WARP",
    ["SEYAHAT SINIFI"]="SINIF", ["TRAVEL CLASS"]="CLASS", ["MOTOR DURUMU"]="MOTOR",
    ["ENGINE STATUS"]="ENGINE", ["MATRIS DURUMU"]="MATRIS", ["MATRIX STATUS"]="MATRIX",
    ["TAHMINI MALIYET"]="MALIYET", ["TAHMINI BEKLEME"]="BEKLEME"
}
local function pair(x1, x2, y, label, value, valueColor)
    local left, right = x1 + 2, x2 - 2
    local width = math.max(1, right - left + 1)
    local name, reading = localizeText(label), localizeText(value)
    if #name + #reading + 1 > width then
        name = compactLabels[name] or name
    end
    if #name + #reading + 1 > width then
        reading = reading:gsub(" / ", "/")
    end
    writeAt(left, y, name, colors.lightGray, colors.black, math.max(0, width - #reading - 1))
    rightText(right, y, reading, valueColor or colors.white, colors.black, width)"""+code[end:]
    path.write_text(code,encoding="utf8",newline="\n")


if __name__=="__main__":
    if sys.argv[1:]==["--worldedit"]:
        out=Path(__file__).resolve().parents[2]/"structures"/"nw_lab"
        out.mkdir(parents=True,exist_ok=True)
        for head in ("sample_scanner","refit_arm"):
            (out/("nw_"+head+".schem")).write_bytes(schematic(head))
    else:
        build(Path(sys.argv[1]))
        fit_dashboard(Path(sys.argv[1]))
