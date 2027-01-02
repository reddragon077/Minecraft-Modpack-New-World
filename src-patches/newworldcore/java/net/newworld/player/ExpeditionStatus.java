package net.newworld.player;

/** A single read-only answer on the survey channel. Travel is always checked again on the server. */
public record ExpeditionStatus(int air, int capacity, int routes, boolean home, boolean crew, boolean closeRange,int induction,boolean replay) {
    public static final int REQUEST = 21;
    private static final int BASE = 1_700_000_000;
    private static volatile ExpeditionStatus last;
    private static volatile long received;

    static final int INITIAL = 15 * 60;
    static final int STEP = 5 * 60;
    static final int MAX = INITIAL + 3 * STEP;
    // Reuse the existing 13 low bits. 11 for seconds and 2 for the four capacities.
    // The route, location, crew, range, tour and replay fields keep their offsets.
    private static final int AIR_BITS = 11;
    private static final int AIR_MASK = (1 << AIR_BITS) - 1;

    static int capacity(boolean pulse, boolean filter, boolean circuit) {
        return INITIAL + STEP * ((pulse ? 1 : 0) + (filter ? 1 : 0) + (circuit ? 1 : 0));
    }

    // Charge from 0 to 300 needs only FE. Reserve the unpaid part of the first leg before
    // counting any unused credits, loose pearls or energy surviving the jump toward the second.
    static int missingPearls(int we,int credit,int pearls){
        return missingPearls(we,credit,pearls,false);
    }
    static int missingPearls(int we,int credit,int pearls,boolean returning){
        int unpaid=Math.max(0,1000-Math.max(300,we));
        int second=returning?0:Math.max(0,1000-Math.max(300,we-1000));
        return Math.max(0,(unpaid+second-credit+99)/100-pearls);
    }
    // Lower bound in production seconds, independent of FE supply and flight pauses.
    static int chargeSeconds(int we,int rate) {
        if(we>=1000)return 0;
        if(rate<=0)return -1;
        // The converter stops at 300 even if a faster coil could cross it in one step.
        int first=we<300?1+(299-we)/rate:0;
        return first+1+(999-Math.max(300,we))/rate;
    }
    static int recharge(int air, int capacity, boolean fast) {
        return Math.min(capacity, air + capacity / (fast ? 30 : 60));
    }

    int encode() { return encode(BridgeTraining.END); }

    int encode(int tourEnd) {
        if (induction<0 || induction>tourEnd || induction>15 || air<0 || air>capacity ||
                capacity>MAX || capacity<INITIAL || (capacity-INITIAL)%STEP!=0 || routes<0 || routes>31)
            throw new IllegalArgumentException("Bad expedition state");
        int stage = (capacity-INITIAL)/STEP;
        return BASE + (air | stage<<AIR_BITS | routes<<13 | (home?1:0)<<18
                | (crew?1:0)<<19 | (closeRange?1:0)<<20 | induction<<21 | (replay?1:0)<<25);
    }

    static ExpeditionStatus decode(int code, int tourEnd) {
        if (code < BASE || code >= BASE + (1<<26)) return null;
        int bits=code-BASE, max=INITIAL + STEP*((bits>>AIR_BITS)&3);
        int stage=(bits>>21)&15, seconds=bits&AIR_MASK;
        if (stage>tourEnd || seconds>max) return null;
        return new ExpeditionStatus(seconds,max,(bits>>13)&31,(bits&262144)!=0,(bits&524288)!=0,
                (bits&1048576)!=0,stage,(bits>>25&1)!=0);
    }

    static boolean accept(int code) {
        if(SkillJournal.accept(code))return true;
        if (code<BASE || code>=BASE+(1<<26)) return false;
        ExpeditionStatus status=decode(code,BridgeTraining.END);
        if (status!=null) {
            last=status;
            received=System.nanoTime();
        }
        return true;
    }
    static ExpeditionStatus current() {
        return System.nanoTime()-received<3_000_000_000L ? last:null;
    }
    static void reset() { last=null; received=0; SkillJournal.reset(); }
    boolean unlocked(int index) { return (routes & (1<<index))!=0; }
}
