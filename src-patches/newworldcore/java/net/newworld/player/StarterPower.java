package net.newworld.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.newworld.core.LongFEEnergySystem;
import net.newworld.core.ShipRoomRegistry;
import owmii.powah.block.reactor.ReactorTile;

/** Only the installed bridge starter is wired to this auxiliary input. */
final class StarterPower {
    private static final BlockPos SOCKET=new BlockPos(7,110,-27);
    private StarterPower() {}

    static void poll(ServerPlayer p,String ship) {
        var level=p.serverLevel();
        if (!level.hasChunkAt(SOCKET) || !(level.getBlockEntity(SOCKET) instanceof ReactorTile reactor)
                || !reactor.isBuilt() || !BuiltInRegistries.BLOCK.getKey(reactor.getBlockState().getBlock())
                .toString().equals("powah:reactor_starter") || Expedition.owner(p)==null) return;
        var state=Expedition.state(p);
        if (!state.getBoolean("starterFuel84")) {
            state.putBoolean("starterFuel84",true);
            Expedition.give(p,"powah:uraninite",8);
            Expedition.give(p,"minecraft:coal",4);
            Expedition.give(p,"minecraft:redstone",4);
            p.sendSystemMessage(Component.literal("§bMakine güvertesi • İlk yakıt çantanda. Powah reaktörü 7 / 110 / −27."));
        }
        if (reactor.isRunning() && reactor.calcProduction()>0 && ChapterOne.done(p,"grid"))
            ChapterOne.award(p,"power");
        if (ShipRoomRegistry.feIoModules(ship)<1) return;
        // Poll once per 40 ticks. Respect wired consumers, the actual remaining
        // reactor buffer and the ship's free capacity. Never grant nominal output.
        long limit=40L*(CrewSkills.has(p,"muhendislik","fuel")?110:100);
        long offer=reactor.getEnergy().extractEnergy(limit,true);
        if (offer<=0) return;
        long room=LongFEEnergySystem.add(level,ship,offer,true);
        if (room<=0) return;
        long sent=reactor.getEnergy().extractEnergy(room,false);
        long received=LongFEEnergySystem.add(level,ship,sent,false);
        if (sent>received) reactor.getEnergy().setStored(reactor.getEnergy().getStored()+sent-received);
        reactor.setChanged();
    }
}
