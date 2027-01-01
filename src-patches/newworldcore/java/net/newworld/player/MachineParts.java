package net.newworld.player;

import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.newworld.mining.*;

/** Use the same saved rule keys as the existing excavation runtime. */
final class MachineParts {
    private MachineParts(){}
    static final String[] MINE={"range","speed","efficiency","fortune","vein"};
    static final String[] NAV={"range","speed","accuracy","cpu_speed","efficiency"};
    static String part(boolean radar,int i){
        return radar?"navigation_"+NAV[i]+"_upgrade":"mining_"+MINE[i]+"_upgrade";
    }
    static Item item(String key){return BuiltInRegistries.ITEM.get(MatrixStation.key(key));}
    static ShipPorts.Port supplies(ServerPlayer p){
        return p.containerMenu instanceof DeckMenu m?m.supplies():null;
    }
    static int stock(ServerPlayer p,String key){
        var port=supplies(p);
        return p.getInventory().countItem(item(key))+(port==null?0:port.items.getItems().stream().limit(ShipPorts.INPUT).filter(s->s.is(item(key))).mapToInt(ItemStack::getCount).sum());
    }
    static boolean take(ServerPlayer p,String key){
        Item item=item(key);
        if(item==Items.AIR)return false;
        if(p.isCreative())return true;
        var port=supplies(p);
        if(port!=null){
            var supplied=port.find(item);
            if(!supplied.isEmpty()){supplied.shrink(1);port.changed();return true;}
        }
        for(ItemStack s:p.getInventory().items)if(!s.isEmpty()&&s.is(item)){s.shrink(1);return true;}
        return false;
    }
    static void mining(ServerPlayer p,String ship,CompoundTag v){
        var w=p.serverLevel();
        for(int i=0;i<MINE.length;i++)v.putInt("level"+i,MiningUpgradeRuntime.getLevel(w,ship,i));
        v.putLong("ticks",MiningUpgradeRuntime.mineInterval(w,ship));
        v.putLong("cost",MiningUpgradeRuntime.energyCost(w,ship));
    }
    static String changeMining(ServerPlayer p,int id){
        var w=p.serverLevel();var ship=TardisStateManager.get(w).orElseThrow();
        if(!DeckLife.idle(ship)||Auxiliary.mining(ship))return "İnişi tamamla ve kazıyı durdur.";
        int i=(id-10)/2;
        boolean add=id%2==0;
        int level=MiningUpgradeRuntime.getLevel(w,ship.getId(),i);
        if(add?level>=3:level<=0)return "Kademe sınırı.";
        String key=part(false,i);
        var data=MiningTerminalSavedData.get(w);
        if(add&&!take(p,key))return "Yükseltmeyi G/Ç veya çantaya koy.";
        data.state(ship.getId()).rule("__nw_upgrade_"+MINE[i]).priority=level+(add?1:-1);
        data.touch();
        if(!add&&!p.isCreative()){
            var out=new ItemStack(item(key));
            var port=supplies(p);
            var draft=port==null?null:new PortWork.Draft(port);
            if(draft!=null&&draft.put(out,false))draft.commit();
            else if(!p.addItem(out))p.drop(out,false);
        }
        return add?"Yükseltme takıldı.":"Yükseltme çıkarıldı.";
    }
}
