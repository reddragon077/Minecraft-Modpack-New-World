"""Check pack-specific recipe overlays, then compare them with a ChapterAudit export."""
import argparse
from collections import Counter
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
DATA = ROOT / "kubejs" / "data"
NAMESPACES = ("aeallpattern", "scguns", "justenoughbreeding", "emijeicompat")


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def rows(path):
    return dict(row.split("\t") for row in path.read_text(encoding="utf-8").splitlines())


def check(export):
    settings = read(ROOT / "config/immersive_portals.json")
    assert settings["enableWarning"] and settings["indirectLoadingRadiusCap"] == 6
    assert set(settings["disabledWarnings"]) == {"entityculling", "many_mods"}
    active, optional, book = {}, set(), {}
    required_tags = {"c:tools", "immersiveengineering:toolbox/tools"}
    for ns in NAMESPACES:
        base = DATA / ns / "recipe"
        for path in base.rglob("*.json"):
            key = ns + ":" + path.relative_to(base).with_suffix("").as_posix()
            data = read(path)
            serializer = data["type"]
            conditions = data.get("neoforge:conditions", [])
            exists = {p["item"] for p in conditions if p["type"] == "neoforge:item_exists"}
            for field in ("input", "main_input", "item_input", "extra_input"):
                if "tag" in data.get(field, {}):
                    required_tags.add(data[field]["tag"])
            for ingredient in data.get("inputs", []) + list(data.get("key", {}).values()):
                if "tag" in ingredient:
                    required_tags.add(ingredient["tag"])
            if ns == "emijeicompat":
                target = data["output"]["id"]
                assert target in exists and "conditions" not in data, key
                assert any(p.get("modid") == target.split(":")[0] for p in conditions), key
                optional.add(key)
            elif key == "scguns:anthralite/anthralite_knife_smithing":
                assert exists == {data["base"]["item"], data["result"]["id"]}, key
                assert exists == {"farmersdelight:iron_knife","scguns:anthralite_knife"}
                assert serializer == "minecraft:smithing_transform"
                active[key] = serializer
            elif serializer.startswith("minecraft:crafting_"):
                assert data["category"] in {"misc", "equipment"}, key
                book[key] = serializer
            else:
                active[key] = serializer
                if serializer.startswith("scguns:"):
                    assert data["ingredients"][1] == {"item": "ars_nouveau:experience_gem"}
                    assert exists == {"ars_nouveau:experience_gem"}
                if serializer.startswith("mekanism:"):
                    assert data["output"]["count"] > 0 and "id" in data["output"], key
                    if "chemical_input" in data:
                        assert data["per_tick_usage"] and data["chemical_input"]["chemical"], key
                if serializer == "immersiveengineering:crusher":
                    assert data["result"]["count"] > 0 and "id" in data["result"], key
    assert len(optional) == 14 and len(book) == 23
    assert Counter(t.split(":")[0] for t in active.values()) == {
        "mekanism": 15, "immersiveengineering": 7, "scguns": 2, "justenoughbreeding": 6, "minecraft": 1
    }
    if export:
        types = rows(export / "recipe-types.tsv")
        tags = rows(export / "item-tags.tsv")
        for key, serializer in {**active, **book}.items():
            assert types.get(key) == serializer, (key, serializer, types.get(key))
        assert optional.isdisjoint(types), sorted(optional.intersection(types))
        for tag in sorted(required_tags):
            assert int(tags.get(tag, "0")) > 0, tag
    print("31 active, 14 optional, 23 book categories" + (" verified in game" if export else " checked on disk"))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--export", type=Path)
    check(parser.parse_args().export)
