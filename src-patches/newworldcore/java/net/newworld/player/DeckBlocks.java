package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid="newworldcore")
public final class DeckBlocks {
    private DeckBlocks(){}
    static final String DEMO="New World - Donanım Güvertesi [TEST]";
    static final List<String> PARTS=List.of("galley_hob","galley_sink","grow_bed","grow_lamp","rinse_column",
        "rinse_jet","med_chair","med_arm","star_chart","power_gauge","warp_lens_unit","drive_rotor","bridge_scope","bridge_brake");
    static final IntegerProperty GROWTH=IntegerProperty.create("stage",0,3);
    static final DirectionProperty FRONT=BlockStateProperties.HORIZONTAL_FACING;

    static boolean demo(ServerPlayer p){
        return p.isCreative() && p.serverLevel()==p.server.overworld() && DEMO.equals(p.server.getWorldData().getLevelName());
    }
    static String key(BlockState s){return BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString();}
    static boolean is(ServerLevel w,BlockPos at,String key){
        return w.hasChunkAt(at) && key(w.getBlockState(at)).equals(key.contains(":")?key:"newworldcore:"+key);
    }
    static class Face extends Block {
        final String type;
        final VoxelShape shape;
        Face(Properties props,String name){
            super(props);
            type=name;
            shape=switch(name){
                case "grow_lamp","rinse_jet" -> box(0,10,0,16,16,16);
                case "grow_bed" -> box(0,0,0,16,8,16);
                case "med_chair" -> box(0,0,0,16,10,16);
                case "med_arm" -> box(0,2,4,16,16,12);
                default -> Shapes.block();
            };
            registerDefaultState(defaultBlockState().setValue(FRONT,Direction.NORTH));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT);}
        @Override public BlockState getStateForPlacement(BlockPlaceContext c){
            return defaultBlockState().setValue(FRONT,c.getHorizontalDirection().getOpposite());
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext ctx){return shape;}
        @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FRONT,r.rotate(s.getValue(FRONT)));}
        @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FRONT)));}
    }
    static final class Bed extends Face {
        Bed(Properties props){
            super(props,"grow_bed");
            registerDefaultState(defaultBlockState().setValue(GROWTH,0));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            super.createBlockStateDefinition(b);b.add(GROWTH);
        }
        @Override protected void onPlace(BlockState s,net.minecraft.world.level.Level w,BlockPos pos,BlockState old,boolean moving){
            super.onPlace(s,w,pos,old,moving);
            int stage=s.getValue(GROWTH);
            if(w instanceof ServerLevel level && stage>0 && !old.is(this))Hydroponics.adopt(level,pos,stage);
        }
        @Override protected void onRemove(BlockState s,net.minecraft.world.level.Level w,BlockPos pos,BlockState next,boolean moving){
            if(w instanceof ServerLevel level && (!next.is(this)||next.getValue(GROWTH)==0) && s.getValue(GROWTH)>0)
                Hydroponics.get(level).release(pos);
            super.onRemove(s,w,pos,next,moving);
        }
        @Override protected void tick(BlockState s,ServerLevel w,BlockPos pos,RandomSource r){
            Hydroponics.advance(w,pos,s);
        }
    }
    static boolean ready(ServerLevel w,BlockPos pos){
        return is(w,pos.above(2),"grow_lamp") && w.isEmptyBlock(pos.above());
    }
    @SubscribeEvent public static void register(RegisterEvent e){
        MatrixBank.register(e);
        MatrixStation.register(e);
        ShipMachine.register(e);
        BridgeWall.register(e);
        ShipDecor.register(e);
        FieldGear.register(e);
        GalleyFood.register(e);
        for(String name:PARTS){
            var id=ResourceLocation.fromNamespaceAndPath("newworldcore",name);
            e.register(Registries.BLOCK,id,()->{
                var prop=BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(3,5)
                    .requiresCorrectToolForDrops().noOcclusion().lightLevel(s->name.equals("grow_lamp")?13:6);
                return name.equals("grow_bed")?new Bed(prop):new Face(prop,name);
            });
            e.register(Registries.ITEM,id,()->new BlockItem(BuiltInRegistries.BLOCK.get(id),new Item.Properties()));
        }
    }
    @SubscribeEvent public static void creative(BuildCreativeModeTabContentsEvent e){
        ShipDecor.creative(e);
        FieldGear.creative(e);
        GalleyFood.creative(e);
        if(e.getTabKey().location().equals(ResourceLocation.withDefaultNamespace("functional_blocks")))
            for(String name:java.util.stream.Stream.concat(PARTS.stream(),BridgeWall.PARTS.stream()).toList()) {
                // Read the three .89 demo instruments in existing saves only.
                if(name.equals("power_gauge") || name.equals("warp_lens_unit") || name.equals("drive_rotor")) continue;
                e.accept(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("newworldcore",name)).asItem());
            }
    }
    static boolean tablet(ItemStack s){
        return BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("kubejs:tanik_tablet");
    }
    static BlockPos archive(ServerLevel w,BlockPos pos){
        if(!is(w,pos,"star_chart"))return null;
        Direction left=w.getBlockState(pos).getValue(FRONT).getClockWise();
        for(BlockPos base:List.of(pos.below(),pos.below().relative(left))){
            if(is(w,base,"kubejs:archive_console") && is(w,base.above(),"star_chart")
                    && is(w,base.above().relative(left.getOpposite()),"star_chart"))return base;
        }
        return null;
    }
    // The display and drawer are shared with the laboratory. Route only matching modules.
    static boolean fixture(ServerPlayer p,BlockPos pos){
        if(!demo(p)&&!Expedition.aboard(p))return false;
        var w=p.serverLevel();
        boolean screen=is(w,pos,"lab_display");
        if(!screen&&!is(w,pos,"lab_drawer"))return false;
        var front=w.getBlockState(pos).getValue(FRONT);
        var dx=front.getClockWise();
        for(int sign:new int[]{-1,1}){
            var side=pos.relative(dx,sign);
            var base=screen?side.below():side;
            var med=base.relative(front);
            if(is(w,med,"med_chair") && is(w,med.above(2),"med_arm")){
                DeckMenu.open(p,med,"med_chair");return true;
            }
            for(String name:List.of("galley_hob","galley_sink")){
                if(is(w,base,name)){
                    DeckMenu.open(p,base,name);return true;
                }
            }
        }
        var chart=screen?pos.relative(dx):pos.relative(dx,-1);
        for(BlockPos at:List.of(chart,chart.below(),chart.above())){
            var base=archive(w,at);
            if(base==null || !p.canInteractWithBlock(at,1))continue;
            if(demo(p))DeckMenu.open(p,at,"star_chart");
            else StationMenu.open(p,at,base,StationMenu.ARCHIVE);
            return true;
        }
        return false;
    }
    // Architectury dispatches DWM's sonic tool at HIGH. Claim only the F1 block first.
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void helm(PlayerInteractEvent.RightClickBlock e){
        if(e.getUseBlock()==TriState.FALSE || e.getUseItem()==TriState.FALSE)return;
        var at=e.getPos();
        var s=e.getLevel().getBlockState(at);
        if(!(s.getBlock() instanceof InteriorKit.Piece piece)||piece.part!=InteriorKit.Part.CONSOLE)return;
        if(e.getEntity().isShiftKeyDown()&&!e.getEntity().getMainHandItem().isEmpty())return;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(e.getHand()!=InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p)
                || p.isSpectator() || !p.mayBuild() || !p.canInteractWithBlock(at,1))return;
        if(p.isShiftKeyDown())p.serverLevel().setBlockAndUpdate(at,s.cycle(InteriorKit.THREE));
        else if(Expedition.aboard(p))DeckMenu.open(p,at,"helm");
        else p.displayClientMessage(Component.translatable("wall.newworldcore.owner"),true);
    }
    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void use(PlayerInteractEvent.RightClickBlock e){
        if(e.getUseBlock()==TriState.FALSE || e.getUseItem()==TriState.FALSE)return;
        var at=e.getPos();
        var s=e.getLevel().getBlockState(at);
        if(BridgeWall.interact(e,s)||ShipMachine.interact(e,s))return;
        if(e.getHand()!=InteractionHand.MAIN_HAND){
            if(MatrixStation.part(s)||s.getBlock() instanceof MatrixBank.Part){
                e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
            }
            return;
        }
        if(MatrixStation.interact(e,s)||MatrixBank.interact(e,s))return;
        boolean stop=key(s).equals("dwm:tardis_ars_destroyer") && tablet(e.getItemStack());
        if(!stop && (!(s.getBlock() instanceof Face) || e.getEntity().isShiftKeyDown()))return;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if(!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.mayBuild() || !p.canInteractWithBlock(at,1))return;
        boolean demo=demo(p);
        if(!demo && !Expedition.aboard(p)){
            p.displayClientMessage(Component.literal("§eBu istasyon kendi geminde çalışır."),true);return;
        }
        if(stop){DeckMenu.open(p,at,"stop");return;}
        var w=p.serverLevel();
        String kind=((Face)s.getBlock()).type;
        if(kind.equals("star_chart")){
            var base=archive(w,at);
            if(base==null){p.displayClientMessage(Component.literal("§eİki harita tablasını seyir konsolunun üstüne ve sağına kur."),true);return;}
            if(!demo){StationMenu.open(p,at,base,StationMenu.ARCHIVE);return;}
        }
        DeckMenu.open(p,at,kind);
    }
}
