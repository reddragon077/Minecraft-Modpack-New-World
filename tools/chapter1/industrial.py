"""Workshop equipment. Local units are 1/16 block, front is north (-Z).
Accessories share sheet metal, gaskets, switchgear and optical finishes.
"""
import json
from finishes import LIGHTS, TERMINALS, textures

PREFIX="newworldcore:block/industrial/"
SIDES=("north","east","south","west","up","down")
LIT=set(LIGHTS)|{"analysis","sky","projection","back","optical","ceramic","pipe"}

def terminal(name):
    return {"parent":"minecraft:block/cube_column","textures":{"end":PREFIX+"carbon","side":PREFIX+name}}

class Tool:
    def __init__(self):
        self.parts=[]
        self.used={"carbon"}

    def box(self,mat,x,y,z,X,Y,Z,*,front=None,top=None,side=None,bottom=None,turn=None,only=None):
        assert 0<=x<X<=16 and -16<=y<Y<=32 and 0<=z<Z<=16,(mat,x,y,z,X,Y,Z)
        faces={}
        overrides={"north":front,"up":top,"down":bottom,"east":side,"west":side}
        for f in only or SIDES:
            name=overrides.get(f) or mat
            self.used.add(name)
            faces[f]={"uv":[0,0,16,16],"texture":"#"+name}
        part={"from":[x,y,z],"to":[X,Y,Z],"faces":faces}
        if turn:
            axis,angle,*origin=turn
            assert angle in (-45,-22.5,22.5,45) and axis in "xyz"
            part["rotation"]={"axis":axis,"angle":angle,"origin":origin or [(x+X)/2,(y+Y)/2,(z+Z)/2]}
        if mat in LIT:
            part.update(shade=False,light_emission=12)
        self.parts.append(part)

    def cap(self,mat,x,y,z,X,Y,**kw):
        self.box(mat,x,y,z,X,Y,z+.14,only=("north",),**kw)

    def rail(self,y):
        b=self.box
        b("carbon",.25,y,1,15.75,y+1.8,15.75)
        b("seal",3,y+.31,.77,13,y+1.5,1.04)
        b("aqua",5.45,y+.68,.64,10.55,y+1.08,.8)
        for x in (.25,13.08):
            b("porcelain",x,y+.08,.45,x+2.65,y+1.72,4.8,front="head")

    def hinge(self,x,y,z,r):
        b=self.box
        b("alloy",x-r,y-r,z,x+r,y+r,z+2.8,front="knuckle")
        d=r*.84
        b("carbon",x-d,y-d,z-.06,x+d,y+d,z+2.86,front="knuckle",turn=("z",45))

    def screen(self,chart):
        b=self.box
        turn=("x",22.5,8,9.5,6.5)
        b("carbon",1.1,4.65,5,14.9,14.4,8,turn=turn)
        b("porcelain",1.26,4.8,4.68,14.74,14.25,5.25,turn=turn)
        b("seal",1.96,5.4,4.42,14.04,13.65,4.77,turn=turn)
        self.cap(chart,2.32,5.78,4.35,13.68,13.26,turn=turn)
        for x in (1.42,13.72):
            b("latch",x,13.17,4.26,x+.82,14.05,4.71,turn=turn)

    def finish(self):
        return {"parent":"minecraft:block/block","render_type":"minecraft:cutout",
                "textures":{"particle":PREFIX+"carbon",**{k:PREFIX+k for k in sorted(self.used)}},
                "elements":self.parts}

def housing(t):
    b=t.box
    # A plain repeating skin for the sides and rear of multi-block workbenches.
    b("seal",0,0,0,16,16,16,top="alloy",only=("up","down"))
    for d in (0,1):
        for i in (0,1):
            a,beg=(0,.16) if i==0 else (15.84,16)
            def skin(m,x,y,X,Y):
                if d:t.box(m,a,y,x,beg,Y,X,only=("west" if not i else "east",))
                else:t.box(m,x,y,a,X,Y,beg,only=("north" if not i else "south",))
            skin("service",0,0,16,16)

