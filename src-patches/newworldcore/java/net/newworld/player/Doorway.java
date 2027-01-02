package net.newworld.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Local offsets from an already landed ship, including underground landings. */
final class Doorway {
    private Doorway() {}

    interface Floor<T> {
        T safe(int forward, int side, int dy);
    }

    private record Offset(int forward, int side) {
        // Give the original two exits priority, then prefer nearby ground in front.
        int rank() {
            return side == 0 && (forward == 1 || forward == 2)
                    ? -forward : forward * forward + side * side;
        }
    }

    private static final List<Offset> OFFSETS = offsets();
    private static List<Offset> offsets() {
        var points = new ArrayList<Offset>();
        for (int forward = 3; forward >= -3; forward--) {
            for (int side = -3; side <= 3; side++) {
                if (forward != 0 || side != 0) points.add(new Offset(forward, side));
            }
        }
        points.sort(Comparator.comparingInt(Offset::rank));
        return List.copyOf(points);
    }

    static <T> T find(Floor<T> floor) {
        for (int dy : new int[]{0, 1, -1}) {
            for (Offset offset : OFFSETS) {
                T pos = floor.safe(offset.forward, offset.side, dy);
                if (pos != null) return pos;
            }
        }
        return null;
    }
}
