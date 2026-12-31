package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Static fittings. The only persistent data is orientation, including on a WorldEdit clipboard. */
final class ShipDecor {
    private ShipDecor() {}
    private static final DirectionProperty FRONT = BlockStateProperties.HORIZONTAL_FACING;
    private static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
    private static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;
    private static final BooleanProperty VERTICAL = BooleanProperty.create("vertical");

    private static final BooleanProperty FOOT = BooleanProperty.create("foot");

    private enum Part {
        AYAZ_PANEL(0), AYAZ_WEDGE(0), AYAZ_STEPS(9), AYAZ_STRIP(12), AYAZ_ELBOW(10), AYAZ_LAMP(15),
        KOZ_HULL(0), KOZ_GRATE(0), KOZ_STEPS(10), KOZ_RAIL(0), KOZ_GUIDE(7), KOZ_BRACE(10),
        YORUNGE_PANEL(0), YORUNGE_GLASS(0), YORUNGE_TRIM(9), YORUNGE_BEND(9), YORUNGE_COVE(14), YORUNGE_ARROW(8);
        final int light;
        final String key;
        Part(int light) {
            this.light = light;
            key = "decor_" + name().toLowerCase(Locale.ROOT);
        }

        Block make() {
            var props = BlockBehaviour.Properties.of().strength(2, 5).requiresCorrectToolForDrops()
                .sound(this == YORUNGE_GLASS || this == YORUNGE_ARROW ? SoundType.GLASS : SoundType.METAL)
                .lightLevel(s -> light);
            if (this == AYAZ_PANEL || this == YORUNGE_PANEL) return new Block(props);
            props.noOcclusion();
            return switch (this) {
                case AYAZ_STRIP -> new Strip(props);
                case YORUNGE_TRIM -> new Trim(props);
                case AYAZ_WEDGE, AYAZ_STEPS, KOZ_GRATE, KOZ_STEPS, KOZ_BRACE, YORUNGE_BEND -> new Reversible(props, this);
                default -> new Fitting(props, this);
            };
        }
    }

    static void register(RegisterEvent event) {
        InteriorKit.register(event);
        for (Part part : Part.values()) {
            var id = MatrixStation.key(part.key);
            event.register(Registries.BLOCK, id, part::make);
            event.register(Registries.ITEM, id, () -> new BlockItem(BuiltInRegistries.BLOCK.get(id), new Item.Properties()));
        }
    }

    static void creative(BuildCreativeModeTabContentsEvent event) {
        InteriorKit.creative(event);
        if (event.getTabKey().location().equals(net.minecraft.resources.ResourceLocation.withDefaultNamespace("building_blocks")))
            for (Part part : Part.values()) event.accept(BuiltInRegistries.ITEM.get(MatrixStation.key(part.key)));
    }

    // Build the outlines once, in the same 16-unit north-facing coordinate system as decor.py.
    private static VoxelShape outline(Part part, BlockState s) {
        return switch (part) {
            case AYAZ_WEDGE -> stairs(8, 5);
            case AYAZ_STEPS -> stairs(2, 0);
            case KOZ_STEPS -> stairs(4, 0);
            case AYAZ_ELBOW, KOZ_GUIDE, YORUNGE_ARROW -> Block.box(0,0,0,16,2,16);
            case AYAZ_LAMP -> Block.box(0,12,0,16,16,16);
            case KOZ_HULL -> Shapes.block();
            case KOZ_GRATE -> Block.box(0,0,0,16,8,16);
            case KOZ_RAIL -> Shapes.or(Block.box(0,0,6,3,16,10), Block.box(13,0,6,16,16,10),
                Block.box(0,14,6.5,16,16,9.5), Block.box(0,7,7,16,9,9));
            case KOZ_BRACE -> {
                var truss = Shapes.or(Block.box(5,0,0,11,3,16), Block.box(5,3,13,11,16,16),
                    Block.box(5,13,10,11,16,16));
                for (int i=0; i<16; i+=2)
                    truss = Shapes.or(truss, Block.box(5,Math.max(0,i-3),i,11,Math.min(16,i+5),i+2));
                yield truss;
            }
            case YORUNGE_GLASS -> Block.box(0,0,6,16,16,10);
            case YORUNGE_TRIM -> s.getValue(VERTICAL) ? Block.box(5,0,5,11,16,11) : Block.box(0,s.getValue(FOOT) ? 0 : 5,5,16,11,11);
            case YORUNGE_BEND -> Shapes.or(Block.box(5,0,5,11,5,11), Block.box(11,5,5,16,11,11),
                Block.box(7,3,5,13,9,11));
            case YORUNGE_COVE -> Shapes.or(Block.box(0,13,0,16,16,16),Block.box(0,8,3,16,13,13));
            case AYAZ_STRIP -> switch (s.getValue(FACE)) {
                case FLOOR -> Block.box(0,0,6,16,2,10);
                case CEILING -> Block.box(0,14,6,16,16,10);
                case WALL -> s.getValue(VERTICAL) ? Block.box(6,0,14,10,16,16) : Block.box(0,6,14,16,10,16);
            };
            default -> Shapes.block();
        };
    }

