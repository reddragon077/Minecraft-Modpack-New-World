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
import cy.jdkdigital.productivemetalworks.common.block.FoundryControllerBlock;
import static net.newworld.player.ChapterOne.*;

/** The installed machinery is inspected in place. Normal use still opens the mod's menu. */
@EventBusSubscriber(modid="newworldcore")
public final class BridgeWorkshop {
    private BridgeWorkshop(){}
    private static final String PMW="productivemetalworks:";
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void use(PlayerInteractEvent.RightClickBlock e){
        if(e.getHand()!=InteractionHand.MAIN_HAND || e.getUseBlock()==TriState.FALSE ||
           e.getUseItem()==TriState.FALSE || e.getEntity().isSpectator() ||
           !"dwm".equals(e.getLevel().dimension().location().getNamespace()))return;
        BlockPos pos=e.getPos();
        String id=BuiltInRegistries.BLOCK.getKey(e.getLevel().getBlockState(pos).getBlock()).toString();
        if(e.getEntity().isShiftKeyDown()){
            if(!"mbtool:mbtool".equals(BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).toString()))return;
            boolean extend=id.equals(PMW+"black_foundry_controller");
            if(!extend && e.getFace()!=Direction.UP)return;
            e.setCancellationResult(InteractionResult.SUCCESS);
            e.setCanceled(true);
            if(e.getEntity() instanceof ServerPlayer p && p.mayBuild() && Expedition.aboard(p))
                p.sendSystemMessage(Component.literal("§bDöküm • "+assemble(p,pos,extend)));
            return;
        }
        if(!(e.getEntity() instanceof ServerPlayer p) || !Expedition.aboard(p))return;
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
    private static String assemble(ServerPlayer p,BlockPos pos,boolean extend){
        if(!done(p,"metals"))return "Önce Metalürji araştırmasını tamamla.";
        var w=p.serverLevel();
        var plan=new LinkedHashMap<BlockPos,BlockState>();
        var center=extend?pos.west():pos.above(2);
        var controller=center.east();
        int volume=0;
        if(extend){
            try{volume=FoundryControllerBlock.detectMultiblock(w,pos).volume();}
            catch(Exception ex){return "Önce eksik duvarları onar.";}
            if(volume<1 || volume>=3 || !w.getBlockState(center.below()).is(part("liquid_heating_coil",null).getBlock()))
                return "Alet 1×1 iç hazneyi en fazla üç kata yükseltir.";
            if(!done(p,volume==1?"automation":"arrived_koz"))
                return volume==1?"Önce Elektronik araştırmasını tamamla.":"Önce Köz’e ulaş.";
            for(var d:Direction.Plane.HORIZONTAL)
                plan.put(center.above(volume).relative(d),part("black_fire_bricks",null));
        }else{
            if(!w.getBlockState(pos).isFaceSturdy(w,pos,Direction.UP))return "Sağlam zemin seç.";
            plan.put(center.below(),part("liquid_heating_coil",null));
            plan.put(center.north(2).below(),part("casting_table",null));
            plan.put(center.north(),part("black_foundry_drain",Direction.NORTH));
            plan.put(center.west(),part("black_foundry_tank",Direction.WEST));
            plan.put(center.south(),part("black_fire_bricks",null));
            plan.put(center.north(2),part("foundry_tap",Direction.NORTH));
            plan.put(controller,part("black_foundry_controller",Direction.EAST));
        }
        if(!w.isEmptyBlock(center.above(volume)))return "İç hazne boş olmalı.";
        Map<ItemStack,Integer> payment=new IdentityHashMap<>();
        for(var entry:plan.entrySet()){
            var at=entry.getKey();
            var block=entry.getValue();
            if(block.isAir() || !w.hasChunkAt(at) || w.isOutsideBuildHeight(at) || !w.mayInteract(p,at)
                || !w.isEmptyBlock(at) || !w.isUnobstructed(block,at,net.minecraft.world.phys.shapes.CollisionContext.empty())
                || !w.getEntities(null,new AABB(at)).isEmpty())
                return "Yer dolu veya kullanılamıyor • "+at.toShortString()+". Musluk kuzeye bakar.";
            if(p.isCreative())continue;
            ItemStack held=null;
            for(var stack:p.getInventory().items)
                if(stack.is(block.getBlock().asItem()) && stack.getCount()>payment.getOrDefault(stack,0)){held=stack;break;}
            if(held==null)return "Eksik parça • "+block.getBlock().getName().getString();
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
            if(data.volume()!=volume+1 || !controller.equals(data.controllerPos()))throw new IllegalStateException();
        }catch(Exception ex){
            Collections.reverse(placed);
            for(var at:placed)if(w.getBlockState(at).is(plan.get(at).getBlock()))w.setBlock(at,Blocks.AIR.defaultBlockState(),35);
            return "Döküm haznesi doğrulanamadı. Parçalar çantanda.";
        }
        payment.forEach(ItemStack::shrink);
        p.getInventory().setChanged();
        return "Kademe "+(volume+1)+" kuruldu. Tanka lav, masaya kalıp koy.";
    }
}
