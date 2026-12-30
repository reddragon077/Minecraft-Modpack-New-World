"""Procedural diffuse maps for the ship. No external images, shaders or runtime drawing."""
from math import atan2, cos, exp, hypot, pi, sin, sqrt
import struct
import zlib

INK=(13,19,25)
ICE=(86,243,231)
LIME=(151,245,128)
GOLD=(253,170,41)
WHITE=(213,237,241)
CLEAR=(0,0,0,0)
NAVY=(9,29,39)
TERMINALS=("mining_terminal","navigation_terminal","structure_radar")
METAL={
    "alloy":(121,135,145),"carbon":(45,54,64),"seal":(20,26,32),
    "porcelain":(217,210,196),"latch":(226,143,36),"titanium":(159,169,172),
    "crimson":(175,52,35),"upholstery":(30,75,79),"bronze":(163,95,52),
}
LIGHTS={"aqua":ICE,"white":WHITE,"heat":GOLD,"violet":(160,126,252),"leaf":LIME,"blue":(106,182,249)}
# Tiny engraved legends, included here so a headless build needs no fonts.
FONT=dict(zip("0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ-./",(
    "75557","26227","71747","71717","55711","74717","74757","71111","75757","75717",
    "25755","65656","34443","65556","74647","74644","34553","55755","72227","11152",
    "55655","44447","57755","57775","25552","65644","25573","65655","34216","72222",
    "55557","55552","55775","55255","55222","71247","00700","00002","11244")))

def grade(rgb,b):
    return tuple(min(255,max(0,int(c+b))) for c in rgb)

def pattern(x,y):
    i=(x*5234293+y*6476741+53)&0xffffffff
    i=((i^(i>>16))*2654435761)&0xffffffff
    return ((i^(i>>12))%255)/127-1

def panel(x,y,c):
    d=min(x,y,63-x,63-y)
    lighting=8*sin(.08*x+.027*y)+3*cos(.37*x+.13*y)
    if d==0: return grade(c,33 if min(x,y)==0 else -42)
    if d==1: return grade(c,10 if min(x,y)==1 else -21)
    return grade(c,lighting+pattern(x,y)*5+pattern(0,y)*2.5-12*(y/63)**2)

class Surface:
    """Small atlas sprites with pixel coordinates authored at native resolution."""
    def __init__(self,size,base):
        self.size=size
        self.rows=[[base(x,y) if callable(base) else base for x in range(size)] for y in range(size)]

    def rect(self,x,y,w,h,c):
        for j in range(max(0,y),min(self.size,y+h)):
            for i in range(max(0,x),min(self.size,x+w)):
                self.rows[j][i]=c

    def line(self,x,y,u,v,c,w=1):
        length=max(abs(x-u),abs(y-v),1)
        for i in range(length+1):
            self.rect(round(x+(u-x)*i/length),round(y+(v-y)*i/length),w,w,c)

    def disk(self,x,y,r,c,hole=0):
        for j in range(max(0,y-r),min(self.size,y+r+1)):
            for i in range(max(0,x-r),min(self.size,x+r+1)):
                if hole**2 <= (j-y)**2+(i-x)**2 <= r*r:
                    self.rows[j][i]=c

    def label(self,x,y,s,c):
        for letter in s:
            for j,row in enumerate(FONT.get(letter,"")):
                for i in range(3):
                    if int(row)&(4>>i):self.rect(x+i,y+j,1,1,c)
            x+=4

    def rim(self,x,y,w,h,c):
        self.rect(x,y,w,1,c)
        self.rect(x,y+h-1,w,1,c)
        self.rect(x,y,1,h,c)
        self.rect(x+w-1,y,1,h,c)

    def bolts(self,x,y,w,h):
        for i in (x,x+w):
            for j in (y,y+h):
                self.disk(i,j+1,2,(173,178,175))
                self.disk(i,j,2,INK)
                self.rect(i-1,j-1,3,2,(91,96,98))
                self.rect(i-1,j,3,1,INK)

    def png(self):
        def chunk(name,b):
            return struct.pack(">I",len(b))+name+b+struct.pack(">I",zlib.crc32(name+b))
        raw=bytearray()
        for row in self.rows:
            raw.append(0)
            for rgb in row:
                raw.extend(rgb)
                if len(rgb)==3:raw.append(255)
        return (b"\x89PNG\r\n\x1a\n"+chunk(b"IHDR",struct.pack(">2I5B",self.size,self.size,8,6,0,0,0))
                +chunk(b"IDAT",zlib.compress(raw,9))+chunk(b"IEND",b""))