    private static VoxelShape stairs(int count, int margin) {
        VoxelShape shape = Shapes.empty();
        int step = 16 / count;
        for (int i=0; i<16; i+=step)
            shape = Shapes.or(shape, Block.box(margin,0,i,16-margin,i+step,i+step));
        return shape;
    }

    private static VoxelShape transform(BlockState s, Part part) {
        return transform(s,outline(part,s));
    }
    static VoxelShape transform(BlockState s,VoxelShape source) {
        var result = Shapes.empty();
        boolean flip = s.hasProperty(HALF) && s.getValue(HALF)==Half.TOP;
        for (var box : source.toAabbs()) {
            double a=box.minX, b=box.minZ, c=box.maxX, d=box.maxZ;
            for (Direction dir=Direction.NORTH; dir!=s.getValue(FRONT); dir=dir.getClockWise()) {
                double oldA=a, oldC=c;
                a=1-d; c=1-b; b=oldA; d=oldC;
            }
            result = Shapes.or(result, Shapes.box(a, flip ? 1-box.maxY : box.minY, b,
                                                  c, flip ? 1-box.minY : box.maxY, d));
        }
        return result.optimize();
    }

    private static class Fitting extends Block {
        final Part part;
        private final Map<BlockState,VoxelShape> shapes = new IdentityHashMap<>();
        Fitting(Properties props, Part part) {
            super(props);
            this.part = part;
            registerDefaultState(defaultBlockState().setValue(FRONT,Direction.NORTH));
            for (var s : getStateDefinition().getPossibleStates()) shapes.put(s, transform(s,part));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FRONT); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
            return defaultBlockState().setValue(FRONT,c.getHorizontalDirection().getOpposite());
        }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter w, BlockPos p, CollisionContext ctx) {
            return shapes.get(s);
        }
        @Override protected BlockState rotate(BlockState s, Rotation r) {
            return s.setValue(FRONT,r.rotate(s.getValue(FRONT)));
        }
        @Override protected BlockState mirror(BlockState s, Mirror m) {
            if (m==Mirror.NONE) return s;
            var dir = m.mirror(s.getValue(FRONT));
            // The elbow joins north and east. The arch turns along X with symmetric front and back.
            if (part==Part.AYAZ_ELBOW) dir=dir.getCounterClockWise();
            if (part==Part.YORUNGE_BEND) dir=dir.getOpposite();
            return s.setValue(FRONT,dir);
        }
    }

    private static final class Reversible extends Fitting {
        Reversible(Properties props, Part part) {
            super(props,part);
            registerDefaultState(defaultBlockState().setValue(HALF,Half.BOTTOM));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FRONT,HALF); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
            Direction face = c.getClickedFace();
            boolean top = face==Direction.DOWN || face!=Direction.UP && c.getClickLocation().y-c.getClickedPos().getY()>.5;
            return super.getStateForPlacement(c).setValue(HALF, top ? Half.TOP : Half.BOTTOM);
        }
    }

    // Extend a run when the end of an existing strip is clicked.
    private static boolean along(BlockState previous, Direction side) {
        return previous.getValue(VERTICAL) ? side.getAxis().isVertical()
            : side.getAxis()==previous.getValue(FRONT).getClockWise().getAxis();
    }

    private static final class Trim extends Fitting {
        Trim(Properties props) {
            super(props,Part.YORUNGE_TRIM);
            registerDefaultState(defaultBlockState().setValue(VERTICAL,false).setValue(FOOT,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FRONT,VERTICAL,FOOT); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
            Direction face = c.getClickedFace();
            var previous = c.getLevel().getBlockState(c.getClickedPos().relative(face.getOpposite()));
            if (!c.isSecondaryUseActive() && previous.is(this) && along(previous, face)) return previous;
            return super.getStateForPlacement(c).setValue(VERTICAL,c.isSecondaryUseActive())
                .setValue(FOOT,face==Direction.UP && !c.isSecondaryUseActive());
        }
    }

    private static final class Strip extends Fitting {
        Strip(Properties props) {
            super(props,Part.AYAZ_STRIP);
            registerDefaultState(defaultBlockState().setValue(FACE,AttachFace.FLOOR).setValue(VERTICAL,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FRONT,FACE,VERTICAL); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
            Direction face = c.getClickedFace();
            var previous = c.getLevel().getBlockState(c.getClickedPos().relative(face.getOpposite()));
            if (previous.is(this) && along(previous,face)) return previous;
            if (face.getAxis().isHorizontal())
                return defaultBlockState().setValue(FRONT,face).setValue(FACE,AttachFace.WALL)
                    .setValue(VERTICAL,c.isSecondaryUseActive());
            return super.getStateForPlacement(c).setValue(FACE,face==Direction.UP ? AttachFace.FLOOR : AttachFace.CEILING);
        }
    }
}
