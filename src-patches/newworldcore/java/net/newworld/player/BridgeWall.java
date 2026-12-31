package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;


/** The bottom centre drives one wall. Tiles have neither a block entity nor a ticker. */
final class BridgeWall extends DeckBlocks.Face implements EntityBlock {
    static final List<String> PARTS=List.of("wall_ship","wall_nav","wall_mine","wall_glass","strip_light","deck_stairs","deck_slope");
    static final int MAX_HALF=5, MAX_HEIGHT=8;
    static BlockEntityType<Display> display;
    final int page;

    BridgeWall(Properties props,String id,int page){super(props,id);this.page=page;}
    static void register(RegisterEvent event){
        for(String name:PARTS){
            var id=MatrixStation.key(name);
            event.register(Registries.BLOCK,id,()->{
                var settings=Properties.of().strength(2,5).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(s->name.equals("strip_light")?15:name.startsWith("deck_")?0:6);
                return switch(name){
                    case "wall_glass" -> new Block(settings);
                    case "strip_light" -> new RotatedPillarBlock(settings);
                    case "deck_stairs" -> new Steps(settings);
                    case "deck_slope" -> new Slope(settings);
                    default -> new BridgeWall(settings,name,name.equals("wall_ship")?0:name.equals("wall_nav")?3:4);
                };
            });
            event.register(Registries.ITEM,id,()->new BlockItem(BuiltInRegistries.BLOCK.get(id),new Item.Properties()));
        }
        event.register(Registries.BLOCK_ENTITY_TYPE,MatrixStation.key("wall_display"),()->{
            Block[] parts=PARTS.stream().limit(3).map(n->BuiltInRegistries.BLOCK.get(MatrixStation.key(n))).toArray(Block[]::new);
            return display=BlockEntityType.Builder.of(Display::new,parts).build(null);
        });
    }
    static final class Steps extends StairBlock {
        Steps(Properties props){super(Blocks.IRON_BLOCK.defaultBlockState(),props);}
    }
    // The thin edge points towards the builder. Use the underside of a ceiling for an inverted brace.
    static final class Slope extends Block {
        private static final EnumMap<Direction,VoxelShape[]> SHAPES=new EnumMap<>(Direction.class);
        private static final EnumProperty<Half> SIDE=BlockStateProperties.HALF;
        private static final DirectionProperty FRONT=DeckBlocks.FRONT;
        static {
            for(var d:Direction.Plane.HORIZONTAL){
                var shapes=new VoxelShape[2];
                for(int half=0;half<2;half++){
                    var shape=Shapes.empty();
                    for(int i=0;i<8;i++){
                        int m=2*i,h=m+2,y=half==0?0:16-h,top=half==0?h:16;
                        shape=Shapes.or(shape,switch(d){
                            case NORTH -> box(0,y,m,16,top,h);
                            case SOUTH -> box(0,y,16-h,16,top,16-m);
                            case WEST -> box(m,y,0,h,top,16);
                            default -> box(16-h,y,0,16-m,top,16);
                        });
                    }
                    shapes[half]=shape.optimize();
                }
                SHAPES.put(d,shapes);
            }
        }
        Slope(Properties props){
            super(props);
            registerDefaultState(defaultBlockState().setValue(FRONT,Direction.NORTH).setValue(SIDE,Half.BOTTOM));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,SIDE);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){
            boolean top=c.getClickedFace()==Direction.DOWN||(c.getClickedFace().getAxis().isHorizontal()
                &&c.getClickLocation().y-c.getClickedPos().getY()>.5);
            return defaultBlockState().setValue(FRONT,c.getHorizontalDirection().getOpposite())
                .setValue(SIDE,top?Half.TOP:Half.BOTTOM);
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext ctx){
            return SHAPES.get(s.getValue(FRONT))[s.getValue(SIDE)==Half.TOP?1:0];
        }
        @Override protected boolean useShapeForLightOcclusion(BlockState s){return true;}
        @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FRONT,r.rotate(s.getValue(FRONT)));}
        @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FRONT)));}
    }
    @Override public BlockEntity newBlockEntity(BlockPos at,BlockState s){return new Display(at,s);}
    record Size(int half,int height){
        int width(){return 2*half+1;}
        boolean ready(){return half>0&&height>=2;}
    }
    static final class Display extends BlockEntity {
        private long refresh=-100;
        private Size cached=new Size(0,1);
        Display(BlockPos at,BlockState s){super(display,at,s);}
        @Override public void onLoad(){super.onLoad();BridgeFeed.track(this,true);}
        @Override public void onChunkUnloaded(){BridgeFeed.track(this,false);super.onChunkUnloaded();}
        @Override public void setRemoved(){BridgeFeed.track(this,false);super.setRemoved();}
        Direction facing(){return getBlockState().getValue(DeckBlocks.FRONT);}
        int page(){return ((BridgeWall)getBlockState().getBlock()).page;}
        private boolean tile(Direction dx,int x,int y){
            var at=getBlockPos().relative(dx,x).above(y);
            return level.hasChunkAt(at)&&level.getBlockState(at).is(BuiltInRegistries.BLOCK.get(MatrixStation.key("wall_glass")));
        }
        Size size(){
            long now=level.getGameTime();
            if(now>=refresh&&now-refresh<10)return cached;
            refresh=now;
            var dx=facing().getClockWise();
            int half=0;
            while(half<MAX_HALF&&tile(dx,half+1,0)&&tile(dx,-half-1,0))half++;
            int height=1;
            rows: while(height<MAX_HEIGHT){
                for(int i=-half;i<=half;i++)if(!tile(dx,i,height))break rows;
                height++;
            }
            return cached=new Size(half,height);
        }
    }
    static Display locate(Level w,BlockPos p){
        if(w.getBlockEntity(p) instanceof Display direct)return direct;
        Block tile=BuiltInRegistries.BLOCK.get(MatrixStation.key("wall_glass"));
        if(!w.getBlockState(p).is(tile))return null;
        for(int dy=0;dy<MAX_HEIGHT;dy++){
            var row=p.below(dy);
            for(var axis:List.of(Direction.NORTH,Direction.EAST)){
                for(int x=-MAX_HALF;x<=MAX_HALF;x++){
                    var q=row.relative(axis,x);
                    if(!w.hasChunkAt(q)||!(w.getBlockState(q).getBlock() instanceof BridgeWall)
                            ||!(w.getBlockEntity(q) instanceof Display a)||a.facing().getAxis()==axis.getAxis())continue;
                    Size s=a.size();
                    if(s.ready()&&Math.abs(x)<=s.half&&dy<s.height)return a;
                }
            }
            if(!w.getBlockState(row).is(tile))break;
        }
        return null;
    }
    static boolean interact(PlayerInteractEvent.RightClickBlock e,BlockState s){
        if(e.getHand()!=InteractionHand.MAIN_HAND||e.getEntity().isShiftKeyDown()
                ||e.getItemStack().getItem() instanceof BlockItem)return s.getBlock() instanceof BridgeWall;
        if(!(s.getBlock() instanceof BridgeWall)&&!s.is(BuiltInRegistries.BLOCK.get(MatrixStation.key("wall_glass"))))return false;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if(e.getEntity() instanceof ServerPlayer p&&!p.isSpectator()&&p.canInteractWithBlock(e.getPos(),1)){
            var panel=locate(p.serverLevel(),e.getPos());
            if(panel==null||!panel.size().ready()){
                p.displayClientMessage(Component.translatable("wall.newworldcore.assemble"),true);
            }else if(!Expedition.aboard(p)){
                p.displayClientMessage(Component.translatable("wall.newworldcore.owner"),true);
            }else BridgeFeed.open(p,panel.page());
        }
        return true;
    }
}
