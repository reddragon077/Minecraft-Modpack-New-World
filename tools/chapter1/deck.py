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
SHADES=dict(night="black_concrete",steel="gray_concrete",mid="gray_terracotta",bone="quartz_block_bottom",
            led="sea_lantern",ice="diamond_block",aqua="cyan_concrete",mint="oxidized_copper",
            gold="yellow_concrete",amber="orange_concrete",red="red_concrete",
            plum="purple_concrete",violet="purpur_block",leaf="lime_concrete",pine="green_concrete",
            sea="blue_concrete",sky="light_blue_concrete",soil="brown_terracotta",water="light_blue_concrete")

def model(k,stage=0):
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
    def cabinet():
        box("night",1,0,1,15,1,15)
        box("bone",0,1,1,16,11,16)
        box("steel",0,11,0,16,12,16)
        face("night",1,2,15,10,.5)
        face("steel",2,3,14,9)
        face("gold",6,7,10,8)
        face("ice",3,4,5,5)
    def spine():
        box("night",1,0,11,15,16,16)
        for x in (0,14):
            box("bone",x,0,2,x+2,16,15)
            face("gold",x,12,x+2,14,1.5)
        for y in (0,14):box("steel",2,y,2,14,y+2,14)
    if k in ("galley_sink","galley_hob"):
        cabinet()
        if k=="galley_sink":
            box("bone",1,12,1,15,12.6,13)
            box("aqua",2,12.6,2,14,13,12)
            box("ice",3,13,3,13,13.3,11)
            box("steel",7,12,13,9,16,15)
            box("bone",7,15,8,9,16,14)
            box("aqua",7,14,8,9,15,9)
        else:
            for x in (2,9):
                box("night",x,12,3,x+5,12.5,11)
                box("amber",x+.5,12.5,4,x+4.5,13,10)
                box("gold",x+1,13,5,x+4,13.5,9)
                box("night",x+1.5,13.5,6,x+3.5,14,8)
            box("steel",0,12,14,16,16,16)
            face("amber",4,13,12,15,13.5)
            face("night",3,3,13,8)
            face("amber",5,4,11,5)
    elif k=="grow_bed":
        box("night",1,0,1,15,3,15)
        box("bone",0,3,0,16,6,16)
        box("steel",1,6,1,15,7,15)
        box("aqua",2,7,2,14,7.5,14)
        for x in (3,9):
            for z in (3,9):
                box("soil",x,7.5,z,x+4,8,z+4)
                if stage:
                    h=8+stage*2
                    box("pine",x+1,8,z+1,x+3,h,z+3)
                    box("leaf",x-1,h-1,z+1,x+5,h,z+3)
                    box("leaf",x+1,h,z,x+3,h+1,z+4)
                    if stage==3:box("amber",x+1,h-3,z,x+3,h-1,z+1)
        for x in (1,13):box("mint" if stage<3 else "gold",x,6,0,x+2,7,1)
    elif k in ("grow_lamp","rinse_jet"):
        box("night",0,13,0,16,16,16)
        box("bone",1,12,1,15,13,15)
        for x in (2,7,12):
            box("led" if k=="grow_lamp" else "ice",x,11,2,x+2,12,14)
        for x in (0,14):box("leaf" if k=="grow_lamp" else "sky",x,12,0,x+2,14,1)
        if k=="rinse_jet":
            box("steel",5,10,5,11,11,11)
            box("aqua",6,9,6,10,10,10)
    elif k=="rinse_column":
        spine()
        box("aqua",3,2,5,13,14,13)
        box("sky",4,2,3,12,14,10)
        box("ice",5,2,2,7,14,4)
        for i in range(4):face("led",9,3+i*2.5,12,4+i*2.5,2.5)
        box("steel",2,7,1,14,9,15)
        face("gold",6,7,10,9,.5)
    elif k=="med_chair":
        box("steel",2,0,2,14,2,15)
        box("night",5,2,5,11,6,13)
        box("bone",1,6,1,15,8,16)
        box("aqua",3,8,1,13,9,14)
        box("steel",2,8,13,14,15,16)
        box("mint",3,9,12,13,15,13)
        box("bone",4,13,11,12,16,14)
        for x in (0,13):
            box("bone",x,7,4,x+3,10,13)
            box("gold",x,8,3,x+3,10,4)
    elif k=="med_arm":
        box("steel",0,13,4,16,16,12)
        box("bone",1,5,6,5,13,10)
        box("night",.5,4,5,5.5,9,11)
        face("gold",2,5,4,7,4.5)
        box("bone",5,5,6,12,8,10)
        box("steel",9,2,5,14,6,11)
        box("ice",9,1,4,14,3,10)
        box("led",10,0,5,13,1,9)
    elif k=="star_chart":
        box("steel",1,0,1,15,2,15)
        box("aqua",3,2,3,13,3,13)
        box("ice",5,3,5,11,3.5,11)
        ring("sky",6,8,9,.5)
        box("sea",5,6,5,11,12,11)
        box("ice",6,7,4,9,11,5)
        box("sky",8,8,4,11,12,5)
        box("gold",1,11,4,4,14,7)
        box("ice",12,5,2,14,7,4)
    elif k=="power_gauge":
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
    elif k=="bridge_scope":
        box("steel",0,0,0,16,2,16)
        box("steel",6,2,7,10,6,13)
        box("bone",0,4,3,16,16,7)
        box("night",1,5,2,15,15,3)
        for x,h in enumerate((1,2,3,5,3,2,4,2,5,3,1)):
            face("ice" if x!=6 else "gold",x+2,7,x+2.5,7+h,1.5)
        face("mint",2,6,14,6.5,1.5)
        for x in (1,5,9,13):box("gold" if x==1 else "ice",x,2,1,x+2,2.5,3)
    elif k=="bridge_brake":
        box("bone",1,0,1,15,6,15)
        box("night",3,6,2,13,7,14)
        box("steel",6,7,7,10,14,10)
        box("gold",3,12,5,13,16,10)
        for x in (2,12):box("red",x,6,2,x+2,7,4)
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


