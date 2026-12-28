package net.newworld.core;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;

/** Client-only module breakdown for FETierDisplay. Never request or generate a chunk. */
public final class MatrixDisplayScan {
    private MatrixDisplayScan() {}
    private static final int RADIUS = 24;

    public static int[][] scan(RoomType type) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return null;
        var level = mc.level;
        var chunks = level.getChunkSource();
        BlockPos origin = mc.player.blockPosition();
        int x = origin.getX(), y = origin.getY(), z = origin.getZ();
        // The client block entity may have only its own location until the menu data arrives.
        if (mc.player.containerMenu instanceof RoomControllerMenu menu && menu.type() == type
                && (Object) menu instanceof MatrixOrigin synced) {
            var min = synced.newworldcore$origin();
            int sx = menu.sizeX(), sy = menu.sizeY(), sz = menu.sizeZ();
            if (valid(sx) && valid(sy) && valid(sz)) {
                var max = min.offset(sx - 1, sy - 1, sz - 1);
                if (x >= min.getX() - RADIUS && x <= max.getX() + RADIUS
                        && y >= min.getY() - RADIUS && y <= max.getY() + RADIUS
                        && z >= min.getZ() - RADIUS && z <= max.getZ() + RADIUS)
                    return count(level, type, min.offset(1, 1, 1), max.offset(-1, -1, -1));
            }
        }
        RoomControllerBlockEntity closest = null;
        int distance = Integer.MAX_VALUE;
        for (int cx = (x - RADIUS) >> 4; cx <= (x + RADIUS) >> 4; cx++) {
            for (int cz = (z - RADIUS) >> 4; cz <= (z + RADIUS) >> 4; cz++) {
                var chunk = chunks.getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (var entity : chunk.getBlockEntities().values()) {
                    if (!(entity instanceof RoomControllerBlockEntity candidate) || candidate.isRemoved()) continue;
                    var pos = candidate.getBlockPos();
                    int dx = pos.getX() - x, dy = pos.getY() - y, dz = pos.getZ() - z;
                    if (Math.abs(dx) > RADIUS || Math.abs(dy) > RADIUS || Math.abs(dz) > RADIUS
                            || candidate.type() != type) continue;
                    int d = dx * dx + dy * dy + dz * dz;
                    if (d < distance || d == distance && earlier(pos, closest.getBlockPos())) {
                        closest = candidate;
                        distance = d;
                    }
                }
            }
        }
        if (closest == null) return null;
        return count(level, type, closest.scanMin(), closest.scanMax());
    }

    // Same outer size limits as RoomControllerBlockEntity.detectCandidate.
    private static boolean valid(int size) { return size >= 5 && size <= 17; }

    private static int[][] count(net.minecraft.world.level.Level level, RoomType type, BlockPos min, BlockPos max) {
        if (min == null || max == null || !level.hasChunksAt(min, max)) return null;
        int[][] counts = new int[4][8];
        for (var pos : BlockPos.betweenClosed(min, max)) {
            String path = BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getPath();
            int family = MatrixTierSupport.familyIndex(type, path);
            if (family >= 0) counts[family][MatrixTierSupport.tier(path) - 1]++;
        }
        return counts;
    }

    // Legacy search visited increasing X, then Y, then Z. Keep equal-distance ties stable.
    private static boolean earlier(BlockPos a, BlockPos b) {
        if (a.getX() != b.getX()) return a.getX() < b.getX();
        if (a.getY() != b.getY()) return a.getY() < b.getY();
        return a.getZ() < b.getZ();
    }
}
