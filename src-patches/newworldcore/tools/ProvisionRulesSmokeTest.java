package net.newworld.player;

import static net.newworld.player.ProvisionRules.*;

public final class ProvisionRulesSmokeTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        int[] expected={32,64,24,40,32,40};
        int[] normal={50,50,50,50,50},balanced={60,60,60,60,60};
        for(int i=0;i<6;i++)check(480*waterRate(i,false,false,false,normal)/600==expected[i]);
        check(waterRate(1,true,false,false,normal)==40);
        check(waterRate(1,false,true,false,normal)==50);
        check(waterRate(1,false,false,true,balanced)==90);
        int[] steps={5,10,8,15,10};
        for(int i=0;i<SIZE;i++){
            int[] diet=normal.clone();
            for(int n=0;n<=100;n++){
                diet[i]=n;
                int multiplier=n<=10?2:n<=25?1:0;
                check(severity(i,n)==steps[i]*multiplier);
                check(supplement(IDEAS[i],diet)==(n<=25));
                check(!supplement(IDEAS[(i+1)%SIZE],diet));
                check(effect(i,n,true).isEmpty()==(multiplier==0));
                check(effect(i,n,false).isEmpty()==(multiplier==0));
                check(waterRate(0,false,false,false,diet)==40+(i==MINERALS?4*multiplier:0));
            }
            int[] points=meal("minecraft:"+IDEAS[i],5);
            check(benefit(points[i],8)>0&&stage(25+benefit(points[i],8))==0);
        }
        check(!supplement("bread",new int[0])&&!supplement("apple",new int[SIZE]));
        check(waterRate(1,false,false,true,new int[SIZE])==120);
        check(waterRate(2,false,false,false,new int[]{20,20,20,20,11})==33);
        check(waterRate(1,true,false,false,new int[]{90,90,90,90,10})==48);
        check(stage(50-480/45)==0&&stage(50-1125/45)==1&&stage(50-1800/45)==2);
        check(drink(62)==82&&drink(82)==100&&drink(100)==100);
        check(strength(0)==10&&strength(1)==10&&strength(2)==9&&strength(8)==6);
        check(benefit(27,2)==24&&benefit(18,2)==16&&benefit(18,8)==11);
        int[] demo={68,24,49,43,61};
        check(least(demo)==1);
        int[] salmon=meal("minecraft:cooked_salmon",6);
        for(int i=0;i<SIZE;i++)demo[i]+=salmon[i];
        check(demo[least(demo)]>=LOW&&demo[1]==42);
        check(meal("minecraft:carrot",3)[3]==27&&meal("minecraft:mushroom_stew",6)[4]==19);
        System.out.println("Water use, suit conditions, portions, repeats, 505 diet states and recovery foods passed.");
    }
}
