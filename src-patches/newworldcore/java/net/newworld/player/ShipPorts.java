package net.newworld.player;

import java.util.*;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import static net.newworld.player.DeckBlocks.*;

/** A position in one interior owns the slots, even for legacy KubeJS blocks without a block entity. */
@EventBusSubscriber(modid="newworldcore")
public final class ShipPorts extends SavedData {
    static final String LAB="kubejs:research_console", ARCH="kubejs:archive_console";
    static final int INPUT=9, RESULT=15, SIZE=24;
    private static final Set<String> DIRECT=Set.of("galley_hob","galley_sink","grow_bed","med_chair","rinse_column");
    private static final Set<Block> BLOCKS=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Set<Block> ANCHORS=Collections.newSetFromMap(new IdentityHashMap<>());
    private final Map<BlockPos,Port> ports=new LinkedHashMap<>();
    private static final Factory<ShipPorts> FACTORY=new Factory<>(ShipPorts::new,ShipPorts::load);
    static ShipPorts of(ServerLevel w){return w.getDataStorage().computeIfAbsent(FACTORY,"newworld_machine_io");}
    private static ShipPorts load(CompoundTag root,HolderLookup.Provider reg){
        var store=new ShipPorts();
        for(var t:root.getList("ports",Tag.TAG_COMPOUND)){
            var row=(CompoundTag)t;
            var at=BlockPos.of(row.getLong("pos"));
            var port=store.new Port(at,row.getString("block"));
            ContainerHelper.loadAllItems(row,port.items.getItems(),reg);
            port.recipe=row.getString("recipe");
            port.enabled=row.getBoolean("auto");port.planted=row.getBoolean("planted");
            int sides=row.getInt("sides");
            for(int i=0;i<6;i++)port.sides[i]=Math.min(4,(sides>>(3*i))&7);
            store.ports.put(at,port);
        }
        return store;
    }
    @Override public CompoundTag save(CompoundTag t,HolderLookup.Provider reg){
        var list=new ListTag();
        for(var port:ports.values()){
            var row=ContainerHelper.saveAllItems(new CompoundTag(),port.items.getItems(),reg);
            row.putLong("pos",port.at.asLong());row.putString("block",port.block);
            row.putString("recipe",port.recipe);row.putBoolean("auto",port.enabled);row.putBoolean("planted",port.planted);
            int sides=0;
            for(int i=0;i<6;i++)sides|=port.sides[i]<<(3*i);
            row.putInt("sides",sides);list.add(row);
        }
        t.put("ports",list);return t;
    }
    @SubscribeEvent public static void capabilities(RegisterCapabilitiesEvent e){
        var reg=BuiltInRegistries.BLOCK;
        for(var name:DIRECT)ANCHORS.add(reg.get(MatrixStation.key(name)));
        for(var name:List.of(LAB,ARCH,"newworldcore:structure_radar","newworldcore:mining_terminal"))ANCHORS.add(reg.get(ResourceLocation.parse(name)));
        for(var d:ShipMachine.Device.values())if(d!=ShipMachine.Device.ARC)ANCHORS.add(reg.get(d.id()));
        for(var b:MatrixBank.values())ANCHORS.add(reg.get(MatrixStation.id(b)));
        BLOCKS.addAll(ANCHORS);
        for(var name:List.of("grow_lamp","med_arm","rinse_jet","star_chart","sample_scanner","refit_arm",
                "system_shell","system_base","matrix_shell","matrix_plinth"))BLOCKS.add(reg.get(MatrixStation.key(name)));
        if(BLOCKS.contains(Blocks.AIR))throw new IllegalStateException("Missing ship inventory block");
        e.registerBlock(Capabilities.ItemHandler.BLOCK,(level,pos,state,be,side)->{
            if(!(level instanceof ServerLevel w)||TardisStateManager.get(w).isEmpty())return null;
            var port=resolve(w,pos);
            return port==null?null:port.new Face(w,pos.immutable(),side);
        },BLOCKS.toArray(Block[]::new));
    }
    static BlockPos anchor(ServerLevel w,BlockPos pos){
        if(!w.hasChunkAt(pos))return null;
        var s=w.getBlockState(pos);
        if(!BLOCKS.contains(s.getBlock()))return null;
        String id=key(s);
        if(MatrixStation.part(s)){
            var d=MatrixStation.find(w,pos);
            return d==null?null:d.getBlockPos();
        }
        boolean instrument=id.equals("newworldcore:structure_radar")||id.equals("newworldcore:mining_terminal");
        if(instrument||s.getBlock() instanceof ShipMachine||id.equals("newworldcore:system_shell")||id.equals("newworldcore:system_base")){
            var hub=ShipMachine.find(w,pos);
            if(hub!=null)return hub.device()!=ShipMachine.Device.ARC && hub.complete(w)?hub.getBlockPos():null;
            return instrument?pos:null;
        }
        return switch(id){
            case "newworldcore:grow_lamp" -> is(w,pos.below(2),"grow_bed")?pos.below(2):null;
            case "newworldcore:med_arm" -> is(w,pos.below(2),"med_chair")?pos.below(2):null;
            case "newworldcore:rinse_jet","newworldcore:rinse_column" ->
                DeckLife.rinseBase(w,pos,id.substring(13));
            case "newworldcore:star_chart" -> DeckBlocks.archive(w,pos);
            case "newworldcore:sample_scanner","newworldcore:refit_arm" ->
                LabAssembly.identify(w,pos.below(),pos)>=0?pos.below():null;
            default -> pos;
        };
    }
    static Port resolve(ServerLevel w,BlockPos pos){
        BlockPos at=anchor(w,pos);
        if(at==null)return null;
        return get(w,at);
    }
    static Port get(ServerLevel w,BlockPos pos){
        var store=of(w);
        return store.ports.computeIfAbsent(pos.immutable(),a->store.new Port(a,key(w.getBlockState(a))));
    }
    static Port existing(ServerLevel w,BlockPos at){return of(w).ports.get(at);}
    public static void remove(ServerLevel w,BlockPos at,BlockState old){
        if(!ANCHORS.contains(old.getBlock()))return;
        var store=of(w);
        Port port=store.ports.remove(at);
        if(port!=null){
            store.setDirty();
            Containers.dropContents(w,at,port.items);
            port.items.clearContent();
            w.invalidateCapabilities(at);
        }
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void interact(PlayerInteractEvent.RightClickBlock event){
        var player=event.getEntity();
        if(!player.isShiftKeyDown()||!player.getMainHandItem().isEmpty()||event.getHand()!=InteractionHand.MAIN_HAND
                ||event.getUseBlock()==TriState.FALSE||event.getUseItem()==TriState.FALSE
                ||!BLOCKS.contains(event.getLevel().getBlockState(event.getPos()).getBlock()))return;
        event.setCancellationResult(InteractionResult.SUCCESS);event.setCanceled(true);
        if(player instanceof ServerPlayer p)PortMenu.open(p,event.getPos(),-1);
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post event){
        if(!(event.getLevel() instanceof ServerLevel w)||w.getGameTime()%5!=0||!w.dimension().location().getNamespace().equals("dwm"))return;
        var ship=TardisStateManager.get(w).orElse(null);
        if(ship==null||ship.getOwner()==null)return;
        var owner=w.getServer().getPlayerList().getPlayer(ship.getOwner());
        if(owner==null||owner.isSpectator()||!owner.mayBuild()||!owner.isAlive())return;
        var store=of(w);
        for(var port:List.copyOf(store.ports.values())){
            if(!w.hasChunkAt(port.at))continue;
            if(!key(w.getBlockState(port.at)).equals(port.block)){
                store.ports.remove(port.at);store.setDirty();
                Containers.dropContents(w,port.at,port.items);port.items.clearContent();continue;
            }
            if(!port.enabled||port.next>w.getGameTime()||port.supply()||port.block.equals(ARCH))continue;
            if((!port.planted&&!port.hasInputs())||!w.isPositionEntityTicking(port.at))continue;
            if(port.station&&owner.containerMenu instanceof StationMenu menu&&menu.tray==port.items){
                port.status="İstasyon paneli açık";continue;
            }
            port.next=w.getGameTime()+20;
            try{
                if(PortWork.run(w,owner,port)){port.changed();port.status="İşlem tamamlandı";}
            }catch(Exception ex){
                port.enabled=false;port.status="İşlem durdu • günlüğü kontrol et";port.changed();
                System.err.println("[NewWorld] Machine paused "+port.at+" "+ex);
            }
        }
    }

    final class Port {
        final BlockPos at;
        final String block;
        final boolean station;
        final StationSlots items;
        final int[] sides=new int[6]; // both, insert, extract, returns, disabled
        String recipe="newworldcore:bridge_sandwich",status="";
        boolean enabled=true, planted;
        long next;
        Port(BlockPos pos,String id){
            at=pos;block=id;
            station=id.equals(LAB)||id.equals(ARCH);
            items=new StationSlots(station?3:SIZE);
            items.addListener(c->changed());
        }
        void changed(){setDirty();next=0;}
        boolean farm(){return block.equals("newworldcore:grow_bed");}
        boolean hob(){return block.equals("newworldcore:galley_hob");}
        boolean accessible(ServerPlayer p){
            return !block.startsWith("newworldcore:")||LifeDeck.available(p,block.substring("newworldcore:".length()));
        }
        boolean valid(ServerLevel w){
            return w.hasChunkAt(at)&&ports.get(at)==this&&key(w.getBlockState(at)).equals(block);
        }
        boolean hasInputs(){
            for(int i=0;i<(station?2:INPUT);i++)if(!items.getItem(i).isEmpty())return true;
            return false;
        }
        boolean supply(){return !station&&!farm()&&!hob()&&!block.equals("newworldcore:galley_sink");}
        ItemStack find(Item item){
            for(int i=0;i<INPUT&&!station;i++)if(items.getItem(i).is(item))return items.getItem(i);
            return ItemStack.EMPTY;
        }
        boolean accepts(ServerLevel w,int i,ItemStack s){
            if(s.isEmpty()||i<0||i>=(station?2:INPUT))return false;
            if(station){
                int kind=block.equals(ARCH)?StationMenu.ARCHIVE:LabAssembly.identify(w,at,at);
                if(kind<0)kind=StationMenu.LAB;
                return i==1?(kind==StationMenu.LAB||kind==StationMenu.REFIT)&&StationMenu.isCard(s):StationMenu.accepts(kind,s);
            }
            return PortWork.accepts(w,this,s);
        }
        // All external movement, including simulate, observes the live face configuration.
        final class Face implements IItemHandler {
            final ServerLevel w;
            final BlockPos access;
            final Direction side;
            long checked=-1;
            boolean connected;
            Face(ServerLevel w,BlockPos access,Direction side){this.w=w;this.access=access;this.side=side;}
            private int mode(){return side==null?0:sides[side.ordinal()];}
            private boolean ready(){
                if(!valid(w))return false;
                if(checked!=w.getGameTime()){
                    checked=w.getGameTime();connected=at.equals(anchor(w,access));
                }
                return connected;
            }
            private boolean in(int i){return i>=0&&i<(station?2:INPUT)&&(mode()==0||mode()==1);}
            private boolean out(int i){return i>=(station?2:INPUT)&&i<getSlots()
                &&(mode()==0||mode()==2&&i<RESULT||mode()==3&&i>=RESULT);}
            public int getSlots(){return items.getContainerSize();}
            public int getSlotLimit(int i){return 64;}
            public boolean isItemValid(int i,ItemStack stack){return in(i)&&ready()&&accepts(w,i,stack);}
            public ItemStack getStackInSlot(int i){
                if(!(in(i)||out(i))||!ready())return ItemStack.EMPTY;
                return items.getItem(i).copy();
            }
            public ItemStack insertItem(int i,ItemStack stack,boolean simulate){
                if(!isItemValid(i,stack))return stack;
                var old=items.getItem(i);
                if(!old.isEmpty()&&!ItemStack.isSameItemSameComponents(old,stack))return stack;
                int count=Math.min(stack.getCount(),Math.min(64,stack.getMaxStackSize())-old.getCount());
                if(count<=0)return stack;
                if(!simulate)items.setItem(i,stack.copyWithCount(old.getCount()+count));
                return count==stack.getCount()?ItemStack.EMPTY:stack.copyWithCount(stack.getCount()-count);
            }
            public ItemStack extractItem(int i,int n,boolean simulate){
                if(n<=0||!out(i)||!ready())return ItemStack.EMPTY;
                var old=items.getItem(i);
                if(old.isEmpty())return ItemStack.EMPTY;
                return simulate?old.copyWithCount(Math.min(n,old.getCount())):items.removeItem(i,n);
            }
        }
    }
}
