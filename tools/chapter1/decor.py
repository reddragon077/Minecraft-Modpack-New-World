"""Ship interior sets. Native 1.21.1 block models, no render loop or external resource pack."""
import json
from math import sqrt, sin
from pathlib import Path
from deck import Plan
import outfit
from finishes import Surface, grade, pattern

# Keep the drawing codes searchable in either locale. One bulk recipe per fitting.
PARTS = {
    "ayaz_panel":    ("Zırh paneli","Armor panel",["ISI","SWS","ISI"],12),
    "ayaz_wedge":    ("Eğimli destek","Sloping brace",["  A"," AA","AAA"],12),
    "ayaz_steps":    ("Işıklı basamak","Lit stairs",["  A"," AL","AAA"],6),
    "ayaz_strip":    ("Şerit LED","Strip light",["AAA","LLL"],12),
    "ayaz_elbow":    ("Köşe karosu","Corner tile",[" T "," TT","AAA"],8),
    "ayaz_lamp":     ("Çift tavan lambası","Twin ceiling light",["AAA","LAL","GGG"],6),
    "koz_hull":      ("Gövde kirişi","Ribbed hull",["ICI","SBS","ICI"],12),
    "koz_grate":     ("Izgara platform","Grated catwalk",["KKK","I I"],6),
    "koz_steps":     ("Servis merdiveni","Service stairs",["  K"," KK","KLK"],6),
    "koz_rail":      ("Bakır korkuluk","Copper railing",["CCC","K K","KIK"],8),
    "koz_guide":     ("Kılavuz karosu","Guide tile",[" C "," L ","KKK"],8),
    "koz_brace":     ("Işıklı çapraz kiriş","Lit diagonal truss",["  K"," LK","CKK"],6),
    "yorunge_panel": ("Titanyum panel","Titanium panel",["ISI","BMB","ISI"],12),
    "yorunge_glass": ("Füme bölme","Smoked partition",["YYY","GBG","YYY"],8),
    "yorunge_trim":  ("Çift şerit LED","Twin light strip",["YLY","MMM","YLY"],8),
    "yorunge_bend":  ("Kemer dirseği","Arch elbow",[" RR"," R "," Y "],4),
    "yorunge_cove":  ("Gizli tavan ışığı","Cove lighting",["YYY","GLG"," Y "],6),
    "yorunge_arrow": ("Yön karosu","Chevron tile",[" G ","GLG","YYY"],8),
}
MATERIALS = dict(I="iron_ingot",C="copper_ingot",S="stone",W="bone_meal",B="black_dye",
                 G="glass_pane",M="amethyst_shard",A=":decor_ayaz_panel",K=":decor_koz_hull",
                 Y=":decor_yorunge_panel",R=":decor_yorunge_trim",T=":decor_ayaz_strip",L=":strip_light")
SETS = (("Ayaz","Frost"),("Köz","Cinder"),("Yörünge","Orbit"))
NAMES = {"decor_"+key:tuple(f"{SETS[i//6][lang]} {chr(65+i//6)}{i%6+1} · {row[lang]}" for lang in range(2))
         for i,(key,row) in enumerate(PARTS.items())}
DIR = ("north","east","south","west")
SIDES = DIR+("up","down")
INVERT = {"ayaz_wedge","ayaz_steps","koz_grate","koz_steps","koz_brace","yorunge_bend"}
TINT = {"yorunge_glass","yorunge_arrow"}
METAL = dict(pearl=(225,222,216),chalk=(183,190,194),steel=(91,96,108),iron=(94,83,77),
             forge=(66,60,58),copper=(185,96,48),titanium=(158,161,178),navy=(51,54,83),
             inset=(24,26,39),night=(34,35,58))
LIGHT = dict(ice=(49,238,244),amber=(255,161,44),uv=(152,116,255),milk=(255,235,207))
LIGHT.update(outfit.LED)
NAMES.update(outfit.NAMES)
MATERIALS.update(outfit.MATERIALS)
PREFIX = "newworldcore:block/decor/"

