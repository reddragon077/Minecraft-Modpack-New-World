package net.newworld.player;

import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.newworld.core.WarpEnergySystem;
import static net.newworld.player.ChapterOne.*;

/** Journey goals are permanent. The checklist always uses current inventory and ship telemetry. */
final class Preflight {
    private Preflight(){}
    static void action(ServerPlayer p,String key){
        if(!p.isCreative()&&!p.isSpectator()&&Expedition.aboard(p)&&done(p,"suit"))award(p,key);
    }
    static void snapshot(ServerPlayer p,CompoundTag v){
        var w=p.serverLevel();
        var ship=TardisStateManager.get(w).orElse(null);
        if(ship==null)return;
        int we=WarpEnergySystem.getEnergy(w),credit=WarpFeed.pearlCredits(w);
        int pearls=p.getInventory().countItem(Items.ENDER_PEARL);
        boolean returning=Expedition.ROUTES.getFirst().world().equals(ship.getCurrentExteriorDimension());
        int need=ExpeditionStatus.missingPearls(we,credit,pearls,returning);
        boolean stock=need==0;
        boolean drive=PlayerAlerts0720.engineStatus(ship.getId(),1)==0;
        long cooling=Helm.cooldown(ship.getSystem(net.drgmes.dwm.common.tardis.systems.TardisSystemFlight.class),w.getGameTime());
        v.putInt("coolingSeconds",(int)((cooling+19)/20));
        boolean food=false;
        for(var meal:GalleyFood.ALL)if(meal.nutrition>0 && p.getInventory().countItem(meal.item())>0){food=true;break;}
        int seconds=v.getInt("left")/SurfaceRules.filterCost(2,v.getBoolean("sealed"));
        boolean suit=seconds>=60 && v.getBoolean("liner") && v.getInt("anchor")>0;
        boolean full=v.getInt("sips")==ProvisionRules.MAX_SIPS;
        v.putInt("jumpWE",we);v.putInt("pearlWE",credit);v.putInt("pearls",pearls);
        v.putInt("warpRate",WarpEnergySystem.maxRateForShip(ship.getId()));
        v.putInt("needPearls",need);v.putBoolean("atKoz",returning);
        v.putBoolean("fuelOn",ship.isFuelHarvesting());v.putBoolean("driveReady",drive);
        v.putBoolean("packed",food);v.putInt("gasSeconds",seconds);
        v.putBoolean("prepared",stock&&suit&&full&&food&&drive&&we>=1000&&ship.isFuelHarvesting());
        v.putBoolean("firstKoz",!done(p,"arrived_koz"));
        if(p.isCreative()||p.isSpectator())return;
        if(done(p,"galley_meal")&&ProvisionRules.balance(v.getIntArray("diet"))>0)award(p,"galley_balance");
        if(!done(p,"return_home"))return;
        if(seconds>0 && done(p,"grid"))award(p,"suit_air");
        if(v.getBoolean("liner") && done(p,"metals"))award(p,"suit_heat");
        if(v.getInt("anchor")>0 && done(p,"automation"))award(p,"suit_gravity");
        if(suit&&done(p,"suit_air")&&done(p,"suit_heat")&&done(p,"suit_gravity"))award(p,"suit_check");
        if(drive&&done(p,"propulsion"))award(p,"drive_ready");
        if(!returning&&stock&&done(p,"stability")){
            award(p,"return_stock");
            if(full&&food)award(p,"return_supplies");
            if(drive&&we>=1000)award(p,"warp_ready");
        }
    }
    static void warn(ServerPlayer p){
        var w=p.serverLevel();
        int need=ExpeditionStatus.missingPearls(WarpEnergySystem.getEnergy(w),WarpFeed.pearlCredits(w),p.getInventory().countItem(Items.ENDER_PEARL));
        var kit=FieldGear.read(p);
        if(need>0)p.sendSystemMessage(Component.literal("§eTanık • Dönüş payı için "+need+" Ender incisi daha gerekiyor."));
        if(!kit.climate()||kit.gravity()==0||kit.left()<60*SurfaceRules.filterCost(2,kit.sealed()))
            p.sendSystemMessage(Component.literal("§eTanık • Köz koruması eksik. Y 68 üstüne çık, gölgede kal ve gaz süreni izle."));
    }
}
