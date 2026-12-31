package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import static net.minecraft.world.level.block.Block.box;

/** D1–S6. All styles use native block states, including connections on rotated schematics. */
final class InteriorKit {
    private InteriorKit() {}
    private static final DirectionProperty FRONT=BlockStateProperties.HORIZONTAL_FACING;
    private static final EnumProperty<Half> HALF=BlockStateProperties.HALF;
    private static final EnumProperty<DoubleBlockHalf> DOUBLE=BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final EnumProperty<AttachFace> FACE=BlockStateProperties.ATTACH_FACE;
    private static final BooleanProperty POWER=BlockStateProperties.POWERED;
    static final BooleanProperty AUTO=BooleanProperty.create("auto");
    private static final IntegerProperty TWO=IntegerProperty.create("style",0,1);
    static final IntegerProperty THREE=IntegerProperty.create("style",0,2);
    private static final IntegerProperty FOUR=IntegerProperty.create("style",0,3);
    private static final IntegerProperty EIGHT=IntegerProperty.create("style",0,7);
    static final IntegerProperty SIX=IntegerProperty.create("style",0,5);
    private static final Map<Direction,BooleanProperty> LINKS=Map.of(
        Direction.NORTH,BlockStateProperties.NORTH,Direction.EAST,BlockStateProperties.EAST,
        Direction.SOUTH,BlockStateProperties.SOUTH,Direction.WEST,BlockStateProperties.WEST);
    static BlockEntityType<Plate> plateType;
    static BlockEntityType<ShipLights.Fixture> lightType;

    enum Part {
        CHAMFER(4,TWO), SKIN(0,THREE), SLAB(0,THREE), SKYLIGHT(0), SPINE(13,TWO), SEAM(0,TWO),
        PORTAL(8,FOUR), SIGN(6,SIX), PATH(9,TWO), ALARM(0), SILL(0), MEDAL(0,SIX),
        CONSOLE(6,THREE), STAND(3), BRAKE(0), RIM(7,EIGHT), SEAT(0), DOCK(8),
        TRAY(5), PIPE(0,SIX), HATCH(0), VENT(0), WINDOW(0), LADDER(0),
        COUNTER(0,THREE), CUPBOARD(11), SAMPLES(4,TWO), SCREEN(0), DRAIN(0), FILTER(5),
        SIGNAL(13,THREE), SKY(11,SIX), RELIC(8,SIX), WRECK(0,TWO), ACCESS(0,TWO), PLAQUE(0,THREE);

        final String key;
        final int light;
        final IntegerProperty style;
        Part(int light){this(light,null);}
        Part(int light,IntegerProperty variants){
            this.light=light;style=variants;
            key="decor_"+name().toLowerCase(Locale.ROOT);
        }
        int value(BlockState s){return style==null?0:s.getValue(style);}
        Block block(){return BuiltInRegistries.BLOCK.get(MatrixStation.key(key));}
        Block create(){
            var p=BlockBehaviour.Properties.of().strength(2,5).noOcclusion().requiresCorrectToolForDrops()
                .sound(switch(this){
                    case SKYLIGHT,WINDOW,SCREEN,RELIC -> SoundType.GLASS;
                    default -> SoundType.METAL;
                }).lightLevel(s->this==ALARM?(s.getValue(POWER)?15:0):light);
            return switch(this){
                case SEAT,SCREEN -> new Tall(p.pushReaction(PushReaction.BLOCK),this);
                case SKIN -> new Cladding(p);
                case SLAB -> new Panel(p);
                case SKYLIGHT -> new Glass(p);
                case TRAY -> new Joined(p,this);
                case PATH -> new Guide(p);
                case ALARM -> new Beacon(p);
                case RIM -> new Bezel(p);
                case PLAQUE -> new Nameplate(p);
                case SIGNAL -> new Light(p,this);
                case SKY -> new Planetarium(p);
                default -> style==TWO?new Pair(p,this):style==THREE?new Trio(p,this):
                    style==FOUR?new DoorFrame(p):style==SIX?new Six(p,this):new Piece(p,this);
            };
        }
    }

