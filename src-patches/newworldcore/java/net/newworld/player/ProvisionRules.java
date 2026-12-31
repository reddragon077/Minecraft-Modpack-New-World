package net.newworld.player;

/** Expedition timing is in active server seconds. Fractional costs survive landing and reconnect. */
final class ProvisionRules {
    private ProvisionRules(){}
    static final int SIZE=5, LOW=40, DEFICIT=25, CRITICAL=10, BALANCED=60, OPTIMAL=80, DECAY_SECONDS=45, SIP=20, MAX_SIPS=4;
    static final int CARBS=0, PROTEIN=1, FAT=2, VITAMINS=3, MINERALS=4;
    static final String[] TR={"Karbonhidrat","Protein","Yağ","Vitamin","Mineral"};
    static final String[] EN={"Carbs","Protein","Fat","Vitamins","Minerals"};
    static final String[] IDEAS={"bread","cooked_salmon","cooked_beef","carrot","mushroom_stew"};
    private static final int[] STEP={5,10,8,15,10};
    private static final int[] BONUS={3,6,4,5,10};
    private static final String[] EFFECT_TR={"Hareket","Kazı hızı","Saldırı hızı","İyileşme","Su kaybı"};
    private static final String[] EFFECT_EN={"Movement","Mining speed","Attack speed","Healing","Water loss"};

    static int stage(int points){return points<=CRITICAL?2:points<=DEFICIT?1:0;}
    static int severity(int group,int points){return STEP[group]*stage(points);}
    static int balance(int[] diet){
        int min=diet[least(diet)];
        return min>=OPTIMAL?2:min>=BALANCED?1:0;
    }
    // Positive means improved performance, or water saved for MINERALS.
    static int change(int group,int[] diet){
        return BONUS[group]*balance(diet)-severity(group,diet[group]);
    }
    static int remaining(int[] diet,int elapsed){
        int tier=balance(diet);
        if(tier==0)return 0;
        int steps=diet[least(diet)]-(tier==2?OPTIMAL:BALANCED)+1;
        return steps*DECAY_SECONDS-Math.clamp(elapsed,0,DECAY_SECONDS-1);
    }
    static String effect(int group,int[] diet,boolean tr){
        int change=change(group,diet);
        if(change==0)return "";
        int percent=Math.abs(change);
        boolean increase=group==MINERALS?change<0:change>0;
        String sign=increase?"+":"−";
        return (tr?EFFECT_TR:EFFECT_EN)[group]+" "+sign+(tr?"%"+percent:percent+"%");
    }
    static boolean supplement(String id,int[] diet,boolean home){
        if(diet.length!=SIZE)return false;
        for(int i=0;i<SIZE;i++)if((home?diet[i]<OPTIMAL:diet[i]<=DEFICIT)&&IDEAS[i].equals(id))return true;
        return false;
    }

    static int waterRate(int site,boolean shield,boolean liner,boolean sprint,int[] diet){
        int rate=shield?4:switch(site){
            case 1 -> liner?5:8;
            case 2 -> 3;
            case 3,5 -> 5;
            default -> 4;
        };
        int factor=100-change(MINERALS,diet);
        return (rate+(sprint?2:0))*factor/10; // tenths per minute, including running
    }
    static int drink(int water){return Math.min(100,water+SIP);}
    static int strength(int previous){return Math.max(6,10-Math.max(0,previous-1));}
    static int benefit(int points,int previous){return (points*strength(previous)+5)/10;}
    static int least(int[] amounts){
        int low=0;
        for(int i=1;i<SIZE;i++)if(amounts[i]<amounts[low])low=i;
        return low;
    }

    // Game points per serving. Prefer specific recipes, then the pack's food tags.
    static int[] meal(String id,int nutrition){
        return switch(id){
            case "minecraft:bread" -> new int[]{16,4,2,2,4};
            case "minecraft:baked_potato" -> new int[]{17,3,0,10,13};
            case "minecraft:apple","minecraft:golden_apple","minecraft:enchanted_golden_apple" -> new int[]{14,0,0,6,3};
            case "minecraft:carrot","minecraft:golden_carrot" -> new int[]{7,1,0,27,6};
            case "minecraft:cooked_salmon" -> new int[]{0,18,12,12,11};
            case "minecraft:cooked_chicken" -> new int[]{0,26,7,4,8};
            case "minecraft:cooked_beef","minecraft:cooked_porkchop","minecraft:cooked_mutton" -> new int[]{0,22,17,4,12};
            case "minecraft:pumpkin_pie" -> new int[]{18,4,10,13,5};
            case "minecraft:mushroom_stew","minecraft:suspicious_stew" -> new int[]{7,6,1,20,19};
            case "minecraft:beetroot_soup" -> new int[]{10,4,1,21,21};
            case "minecraft:dried_kelp" -> new int[]{10,4,0,3,11};
            case "minecraft:rabbit_stew" -> new int[]{10,18,8,14,12};
            case "minecraft:cooked_cod","minecraft:cooked_rabbit" -> new int[]{0,19,4,5,9};
            case "minecraft:cookie","minecraft:honey_bottle" -> new int[]{12,1,3,0,0};
            case "minecraft:rotten_flesh","minecraft:poisonous_potato","minecraft:spider_eye" -> new int[]{1,1,0,0,0};
            default -> {
                int n=Math.clamp(nutrition,1,10);
                yield switch(id){
                    case "fruit" -> new int[]{2*n,0,0,3*n,n};
                    case "vegetable" -> new int[]{2*n,1,0,3*n,2*n};
                    case "meat" -> new int[]{0,3*n,2*n,1,n};
                    case "grain" -> new int[]{3*n,n,n,0,n};
                    default -> new int[]{n+1,n,n/2,n/2,n/2};
                };
            }
        };
    }
}
