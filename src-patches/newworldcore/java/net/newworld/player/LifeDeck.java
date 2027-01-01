package net.newworld.player;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.newworld.player.DeckBlocks.*;

/** Only the stock bridge layout uses these coordinates. Access follows the actual appliances. */
final class LifeDeck {
    private LifeDeck(){}
    static final String LOCKED="Gemi Tanıtımı → İkinci deri • N → Sefer → Kask";
    static boolean available(ServerPlayer p,String kind){
        return switch(kind){
            case "galley_hob","galley_sink","med_chair","med_arm","rinse_column","rinse_jet" ->
                p.isCreative() || ChapterOne.done(p,"suit");
            default -> true;
        };
    }
    static boolean allowPanel(ServerPlayer p,String kind){
        if(available(p,kind))return true;
        p.displayClientMessage(Component.literal("§e"+LOCKED),true);
        return false;
    }
    static boolean validChair(ServerLevel w,BlockPos seat){
        return is(w,seat,"med_chair") && w.isEmptyBlock(seat.above()) && is(w,seat.above(2),"med_arm");
    }
    static void inspect(ServerPlayer p,BlockPos pos,String kind){
        var w=p.serverLevel();
        switch(kind){
            case "galley_hob" -> Preflight.action(p,"galley_open");
            case "galley_sink" -> checkWater(p);
            case "med_chair","med_arm" -> {
                if(validChair(w,kind.equals("med_chair")?pos:pos.below(2)))Preflight.action(p,"med_scan");
            }
            case "rinse_column","rinse_jet" -> {
                if(DeckLife.rinseBase(w,pos,kind)!=null)Preflight.action(p,"rinse_check");
            }
        }
    }
    static void checkWater(ServerPlayer p){
        if(Canteen.left(Canteen.active(p))==ProvisionRules.MAX_SIPS)Preflight.action(p,"galley_water");
    }

    // Middle deck, two compact runs facing the central aisle. No floor replacement.
    static void commission(ServerLevel w){
        var plan=new LinkedHashMap<BlockPos,BlockState>();
        var kitchen=new BlockPos(-8,124,-2);
        var care=new BlockPos(9,124,2);
        var wash=new BlockPos(8,124,-5);
        for(int i=0;i<5;i++){
            String name=switch(i){case 1->"galley_hob";case 2->"lab_housing";case 3->"galley_sink";default->"lab_drawer";};
            part(plan,kitchen.south(i),Direction.EAST,name);
            if(i%2==0)part(plan,kitchen.south(i).above(),Direction.EAST,i==2?"lab_display":"lab_housing");
        }
        part(plan,care.west(),Direction.WEST,"med_chair");
        part(plan,care.west().above(2),Direction.WEST,"med_arm");
        part(plan,care,Direction.WEST,"lab_housing");
        for(int side:new int[]{-1,1}){
            var end=care.south(side);
            part(plan,end,Direction.WEST,"lab_drawer");
            part(plan,end.above(),Direction.WEST,"lab_display");
            part(plan,end.above(2),Direction.WEST,"lab_housing");
        }
        for(int i=0;i<4;i++){
            var at=wash.south(i);
            if(i==0||i==3){
                part(plan,at,Direction.WEST,"rinse_column");
                part(plan,at.above(),Direction.WEST,"rinse_column");
                part(plan,at.above(2),Direction.WEST,"lab_housing");
            }else part(plan,at.above(2),Direction.WEST,"rinse_jet");
        }
        // One pass on a newly commissioned bridge. A changed footprint cancels the whole install.
        for(var pos:BlockPos.betweenClosed(wash,wash.south(3).above(2))){
            if(!w.hasChunkAt(pos)||!w.isEmptyBlock(pos))return;
        }
        for(var pos:plan.keySet()){
            var foot=new BlockPos(pos.getX(),124,pos.getZ());
            if(!is(w,foot.below(),"newworldshipdecor:ship_floor_panel_normal") ||
                    !w.isEmptyBlock(foot)||!w.isEmptyBlock(foot.above())||!w.isEmptyBlock(foot.above(2))||
                    plan.get(pos).isAir())return;
        }
        plan.forEach((pos,state)->w.setBlock(pos,state,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE));
    }
    private static void part(Map<BlockPos,BlockState> plan,BlockPos pos,Direction face,String id){
        var state=BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("newworldcore",id)).defaultBlockState();
        plan.put(pos,state.hasProperty(FRONT)?state.setValue(FRONT,face):state);
    }
}
