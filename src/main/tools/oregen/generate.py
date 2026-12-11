#!/usr/bin/env python3
"""Generates the ore datapack JSON under resources/oregen/data from ores.toml.

  python3 tools/oregen/generate.py [--check | --report [--samples=N]]
    --check   list what would change, write nothing
    --report  simulate each cluster tier and print ore blocks per cluster and per chunk, next to vanilla
Files whose parsed content already matches are left alone. Needs Python 3.11+ (tomllib). Writes the 26.3 format
(worldgen/feature, no "config" wrapper).
"""
import json
import re
import sys
import tomllib
from pathlib import Path

HERE = Path(__file__).resolve().parent
DATA = HERE.parent.parent / "resources" / "oregen" / "data"
NS = "karehardsurvival"


def height_value(v):
    if isinstance(v, int):
        return {"absolute": v}
    m = re.fullmatch(r"(bottom|top)([+-]\d+)?", v)
    if not m:
        sys.exit(f"bad height value {v!r}: use a number, 'bottom+N' or 'top-N'")
    offset = abs(int(m.group(2) or 0))
    return {"above_bottom": offset} if m.group(1) == "bottom" else {"below_top": offset}


def blob(ore, size):
    def target(block, tag):
        return {"state": block, "target": {"predicate_type": "minecraft:tag_match", "tag": tag}}

    return {
        "type": "minecraft:ore",
        "discard_chance_on_air_exposure": ore.get("discard_on_air", 0.0),
        "size": size,
        "targets": [
            target(ore["stone"], "minecraft:stone_ore_replaceables"),
            target(ore["deepslate"], "minecraft:deepslate_ore_replaceables"),
        ],
    }


def spread(n):
    return {"type": "minecraft:uniform", "max_inclusive": n, "min_inclusive": -n}


def cluster(ore_id, tier):
    blobs = [{"feature": f"{NS}:{ore_id}_{tier['name']}", "placement": []}]
    for xz, y in tier.get("offsets", []):
        blobs.append({
            "feature": f"{NS}:{ore_id}_{tier['name']}",
            "placement": [{"type": "minecraft:offset", "x": spread(xz), "y": spread(y), "z": spread(xz)}],
        })
    return {"type": "minecraft:sequence", "features": blobs}


def selector(ore_id, tiers):
    return {
        "type": "minecraft:weighted_random_selector",
        "features": [
            {"data": {"feature": f"{NS}:{ore_id}_cluster_{t['name']}", "placement": []}, "weight": t["weight"]}
            for t in tiers
        ],
    }


def placed(ore_id, place):
    h = place["height"]
    return {
        "feature": f"{NS}:{ore_id}_cluster",
        "placement": [
            {"type": "minecraft:count", "count": place["count"]},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {
                "type": f"minecraft:{h['type']}",
                "min_inclusive": height_value(h["min"]),
                "max_inclusive": height_value(h["max"]),
            }},
            {"type": "minecraft:biome"},
        ],
    }


def report(table, samples):
    sys.path.insert(0, str(HERE))
    import blobsim

    for ore_id, ore in table.items():
        tiers = [{"name": name, **t} for name, t in ore["tiers"].items()]
        vanilla = ore.get("vanilla", [])
        sizes = sorted({t["size"] for t in tiers} | {v["size"] for v in vanilla})
        by_size = blobsim.blob_samples(sizes, max(samples, 400))
        results = blobsim.cluster_samples([(t["size"], t.get("offsets", [])) for t in tiers], samples)
        total_weight = sum(t["weight"] for t in tiers)

        print(ore_id)
        per_attempt = 0.0
        for t, counts in zip(tiers, results):
            s = blobsim.summary(counts)
            per_attempt += t["weight"] / total_weight * s["mean"]
            offsets = t.get("offsets", [])
            blobs = 1 + len(offsets)
            blob_mean = blobsim.summary(by_size[t["size"]])["mean"]
            lost = 1 - s["mean"] / (blobs * blob_mean) if blob_mean else 0.0
            width, height = blobsim.blob_box(t["size"])
            width += 2 * max((o[0] for o in offsets), default=0)
            height += 2 * max((o[1] for o in offsets), default=0)
            print(f"  {t['name']:<7} size {t['size']:>2} x {blobs} blobs, weight {t['weight']:>3}"
                  f" -> {s['mean']:6.1f} blocks (p10 {s['p10']}, p90 {s['p90']}), {lost:.0%} lost to overlap,"
                  f" box {width}x{height}x{width}")
        attempts = sum(p["count"] for p in ore["place"])
        for p in ore["place"]:
            print(f"  {p['feature']}: {p['count']} attempts x {per_attempt:.0f} blocks = about {p['count'] * per_attempt:.0f} blocks/chunk")
        print(f"  all placements together: about {attempts * per_attempt:.0f} blocks/chunk")

        if vanilla:
            total = 0.0
            for v in vanilla:
                blocks = v["count"] * blobsim.summary(by_size[v["size"]])["mean"]
                total += blocks
                print(f"  vanilla {v['feature']}: {v['count']} attempts x size {v['size']} = about {blocks:.0f} blocks/chunk")
            print(f"  vanilla together: about {total:.0f} blocks/chunk")
        print()
    print("Figures assume every blob lands fully in ore-replaceable rock, so real chunks come out lower (caves, "
          "air, non-rock). Count ore in a fresh world for the real thing.")


def main():
    check = "--check" in sys.argv
    with open(HERE / "ores.toml", "rb") as f:
        table = tomllib.load(f)

    if "--report" in sys.argv:
        samples = next((int(a.split("=")[1]) for a in sys.argv if a.startswith("--samples=")), 400)
        report(table, samples)
        return

    outputs = {}
    for ore_id, ore in table.items():
        tiers = [{"name": name, **t} for name, t in ore["tiers"].items()]
        cfg = DATA / NS / "worldgen" / "feature"
        for t in tiers:
            outputs[cfg / f"{ore_id}_{t['name']}.json"] = blob(ore, t["size"])
            outputs[cfg / f"{ore_id}_cluster_{t['name']}.json"] = cluster(ore_id, t)
        outputs[cfg / f"{ore_id}_cluster.json"] = selector(ore_id, tiers)
        for place in ore["place"]:
            outputs[DATA / "minecraft" / "worldgen" / "placed_feature" / f"{place['feature']}.json"] = placed(ore_id, place)

    created = updated = unchanged = 0
    for path, obj in sorted(outputs.items()):
        rel = path.relative_to(DATA.parent.parent.parent)
        if path.exists():
            if json.loads(path.read_text()) == obj:
                unchanged += 1
                continue
            updated += 1
            verb = "would update" if check else "updated"
        else:
            created += 1
            verb = "would create" if check else "created"
        print(f"{verb}  {rel}")
        if not check:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(json.dumps(obj, indent=2) + "\n")
    print(f"{created} created, {updated} updated, {unchanged} unchanged")


if __name__ == "__main__":
    main()
