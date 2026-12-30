"""Original modular ship fittings, north-facing machine layouts and gallery.
Coordinates are X east, Y up, Z south. Shared source for vanilla and WorldEdit.
"""
import gzip
import struct
from pathlib import Path
from rooms import encode

NAMES = {
    "galley_hob": ("Sefer ocağı","Galley range"),
    "galley_sink": ("Su arıtma evyesi","Purification sink"),
    "grow_bed": ("Hidroponik tepsi","Hydroponic tray"),
    "grow_lamp": ("Fidanlık ışığı","Grow light"),
    "rinse_column": ("Arındırma sütunu","Decontamination column"),
    "rinse_jet": ("Yıkama başlığı","Rinse nozzle"),
    "med_chair": ("Muayene koltuğu","Examination seat"),
    "med_arm": ("Tanı kolu","Diagnostic arm"),
    "star_chart": ("Yıldız haritası","Star chart"),
    "power_gauge": ("Rezerv göstergesi","Reserve gauge"),
    "warp_lens_unit": ("Warp halkası","Warp ring"),
    "drive_rotor": ("Motor bobini","Drive coil"),
    "bridge_scope": ("Köprü ekranı","Bridge display"),
    "bridge_brake": ("Köprü el freni","Bridge handbrake")
}
# Keep .89 worlds readable without offering compact matrix equipment in new builds.
LEGACY = {"power_gauge", "warp_lens_unit", "drive_rotor"}
SHADES=dict(night="black_concrete",steel="gray_concrete",bone="quartz_block_bottom",
            led="sea_lantern",ice="diamond_block",aqua="cyan_concrete",mint="oxidized_copper",
            gold="yellow_concrete",red="red_concrete",plum="purple_concrete",violet="purpur_block",sky="light_blue_concrete")

def model(k,stage=0):
    if k not in LEGACY:
        import industrial
        return industrial.model(k,stage)
    elements=[]
    def box(m,x,y,z,u,v,w):
        assert 0<=x<u<=16 and 0<=y<v<=16 and 0<=z<w<=16,(m,x,y,z,u,v,w)
        elements.append(dict(**{"from":[x,y,z],"to":[u,v,w]},faces={
            f:{"texture":"#"+m} for f in ("north","east","south","west","up","down")}))
    def face(m,x,y,u,v,z=0):box(m,x,y,z,u,v,z+.5)
    def ring(m,r,z,y=8,d=1):
        for x in (-1,1):
            for a,b,c,e in ((-r/2,r-1,r/2,r),(r-1,-r/2,r,r/2),(r/2,r/2,r-1,r/2+1),(-r+1,-r/2-1,-r/2,-r/2)):
                x1,x2=sorted((8+a*x,8+c*x))
                y1,y2=sorted((y+b*x,y+e*x))
                box(m,x1,y1,z,x2,y2,z+d)
            for u in (-1,1):
                a=8+x*(r-1.5)
                b=y+u*(r/2+1)
                if r>4:box(m,a-.5,b-.5,z,a+.5,b+.5,z+d)
    def spine():
        box("night",1,0,11,15,16,16)
        for x in (0,14):
            box("bone",x,0,2,x+2,16,15)
            face("gold",x,12,x+2,14,1.5)
        for y in (0,14):box("steel",2,y,2,14,y+2,14)
    if k=="power_gauge":
        spine()
        for i in range(3):
            for j in range(3):
                x,y=2.5+3.8*i,2.5+3.8*j
                box("steel",x,y,3,x+3.4,y+3.4,14)
                face("night",x+.3,y+.3,x+3,y+3,2.5)
                face("gold" if i+j else "red",x+1,y+.5,x+2.5,y+1.5+.6*((i+j)%3),2)
        for x in (0,14):face("red",x,1,x+2,3,1.5)
    elif k=="warp_lens_unit":
        box("steel",0,0,2,16,2,15)
        box("night",1,2,11,15,15,16)
        for x in (0,14):
            box("aqua",x,2,5,x+2,15,10)
            box("ice",x,3,4,x+1,14,6)
            box("bone",x,14,5,x+2,16,11)
        ring("led",6,6,9)
        ring("ice",4,4,9)
        box("sky",6,7,2,10,11,7)
        face("led",7,8,9,10,1.5)
        box("mint",6,0,0,10,2,3)
    elif k=="drive_rotor":
        box("steel",0,0,0,16,2,16)
        box("night",5,5,0,11,11,16)
        for z in (1,6,11):
            ring("plum",7,z,8,3)
            ring("violet",6,z-.25,8,1)
            for x in (1,13):box("bone",x,1,z,x+2,6,z+3)
            box("gold",6,14,z,10,16,z+3)
        face("violet",6,6,10,10)
        face("led",7,7,9,9)
    else:raise ValueError(k)
    used={s["texture"][1:] for e in elements for s in e["faces"].values()}
    return dict(parent="minecraft:block/block",textures={"particle":"minecraft:block/gray_concrete",**{
        m:"minecraft:block/"+SHADES[m] for m in sorted(used)}},elements=elements)