def steel(name):
    c=METAL[name]
    if name=="upholstery":
        return Surface(64,lambda x,y:grade(c,5*pattern(x,y)+3*((x+y)%2)
            -33*exp(-min(x,y,63-x,63-y)/4)-(18 if min(x,63-x) in (4,59) else 0)))
    return Surface(64,lambda x,y:panel(x,y,c))

def plate(key):
    if key=="vent":
        a=steel("carbon")
        for i in range(6,59,7):
            a.rect(5,i,54,5,INK)
            a.rect(6,i+4,52,1,(97,110,119))
        return a
    if key=="stripes":
        return Surface(64,lambda x,y:panel(x,y, METAL["latch" if ((x+y)//12)%2 else "carbon"]))
    if key=="keys":
        a=steel("seal")
        for i in range(5):
            for j in range(8):
                x,y=2+8*j,4+12*i
                a.rect(x,y,6,9,(59,71,78) if (i+j)%5 else (99,116,122))
                a.rect(x,y,6,1,(166,178,181))
                a.rect(x+2,y+4,2,1,WHITE if j<7 else GOLD)
        return a
    if key=="head":
        a=steel("porcelain")
        a.bolts(5,5,53,53)
        a.label(12,10,"NW-07",(78,86,81))
        for j in range(4):a.rect(44+j*2,10,1,6,(94,96,88))
        a.rect(11,48,17,2,(52,64,65))
        return a
    if key=="knuckle":
        a=steel("seal")
        for r,c in [(31,(121,136,143)),(29,(52,64,69)),(25,(206,197,183)),(19,(52,64,69)),(15,(170,176,169)),(9,INK),(7,GOLD)]:
            a.disk(32,32,r,c)
        a.bolts(16,16,32,32)
        return a
    if key=="back":
        a=Surface(64,lambda x,y: grade((13,33,44),12*sin(pi*x/64)+3*pattern(x,y)))
        for j in range(0,64,8):
            a.rect(0,j,64,1,(25,72,79))
            a.rect(j,0,1,64,(25,72,79))
        a.disk(32,32,26,(37,95,96),25)
        for i in range(7,58,5):
            a.rect(i,31,1,3,ICE)
            a.rect(31,i,3,1,ICE)
        return a
    if key=="optical":
        a=Surface(64,CLEAR)
        a.rim(0,0,64,64,ICE)
        a.rim(1,1,62,62,(39,125,138))
        for x in (2,58):
            for y in (2,58):a.rect(x,y,4,4,WHITE)
        for x in (4,8,9,48):a.line(x,25,x+11,3,(89,169,175))
        for y in range(10,59,4):
            for x in (3,59):a.rect(x,y,2,1,ICE)
        return a
    if key=="ore":
        def vein(x,y):
            t=pattern(x//5,y//5)
            line=abs((x+.74*y+5*sin(x*.3)+t*4)%42-21)
            return grade((182,99,48) if line<4 else (52,67,78),t*24+pattern(x,y)*9+(45 if line<2 else 0))
        return Surface(64,vein)
    if key=="pipe":
        return Surface(64,lambda x,y: grade((17,103,129),99*exp(-((x-16)/4)**2)+
                52*exp(-((x-49)/9)**2)+11*sin(.28*y)+pattern(x,y)*4))
    if key=="mask":
        a=steel("carbon")
        a.bolts(5,5,53,53)
        a.rect(9,7,46,24,INK)
        for i in range(6):a.rect(12+i*7,11,5,16,ICE if i<4 else (33,63,66))
        a.rect(10,36,45,2,(137,147,140))
        a.label(12,44,"SU",ICE)
        a.label(12,51,"FILTRE",WHITE)
        return a
    if key=="ceramic":
        a=steel("seal")
        for r in (29,26,20,16,12,8):
            a.disk(32,32,r,(129,48,19),r-3)
            a.disk(32,32,r-1,(255,142,54),r-2)
        a.disk(32,32,5,(245,178,116))
        return a
    if key=="pot":
        a=steel("titanium")
        for x in (17,47):
            for y in (17,47):
                for r,c in ((14,INK),(13,(67,85,81)),(11,(36,49,48)),(8,(85,61,44))):
                    a.disk(x,y,r,c)
                for n in range(14):
                    a.rect(x+int(6*pattern(n,3)),y+int(6*pattern(n,6)),2,2,(132,97,62))
        return a
    if key.startswith("wheat"):
        stage=int(key[-1])
        a=Surface(64,CLEAR)
        for i in range(14):
            x=30+int(22*pattern(i,4))
            y=16+int(12*pattern(i,0))
            c=grade(((59,155,80),(97,167,59),(199,155,58))[stage-1],pattern(i,5)*30)
            a.line(31+i%4,63,x,y,c,2)
            for s in (-1,1):
                for j in (0,12):
                    xx=(x*(40-j)+32*j)//40
                    a.line(xx,y+j+12,xx+10*s,y+j+2,c,2)
                    a.line(xx,y+j+15,xx+10*s,y+j+2,grade(c,18))
                if stage==3:
                    for j in range(0,13,4):
                        a.line(x,y+j,x+3*s,y+j-3,grade(c,30),2)
        return a
    raise ValueError(key)

def projection():
    a=Surface(128,CLEAR)
    for y in range(128):
        for x in range(128):
            u,v=(x-64)/53,(y-64)/53
            r=u*u+v*v
            if r>1:continue
            w=sqrt(1-r)
            lat=sin(20*v)
            lon=sin(10*atan2(u,w))
            relief=sin(11*u-7*v)+sin(23*v)+cos(13*v-9*w)+.36*pattern(x//3,y//3)
            c=(48,145,163) if relief>.5 else (22,70,113)
            a.rows[y][x]=grade(c,20*(-u-v)+r*48)
            if abs(lat)<.1 or abs(lon)<.09:a.rows[y][x]=(100,192,219)
    a.disk(64,64,54,ICE,53)
    for i in range(420):
        u=63*cos(i*pi/210)
        v=15*sin(i*pi/210)-.32*u
        if hypot(u,v)>52 or sin(i*pi/210)>0:a.rect(64+round(u),64+round(v),1,2,WHITE)
    a.disk(107,61,4,GOLD)
    return a

def diagnostic(mode):
    # 128px LCDs. Indicators here are artwork, never simulated gameplay values.
    accent=ICE if mode=="analysis" else (110,197,255)
    def glass(x,y):
        glow=13*exp(-((x-52)**2+(y-51)**2)/2500)
        shine=max(0,1-abs(x+y*.49-34)/27)*8
        return grade(NAVY,glow+shine+(y%2)*2+pattern(x,y))
    a=Surface(128,glass)
    a.rim(3,3,122,122,(26,80,89))
    for i in (4,114):
        for j in (4,122):a.rect(i,j,10,2,accent)
    a.label(9,10,"NW / "+dict(analysis="TARAMA",sky="ROTA",pulse="REVIR",galley="OCAK",radar="RADAR",strata="KAZI",refit="BAKIM")[mode],WHITE)
    for i in range(7):a.rect(90+i*4,10,2,5,accent if i<4 else (42,76,76))
    a.rect(8,20,112,1,(34,110,114))
    if mode in ("pulse","galley","radar","strata","refit"):
        if mode=="pulse":
            for x in range(8,120,7):
                a.rect(x,29,1,69,(28,66,69))
                a.rect(8,x*3//5+26,112,1,(28,66,69))
            for x in (9,63):
                path=[(0,64),(9,64),(13,57),(17,64),(21,64),(25,79),(30,32),(35,86),(39,63),(45,59),(49,64),(54,64)]
                for (i,y),(j,v) in zip(path,path[1:]):a.line(x+i,y,x+j,v,ICE,2)
            a.rect(96,100,17,5,ICE)
            a.rect(102,94,5,17,ICE)
            a.label(10,105,"EKG / A",WHITE)
        elif mode=="galley":
            for x,col in ((34,GOLD),(94,accent)):
                for r in (24,20,15,10):
                    a.disk(x,64,r,col,r-1)
                for i in range(5):a.rect(x-18+i*8,101,5,6,col)
        elif mode=="radar":
            for r in (13,26,39):
                a.disk(64,69,r,(43,124,109),r-1)
            for i in range(40):
                a.line(64,69,64+round(38*cos(i/44)),69-round(38*sin(i/44)),(27,70+i*2,68+i))
            a.line(64,69,87,38,ICE,2)
            a.rect(64,24,1,90,(31,118,100))
            a.rect(19,69,89,1,(31,118,100))
            for x,y in ((77,56),(36,49),(58,96),(86,83)):a.disk(x,y,3,GOLD if x==77 else LIME)
        elif mode=="strata":
            for x in range(9,119):
                for i,c in enumerate((GOLD,(156,99,43),(112,79,67),(72,69,54))):
                    h=round(18+5*sin(x*.091+i)+5*cos(x*.053+i))
                    a.rect(x,105-h-i*16,1,h,c)
            for x in range(10,120,8):a.rect(x,111,1,4,WHITE)
            a.rect(51,27,2,81,WHITE)
            a.rim(47,55,10,9,WHITE)
        else:
            for r in (34,27,16,9):a.disk(49,69,r,ICE,r-1)
            for i in range(8):
                t=i*pi/4
                a.line(48+round(28*cos(t)),68+round(28*sin(t)),48+round(39*cos(t)),68+round(39*sin(t)),GOLD,3)
            for i in range(7):a.rect(95,36+i*10,18,6,(174,150,255) if i<5 else (56,60,94))
        return a
    if mode=="analysis":
        for x in range(10,120,9):
            a.rect(x,28,1,58,(33,65,73))
        for y in range(28,89,10):a.rect(9,y,110,1,(33,65,73))
        for i in range(10,119):
            t=int(4+sum(h*exp(-((i-x)/w)**2) for x,w,h in ((21,2.8,14),(38,2.5,47),(47,2,17),(75,4,29),(93,2,21),(104,3,9)))+2*pattern(i,0))
            a.rect(i,86-t,1,t,(27,115,119))
            a.rect(i,86-t,1,3,ICE)
        a.rect(38,28,1,60,WHITE)
        a.rect(34,27,9,2,GOLD)
        a.label(10,97,"OPT",accent)
        a.label(94,97,"OPT-02",WHITE)
        for i in range(27):a.rect(10+4*i,109,3,5,ICE if i<18 else (41,68,81))
    else:
        for n in range(140):
            a.rect(64+int(55*pattern(n,0)),69+int(45*pattern(n,77)),1,1,grade(WHITE,pattern(n,31)*80-68))
        for r in (18,33,45):
            for i in range(160):
                t=i*pi/80
                a.rect(round(53+r*cos(t)),round(69+r*sin(t)*.58-.20*r*cos(t)),1,1,(56,123,155))
        for x,y,r,col in ((54,68,9,GOLD),(29,55,4,ICE),(85,79,5,WHITE),(71,41,3,accent),(15,91,2,WHITE)):
            a.disk(x,y,r+2,grade(col,-126))
            a.disk(x,y,r,col)
            a.disk(x-1,y-1,r//2,grade(col,70))
        a.rim(78,72,15,15,ICE)
        a.rect(103,33,1,64,(47,96,109))
        for i in range(12):a.rect(107,35+5*i,12 if i%4==0 else 7,2,accent if i%4==0 else (52,121,137))
        a.label(10,109,"TANIK",accent)
        a.label(84,109,"NW / SYS",WHITE)
    return a

def baseplate(key):
    accent,legend={
        "navigation_terminal":(ICE,"NAV"),"mining_terminal":(GOLD,"KAZI"),
        "structure_radar":((132,198,255),"RADAR"),"research_console":(ICE,"LAB"),
        "archive_console":((144,190,255),"ARSIV"),"service":(ICE,"NW"),
    }[key]
    a=steel("carbon")
    a.rim(1,1,62,62,(14,22,29))
    a.rect(2,4,60,55,(115,120,119))
    a.rect(2,5,60,54,(33,39,45))
    for x in (3,52):
        for y in range(6,57):
            for dx in range(9):
                a.rect(x+dx,y,1,1,panel(dx*7,y,METAL["porcelain"]))
        for y in (9,53):a.rect(x+3,y,3,2,(60,64,64))
    a.rect(14,10,36,30,(95,103,109))
    a.rect(15,11,34,29,INK)
    a.rect(17,14,30,21,(12,38,44))
    if key=="service":
        a.rect(14,9,37,34,(54,63,70))
        a.rect(14,10,37,31,(181,176,167))
        a.rect(15,11,35,29,(199,195,183))
        a.bolts(18,14,28,22)
        a.rect(18,22,28,9,INK)
        a.rect(22,25,20,3,(51,159,149))
        a.rect(23,25,18,2,WHITE)
    else:a.label(32-len(legend)*2,19,legend,WHITE)
    if key!="service":a.rect(21,28,22,2,accent)
    for i in range(9):
        a.rect(15+4*i,45,2,8,INK)
        a.rect(16+4*i,46,1,7,(90,96,95))
    return a

def textures():
    for key in METAL:yield key+".png",steel(key).png()
    for key,c in LIGHTS.items():
        yield key+".png",Surface(32,lambda x,y: grade(c,65*exp(-((y-14)/7)**2)-56*exp(-min(x,31-x,y,31-y)/2))).png()
    for key in ("vent","stripes","keys","head","knuckle","back","optical","ore","pipe","mask","ceramic","pot","wheat1","wheat2","wheat3"):
        yield key+".png",plate(key).png()
    yield "projection.png",projection().png()
    for key in ("analysis","sky","pulse","galley","radar","strata","refit"):yield key+".png",diagnostic(key).png()
    for key in (*TERMINALS,"research_console","archive_console","service"):
        yield key+".png",baseplate(key).png()

def matrix_metals():
    """One texture bind for the entire machine, including emissive strips."""
    tiles=[steel(n) for n in ("seal","carbon","alloy","titanium","porcelain","latch","crimson","bronze")]
    tiles.extend(plate(n) for n in ("vent","knuckle","stripes","keys"))
    for c in ((35,226,228),(145,77,249),(255,135,35),(255,49,29)):
        tiles.append(Surface(64,lambda x,y:grade(c,72*exp(-((x-18)/8)**2)+25*sin(y*.06)
                    -86*exp(-min(x,y,63-x,63-y)/5)+pattern(x,y)*5)))
    def sample(x,y):
        tile=tiles[(x//64)+4*(y//64)]
        return tile.rows[y%64*tile.size//64][x%64*tile.size//64]
    return Surface(256,sample).png()