def bench(t,key):
    b=t.box
    b("carbon",.1,0,12,15.9,16,15.95,side="vent")
    if key=="lab_display":
        b("seal",1,1,7,15,14,13,side="vent")
        b("alloy",.5,.1,.35,15.5,2.15,14)
        b("carbon",1.2,1.93,1,14.8,2.72,9,front="head")
        b("seal",2.7,2.65,1.55,13.3,3,6.3,top="keys")
        for x in (1.25,13.6):b("porcelain",x,2.6,1,x+1.15,3.4,8)
        for x,c in ((3,"aqua"),(6.5,"alloy"),(10,"latch")):
            b("seal",x,3.12,2.7,x+2.6,4.75,6.3)
            b(c,x+.38,3.46,2.4,x+2.22,4.43,2.85)
        t.screen("analysis")
        return
    t.rail(0)
    t.rail(14.2)
    for x in (.22,14.08):
        b("carbon",x,1.8,2.5,x+1.7,14.2,13,side="vent")
        b("porcelain",x,2.15,1.45,x+1.7,13.85,3)
        b("latch",x+.36,11.15,1.12,x+1.34,12.95,1.5)
    t.cap("back" if key!="lab_drawer" else "vent",1.9,1.82,11.97,14.1,14.18)
    if key=="sample_scanner":
        for y in (1.82,12.2):
            b("alloy",2.2,y,3,13.8,y+1.9,11.8)
            b("seal",3,y+.24,2.9,13,y+1.66,3.12)
            b("aqua",4.65,y+.68,2.7,11.35,y+1.22,3.03)
        for y in (3.72,11.54):
            b("carbon",4,y,4.06,12,y+.64,10.86)
            b("aqua",5,y+.08,3.93,11,y+.54,4.3)
        for x in (2.15,13.48):
            b("aqua",x,3.76,2.78,x+.37,12.18,3.15)
        b("ore",5.64,5.65,4.76,10.36,10.37,9.48,turn=("y",22.5))
        # A laser sheet made of four slim rails leaves the specimen visible from above.
        for z in (3.03,10.46):b("aqua",2.56,7.68,z,13.44,7.88,z+.2)
        for x in (2.61,13.19):b("aqua",x,7.68,3.26,x+.2,7.88,10.39)
        t.cap("optical",1.94,1.91,1.9,14.06,14.12)
    elif key=="lab_drawer":
        b("seal",1.95,7.3,2.46,14.05,14.19,12.13)
        for y in (7.5,10.82):
            b("alloy",2.02,y,1.85,13.98,y+3,3.35)
            b("porcelain",2.24,y+.21,1.55,13.76,y+2.77,1.91)
            b("titanium",5.3,y+.63,1.02,10.7,y+1.25,1.57)
            b("aqua",3,y+1.66,1.46,4.08,y+2.11,1.65)
        b("carbon",2.23,1.88,.64,13.77,3.2,12)
        b("titanium",3.04,3.2,.96,12.96,3.68,10.89)
        b("seal",3.53,3.68,1.44,12.47,3.74,9)
        for x in (2.43,12.69):b("latch",x,2.08,.4,x+.88,3.12,.8)
        b("aqua",5.71,2.41,.52,10.29,2.78,.82)
    else:
        b("seal",2.1,1.86,2.57,13.9,3.32,11.6,front="stripes")
        for x in (3,10):
            b("alloy",x,3.32,4.3,x+3,4.32,10)
            b("latch",x+.21,4.32,5,x+2.79,5.23,9.25)
        b("alloy",2.15,4,7.5,4.74,12.97,11.3)
        b("porcelain",3.04,5.33,5,5.31,12.57,8.5,turn=("z",-22.5))
        b("porcelain",5.65,9.21,4.7,12.44,11.36,7.88,turn=("z",-22.5))
        b("carbon",9.79,6.78,4.98,12.44,9,8.25)
        t.hinge(3.16,5.71,4.48,1.36)
        t.hinge(5.47,11.62,4.03,1.56)
        t.hinge(11.27,9.17,4.17,1.17)
        for x,ang in ((9.17,22.5),(11.56,-22.5)):
            b("titanium",x,5.37,5,x+.83,7.58,7,turn=("z",ang))
        b("violet",10.19,6.54,4.89,11.9,6.96,8)

