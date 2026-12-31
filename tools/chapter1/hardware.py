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


GEAR = {
    # socket, Turkish, English, use (TR/EN)
    "carbon_filter": ("nw_air","Karbon filtresi","Carbon filter","Solunum • Köz gazı 60 sn, sporlar 120 sn","Breathing • 60 s of Ember gas or 120 s of spores"),
    "thermal_liner": ("nw_climate","Isıl astar","Thermal liner","İklim • Sıcak ve soğuk yükünü dengeler","Climate • Stabilizes heat and cold"),
    "gravity_anchor": ("nw_field","Çekim çapası","Gravity anchor","Saha • Normal çekimden sapmayı yarılar","Field • Halves the deviation from 1 g"),
    "pressure_filter": ("nw_air","Basınçlı filtre","Pressure filter","Solunum • Gaz, buhar ve sporlar için 300 sn","Breathing • 300 s of gas, steam or spore filtration"),
    "dose_meter": ("nw_sensor","Doz ölçer","Dosimeter","Sensör • N → Sefer → Çevre ile ölçüm yap","Sensor • N → Voyage → Environment for readings"),
    "inertial_frame": ("nw_field","Atalet kafesi","Inertial frame","Saha • 1 g ve ışınım tozuna karşı yalıtım","Field • 1 g and fallout insulation"),
}
SOCKETS = {"nw_air":("Solunum","Breathing"),"nw_climate":("İklim","Climate"),
           "nw_field":("Saha","Field"),"nw_sensor":("Sensör","Sensor"),"nw_water":("Su","Water")}

def slot_items(key):
    return ["field_canteen"] if key=="nw_water" else [k for k,v in GEAR.items() if v[0]==key]

GALLEY={
    "bridge_sandwich":("Köprü Sandviçi","Bridge Sandwich"),
    "watch_stew":("Nöbetçi Güveci","Watchkeeper's Stew"),
    "hydro_salad":("Hidroponik Salata","Hydroponic Salad"),
    "crew_breakfast":("Mürettebat Kahvaltısı","Crew Breakfast"),
    "nursery_soup":("Fidanlık Çorbası","Nursery Soup"),
    "vitamin_mix":("Vitamin Konsantresi","Vitamin Concentrate"),
    "trail_bar":("Enerji Barı","Trail Bar"),
    "field_ration":("Sefer Kumanyası","Field Ration"),
    "soy_bean":("Soya Fasulyesi","Soybean"),
    "cultured_protein":("Kültür Proteini","Cultured Protein"),
    "nano_meal":("Nano Besin Kapsülü","Nano Meal Capsule")
}

def equipment(save,art,data):
    save(data/"curios/entities/expedition.json",dict(entities=["minecraft:player"],slots=list(SOCKETS)))
    for i,key in enumerate(SOCKETS):
        items=slot_items(key)
        save(data/"curios/slots"/(key+".json"),dict(size=1,operation="SET",order=950+i,
            icon="newworldcore:item/"+items[0],add_cosmetic=False,use_native_gui=True,render_toggle=False))
        save(Path("data/curios/tags/item")/(key+".json"),dict(values=["newworldcore:"+k for k in items]))
    save(art/"models/item/field_canteen.json",dict(parent="minecraft:item/generated",textures=dict(layer0="newworldcore:item/field_canteen")))
    save(data/"recipe/field_canteen.json",dict(type="minecraft:crafting_shaped",category="equipment",
        pattern=[" S","LL"],key=dict(S=dict(item="minecraft:string"),L=dict(item="minecraft:leather")),
        result=dict(id="newworldcore:field_canteen",count=1)))
    for key in GEAR:
        save(art/"models/item"/(key+".json"),dict(parent="minecraft:item/generated",textures=dict(layer0="newworldcore:item/"+key)))
        save(data/"advancement/chapter1"/(key+".json"),dict(criteria=dict(verified=dict(trigger="minecraft:impossible"))))

def labels(actual,i):
    actual["key.newworldcore.drink"]=("Mataradan iç","Drink from canteen")[i]
    actual["item.newworldcore.field_canteen"]=("Sefer matarası","Field canteen")[i]
    actual["item.newworldcore.field_canteen.hint"]=("Su yuvasına tak veya elde iç. Gemide Shift + sağ tıkla doldur.","Equip in Water or drink by hand. Sneak and use aboard to refill.")[i]
    for key,pair in {
        "issue":("Tanık • Dolu matara verildi. N → Sefer → Beslenme","Witness • Full canteen issued. N → Voyage → Nutrition"),
        "sips":("İçme suyu • %s / 4 yudum","Water • %s / 4 sips"),
        "crew":("Önce mürettebata katıl.","Join the crew first."),
        "missing":("Matarayı Su yuvasına tak veya eline al.","Equip a canteen in Water or hold it."),
        "aboard":("Dolum için gemiye dön.","Return to the ship to refill."),
        "full":("Matara zaten dolu.","Canteen is full."),
        "empty":("Matara boş. Gemide doldur veya su şişesi iç.","Empty. Refill aboard or drink bottled water."),
        "hydrated":("Su seviyen tam.","Already hydrated."),
        "filled":("Matara doldu • 4 yudum","Refilled • 4 sips"),
        "drank":("Bir yudum içtin.","Took a sip."),
        "warn35":("Tanık • Su azalıyor. Mataranı kontrol et.","Witness • Check your water supply."),
        "warn15":("Tanık • Su iç veya gemiye dön.","Witness • Drink or return to ship."),
        "warn0":("Tanık • Su tükendi. Sefer süresi hızla azalıyor.","Witness • Dehydrated. Life support drains faster."),
    }.items():actual["nano.newworldcore."+key]=pair[i]
    for k,v in SOCKETS.items():actual["curios.identifier."+k]=v[i]
    for k,v in GEAR.items():
        actual["item.newworldcore."+k]=v[1+i]
        actual["item.newworldcore."+k+".hint"]=v[3+i]
    actual["field.newworldcore.lab"]=("Laboratuvar → Çevre • %s","Laboratory → Environment • %s")[i]
    actual["field.newworldcore.left"]=("Kalan filtre • %s / %s","Filter left • %s / %s")[i]

