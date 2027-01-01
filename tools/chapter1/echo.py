"""Regenerate survey worlds and the Pufferfish expedition branch. No save data."""
import json
from pathlib import Path
DATA = Path(__file__).resolve().parents[2] / "kubejs/data"
SKILLS = "newworldcore/puffish_skills"
CAT = SKILLS + "/categories/sefer"
def emit(path, value):
    dest = DATA / (path + ".json")
    dest.parent.mkdir(parents=True,exist_ok=True)
    dest.write_text(json.dumps(value,ensure_ascii=False,indent=2)+"\n",encoding="utf8",newline="\n")

# Dry land is preferred. Only empty air may receive the fallback landing pad.
for name, biome in [
    ("koz","badlands"), ("kiragi","frozen_peaks"), ("arsiv","desert"),
    ("yarik","stony_peaks"), ("yanki","mushroom_fields")
]:
    emit(("ikincievren" if name=="yanki" else "sefer")+"/dimension/"+name,{
        "type":"minecraft:overworld",
        "generator":{"type":"minecraft:noise","settings":"minecraft:overworld",
                     "biome_source":{"type":"minecraft:fixed","biome":"minecraft:"+biome}}})

from skills import PAGES, generate
emit(SKILLS+"/config",{"version":3,"categories":["sefer",*PAGES]})
def icon(name):
    return {"type":"item","data":{"item":"minecraft:"+name}}
emit(CAT+"/category",{"title":"Sefer • Kayıp Mürettebat","unlocked_by_default":True,
    "icon":icon("compass"), "background":{"texture":"minecraft:textures/block/deepslate_tiles.png",
                                          "width":16,"height":16,"position":"tile"}})
tree=[
 ("pulse","Nabız","Yaşam desteğine 5 dakika ekler. Kapasite 20 dakikaya çıkar.","clock",0,0,None),
 ("air","Çift filtre","Yaşam desteğine 5 dakika ekler. Kapasite 25 dakikaya çıkar.","glass_bottle",-50,-36,"pulse"),
 ("tank","Kapalı devre","Yaşam desteğine 5 dakika ekler. En yüksek kapasite 30 dakikadır.","bucket",-100,-72,"air"),
 ("charge","Hızlı dolum","Gemide tam dolum süresini 60 saniyeden 30 saniyeye indirir.","redstone",50,-36,"pulse"),
 ("field","Jeofizik","Numune için gereken uzaklığı 96 bloktan 48 bloğa indirir.","spyglass",100,-72,"charge"),
 ("focus","Odak","Sahada son 60 saniye karanlıkta görürsün.","glow_berries",0,52,"pulse"),
 ("echo","Yankı okuması","Bir numune alırken ikinci bir örnek saklarsın.","amethyst_shard",0,104,"focus")
]
emit(CAT+"/skills",{k:{"definition":k,"x":x,"y":y,"root":parent is None} for k,_,_,_,x,y,parent in tree})
emit(CAT+"/definitions",{k:{"title":title,"description":desc,"icon":icon(texture),"size":1.25,
    "frame":{"type":"advancement","data":{"frame":"goal" if parent is None else "task"}},"rewards":[]}
    for k,title,desc,texture,_,_,parent in tree})
emit(CAT+"/connections",{"normal":{"bidirectional":[[parent,k] for k,_,_,_,_,_,parent in tree if parent]}})

generate(emit,icon)
