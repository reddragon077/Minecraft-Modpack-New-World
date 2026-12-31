package net.newworld.player;

import static net.newworld.player.SurfaceRules.*;

public final class SurfaceRulesSmokeTest {
    private static void check(boolean ok,String label){
        if(!ok)throw new AssertionError(label);
    }
    public static void main(String[] args){
        var clear=new Conditions(0,0,0);
        for(int site=0;site<WORLDS.size();site++){
            for(int y:new int[]{40,68,90})for(boolean sky:new boolean[]{true,false}){
                check(sample(site,y,sky,1,true).equals(clear),"shield "+site);
                if(site==0)check(sample(site,y,sky,1,false).equals(clear),"home");
            }
            for(int t=0;t<1200;t+=5){
                int g=gravity(site,t,0);
                check(gravity(site,t,2)==100,"frame");
                check(gravity(site,t,1)==100+(g-100)/2,"anchor");
                check(site!=5||g>=70&&g<=130,"wave");
                double height=0;
                for(double v=.42+jumpAssist(g/100.);v>0;v=(v-.08*g/100)*.98)height+=v;
                check(height>=1.01,"one block ledge at "+g);
            }
        }
        check(gravity(5,300,0)==130&&gravity(5,900,0)==70&&gravity(5,1200,0)==100,"wave period");
        check(jumpAssist(1)==0&&jumpAssist(.65)==0,"normal jump");
        check(sample(1,68,true,0,false).equals(new Conditions(1,2,0)),"hot gas");
        check(sample(1,69,false,0,false).equals(clear),"shade");
        check(sample(2,72,true,9,false).equals(new Conditions(-1,3,0)),"ice mist");
        check(sample(2,72,false,10,false).equals(clear)&&sample(2,73,false,30,false).equals(clear),"mist boundary");
        check(sample(3,66,true,0,false).equals(new Conditions(0,0,1)),"open");
        check(sample(3,66,false,0,false).equals(new Conditions(0,1,0)),"shelter");
        check(sample(4,63,false,0,false).radiation()==4&&sample(4,64,true,0,false).radiation()==3
            &&sample(4,64,false,0,false).radiation()==1,"fallout");
        check(sample(5,68,true,0,false).equals(new Conditions(0,2,2)),"echo");
        check(filterCost(2,false)==2&&filterCost(1,false)==1&&filterCost(3,false)==0,"carbon");
        for(int gas=0;gas<=3;gas++)check(filterCost(gas,true)==(gas==0?0:1),"valve");
        check(temperature(299,1,false,false)==300&&temperature(-300,-1,false,false)==-300,"limit");
        check(temperature(-2,0,false,true)==0&&temperature(70,1,true,false)==68,"recovery");
        check(surcharge(239,59,79)==0&&surcharge(-240,60,80)==3,"expedition drain");
        System.out.println("Surface gravity, ledges, shielding, filters, exposure thresholds and recovery passed.");
    }
}
