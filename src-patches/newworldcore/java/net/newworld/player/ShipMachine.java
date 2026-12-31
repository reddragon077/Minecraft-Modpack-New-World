package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import static net.newworld.player.MatrixStation.key;

/** Every 3x3x3 contains one hub. The two instrument versions contain their original terminal. */
final class ShipMachine extends Block implements EntityBlock {
    enum Device {
        ARC("Ark reaktörü",0,-29,Direction.SOUTH,null),
        SHIELD("Kalkan jeneratörü",-5,-29,Direction.SOUTH,null),
        GRAVITY("Yer çekimi düzenleyici",-10,-29,Direction.SOUTH,null),
        RADAR("Yapı radarı",15,-14,Direction.NORTH,"structure_radar"),
        MINING("Madencilik",6,-14,Direction.NORTH,"mining_terminal");
        final String title,terminal;
        final BlockPos start;
        final Direction face;
        Device(String title,int x,int z,Direction face,String terminal){
            this.title=title;this.terminal=terminal;this.start=new BlockPos(x,111,z);this.face=face;
        }
        ResourceLocation id(){return key("system_"+name().toLowerCase(Locale.ROOT));}
    }
    static final ResourceLocation SHELL=key("system_shell"),BASE=key("system_base");
    static BlockEntityType<Hub> type;
    final Device device;
    static final DirectionProperty FRONT=BlockStateProperties.HORIZONTAL_FACING;
    static void register(RegisterEvent e){
        e.register(Registries.BLOCK,BASE,()->new Block(MatrixStation.props().lightLevel(s->7)));
        e.register(Registries.BLOCK,SHELL,()->new Block(MatrixStation.props()){
            @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
        });
        for(var d:Device.values())e.register(Registries.BLOCK,d.id(),()->new ShipMachine(d));
        e.register(Registries.BLOCK_ENTITY_TYPE,key("system_hub"),()->{
            var blocks=Arrays.stream(Device.values()).map(d->BuiltInRegistries.BLOCK.get(d.id())).toArray(Block[]::new);
            return type=BlockEntityType.Builder.of(Hub::new,blocks).build(null);
        });
    }
    private ShipMachine(Device d){
        super(MatrixStation.props());device=d;
        registerDefaultState(defaultBlockState().setValue(FRONT,Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT);}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FRONT,r.rotate(s.getValue(FRONT)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FRONT)));}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Hub(p,s);}
    private static Block expected(Device d,BlockPos center,Direction front,BlockPos at){
        if(center.equals(at))return BuiltInRegistries.BLOCK.get(d.id());
        if(d.terminal!=null&&at.equals(center.relative(front.getOpposite())))return BuiltInRegistries.BLOCK.get(key(d.terminal));
        return BuiltInRegistries.BLOCK.get(at.getY()<center.getY()?BASE:SHELL);
    }
    static final class Hub extends BlockEntity {
        Hub(BlockPos at,BlockState s){super(type,at,s);}
        Device device(){return ((ShipMachine)getBlockState().getBlock()).device;}
        Direction face(){return getBlockState().getValue(FRONT);}
        boolean contains(BlockPos at){var q=at.subtract(getBlockPos());return Math.abs(q.getX())<=1&&Math.abs(q.getY())<=1&&Math.abs(q.getZ())<=1;}
        boolean complete(ServerLevel w){
            var p=getBlockPos();
            if(isRemoved()||!w.hasChunkAt(p)||w.getBlockEntity(p)!=this)return false;
            var d=device();var f=face();
            for(var at:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(1,1,1)))
                if(!w.hasChunkAt(at)||!w.getBlockState(at).is(expected(d,p,f,at)))return false;
            return true;
        }
    }
    static Hub find(ServerLevel w,BlockPos at){
        for(var p:BlockPos.betweenClosed(at.offset(-1,-1,-1),at.offset(1,1,1))){
            if(w.hasChunkAt(p)&&w.getBlockState(p).getBlock() instanceof ShipMachine
                    &&w.getBlockEntity(p) instanceof Hub hub)return hub;
        }
        return null;
    }
    static boolean interact(PlayerInteractEvent.RightClickBlock e,BlockState s){
        boolean casing=s.getBlock() instanceof ShipMachine||s.is(BuiltInRegistries.BLOCK.get(BASE))||s.is(BuiltInRegistries.BLOCK.get(SHELL));
        boolean instrument=!casing&&(s.is(BuiltInRegistries.BLOCK.get(key("structure_radar")))||s.is(BuiltInRegistries.BLOCK.get(key("mining_terminal"))));
        if(!casing&&!instrument)return false;
        if(!(e.getEntity() instanceof ServerPlayer p)){
            if(!casing)return false;
            e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);return true;
        }
        var w=p.serverLevel();var at=e.getPos();var hub=find(w,at);
        if(hub==null&&s.is(BuiltInRegistries.BLOCK.get(key("structure_radar")))&&Expedition.aboard(p)){
            if(e.getHand()!=InteractionHand.MAIN_HAND||p.isSpectator()||!p.mayBuild()||!p.canInteractWithBlock(at,1))return false;
            RadarAccess.open(p,e,at,null);
            return true;
        }
        if(hub==null&&s.is(BuiltInRegistries.BLOCK.get(key("mining_terminal")))&&Expedition.aboard(p)){
            e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
            if(e.getHand()==InteractionHand.MAIN_HAND&&!p.isSpectator()&&p.mayBuild()&&p.canInteractWithBlock(at,1)){
                BridgeTraining.visitTerminal(p,false);
                DeckMenu.open(p,at,"mine");
            }
            return true;
        }
        if(!casing&&(hub==null||hub.device().terminal==null||!at.equals(hub.getBlockPos().relative(hub.face().getOpposite()))))return false;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(e.getHand()!=InteractionHand.MAIN_HAND||p.isSpectator()||!p.mayBuild()||!p.canInteractWithBlock(at,1))return true;
        if(hub==null||!hub.complete(w)){
            p.displayClientMessage(Component.literal("§eEksik makine • 3 × 3 × 3 kasayı kontrol et."),true);
        }else if(!Expedition.aboard(p)){
            p.displayClientMessage(Component.literal("§eÖnizleme • Çalıştırmak için kendi gemine yerleştir."),true);
        }else if(hub.device()==Device.MINING){
            BridgeTraining.visitTerminal(p,false);
            DeckMenu.open(p,at,"mine");
        }else if(hub.device()==Device.RADAR){
            var loc=hub.getBlockPos().relative(hub.face().getOpposite());
            var click=new PlayerInteractEvent.RightClickBlock(p,e.getHand(),loc,e.getHitVec().withPosition(loc));
            BridgeTraining.visitTerminal(p,true);
            RadarAccess.open(p,click,at,hub);
        }else DeckMenu.open(p,at,"aux");
        return true;
    }
    // Only the default new-ship commissioning path calls this. Never clear existing interiors.
    static void commission(ServerLevel w){
        for(var d:Device.values()){
            var center=d.start;
            if(!w.hasChunksAt(center.offset(-1,-2,-1),center.offset(1,1,1)))continue;
            var area=BlockPos.betweenClosed(center.offset(-1,-1,-1),center.offset(1,1,1));
            boolean safe=true;
            for(var at:area)if(!w.isEmptyBlock(at)||at.getY()==110&&w.isEmptyBlock(at.below())
                    ||expected(d,center,d.face,at)==Blocks.AIR){safe=false;break;}
            if(!safe)continue;
            for(var at:area){
                var state=expected(d,center,d.face,at).defaultBlockState();
                if(at.equals(center))state=state.setValue(FRONT,d.face);
                w.setBlock(at,state,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
            }
            if(w.getBlockEntity(center) instanceof Hub h&&h.complete(w)&&d.terminal==null)
                Auxiliary.get(w).connect(h);
        }
    }
}
