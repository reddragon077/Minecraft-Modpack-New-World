import appeng.api.stacks.AEItemKey;
import appeng.menu.me.common.MEStorageMenu;
import appeng.menu.me.crafting.CraftAmountMenu;
import appeng.menu.me.crafting.CraftConfirmMenu;
import appeng.parts.reporting.ItemTerminalPart;
import appeng.helpers.InventoryAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import java.util.List;

/** Test harness only. The harness provides the isolated network and schedules each step on its own thread. */
public final class MachineOrderAudit {
    private MachineOrderAudit(){}
    private static final AEItemKey DISH = AEItemKey.of(BuiltInRegistries.ITEM.get(
        ResourceLocation.parse("newworldcore:bridge_sandwich")));
    private static final List<AEItemKey> FOOD = List.of(
        AEItemKey.of(Items.BREAD), AEItemKey.of(Items.COOKED_SALMON), AEItemKey.of(Items.CARROT));

    // Call on the server before the order and once the job has left the CPU.
    public static void check(ServerPlayer player, ItemTerminalPart terminal, BlockPos hob, boolean complete){
        var node = terminal.getGridNode();
        if(node==null || !node.isActive())throw new AssertionError("Terminal offline");
        var grid = node.getGrid();
        var service = grid.getCraftingService();
        if(!service.isCraftable(DISH)||service.getCpus().isEmpty()||service.getCpus().stream().anyMatch(c->c.isBusy()))
            throw new AssertionError("Expected the sandwich pattern and an idle CPU");
        var stocks = grid.getStorageService().getInventory().getAvailableStacks();
        for(var key: FOOD){
            if(stocks.get(key)!=(complete?0:64)||player.getInventory().countItem(key.getItem())!=0)
                throw new AssertionError("Unexpected stock of "+key);
        }
        if(stocks.get(DISH)!=(complete?64:0)||player.getInventory().countItem(DISH.getItem())!=0)
            throw new AssertionError("Wrong output quantity");
        var handler=player.serverLevel().getCapability(Capabilities.ItemHandler.BLOCK,hob,Direction.NORTH);
        if(handler==null||handler.getSlots()!=24)throw new AssertionError("Missing hob inventory");
        for(int i=0;i<handler.getSlots();i++)if(!handler.getStackInSlot(i).isEmpty())
            throw new AssertionError("Unexpected stack in hob slot "+i);
    }

    // Call on the client, waiting for the next menu or plan to arrive between actions.
    public static boolean request(MEStorageMenu menu){
        if(menu.getClientRepo()==null)return false;
        for(var entry:menu.getClientRepo().getAllEntries()){
            if(DISH.equals(entry.getWhat())&&entry.isCraftable()){
                menu.handleInteraction(entry.getSerial(),InventoryAction.AUTO_CRAFT);
                return true;
            }
        }
        return false;
    }
    public static void quantity(CraftAmountMenu menu){
        if(!DISH.equals(menu.getWhatToCraft().what()))throw new AssertionError("Unexpected target");
        menu.confirm(64,false,false);
    }
    public static void start(CraftConfirmMenu menu){
        if(menu.getPlan()==null||menu.getPlan().isSimulation())throw new AssertionError("Incomplete plan");
        menu.startJob();
    }
    public static boolean received(MEStorageMenu menu){
        if(menu.getClientRepo()==null)return false;
        for(var entry:menu.getClientRepo().getAllEntries())
            if(DISH.equals(entry.getWhat())&&entry.getStoredAmount()==64)return true;
        return false;
    }
}
