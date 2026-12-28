package net.newworld.player;

/** Six 3-bit level counters, sent immediately before the normal Sefer status. */
final class SkillJournal {
    private SkillJournal(){}
    static final String[] PAGES={"sefer","hareket","madencilik","kesif","saglik","muhendislik"};
    static final String[] NAMES={"Sefer","Hareket","Madencilik","Keşif","Sağlık","Mühendislik"};
    static final int BASE=1_780_000_000;
    private static volatile int levels;
    static boolean accept(int code){
        if(code<BASE || code>=BASE+(1<<18))return false;
        levels=code-BASE;
        return true;
    }
    static void reset(){levels=0;}
    static int level(int index){return (levels>>>(3*index))&7;}
}
