package net.newworld.player;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import static net.newworld.player.DeckBlocks.*;

@EventBusSubscriber(modid="newworldcore")
public final class DeckMenu extends AbstractContainerMenu {
    static MenuType<DeckMenu> type;
    @SubscribeEvent public static void register(RegisterEvent event){
        event.register(Registries.MENU,ResourceLocation.parse("newworldcore:deck_panel"),
            ()->type=IMenuTypeExtension.create((id,inv,buf)->new DeckMenu(id,inv,buf.readUtf(32),null)));
    }
    record Snapshot(int window,CompoundTag view) implements CustomPacketPayload {
        static final Type<Snapshot> TYPE=new Type<>(ResourceLocation.parse("newworldcore:deck_view"));
        static final StreamCodec<RegistryFriendlyByteBuf,Snapshot> CODEC=StreamCodec.of(
            (buf,msg)->{buf.writeVarInt(msg.window);buf.writeNbt(msg.view);},
            buf->new Snapshot(buf.readVarInt(),buf.readNbt()));
        public Type<Snapshot> type(){return TYPE;}
    }
    record Rename(int window,String text) implements CustomPacketPayload {
        static final Type<Rename> TYPE=new Type<>(ResourceLocation.parse("newworldcore:room_name"));
        static final StreamCodec<RegistryFriendlyByteBuf,Rename> CODEC=StreamCodec.of(
            (buf,msg)->{buf.writeVarInt(msg.window);buf.writeUtf(msg.text,24);},
            buf->new Rename(buf.readVarInt(),buf.readUtf(24)));
        public Type<Rename> type(){return TYPE;}
    }
    record OpenStops() implements CustomPacketPayload {
        static final Type<OpenStops> TYPE=new Type<>(ResourceLocation.parse("newworldcore:room_list"));
        static final StreamCodec<RegistryFriendlyByteBuf,OpenStops> CODEC=StreamCodec.unit(new OpenStops());
        public Type<OpenStops> type(){return TYPE;}
    }
    @SubscribeEvent public static void payload(RegisterPayloadHandlersEvent e){
        e.registrar("1").playToClient(Snapshot.TYPE,Snapshot.CODEC,(s,ctx)->{
            if(ctx.player().containerMenu instanceof DeckMenu m && m.containerId==s.window && s.view!=null)m.view=s.view;
        }).playToServer(Rename.TYPE,Rename.CODEC,(s,ctx)->{
            if(ctx.player() instanceof ServerPlayer p && p.containerMenu instanceof DeckMenu m && m.containerId==s.window
                && m.kind.equals("stop") && m.allowed(p)){
                m.respond(RoomStops.get(m.world).change(m.world,m.pos,s.text,false));
            }
        }).playToServer(OpenStops.TYPE,OpenStops.CODEC,(s,ctx)->{
            if(ctx.player() instanceof ServerPlayer p && p.containerMenu==p.inventoryMenu && holding(p)){
                if(p.isSpectator() || !p.mayBuild() || (!demo(p)&&!Expedition.aboard(p))){
                    p.displayClientMessage(Component.literal("Oda noktaları kendi geminde kullanılabilir."),true);return;
                }
                open(p,null,"list");
            }
        });
    }
    static boolean holding(ServerPlayer p){return tablet(p.getMainHandItem())||tablet(p.getOffhandItem());}
    static void open(ServerPlayer p,BlockPos at,String kind){
        if(!LifeDeck.allowPanel(p,kind))return;
        p.openMenu(new SimpleMenuProvider((id,inv,who)->new DeckMenu(id,inv,kind,at),
            Component.literal("Tanık")),buf->buf.writeUtf(kind,32));
        if(at!=null && p.containerMenu instanceof DeckMenu menu && menu.kind.equals(kind)
                && at.equals(menu.pos) && menu.stillValid(p))LifeDeck.inspect(p,at,kind);
    }

    final String kind;
    final BlockPos pos;
    private final ServerPlayer user;
    private final ServerLevel world;
    private final String block;
    private final net.minecraft.world.level.block.entity.BlockEntity anchor;
    private final MatrixStation.Display station;
    private final MatrixBank bank;
    private final MatrixService service;
    private final EchoSurvey echo;
    private final Helm helm;
    private final CloneRecovery.Route recovery;
    private final ShipMachine.Hub hub;
    private final List<RoomStops.Stop> stops;
    private int page;
    private int choice;
    private final CompoundTag catalogue=new CompoundTag();
    private RoomStops.Stop selected;
    private RoomStops.Cost quote;
    private long next,refresh,until;
    private String message="";
    CompoundTag view=new CompoundTag();

