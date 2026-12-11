#!/usr/bin/env python3
"""Simulates vanilla's ore blob generator (OreFeature) to answer "how many blocks does size N really place?".

  python3 blobsim.py validate [samples]      compare simulated maxima with the measured table below
  python3 blobsim.py table [max_size] [n]    mean / p10 / p50 / p90 / max blocks for sizes 0..max_size

A blob is a chain of overlapping spheres along a random line; a block counts if its centre is inside any sphere.
Every block is assumed to be valid rock (no caves, no discard), so figures are ceilings for a real chunk.
"""
import math
import random
import sys
from multiprocessing import Pool

# Maximum blocks a single blob of each size can place, measured in game. The source listed "16" twice; the second
# is read as 17. 21 was corrected from 50 to 60.
MEASURED_MAX = {0: 0, 1: 0, 2: 0, 3: 4, 4: 5, 5: 8, 6: 9, 7: 10, 8: 10, 9: 13, 10: 16, 11: 17, 12: 23, 13: 24,
                14: 24, 15: 29, 16: 32, 17: 37, 18: 46, 19: 52, 20: 52, 21: 60, 22: 68, 23: 68,
                25: 82, 30: 128, 35: 190, 64: 864}


def max_radius(size):
    """Largest sphere radius a blob of this size can contain (vanilla's own bound)."""
    return math.ceil((size / 16.0 * 2.0 + 1.0) / 2.0)


def blob_box(size):
    """Horizontal and vertical extent of the box vanilla reserves for one blob: (width, height)."""
    g = size / 8.0
    i = max_radius(size)
    return 2 * (math.ceil(g) + i), 2 * (2 + i)


def blob_blocks(size, rng, dx=0, dy=0, dz=0):
    """Block coordinates one blob of this size would fill, with its origin at (dx, dy, dz)."""
    if size <= 0:
        return set()
    f = rng.random() * math.pi
    g = size / 8.0
    i = max_radius(size)
    min_x, max_x = math.sin(f) * g, -math.sin(f) * g
    min_z, max_z = math.cos(f) * g, -math.cos(f) * g
    min_y = rng.randrange(3) - 2
    max_y = rng.randrange(3) - 2
    bx, by, bz = -math.ceil(g) - i, -2 - i, -math.ceil(g) - i

    spheres = []
    for n in range(size):
        t = n / size
        h = rng.random() * size / 16.0
        spheres.append([min_x + (max_x - min_x) * t,
                        min_y + (max_y - min_y) * t,
                        min_z + (max_z - min_z) * t,
                        ((math.sin(math.pi * t) + 1.0) * h + 1.0) / 2.0])

    for a in range(size - 1):
        if spheres[a][3] <= 0:
            continue
        for b in range(a + 1, size):
            if spheres[b][3] <= 0:
                continue
            ex = spheres[a][0] - spheres[b][0]
            ey = spheres[a][1] - spheres[b][1]
            ez = spheres[a][2] - spheres[b][2]
            er = spheres[a][3] - spheres[b][3]
            if er * er > ex * ex + ey * ey + ez * ez:
                spheres[b if er > 0 else a][3] = -1.0

    placed = set()
    for cx, cy, cz, r in spheres:
        if r < 0:
            continue
        x0 = max(math.floor(cx - r), bx)
        y0 = max(math.floor(cy - r), by)
        z0 = max(math.floor(cz - r), bz)
        x1 = max(math.floor(cx + r), x0)
        y1 = max(math.floor(cy + r), y0)
        z1 = max(math.floor(cz + r), z0)
        for x in range(x0, x1 + 1):
            tx = (x + 0.5 - cx) / r
            if tx * tx < 1.0:
                for y in range(y0, y1 + 1):
                    ty = (y + 0.5 - cy) / r
                    if tx * tx + ty * ty < 1.0:
                        for z in range(z0, z1 + 1):
                            tz = (z + 0.5 - cz) / r
                            if tx * tx + ty * ty + tz * tz < 1.0:
                                placed.add((x + dx, y + dy, z + dz))
    return placed


def cluster_blocks(size, offsets, rng):
    """Distinct blocks of a cluster: one blob at the origin plus one blob per [xz, y] offset, as in the datapack."""
    blocks = blob_blocks(size, rng)
    for xz, y in offsets:
        blocks |= blob_blocks(size, rng, rng.randint(-xz, xz), rng.randint(-y, y), rng.randint(-xz, xz))
    return len(blocks)


def _blob_task(args):
    size, seed, n = args
    rng = random.Random(seed)
    return [len(blob_blocks(size, rng)) for _ in range(n)]


def _cluster_task(args):
    size, offsets, seed, n = args
    rng = random.Random(seed)
    return [cluster_blocks(size, offsets, rng) for _ in range(n)]


def blob_samples(sizes, n, workers=None):
    """{size: sorted block counts} for n samples per size, spread over all cores."""
    pieces = 8
    jobs = [(s, s * 1000 + p, max(1, n // pieces)) for s in sizes for p in range(pieces)]
    with Pool(workers) as pool:
        results = pool.map(_blob_task, jobs)
    out = {s: [] for s in sizes}
    for (s, _, _), counts in zip(jobs, results):
        out[s].extend(counts)
    return {s: sorted(v) for s, v in out.items()}


def cluster_samples(specs, n, workers=None):
    """specs: [(size, offsets)]; returns one sorted list of block counts per spec."""
    jobs = [(size, offsets, 7 + k, n) for k, (size, offsets) in enumerate(specs)]
    with Pool(workers) as pool:
        return [sorted(c) for c in pool.map(_cluster_task, jobs)]


def summary(sorted_counts):
    n = len(sorted_counts)
    return {"mean": sum(sorted_counts) / n, "p10": sorted_counts[n // 10], "p50": sorted_counts[n // 2],
            "p90": sorted_counts[9 * n // 10], "max": sorted_counts[-1]}


def main():
    cmd = sys.argv[1] if len(sys.argv) > 1 else "validate"
    if cmd == "validate":
        n = int(sys.argv[2]) if len(sys.argv) > 2 else 50000
        samples = blob_samples(sorted(MEASURED_MAX), n)
        print("size  measured  sim_max  mean   verdict")
        for size in sorted(MEASURED_MAX):
            known = MEASURED_MAX[size]
            s = summary(samples[size])
            verdict = "match" if s["max"] == known else ("sim below (rare extremes)" if s["max"] < known else "SIM ABOVE MEASURED")
            print(f"{size:4} {known:9} {s['max']:8} {s['mean']:6.1f}   {verdict}")
    elif cmd == "table":
        top = int(sys.argv[2]) if len(sys.argv) > 2 else 64
        n = int(sys.argv[3]) if len(sys.argv) > 3 else 4000
        samples = blob_samples(list(range(top + 1)), n)
        print("size   mean   p10   p50   p90   max(sim)")
        for size in range(top + 1):
            s = summary(samples[size])
            print(f"{size:4} {s['mean']:6.1f} {s['p10']:5} {s['p50']:5} {s['p90']:5} {s['max']:9}")
    else:
        sys.exit(__doc__)


if __name__ == "__main__":
    main()
