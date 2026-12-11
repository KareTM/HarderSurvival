package kare.kareHardSurvival.Helpers.Prospecting;

import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// coarse lattice first, then a flood fill to size the deposit
public final class ProspectScan {
    static final int SMALL_BELOW = 25;
    static final int LARGE_FROM = 75;
    private static final int FLOOD_BUDGET = 40_000;

    private ProspectScan() {}

    private record Deposit(Prospector.OreGroup group, int size, double x, double y, double z, double distance) {}

    public static List<Prospector.ProspectResult> scan(Player player, Block origin, ProspectSettings settings) {
        ProspectTier tier = settings.tier();
        Reader reader = new Reader(origin.getWorld());
        Map<Prospector.OreGroup, List<int[]>> hits = coarsePass(reader, origin, settings);
        if (hits.isEmpty()) return List.of();

        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();

        Set<Long> claimed = new HashSet<>();
        int[] budget = {FLOOD_BUDGET};
        List<Deposit> found = new ArrayList<>();

        for (var entry : hits.entrySet()) {
            List<int[]> list = entry.getValue();
            list.sort(Comparator.comparingDouble(h -> distanceSquared(h[0], h[1], h[2], px, py, pz)));

            Deposit top = null;
            for (int[] hit : list) {
                if (claimed.contains(pack(hit[0], hit[1], hit[2]))) continue;

                Deposit deposit = budget[0] > 0
                        ? flood(reader, entry.getKey(), hit, claimed, budget, px, py, pz)
                        : unmeasured(entry.getKey(), hit, settings, claimed, px, py, pz);
                // big ones tie, nearest wins
                if (top == null || deposit.size() > top.size()
                        || (deposit.size() == top.size() && deposit.distance() < top.distance())) {
                    top = deposit;
                }
            }
            if (top != null) found.add(top);
        }

        found.sort(Comparator.comparing((Deposit d) -> band(d.size())).reversed().thenComparingDouble(Deposit::distance));

        List<Prospector.ProspectResult> results = new ArrayList<>();
        for (Deposit deposit : found) results.add(toResult(deposit, player, tier));
        return results;
    }

    private static Map<Prospector.OreGroup, List<int[]>> coarsePass(Reader reader, Block origin, ProspectSettings settings) {
        Map<Prospector.OreGroup, List<int[]>> hits = new EnumMap<>(Prospector.OreGroup.class);
        World world = origin.getWorld();
        int r = settings.radius();
        int s = settings.stride();
        int ox = origin.getX();
        int oy = origin.getY();
        int oz = origin.getZ();

        long seed = positionSeed(world, ox, oy, oz);
        int offX = (int) Math.floorMod(seed, (long) s);
        int offY = (int) Math.floorMod(seed >>> 21, (long) s);
        int offZ = (int) Math.floorMod(seed >>> 42, (long) s);

        int minX = ox - r;
        int minZ = oz - r;
        int minY = Math.max(oy - r, world.getMinHeight());
        int maxY = Math.min(oy + r, world.getMaxHeight() - 1);

        for (int x = minX + Math.floorMod(offX - minX, s); x <= ox + r; x += s) {
            for (int z = minZ + Math.floorMod(offZ - minZ, s); z <= oz + r; z += s) {
                for (int y = minY + Math.floorMod(offY - minY, s); y <= maxY; y += s) {
                    var group = reader.groupAt(x, y, z);
                    if (group != null) hits.computeIfAbsent(group, g -> new ArrayList<>()).add(new int[]{x, y, z});
                }
            }
        }

        // close range: every block
        int p = settings.preciseRadius();
        if (p > 0) {
            for (int x = ox - p; x <= ox + p; x++) {
                for (int z = oz - p; z <= oz + p; z++) {
                    for (int y = Math.max(oy - p, minY); y <= Math.min(oy + p, maxY); y++) {
                        var group = reader.groupAt(x, y, z);
                        if (group != null) hits.computeIfAbsent(group, g -> new ArrayList<>()).add(new int[]{x, y, z});
                    }
                }
            }
        }
        return hits;
    }