def kitchen(t,key):
    b=t.box
    b("seal",.6,0,.9,15.4,1.58,15.6)
    b("carbon",.07,1.27,1.44,15.93,12.28,15.98,side="head")
    b("alloy",.03,11.95,.42,15.97,12.62,15.98)
    for x in (.12,14.53):b("porcelain",x,1.46,.48,x+1.35,11.83,2.34)
    b("seal",1.6,1.5,.77,14.4,11.86,1.88)
    b("vent",2.14,1.74,.73,13.86,3.11,.87,only=("north",))
    b("carbon",.22,12.62,13.48,15.78,15.61,15.86,front="head")
    for x in (0.65,14.63):
        b("titanium",x,1.14,.23,x+.72,1.63,1.53)
        b("heat" if key=="galley_hob" else "aqua",x,10.66,.31,x+.72,11.59,.58)
    if key=="galley_hob":
        b("carbon",2,3.32,.54,14,11.53,1.05)
        b("seal",2.57,3.88,.37,13.43,8.59,.6)
        b("heat",3.39,4.25,.31,12.61,4.49,.44)
        b("titanium",3.35,8,.06,12.65,8.68,.48)
        b("seal",5.78,9.24,.38,10.22,11.18,.62)
        b("heat",6.72,10.02,.24,9.28,10.44,.41)
        b("seal",.64,12.62,.94,15.36,12.8,12.97)
        for x in (1.49,8.38):
            b("carbon",x,12.8,3.43,x+6.14,12.91,9.57,top="ceramic")
            b("alloy",x+1.56,9.4,.13,x+3.22,11.06,.65,front="knuckle")
        b("heat",2.47,13.61,13.31,13.53,13.91,13.56)
    else:
        for x in (1.83,8.12):
            b("porcelain",x,3.54,.61,x+6.06,11.45,1.22,front="head")
            b("alloy",x+1.23,9.24,.24,x+4.83,9.86,.8)
        b("seal",1.68,12.62,2.05,14.32,12.73,11.6)
        b("pipe",2.12,12.73,2.52,13.88,12.76,11.1,only=("up",))
        for x in (1.37,14.15):b("titanium",x,12.63,1.82,x+.48,13.21,11.81)
        for z in (1.65,11.47):b("titanium",1.8,12.63,z,14.2,13.19,z+.45)
        b("titanium",7.42,12.66,12,8.58,15.93,13.45)
        b("titanium",7.43,15.14,7.4,8.57,15.97,12.68)
        b("carbon",7.51,14.42,7.44,8.49,15.22,8.45)
        b("aqua",7.53,14.26,7.5,8.47,14.49,8.38)
        for x in (4,11):b("alloy",x,12.66,12,x+.86,13.73,13.1,front="knuckle")
def clinic(t,key):
    b=t.box
    if key=="med_arm":
        b("carbon",.68,13.45,4.2,15.32,16,11.82)
        b("porcelain",1.66,13.72,3.93,14.34,15.74,4.55,front="head")
        b("stripes",2,13.98,3.77,5,15.48,4)
        for x in (9,10.64,12.28):b("aqua",x,14.52,3.74,x+.79,15.22,4.06)
        b("porcelain",3.6,8.31,6,6.07,13.73,10,turn=("z",-22.5))
        b("titanium",4,6.7,6.04,11.26,8.78,9.96,turn=("z",-22.5))
        t.hinge(5.65,12.24,5.41,1.52)
        t.hinge(3.93,9.07,5.14,1.62)
        t.hinge(10.18,6.69,5.28,1.37)
        b("porcelain",7.11,3.79,4.98,13.24,6,10.94,front="head")
        b("seal",7.52,2.86,5.34,12.83,3.9,10.56)
        for x in (7.62,11.56):
            b("crimson",x,4.53,4.77,x+1.22,4.95,5.02)
            b("crimson",x+.4,4.13,4.75,x+.82,5.35,5.04)
        b("aqua",8,2.61,5.81,12.35,2.88,10.09)
        b("white",8.78,2.49,6.59,11.57,2.67,9.31)
        return
    b("carbon",1.76,0,1,14.24,1.59,15.28,top="vent")
    b("titanium",5.42,1.59,5.35,10.58,5.8,12)
    for x in (2.76,11.54):
        b("alloy",x,1.29,4,x+1.7,5.94,5.7,turn=("x",22.5))
        b("carbon",x-.19,1.43,2.07,x+1.89,3.57,4.23,front="knuckle")
    b("carbon",1.54,5.65,.68,14.46,7.55,15.43)
    b("upholstery",3.4,7.55,1.15,12.6,8.4,11.2)
    b("upholstery",3.4,7.96,11.02,12.6,14.78,13.18,turn=("x",22.5))
    b("porcelain",4.66,13.89,12.59,11.34,15.98,14.92)
    b("upholstery",5.1,13.99,12.42,10.9,15.82,12.98)
    for x in (1.14,12.89):
        b("porcelain",x,6.05,.47,x+1.97,8.25,15.21,front="head")
        b("alloy",x+.38,8,4,x+1.59,10,11)
        b("upholstery",x+.11,9.94,3.27,x+1.86,10.63,12.13)
        b("latch",x+.11,9.18,2.94,x+1.86,10.46,4.15)
    for x in (6.12,7.55,8.98):b("aqua",x,6.32,.54,x+.9,7,.85)

