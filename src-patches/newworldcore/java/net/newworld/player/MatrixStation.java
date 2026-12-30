package net.newworld.player;

import java.util.Arrays;
import java.util.Locale;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** WorldEdit service stations. One inert rendering anchor per copy, never a second ship controller. */
final class MatrixStation extends Block implements EntityBlock {
    static final DirectionProperty FRONT=BlockStateProperties.HORIZONTAL_FACING;
    static final ResourceLocation ID=key("matrix_station");
    static final ResourceLocation SHELL=key("matrix_shell");
    static final ResourceLocation BASE=key("matrix_plinth");
    static BlockEntityType<Display> displayType;
    static ResourceLocation key(String name){return ResourceLocation.fromNamespaceAndPath("newworldcore",name);}
    static ResourceLocation id(MatrixBank bank){return key("station_"+bank.name().toLowerCase(Locale.ROOT));}
    static Properties props(){return Properties.of().noOcclusion().noLootTable().sound(SoundType.METAL)
            .strength(-1,3600000).pushReaction(PushReaction.BLOCK);}
    static void register(RegisterEvent e){
        e.register(Registries.BLOCK,SHELL,()->new Block(props()){
            @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
        });
        e.register(Registries.BLOCK,BASE,()->new Block(props().lightLevel(s->9)));
        for(var m:MatrixBank.values())e.register(Registries.BLOCK,id(m),()->new MatrixStation(m));
        e.register(Registries.BLOCK_ENTITY_TYPE,ID,()->{
            var types=Arrays.stream(MatrixBank.values()).map(m->BuiltInRegistries.BLOCK.get(id(m))).toArray(Block[]::new);
            return displayType=BlockEntityType.Builder.of(Display::new,types).build(null);
        });
    }
    final MatrixBank bank;
    private MatrixStation(MatrixBank bank){
        super(props());
        this.bank=bank;
        registerDefaultState(defaultBlockState().setValue(FRONT,Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FRONT);}
    @Override protected RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FRONT,r.rotate(s.getValue(FRONT)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FRONT)));}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Display(p,s);}

    static final class Display extends BlockEntity {
        Display(BlockPos pos,BlockState state){super(displayType,pos,state);}
        MatrixBank bank(){return ((MatrixStation)getBlockState().getBlock()).bank;}
        Direction face(){return getBlockState().getValue(FRONT);}
        // Anchor is centered in the machine, two blocks above the footplate.
        BlockPos corner(int sign){
            return getBlockPos().relative(face().getClockWise(),sign*(bank().width/2))
                    .relative(face(),sign*2).above(sign*2);
        }
        boolean contains(BlockPos p){
            var d=p.subtract(getBlockPos());
            return Math.abs(d.getY())<=2&&Math.abs(face().getAxis().choose(d.getX(),0,d.getZ()))<=2
                &&Math.abs(face().getClockWise().getAxis().choose(d.getX(),0,d.getZ()))<=bank().width/2;
        }
        boolean complete(ServerLevel w){
            if(isRemoved()||!w.hasChunkAt(getBlockPos())||w.getBlockEntity(getBlockPos())!=this)return false;
            var shell=BuiltInRegistries.BLOCK.get(SHELL);
            var base=BuiltInRegistries.BLOCK.get(BASE);
            for(var p:BlockPos.betweenClosed(corner(-1),corner(1))){
                if(p.equals(getBlockPos()))continue;
                if(!w.hasChunkAt(p)||!w.getBlockState(p).is(p.getY()==getBlockPos().getY()-2?base:shell))return false;
            }
            return true;
        }
    }
    static boolean part(BlockState state){
        return state.getBlock() instanceof MatrixStation||state.is(BuiltInRegistries.BLOCK.get(BASE))
                ||state.is(BuiltInRegistries.BLOCK.get(SHELL));
    }
    static Display find(ServerLevel w,BlockPos at){
        // No world scan or ticker. Only the four loaded chunks within three blocks of a click.
        for(int x=(at.getX()-3)>>4;x<=(at.getX()+3)>>4;x++)for(int z=(at.getZ()-3)>>4;z<=(at.getZ()+3)>>4;z++){
            var chunk=w.getChunkSource().getChunkNow(x,z);
            if(chunk==null)continue;
            for(var be:chunk.getBlockEntities().values())
                if(be instanceof Display d&&!d.isRemoved()&&d.contains(at)&&d.complete(w))return d;
        }
        return null;
    }
    static boolean interact(PlayerInteractEvent.RightClickBlock e,BlockState s){
        if(!part(s))return false;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(!(e.getEntity() instanceof ServerPlayer p)||!p.mayBuild()||p.isSpectator()||!p.canInteractWithBlock(e.getPos(),1))return true;
        var w=p.serverLevel();
        var d=find(w,e.getPos());
        if(d==null){
            p.displayClientMessage(Component.literal("§eMatris kasası eksik. Şemayı boş bir alana tek parça yapıştır."),true);
        }else if(!Expedition.aboard(p)){
            p.displayClientMessage(Component.literal("§eTasarım önizlemesi. Panel kendi geminde çalışır."),true);
        }else if(!d.bank().connected(p,MatrixBank.anchor(w,d.bank().port))){
            p.displayClientMessage(Component.literal("§eAna matris bağlı değil. Alt güvertedeki denetleyiciyi ve kasayı kontrol et."),true);
        }else{
            BridgeTraining.visitBank(p,d.bank().port);
            DeckMenu.open(p,e.getPos(),"bank");
        }
        return true;
    }
}
