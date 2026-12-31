"""Köprü ekranları. A single tile wide wall, anchored two blocks ahead of the player."""
from industrial import Tool
from deck import Plan

PANELS={
    "wall_ship":("Gemi durum paneli","Ship status panel"),
    "wall_nav":("Seyir paneli","Navigation panel"),
    "wall_mine":("Kazı paneli","Excavation panel"),
    "wall_glass":("Ekran camı","Display glass"),
    "deck_stairs":("Güverte merdiveni","Deck stairs"),
    "deck_slope":("Eğimli güverte desteği","Sloping deck brace"),
    "strip_light":("Şerit aydınlatma","Strip light")
}
def panel(key):
    t=Tool()
    b=t.box
    if key=="deck_slope":
        # The bright trim follows a continuous 45 degree face. Eight steps match collision.
        for i in range(8):
            b("carbon",0,0,i*2,16,i*2+2,2*i+2,side="alloy",only=("west","east"))
        b("carbon",0,0,0,16,16,16,only=("south","down"))
        for x,X,mat in ((0,1,"titanium"),(1,2,"seal"),(2,2.5,"aqua"),(2.5,13.5,"carbon"),
                        (13.5,14,"aqua"),(14,15,"seal"),(15,16,"titanium")):
            b(mat,x,8-8*2**.5,8,X,8+8*2**.5,8.1,turn=("x",45,8,8,8),only=("north",))
    elif key=="strip_light":
        for a,c,m in ((0,2,"carbon"),(2,3,"titanium"),(3,4,"seal"),(4,5,"aqua"),(5,11,"white"),(11,12,"aqua"),(12,13,"seal"),(13,14,"titanium"),(14,16,"carbon")):
            b(m,a,0,0,c,16,16)
        for face in ("east","west"):
            for e in t.parts:
                e["faces"].pop(face,None)
        for a,c,m in ((0,3,"carbon"),(3,4,"seal"),(4,5,"aqua"),(5,11,"white"),(11,12,"aqua"),(12,13,"seal"),(13,16,"carbon")):
            b(m,0,0,a,16,16,c,only=("east","west"))
    elif key=="wall_glass":
        b("seal",0,0,0,16,16,16)
    else:
        b("carbon",0,0,.6,16,16,16)
        b("seal",0,0,.05,16,16,.6)
        tone,face={"wall_ship":("aqua","pulse"),"wall_nav":("blue","radar"),"wall_mine":("heat","strata")}[key]
        b("carbon",1,1,.01,15,15,.5,front=face)
        # Put the bezel at the face and keep space for the rendered pane.
        for x in (1,13):b(tone,x,1,0,x+2,1.5,.3)
    return t.finish()

def build_panels(save,art,data):
    for key in PANELS:
        model="newworldcore:block/"+key
        if key=="deck_stairs":
            variants={}
            for orient in ("","_inner","_outer"):
                save(art/"models/block"/(key+orient+".json"),
                     dict(parent="minecraft:block/"+(orient[1:]+"_" if orient else "")+"stairs",
                          textures={k:"newworldcore:block/industrial/"+v for k,v in
                                    dict(side="carbon",bottom="seal",top="alloy").items()}))
            for i,f in enumerate(("east","south","west","north")):
                for half in ("bottom","top"):
                    for s in ("straight","inner_left","inner_right","outer_left","outer_right"):
                        suffix="" if s=="straight" else "_"+s.split("_")[0]
                        turn=i-(s.endswith("left"))+(half=="top" and bool(suffix))
                        variants[f"facing={f},half={half},shape={s}"]=dict(
                            model=model+suffix,y=(turn*90)%360,x=180 if half=="top" else 0,uvlock=True)
        elif key=="deck_slope":
            variants={f"facing={f},half={h}":dict(model=model,x=180*n,y=(90*i+180*n)%360)
                      for i,f in enumerate(("north","east","south","west"))
                      for n,h in enumerate(("bottom","top"))}
        elif key=="strip_light":
            variants={"axis=y":{"model":model},"axis=z":{"model":model,"x":90},
                      "axis=x":{"model":model,"x":90,"y":90}}
        elif key=="wall_glass":variants={"":{"model":model}}
        else:variants={"facing="+f:{"model":model,"y":i*90} for i,f in enumerate(("north","east","south","west"))}
        save(art/"blockstates"/(key+".json"),dict(variants=variants))
        if key!="deck_stairs":save(art/"models/block"/(key+".json"),panel(key))
        save(art/"models/item"/(key+".json"),dict(parent=model))
        save(data/"loot_table/blocks"/(key+".json"),dict(type="minecraft:block",pools=[
            dict(rolls=1,conditions=[dict(condition="minecraft:survives_explosion")],
                 entries=[dict(type="minecraft:item",name="newworldcore:"+key)])]))

def wall(key,width,height):
    plan=Plan(width,height,1,(width//2,0,-2))
    for x in range(width):
        for y in range(height):
            if x==width//2 and y==0:plan.put(x,y,0,key,facing="north")
            else:plan.put(x,y,0,"wall_glass")
    return plan

def designs():
    from shipkit import compose
    lights=Plan(7,1,1,(3,0,-2))
    for x in range(7):lights.put(x,0,0,"strip_light",axis="x")
    ship=wall("wall_ship",7,6)
    nav=wall("wall_nav",5,4)
    mine=wall("wall_mine",5,4)
    walls=compose(nav,ship,mine,gap=1)
    demo=Plan(21,8,3,(10,0,-2))
    for (x,y,z),(k,props) in walls.cells.items():
        demo.put(x+1,y+1+(abs(x-9)>3),2,k,**props)
    for x in range(21):
        demo.put(x,0,2,"deck_stairs",facing="south",half="bottom",shape="straight",waterlogged="false")
        demo.put(x,0,1,"deck_slope",facing="north",half="bottom")
        if 7<=x<=13:
            demo.put(x,7,2,"strip_light",axis="x")
        elif x in (0,6,14,20):
            for y in range(1,7):
                demo.put(x,y,2,"strip_light",axis="y")
            demo.put(x,6,1,"deck_slope",facing="north",half="top")
        else:
            for y in (1,6):demo.put(x,y,2,"strip_light",axis="x")
    return dict(wall_ship=ship,wall_nav=nav,wall_mine=mine,walls=walls,lights=lights,bridge_demo=demo)
