package net.newworld.player;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** One set of sites in the shared Overworld. No worldgen hook or background chunk tickets.
 * Preview and installation both validate the entire parcel. Only air is ever written. */
final class FieldSites extends SavedData {
    static final String[] NAMES={"Dere Pompa Evi","Sessiz Röle","On Bir Kuyusu"};
    static final String[] PROOF={"pump_sample","relay_tapes","well_trace"};
    static final int[] RADIUS={112,208,384};
    static final Block PANEL=CHISELED_TUFF_BRICKS;
    private static final Set<Block> GROUND=Set.of(GRASS_BLOCK,DIRT,COARSE_DIRT,STONE,GRAVEL,SAND,
            RED_SAND,SANDSTONE,RED_SANDSTONE,PODZOL,MYCELIUM,ANDESITE,GRANITE,DIORITE,TERRACOTTA,MUD);
    private static final Set<Block> HERBS=Set.of(SHORT_GRASS,TALL_GRASS,FERN,LARGE_FERN,DANDELION,
            POPPY,AZURE_BLUET,OXEYE_DAISY,CORNFLOWER,SNOW);
    // A single clover on the margin used to reject a whole meadow. Inspect the
    // underlying ground without removing plants. Exclude crops, trees and fluids.
    private static final Set<String> WILD=Set.of("regions_unexplored:clover","regions_unexplored:grass_sprouts",
            "regions_unexplored:blue_lupine","regions_unexplored:red_lupine","regions_unexplored:yellow_lupine",
            "regions_unexplored:purple_lupine","regions_unexplored:tassel","natures_spirit:oat_grass",
            "natures_spirit:anemone","born_in_chaos_v1:marigolds");
    private static final Set<String> ROCK=Set.of("regions_unexplored:chalk_grass_block",
            "regions_unexplored:chalk","regions_unexplored:peat_mud","quark:permafrost","quark:shale");
    private static final int RELIEF=5;
    private static boolean soil(ServerLevel w,BlockPos top,int base){
        for(int layer=0;layer<=2 && top.getY()>=base-RELIEF-1;layer++,top=top.below()){
            var state=w.getBlockState(top);
            if(state.hasBlockEntity()||!state.getFluidState().isEmpty())return false;
            if(GROUND.contains(state.getBlock())||state.is(SNOW_BLOCK))return true;
            if(HERBS.contains(state.getBlock())||state.is(BlockTags.SMALL_FLOWERS))continue;
            var key=BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            if(!WILD.contains(key))return ROCK.contains(key);
        }
        return false;
    }
    private final CompoundTag data;
    private FieldSites(CompoundTag tag){data=tag;}
    static FieldSites get(ServerPlayer p){
        return p.server.overworld().getDataStorage().computeIfAbsent(new Factory<>(
                ()->new FieldSites(new CompoundTag()),(tag,r)->new FieldSites(tag)),"newworld_station11");
    }
    @Override public CompoundTag save(CompoundTag root,HolderLookup.Provider r){return root.merge(data);}
    BlockPos point(int n){return data.contains("site"+n)?BlockPos.of(data.getLong("site"+n)):null;}
    boolean claimed(int n){return data.getBoolean("loot"+n);}
    void claim(int n){data.putBoolean("loot"+n,true);setDirty();}
    static boolean inField(ServerPlayer p){return p.serverLevel()==p.server.overworld()&&p.isAlive()&&!p.isSpectator();}
    static int at(ServerPlayer p,BlockPos target){
        if(!inField(p))return -1;
        var sites=get(p);
        for(int i=0;i<3;i++)if(target.equals(sites.point(i)))return i;
        return -1;
    }
    // Distances use the original fix, even if the ship subsequently moves.
    BlockPos origin(ServerPlayer p){
        if(data.contains("origin"))return BlockPos.of(data.getLong("origin"));
        var ship=Expedition.owner(p);
        if(ship==null||ship.getExteriorWorld()!=p.server.overworld())return null;
        var door=ship.getCurrentExteriorPosition();
        if(door!=null){data.putLong("origin",door.asLong());setDirty();}
        return door;
    }
    static int distance(BlockPos a,BlockPos b){return (int)Math.hypot(a.getX()-b.getX(),a.getZ()-b.getZ());}
    private static boolean eligible(ServerPlayer p,BlockPos q){
        return inField(p)&&p.mayBuild()&&p.serverLevel().canSeeSky(p.blockPosition())
            &&p.serverLevel().getWorldBorder().isWithinBounds(q);
    }
    private static final int[] X={6,7,6}, Z={4,5,6};
    private static int surface(ServerLevel w,int x,int z){
        // Never wait for a chunk under generation while probing the 24 directions.
        var chunk=w.getChunkSource().getChunkNow(x>>4,z>>4);
        if(chunk==null)return Integer.MIN_VALUE;
        return 1+chunk.getHeight(Heightmap.Types.WORLD_SURFACE,x&15,z&15);
    }
    private boolean spaced(int n,BlockPos q,BlockPos base){
        if(base==null || distance(q,base)<RADIUS[n])return false;
        for(int i=0;i<3;i++)if(point(i)!=null&&distance(q,point(i))<64)return false;
        return true;
    }
    BlockPos search(ServerPlayer p,int n){
        if(point(n)!=null||!eligible(p,p.blockPosition()))return null;
        var w=p.serverLevel();
        var base=origin(p);
        for(int r:new int[]{15,22,30})for(int j=0;j<8;j++){
            var dir=p.getDirection();
            int side=j<4?0:1;
            for(int k=0;k<j%4;k++)dir=dir.getClockWise();
            var q=p.blockPosition().relative(dir,r).relative(dir.getClockWise(),side*r);
            if(!spaced(n,q,base))continue;
            int high=Integer.MIN_VALUE,low=Integer.MAX_VALUE;
            boolean valid=true;
            outer:for(int x=-X[n];x<=X[n];x++)for(int z=-Z[n];z<=Z[n];z++){
                int h=surface(w,q.getX()+x,q.getZ()+z);
                if(h==Integer.MIN_VALUE){valid=false;break outer;}
                high=Math.max(high,h);low=Math.min(low,h);
                if(high-low>RELIEF){valid=false;break outer;}
            }
            if(!valid)continue;
            var panel=new BlockPos(q.getX(),high+1,q.getZ());
            if(plan(p,n,panel)!=null)return panel;
        }
        return null;
    }
    private Plan plan(ServerPlayer p,int n,BlockPos panel){
        var w=p.serverLevel();
        int a=X[n],b=Z[n],y=panel.getY()-1,h=n==1?14:9;
        if(!eligible(p,panel)||!spaced(n,panel,origin(p))||w.isOutsideBuildHeight(panel.above(h))
                ||Math.abs(p.getY()-panel.getY())>16
                ||!w.getEntities((net.minecraft.world.entity.Entity)null,new AABB(panel).inflate(a+1,RELIEF+1,b+1).expandTowards(0,h-RELIEF-1,0)).isEmpty())return null;
        var s=new Plan(panel.below());
        for(int x=-a-1;x<=a+1;x++)for(int z=-b-1;z<=b+1;z++){
            var floor=s.base.offset(x,0,z);
            if(!w.hasChunkAt(floor)||!w.getWorldBorder().isWithinBounds(floor)||!w.mayInteract(p,floor))return null;
            int top=surface(w,floor.getX(),floor.getZ());
            boolean inside=Math.abs(x)<=a&&Math.abs(z)<=b;
            if(top<y-RELIEF || top>y+(inside?0:1))return null;
            if(!soil(w,floor.atY(top-1),y))return null;
            if(!inside){
                if(z==b+1 && x==0){
                    if(top>y)return null;
                    for(int k=top-y;k<=0;k++)s.blocks.put(floor.above(k),
                            LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.SOUTH));
                }
                continue;
            }
            s.b(x,0,z,n==0?SPRUCE_PLANKS:n==1?STONE_BRICKS:POLISHED_BASALT);
            if((Math.abs(x)==a||Math.abs(z)==b||x%4==0&&z%4==0))
                for(int k=top-y;k<0;k++)s.b(x,k,z,COBBLESTONE);
            if(x==0&&z==b){
                // The lowest ladder rung must have a solid backing on sloped ground.
                int approach=surface(w,floor.getX(),floor.getZ()+1);
                if(approach<y-RELIEF||approach>y)return null;
                for(int k=approach-y;k<top-y;k++){
                    var back=floor.above(k);
                    if(!w.getBlockState(back).isFaceSturdy(w,back,Direction.SOUTH))return null;
                }
            }
        }
        if(n==0)s.pump();else if(n==1)s.relay();else s.well();
        s.b(0,1,0,PANEL);
        s.b(-1,1,0,POLISHED_TUFF);
        s.b(1,1,0,POLISHED_TUFF);
        s.b(0,1,-1,CYAN_CONCRETE);
        for(var pos:s.blocks.keySet())if(!w.isEmptyBlock(pos)||w.getBlockEntity(pos)!=null)return null;
        return s;
    }
    boolean install(ServerPlayer p,int n,BlockPos panel){
        if(point(n)!=null||panel==null||distance(p.blockPosition(),panel)>48)return false;
        var plan=plan(p,n,panel);
        if(plan==null)return false;
        var w=p.serverLevel();
        // Connect the rail segments in the plan before placement, without
        // emitting a neighbor update storm or modifying anything outside the parcel.
        plan.connect();
        var placed=new ArrayList<BlockPos>();
        for(var entry:plan.blocks.entrySet()){
            var pos=entry.getKey();
            if(!w.isEmptyBlock(pos)||!w.setBlock(pos,entry.getValue(),2)){
                for(var q:placed.reversed())if(w.getBlockState(q)==plan.blocks.get(q))w.setBlock(q,AIR.defaultBlockState(),2);
                return false;
            }
            placed.add(pos);
        }
        data.putLong("site"+n,panel.asLong());setDirty();
        return true;
    }
    private static final class Plan {
        final BlockPos base;
        final Map<BlockPos,BlockState> blocks=new LinkedHashMap<>();
        Plan(BlockPos base){this.base=base;}
        void b(int x,int y,int z,Block t){blocks.put(base.offset(x,y,z),t.defaultBlockState());}
        void stair(int x,int y,int z,Block t,Direction facing){
            blocks.put(base.offset(x,y,z),t.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,facing));
        }
        void connect(){
            blocks.replaceAll((pos,state)->{
                if(!state.is(IRON_BARS))return state;
                for(Direction dir:Direction.Plane.HORIZONTAL){
                    var adjacent=blocks.get(pos.relative(dir));
                    if(adjacent!=null&&(adjacent.is(IRON_BARS)||adjacent.is(WHITE_TERRACOTTA)
                            ||adjacent.is(POLISHED_ANDESITE)||adjacent.is(POLISHED_TUFF)||adjacent.is(BASALT)))
                        state=state.setValue(switch(dir){
                            case NORTH -> BlockStateProperties.NORTH;
                            case SOUTH -> BlockStateProperties.SOUTH;
                            case WEST -> BlockStateProperties.WEST;
                            default -> BlockStateProperties.EAST;
                        },true);
                }
                return state;
            });
        }
        void pillar(int x,int z,int from,int to,Block t){for(int y=from;y<=to;y++)b(x,y,z,t);}
        void shell(int a,int b,Block post,Block wall,Block roof){
            for(int x=-a;x<=a;x++)for(int z=-b;z<=b;z++){
                if(Math.abs(x)!=a&&Math.abs(z)!=b)continue;
                if(z==b&&Math.abs(x)<=1){b(x,4,z,post);continue;}
                boolean log=Math.abs(x)==a&&Math.abs(z)==b;
                for(int y=1;y<=4;y++)b(x,y,z,log?post:y==2||y==3?LIGHT_BLUE_STAINED_GLASS:y==1?MOSSY_COBBLESTONE:wall);
            }
            for(int x=-a-1;x<=a+1;x++)for(int z=-b-1;z<=b+1;z++){
                int y=5+(b+1-Math.abs(z))/2;
                if(z==0||Math.abs(z)%2==1)b(x,y,z,roof==SPRUCE_STAIRS?SPRUCE_PLANKS:DEEPSLATE_TILES);
                else stair(x,y,z,roof,z<0?Direction.SOUTH:Direction.NORTH);
                if(Math.abs(x)==a)for(int k=5;k<y;k++)b(x,k,z,wall);
            }
            for(int x:new int[]{-2,2}){
                b(x,1,b+1,post);b(x<0?-3:3,1,b+1,LANTERN);
                b(x,3,b+1,STRIPPED_DARK_OAK_LOG);
                b(x,2,b+1,DARK_OAK_FENCE);
                b(x,4,b+1,wall);
            }
            for(int x=-1;x<=1;x++){
                b(x,4,b+1,CYAN_CONCRETE);
                b(x,5,b+1,DARK_OAK_PLANKS);
                blocks.put(base.offset(x,3,b+1),DARK_OAK_STAIRS.defaultBlockState()
                        .setValue(BlockStateProperties.HALF,Half.TOP)
                        .setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.NORTH));
            }
            for(int x=-1;x<=1;x++)for(int y:new int[]{2,4})b(x,y,-b,CYAN_CONCRETE);
            blocks.put(base.offset(0,5,0),LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING,true));
            b(0,6,0,CHAIN);
        }
        void pump(){
            shell(3,3,STRIPPED_SPRUCE_LOG,SPRUCE_PLANKS,SPRUCE_STAIRS);
            for(int y=1;y<=5;y++)for(int z=-2;z<=2;z++){
                int r=Math.abs(y-3)+Math.abs(z);
                if(r==3||r==2||y==3||z==0)b(-5,y,z,r==3?DARK_OAK_PLANKS:STRIPPED_SPRUCE_LOG);
            }
            for(int x=-6;x<=-3;x++)blocks.put(base.offset(x,3,0),
                    STRIPPED_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS,Direction.Axis.X));
            for(int z=-3;z<=3;z++){
                b(-5,0,z,LIGHT_BLUE_STAINED_GLASS);b(-6,0,z,DARK_OAK_PLANKS);
            }
            for(int z=0;z<=3;z++){b(5,1,z,BLUE_TERRACOTTA);b(4,1,z,SPRUCE_SLAB);}
            for(int x=4;x<=5;x++)for(int z=-2;z<=0;z++){
                pillar(x,z,1,3,CYAN_STAINED_GLASS);b(x,4,z,SMOOTH_STONE_SLAB);
            }
            for(int x=1;x<=5;x++)b(x,1,1,BLUE_TERRACOTTA);
            for(int x:new int[]{-2,-1}){b(x,1,-2,SPRUCE_PLANKS);b(x,2,-2,FLOWER_POT);}
            b(-2,1,0,STONE_BRICKS);
        }
        void relay(){
            shell(4,3,STONE_BRICKS,SMOOTH_STONE,DEEPSLATE_TILE_STAIRS);
            for(int x:new int[]{-6,6}){
                pillar(x,-2,1,5,IRON_BARS);
                b(x,6,-2,WHITE_TERRACOTTA);
                b(x,7,-2,LIGHT_BLUE_STAINED_GLASS);
                for(int z=-1;z<=2;z++)b(x,1,z,DEEPSLATE_TILE_SLAB);
            }
            for(int x:new int[]{-6,6}){
                pillar(x,2,1,3,SMOOTH_STONE);b(x,4,2,RED_TERRACOTTA);b(x,5,2,WHITE_TERRACOTTA);
                for(int z=-1;z<=1;z++)b(x,4,z,BLACK_CONCRETE);
                b(x,6,2,RED_STAINED_GLASS);
            }
            pillar(-2,-1,1,10,POLISHED_ANDESITE);
            b(-2,10,-1,RED_TERRACOTTA);
            for(int x=-4;x<=0;x++)b(x,11,-1,x%2==0?WHITE_TERRACOTTA:IRON_BARS);
            b(-2,12,-1,IRON_BARS);
            b(-2,13,-1,RED_STAINED_GLASS);
            for(int x:new int[]{-2,2}){b(x,1,0,NOTE_BLOCK);b(x,2,0,WHITE_TERRACOTTA);}
        }
        void well(){
            for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
                if(Math.abs(x)==6||z==-6||z==6&&Math.abs(x)>1)b(x,1,z,IRON_BARS);
                if(Math.abs(x)<=3&&Math.abs(z)<=3){
                    b(x,0,z,DEEPSLATE_TILES);
                    if(Math.abs(x)==3||Math.abs(z)==3&&z<0)b(x,1,z,DEEPSLATE_BRICKS);
                    if(Math.abs(x)==2&&Math.abs(z)<=2)b(x,1,z,ORANGE_TERRACOTTA);
                }
            }
            for(int x:new int[]{-4,4}){
                pillar(x,-4,1,7,BASALT);
                for(int y:new int[]{3,6})b(x,y,-4,ORANGE_TERRACOTTA);
                b(x,8,-4,IRON_BARS);b(x,9,-4,LIGHT_BLUE_STAINED_GLASS);
                for(int z=-3;z<=3;z++)b(x,1,z,TUFF_BRICK_SLAB);
                for(int y:new int[]{2,4})for(int i=-1;i<=1;i++)b(i,y,-6,CYAN_TERRACOTTA);
                b(x,1,5,LANTERN);
            }
            for(int x:new int[]{-2,2})pillar(x,-6,1,4,POLISHED_TUFF);
            for(int x=-1;x<=1;x++){
                b(x,0,5,ORANGE_TERRACOTTA);b(x,0,4,CHISELED_DEEPSLATE);
                b(x,1,-3,BLACK_STAINED_GLASS);b(x,0,-2,BLACK_CONCRETE);
            }
            for(int x:new int[]{-4,4}){
                for(int y=1;y<=5;y++)b(x,y,-3,POLISHED_BLACKSTONE_BRICKS);
                b(x,5,-2,LANTERN);
                b(x,4,-2,POLISHED_BLACKSTONE_BRICKS);
            }
        }
    }
}