def life(t,key,stage):
    b=t.box
    if key=="grow_bed":
        b("carbon",.15,0,.15,15.85,5.28,15.85,side="vent")
        b("porcelain",.05,1.37,.06,15.95,4.35,15.94,front="head")
        b("seal",2.5,1.73,.025,13.5,4.06,.14)
        for x in range(4):
            b("leaf" if x<=stage else "carbon",4.2+x*2.03,2.61,0,5.55+x*2.03,3.33,.12,only=("north",))
        b("titanium",.31,5.28,.31,15.69,6.76,15.69,top="pot")
        for x in (.08,15.1):b("alloy",x,4.66,.11,x+.82,7.32,15.89)
        for z in (.07,15.17):b("carbon",.94,5.1,z,15.06,7.29,z+.76)
        # Cantilever uprights meet the lamp in the empty growth space.
        for x in (.38,14.68):
            b("carbon",x,6.79,14.65,x+.94,24.05,15.59)
            b("alloy",x-.1,7.12,14.55,x+1.04,9.67,15.7)
            b("titanium",x+.21,9.64,14.51,x+.73,24.07,14.86)
        if stage:
            for x in (4.46,11.54):
                for z in (4.46,11.54):
                    for axis in ("north","east"):
                        # Two crossed, double sided quads for each plant.
                        w=1.7+.55*stage
                        a,d=(w,.012) if axis=="north" else (.012,w)
                        b("wheat"+str(stage),x-a,6.77,z-d,x+a,8.28+stage*2.47,z+d,
                          only=("north","south") if axis=="north" else ("east","west"),turn=("y",45))
        return
    if key=="rinse_column":
        b("carbon",.31,0,6.36,15.69,16,15.86,side="vent")
        for x in (.54,12.86):
            b("porcelain",x,.16,2.47,x+2.6,15.84,10.9,front="head")
            b("carbon",x+.53,1.6,2.22,x+2.07,14.4,2.52)
            b("blue",x+.98,2.24,2.08,x+1.62,13.76,2.37)
        for x in (3.94,9.2):
            b("pipe",x,1.87,3.36,x+2.86,14.13,6.53)
            for y in (.04,13.91):
                b("alloy",x-.35,y,3,x+3.21,y+2.05,6.86,front="knuckle")
            for y in (3,12):b("titanium",x-.17,y,3.12,x+3.03,y+.49,6.7)
        b("carbon",2.89,6,2.41,13.11,10,6.74)
        b("mask",5.86,5.88,1.97,10.14,10.12,2.56)
        for x in (3.55,10.64):
            b("stripes",x,6.65,2.25,x+1.81,7.62,2.46)
            b("aqua",x,8.73,2.25,x+1.81,9.04,2.46)
        return
    b("carbon",.1,13.52,.1,15.9,15.91,15.9,side="vent")
    b("porcelain",.22,12.09,.45,15.78,13.62,15.55,front="head")
    b("seal",.89,11.71,1.39,15.11,12.1,14.61)
    if key=="grow_lamp":
        b("seal",3,12.32,.31,13,13.34,.61)
        for x in (4,7,10):b("leaf",x,12.62,.20,x+2,13.01,.38)
        for x in (.38,14.68):
            b("carbon",x,-8,14.65,x+.94,13,15.59)
            b("titanium",x+.21,-8,14.51,x+.73,11.93,14.86)
            b("latch",x-.1,-8.7,14.38,x+1.04,-7.53,15.74)
            b("alloy",x,6.73,12.67,x+.94,13.03,13.48,turn=("x",-45))
        for x in (1.87,5.32,8.77,12.22):b("white",x,11.35,1.92,x+1.91,11.78,14.08)
        b("leaf",4.42,12.63,.32,11.58,13.06,.58)
    else:
        for z in (2.6,9.17):
            for x in (2.6,9.17):
                b("alloy",x,10.8,z,x+4.2,11.8,z+4.2,bottom="knuckle")
                b("pipe",x+1.34,10.38,z+1.34,x+2.86,10.84,z+2.86)
        b("blue",2.78,12.61,.32,13.22,13.02,.58)

