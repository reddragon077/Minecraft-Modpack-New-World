package net.newworld.player;

import static net.newworld.player.ProvisionRules.*;

public final class ProvisionRulesSmokeTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        int[] expected={32,64,24,40,32,40};
        for(int i=0;i<6;i++)check(480*waterRate(i,false,false,false,false)/600==expected[i]);
        check(waterRate(1,true,false,false,false)==40);
        check(waterRate(1,false,true,false,false)==50);
        check(waterRate(1,false,false,true,true)==90);
        check(drink(62)==82&&drink(82)==100&&drink(100)==100);
        check(strength(0)==10&&strength(1)==10&&strength(2)==9&&strength(8)==6);
        check(benefit(27,2)==24&&benefit(18,2)==16&&benefit(18,8)==11);
        int[] demo={68,24,49,43,61};
        check(least(demo)==1);
        int[] salmon=meal("minecraft:cooked_salmon",6);
        for(int i=0;i<SIZE;i++)demo[i]+=salmon[i];
        check(demo[least(demo)]>=LOW&&demo[1]==42);
        check(meal("minecraft:carrot",3)[3]==27&&meal("minecraft:mushroom_stew",6)[4]==19);
        System.out.println("Water use, suit conditions, portions, repeated meals and visor example passed.");
    }
}