    static void register(RegisterEvent e){
        for(var part:Part.values()){
            var id=MatrixStation.key(part.key);
            e.register(Registries.BLOCK,id,part::create);
            e.register(Registries.ITEM,id,()->new BlockItem(part.block(),new Item.Properties()));
        }
        e.register(Registries.BLOCK_ENTITY_TYPE,MatrixStation.key("deck_plate"),()->
            plateType=BlockEntityType.Builder.of(Plate::new,Part.PLAQUE.block()).build(null));
        e.register(Registries.BLOCK_ENTITY_TYPE,MatrixStation.key("deck_lighting"),()->
            lightType=BlockEntityType.Builder.of(ShipLights.Fixture::new,Part.SIGNAL.block(),Part.SKY.block()).build(null));
    }

    static void creative(BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey().location().equals(net.minecraft.resources.ResourceLocation.withDefaultNamespace("building_blocks")))
            for(var part:Part.values())e.accept(part.block().asItem());
    }

    private static VoxelShape outline(Part part,BlockState s){
        int v=part.value(s);
        return switch(part){
            case CHAMFER,SKYLIGHT -> {
                VoxelShape shape=Shapes.empty();
                for(int i=0;i<16;i+=2){
                    var slice=part==Part.CHAMFER?box(Math.max(0,(v==1?6:14)-i),0,i,16,16,i+2):
                        box(0,Math.max(0,i-1),i,16,Math.min(16,i+3),i+2);
                    shape=Shapes.or(shape,slice);
                }
                yield shape;
            }
            case SKIN -> switch(s.getValue(FACE)){
                case FLOOR -> box(0,0,0,16,2,16);
                case WALL -> box(0,0,14,16,16,16);
                case CEILING -> box(0,14,0,16,16,16);
            };
            case SLAB -> box(0,0,0,16,8,16);
            case SPINE -> box(0,8,0,16,16,16);
            case SEAM -> box(0,0,14,16,16,16);
            case PORTAL -> box(0,0,2,16,16,12);
            case SIGN -> box(0,4,14,16,12,16);
            case ALARM -> box(2,3,8,14,13,16);
            case MEDAL -> box(0,0,13,16,16,16);
            case CONSOLE -> Shapes.or(box(0,0,1,16,10,16),box(0,10,7,16,14,16));
            case STAND -> Shapes.or(box(1,0,2,15,2,14),box(3,2,6,13,13,11),box(0,13,1,16,16,15));
            case BRAKE -> Shapes.or(box(0,0,0,16,4,16),box(0,4,2,16,9,16),box(4,9,3,12,16,10));
            case RIM -> switch(v){
                case 0 -> box(0,0,12,16,3,16);
                case 1 -> box(0,13,12,16,16,16);
                case 2 -> box(0,0,12,3,16,16);
                case 3 -> box(13,0,12,16,16,16);
                default -> {
                    int x=v%2==0?13:0, y=v<6?13:0;
                    yield box(x,y,12,x+3,y+3,16);
                }
            };
            case SEAT -> s.getValue(DOUBLE)==DoubleBlockHalf.UPPER?box(2,0,10,14,13,15):
                Shapes.or(box(2,0,2,14,6,14),box(1,6,1,15,10,15),box(2,10,10,14,16,15),
                          box(.5,10,1,2.5,15,11),box(13.5,10,1,15.5,15,11));
            case DOCK -> Shapes.or(box(0,0,14,16,16,16),box(0,0,4,16,12,14));
            case TRAY -> {
                VoxelShape shape=box(4,9,4,12,16,12);
                boolean empty=LINKS.values().stream().noneMatch(s::getValue);
                for(var d:LINKS.keySet())if(s.getValue(LINKS.get(d))||empty&&d.getAxis()==s.getValue(FRONT).getAxis())
                    shape=Shapes.or(shape,box(4+4*d.getStepX(),9,4+4*d.getStepZ(),12+4*d.getStepX(),16,12+4*d.getStepZ()));
                yield shape;
            }
            case PIPE -> switch(v){
                case 0 -> box(2.5,2.5,0,13.5,13.5,16);
                case 1 -> Shapes.or(box(3,3,0,13,13,12),box(12,3,3,16,13,13));
                case 2,3 -> box(2.5,0,v==3?1:2.5,13.5,16,13.5);
                case 4 -> Shapes.or(box(3,4,3,13,16,13),box(12,3,3,16,13,13));
                default -> box(2.5,2.5,3,13.5,13.5,16);
            };
            case VENT -> box(0,0,12,16,16,16);
            case LADDER -> box(1,0,12,15,16,16);
            case CUPBOARD -> box(0,1.5,8,16,15,16);
            case SAMPLES -> box(0,1,9,16,11,16);
            case SCREEN -> box(0,0,7,16,16,9);
            case FILTER -> box(2,0,10,14,16,16);
            case SIGNAL -> box(0,5.5,13.5,16,10.5,16);
            case SKY -> box(0,14,0,16,16,16);
            case RELIC -> box(1,0,1,15,16,15);
            case ACCESS -> v==0?box(0,0,13,16,16,16):
                Shapes.or(box(0,0,0,1.5,16,16),box(14.5,0,13,16,16,16),
                          box(1.5,0,13,14.5,1.5,16),box(1.5,14.5,13,14.5,16,16));
            case PLAQUE -> box(0,4,14.4,16,12,16);
            default -> Shapes.block();
        };
    }

    static class Piece extends Block {
        final Part part;
        final Map<BlockState,VoxelShape> shapes=new IdentityHashMap<>();
        Piece(Properties props,Part part){
            super(props);
            this.part=part;
            var s=defaultBlockState().setValue(FRONT,Direction.NORTH);
            if(part.style!=null)s=s.setValue(part.style,0);
            if(s.hasProperty(HALF))s=s.setValue(HALF,Half.BOTTOM);
            if(s.hasProperty(DOUBLE))s=s.setValue(DOUBLE,DoubleBlockHalf.LOWER);
            if(s.hasProperty(FACE))s=s.setValue(FACE,AttachFace.FLOOR);
            if(s.hasProperty(POWER))s=s.setValue(POWER,false);
            if(s.hasProperty(AUTO))s=s.setValue(AUTO,true);
            if(s.hasProperty(BlockStateProperties.NORTH))for(var prop:LINKS.values())s=s.setValue(prop,false);
            registerDefaultState(s);
            for(var state:getStateDefinition().getPossibleStates()){
                var shape=outline(part,state);
                shapes.put(state,part==Part.TRAY?shape:ShipDecor.transform(state,shape));
            }
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT);}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return shapes.get(s);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){
            var face=c.getClickedFace();
            boolean wall=switch(part){
                case SKIN,SEAM,SIGN,ALARM,MEDAL,DOCK,VENT,LADDER,CUPBOARD,SAMPLES,FILTER,SIGNAL,PLAQUE,ACCESS -> true;
                default -> false;
            };
            var dir=wall&&face.getAxis().isHorizontal()?face:c.getHorizontalDirection().getOpposite();
            var next=defaultBlockState().setValue(FRONT,dir);
            var previous=c.getLevel().getBlockState(c.getClickedPos().relative(face.getOpposite()));
            if(previous.is(this)&&!c.isSecondaryUseActive()&&part.style!=null&&!next.hasProperty(AUTO))
                next=next.setValue(part.style,part.value(previous));
            if(next.hasProperty(FACE))next=next.setValue(FACE,face==Direction.UP?AttachFace.FLOOR:
                    face==Direction.DOWN?AttachFace.CEILING:AttachFace.WALL);
            if(next.hasProperty(HALF)){
                boolean top=face==Direction.DOWN||face!=Direction.UP&&c.getClickLocation().y-c.getClickedPos().getY()>.5;
                next=next.setValue(HALF,top?Half.TOP:Half.BOTTOM);
            }
            if(part==Part.ALARM)next=next.setValue(POWER,c.getLevel().hasNeighborSignal(c.getClickedPos()));
            return next;
        }
        @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FRONT,r.rotate(s.getValue(FRONT)));}
        @Override protected BlockState mirror(BlockState s,Mirror m){
            if(m==Mirror.NONE)return s;
            var dir=m.mirror(s.getValue(FRONT));
            int v=part.value(s);
            if(part==Part.CHAMFER)dir=dir.getClockWise();
            if(part==Part.PIPE&&v==1)dir=dir.getCounterClockWise();
            if(part==Part.PIPE&&v==4)dir=dir.getOpposite();
            if(part==Part.RIM&&v>=2||part==Part.PORTAL&&v>=2||part==Part.SIGN)s=s.setValue(part.style,v^1);
            if((part==Part.CONSOLE||part==Part.COUNTER)&&v!=0)s=s.setValue(part.style,3-v);
            return s.setValue(FRONT,dir);
        }
        @Override public void appendHoverText(ItemStack stack,Item.TooltipContext ctx,List<Component> lines,TooltipFlag flag){
            super.appendHoverText(stack,ctx,lines,flag);
            if(part==Part.CONSOLE){
                lines.add(Component.translatable("decor.newworldcore.helm").withStyle(net.minecraft.ChatFormatting.AQUA));
                lines.add(Component.translatable("decor.newworldcore.shape").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos pos,Player p,BlockHitResult hit){
            if(!p.getMainHandItem().isEmpty()||!p.mayBuild()||p.isSpectator())return InteractionResult.PASS;
            if(part==Part.CONSOLE)return InteractionResult.PASS;
            if(part==Part.BRAKE){
                if(p instanceof ServerPlayer sp&&sp.canInteractWithBlock(pos,1)){
                    if(DeckBlocks.demo(sp)||Expedition.aboard(sp))DeckMenu.open(sp,pos,"bridge_brake");
                    else sp.displayClientMessage(Component.translatable("wall.newworldcore.owner"),true);
                }
            }else if(part.style!=null){
                if(!level.isClientSide){
                    if(s.hasProperty(AUTO)){
                        boolean auto=s.getValue(AUTO);
                        s=s.setValue(AUTO,!auto&&part.value(s)==part.style.getPossibleValues().size()-1);
                        s=s.setValue(part.style,auto?0:(part.value(s)+1)%part.style.getPossibleValues().size());
                        p.displayClientMessage(Component.translatable(s.getValue(AUTO)?"decor.newworldcore.auto":
                            "decor.newworldcore.fixed",part.value(s)+1),true);
                    }else s=s.cycle(part.style);
                    level.setBlockAndUpdate(pos,s);
                    if(s.hasProperty(AUTO))ShipLights.refresh(level,pos);
                }
            }else return InteractionResult.PASS;
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
    // Block calls createBlockStateDefinition before assigning instance fields.
    private static class Pair extends Piece {
        Pair(Properties p,Part part){super(p,part);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,TWO);}
    }
    private static class Trio extends Piece {
        Trio(Properties p,Part part){super(p,part);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,THREE);}
    }
    private static final class Six extends Piece {
        Six(Properties p,Part part){super(p,part);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,SIX);}
    }
    private static final class Bezel extends Piece {
        Bezel(Properties p){super(p,Part.RIM);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,EIGHT);}
    }
    private static final class DoorFrame extends Piece {
        DoorFrame(Properties p){super(p,Part.PORTAL);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,FOUR);}
    }
    private static final class Cladding extends Piece {
        Cladding(Properties p){super(p,Part.SKIN);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,THREE,FACE);}
    }
    private static final class Panel extends Piece {
        Panel(Properties p){super(p,Part.SLAB);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,THREE,HALF);}
    }
    private static final class Glass extends Piece {
        Glass(Properties p){super(p,Part.SKYLIGHT);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,HALF);}
    }

    private static class Joined extends Piece {
        Joined(Properties p,Part part){super(p,part);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            b.add(FRONT,BlockStateProperties.NORTH,BlockStateProperties.EAST,BlockStateProperties.SOUTH,BlockStateProperties.WEST);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){
            var s=super.getStateForPlacement(c);
            for(var d:LINKS.keySet())s=s.setValue(LINKS.get(d),c.getLevel().getBlockState(c.getClickedPos().relative(d)).is(this));
            return s;
        }
        @Override protected BlockState updateShape(BlockState s,Direction d,BlockState neighbor,LevelAccessor w,BlockPos p,BlockPos other){
            return LINKS.containsKey(d)?s.setValue(LINKS.get(d),neighbor.is(this)):s;
        }
        @Override protected BlockState rotate(BlockState s,Rotation r){
            var result=super.rotate(s,r);
            for(var d:LINKS.keySet())result=result.setValue(LINKS.get(r.rotate(d)),s.getValue(LINKS.get(d)));
            return result;
        }
        @Override protected BlockState mirror(BlockState s,Mirror m){
            var result=super.mirror(s,m);
            for(var d:LINKS.keySet())result=result.setValue(LINKS.get(m.mirror(d)),s.getValue(LINKS.get(d)));
            return result;
        }
    }
    private static final class Guide extends Joined {
        Guide(Properties p){super(p,Part.PATH);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);b.add(TWO);
        }
    }
    private static final class Beacon extends Piece {
        Beacon(Properties p){super(p,Part.ALARM);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,POWER);}
        @Override protected void neighborChanged(BlockState s,Level w,BlockPos p,Block block,BlockPos other,boolean moved){
            boolean power=w.hasNeighborSignal(p);
            if(!w.isClientSide&&s.getValue(POWER)!=power)w.setBlockAndUpdate(p,s.setValue(POWER,power));
        }
    }
    private static final class Tall extends Piece {
        Tall(Properties p,Part part){super(p,part);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,DOUBLE);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){
            var pos=c.getClickedPos().above();
            var w=c.getLevel();
            if(w.isOutsideBuildHeight(pos)||!w.getBlockState(pos).canBeReplaced(c))return null;
            var s=super.getStateForPlacement(c);
            return w.isUnobstructed(s.setValue(DOUBLE,DoubleBlockHalf.UPPER),pos,CollisionContext.empty())?s:null;
        }
        @Override public void setPlacedBy(Level w,BlockPos p,BlockState s,LivingEntity actor,ItemStack stack){
            w.setBlockAndUpdate(p.above(),s.setValue(DOUBLE,DoubleBlockHalf.UPPER));
        }
        @Override protected BlockState updateShape(BlockState s,Direction d,BlockState neighbor,LevelAccessor w,BlockPos pos,BlockPos other){
            var half=s.getValue(DOUBLE);
            if(d==(half==DoubleBlockHalf.LOWER?Direction.UP:Direction.DOWN)&&
                (!neighbor.is(this)||neighbor.getValue(DOUBLE)==half))return Blocks.AIR.defaultBlockState();
            return s;
        }
        @Override public BlockState playerWillDestroy(Level w,BlockPos pos,BlockState s,Player p){
            // Only the base has loot. Breaking the top must still respect the tool and creative mode.
            if(!w.isClientSide&&s.getValue(DOUBLE)==DoubleBlockHalf.UPPER){
                var bottom=w.getBlockState(pos.below());
                if(bottom.is(this)&&bottom.getValue(DOUBLE)==DoubleBlockHalf.LOWER){
                    if(!p.isCreative()&&p.hasCorrectToolForDrops(bottom))dropResources(bottom,w,pos.below(),null,p,p.getMainHandItem());
                    w.setBlock(pos.below(),Blocks.AIR.defaultBlockState(),UPDATE_CLIENTS|UPDATE_KNOWN_SHAPE|UPDATE_SUPPRESS_DROPS);
                }
            }
            return super.playerWillDestroy(w,pos,s,p);
        }
    }
    private static class Light extends Piece implements EntityBlock {
        Light(Properties p,Part part){super(p,part);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,THREE,AUTO);}
        @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ShipLights.Fixture(p,s);}
    }
    private static final class Planetarium extends Light {
        Planetarium(Properties p){super(p,Part.SKY);}
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT,SIX,AUTO);}
    }
    private static final class Nameplate extends Trio implements EntityBlock {
        Nameplate(Properties p){super(p,Part.PLAQUE);}
        @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Plate(p,s);}
        @Override public void setPlacedBy(Level w,BlockPos p,BlockState s,LivingEntity actor,ItemStack item){
            var name=item.get(DataComponents.CUSTOM_NAME);
            if(name!=null&&w.getBlockEntity(p) instanceof Plate plate){
                plate.name=Plate.clean(name.getString());
                plate.setChanged();w.sendBlockUpdated(p,s,s,UPDATE_CLIENTS);
            }
        }
    }
    static final class Plate extends BlockEntity {
        String name="TANIK 01";
        Plate(BlockPos p,BlockState s){super(plateType,p,s);}
        static String clean(String name){
            String text=name.replaceAll("[\\p{Cc}\\p{Cf}§]","").strip();
            return text.isEmpty()?"TANIK 01":text.substring(0,text.offsetByCodePoints(0,Math.min(24,text.codePointCount(0,text.length()))));
        }
        @Override protected void saveAdditional(CompoundTag tag,HolderLookup.Provider lookup){
            super.saveAdditional(tag,lookup);tag.putString("plate",name);
        }
        @Override protected void loadAdditional(CompoundTag tag,HolderLookup.Provider lookup){
            super.loadAdditional(tag,lookup);name=clean(tag.getString("plate"));
        }
        @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup){return saveWithoutMetadata(lookup);}
        @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
    }
}
