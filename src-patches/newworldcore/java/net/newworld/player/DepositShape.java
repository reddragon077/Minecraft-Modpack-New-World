package net.newworld.player;

import java.util.Locale;

/** Stateless so chunk load order and server restarts never change placement. */
public final class DepositShape {
    private DepositShape() {}

    static int sample(long seed, int x, int y, int z) {
        long h = seed ^ (x * 341873128712L + z * 132897987541L + y * 42317861L);
        h = (h ^ h >>> 30) * 0xbf58476d1ce4e5b9L;
        h = (h ^ h >>> 27) * 0x94d049bb133111ebL;
        return (int) Math.floorMod(h ^ h >>> 31, 1000);
    }

    static int tier(long seed) {
        int roll = sample(seed, 3, 19, 7);
        return roll < 20 ? 2 : roll < 120 ? 1 : 0;
    }

    static String name(int tier) {
        return switch (tier) { case 2 -> "MOTHERLODE"; case 1 -> "MASSIVE"; default -> "DEPOSIT"; };
    }

    // Interpolate adjacent cells along all three axes for connected mineral bands.
    static double noise(long seed, int x, int y, int z) {
        double v = 0;
        for (int i = 0; i < 8; i++) {
            int a = i & 1, b = i >> 1 & 1, c = i >> 2;
            v += sample(seed, (x >> 2) + a, (y >> 2) + b, (z >> 2) + c)
                    * weight(x, a) * weight(y, b) * weight(z, c);
        }
        return v / 64;
    }

    private static int weight(int v, int side) { return side == 1 ? v & 3 : 4 - (v & 3); }

    static int richness(String biome) {
        if (biome.contains("badlands") || biome.contains("peaks") || biome.contains("dripstone") || biome.contains("basalt")) return 95;
        if (biome.contains("swamp") || biome.contains("ocean") || biome.contains("lush")) return -75;
        return 0;
    }

    static String remaining(int tier, int left, int start) {
        if (start <= 0 || left < 0 || left > start) return "UNMEASURED";
        if (left == 0) return "DEPLETED 0%";
        return name(tier) + " " + (left * 1000L < start ? "<0.1" :
                String.format(Locale.ROOT, "%.1f", 100.0 * left / start)) + "% " + left + "/" + start;
    }
}
