package net.newworld.player;

import java.util.*;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.newworld.core.*;
import static net.newworld.player.InteriorKit.*;

/** Read one signal per active interior each second. No per-block polling, chunk scans or energy writes. */
@EventBusSubscriber(modid="newworldcore")
public final class ShipLights {
    private ShipLights(){}
    private record Mode(int light,int planet){}
    private static final class Group {
        final Set<Fixture> loaded=Collections.newSetFromMap(new WeakHashMap<>());
        Mode previous;
    }
    private static final Map<ServerLevel,Group> groups=new WeakHashMap<>();

    static final class Fixture extends BlockEntity {
        Fixture(BlockPos pos,BlockState state){super(lightType,pos,state);}
        @Override public void onLoad(){
            super.onLoad();
            if(level instanceof ServerLevel w){
                var g=groups.computeIfAbsent(w,k->new Group());
                g.loaded.add(this);g.previous=null;
            }
        }
        private void detach(){
            if(level instanceof ServerLevel w){
                var g=groups.get(w);
                if(g!=null&&g.loaded.remove(this)&&g.loaded.isEmpty())groups.remove(w);
            }
        }
        @Override public void setRemoved(){detach();super.setRemoved();}
        @Override public void onChunkUnloaded(){detach();super.onChunkUnloaded();}
    }
    static void refresh(Level level,BlockPos pos){
        var group=groups.get(level);
        if(group!=null)group.previous=null;
    }
    private static Mode read(ServerLevel w){
        if(!"dwm".equals(w.dimension().location().getNamespace()))return new Mode(0,0);
        var m=TardisStateManager.get(w).orElse(null);
        if(m==null)return new Mode(0,0);
        var id=m.getId();
        boolean alarm=m.isBroken()||PlayerOverview0670.energySeverity(
            LongFEEnergySystem.getEnergy(w,id),LongFEEnergySystem.getCapacity(w,id))==2||
            PlayerOverview0670.energySeverity(WarpEnergySystem.getEnergy(w),WarpEnergySystem.capacityForShip(id))==2;
        int planet=0;
        var dim=m.getCurrentExteriorDimension();
        for(int i=0;i<Math.min(5,Expedition.ROUTES.size());i++)
            if(Expedition.ROUTES.get(i).world().equals(dim))planet=i+1;
        return new Mode(alarm?2:DeckLife.idle(m)?0:1,planet);
    }
    @SubscribeEvent public static void tick(LevelTickEvent.Post e){
        if(!(e.getLevel() instanceof ServerLevel w)||w.getGameTime()%20!=0)return;
        var g=groups.get(w);
        if(g==null||g.loaded.isEmpty())return;
        Mode now=read(w);
        if(now.equals(g.previous))return;
        g.previous=now;
        for(var f:List.copyOf(g.loaded)){
            if(f.isRemoved()||!w.hasChunkAt(f.getBlockPos()))continue;
            var pos=f.getBlockPos();
            var s=w.getBlockState(pos);
            if(!s.hasProperty(AUTO)||!s.getValue(AUTO))continue;
            var result=s.hasProperty(THREE)?s.setValue(THREE,now.light):s.setValue(SIX,now.planet);
            if(result!=s)w.setBlock(pos,result,Block.UPDATE_CLIENTS);
        }
    }
}
