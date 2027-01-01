package net.newworld.player;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid="newworldcore")
public final class StationProtocol {
    private StationProtocol(){}
    static MenuType<StationMenu> menu;
    @SubscribeEvent public static void register(RegisterEvent event){
        event.register(Registries.MENU,ResourceLocation.parse("newworldcore:tanik_station"),
            () -> menu=IMenuTypeExtension.create((id,inv,buf)->{
                int kind=buf.readUnsignedByte();
                if(kind>=StationMenu.TITLES.length)throw new IllegalArgumentException("Unknown station type "+kind);
                return new StationMenu(id,inv,kind,null,null);
            }));
    }
    // Vanilla container slots and buttons carry all input. This packet only mirrors display data.
    record Snapshot(int window,CompoundTag view) implements CustomPacketPayload {
        static final Type<Snapshot> TYPE=new Type<>(ResourceLocation.parse("newworldcore:station_view"));
        static final StreamCodec<RegistryFriendlyByteBuf,Snapshot> CODEC=StreamCodec.of(
            (buf,msg)->{buf.writeVarInt(msg.window);buf.writeNbt(msg.view);},
            buf->new Snapshot(buf.readVarInt(),buf.readNbt()));
        public Type<Snapshot> type(){return TYPE;}
    }
    @SubscribeEvent public static void payload(RegisterPayloadHandlersEvent e){
        e.registrar("1").playToClient(Snapshot.TYPE,Snapshot.CODEC,(s,ctx)->{
            if(ctx.player().containerMenu instanceof StationMenu m && m.containerId==s.window && s.view!=null)
                m.view=s.view;
            else if(ctx.player().containerMenu instanceof PortMenu port && port.containerId==s.window && s.view!=null)
                port.status=s.view.getString("info");
        });
    }
}