def build(root):
    def save(path,value):
        target=root/path
        target.parent.mkdir(exist_ok=True,parents=True)
        if isinstance(value,bytes):target.write_bytes(value)
        else:target.write_text(json.dumps(value,ensure_ascii=False,indent=2)+"\n",encoding="utf8",newline="\n")
    art=Path("assets/newworldcore")
    data=Path("data/newworldcore")
    equipment(save,art,data)
    for key in GALLEY:
        save(art/"models/item"/(key+".json"),dict(parent="minecraft:item/generated",textures=dict(layer0="newworldcore:item/"+key)))
    # Same base plate for every tier. The bridge renderer supplies removable equipment.
    save(art/"blockstates/matrix_bank.json",{"variants":{"":{"model":"newworldcore:block/matrix_bank"}}})
    save(art/"models/block/matrix_bank.json",{"parent":"minecraft:block/cube_all",
        "textures":{"all":"newworldcore:block/industrial/carbon"}})
    # WorldEdit fixtures use one render anchor, a solid footing and an invisible hit envelope.
    for name in ("station_fe","station_warp","station_engine","matrix_shell","matrix_plinth",
                 "system_arc","system_shield","system_gravity","system_radar","system_mining","system_shell","system_base"):
        save(art/"blockstates"/(name+".json"),{"variants":{"":{"model":"newworldcore:block/matrix_bank"}}})
    for name in industrial.TERMINALS:
        save(art/"models/block"/(name+".json"), industrial.terminal(name))
    from wall import PANELS,build_panels
    build_panels(save,art,data)
    from decor import NAMES as DECOR, build_decor
    build_decor(save,art,data)
    fittings={**NAMES,**deck.NAMES}
    for i,loc in enumerate(["tr_tr","en_us"]):
        path=art/"lang"/(loc+".json")
        actual=json.loads((root/path).read_bytes())
        actual.update({"item.newworldcore."+k:v[i] for k,v in GALLEY.items()})
        labels(actual,i)
        actual.update({"block.newworldcore."+k:v[i] for k,v in fittings.items()})
        for k,tr,en in (("arc","Ark reaktörü","Arc reactor"),("shield","Kalkan jeneratörü","Shield generator"),
                        ("gravity","Yer çekimi düzenleyici","Gravity regulator"),("radar","Yapı radarı","Structure radar"),
                        ("mining","Madencilik","Mining"),("base","Sistem tabanı","System base"),("shell","Sistem kasası","System housing")):
            actual["block.newworldcore.system_"+k]=(tr,en)[i]
        actual.update({"block.newworldcore."+k:v[i] for k,v in {**PANELS,**DECOR}.items()})
        actual["decor.newworldcore.helm"]=("Sağ tık • Köprü konsolu. TARDIS konsolunu gemide tut.","Right-click for helm. Keep the TARDIS console aboard.")[i]
        actual["decor.newworldcore.shape"]=("Boş elle Shift + sağ tık • Banko şeklini değiştir.","Sneak and right-click empty-handed to change the shape.")[i]
        actual["decor.newworldcore.auto"]=("Gemiye bağlı","Following ship")[i]
        actual["decor.newworldcore.fixed"]=("Sabit görünüm %s","Fixed display %s")[i]
        actual["wall.newworldcore.assemble"]=("Alt ortadaki paneli ekran camıyla çevrele. En küçük ölçü 3 × 2.","Put a panel at the bottom centre and fill with display glass. Minimum 3 × 2.")[i]
        actual["wall.newworldcore.owner"]=("Panel kendi geminde çalışır.","Use this panel aboard your own ship.")[i]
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
    for name in (*fittings,*PANELS,*DECOR):
        if "newworldcore:"+name not in mining["values"]:
            mining["values"].append("newworldcore:"+name)
    save(tag,mining)
    save(Path("data/minecraft/tags/block/climbable.json"),dict(replace=False,values=["newworldcore:decor_ladder"]))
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
