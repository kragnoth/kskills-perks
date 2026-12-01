#!/usr/bin/env python3
"""Writes the ponder schematics (vanilla structure .nbt, gzipped) for client/ponder/*Scenes.java into
src/main/resources/assets/kskills_perks/ponder/. Each schematic is the scene's STARTING state; the scene's
setBlock calls change it as it plays. y=0 is the base plate. Re-run after editing; no dependencies."""
import gzip, struct
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/kskills_perks/ponder"
DATA_VERSION = 3955  # 1.21.1
FLOOR = "minecraft:smooth_stone"
T = "thaumaturge:"

# --- minimal NBT writer: values are (tag_id, payload)
def _s(s): b = s.encode("utf-8"); return struct.pack(">H", len(b)) + b
def enc(tag, v):
    if tag == 3: return struct.pack(">i", v)
    if tag == 8: return _s(v)
    if tag == 9:
        et, items = v
        return struct.pack(">bi", et if items else 0, len(items)) + b"".join(enc(et, x) for x in items)
    if tag == 10: return b"".join(struct.pack(">b", t) + _s(k) + enc(t, x) for k, (t, x) in v.items()) + b"\x00"
    raise ValueError(tag)
I = lambda v: (3, v); S = lambda v: (8, v); C = lambda d: (10, d)
def L(et, items): return (9, (et, items))

def schematic(size, blocks):
    """blocks: {(x,y,z): (name, {prop: val})}"""
    pal, idx, out = [], {}, []
    for pos in sorted(blocks, key=lambda p: (p[1], p[2], p[0])):
        name, props = blocks[pos]
        k = (name, tuple(sorted(props.items())))
        if k not in idx:
            idx[k] = len(pal)
            e = {"Name": S(name)}
            if props: e["Properties"] = C({a: S(str(b)) for a, b in props.items()})
            pal.append(e)
        out.append({"pos": L(3, list(pos)), "state": I(idx[k])})
    root = {"DataVersion": I(DATA_VERSION), "size": L(3, list(size)), "palette": L(10, pal),
            "blocks": L(10, out), "entities": L(10, [])}
    return gzip.compress(struct.pack(">b", 10) + _s("") + enc(10, root))

def floor(n, extra=None):
    b = {(x, 0, z): (FLOOR, {}) for x in range(n) for z in range(n)}
    b.update(extra or {})
    return b

def write(name, size, blocks):
    p = OUT / f"{name}.nbt"; p.parent.mkdir(parents=True, exist_ok=True); p.write_bytes(schematic(size, blocks))
    print(p.relative_to(OUT.parents[3]), len(blocks), "blocks")

def main():
    write("thaumaturge/salis_mundus", (7, 3, 7), floor(7, {
        (1, 1, 3): ("minecraft:bookshelf", {}), (3, 1, 3): ("minecraft:crafting_table", {}), (5, 1, 3): ("minecraft:cauldron", {})}))
    write("thaumaturge/research_table", (5, 3, 5), floor(5, {
        (2, 1, 2): (T + "table_wood", {}), (3, 1, 2): (T + "table_wood", {})}))
    write("thaumaturge/crucible", (5, 4, 5), floor(5, {
        (2, 0, 2): ("minecraft:lava", {"level": "0"}), (2, 1, 2): (T + "crucible", {})}))
    alt = {(3, 1, 3): (T + "pedestal_arcane", {}), (3, 3, 3): (T + "infusion_matrix", {})}
    for x, z in ((2, 2), (4, 2), (2, 4), (4, 4)):
        alt[(x, 1, z)] = (T + "stone_arcane", {}); alt[(x, 2, z)] = (T + "stone_arcane", {})
    for x, z in ((3, 0), (3, 6), (0, 3), (6, 3), (1, 1), (5, 1), (1, 5), (5, 5)):
        alt[(x, 1, z)] = (T + "pedestal_arcane", {})
    write("thaumaturge/infusion_altar", (7, 5, 7), floor(7, alt))
    write("thaumaturge/essentia_smelter", (5, 5, 5), floor(5, {
        (2, 1, 2): (T + "smelter_basic", {"facing": "south", "lit": "false"}),
        (2, 2, 2): (T + "alembic", {}), (2, 3, 2): (T + "alembic", {})}))

if __name__ == "__main__":
    main()
