package net.newworld.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.ContainerData;

/** Origin of the scan belonging to this open menu. */
public interface MatrixOrigin {
    BlockPos newworldcore$origin();

    final class OriginData implements ContainerData {
        private final RoomControllerBlockEntity source;

        private long minBits;

        public BlockPos origin() { return BlockPos.of(minBits); }
        public OriginData(RoomControllerBlockEntity source) { this.source = source; }
        @Override public int getCount() { return 4; }
        @Override public int get(int part) {
            var min = source == null ? null : source.scanMin();
            long bits = min == null ? minBits : min.asLong();
            return (int)(bits >>> (16 * part)) & 0xffff;
        }
        @Override public void set(int part, int value) {
            int shift = 16 * part;
            minBits = (minBits & ~(0xffffL << shift)) | ((value & 0xffffL) << shift);
        }
    }
}
