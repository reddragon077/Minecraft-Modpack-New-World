package net.newworld.player;

import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import static net.newworld.player.StationMenu.*;

/** Stateless, movable fittings. Only the original console is a processing anchor.
 * Looking at the front, the top row reads drawer, head, display. */
@EventBusSubscriber(modid="newworldcore")
public final class LabAssembly {
    private LabAssembly(){}
    enum Part {
        BODY("lab_housing"), TRAY("lab_drawer"), SCAN("sample_scanner"),
        ARM("refit_arm"), SCREEN("lab_display");
        final ResourceLocation key;
        Part(String path){key=ResourceLocation.fromNamespaceAndPath("newworldcore",path);}
        Block block(){return BuiltInRegistries.BLOCK.get(key);}
    }

    private static final class Face extends Block {
        Face(Properties props){
            super(props);
            registerDefaultState(defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            b.add(BlockStateProperties.HORIZONTAL_FACING);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
            return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,ctx.getHorizontalDirection().getOpposite());
        }
        @Override protected BlockState rotate(BlockState s,Rotation r){
            return s.setValue(BlockStateProperties.HORIZONTAL_FACING,r.rotate(s.getValue(BlockStateProperties.HORIZONTAL_FACING)));
        }
        @Override protected BlockState mirror(BlockState s,Mirror m){
            return rotate(s,m.getRotation(s.getValue(BlockStateProperties.HORIZONTAL_FACING)));
        }
    }

    @SubscribeEvent public static void register(RegisterEvent e){
        for(var part:Part.values()){
            e.register(Registries.BLOCK,part.key,()->{
                var props=BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(3,5).requiresCorrectToolForDrops();
                if(part==Part.BODY)return new Block(props);
                return new Face(props.noOcclusion().lightLevel(s->5));
            });
            e.register(Registries.ITEM,part.key,()->new BlockItem(part.block(),new Item.Properties()));
        }
    }
    @SubscribeEvent public static void creative(BuildCreativeModeTabContentsEvent e){
        if(e.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("functional_blocks")))
            for(var part:Part.values())e.accept(part.block().asItem());
    }

    private static final ResourceLocation ANCHOR=ResourceLocation.parse("kubejs:research_console");
    static int identify(ServerLevel w,BlockPos base,BlockPos access){
        if(!w.hasChunkAt(base) || !BuiltInRegistries.BLOCK.getKey(w.getBlockState(base).getBlock()).equals(ANCHOR))return -1;
        var top=base.above();
        var unit=w.getBlockState(top);
        int kind=unit.is(Part.SCAN.block())?SCAN:unit.is(Part.ARM.block())?REFIT:-1;
        if(kind<0)return -1;
        Direction front=unit.getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction right=front.getCounterClockWise();
        if(!access.equals(base) && !access.equals(top) && !access.equals(top.relative(right))
                && !access.equals(top.relative(right.getOpposite())))return -1;
        // Never force a neighbour to load, including on a chunk boundary.
        for(int i=-1;i<=1;i++){
            var foot=base.relative(right,i);
            var back=foot.relative(front.getOpposite());
            if(!w.hasChunkAt(foot) || !w.hasChunkAt(back)
                    || !w.getBlockState(back).is(Part.BODY.block()) || !w.getBlockState(back.above()).is(Part.BODY.block()))return -1;
            if(i==0)continue;
            if(!w.getBlockState(foot).is(Part.BODY.block()))return -1;
            var face=w.getBlockState(foot.above());
            if(!face.is((i<0?Part.TRAY:Part.SCREEN).block()) ||
                    face.getValue(BlockStateProperties.HORIZONTAL_FACING)!=front)return -1;
        }
        return kind;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void interact(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND || e.getEntity().isShiftKeyDown() ||
                e.getUseBlock()==TriState.FALSE || e.getUseItem()==TriState.FALSE)return;
        var pos=e.getPos();
        var state=e.getLevel().getBlockState(pos);
        if(!(state.getBlock() instanceof Face))return;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if(!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.mayBuild())return;
        if(DeckBlocks.fixture(p,pos))return;
        if(DeckBlocks.demo(p)){
            DeckMenu.open(p,pos,"lab");
            return;
        }
        if(!Expedition.aboard(p) || Expedition.owner(p)==null){
            p.displayClientMessage(Component.literal("§eBu panel kendi geminde çalışır."),true);
            return;
        }
        var right=state.getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
        var base=pos.below().relative(right,state.is(Part.TRAY.block())?1:state.is(Part.SCREEN.block())?-1:0);
        int kind=identify(p.serverLevel(),base,pos);
        if(kind<0){
            p.displayClientMessage(Component.literal("§e8 gövde ve alt ortada konsol • Üst sıra soldan çekmece, başlık, ekran. Yönleri kontrol et."),true);
            return;
        }
        StationMenu.open(p,pos,base,kind);
    }
}