    private static Deposit flood(Reader reader, Prospector.OreGroup group, int[] seed, Set<Long> claimed, int[] budget,
                                 double px, double py, double pz) {
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        Set<Long> seen = new HashSet<>();
        queue.add(seed);
        claimed.add(pack(seed[0], seed[1], seed[2]));
        seen.add(pack(seed[0], seed[1], seed[2]));

        int size = 0;
        double sx = 0;
        double sy = 0;
        double sz = 0;
        double nearest = Double.MAX_VALUE;

        while (!queue.isEmpty() && size < LARGE_FROM && budget[0] > 0) {
            int[] c = queue.poll();
            size++;
            sx += c[0] + 0.5;
            sy += c[1] + 0.5;
            sz += c[2] + 0.5;
            nearest = Math.min(nearest, Math.sqrt(distanceSquared(c[0], c[1], c[2], px, py, pz)));

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;

                        int nx = c[0] + dx;
                        int ny = c[1] + dy;
                        int nz = c[2] + dz;
                        long key = pack(nx, ny, nz);
                        if (claimed.contains(key) || !seen.add(key)) continue;

                        budget[0]--;
                        if (reader.groupAt(nx, ny, nz) == group) {
                            claimed.add(key);
                            queue.add(new int[]{nx, ny, nz});
                        }
                    }
                }
            }
        }
        return new Deposit(group, size, sx / size, sy / size, sz / size, nearest);
    }

    // over budget, count it as one cell
    private static Deposit unmeasured(Prospector.OreGroup group, int[] hit, ProspectSettings settings, Set<Long> claimed,
                                      double px, double py, double pz) {
        claimed.add(pack(hit[0], hit[1], hit[2]));
        double distance = Math.sqrt(distanceSquared(hit[0], hit[1], hit[2], px, py, pz));
        int cell = settings.stride() * settings.stride() * settings.stride();
        return new Deposit(group, cell, hit[0] + 0.5, hit[1] + 0.5, hit[2] + 0.5, distance);
    }

    private static Prospector.ProspectResult toResult(Deposit deposit, Player player, ProspectTier tier) {
        Prospector.Strength strength = band(deposit.size());
        if (!tier.sizeBands && strength == Prospector.Strength.STRONG) strength = Prospector.Strength.MODERATE;

        int distance = tier.showsDistance ? Math.max(5, (int) (Math.round(deposit.distance() / 5.0) * 5)) : -1;
        return new Prospector.ProspectResult(deposit.group(), strength, hintFor(deposit, player), distance);
    }

    private static Prospector.Strength band(int size) {
        if (size < SMALL_BELOW) return Prospector.Strength.FAINT;
        if (size < LARGE_FROM) return Prospector.Strength.MODERATE;
        return Prospector.Strength.STRONG;
    }

    private static Prospector.RelativeHint hintFor(Deposit deposit, Player player) {
        double dx = deposit.x() - player.getX();
        double dy = deposit.y() - player.getY();
        double dz = deposit.z() - player.getZ();
        if (dx * dx + dy * dy + dz * dz < 16) return Prospector.RelativeHint.AROUND;

        double yaw = Math.toRadians(player.getLocation().getYaw());
        double forward = Prospector.forwardOffset(dx, dz, yaw);
        double right = Prospector.rightOffset(dx, dz, yaw);
        double af = Math.abs(forward);
        double ar = Math.abs(right);
        double ay = Math.abs(dy) * 2;

        if (ay >= af && ay >= ar) return dy > 0 ? Prospector.RelativeHint.UP : Prospector.RelativeHint.DOWN;
        if (af >= ar) return forward > 0 ? Prospector.RelativeHint.FORWARD : Prospector.RelativeHint.BACKWARD;
        return right > 0 ? Prospector.RelativeHint.RIGHT : Prospector.RelativeHint.LEFT;
    }

    // same position, same lattice, so rescans match
    private static long positionSeed(World world, int x, int y, int z) {
        long h = x * 73856093L ^ y * 19349663L ^ z * 83492791L ^ world.getUID().getLeastSignificantBits();
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        return h;
    }

    private static long pack(int x, int y, int z) {
        return ((long) (x & 0x3FFFFFF) << 38) | ((long) (z & 0x3FFFFFF) << 12) | ((y + 2048) & 0xFFF);
    }

    private static double distanceSquared(int x, int y, int z, double px, double py, double pz) {
        double dx = x + 0.5 - px;
        double dy = y + 0.5 - py;
        double dz = z + 0.5 - pz;
        return dx * dx + dy * dy + dz * dz;
    }

    // unloaded chunks read as empty, never loads
    private static final class Reader {
        private final World world;
        private int lastCx = Integer.MIN_VALUE;
        private int lastCz = Integer.MIN_VALUE;
        private boolean loaded;

        Reader(World world) {
            this.world = world;
        }

        Prospector.OreGroup groupAt(int x, int y, int z) {
            if (y < world.getMinHeight() || y >= world.getMaxHeight()) return null;

            int cx = x >> 4;
            int cz = z >> 4;
            if (cx != lastCx || cz != lastCz) {
                lastCx = cx;
                lastCz = cz;
                loaded = world.isChunkLoaded(cx, cz);
            }
            return loaded ? Prospector.groupOf(world.getType(x, y, z)) : null;
        }
    }
}
