package net.newworld.player;

import java.util.Map;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.drgmes.dwm.common.tardis.ars.ArsStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.newworld.core.LongFEEnergySystem;
import net.newworld.core.ShipRoomRegistry;
import net.newworld.core.WarpEnergySavedData;
import net.newworld.core.WarpEnergySystem;

/** One price source for ARS previews and server-side purchases. */
public final class ShipConstruction {
    private ShipConstruction() {}
    private record Plan(String research, String label, int fe, int we, int steel, int copper, int dust) {
        String quote() {
            return "İniş • "+label+"\n"+fe+" FE  /  "+we+" WE\n"+steel+" enerjili çelik, "+copper+" bakır, "+dust+" kızıltaş";
        }
        boolean ready(ServerPlayer p) {
            return ChapterOne.done(p,"automation") && ChapterOne.done(p,research);
        }
    }
    static boolean surveyed(ServerPlayer p) {
        return ChapterOne.done(p,"lab") || ChapterOne.done(p,"grid") ||
                (ChapterOne.done(p,"horizon") && ChapterOne.done(p,"echo_data") &&
                 ChapterOne.done(p,"power") && ChapterOne.done(p,"glass"));
    }
    private static Plan plan(String name) {
        if(name.startsWith("hallways_") || name.startsWith("stairwells_"))
            return new Plan("arrived_koz","Köz",100000,25,16,8,4);
        if(name.endsWith("_huge") || name.endsWith("_x_large"))return new Plan("arrived_yarik","Yarık",100000000,5000,256,128,64);
        if(name.endsWith("_large"))return new Plan("arrived_arsiv","Arşiv",25000000,1500,192,96,48);
        if(name.endsWith("_medium"))return new Plan("arrived_kiragi","Kırağı",5000000,500,128,64,32);
        return new Plan("arrived_koz","Köz",1000000,150,64,32,16);
    }
    public static String quote(String name) { return plan(name).quote(); }
    private static boolean stock(ServerPlayer p, Item item, int count, boolean take) {
        for (var stack:p.getInventory().items) {
            if (!stack.is(item)) continue;
            int used=Math.min(count,stack.getCount());
            if (take) stack.shrink(used);
            count-=used;
            if (count==0) return true;
        }
        return false;
    }
    private static boolean deny(ServerPlayer p,String reason) {
        p.sendSystemMessage(Component.literal("§eARS • "+reason));
        return false;
    }

    // Called synchronously at the DWM packet's sole placement site. A failed or
    // obstructed structure returns all reservations. Only vanilla stacks are charged.
    public static boolean build(ArsStructure structure,Player actor,TardisStateManager m,BlockPos pos) {
        if (structure==null || !(actor instanceof ServerPlayer p) || p.isSpectator() || !p.mayBuild()
                || !p.server.isSameThread() || m.isBroken() || m.getWorld()!=p.serverLevel()
                || !p.canInteractWithBlock(pos,1.0) || !p.level().hasChunkAt(pos)
                || !p.getUUID().equals(m.getOwner()) || Expedition.owner(p)!=m) return false;
        if (p.isCreative()) return structure.place(p,m,pos);
        if(structure.name.startsWith("rooms_new_world_recovery_"))return deny(p,"Bu istasyon mevcut güverteye kurulur.");
        Item steel=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("powah:steel_energized"));
        Plan cost=plan(structure.name);
        if (!cost.ready(p))
            return deny(p,"Elektronik araştırması ve "+cost.label+" gezegenine iniş gerekli.");
        var level=p.serverLevel();
        String id=m.getId();
        long reserve=ShipRoomRegistry.feEmergencyReserve(id);
        if (!stock(p,steel,cost.steel,false) || !stock(p,Items.COPPER_INGOT,cost.copper,false)
                || !stock(p,Items.REDSTONE,cost.dust,false)) return deny(p,"Envanterde malzeme eksik. "+cost.quote());
        if (WarpEnergySystem.getEnergy(level)<cost.we || LongFEEnergySystem.consume(level,id,cost.fe,reserve,true)!=cost.fe)
            return deny(p,"Acil rezervin üstünde enerji gerekiyor. "+cost.quote());

        long paid=LongFEEnergySystem.consume(level,id,cost.fe,reserve,false);
        int warp=0;
        boolean placed=false;
        try {
            if (paid!=cost.fe || (warp=WarpEnergySystem.consume(level,cost.we))!=cost.we) return false;
            placed=structure.place(p,m,pos);
            if (!placed) return false;
            stock(p,steel,cost.steel,true);
            stock(p,Items.COPPER_INGOT,cost.copper,true);
            stock(p,Items.REDSTONE,cost.dust,true);
            p.getInventory().setChanged();
            p.sendSystemMessage(Component.literal("§bARS • İnşa edildi. "+cost.quote()));
            return true;
        } finally {
            if (!placed) {
                if (paid>0) LongFEEnergySystem.add(level,id,paid,false);
                if (warp>0) {
                    var bank=p.server.overworld().getDataStorage().computeIfAbsent(WarpEnergySavedData.FACTORY,WarpEnergySavedData.DATA_NAME);
                    bank.addEnergy(id,warp,bank.getEnergy(id)+warp);
                }
            }
        }
    }
}
