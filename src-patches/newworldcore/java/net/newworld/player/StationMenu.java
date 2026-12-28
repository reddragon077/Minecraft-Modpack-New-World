package net.newworld.player;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.newworld.core.*;
import net.newworld.navigation.*;
import static net.newworld.player.ChapterOne.*;

/** Server-owned, short-lived station. No world storage and no client-specified recipes. */
public final class StationMenu extends AbstractContainerMenu {
    static final int LAB=0, ARCHIVE=1, FOUNDRY=2;
    static final int APPLY=0, CHARGE=1, PREV=2, NEXT=3, SELECT=4, CANCEL=7, DURATION=60;
    static final String[] NODES={"grid","metals","patterns","network","automation","synthesis"};
    static final String[] TITLES={"Saha laboratuvarı","Seyir arşivi","Dökümhane"};
    final int kind;
    final StationSlots tray=new StationSlots();
    CompoundTag view=new CompoundTag();
    private final ServerPlayer operator;
    private final ServerLevel level;
    private final BlockPos access,center;
    private final String ship;
    private String feedback="", target;
    private int feedbackUntil;
    private int page, nextUpdate, lastButton=-1;
    private long start=-1;
    private ItemStack pending=ItemStack.EMPTY;
    private final String[] keys=new String[3];

    static void open(ServerPlayer p,BlockPos access,BlockPos center,int kind){
        if(!Expedition.aboard(p) || Expedition.owner(p)==null || !p.canInteractWithBlock(access,1.0)
                || !RecoveryRooms.matches(p.serverLevel(),access,center,kind))return;
        p.openMenu(new SimpleMenuProvider((id,inv,player)->new StationMenu(id,inv,kind,access,center),
                Component.literal(TITLES[kind])),buf->buf.writeByte(kind));
    }
    StationMenu(int id, Inventory inv,int kind,BlockPos access,BlockPos center){
        super(StationProtocol.menu,id);
        this.kind=kind;
        this.access=access;
        this.center=center;
        operator=inv.player instanceof ServerPlayer p?p:null;
        level=operator==null?null:operator.serverLevel();
        ship=operator==null?"":Expedition.owner(operator).getId();
        addSlot(new Slot(tray,0,236,64){
            public boolean mayPlace(ItemStack s){return !busy() && accepts(s);}
            public boolean mayPickup(Player p){return !busy();}
        });
        addSlot(new Slot(tray,1,287,64){
            public boolean mayPlace(ItemStack s){return kind==LAB && isCard(s);}
            public boolean isActive(){return kind==LAB;}
        });
        addSlot(new Slot(tray,2,338,64){
            public boolean mayPlace(ItemStack s){return false;}
            public boolean isActive(){return kind!=ARCHIVE;}
        });
        for(int row=0;row<3;row++)for(int x=0;x<9;x++)
            addSlot(new Slot(inv,9+row*9+x,23+x*19,143+row*19));
        for(int x=0;x<9;x++)addSlot(new Slot(inv,x,23+x*19,204));
    }
    static String key(ItemStack s){return BuiltInRegistries.ITEM.getKey(s.getItem()).toString();}
    static boolean isCard(ItemStack s){
        return switch(key(s)){
            case "kubejs:grid_board","kubejs:network_board","kubejs:synthesis_board"->true;
            default->false;
        };
    }
    boolean accepts(ItemStack s){
        String id=key(s);
        if(kind==ARCHIVE)return id.startsWith("kubejs:infinity_") || id.equals("minecraft:paper")
                || id.equals("minecraft:amethyst_shard") || id.equals("ae2:item_storage_cell_1k");
        if(ProductionChamber.PRODUCTS.containsKey(id))return true;
        return kind==LAB && (id.startsWith("kubejs:expedition_") || switch(id){
            case "minecraft:copper_ingot","minecraft:coal","minecraft:charcoal","minecraft:redstone",
                 "mekanism:basic_control_circuit","ae2:logic_processor","ae2:fluix_crystal" -> true;
            default -> false;
        });
    }
    public boolean stillValid(Player player){
        if(operator==null)return true;
        if(player!=operator || !player.isAlive() || player.isSpectator() || !player.mayBuild()
                || player.level()!=level || !player.canInteractWithBlock(access,1.0)
                || !RecoveryRooms.matches(level,access,center,kind) || !Expedition.aboard(operator))return false;
        var owner=Expedition.owner(operator);
        return owner!=null && owner.getId().equals(ship);
    }
    @Override public void removed(Player p){
        super.removed(p);
        if(operator!=null)clearContainer(p,tray);
        start=-1;
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0 || index>=slots.size())return ItemStack.EMPTY;
        Slot from=slots.get(index);
        if(!from.hasItem() || !from.mayPickup(p))return ItemStack.EMPTY;
        var s=from.getItem();
        var copy=s.copy();
        boolean moved;
        if(index<3)moved=moveItemStackTo(s,3,slots.size(),true);
        else if(kind==LAB && isCard(s))moved=moveItemStackTo(s,1,2,false);
        else if(!busy() && accepts(s))moved=moveItemStackTo(s,0,1,false);
        else moved=index<30?moveItemStackTo(s,30,39,false):moveItemStackTo(s,3,30,false);
        if(!moved)return ItemStack.EMPTY;
        if(s.isEmpty())from.setByPlayer(ItemStack.EMPTY);
        else from.setChanged();
        from.onTake(p,s);
        return copy;
    }
    boolean busy(){return operator==null?view.getInt("time")>0:start>=0;}
    private int machines(){return ProductionChamber.checkRoom(level,center,kind==FOUNDRY);}
    private void finish(String message){
        start=-1;
        pending=ItemStack.EMPTY;
        feedbackUntil=operator.tickCount+120;
        feedback=message.replace(" • /nw1","").replace(" /nw1","").replace("CHAMBER // POWER LOST","Enerji kesildi.");
        tray.setChanged();
        nextUpdate=0;
    }
    @Override public boolean clickMenuButton(Player player,int id){
        if(operator==null || operator.containerMenu!=this || !stillValid(player) || lastButton==operator.tickCount)return false;
        lastButton=operator.tickCount;
        feedbackUntil=operator.tickCount+120;
        nextUpdate=0;
        try {
            if(busy()){
                if(id!=CANCEL)return false;
                finish("Döküm iptal edildi. Malzeme korunuyor.");
            }else if(machines()==0){
                finish("Kapıyı kapat. Bölmeyi ve makineleri kontrol et.");
            }else if(id==CHARGE && kind==LAB){
                finish(ExpeditionKit.charge(operator));
            }else if(id==APPLY){
                if(!tray.output().isEmpty())finish("Önce ürünü al.");
                else if(tray.input().isEmpty())finish("Malzeme yuvasına bir eşya koy.");
                else if(kind==ARCHIVE && Set.of("minecraft:paper","minecraft:amethyst_shard").contains(key(tray.input()))
                        && (target==null || target.isEmpty() || ArchiveRecords.select(NavigationDiscoverySavedData.get(level),ship,target)==null))
                    finish("Kayıtlar’dan taradığın yapıyı seç.");
                else if(kind!=FOUNDRY)finish(ChapterOne.run(operator,center,tray));
                else {
                    String error=ProductionChamber.run(operator,center,tray,true);
                    if(error!=null)finish(error);
                    else {
                        start=level.getGameTime();
                        pending=tray.input().copy();
                        feedback="Döküm sürüyor. Kapatırsan işlem iptal edilir.";
                    }
                }
            }else if(kind==ARCHIVE && id>=PREV && id<SELECT+3){
                if(id==PREV || id==NEXT){
                    page=Math.max(0,page+(id==NEXT?1:-1));
                    feedback="";
                }else{
                    var db=NavigationDiscoverySavedData.get(level);
                    String wanted=keys[id-SELECT];
                    var d=wanted==null?null:ArchiveRecords.select(db,ship,wanted);
                    target=d==null?"":wanted;
                    feedback=d==null?"Kayıt yenilendi. Hedefi tekrar seç.":"Hedef seçildi • "+d.label;
                }
            }else return false;
        }catch(Exception e){failure(e);}
        broadcastChanges();
        return true;
    }
    private void failure(Exception e){
        System.err.println("[NewWorld] station "+kind+" "+e);
        finish("Bağlantı kesildi. Odayı kontrol et.");
    }
    private void archive(CompoundTag data){
        var db=NavigationDiscoverySavedData.get(level);
        if(target==null)target=ArchiveRecords.selected(db,ship);
        var list=ArchiveRecords.list(db,ship);
        var chosen=list.stream().filter(e->e.getKey().equals(target)).map(Map.Entry::getValue).findFirst().orElse(null);
        if(chosen!=null)data.putString("target",chosen.label+" • L"+Navigation0610DiscoveryRuntime.analysisLevel(chosen));
        page=Math.min(page,Math.max(0,(list.size()-1)/3));
        data.putInt("records",list.size());
        data.putInt("page",page);
        for(int i=0;i<3;i++){
            int index=page*3+i;
            keys[i]=null;
            if(index>=list.size())continue;
            var d=list.get(index).getValue();
            keys[i]=list.get(index).getKey();
            data.putString("row"+i,d.label+"  •  L"+Navigation0610DiscoveryRuntime.analysisLevel(d));
            data.putString("xyz"+i,d.dimension+"   "+d.x+" / "+d.y+" / "+d.z);
            if(keys[i].equals(target))data.putInt("selected",i+1);
        }
        int i=0;
        for(var r:Expedition.ROUTES){
            data.putBoolean("route"+i,done(operator,"route_"+r.key()));
            data.putBoolean("sample"+i,done(operator,"sample_"+r.key()));
            i++;
        }
        data.putInt("paper",CrewSkills.has(operator,"kesif","survey")?1600:2000);
        data.putInt("crystal",CrewSkills.has(operator,"kesif","decode")?4800:6000);
        data.putLong("we",WarpEnergySystem.getEnergy(level));
    }
    private void refresh() throws Exception {
        CompoundTag data=new CompoundTag();
        int count=machines();
        if(count>0){
            if(kind==LAB && (done(operator,"grid") || done(operator,"horizon"))){
                award(operator,"console");
                award(operator,"lab");
            }else if(kind==ARCHIVE && done(operator,"grid"))award(operator,"archive_room");
            else if(kind==FOUNDRY && done(operator,"metals"))award(operator,"kiln");
        }
        data.putInt("machines",count);
        data.putLong("energy",LongFEEnergySystem.getEnergy(level,ship));
        data.putLong("capacity",LongFEEnergySystem.getCapacity(level,ship));
        data.putLong("reserve",ShipRoomRegistry.feEmergencyReserve(ship));
        if(!busy() && operator.tickCount>feedbackUntil)feedback="";
        data.putString("status",feedback);
        for(String node:NODES)data.putBoolean(node,done(operator,node));
        if(kind==ARCHIVE)archive(data);
        if(kind==LAB){
            data.putInt("press",CrewSkills.efficiency(operator,"press","yield"));
            data.putInt("fuel",CrewSkills.has(operator,"muhendislik","fuel")?13200:12000);
            for(String gate:List.of("casting","mined","horizon"))data.putBoolean(gate,done(operator,gate));
        }
        if(kind==FOUNDRY){
            var set=ProductionChamber.surveyed(level,ship);
            int tier=ProductionChamber.tier(count,set.size());
            data.putInt("studies",set.size());
            data.putInt("tier",tier);
            data.putBoolean("accepted",set.contains(key(tray.input())));
            data.putLong("unit",ProductionChamber.price(operator,tier,1));
            data.putInt("time",busy()?(int)Math.max(1,DURATION-(level.getGameTime()-start)):0);
        }
        if(!data.equals(view)){
            view=data;
            PacketDistributor.sendToPlayer(operator,new StationProtocol.Snapshot(containerId,data));
        }
    }
    @Override public void broadcastChanges(){
        if(operator!=null && operator.containerMenu==this && operator.tickCount>=nextUpdate){
            if(!stillValid(operator)){super.broadcastChanges();return;}
            try {
                if(busy()){
                    if(machines()==0 || !ItemStack.matches(pending,tray.input()))finish("Oda veya malzeme değişti. Döküm iptal edildi.");
                    else if(level.getGameTime()-start>=DURATION)finish(ProductionChamber.run(operator,center,tray,false));
                }
                nextUpdate=operator.tickCount+(busy()?1:10);
                refresh();
            }catch(Exception e){
                failure(e);
                nextUpdate=operator.tickCount+20;
            }
        }
        super.broadcastChanges();
    }
}
