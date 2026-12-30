"""Build original static cuboid models, drops and machine-only templates into a staging tree."""
import gzip
import json
import sys
import struct
from pathlib import Path
from rooms import encode
import deck

NAMES = {
    "lab_housing": ("Laboratuvar gövdesi", "Laboratory housing"),
    "lab_drawer": ("Numune çekmecesi", "Sample drawer"),
    "lab_display": ("TANIK işlem paneli", "TANIK station display"),
    "sample_scanner": ("Numune tarama başlığı", "Specimen scanner head"),
    "refit_arm": ("Donanım kolu", "Refit arm"),
}
FACING = ["north", "east", "south", "west"]
PALETTE = dict(dark="black_concrete", steel="gray_concrete", trim="light_gray_concrete",
               shell="quartz_block_bottom", gold="yellow_concrete", cyan="cyan_concrete",
               ice="diamond_block", violet="purpur_block", led="sea_lantern")


def model(key):
    elements = []
    def box(mat,x,y,z,X,Y,Z):
        assert mat in PALETTE and 0<=x<X<=16 and 0<=y<Y<=16 and 0<=z<Z<=16
        # The machine faces north. Positive x in the drawing points left to the viewer.
        elements.append({"from":[x,y,z],"to":[X,Y,Z],
                         "faces":{f:{"texture":"#"+mat} for f in FACING+["up","down"]}})
    if key=="lab_housing":
        box("dark",.5,0,.5,15.5,16,15.5)
        for side in range(4):
            def inset(mat,x,y,X,Y,z):
                b=[[x,y,-z,X,Y,0],[16,y,x,16+z,Y,X],[x,y,16,X,Y,16+z],[-z,y,x,0,Y,X]][side]
                # Recessed face plates stay inside the block boundary.
                for j in [0,2,3,5]:b[j]=0.5+b[j]*15/16
                box(mat,*b)
            inset("shell",1,2,15,14,.35)
            inset("steel",3,5,13,11,.45)
            inset("dark",3.5,5.5,12.5,10.5,.48)
            inset("led",5,7.5,11,8.5,.52)
            for x in (1.5,13.5):
                inset("gold",x,9,x+1,11,.5)
                inset("steel",x,3,x+1,4,.5)
    else:
        box("steel",0,0,13,16,16,16)
        box("dark",0,0,1,16,2,13)
        box("trim",1,1,0,15,2,1)
        box("dark",0,14,2,16,16,13)
        for x in (0,14):
            box("steel",x,2,3,x+2,14,13)
            box("shell",x,2,2,x+2,14,3)
            box("gold",x,11,1,x+2,13,2)
            box("dark",x+.5,3,1.5,x+1.5,4,2)
        if key=="lab_display":
            box("shell",2,2,2,14,14,9)
            box("dark",3,5,1,13,13,2)
            for x,h in enumerate([2,4,1,3,5,1,2]):
                box("ice",4+x,6,.6,4.7+x,6+h,1)
            for x in (4,7,10):
                box("gold" if x==4 else "steel",x,3,.5,x+2,4,2)
        elif key=="lab_drawer":
            box("dark",2,9,2,14,14,13)
            for x in (5,7.5,10):
                box("ice",x,11,1,x+1.5,12.5,2)
            box("steel",2,2,1,14,5,13)
            box("dark",3,2.5,.5,13,4.5,1)
            box("ice",5,3,0,11,4,.5)
            box("shell",3,5,1,13,5.5,11)
            for x in (3,12):box("trim",x,5.5,1,x+1,7,11)
            box("trim",4,5.5,1,12,6.5,2)
            box("gold",6,5.5,0,10,6.5,1)
        elif key=="sample_scanner":
            for y in (2,12):
                box("steel",2,y,3,14,y+2,13)
                box("ice",4,y+(.0 if y==12 else 1),2,12,y+(1 if y==12 else 2),3)
            for x in (2,13):box("cyan",x,4,4,x+1,12,5)
            box("dark",3,4,12,13,12,13)
            box("ice",3,7.5,3,13,8,12)
            box("steel",6,5.5,6,10,7.5,10)
            box("trim",6,8,6,10,9.5,10)
            box("gold",8,8,5.5,9,9,6)
            box("gold",7,6,5.5,8,7.5,6)
            for x in (4,11):box("ice",x,4,10,x+1,5,12)
            box("led",6,11,6,10,12,10)
        elif key=="refit_arm":
            box("dark",2,2,12,14,14,13)
            for x in (3,10):
                box("gold",x,2,4,x+3,4,11)
                box("steel",x,4,6,x+3,6,9)
            box("shell",3,10,6,6,14,12)
            box("steel",3,9,5,7,12,8)
            box("shell",7,9,5,10,11,8)
            box("violet",7,7,5,9,9,8)
            box("violet",7,6,4,9,7,6)
            box("gold",11,9,6,13,13,13)
            box("trim",10,8,5,12,11,8)
            box("violet",5,14,1,11,15,2)
    used={face["texture"][1:] for e in elements for face in e["faces"].values()}
    return dict(parent="minecraft:block/block",textures={"particle":"#steel",**{
        m:"minecraft:block/"+PALETTE[m] for m in sorted(used)}}, elements=elements)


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
    fittings={**NAMES,**deck.NAMES}
    for i,loc in enumerate(["tr_tr","en_us"]):
        path=art/"lang"/(loc+".json")
        actual=json.loads((root/path).read_bytes())
        actual.update({"block.newworldcore."+k:v[i] for k,v in fittings.items()})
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


if __name__=="__main__":
    if sys.argv[1:]==["--worldedit"]:
        out=Path(__file__).resolve().parents[2]/"structures"/"nw_lab"
        out.mkdir(parents=True,exist_ok=True)
        for head in ("sample_scanner","refit_arm"):
            (out/("nw_"+head+".schem")).write_bytes(schematic(head))
    else:
        build(Path(sys.argv[1]))