    DeckMenu(int id,Inventory inv,String kind,BlockPos pos){
        super(type,id);
        this.kind=kind;this.pos=pos;
        user=inv.player instanceof ServerPlayer p?p:null;
        world=user==null?null:user.serverLevel();
        echo=world!=null&&kind.equals("echo")?new EchoSurvey(user,pos):null;
        recovery=world!=null&&(kind.equals("recovery")||kind.equals("helm"))?new CloneRecovery.Route():null;
        helm=world!=null&&kind.equals("helm")?new Helm(user):null;
        hub=world!=null&&(kind.equals("aux")||kind.equals("mine"))?ShipMachine.find(world,pos):null;
        boolean machine=world!=null&&kind.equals("bank")&&pos!=null;
        service=machine?new MatrixService():null;
        station=machine&&MatrixStation.part(world.getBlockState(pos))?MatrixStation.find(world,pos):null;
        bank=!machine?null:station!=null?station.bank():MatrixBank.containing(pos);
        anchor=world!=null&&kind.equals("stop")?world.getBlockEntity(pos):
                bank!=null?MatrixBank.anchor(world,bank.port):null;
        block=world==null||pos==null?"":key(world.getBlockState(pos));
        stops=world!=null&&kind.equals("list")?RoomStops.get(world).active(world):List.of();
        if(user!=null&&kind.equals("galley_hob"))Galley.catalogue(user,catalogue);
    }
    ShipPorts.Port supplies(){
        if(world==null||pos==null)return null;
        return ShipPorts.existing(world,hub!=null?hub.getBlockPos():station!=null?station.getBlockPos():pos);
    }
    boolean garden(){return kind.equals("grow_bed")||kind.equals("grow_lamp");}
    private BlockPos bed(){return kind.equals("grow_lamp")?pos.below(2):pos;}
    @Override public ItemStack quickMoveStack(Player p,int index){return ItemStack.EMPTY;}
    @Override public boolean stillValid(Player p){
        if(user==null)return true;
        if(echo!=null||kind.equals("recovery"))return p==user && user.isAlive() && !user.isSpectator()
                && user.serverLevel()==world && "crew".equals(Expedition.state(user).getString("mode"));
        if(p!=user || !user.isAlive() || user.serverLevel()!=world || !p.mayBuild() || p.isSpectator()
                || (!demo(user)&&!Expedition.aboard(user)))return false;
        if(kind.equals("list"))return holding(user);
        return LifeDeck.available(user,kind) && world.hasChunkAt(pos) && user.canInteractWithBlock(pos,1) && is(world,pos,block)
            && (!kind.equals("helm") || block.equals("newworldcore:decor_console")&&Expedition.aboard(user))
            && (!kind.equals("mine") || Expedition.aboard(user)&&(hub==null?block.equals("newworldcore:mining_terminal"):
                    hub.device()==ShipMachine.Device.MINING&&hub.complete(world)&&hub.contains(pos)))
            && (!kind.equals("aux") || hub!=null&&hub.complete(world)&&hub.contains(pos)&&Expedition.aboard(user))
            && (!kind.equals("bank") || bank!=null&&MatrixBank.valid(user,bank.port,anchor)
                && (station==null || !station.isRemoved()&&world.hasChunkAt(station.getBlockPos())
                    &&world.getBlockEntity(station.getBlockPos())==station&&station.bank()==bank&&station.contains(pos)))
            && (!kind.equals("stop") || (holding(user)&&anchor!=null&&world.getBlockEntity(pos)==anchor));
    }
    private boolean allowed(Player p){
        if(p.containerMenu!=this || !stillValid(p) || world.getGameTime()<next)return false;
        next=world.getGameTime()+3;return true;
    }
    private void respond(String text){
        message=text;until=world.getGameTime()+80;refresh=0;
        user.getInventory().setChanged();
        broadcastChanges();
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(user==null||!allowed(p))return false;
        if(echo!=null){
            if(id<1||id>24||!getCarried().isEmpty())return false;
            respond(echo.receive(user,id));
            return true;
        }
        if(kind.equals("recovery")||kind.equals("helm")&&id>=CloneRecovery.PLAN&&id<=CloneRecovery.CANCEL){
            if(id<CloneRecovery.PLAN||id>CloneRecovery.CANCEL||!getCarried().isEmpty())return false;
            respond(recovery.act(user,id));
            return true;
        }
        if(id==240&&getCarried().isEmpty()&&pos!=null){
            PortMenu.open(user,garden()?bed():pos,kind.equals("galley_hob")?choice:-1);
            return true;
        }
        if(kind.equals("galley_hob")||garden()){
            int limit=garden()?Hydroponics.CROPS.size():Galley.BOOK.size();
            if(id>=Galley.SELECT&&id<Galley.SELECT+limit){
                choice=id-Galley.SELECT;respond("");
            }else if(id==Galley.PREPARE+choice && view.getInt("selected")==choice && view.getBoolean("can")){
                if(garden()&&view.getInt("stage")!=world.getBlockState(bed()).getOptionalValue(GROWTH).orElse(-1))return false;
                respond(garden()?Hydroponics.panel(user,bed(),choice,new CompoundTag(),true)
                    :Galley.prepare(user,choice,new CompoundTag(),true));
            }else return false;
        }else if(kind.equals("helm")){
            String result=helm.act(user,id,view);
            if(result==null)return false;
            if(user.containerMenu==this)respond(result);
        }else if(kind.equals("bank")){
            if(!getCarried().isEmpty()||station!=null&&!station.complete(world))return false;
            if(id>=MatrixService.CHECK&&id<=MatrixService.RESUME)respond(service.act(user,bank,id));
            else if(id>=80&&id<120)respond(bank.insert(user,id-80,view));
            else return false;
        }else if(kind.equals("mine")){
            if(id>=10&&id<20)respond(MachineParts.changeMining(user,id));
            else if(id==1)respond(Auxiliary.toggle(user));
            else if(id==2){
                var at=hub==null?pos:hub.getBlockPos().relative(hub.face().getOpposite());
                var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at),
                        net.minecraft.core.Direction.UP,at,false);
                net.newworld.mining.MiningTerminalGuiBootstrap.onRightClick(
                    new net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(
                        user,net.minecraft.world.InteractionHand.MAIN_HAND,at,hit));
            }else return false;
        }else if(kind.equals("aux")){
            if(id<1||id>3)return false;
            respond(Auxiliary.action(user,hub,id));
        }else if(kind.equals("stop")){
            if(id!=1)return false;
            respond(RoomStops.get(world).change(world,pos,"",true));
        }else if(kind.equals("list")){
            if(id>=10&&id<10+stops.size()&&id<74&&(id-10)/4==page){
                selected=stops.get(id-10);quote=RoomStops.cost(user,selected);
            }else if(id==1 && page>0){page--;selected=null;}
            else if(id==2 && (page+1)*4<stops.size()){page++;selected=null;}
            else if(id==3&&selected!=null){
                String err=RoomStops.get(world).travel(user,selected,quote);
                if(err.isEmpty()){
                    user.closeContainer();
                    user.displayClientMessage(Component.literal("Varış  /  "+selected.name()),true);return true;
                }
                selected=null;respond(err);return true;
            }else return false;
            respond("");
        }else{
            if(id!=1)return false;
            respond(DeckLife.panel(user,pos,kind,new CompoundTag(),true));
        }
        return true;
    }
    @Override public void broadcastChanges(){
        super.broadcastChanges();
        if(echo!=null&&user.containerMenu==this&&stillValid(user))echo.update(user);
        if(user==null||user.containerMenu!=this||refresh>world.getGameTime()||!stillValid(user))return;
        refresh=world.getGameTime()+10;
        var v=new CompoundTag();
        v.putBoolean("demo",demo(user));
        if(kind.equals("galley_hob")||garden()){
            v.putInt("selected",choice);
            if(!garden())v.merge(catalogue);
            v.putString("hint",garden()?Hydroponics.panel(user,bed(),choice,v,false):Galley.prepare(user,choice,v,false));
        }else if(echo!=null){
            echo.snapshot(user,v);
        }else if(recovery!=null){
            if(helm!=null)helm.snapshot(user,v);
            recovery.snapshot(user,v);
        }else if(kind.equals("bank")){
            if(bank!=null){bank.snapshot(user,v);service.view(user,bank,v);}
        }else if(kind.equals("mine")){
            Auxiliary.miningView(user,v);
        }else if(kind.equals("aux")){
            Auxiliary.view(user,hub,v);
        }else if(kind.equals("stop")){
            var old=RoomStops.get(world).lookup(world,pos);
            boolean on=old!=null&&old.enabled();
            v.putString("name",old==null?"":old.name());
            DeckLife.lines(v,"Oda noktası  /  "+(on?"Açık":"Kapalı"),"Geri alma işlevi değişmez.",
                "Tanık tableti ile tekrar düzenleyebilirsin.","",on?"Ulaşımı kapat":"Ulaşımı aç");
        }else if(kind.equals("list")){
            v.putString("title","Oda noktaları   "+(page+1)+" / "+Math.max(1,(stops.size()+3)/4));
            v.putInt("start",page*4);v.putInt("total",stops.size());
            for(int i=0;i<4&&i+page*4<stops.size();i++)v.putString("row"+i,stops.get(i+page*4).name());
            if(selected!=null){
                v.putString("target",selected.name());v.putString("cost",quote.label());
            }
        }else{
            String hint=DeckLife.panel(user,pos,kind,v,false);
            v.putString("hint",hint);
        }
        if(world.getGameTime()<until&&!message.isBlank())v.putString("hint",message);
        if(!v.equals(view)){view=v;PacketDistributor.sendToPlayer(user,new Snapshot(containerId,v));}
    }
}
