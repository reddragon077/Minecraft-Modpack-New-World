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
    private record Plan(String research, String label, int fe, int we, int iron, int copper, int dust) {
        String quote() {
            return "Araştırma • "+label+"\n"+fe+" FE  /  "+we+" WE\n"+iron+" demir, "+copper+" bakır külçesi, "+dust+" kızıltaş";
        }
        boolean ready(ServerPlayer p) {
            if (research.equals("survey")) return surveyed(p);
            if (!ChapterOne.done(p,"grid")) return false;
            return research.equals("grid") || (ChapterOne.done(p,"power") && ChapterOne.done(p,research));
        }
    }
    static boolean surveyed(ServerPlayer p) {
        return ChapterOne.done(p,"lab") || ChapterOne.done(p,"grid") ||
                (ChapterOne.done(p,"horizon") && ChapterOne.done(p,"scope")
                && ChapterOne.done(p,"link") && ChapterOne.done(p,"glass"));
    }

    private static final Plan LINK=new Plan("survey","Saha ölçümü",1250,5,2,1,1);
    private static final Map<String,Plan> STATIONS=Map.of(
            "rooms_new_world_recovery_laboratory", new Plan("survey","Saha ölçümü",5000,15,6,4,2),
            "rooms_new_world_recovery_archive", new Plan("power","Güç devresi ve çalışan reaktör",9000,25,8,6,4),
            "rooms_new_world_recovery_foundry", new Plan("metals","Metal ve çalışan reaktör",15000,40,12,8,6));

    private static Plan plan(String name) {
        if (STATIONS.containsKey(name)) return STATIONS.get(name);
        if (name.startsWith("hallways_") || name.startsWith("stairwells_")) return LINK;
        int n=name.endsWith("_huge")?6:name.endsWith("_x_large")?5:name.endsWith("_large")?4:
                name.endsWith("_medium")?3:name.endsWith("_small")?2:1;
        return new Plan(n>3?"metals":"grid",n>3?"Metal ve çalışan reaktör":"Güç devresi",
                4000*n,10*n,4*n,2*n,n);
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
        Plan cost=plan(structure.name);
        if (!cost.ready(p))
            return deny(p,"Kilitli • "+cost.label+(cost.research.equals("survey")?" için ufuk, dürbün, gemi bağlantısı ve cam gerekir.":"."));
        var level=p.serverLevel();
        String id=m.getId();
        long reserve=ShipRoomRegistry.feEmergencyReserve(id);
        if (!stock(p,Items.IRON_INGOT,cost.iron,false) || !stock(p,Items.COPPER_INGOT,cost.copper,false)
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
            stock(p,Items.IRON_INGOT,cost.iron,true);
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
