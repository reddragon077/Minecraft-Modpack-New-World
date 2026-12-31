package net.newworld.player;

import java.util.List;

/** Shared tablet and expedition rules. Times use game ticks for motion and seconds for exposure. */
final class SurfaceRules {
    private SurfaceRules(){}
    record Planet(String id,String name,int gravity,String hazard,String advice){}
    static final List<Planet> WORLDS=List.of(
        new Planet("minecraft:overworld","Yeryüzü",100,"Normal atmosfer","Gezegen kaynaklı tehlike yok."),
        new Planet("sefer:koz","Köz",125,"Sıcak • ağır gaz","Y 68 üstüne çık. Gölgede serinle."),
        new Planet("sefer:kiragi","Kırağı",65,"Soğuk • buz buharı","Y 72 üstüne çık veya tüp kullan."),
        new Planet("sefer:arsiv","Arşiv",85,"Spor • ışınım","Spor için açık havaya, ışınım için çatı altına geç."),
        new Planet("sefer:yarik","Yarık",150,"Yoğun ışınım","Y 64 üstünde ve örtü altında kal."),
        new Planet("ikincievren:yanki","Yankı",70,"Çekim dalgası • ışınım","Y 68 üstüne çık. Atalet kafesi tak."));
    static int gravity(int i,long t,int stabilizer){
        int natural=i==5?100+(int)Math.round(30*Math.sin(t*Math.PI/600)):WORLDS.get(i).gravity;
        return stabilizer>=2?100:stabilizer==1?100+(natural-100)/2:natural;
    }
    record Conditions(int heat,int gas,int radiation){}
    static Conditions sample(int i,int y,boolean open,long seconds,boolean shield){
        if(shield)return new Conditions(0,0,0);
        return switch(i){
            case 1 -> new Conditions(open?1:0,y<=68?2:0,0);
            case 2 -> new Conditions(open?-1:0,y<=72&&seconds%30<10?3:0,0);
            case 3 -> new Conditions(0,!open||y<=65?1:0,open?1:0);
            case 4 -> new Conditions(0,0,y<64?4:open?3:1);
            case 5 -> new Conditions(0,y<=68?2:0,2);
            default -> new Conditions(0,0,0);
        };
    }

    static int filterCost(int gas,boolean sealed){
        return switch(gas){
            case 1 -> 1;
            case 2 -> sealed?1:2;
            case 3 -> sealed?1:0;
            default -> 0;
        };
    }
    static int temperature(int old,int change,boolean liner,boolean home){
        if(change!=0&&!liner)return Math.clamp(old+change,-300,300);
        return Integer.signum(old)*Math.max(0,Math.abs(old)-(home?6:2));
    }
    static int surcharge(int heat,int toxin,int dust){
        return (Math.abs(heat)>=240?1:0)+(toxin>=60?1:0)+(dust>=80?1:0);
    }
    // At 1.5 g the normal 0.42 jump only climbs 0.93 blocks. Help with a single ledge.
    static double jumpAssist(double factor){
        return Math.clamp((factor-1.25)*.14,0,.035);
    }
}
