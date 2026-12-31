"""North-facing WorldEdit stations. No controller NBT, ship IDs or stored energy."""
from pathlib import Path
from deck import Plan,plans
from hardware import layout,schematic

ROOT=Path(__file__).resolve().parents[2]/"structures"

def matrix(kind):
    width=7 if kind=="engine" else 5
    result=Plan(width,5,5,(width//2,0,0))
    for x in range(width):
        for z in range(5):
            for y in range(5):
                if (x,y,z)==(width//2,2,2):
                    result.put(x,y,z,"station_"+kind,facing="north")
                else:
                    result.put(x,y,z,"matrix_plinth" if y==0 else "matrix_shell")
    return result

def lab(key):
    states,index=layout(key)
    result=Plan(3,2,2,(1,0,0))
    for k,i in enumerate(index):
        st=states[i]
        result.put(k%3,k//6,(k//3)%2,st["Name"],**st.get("Properties",{}))
    return result

def compose(*parts,gap=0):
    """Keep each work face level with the service aisle, including the recessed wash tray."""
    width=sum(p.size[0] for p in parts)+gap*(len(parts)-1)
    floor=max(p.anchor[1] for p in parts)
    top=max(p.size[1]-p.anchor[1] for p in parts)
    depth=max(p.size[2] for p in parts)
    out=Plan(width,top+floor,depth,(width//2,floor,-2))
    start=0
    for p in parts:
        for (x,y,z),(key,props) in p.cells.items():
            out.put(start+x,y+floor-p.anchor[1],z,key,**props)
        start+=p.size[0]+gap
    return out

def system(kind):
    plan=Plan(3,3,3,(1,0,-2))
    for x in range(3):
        for z in range(3):
            for y in range(3):
                if (x,y,z)==(1,1,1):
                    plan.put(x,y,z,"system_"+kind,facing="north")
                elif (x,y,z)==(1,1,2) and kind in ("radar","mining"):
                    plan.put(x,y,z,"structure_radar" if kind=="radar" else "mining_terminal")
                else:
                    plan.put(x,y,z,"system_base" if y==0 else "system_shell")
    return plan

def fixtures():
    p=plans()
    fe,engine,warp=(matrix(k) for k in ("fe","engine","warp"))
    # compose moves the clipboard origin two blocks outside the equipment.
    systems={kind:system(kind) for kind in ("arc","shield","gravity","radar","mining")}
    from wall import designs
    from decor import gallery
    import outfit
    return dict(dekor=gallery(),dekor2=outfit.gallery(),**designs(),**systems,systems=compose(*systems.values(),gap=1),mx_fe=compose(fe),mx_motor=compose(engine),mx_warp=compose(warp),
                mx_set=compose(fe,engine,warp,gap=1),
                food=compose(p["galley"],p["nursery"],gap=1),
                care=compose(p["wash"],p["infirmary"],gap=1),
                lab=compose(lab("sample_scanner"),lab("refit_arm"),p["archive"]))

def verify():
    for name,p in fixtures().items():
        target=ROOT/"nw_kit"/("nw_"+name+".schem")
        assert target.read_bytes()==p.schem(),target
        for pos,(block,props) in p.cells.items():
            assert not block.endswith("_room_controller") and not block.endswith("matrix_bank"),pos
        print(target.name,p.size,p.anchor,len(p.cells))
    for name,p in plans().items():
        assert (ROOT/"nw_deck"/("nw_"+name+".schem")).read_bytes()==p.schem(),name
    for head in ("sample_scanner","refit_arm"):
        assert (ROOT/"nw_lab"/("nw_"+head+".schem")).read_bytes()==schematic(head),head

if __name__=="__main__":
    import sys
    if "--write" in sys.argv:
        dst=ROOT/"nw_kit"
        dst.mkdir(exist_ok=True)
        for name,p in fixtures().items():
            (dst/("nw_"+name+".schem")).write_bytes(p.schem())
    verify()
