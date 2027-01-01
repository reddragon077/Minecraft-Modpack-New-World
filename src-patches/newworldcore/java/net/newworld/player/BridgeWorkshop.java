package net.newworld.player;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import igentuman.mbtool.item.MultibuilderItem;
import cy.jdkdigital.productivemetalworks.common.block.FoundryControllerBlock;
import cy.jdkdigital.productivemetalworks.common.block.entity.FoundryControllerBlockEntity;
import cy.jdkdigital.productivemetalworks.common.block.entity.CastingBlockEntity;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import static net.newworld.player.ChapterOne.*;

/** The installed machinery is inspected in place. Normal use still opens the mod's menu. */
@EventBusSubscriber(modid="newworldcore")
public final class BridgeWorkshop {
    private BridgeWorkshop(){}
    private static final String PMW="productivemetalworks:";
    public static final ResourceLocation FOUNDRY=ResourceLocation.parse(
        "newworldcore:mbtool_structures/productive_metalworks/new_world_foundry.nbt");
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void use(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND || e.getUseBlock()==TriState.FALSE ||
           e.getUseItem()==TriState.FALSE || e.getEntity().isSpectator() ||
           !"dwm".equals(e.getLevel().dimension().location().getNamespace()))return;
        BlockPos pos=e.getPos();
        String id=BuiltInRegistries.BLOCK.getKey(e.getLevel().getBlockState(pos).getBlock()).toString();
        if(e.getEntity().isShiftKeyDown()){
            if(id.equals(PMW+"casting_table") && e.getItemStack().is(net.minecraft.world.item.Items.BUCKET)){
                e.setCancellationResult(InteractionResult.SUCCESS);
                e.setCanceled(true);
                if(e.getEntity() instanceof ServerPlayer p && p.mayBuild() && Expedition.aboard(p)
                    && p.canInteractWithBlock(pos,0) && p.serverLevel().mayInteract(p,pos))
                    p.displayClientMessage(Component.literal(flush(p,pos)),true);
                return;
            }
            if(!"mbtool:mbtool".equals(BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).toString()))return;
            boolean extend=id.equals(PMW+"black_foundry_controller");
            // Preserve the no-selection shortcut, but never hijack another schematic.
            if(!extend && e.getFace()!=Direction.UP)return;
            var tool=(MultibuilderItem)e.getItemStack().getItem();
            var selected=tool.getCurrentStructure(e.getItemStack());
            if(selected!=null && !FOUNDRY.equals(selected.getId()))return;
            e.setCancellationResult(InteractionResult.SUCCESS);
            e.setCanceled(true);
            if(e.getEntity() instanceof ServerPlayer p && p.mayBuild() && Expedition.aboard(p))
                p.sendSystemMessage(Component.literal("§bDöküm • "+assemble(p,pos,extend,Direction.EAST).message()));
            return;
        }
        if(!(e.getEntity() instanceof ServerPlayer p) || !Expedition.aboard(p))return;
        if(id.equals(PMW+"black_foundry_controller"))ProductionChamber.inspect(p,pos);
        String key=switch(id){
            case "ae2:energy_acceptor" -> "ae_feed";
            case "ae2:cable_bus" -> pos.getY()>=128?"terminal":"ae_wire";
            case "ae2:drive" -> "drive";
            case "replication:chip_storage" -> "store";
            case "replication:identification_chamber" -> "identify";
            case "replication:replication_terminal" -> "r_terminal";
            case "replication:matter_network_pipe" -> "r_pipe";
            case "replication:disintegrator" -> "recycle";
            default -> id.startsWith("replication_tanks:") && id.contains("_tank_")?"r_tank":"";
        };
        if(!key.isEmpty())award(p,key);
    }
    private static BlockState part(String name,Direction side){
        BlockState state=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(PMW+name)).defaultBlockState();
        if(side==null)return state;
        if(state.hasProperty(BlockStateProperties.HORIZONTAL_FACING))
            return state.setValue(BlockStateProperties.HORIZONTAL_FACING,side);
        return state.hasProperty(BlockStateProperties.FACING)?state.setValue(BlockStateProperties.FACING,side):state;
    }
    // Discard traces only. Never remove a cast, a cooling pour or a finished product.
    static String flush(ServerPlayer p,BlockPos pos){
        if(!(p.serverLevel().getBlockEntity(pos) instanceof CastingBlockEntity table))return "Döküm masası yok.";
        var tank=table.getFluidHandler();
        int mb=tank.getFluidAmount();
        if(table.isCooling() || mb>10)return "Döküm korunuyor. Yalnızca 1–10 mB kalıntı temizlenebilir.";
        if(mb==0)return "Masa boş.";
        var items=table.getItemHandler();
        for(int i=0;i<items.getSlots();i++)if(!items.getStackInSlot(i).isEmpty())return "Önce ürünü al.";
        if(tank.drain(mb,IFluidHandler.FluidAction.EXECUTE).isEmpty())return "Kalıntı boşaltılamadı.";
        table.setChanged();
        table.sync(p.serverLevel());
        return mb+" mB kalıntı temizlendi.";
    }
    // Native Multi Builder Tool sends the minimum corner of the rotated preview.
    public record Result(boolean success,String message){}
    private static Result reject(String text){return new Result(false,text);}
    public static Result fromGallery(ServerPlayer p,BlockPos corner,int turn){
        if(!p.mayBuild() || p.isSpectator() || !Expedition.aboard(p)
             || !"dwm".equals(p.level().dimension().location().getNamespace()))
            return reject("Bu planı kendi geminde kullan.");
        var base=switch(turn){
            case 0 -> corner.offset(1,-1,2);
            case 1 -> corner.offset(1,-1,1);
            case 2 -> corner.offset(1,-1,1);
            case 3 -> corner.offset(2,-1,1);
            default -> null;
        };
        if(base==null || !p.serverLevel().hasChunkAt(base))return reject("Geçersiz konum veya yön.");
        return assemble(p,base,false,Direction.from2DDataValue(Direction.EAST.get2DDataValue()+turn));
    }
    private static Result assemble(ServerPlayer p,BlockPos pos,boolean extend,Direction front){
        if(!done(p,"metals"))return reject("Önce Metalürji araştırmasını tamamla.");
        var w=p.serverLevel();
        var plan=new LinkedHashMap<BlockPos,BlockState>();
        if(extend)front=w.getBlockState(pos).getOptionalValue(BlockStateProperties.HORIZONTAL_FACING)
                .orElseGet(()->w.getBlockState(pos).getOptionalValue(BlockStateProperties.FACING).orElse(Direction.EAST));
        if(!front.getAxis().isHorizontal())return reject("Kontrolcü yatay olmalı.");
        var drain=front.getCounterClockWise();
        var center=extend?pos.relative(front.getOpposite()):pos.above(2);
        var controller=center.relative(front);
        int volume=0;
        if(extend){
            try{volume=FoundryControllerBlock.detectMultiblock(w,pos).volume();}
            catch(Exception ex){return reject("Önce eksik duvarları onar.");}
            if(volume<1 || volume>=3 || !w.getBlockState(center.below()).is(part("liquid_heating_coil",null).getBlock()))
                return reject("Alet 1×1 iç hazneyi en fazla üç kata yükseltir.");
            if(!done(p,volume==1?"automation":"arrived_koz"))
                return reject(volume==1?"Önce Elektronik araştırmasını tamamla.":"Önce Köz’e ulaş.");
            for(var d:Direction.Plane.HORIZONTAL)
                plan.put(center.above(volume).relative(d),part("black_fire_bricks",null));
        }else{
            if(!w.getBlockState(pos).isFaceSturdy(w,pos,Direction.UP))return reject("Sağlam zemin seç.");
            plan.put(center.below(),part("liquid_heating_coil",null));
            plan.put(center.relative(drain,2).below(),part("casting_table",null));
            plan.put(center.relative(drain),part("black_foundry_drain",drain));
            plan.put(center.relative(front.getOpposite()),part("black_foundry_tank",front.getOpposite()));
            plan.put(center.relative(drain.getOpposite()),part("black_fire_bricks",null));
            plan.put(center.relative(drain,2),part("foundry_tap",drain));
            plan.put(controller,part("black_foundry_controller",front));
        }
        if(!w.isEmptyBlock(center.above(volume)))return reject("İç hazne boş olmalı.");
        Map<ItemStack,Integer> payment=new IdentityHashMap<>();
        for(var entry:plan.entrySet()){
            var at=entry.getKey();
            var block=entry.getValue();
            if(block.isAir() || !w.hasChunkAt(at) || w.isOutsideBuildHeight(at) || !w.mayInteract(p,at)
                || !w.isEmptyBlock(at) || !w.isUnobstructed(block,at,net.minecraft.world.phys.shapes.CollisionContext.empty())
                || !w.getEntities(null,new AABB(at)).isEmpty())
                return reject("Yer dolu veya kullanılamıyor • "+at.toShortString()+". Ön izleme alanını boşalt.");
            if(p.isCreative())continue;
            ItemStack held=null;
            for(var stack:p.getInventory().items)
                if(stack.is(block.getBlock().asItem()) && stack.getCount()>payment.getOrDefault(stack,0)){held=stack;break;}
            if(held==null)return reject("Eksik parça • "+block.getBlock().getName().getString());
            payment.merge(held,1,Integer::sum);
        }
        // No existing machine, fluid or item handler is removed, even on a failed upgrade.
        var placed=new ArrayList<BlockPos>();
        try{
            for(var entry:plan.entrySet()){
                var at=entry.getKey();
                if(!w.isEmptyBlock(at) || !w.setBlockAndUpdate(at,entry.getValue()))throw new IllegalStateException();
                placed.add(at);
            }
            var data=FoundryControllerBlock.detectMultiblock(w,controller);
            if(data.volume()!=volume+1 || !controller.equals(data.controllerPos())
                    || !(w.getBlockEntity(controller) instanceof FoundryControllerBlockEntity foundry))
                throw new IllegalStateException();
            // Initialize the native tank, coil and slot timers before the first possible input.
            foundry.setMultiBlockData(data);
        }catch(Exception ex){
            Collections.reverse(placed);
            for(var at:placed)if(w.getBlockState(at).is(plan.get(at).getBlock()))w.setBlock(at,Blocks.AIR.defaultBlockState(),35);
            return reject("Döküm haznesi doğrulanamadı. Parçalar çantanda.");
        }
        payment.forEach(ItemStack::shrink);
        p.getInventory().setChanged();
        award(p,"kiln");
        return new Result(true,"Kademe "+(volume+1)+" kuruldu. Tanka lav, masaya kalıp koy.");
    }
}
