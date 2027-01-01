package net.newworld.player;

import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.newworld.navigation.NavigationGuiBootstrap;
import net.newworld.navigation.NavigationUpgradeRuntime;

/** Authorize refits at the physical radar that opened this particular window.
 * The old scan state is shared by the entire interior, so its cached position
 * cannot identify which radar the player actually touched. */
public final class RadarAccess {
    private RadarAccess(){}
    private record Access(BlockPos at,ShipMachine.Hub hub){}
    private static final WeakHashMap<AbstractContainerMenu,Access> OPEN=new WeakHashMap<>();
    static void open(ServerPlayer p,PlayerInteractEvent.RightClickBlock event,BlockPos at,ShipMachine.Hub hub){
        var before=p.containerMenu;
        NavigationGuiBootstrap.onRightClick(event);
        if(p.containerMenu!=before&&p.containerMenu!=p.inventoryMenu)
            OPEN.put(p.containerMenu,new Access(at.immutable(),hub));
    }
    /** Extend slot 9 with the server's tuning instead of duplicating its defaults on the client. */
    public static String stats(Object data){
        double speed=1.0/NavigationUpgradeRuntime.cpuTimeMultiplier(data);
        return NavigationUpgradeRuntime.upgradeSlotLabel(data)+"|"+5*(1+NavigationUpgradeRuntime.speedLevel(data))
            +"|"+Math.round(Math.sqrt(NavigationUpgradeRuntime.classificationSq(data)))
            +"|"+String.format(java.util.Locale.ROOT,"%.1f",speed)+"|"+NavigationUpgradeRuntime.efficiencyPercent(data);
    }
    private static ShipPorts.Port port(Object player){
        if(!(player instanceof ServerPlayer p)||p.isCreative())return null;
        var access=OPEN.get(p.containerMenu);
        return access==null?null:ShipPorts.existing(p.serverLevel(),access.hub==null?access.at:access.hub.getBlockPos());
    }
    public static Object stock(Object player,String id){
        var port=port(player);
        if(port==null)return null;
        var stack=port.find(Galley.item(id).getItem());
        if(stack.isEmpty())return null;
        port.changed();return stack;
    }
    public static boolean receive(Object player,String id){
        var port=port(player);
        if(port==null)return false;
        var d=new PortWork.Draft(port);
        return d.put(Galley.item(id),false)&&d.commit();
    }
    public static boolean dispatchCpuButton(Object data,Object player,int id){
        if(id>=710&&id<=724){
            if(!(player instanceof ServerPlayer p)||!p.isAlive()||!p.mayBuild()||p.isSpectator()||!Expedition.aboard(p))return false;
            var acc=OPEN.get(p.containerMenu);
            if(acc==null||!p.canInteractWithBlock(acc.at,1))return false;
            var world=p.serverLevel();
            if(!world.hasChunkAt(acc.at))return false;
            if(acc.hub==null){
                if(!DeckBlocks.key(world.getBlockState(acc.at)).equals("newworldcore:structure_radar")
                        ||ShipMachine.find(world,acc.at)!=null)return false;
            }else if(acc.hub.getLevel()!=world||acc.hub.device()!=ShipMachine.Device.RADAR
                    ||!acc.hub.contains(acc.at)||!acc.hub.complete(world))return false;
            if(id>714&&id<720)return false;
        }
        return NavigationUpgradeRuntime.dispatchCpuButton(data,player,id);
    }
}