class Plan:
    def __init__(self,x,y,z,anchor):
        self.size=(x,y,z)
        self.anchor=anchor
        self.cells={}
        self.floors=set()

    def put(self,x,y,z,k,**props):
        if k in NAMES or k in ("lab_drawer","lab_display","sample_scanner","refit_arm"):
            props.setdefault("facing","north")
            if k=="grow_bed":props.setdefault("stage","0")
        if ":" not in k:k="newworldcore:"+k
        assert (x,y,z) not in self.cells
        assert all(0<=a<b for a,b in zip((x,y,z),self.size))
        self.cells[x,y,z]=(k,props)

    def export(self,include_air=False):
        x,y,z=self.size
        states=[]
        cells=[]
        indexes=[]
        for j in range(y):
            for l in range(z):
                for i in range(x):
                    at=i,j,l
                    k,props=self.cells.get(at,("minecraft:air",{}))
                    if k=="minecraft:air" and not include_air:continue
                    state={"Name":k}
                    if props:state["Properties"]=props
                    if state not in states:states.append(state)
                    indexes.append(states.index(state))
                    cells.append(dict(pos=list(at),state=indexes[-1]))
        return dict(size=list(self.size),palette=states,blocks=cells,entities=[],DataVersion=3955)

    def nbt(self):
        return gzip.compress(b"\x0a\0\0"+encode(self.export())[1],mtime=0)

    def schem(self):
        doc=self.export(True)
        sx,sy,sz=self.size
        dx,dy,dz=(-n for n in self.anchor)
        palette={}
        for i,s in enumerate(doc["palette"]):
            props=s.get("Properties")
            key=s["Name"]+("["+",".join(k+"="+v for k,v in props.items())+"]" if props else "")
            palette[key]=i
        assert len(palette)<128
        raw=bytes(b["state"] for b in doc["blocks"])
        def name(key):return struct.pack(">H",len(key))+key.encode("ascii")
        out=bytearray(b"\x0a"+name("Schematic"))
        for k,n in (("Version",2),("DataVersion",3955),("PaletteMax",len(palette))):
            out.extend(b"\x03"+name(k)+struct.pack(">i",n))
        for k,n in (("Width",sx),("Height",sy),("Length",sz)):
            out.extend(b"\x02"+name(k)+struct.pack(">h",n))
        out.extend(b"\x0b"+name("Offset")+struct.pack(">iiii",3,dx,dy,dz))
        out.extend(b"\x0a"+name("Metadata")+encode(dict(WEOffsetX=dx,WEOffsetY=dy,WEOffsetZ=dz))[1])
        out.extend(b"\x0a"+name("Palette")+encode(palette)[1])
        out.extend(b"\x07"+name("BlockData")+struct.pack(">i",len(raw))+raw)
        out.extend(b"\x09"+name("BlockEntities")+struct.pack(">Bi",10,0)+b"\x00")
        return gzip.compress(bytes(out),mtime=0)


def plans():
    result={}
    p=result["galley"]=Plan(5,2,1,(2,0,0))
    for x,k in enumerate(("lab_drawer","galley_hob","lab_housing","galley_sink","lab_drawer")):
        p.put(x,0,0,k)
    for x,k in ((0,"lab_housing"),(2,"lab_display"),(4,"lab_housing")):p.put(x,1,0,k)
    p=result["nursery"]=Plan(2,3,2,(0,0,0))
    for x in (0,1):
        for z in (0,1):
            p.put(x,0,z,"grow_bed")
            p.put(x,2,z,"grow_lamp")
    p=result["wash"]=Plan(4,4,1,(1,1,0))
    for x in range(4):
        p.put(x,0,0,"newworldmatrix:ship_floor_grate")
        if x in (0,3):
            for y in (1,2):p.put(x,y,0,"rinse_column")
            p.put(x,3,0,"lab_housing")
        else:p.put(x,3,0,"rinse_jet")
    p=result["infirmary"]=Plan(3,3,3,(1,0,0))
    p.put(1,0,1,"med_chair")
    p.put(1,2,1,"med_arm")
    p.put(1,0,2,"lab_housing")
    for x in (0,2):
        p.put(x,0,2,"lab_drawer")
        p.put(x,1,2,"lab_display")
        p.put(x,2,2,"lab_housing")
    p.put(1,2,2,"newworldmatrix:ship_light_panel")
    p=result["archive"]=Plan(4,3,1,(2,0,0))
    for x,k in enumerate(("lab_housing","lab_housing","kubejs:archive_console","lab_drawer")):p.put(x,0,0,k)
    for x,k in enumerate(("lab_display","star_chart","star_chart","lab_drawer")):p.put(x,1,0,k)
    p.put(3,2,0,"lab_drawer")
    p=result["bridge"]=Plan(5,2,1,(2,0,0))
    for x,k in enumerate(("lab_housing","mining_terminal","navigation_terminal","structure_radar","lab_housing")):p.put(x,0,0,k)
    for x in (1,2,3):p.put(x,1,0,"bridge_scope")
    p.put(0,1,0,"bridge_brake")
    return result

if __name__=="__main__":
    base=Path(__file__).resolve().parents[2]/"structures/nw_deck"
    base.mkdir(parents=True,exist_ok=True)
    for key,p in plans().items():
        (base/("nw_"+key+".schem")).write_bytes(p.schem())
        print(key,p.size,len(p.cells))
