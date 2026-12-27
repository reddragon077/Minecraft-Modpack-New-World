package net.newworld.player;

public final class DepositShapeSmokeTest {
    public static void main(String[] args) {
        int[] tiers = new int[3];
        int trace = 0;
        for (int i=0; i<10000; i++) {
            tiers[DepositShape.tier(i)]++;
            double n = DepositShape.noise(42L,i-5000,-31,275);
            if (n<0 || n>=1000 || n!=DepositShape.noise(42L,i-5000,-31,275)) throw new AssertionError("noise");
            if (DepositShape.sample(41L,i,0,0)<3) trace++;
        }
        if (tiers[1]<850 || tiers[1]>1150 || tiers[2]<130 || tiers[2]>270 || trace<5 || trace>60) throw new AssertionError("tiers");
        if (DepositShape.richness("badlands")<=DepositShape.richness("swamp")) throw new AssertionError("biome");
        if (!DepositShape.remaining(2,1,2).equals("MOTHERLODE 50.0% 1/2") ||
                !DepositShape.remaining(0,0,2).equals("DEPLETED 0%") ||
                !DepositShape.remaining(1,1,5000).contains("<0.1%") ||
                !DepositShape.remaining(0,0,0).equals("UNMEASURED")) throw new AssertionError("ledger labels");
        System.out.println("Deposit shape, tier distribution "+java.util.Arrays.toString(tiers)+", trace "+trace+" and remaining labels passed.");
    }
}
