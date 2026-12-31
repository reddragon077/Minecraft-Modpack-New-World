"""Second ship kit. Artwork IDs follow the player's D1–S6 design boards.
Each row defines an item, a crafting pattern and the number of selectable shapes.
"""
from math import sqrt, sin, cos
from pathlib import Path
from deck import Plan
from finishes import Surface, grade, pattern

GROUPS=(("D","Gövde","Hull"),("E","Geçit","Passage"),("F","Köprü","Bridge"),
        ("G","Makine","Engineering"),("H","Yaşam","Habitat"),("S","Gemi","Ship"))
# group, Turkish, English, recipe, output count, styles
PARTS={
    "chamfer":("Pahlı köşe","Chamfered corner",[" Y","YY"],6,2),
    "skin":("İnce kaplama","Thin cladding",["AYA"],12,3),
    "slab":("Yarım panel","Half panel",["AKY"],6,3),
    "skylight":("Eğimli cam","Sloped glass",["  I"," G ","I  "],4,1),
    "spine":("Tavan omurgası","Ceiling spine",["KKK","ITI"],6,2),
    "seam":("Geçiş çıtası","Seam trim",["ACY","ACY"],12,2),
    "portal":("Kapı kasası","Door surround",["AKA","ITI","AKA"],12,4),
    "sign":("Yön levhası","Wayfinding sign",["IGI","ATA"],6,6),
    "path":("Gömme ışık hattı","Inlaid guide light",["YTY","KIK"],8,2),
    "alarm":("Uyarı feneri","Alarm beacon",["IGI","KDL"],4,1),
    "sill":("Basınç eşiği","Airlock sill",["ICI","KIK"],6,1),
    "medal":("Seyir hatırası","Voyage medallion",["GCG","AYK"],4,6),
    "console":("Eğimli banko","Sloping console",["GTG","YIY"," Y "],3,3),
    "stand":("Terminal ayağı","Terminal pedestal",["YIY"," C ","YKY"],4,1),
    "brake":("Fren muhafazası","Guarded handbrake",["IJI","YCY"],1,1),
    "rim":("Ekran çerçevesi","Display bezel",["IRI","YYY"],12,8),
    "seat":("Kaptan koltuğu","Captain's chair",[" BY","YBY"," I "],1,1),
    "dock":("Tanık yuvası","Witness cradle",["AGA","YTY"," C "],1,1),
    "tray":("Kablo tavası","Cable tray",["IKI","CDC"],8,1),
    "pipe":("Flanşlı boru","Flanged pipe",["ICI","K K","ICI"],6,6),
    "hatch":("Bakım kapağı","Maintenance hatch",["CKC","IHI"],4,1),
    "vent":("Hava menfezi","Air vent",["IKI","IKC","IKI"],6,1),
    "window":("Gözlem karosu","Inspection tile",["IGI","GKG","IGI"],6,1),
    "ladder":("Servis merdiveni","Service ladder",["C C","CIC","C C"],8,1),
    "counter":("Hazırlık tezgâhı","Prep counter",["AAA","IOI"," A "],4,3),
    "cupboard":("Asma dolap","Wall cupboard",["AAA","GOG"," T "],3,1),
    "samples":("Numune rafı","Specimen shelf",["GVG","ATA"],4,2),
    "screen":("Mahremiyet paneli","Privacy screen",["IGI","IAI","I I"],3,1),
    "drain":("Arındırma süzgeci","Decontamination drain",["IHI","AAA"],6,1),
    "filter":("Filtre kartuşu","Twin filters",["ICI","GTG","A A"],3,1),
    "signal":("Akıllı aydınlatma","Smart light",["TDL","YMY"],6,4),
    "sky":("Holografik tavan","Planetarium ceiling",["YRY","GMG"," T "],4,7),
    "relic":("Gezegen kupası","Planetary specimen",["GGG","GMG","ILI"],2,6),
    "wreck":("Hasarlı panel","Damaged panel",["KDC"," BY"],4,2),
    "access":("Gizli servis kapağı","Concealed hatch",["KYK","CHC","KYK"],2,2),
    "plaque":("Gemi kimlik plakası","Ship nameplate",["ICI","YBY"],4,3),
}
def labels(i,row):
    code,tr,en=GROUPS[i//6]
    return tuple(f"{name} {code}{i%6+1} · {row[j]}" for j,name in enumerate((tr,en)))
NAMES={"decor_"+k:labels(i,r) for i,(k,r) in enumerate(PARTS.items())}
MATERIALS=dict(D="redstone",J=":bridge_brake",H="iron_trapdoor",V="wheat_seeds",O="oak_planks")
TINT={"samples","skylight","window","cupboard","screen","relic"}
WALL={"seam","sign","alarm","medal","dock","vent","ladder","cupboard","samples","filter","signal","plaque"}
FULL={"path","sill","hatch","drain","wreck"}
DOUBLE={"screen","seat"}
NETWORK={"path","tray"}
PLANETS=[(68,161,207),(220,71,16),(133,216,245),(206,169,97),(131,65,196),(43,208,169)]
RED=(251,49,36)
MINT=(70,245,209)
GOLD=(255,184,55)
PAPER=(219,235,237)
INK=(13,23,34)
LED={"scarlet":RED,"teal":MINT,"indigo":(90,141,255),"bud":(140,201,55)}
SOLID={"pad":(49,51,65),"rubber":(21,22,30),"safety":(219,148,32),"crimson":(152,40,28),
       "wood":(154,103,44),"mist":(181,207,215),"charcoal":(54,62,71)}
def texture(name):
    if name=="clear":
        return Surface(64,lambda x,y:(190,236,241,110 if min(x,y,63-x,63-y)<3 else 36))
    if name=="frosted":
        return Surface(64,lambda x,y:(*grade((182,216,226),10*pattern(x,y)+8*sin((x+y)*.19)),192))
    if name.startswith("gem"):
        c=PLANETS[int(name[-1])]
        return Surface(32,lambda x,y:grade(c,24*sin(y*.12)+55*(x<5)-25*(x>21)+pattern(x//4,y//6)*7))
    if name in SOLID:
        return Surface(64,lambda x,y:grade(SOLID[name],4*pattern(x,y)+3*pattern(x//4,y//4)+
                                         (17 if min(x,y)<2 else -16 if max(x,y)>60 else 0)))
    if name=="stripe":
        return Surface(64,lambda x,y:grade(GOLD if (x+y//2)%24<12 else INK,5*pattern(x,y)))
    if name.startswith(("planet","orbit")):
        sky=name.startswith("orbit")
        t=Surface(64,lambda x,y:grade((9,19,45) if sky else INK,10*sin((x+y)*.15)))
        for n in range(116):
            t.rect(n*37%64,(n*n*3+7*n+13)%63,1,1,(75,150,220))
        if sky:
            for j in range(0,64,8):
                t.rect(j,0,1,64,(21,60,100));t.rect(0,j,64,1,(21,60,100))
        i=int(name[-1])
        c=PLANETS[i]
        t.disk(32,32,25,grade(c,37),23)
        for y in range(8,57):
            for x in range(8,57):
                dx,dy=x-32,y-32
                if dx**2+dy**2>23**2:continue
                f=sin(x*.32+y*.21)+cos(y*.4)+.6*pattern(x//4,y//3)
                rgb=(111,166,72) if i==0 and f>.45 else (244,156,44) if i==1 and f>1 else c
                t.rect(x,y,1,1,grade(rgb,12*f-1.45*dx-1.9*dy-40*((dx+dy)>15)))
        if sky:t.line(3,46,60,18,(125,207,255))
        return t
    if name.startswith("direction"):
        i=int(name[-1]); c=(MINT,GOLD,(175,147,255))[i//2]
        t=Surface(64,INK)
        digit=("02","03","01")[i//2]
        for j,n in enumerate(digit):
            from finishes import FONT
            for y,v in enumerate(FONT[n]):
                for x in range(3):
                    if int(v)&(4>>x):t.rect(5+x*2+j*8,17+y*6,2,6,PAPER)
        t.rect(25,30,16,4,PAPER)
        for j in range(12):
            x=25+j//2 if i%2 else 39-j//2
            for y in (31-j,31+j):t.rect(x,y,2,3,PAPER)
        t.rect(45,14,16,36,c)
        if i<2:t.rect(51,20,4,24,INK);t.rect(47,28,12,8,INK)
        elif i<4:
            for j in (48,52,56):t.rect(j,21,2,22,INK)
        else:t.line(47,42,53,21,INK,2);t.line(53,21,58,42,INK,2);t.rect(50,34,6,3,INK)
        return t
    if name in ("alarm_on","alarm_off"):
        t=Surface(32,(98,10,8) if name.endswith("on") else (48,29,31))
        if name.endswith("on"):
            t.line(6,6,23,23,(255,208,105),3);t.line(23,6,6,23,(255,208,105),3)
        else:t.rect(6,14,20,4,(173,91,68))
        return t
    if name in ("diag","keys"):
        t=Surface(64,INK);t.rim(2,2,60,60,(53,96,108))
        if name=="diag":
            for r in (6,14,22):t.disk(26,31,r,MINT,r-1)
            t.line(26,31,38,12,MINT,2)
            for j in (12,22,32,42):t.rect(51,j,7,4,MINT if j!=32 else GOLD)
        else:
            for j in range(7):
                t.rect(6,6+j*8,40-(j*9)%29,3,MINT)
                t.rect(48,j*8+5,10,5,GOLD if j==4 else PAPER)
        return t
    if name=="burn":
        def scar(x,y):
            d=abs(y-59+int(x/6)*6+3*pattern(x//5,7))
            return grade((80,82,92) if d>12 else (123,65,32) if d>8 else (22,20,22),18*pattern(x,y))
        return Surface(64,scar)
    return None

def geometry(key,v,extra,model):
    """16 model units per voxel. Local front is north. Wall-mounted parts sit against +Z."""
    m=model("pearl" if key in list(PARTS)[24:30] else "iron" if key in list(PARTS)[18:24] else "navy")
    b=m.box
    navy="navy"; silver="titanium"; white="pearl"; dark="inset"
    def frame(mat,x,y,z,X,Y,Z,w):
        for a in (x,X-w):b(mat,a,y,z,a+w,Y,Z)
        for h in (y,Y-w):b(mat,x+w,h,z,X-w,h+w,Z)
    def floor(mat,w,y=0,h=16):
        for x in (0,16-w):b(mat,x,y,0,x+w,h,16)
        for z in (0,16-w):b(mat,w,y,z,16-w,h,z+w)
    def screen(x,y,z,X,Y,tex):
        b(tex,x,y,z,X,Y,z+.05,only=("north",))
    def bar(x,y,z,X,Y,Z,mat):
        b(mat,x,y,z,X,Y,Z,turn=("x",-22.5,8,10,8))
    if key=="chamfer":
        # Chamfered outer wedge and a recessed inner reveal with side cheeks.
        if v:
            b(navy,0,0,8,8,16,16)
            b(navy,8,0,0,16,16,8)
            b(navy,8,0,8,16,16,16)
        else:
            b(navy,0,0,0,16,16,16,only=("south","east"))
        n=8 if v else 16
        for i in range(n):
            b(navy,n-1-i,0,i,n,16,i+1,only=("up","down"))
        half=n/2
        for y,Y,mat in ((0,.65,"steel"),(.65,4,navy),(4,4.45,"ice"),(4.45,15.35,navy),(15.35,16,"steel")):
            b(mat,half-half*sqrt(2),y,half,half+half*sqrt(2),Y,half+.06,turn=("y",45,half,8,half),only=("north",))
    elif key in ("skin","slab"):
        mat=(white,"forge",navy)[v]
        if extra=="wall":b(mat,0,0,14,16,16,16)
        else:b(mat,0,0,0,16,2 if key=="skin" else 8,16)
    elif key=="skylight":
        for x,X,mat in ((0,1,silver),(1,15,"smoke"),(15,16,silver)):
            b(mat,x,-2.8,7.5,X,18.8,8.5,turn=("x",45,8,8,8))
        for y,z in ((0,0),(15,15)):b(silver,1,y,z,15, y+1,z+1)
    elif key=="spine":
        for z in (0,12):
            b("steel",0,10,z,16,16,z+4)
            b("night",0,9,z+.5,16,10,z+3.5)
        b(dark,0,12,4,16,16,12)
        b("milk" if v==0 else "ice",0,11.5,6,16,12,10)
        if v:
            for x in (2,12):
                b("copper",x,8,0,x+2,9,16)
                b("iron_bolt",x,9,-.06,x+2,14,.15,only=("north",))
    elif key=="seam":
        b(white,0,0,14.5,7,16,16)
        b("forge" if v else navy,9,0,14.5,16,16,16)
        b("copper",7,0,14,9,16,16)
        for y in (1,13):screen(7.25,y,13.92,8.75,y+1.5,"copper_bolt")
    elif key=="portal":
        if v==0:
            b("steel",1,0,4,15,16,12)
            b(white,2,0,3,14,16,4)
            b(dark,6,0,2.75,10,16,3)
            b("milk",7.1,2,2.5,8.9,14,2.75)
        elif v==1:
            b("steel",0,1,4,16,15,12)
            b(white,0,2,3,16,14,4)
            b("milk",1,7,2.75,15,9,3)
        else:
            b("steel",1,0,4,15,8,12)
            b("steel",1 if v==2 else 0,8,4,16 if v==2 else 15,15,12)
            angle=45 if v==2 else -45
            b("chalk",1,5,3,15,11,4,turn=("z",angle,8,8,8))
            b("amber",1,7.4,2.7,15,8.6,3,turn=("z",angle,8,8,8))
    elif key=="sign":
        b("steel",0,4,14,16,12,16)
        screen(.4,4.4,13.9,15.6,11.6,"direction"+str(v))
    elif key=="path":
        b("steel_face",0,0,0,16,15.92,16)
        for w,h,c in ((1.6,15.96,dark),(1,16,"uv" if v else "ice")):
            b(c,8-w,15.92,8-w,8+w,h,8+w,only=("up",))
            for i,rect in enumerate(((8-w,0,8+w,8-w),(8+w,8-w,16,8+w),
                                     (8-w,8+w,8+w,16),(0,8-w,8-w,8+w))):
                if extra & (1<<i):
                    x,z,X,Z=rect;b(c,x,15.92,z,X,h,Z,only=("up",))
    elif key=="alarm":
        b("iron",2,3,14,14,13,16)
        b("scarlet" if v else "crimson",3,4,9,13,12,14)
        frame("iron",2,3,8.5,14,13,9,1)
        screen(4,4.5,8.95,12,11.5,"alarm_on" if v else "alarm_off")
    elif key=="sill":
        b("forge",0,0,0,16,15.9,16)
        for z,Z,mat in ((0,4,"steel"),(4,5,silver),(5,11,"stripe"),(11,12,silver),(12,16,"steel")):
            b(mat,0,15.9,z,16,16,Z)
    elif key=="medal":
        b("iron_face",0,0,14,16,16,16)
        b("steel",1,1,13.5,15,15,14)
        screen(1.5,1.5,13.4,14.5,14.5,"planet"+str(v))
    elif key=="console":
        b("night",0,0,1,16,2,16)
        b("navy_face",1,2,3,15,8,15)
        for x in (1,14):b(silver,x,2,2.5,x+1,8,3)
        # Sloped switch bank with a recessed display and a keyed extension on the wing.
        bar(0,8,1,16,11,15,"steel")
        bar(.5,11,1.4,15.5,11.2,14.6,navy)
        bar(1,11.2,5,15,11.4,14,"diag" if not v else "keys")
        for x in range(1,15,2):bar(x,11.2,2,x+1.5,11.6,3.75,"amber" if x in (1,13) else "chalk")
        if v:
            x=0 if v==1 else 12
            b(navy,x,6,1,x+4,15,14.8)
            screen(x+.5,9,.94,x+3.5,14,"keys")
    elif key=="stand":
        b(navy,1,0,2,15,2,14)
        for x in (3,11):b(silver,x,2,6,x+2,13,11)
        for x in (6,8,10):b("rubber",x,2,7,x+1,13,9)
        b("copper",4,6,6.75,12,7,7)
        b("steel",0,13,1,16,16,15)
        b("teal",2,14,.85,14,14.65,1)
    elif key=="brake":
        b("night",0,0,0,16,3,16,faces={"north":"stripe","up":"stripe"})
        b("rubber",3,3,3,13,4,14)
        for x in (0,13):
            b("steel",x,3,4,x+3,7,16)
            b(silver,x,5,2,x+3,8,14,turn=("x",-22.5,8,6,8))
        b("iron_bolt",3,4,7,13,7,11)
        b("crimson",7,6,7,9,14,9,turn=("x",-22.5,8,6,8))
        b("crimson",4,13,3.75,12,15.5,6.5)
    elif key=="rim":
        # Four strips and four short returns, recessed against the display wall.
        if v<2:
            y=0 if v==0 else 13
            b(silver,0,y,12.2,16,y+3,16)
            b("uv",0,y+.65,12,16,y+2.35,12.2)
        elif v<4:
            x=0 if v==2 else 13
            b(silver,x,0,12.2,x+3,16,16)
            b("uv",x+.65,0,12,x+2.35,16,12.2)
        else:
            x=13 if v%2==0 else 0
            y=13 if v<6 else 0
            b(silver,x,y,12.2,x+3,y+3,16)
            b("uv",x+.65,y+.65,12,x+2.35,y+2.35,12.2)
            b("uv",x if x else 2.35,y+.65,12,x+.65 if x else 3,y+2.35,12.2)
            b("uv",x+.65,y if y else 2.35,12,x+2.35,y+.65 if y else 3,12.2)
    elif key=="seat":
        if extra!="upper":
            b("steel",2,0,2,14,2,14)
            b("rubber",5,2,5,11,6,11)
            b("steel",1,6,1,15,8,15)
            b("pad",2,8,1,14,10,12)
            b("rubber",2,8,12,14,16,15)
            b("pad",3,10,10,13,16,12)
            for x in (.5,13.5):
                b("steel",x,8.04,5,x+2,13,8)
                b("pad",x,13,1,x+2,14.75,11)
        else:
            b("rubber",2,0,12,14,11,15)
            b("pad",3,0,10,13,8,12)
            b("pad",3,8.3,9.75,13,13,14.75)
            for x in (2,13):b(silver,x,1,11,x+1,10,12)
            b("uv",4,3,15,12,3.55,15.2)
    elif key=="dock":
        b("navy_face",0,0,14,16,16,16)
        b("steel",0,0,4,16,3,14,faces={"north":"stripe"})
        b("rubber",3,3,6,10,5,12)
        b(white,1,5,5,11,11,13)
        b(dark,2,5.6,4.8,10,10.4,5)
        b("ice",4.4,6.5,4.6,7.6,9.5,4.8)
        b("night",12,3,7,15,12,12)
        screen(12.25,6,6.9,14.75,11.5,"keys")
        b("milk",3,13,13.5,12,14,14)
    else:
        machinery(b,frame,screen,floor,key,v,extra)
    return m

def machinery(b,frame,front,floor,key,v,extra):
    if key=="tray":
        # A matching cross-section on all four exits. Only bake arms that are actually used.
        b("iron",4,9,4,12,10,12)
        for y,c in ((10.15,"amber"),(12.3,"indigo")):
            b(c,6,y,6,10,y+1.8,10)
        for i in range(4):
            def arm(mat,x,y,z,X,Y,Z):
                for _ in range(i):x,z,X,Z=16-Z,x,16-z,X
                b(mat,x,y,z,X,Y,Z)
            if extra & (1<<i):
                arm("iron",4,9,0,12,10,4)
                arm("amber",6,10.15,0,10,11.95,6)
                arm("indigo",6,12.3,0,10,14.1,6)
                for x in (4,11):arm("steel",x,10,1,x+1,16,2)
                arm("forge",5,15,1,11,16,2)
            else:arm("forge",5 if i%2 else 4,10,4,11 if i%2 else 12,10.9,5)
    elif key=="pipe":
        b("forge",4,4,4,12,12,12)
        def branch(d):
            for start,end,w,mat in ((0,1.5,5.5,"copper"),(1.5,4,4,"iron")):
                a,c=8-w,8+w
                if d=="n":b(mat,a,a,start,c,c,end)
                if d=="s":b(mat,a,a,16-end,c,c,16-start)
                if d=="e":b(mat,16-end,a,a,16-start,c,c)
                if d=="u":b(mat,a,16-end,a,c,16-start,c)
                if d=="d":b(mat,a,start,a,c,end,c)
        for d in ("ns","ne","ud","ud","ue","s")[v]:branch(d)
        if v==3:
            b("steel",7,7,2,9,9,4)
            frame("copper",3,3,1,13,13,2,1.5)
            for x,y,X,Y in ((4.5,7.5,11.5,8.5),(7.5,4.5,8.5,7.5),(7.5,8.5,8.5,11.5)):b("copper",x,y,1,X,Y,2,only=("north",))
            front(7,7,.9,9,9,"iron_bolt")
        if v==5:b("copper_bolt",3,3,3,13,13,4)
    elif key=="hatch":
        floor("iron",1)
        b("iron_face",1,0,1,15,15.85,15)
        for x in (3,11):
            b("inset",x,15.85,5,x+2,15.95,11)
            b("steel",x+.5,15.95,5.5,x+1.5,16,10.5)
        b("copper_bolt",7,15.85,11.5,9,16,13.5)
    elif key=="vent":
        frame("iron",0,0,12,16,16,16,1.5)
        b("inset",1.5,1.5,15,14.5,14.5,16)
        for y in range(2,14,2):b("steel",1.5,y,12,14.5,y+.8,14.5,turn=("x",-22.5,8,y,13))
    elif key=="window":
        floor("iron",2)
        b("smoke",2,14,2,14,16,14,only=("up","down"))
        for z in (2,13):b("copper",2,13,z,14,14,z+1)
    elif key=="ladder":
        for x in (1,13):
            b("safety",x,0,13,x+2,16,15)
            b("copper",x+.25,3,11.5,x+1.75,13,13)
            for y in (1,13):b("iron",x,y,15,x+2,y+2,16)
        for y in (1,5,9,13):b("steel",3,y,13.5,13,y+1.4,15)
    elif key=="counter":
        b("steel",1,0,1,15,1,15)
        b("chalk",0,1,1,16,14,16)
        for y,Y in ((1.2,8.95),(9.15,13.8)):
            b("pearl_face",.25,y,.5,15.75,Y,1)
            b("steel",5,Y-1.8,0,11,Y-1,.5)
        b("pearl",0,14,0,16,16,16)
        if v:
            x=0 if v==1 else 13
            b("pearl",x,1,0,x+3,14,.98,only=("north","west","east"))
            b("chalk",x,15.55,0,x+3,16.07,16,only=("up",))
    elif key=="cupboard":
        frame("chalk",0,2,8,16,15,16,1)
        b("inset",1,3,15,15,14,16)
        for x in (1,8):
            b("frosted",x,3,8.2,x+7,14,8.5)
            b("steel",x+(.4 if x==1 else 6),6,7.75,x+(1 if x==1 else 6.6),10,8.2)
        b("milk",1,1.5,9,15,2,11)
    elif key=="samples":
        b("steel",0,1,9,16,3,16)
        for x in (0,15):b("charcoal",x,3,10,x+1,8,16)
        for x in (2,6,10):
            if not v:
                b("wood",x,3,10,x+3,5,14)
                b("bud",x+1,5,11,x+2,9,12)
                b("bud",x,6,11,x+1,7,12)
                b("bud",x+2,7,11,x+3,8,12)
                b("clear",x-.1,5.01,9.9,x+3.1,10,14.1,only=("north","south","up","west","east"))
            else:
                b("ice" if x!=6 else "uv",x,3,11,x+2,9,13)
                b("chalk",x,9,11,x+2,11,13)
    elif key=="screen":
        for x in (0,15):b("titanium",x,0,7,x+1,16,9)
        if extra=="upper":
            b("titanium",1,14,7,15,16,9)
            b("frosted",1,0,7.65,15,14,8.35)
        else:
            b("pearl_face",1,2,7.3,15,16,8.7)
            for x in (1,13):b("steel",x,0,5,x+2,2,11)
    elif key=="drain":
        b("pearl",0,0,0,16,15.4,16)
        for z in (0,10):b("pearl",0,15.4,z,16,16,z+6)
        b("inset",0,15.4,6,16,15.5,10)
        for x in range(0,16,2):b("titanium",x,15.5,6,x+1.25,16,10)
    elif key=="filter":
        b("steel",3,14,12,13,15,14)
        b("charcoal",7,14,14,9,16,16)
        for x in (4.5,11.5):
            for y,Y,w,mat in ((0,1,1.6,"steel"),(1,2,2,"chalk"),(2,3,2.5,"ice"),
                              (3,11,2.5,"pearl"),(11,12,2.5,"ice"),(12,13,2,"chalk"),(13,14,1,"steel")):
                b(mat,x-w,y,13-w,x+w,Y,13+w)
    elif key=="signal":
        b("steel",0,5.5,14,16,10.5,16)
        b("night",0,6,13.75,16,10,14)
        b(("ice","uv","scarlet")[v],0,7,13.5,16,9,13.75)
    elif key=="sky":
        floor("navy",1,14,16)
        b("night",1,14.4,1,15,16,15,faces={"down":"orbit"+str(v)})
        for z in (1,14.5):b("uv",1,14,z,15,14.4,z+.5)
    elif key=="relic":
        b("steel",1,0,1,15,2,15)
        b("amber",2,2,2,14,2.5,14)
        b("night",2,2.5,2,14,3,14)
        b("smoke",2,3,2,14,15,14,only=("north","south","east","west"))
        for x in (2.15,13.4):
            for z in (2.15,13.4):b("titanium",x,3,z,x+.45,15,z+.45)
        b("steel",2,15,2,14,16,14)
        for x,h,a in ((5,9,22.5),(8,13,0),(11,8,-22.5)):
            b("gem"+str(v),x-1.35,3,6,x+1.35,h,9,turn=("z",a,x,3,8))
    elif key=="wreck":
        b("burn",0,0,3,16,16,16)
        if v:
            for x in (3,6,9,12):b("copper" if x%2 else "forge",x+.1,.1,2,x+.9,15.9,2.96)
        for i in range(4):
            x=i*4
            if i:b("burn",x,0,0,x+4,i*4,3)
            if i<3:b("burn",x,(i+1)*4,.1,x+4,16,3)
    elif key=="access":
        frame("steel",0,0,13,16,16,16,1.5)
        if v:b("navy_face",0,1.5,.5,1.5,14.5,13)
        else:b("navy_face",1.5,1.5,13,14.5,14.5,15)
        b("copper_bolt",.25 if v else 11,6,.3 if v else 12.8,1.25 if v else 12,9,.5 if v else 13)
    elif key=="plaque":
        b("steel",0,4,15,16,12,16)
        b("titanium" if v==0 else "copper" if v==1 else "pearl",.1,4.1,14.5,15.9,11.9,15)
        for x in (.45,14.55):
            for y in (4.5,10.5):front(x,y,14.38,x+1,y+1,"iron_bolt")
    else:raise ValueError(key)

DIR=("north","east","south","west")
def specs(key):
    """One state per reachable property combination, rotated models shared between facings."""
    count=PARTS[key][4]
    if key in ("signal","sky"):count-=1
    for i,d in enumerate(DIR):
        base={"facing":d}
        for v in range(count):
            props=dict(base)
            if count>1:props["style"]=str(v)
            options=[({},v,None,0,0)]
            if key in NETWORK:
                options=[({s:str(bool(n & (1<<j))).lower() for j,s in enumerate(DIR)},v,
                          n or (5 if i%2==0 else 10),0,-i*90) for n in range(16)]
            if key=="skin":
                options=[({"face":f},v,"wall" if f=="wall" else None,180 if f=="ceiling" else 0,0)
                         for f in ("floor","ceiling","wall")]
            if key in ("slab","skylight"):
                options=[({"half":"bottom"},v,None,0,0),({"half":"top"},v,None,180,180)]
            if key in DOUBLE:options=[({"half":s},v,s,0,0) for s in ("lower","upper")]
            if key=="alarm":options=[({"powered":s},j,None,0,0) for j,s in enumerate(("false","true"))]
            if key in ("sky","signal"):options=[({"auto":s},v,None,0,0) for s in ("true","false")]
            for add,style,extra,x,dy in options:
                path=key+("_"+str(style) if style else "")
                if extra is not None:path+="_"+str(extra)
                obj=dict(model="newworldcore:block/decor_"+path,y=(90*i+dy)%360)
                if x:obj["x"]=x
                yield {**props,**add},obj,path,(style,extra)

def save_models(save,art,model):
    mats=set()
    for key in PARTS:
        variants={}
        models={}
        for props,obj,path,args in specs(key):
            variants[",".join(k+"="+v for k,v in props.items())]=obj
            models[path]=args
        save(art/"blockstates"/("decor_"+key+".json"),dict(variants=variants))
        for suffix,(v,extra) in models.items():
            shape=geometry(key,v,extra,model)
            mats.update(shape.used)
            save(art/"models/block"/("decor_"+suffix+".json"),shape.build(key in TINT))
        item=key
        if key in NETWORK:item+="_5"
        if key=="alarm":item+="_1"
        preview={"parent":"newworldcore:block/decor_"+item}
        if key in DOUBLE:
            lower=geometry(key,0,"lower",model)
            upper=geometry(key,0,"upper",model)
            lower.used.update(upper.used)
            for part in upper.parts:
                for corner in ("from","to"):part[corner][1]+=16
                lower.parts.append(part)
            preview=lower.build(key in TINT)
            preview["display"]={d:dict(rotation=rot,translation=[0,-s*8,0],scale=[s]*3) for d,rot,s in (
                ("gui",[28,215,0],.43),("ground",[0,0,0],.23),("fixed",[0,180,0],.44),
                ("firstperson_righthand",[0,225,0],.33),("firstperson_lefthand",[0,45,0],.33),
                ("thirdperson_righthand",[70,45,0],.28),("thirdperson_lefthand",[70,45,0],.28))}
        save(art/"models/item"/("decor_"+key+".json"),preview)
    return mats

def gallery():
    """Three open bays facing north. Clipboard zero is three rows in front of the walkable floor."""
    g=Plan(35,8,10,(17,1,-3))
    def place(x,y,z,key,**props):
        if key in PARTS:
            states=[s for s,*_ in specs(key) if all(s.get(k)==str(v) for k,v in props.items())]
            assert states,(key,props)
            props=states[0]
            if key in DOUBLE:g.put(x,y+1,z,"decor_"+key,**{**props,"half":"upper"})
            key="decor_"+key
        elif key=="decor_koz_hull":props.setdefault("facing","north")
        g.put(x,y,z,key,**props)
    for i,panel in enumerate(("decor_koz_hull","decor_yorunge_panel","decor_ayaz_panel")):
        def put(x,y,z,key,**props):place(i*12+x,y,z,key,**props)
        for x in range(11):
            for z in range(10):
                tile=panel
                if i==0 and x in (3,4,5,6,7) and z==3:tile="window"
                if i==0 and x==1 and z==3:tile="hatch"
                if i==2 and x in range(1,5) and z==4:tile="drain"
                if i==2 and x in range(4,7) and z==1:tile="sill"
                if i==1 and (z==1 or x==5 and z<=2):tile="path"
                put(x,0,z,tile)
                if z>=5:put(x,7,z,panel)
            for y in range(1,7):
                if i==1 and y in range(2,5) and 3<=x<=7:
                    if (x,y)==(5,2):put(x,y,9,"wall_nav",facing="north")
                    else:put(x,y,9,"wall_glass")
                else:put(x,y,9,panel)
        for x in (0,10):
            for z in range(5,9):
                for y in range(1,7):put(x,y,z,panel)
        for x in (1,9):
            put(x,5,8,"signal")
            put(x,4,8,"plaque",style=i)
        if i==0:
            for x in range(1,10):
                put(x,6,6,"tray")
                put(x,6,8,"spine",style=x%2)
            for z in (5,7):put(5,6,z,"tray")
            for y in range(1,6):put(2,y,8,"ladder")
            for x in (3,4):
                for y in range(2,5):put(x,y,8,"vent")
            for y in range(1,6):put(8,y,8,"pipe",style=3 if y==2 else 2)
            for x in (5,6):
                put(x,1,8,"wreck",style=x-5)
                put(x,2,8,"wreck",style=1)
                put(x,2,7,"access",style=x-5)
            for x in range(3,8):
                put(x,1,4,"decor_koz_rail",facing="north")
                put(x,1,1,"slab",style=1)
            for x in (1,9):put(x,1,5,"chamfer",facing="north" if x==9 else "east")
        elif i==1:
            for x in range(1,10):
                if 1<x<9:put(x,6,6,"spine",style=int(x%3==0))
                if x in range(3,8):put(x,6,7,"sky",auto="false",style=x-3)
            for x in range(3,8):
                for y,v in ((1,1),(5,0)):put(x,y,8,"rim",style=v)
            for y in range(2,5):
                for x,v in ((2,3),(8,2)):put(x,y,8,"rim",style=v)
            for x,y,v in ((2,1,4),(8,1,5),(2,5,6),(8,5,7)):put(x,y,8,"rim",style=v)
            for x in range(2,9):
                if x==4:put(x,1,6,"brake")
                else:put(x,1,6,"console",style=1 if x==2 else 2 if x==8 else 0)
            for x in (2,8):put(x,1,5,"console",facing="east" if x==2 else "west")
            put(5,1,3,"seat",facing="south")
            put(9,2,8,"dock")
            put(1,1,8,"stand")
            put(1,2,8,"bridge_scope")
            for x in (1,9):
                put(x,1,4,"decor_yorunge_panel")
                put(x,2,4,"relic",style=1 if x==9 else 5)
                for z in range(5,8):
                    put(x,6,z,"skylight",facing="east" if x==1 else "west",half="top")
        else:
            for x in range(3,8):
                put(x,4,3,"portal",style=2 if x==3 else 3 if x==7 else 1)
            for x in (3,7):
                for y in range(1,4):put(x,y,3,"portal")
            put(5,5,3,"alarm")
            put(4,5,3,"sign")
            for x in range(1,5):
                put(x,1,8,"counter",style=int(x==1))
                put(x,3,8,"cupboard")
                put(x,2,8,"samples",style=x%2)
            for x in (8,9):put(x,1,8,"filter")
            for x in (6,7):
                put(x,1,6,"screen")
                put(x,3,8,"medal",style=x-6)
            put(9,3,8,"seam")
            put(5,1,8,"skin",face="wall")
            for x in range(1,10):put(x,6,6,"spine")
    for (x,y,z),(k,props) in g.cells.items():
        if k[19:] in NETWORK and k.startswith("newworldcore:decor_"):
            for d,(a,b_) in zip(DIR,((0,-1),(1,0),(0,1),(-1,0))):
                props[d]=str(g.cells.get((x+a,y,z+b_),("",))[0]==k).lower()
    return g

def verify(jar,root):
    """Check the entire variant graph, not only the shapes in the gallery."""
    import json
    assert len(PARTS)==36
    kit=gallery()
    assert kit.schem()==(root/"structures/nw_kit/nw_dekor2.schem").read_bytes()
    assert kit.size==(35,8,10) and kit.anchor==(17,1,-3)
    prefix="newworldcore:decor_"
    in_kit={k.removeprefix(prefix) for k,_ in kit.cells.values()}
    assert set(PARTS)<=in_kit
    files=set(jar.namelist())
    def obj(path):return json.loads(jar.read("assets/newworldcore/"+path+".json"))
    variants={}
    checked=set()
    for key in PARTS:
        name="decor_"+key
        raw=obj("blockstates/"+name)["variants"]
        variants[key]=[dict(p.split("=") for p in row.split(",")) for row in raw]
        assert len(raw)==len(list(specs(key)))
        models={entry["model"] for entry in raw.values()}
        item=obj("models/item/"+name)
        if key not in DOUBLE:assert item["parent"] in models
        for path in models:
            if path in checked:continue
            checked.add(path)
            mesh=obj("models/"+path.split(":")[1])
            assert mesh["elements"]
            planes={}
            for geo in mesh["elements"]:
                if "rotation" not in geo:
                    for side in geo["faces"]:
                        axis=("west","down","north","east","up","south").index(side)
                        j=axis%3
                        plane=planes.setdefault((side,geo["from" if axis<3 else "to"][j]),[])
                        for prior in plane:
                            assert any(geo["from"][k]>=prior["to"][k] or prior["from"][k]>=geo["to"][k]
                                       for k in range(3) if k!=j),(path,side,geo,prior)
                        plane.append(geo)
                assert all(-16<=a<b<=32 for a,b in zip(geo["from"],geo["to"])),path
                assert geo.get("rotation",{}).get("angle",0) in (0,22.5,-22.5,45,-45)
                for face in geo["faces"].values():
                    tex=mesh["textures"][face["texture"][1:]]
                    assert "assets/newworldcore/textures/"+tex.split(":")[1]+".png" in files,tex
    for (x,y,z),(block,props) in kit.cells.items():
        k=block.removeprefix(prefix)
        if k not in PARTS:continue
        assert props in variants[k],(k,props)
        if k in DOUBLE:
            dy=1 if props["half"]=="lower" else -1
            other,values=kit.cells[x,y+dy,z]
            assert other==block and values["half"]!=props["half"] and values["facing"]==props["facing"]
        if k in NETWORK:
            for d,(dx,dz) in zip(DIR,((0,-1),(1,0),(0,1),(-1,0))):
                assert (props[d]=="true")==(kit.cells.get((x+dx,y,z+dz),("",))[0]==block)
    assert prefix+"ladder" in json.loads(jar.read("data/minecraft/tags/block/climbable.json"))["values"]
    assert sum(map(len,variants.values()))==628
    print(f"Checked D1–S6, {len(checked)} block models, 628 states, {len(kit.cells)} gallery blocks")
