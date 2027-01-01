package net.newworld.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.newworld.player.ShipPorts.Port;
import static net.newworld.player.ShipPorts.*;

@EventBusSubscriber(modid="newworldcore")
public final class PortMenu extends AbstractContainerMenu {
    static MenuType<PortMenu> type;
    final Port port;
    final BlockPos access;
    final ServerLevel world;
    final int count;
    final boolean supply,archive;
    final ContainerData data=new SimpleContainerData(7);
    final ServerPlayer viewer;
    String status="";
    final StationSlots inventory;
    @SubscribeEvent public static void register(RegisterEvent e){
        e.register(Registries.MENU,ResourceLocation.parse("newworldcore:machine_io"),()->type=
            IMenuTypeExtension.create((id,inv,buf)->new PortMenu(id,inv,null,null,buf.readBoolean(),buf.readBoolean(),buf.readBoolean())));
    }
    static void open(ServerPlayer p,BlockPos at,int choice){
        if(p.isSpectator()||!p.mayBuild()||!p.canInteractWithBlock(at,1)||!Expedition.aboard(p))return;
        var w=p.serverLevel();
        var port=ShipPorts.resolve(w,at);
        if(port==null){p.displayClientMessage(Component.literal("Bu yapıda etkin bir eşya bağlantısı yok."),true);return;}
        if(!port.accessible(p)){p.displayClientMessage(Component.literal("§e"+LifeDeck.LOCKED),true);return;}
        if(port.hob()&&choice>=0&&choice<Galley.BOOK.size()){
            String key=Galley.BOOK.get(choice).key().toString();
            if(!key.equals(port.recipe)){
                if(port.hasInputs()){
                    p.displayClientMessage(Component.literal("Tarifi değiştirmek için önce G/Ç girişlerini boşalt."),true);
                    return;
                }
                port.recipe=key;port.status="";port.changed();w.invalidateCapabilities(port.at);
            }
        }
        boolean archive=port.block.equals(ARCH);
        boolean supply=port.supply();
        var title=w.getBlockState(port.at).getBlock().getName();
        if(port.hob()&&PortWork.selected(port)!=null){
            var e=PortWork.selected(port);
            title=Galley.result(p,e,PortWork.recipe(w,e)).getHoverName().copy();
        }
        p.openMenu(new SimpleMenuProvider((id,inv,player)->new PortMenu(id,inv,at,port,port.station,supply,archive),title),
            buf->{buf.writeBoolean(port.station);buf.writeBoolean(supply);buf.writeBoolean(archive);});
    }
    PortMenu(int id,Inventory inv,BlockPos at,Port machine,boolean small,boolean supply,boolean archive){
        super(type,id);
        port=machine;access=at;this.supply=supply;this.archive=archive;
        viewer=inv.player instanceof ServerPlayer p?p:null;
        world=viewer==null?null:viewer.serverLevel();
        count=small?3:SIZE;
        inventory=machine==null?new StationSlots(count):machine.items;
        for(int i=0;i<count;i++){
            int k=i;
            int x=small?36+75*i:i<9?14+19*(i%3):i<15?90+19*((i-9)%3):166+19*((i-15)%3);
            int y=small?65:i<9?45+19*(i/3):i<15?45+19*((i-9)/3):45+19*((i-15)/3);
            addSlot(new Slot(inventory,i,x,y){
                @Override public boolean mayPlace(ItemStack s){
                    return k<(small?2:INPUT)&&(!archive||k==0)&&(port==null||port.accepts(world,k,s));
                }
                @Override public boolean isActive(){return !archive||k==0;}
            });
        }
        for(int i=0;i<36;i++)addSlot(new Slot(inv,(i+9)%36,31+19*(i%9),134+19*(i/9)+(i>=27?3:0)));
        update();addDataSlots(data);
    }
    void update(){
        if(port==null)return;
        for(int i=0;i<6;i++)data.set(i,port.sides[i]);
        data.set(6,port.enabled?1:0);
    }
    @Override public void broadcastChanges(){
        update();super.broadcastChanges();
        if(viewer==null||viewer.containerMenu!=this)return;
        String text=archive||supply?"İşlemi cihaz panelinden başlat.":!port.enabled?"Otomatik işlem duraklatıldı.":
            !port.hasInputs()&&!port.planted?"Girdi bekleniyor":port.status;
        if(!text.equals(status)){
            status=text;
            var tag=new net.minecraft.nbt.CompoundTag();
            tag.putString("info",text);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(viewer,new StationProtocol.Snapshot(containerId,tag));
        }
    }
    @Override public boolean stillValid(Player user){
        if(port==null)return world==null;
        return user instanceof ServerPlayer p&&p.serverLevel()==world&&p.isAlive()&&!p.isSpectator()&&p.mayBuild()
            &&port.accessible(p)&&p.canInteractWithBlock(access,1)&&Expedition.aboard(p)&&port.valid(world)&&port.at.equals(anchor(world,access));
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(port==null||p.containerMenu!=this||!stillValid(p)||id<0||id>6)return false;
        if(id==6){
            if(archive||supply)return false;
            port.enabled=!port.enabled;
        }else port.sides[id]=(port.sides[id]+1)%5;
        port.changed();world.invalidateCapabilities(access);
        if(!access.equals(port.at))world.invalidateCapabilities(port.at);
        broadcastChanges();return true;
    }
    @Override public ItemStack quickMoveStack(Player p,int i){
        if(i<0||i>=slots.size()||!stillValid(p))return ItemStack.EMPTY;
        var slot=slots.get(i);
        if(!slot.isActive()||!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        var stack=slot.getItem();var old=stack.copy();
        if(i<count){
            if(!moveItemStackTo(stack,count,slots.size(),true))return ItemStack.EMPTY;
        }else if(!moveItemStackTo(stack,0,count==3?2:INPUT,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.setByPlayer(ItemStack.EMPTY);else slot.setChanged();
        slot.onTake(p,stack);
        return old;
    }
}
