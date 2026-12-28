package net.newworld.player;

/** A single read-only answer on the survey channel. Travel is always checked again on the server. */
public record ExpeditionStatus(int air, int capacity, int routes, boolean home, boolean crew, boolean closeRange,int induction,boolean replay) {
    public static final int REQUEST = 21;
    private static final int BASE = 1_700_000_000;
    private static volatile ExpeditionStatus last;
    private static volatile long received;

    int encode() {
        if (induction<0 || induction>BridgeTraining.END || air<0 || air>capacity || capacity>840 || capacity<480 || capacity%60!=0 || routes<0 || routes>31)
            throw new IllegalArgumentException("Bad expedition state");
        return BASE + (air | (capacity/60-8)<<10 | routes<<13 | (home?1:0)<<18
                | (crew?1:0)<<19 | (closeRange?1:0)<<20 | induction<<21 | (replay?1:0)<<25);
    }
    static boolean accept(int code) {
        if(SkillJournal.accept(code))return true;
        if (code<BASE || code>=BASE+(1<<26)) return false;
        int bits=code-BASE, max=480+60*((bits>>10)&7);
        if (((bits>>21)&15)<=BridgeTraining.END && max<=840 && (bits&1023)<=max) {
            last=new ExpeditionStatus(bits&1023,max,(bits>>13)&31,(bits&262144)!=0,(bits&524288)!=0,(bits&1048576)!=0,(bits>>21)&15,(bits>>25&1)!=0);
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
