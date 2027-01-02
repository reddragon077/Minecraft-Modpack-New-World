package net.newworld.player;

/** Standalone checks use the ten-step tour without initializing Minecraft registries. */
public final class ExpeditionStatusSmokeTest {
    private static final int TOUR = 10;
    private static void check(boolean valid) {
        if (!valid) throw new AssertionError("Expedition regression");
    }
    private static void reject(int air, int capacity) {
        try {
            new ExpeditionStatus(air,capacity,0,false,true,false,0,false).encode(TOUR);
            throw new AssertionError("accepted "+air+" / "+capacity);
        } catch (IllegalArgumentException expected) {}
    }
    public static void main(String[] args) {
        for(int[] c:new int[][]{
                {0,0,0,14},{300,0,7,7},{313,687,7,0},{313,687,6,1},
                {1000,0,1,6},{1000,0,7,0},{1000,700,0,0},{1600,0,2,2},{2000,0,0,0}}){
            check(ExpeditionStatus.missingPearls(c[0],c[1],c[2])==c[3]);
        }
        for(int we=300;we<=1000;we++){
            check(ExpeditionStatus.missingPearls(we,1000-we,0)==7);
            check(ExpeditionStatus.missingPearls(we,1000-we,0,true)==0);
            if(we<1000)check(ExpeditionStatus.missingPearls(we,999-we,0,true)==1);
        }
        check(ExpeditionStatus.chargeSeconds(0,0)==-1);
        check(ExpeditionStatus.chargeSeconds(1000,0)==0);
        check(ExpeditionStatus.chargeSeconds(1100,1)==0);
        check(ExpeditionStatus.chargeSeconds(299,4)==176);
        check(ExpeditionStatus.chargeSeconds(299,3)==235);
        check(ExpeditionStatus.chargeSeconds(300,3)==234);
        for(int we=0;we<=1000;we++)check(ExpeditionStatus.chargeSeconds(we,1)==1000-we);
        for (int flags=0;flags<8;flags++) {
            int max=ExpeditionStatus.capacity((flags&1)!=0,(flags&2)!=0,(flags&4)!=0);
            check(max==900+300*Integer.bitCount(flags));
            for (boolean fast:new boolean[]{false,true}) {
                int air=0, seconds=fast?30:60;
                for (int i=0;i<seconds;i++) {
                    check(air<max);
                    air=ExpeditionStatus.recharge(air,max,fast);
                }
                check(air==max && ExpeditionStatus.recharge(max-1,max,fast)==max);
            }
            for (int air=0;air<=max;air++) {
                int routes=air&31;
                var before=new ExpeditionStatus(air,max,routes,(flags&1)!=0,(flags&2)!=0,
                        (flags&4)!=0,air%(TOUR+1),(air&1)!=0);
                int code=before.encode(TOUR);
                check(before.equals(ExpeditionStatus.decode(code,TOUR)));
                check(((code-1700000000)>>>13&31)==routes);
            }
            int full=new ExpeditionStatus(max,max,31,true,true,true,TOUR,true).encode(TOUR);
            check(ExpeditionStatus.decode(full+1,TOUR)==null);
            check(ExpeditionStatus.decode(full,TOUR-1)==null);
            reject(max+1,max);
        }
        reject(0,480);
        reject(0,960);
        reject(-1,900);
        reject(0,2100);
        check(ExpeditionStatus.decode(SkillJournal.BASE,TOUR)==null);
        System.out.println("Expedition status passed: 15/20/25/30 minutes, 60/30 second refill, flags and limits.");
    }
}