def finish(name):
    """64 texels across a full panel, with small brushed highlights and recessed fasteners."""
    if name in LIGHT:
        return Surface(32,lambda x,y:grade(LIGHT[name],48*sin(y/31*3.14)**2-22))
    if name=="smoke":
        return Surface(64,lambda x,y:(*grade((39,51,81),13*((x+y)%56<6)+7*sin(.1*x+.04*y)),124))
    if name=="chevrons":
        return Surface(64,lambda x,y:(255,247,223,255) if abs(x-31.5)<14 and
                       int(y-abs(x-31.5)*.68) in (*range(16,22),*range(30,36)) else (0,0,0,0))
    special=outfit.texture(name)
    if special is not None:return special
    base=name.split("_")[0]
    c=METAL[base]
    def pixel(x,y):
        dx,dy=min(x,63-x),min(y,63-y)
        d=min(dx,dy)
        grain=3*pattern(x,y)+2*pattern(x//4,y//4)+1.5*pattern(y,7)+4*sin(.09*x-.055*y)
        edge=1 if x==d or y==d else -1
        bright=0
        if name.endswith("_face"):
            if d==0:bright=-44
            if d==1:bright=19*edge
            if base=="navy":
                line=min(d-7,dx+dy-21)
                if min(dx,dy)>=4 and max(dx,dy)<=7:bright=34 if d==4 else -26
            else:
                line=d-7
                if max(dx,dy) in (4,5) and d>=3:bright=-58
            if line in (0,1):bright=-30 if base=="navy" else -60
            if line==2:bright=-14*edge
            if line>2:bright=-6
            if 10<=dx<=12 and 10<=dy<=12:bright=-27
        elif name.endswith("_bolt"):
            if d<3:bright=22*edge
            if d==3:bright=-14
            if min(dx,dy)>13:
                bright=-46 if d<18 or abs(x-y)<4 else 13
        elif name=="forge_hazard":
            if 34<=y<=49:
                return grade(METAL["copper"] if (x+y)%32<16 else c,grain+14)
        elif name=="pearl_triangle":
            if y<x:return (0,0,0,0)
            if min(y-x,63-y,x) in (5,6,7):bright=-55
            if y-x<=2:bright=-21
        else:
            if d<2:bright=14*edge
            if d==2:bright=-6
        return grade(c,bright+grain)
    return Surface(64,pixel)

class Model:
    def __init__(self,particle):
        self.particle=particle
        self.used={particle}
        self.parts=[]

    def box(self,mat,x,y,z,X,Y,Z,*,only=SIDES,turn=None,faces=None,cull=False):
        assert -16<=x<X<=32 and -16<=y<Y<=32 and -16<=z<Z<=32
        elem={"from":[x,y,z],"to":[X,Y,Z],"faces":{}}
        if turn:
            axis,angle,*pivot=turn
            elem["rotation"]=dict(axis=axis,angle=angle,origin=pivot)
        if mat in LIGHT or mat in ("chevrons","diag","keys","alarm_on") or mat.startswith(("orbit","gem","direction")):
            elem.update(shade=False,neoforge_data=dict(block_light=15,sky_light=15,ambient_occlusion=False))
        for direction in only:
            tex=(faces or {}).get(direction,mat)
            self.used.add(tex)
            side=dict(texture="#"+tex,uv=[0,0,16,16])
            if mat in LIGHT and direction in DIR and Y-y>max(X-x,Z-z):
                side["rotation"]=90
            if cull:side["cullface"]=direction
            if tex=="pearl_triangle" and direction=="west":side["uv"]=[16,0,0,16]
            elem["faces"][direction]=side
        self.parts.append(elem)

    def build(self,translucent):
        return {"parent":"minecraft:block/block","render_type":"minecraft:"+("translucent" if translucent else "cutout"),
                "textures":{"particle":PREFIX+self.particle,**{k:PREFIX+k for k in sorted(self.used)}},
                "elements":self.parts}

def geometry(key):
    m=Model({"ayaz":"pearl","koz":"iron","yorunge":"navy"}[key.split("_")[0]])
    b=m.box
    if key in ("ayaz_panel","yorunge_panel"):
        b(m.particle+"_face",0,0,0,16,16,16,cull=True)
    elif key=="ayaz_wedge":
        b("pearl_triangle",5,0,0,11,16,16,only=("west","east"))
        b("chalk",5,0,0,11,16,16,only=("south","down"))
        for x,X,tex in ((5,5.4,"chalk"),(5.4,10.6,"pearl"),(10.6,11,"chalk")):
            b(tex,x,8-8*sqrt(2),8,X,8+8*sqrt(2),8.1,turn=("x",45,8,8,8),only=("north",))
    elif key in ("ayaz_steps","koz_steps"):
        white=key=="ayaz_steps"
        step=8 if white else 4
        for z in range(0,16,step):
            h=z+step
            if z:b("forge",0,0,z,16,z,z+.08,only=("down","west","east"))
            b("steel" if white else "forge_hazard",0,0,z+.08,16,h,z+step,
              faces=dict(up="steel_face" if white else "iron_face",north="steel" if white else "forge"))
            x=.5 if white else 3.5
            # Flush lights sit on the riser, in front of its inset face.
            b("inset",x,h-2.95,z+.04,16-x,h-.45,z+.08,only=("north",))
            b("ice" if white else "amber",x+.35,h-2.45,z,15.65-x,h-.95,z+.04,only=("north",))
    elif key.startswith("ayaz_strip"):
        if key.endswith("_vertical"):
            b("steel",6,0,14.4,10,16,16)
            b("inset",6.65,0,14.2,9.35,16,14.4)
            b("ice",7.1,0,14,8.9,16,14.2)
        elif key.endswith("_wall"):
            b("steel",0,6,14.4,16,10,16)
            b("inset",0,6.65,14.2,16,9.35,14.4)
            b("ice",0,7.1,14,16,8.9,14.2)
        else:
            b("steel",0,0,6,16,1.6,10)
            b("inset",0,1.6,6.65,16,1.8,9.35)
            b("ice",0,1.8,7.1,16,2,8.9)
    elif key in ("ayaz_elbow","koz_guide"):
        b("steel" if key=="ayaz_elbow" else "forge",0,0,0,16,1.9,16,
          faces=dict(up="steel_face" if key=="ayaz_elbow" else "iron_face"))
        if key=="ayaz_elbow":
            for mat,w,y in (("inset",1.35,1.95),("ice",.9,2)):
                b(mat,8-w,1.9,0,8+w,y,8+w,only=("up",))
                b(mat,8+w,1.9,8-w,16,y,8+w,only=("up",))
        else:
            for z in (1,9):b("amber",7,1.9,z,9,2,z+6,only=("up",))
    elif key=="ayaz_lamp":
        b("pearl",0,13,0,16,16,16)
        b("chalk",.5,12.5,.5,15.5,13,15.5)
        b("steel",1.25,12.2,1,14.75,12.5,15)
        for x in (1.8,8.4):
            b("milk",x,12,1.55,x+5.8,12.2,14.45)
    elif key=="koz_hull":
        # Recess the webs between ribs. The outer ribs alone own the hazard faces.
        for x in (0,6.5,13):
            sides={"west":"forge_hazard"} if x==0 else {"east":"forge_hazard"} if x==13 else {}
            b("iron",x,0,.04,x+3,16,16,faces=sides)
            for y in (.6,13.15):b("iron_bolt",x+.4,y,.0,x+2.6,y+2.2,.05,only=("north",))
        for x in (3,9.5):
            b("forge",x,0,1.4,x+3.5,15.75,16,only=("north","south","up","down"))
            b("copper",x,6,.35,x+3.5,10,1.4,faces=dict(north="copper_bolt"))
    elif key=="koz_grate":
        for x in (0,14):b("iron",x,0,0,x+2,8,16,faces=dict(north="iron_bolt"))
        for z in (0,14):b("iron",2,0,z,14,8,z+2)
        for i in range(4,14,2):
            b("forge",i-.36,.1,2,i+.36,7.9,14)
            b("iron",2,.2,i-.36,14,7.8,i+.36)
    elif key=="koz_rail":
        for x in (0,13):
            b("iron",x,0,6,x+3,2.5,10)
            b("forge",x+.44,2.5,6.65,x+2.56,14,9.35)
            b("copper_bolt",x,14,6,x+3,16,10)
        b("copper",3,14.2,6.7,13,15.8,9.3)
        b("iron",2.56,7,7,13.44,8.6,9)
    elif key=="koz_brace":
        b("iron",5,0,3,11,3,16)
        b("iron",5,3,13,11,13,16)
        b("iron",5,13,10,11,16,16)
        b("copper_bolt",5,0,0,11,3,3)
        b("forge",5.4,8-8.8,6.1,10.6,8+8.8,9.9,turn=("x",45,8,8,8))
        b("inset",7,1,5.95,9,15,6.1,turn=("x",45,8,8,8))
        b("amber",7.5,1.4,5.8,8.5,14.6,5.95,turn=("x",45,8,8,8))
        b("iron",7,1,9.4,9,10,10.6,turn=("x",-45,8,5.5,10))
    elif key=="yorunge_glass":
        for x in (0,15):b("titanium",x,0,6,x+1,16,10)
        for y in (0,15):b("titanium",1,y,6,15,y+1,10)
        b("smoke",1,1,7,15,15,9,only=("north","south"))
    elif key in ("yorunge_trim","yorunge_trim_foot","yorunge_trim_vertical","yorunge_bend"):
        if key=="yorunge_trim_foot":
            b("navy_face",0,0,5,16,5,11)
        # A mitered turn links the centred vertical rail to the centred horizontal one.
        for i,j,tex in ((5,5.45,"titanium"),(5.45,6.25,"navy"),(6.25,7.25,"uv"),
                        (7.25,8.75,"night"),(8.75,9.75,"uv"),(9.75,10.55,"navy"),(10.55,11,"titanium")):
            if key in ("yorunge_trim","yorunge_trim_foot"):
                b(tex,0,i,5,16,j,11)
            elif key=="yorunge_trim_vertical":
                b(tex,i,0,5,j,16,11)
            else:
                # The 22.5 degree miter keeps the strips continuous across the joint.
                t=(sqrt(2)-1)
                hi=2+(j-8)*t
                b(tex,16-j,0,5,16-i,hi,11)
                b(tex,16-hi,i,5,16,j,11)
                length=3*sqrt(2)+(j-8)*t
                b(tex,11-length,i-3,4.98,11+length,j-3,11.02,turn=("z",45,11,5,8))
    elif key=="yorunge_cove":
        b("navy",0,13,0,16,16,16)
        b("night",0,12.45,.75,16,13,15.25)
        b("titanium",0,10.45,3,16,12.45,13)
        b("milk",0,8.9,3.25,16,10.45,12.75)
        b("night",0,8,4,16,8.9,12)
    elif key=="yorunge_arrow":
        for x in (0,1,14,15):
            b("titanium" if x in (0,15) else "night",x,0,0,x+1,2,16)
        for z in (0,1,14,15):
            b("titanium" if z in (0,15) else "night",2,0,z,14,2,z+1)
        b("smoke",2,.5,2,14,1.85,14,only=("up","down"))
        b("chevrons",2,1.85,2,14,1.98,14,only=("up",))
    else:
        raise ValueError(key)
    return m

def variants(key):
    path="newworldcore:block/decor_"+key
    if key in ("ayaz_panel","yorunge_panel"):return {"":dict(model=path)}
    states={}
    for i,d in enumerate(DIR):
        f="facing="+d
        yaw=90*i
        if key in INVERT:
            # Arch has symmetric front and rear. Other models also need a half-turn around Y.
            states[f+",half=bottom"]=dict(model=path,y=yaw)
            states[f+",half=top"]=dict(model=path,x=180,y=yaw if key=="yorunge_bend" else (yaw+180)%360)
        elif key=="ayaz_strip":
            for v in ("false","true"):
                start=f+",vertical="+v+",face="
                states[start+"floor"]=dict(model=path,y=yaw)
                states[start+"ceiling"]=dict(model=path,y=yaw,x=180)
                states[start+"wall"]=dict(model=path+("_vertical" if v=="true" else "_wall"),y=yaw)
        elif key=="yorunge_trim":
            for foot in ("false","true"):
                horizontal=path+("_foot" if foot=="true" else "")
                states[f+",vertical=false,foot="+foot]=dict(model=horizontal,y=yaw)
                states[f+",vertical=true,foot="+foot]=dict(model=path+"_vertical",y=yaw)
        else:
            states[f]=dict(model=path,y=yaw)
    return states

def build_decor(save,art,data):
    materials=outfit.save_models(save,art,Model)
    for k,(_,_,rows,count,*_) in {**PARTS,**outfit.PARTS}.items():
        name="decor_"+k
        if k in PARTS:
            states=variants(k)
            for model in sorted({v["model"] for v in states.values()}):
                key=model.split("decor_")[1]
                obj=geometry(key)
                materials.update(obj.used)
                save(art/"models/block"/("decor_"+key+".json"),obj.build(k in TINT))
            save(art/"blockstates"/(name+".json"),dict(variants=states))
            save(art/"models/item"/(name+".json"),dict(parent="newworldcore:block/"+name))
        conditions=[dict(condition="minecraft:survives_explosion")]
        if k in outfit.DOUBLE:
            conditions.append(dict(condition="minecraft:block_state_property",block="newworldcore:"+name,properties=dict(half="lower")))
        save(data/"loot_table/blocks"/(name+".json"),dict(type="minecraft:block",pools=[
            dict(rolls=1,conditions=conditions,
                 entries=[dict(type="minecraft:item",name="newworldcore:"+name)])]))
        ingredients={a:dict(item=("newworldcore"+v if v.startswith(":") else "minecraft:"+v))
                     for a,v in MATERIALS.items() if a in "".join(rows)}
        save(data/"recipe/chapter1/newworldcore"/(name+".json"),dict(type="minecraft:crafting_shaped",
             category="building",pattern=rows,key=ingredients,result=dict(id="newworldcore:"+name,count=count)))
    for mat in sorted(materials):
        save(art/"textures/block/decor"/(mat+".png"),finish(mat).png())

def gallery():
    """Three walk-in cutaways. Looking south, x decreases from left to right."""
    g=Plan(29,7,7,(14,1,-3))
    for i in range(3):
        start=20-10*i
        keys=list(NAMES)[6*i:6*i+6]
        def put(x,y,z,part,d="north",**props):
            key=keys[part-1]
            if key not in ("decor_ayaz_panel","decor_yorunge_panel"):props["facing"]=d
            if key[6:] in INVERT:props.setdefault("half","bottom")
            if part==4 and i==0:props.setdefault("face","floor")
            if (i,part) in ((0,4),(2,3)):props.setdefault("vertical","false")
            if (i,part)==(2,3):props.setdefault("foot","true" if y==1 and z==0 else "false")
            g.put(start+x,y,z,key,**props)
        for x in range(9):
            for z in range(7):
                if i==1 and x in (1,3,4,5,7):put(x,0,z,2,half="top")
                else:put(x,0,z,1)
                if z>=3:put(x,6,z,1)
            for y in range(1,6):
                if i==2 and 2<=y<=4 and 1<=x<=7:put(x,y,6,2)
                elif i==1 and y in (2,3,4) and 2<=x<=6:g.put(start+x,y,6,"minecraft:black_stained_glass")
                else:put(x,y,6,1)
        for x in (0,8):
            for y in range(1,6):
                for z in (3,4,5):put(x,y,z,1)
        if i==0:
            for x in (1,7):
                for y in range(1,6):put(x,y,2,4,face="wall",vertical="true")
                for z in (3,4,5):put(x,5,z,2,"west" if x==7 else "east",half="top")
                put(x,1,0,5,"east" if x==1 else "south")
                put(x,1,1,4,"west")
            for x in range(2,7):
                put(x,1,0,4)
                put(x,1,4,3)
                put(x,1,5,1)
                put(x,2,5,3)
                if x in (2,4,6):put(x,5,4,6)
            for x in (0,8):
                put(x,1,1,2)
                put(x,1,2,1)
                put(x,2,2,2)
        elif i==1:
            for x in (1,7):
                for z in (3,4,5):put(x,5,z,6,"west" if x==7 else "east",half="top")
                for z in range(3):put(x,1,z,4,"east")
                for z in range(4):put(x+(1 if x==1 else -1),1,z,5)
            for x in (3,4,5):
                put(x,1,4,3)
                put(x,1,5,1)
                put(x,2,5,3)
            for x in (0,8):put(x,1,0,6)
        else:
            for x in (1,7):
                for y in range(1,5):put(x,y,3,3,vertical="true")
                put(x,5,3,4,"north" if x==1 else "south")
                for z in (4,5):put(x,5,z,5,"west")
            for x in range(2,7):
                put(x,5,3,3)
                put(x,5,5,5)
            for x in (0,1,2,6,7,8):put(x,1,0,3)
            for z in (0,1,2,3):put(4,1,z,6,"south")
    return g

def verify(jar,tag):
    def check(path,value):
        raw=jar.read(path.as_posix())
        assert (raw==value if isinstance(value,bytes) else json.loads(raw)==value),path
    art=Path("assets/newworldcore")
    build_decor(check,art,Path("data/newworldcore"))
    g=gallery()
    assert g.size==(29,7,7) and g.anchor==(14,1,-3)
    root=Path(__file__).resolve().parents[2]
    assert (root/"structures/nw_kit/nw_dekor.schem").read_bytes()==g.schem()
    assert sum(len(variants(k)) for k in PARTS)==122
    assert {k for k,_ in g.cells.values() if k.startswith("newworldcore:")}=={"newworldcore:decor_"+k for k in PARTS}
    for k,props in g.cells.values():
        if not k.startswith("newworldcore:"):continue
        assert props in [dict(pair.split("=") for pair in s.split(",") if pair)
                         for s in variants(k.split("decor_")[1])]
    # No co-planar panels competing for the same pixels on axis-aligned parts.
    for key in ("koz_hull","ayaz_panel","yorunge_panel"):
        seen={}
        for obj in geometry(key).parts:
            for side in obj["faces"]:
                axis=(("west","east"),("down","up"),("north","south"))
                d=next(i for i,sides in enumerate(axis) if side in sides)
                coord=obj["from" if side in ("west","down","north") else "to"][d]
                surface=seen.setdefault((side,coord),[])
                for prior in surface:
                    assert any(obj["from"][a]>=prior["to"][a] or prior["from"][a]>=obj["to"][a]
                               for a in range(3) if a!=d),(key,side,coord)
                surface.append(obj)
    for i,loc in enumerate(("tr_tr","en_us")):
        lang=json.loads(jar.read(art.as_posix()+"/lang/"+loc+".json"))
        for key,title in NAMES.items():
            assert "newworldcore:"+key in tag and lang["block.newworldcore."+key]==title[i]
    outfit.verify(jar,root)
    print("Verified 54 ship fittings, recipes, pickaxe loot, models, localized labels and gallery states")