def matrix(kind):
    prefix="newworldmatrix:"+kind+("_room_" if kind=="engine" else "_matrix_")
    p=Plan(5,5,5,(2,1,0))
    # The controller looks through the interior for the far wall. Leave that ray clear.
    for y in range(5):
        for z in range(5):
            for x in range(5):
                if not any(n in (0,4) for n in (x,y,z)):continue
                if z==0 and x==2:
                    if y in (1,2):
                        p.put(x,y,z,prefix+"door",facing="south",hinge="right",
                              half="lower" if y==1 else "upper",powered="false",open="false")
                        continue
                    if y==3:
                        p.put(x,y,z,kind+"_room_controller")
                        continue
                    if y==0:
                        p.put(x,y,z,prefix+"display")
                        continue
                glass=((x in (0,4) and z in (1,2,3)) or (z in (0,4) and x in (1,2,3))) and 0<y<4
                if y==4 and 0<x<4 and 0<z<4:glass=True
                p.put(x,y,z,prefix+("glass" if glass else "wall"))
    if kind=="fe":
        for x in range(1,4):
            for y in range(1,3):
                p.put(x,y,3,"fe_storage_cell")
        p.put(1,1,1,"power_gauge")
        p.put(3,1,1,"fe_emergency_capacitor")
        p.put(1,1,2,"fe_io_module")
        p.put(3,1,2,"fe_provider")
        p.put(1,2,1,"power_gauge")
        p.put(3,2,1,"power_gauge")
    elif kind=="warp":
        for x in (1,3):
            for y in (1,2,3):p.put(x,y,3,"warp_capacitor")
        p.put(2,2,3,"warp_lens_unit")
        p.put(2,1,3,"warp_converter")
        p.put(1,1,1,"warp_catalyst_chamber")
        p.put(3,1,1,"warp_efficiency_coil")
        for x in (1,3):p.put(x,2,1,"warp_lens_unit")
    else:
        for z in (1,2,3):
            p.put(1,1,z,"engine_range_coil")
            p.put(1,2,z,"drive_rotor")
        p.put(3,1,1,"engine_efficiency_module")
        p.put(3,1,3,"engine_stabilizer")
        p.put(3,2,1,"drive_rotor")
    return p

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
    for k in ("fe","warp","engine"):result[k]=matrix(k)
    return result

if __name__=="__main__":
    base=Path(__file__).resolve().parents[2]/"structures/nw_deck"
    base.mkdir(parents=True,exist_ok=True)
    for key,p in plans().items():
        (base/("nw_"+key+".schem")).write_bytes(p.schem())
        print(key,p.size,len(p.cells))
