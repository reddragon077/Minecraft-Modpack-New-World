import net.minecraft.core.BlockPos;
import net.newworld.core.MatrixOrigin.OriginData;

/** Check signed 16-bit menu updates, including partial updates and negative coordinates. */
public final class MatrixOriginCheck {
    public static void main(String[] args) {
        var source = new OriginData(null);
        var target = new OriginData(null);
        int[] horizontal = {-29_999_999, -17, -1, 0, 1, 32_768, 29_999_999};
        int[] vertical = {-64, -1, 0, 127, 319};
        int checks = 0;
        for (int x : horizontal) for (int z : horizontal) for (int y : vertical) {
            BlockPos pos = new BlockPos(x, y, z);
            for (int i = 0; i < 4; i++) source.set(i, (int)(pos.asLong() >>> (16 * i)));
            for (int i = 3; i >= 0; i--) {
                if (target.get(i) != source.get(i)) target.set(i, (short)source.get(i));
            }
            if (!pos.equals(target.origin())) throw new AssertionError(pos + " -> " + target.origin());
            checks++;
        }
        System.out.println("Matrix origin round trips passed: " + checks);
    }
}
