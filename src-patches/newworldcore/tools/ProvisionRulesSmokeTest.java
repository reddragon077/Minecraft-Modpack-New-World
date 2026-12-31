package net.newworld.player;

import static net.newworld.player.ProvisionRules.*;

public final class ProvisionRulesSmokeTest {
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        int[] expected={32,64,24,40,32,40};
        int[] normal={50,50,50,50,50},balanced={60,60,60,60,60};
        for(var dish:new String[]{"bridge_sandwich","field_ration","nano_meal"}){
            var served=meal("newworldcore:"+dish,7);
            for(int i=0;i<SIZE;i++)served[i]+=normal[i];
            check(balance(served)==(dish.equals("nano_meal")?2:1));
            check(remaining(served,0)==switch(dish){case "bridge_sandwich"->90;case "field_ration"->495;default->270;});
        }
        check(meal("farmersdelight:beef_stew",8)[PROTEIN]==21);
        check(meal("corn_delight:corn_soup",6)[MINERALS]==13);
        for(int i=0;i<6;i++)check(480*waterRate(i,false,false,false,normal)/600==expected[i]);
        check(waterRate(1,true,false,false,normal)==40);
        check(waterRate(1,false,true,false,normal)==50);
        check(waterRate(1,false,false,true,balanced)==90);
        check(supplement("newworldcore:bridge_sandwich",normal,true));
        check(!supplement("newworldcore:bridge_sandwich",normal,false));
        check(!supplement("newworldcore:field_ration",new int[]{80,80,80,80,80},true));
        int[] steps={5,10,8,15,10};
        for(int i=0;i<SIZE;i++){
            int[] diet=normal.clone();
            for(int n=0;n<=100;n++){
                diet[i]=n;
                int multiplier=n<=10?2:n<=25?1:0;
                check(severity(i,n)==steps[i]*multiplier);
                check(supplement(IDEAS[i],diet,false)==(n<=25));
                check(supplement(IDEAS[i],diet,true)==(n<80));
                check(!supplement(IDEAS[(i+1)%SIZE],diet,false));
                check(effect(i,diet,true).isEmpty()==(multiplier==0));
                check(effect(i,diet,false).isEmpty()==(multiplier==0));
                check(change(i,diet)==-steps[i]*multiplier);
                check(waterRate(0,false,false,false,diet)==40+(i==MINERALS?4*multiplier:0));
            }
            int[] points=meal("minecraft:"+IDEAS[i],5);
            check(benefit(points[i],8)>0&&stage(25+benefit(points[i],8))==0);
        }
        check(!supplement("bread",new int[0],false)&&!supplement("apple",new int[SIZE],true));
        int[] buffs={3,6,4,5,10};
        for(int group=0;group<SIZE;group++){
            for(int n=0;n<=100;n++){
                int[] values={100,100,100,100,100};
                values[group]=n;
                int tier=n>=80?2:n>=60?1:0;
                check(balance(values)==tier);
                for(int i=0;i<SIZE;i++){
                    int expectedChange=tier*buffs[i]-(i==group?steps[i]*(n<=10?2:n<=25?1:0):0);
                    check(change(i,values)==expectedChange);
                }
                for(int s=0;s<45;s++)check(remaining(values,s)==(tier==0?0:(n-(tier==2?79:59))*45-s));
            }
        }
        int[] max={80,80,80,80,80};
        check(!supplement("carrot",max,true)&&!supplement("bread",balanced,false));
        check(waterRate(0,false,false,false,balanced)==36&&waterRate(0,false,false,false,max)==32);
        check(waterRate(1,false,false,true,max)==80&&waterRate(1,true,false,false,max)==32);
        check(waterRate(2,false,false,false,max)==24&&waterRate(1,false,true,false,max)==40);
        check(effect(MINERALS,max,true).endsWith("−%20")&&effect(PROTEIN,max,false).endsWith("+12%"));
        check(effect(MINERALS,new int[5],false).endsWith("+20%")&&effect(CARBS,new int[5],true).endsWith("−%10"));
        int[] starter=normal.clone();
        for(String id:new String[]{"minecraft:bread","minecraft:cooked_salmon"}){
            int[] serving=meal(id,5);
            for(int i=0;i<SIZE;i++)starter[i]+=serving[i];
        }
        check(java.util.Arrays.equals(starter,new int[]{66,72,64,64,65})&&remaining(starter,0)==225);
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
        System.out.println("Water, portions, recovery, 505 penalty and 505 balance cases, timers and starter meals passed.");
    }
}