def pilot(t,key):
    b=t.box
    b("carbon",.24,0,.36,15.76,1.64,15.64,front="head",top="vent")
    if key=="bridge_scope":
        b("alloy",5.31,1.64,8.37,10.69,10.86,11.95)
        b("seal",1.38,5.63,7.52,14.62,13.15,10.11,side="vent")
        for x in (.82,14.39):
            b("alloy",x,6.16,7.38,x+.79,12.63,10.22)
            b("aqua",x,7.89,7.2,x+.79,10.52,7.48)
        t.screen("sky")
        b("alloy",1.4,1.64,.71,14.6,2.61,6.24,top="keys")
        for x in (2.1,12.4):b("aqua" if x<4 else "heat",x,1.82,.52,x+1.55,2.27,.8)
    elif key=="bridge_brake":
        b("porcelain",.81,1.64,1.08,15.19,5.43,14.92,front="head")
        b("seal",2.91,5.43,1.94,13.09,5.73,14.06)
        for x in (3.18,10.48):
            b("alloy",x,5.73,5,x+2.34,9.66,10.82,side="knuckle")
            b("stripes",x,5.74,2.3,x+2.34,6.19,4.91)
            b("latch",x+.54,7.55,6.71,x+1.8,13.49,8.31,turn=("x",22.5))
            b("crimson",x-.27,12.28,7.46,x+2.61,14.91,10.73,front="knuckle")
        b("seal",5.54,12.43,7.67,10.46,14.76,10.28)
        for x in (6,7,8,9):b("carbon",x,12.34,7.58,x+.31,14.85,10.37)
    else:
        b("titanium",1,1.64,1.31,15,2.46,14.69)
        b("seal",1.98,2.46,2.13,14.02,3.07,13.87,top="back")
        b("blue",5.25,3.07,5.25,10.75,3.47,10.75)
        b("carbon",.94,2.45,11.97,15.06,15.1,13.24)
        t.cap("sky",1.3,2.84,11.88,14.7,14.8)
        t.cap("projection",1.76,3.46,5,14.24,15.94)
        for x in (.79,14.67):b("titanium",x,2.43,2.52,x+.54,15.08,3.06)
        b("alloy",.79,14.91,2.45,15.21,15.38,13.21)
        t.cap("optical",.81,2.58,2.38,15.19,15.08)

def model(key,stage=0):
    t=Tool()
    if key=="lab_housing":housing(t)
    elif key in ("lab_drawer","lab_display","sample_scanner","refit_arm"):bench(t,key)
    elif key in ("galley_sink","galley_hob"):kitchen(t,key)
    elif key in ("med_arm","med_chair"):clinic(t,key)
    elif key in ("grow_bed","grow_lamp","rinse_jet","rinse_column"):life(t,key,stage)
    elif key in ("bridge_brake","bridge_scope","star_chart"):pilot(t,key)
    else:raise ValueError(key)
    return t.finish()

def verify(jar,active):
    art="assets/newworldcore/"
    assert len(active)==16 and "net/newworld/player/InstrumentFaces.class" in jar.namelist()
    from finishes import matrix_metals
    assert jar.read(art+"textures/entity/matrix_metals.png")==matrix_metals()
    assert "net/newworld/player/MatrixRenderer.class" in jar.namelist()
    assert "MatrixBankMixin" in json.loads(jar.read("newworldcore.mixins.json"))["mixins"]
    assert json.loads(jar.read(art+"blockstates/matrix_bank.json"))["variants"][""]["model"]=="newworldcore:block/matrix_bank"
    generated=dict(textures())
    for file,png in generated.items():
        assert jar.read(art+"textures/block/industrial/"+file)==png,file
    for name in TERMINALS:
        assert json.loads(jar.read(art+"models/block/"+name+".json"))==terminal(name)
    for key in sorted(active):
        for stage in range(4 if key=="grow_bed" else 1):
            path=key+("_"+str(stage) if stage else "")
            actual=json.loads(jar.read(art+"models/block/"+path+".json"))
            assert actual==model(key,stage)
            assert len(actual["elements"])<=48,key
            for tex in actual["textures"].values():
                assert tex.startswith(PREFIX) and tex[len(PREFIX):]+".png" in generated,tex
    print(len(active),"fittings, three terminal wraps,",len(generated),"original procedural textures verified")
