package net.newworld.player;

import java.util.HashSet;

public final class DoorwaySmokeTest {
    private record Point(int f, int side, int y) {}
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
    }
    public static void main(String[] args) {
        var visited = new HashSet<Point>();
        Object blocked = Doorway.find((f, s, y) -> {
            check(Math.abs(f) <= 3 && Math.abs(s) <= 3 && Math.abs(y) <= 1, "bounds");
            check((f != 0 || s != 0) && visited.add(new Point(f, s, y)), "duplicate or ship");
            return null;
        });
        check(blocked == null && visited.size() == 144, "refuse blocked exit");
        check(Doorway.find(Point::new).equals(new Point(2,0,0)), "original doorway");
        check(Doorway.find((f,s,y) -> f == 2 ? null : new Point(f,s,y)).equals(new Point(1,0,0)), "inner step");
        for (int base : new int[]{67, -32}) {
            Integer ground = Doorway.find((f,s,y) ->
                    base + y == (s == 0 ? base - 57 : base) ? base + y : null);
            check(ground != null && ground == base, "shaft at " + base);
            check(Doorway.find((f,s,y) -> y == -57 ? base + y : null) == null, "deep shaft only");
        }
        for (int step : new int[]{1, -1}) {
            Integer slope = Doorway.find((f,s,y) -> y == step ? y : null);
            check(slope != null && slope == step, "slope");
        }
        check(Doorway.find((f,s,y) -> (f == -3 && s == 3) || y != 0 ? y : null) == 0, "level first");
        System.out.println("Doorway priority, underground exit, shaft and refusal checks passed.");
    }
}
