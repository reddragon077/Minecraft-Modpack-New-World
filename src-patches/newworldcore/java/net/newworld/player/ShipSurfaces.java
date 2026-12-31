package net.newworld.player;

import java.util.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

/** CTM for flat faces only. All sprites and alternative meshes belong to one resource reload. */
@EventBusSubscriber(modid="newworldcore", value=Dist.CLIENT)
public final class ShipSurfaces {
    private static final Direction[] DIRS=Direction.values();
    private static final ModelProperty<Integer> LINKS=new ModelProperty<>();
    private static final Set<String> HULL=Set.of("ship_wall_panel","ship_ceiling_panel","ship_hull_light",
        "ship_hull_dark","ship_floor_panel","ship_floor_grate");
    private static final Set<String> MATRIX=Set.of("ship_window","ship_service_panel","fe_matrix_wall",
        "warp_matrix_wall","engine_room_wall","fe_matrix_glass","warp_matrix_glass","engine_room_glass");
    private enum Shape { CUBE, PANE, COVER, SLAB }
    private static final int[][] DIAGONAL=new int[6][6];
    private static final int[][] LIPS=new int[6][4];
    private static final int[][] EDGES=new int[6][4];
    private static final int[][] CORNERS=new int[6][4];
    private static final ModelData[] BASIC=new ModelData[64];
    private static int bit(Direction d){return 1<<d.ordinal();}
    static {
        int n=6;
        for(var d:DIRS)for(var e:DIRS)
            if(d.ordinal()<e.ordinal() && d.getAxis()!=e.getAxis())
                DIAGONAL[d.ordinal()][e.ordinal()]=DIAGONAL[e.ordinal()][d.ordinal()]=1<<n++;
        for(var face:DIRS){
            // Standard cube UVs, also used for the UV-locked covers, independent of placement yaw.
            var top=face==Direction.UP?Direction.NORTH:face==Direction.DOWN?Direction.SOUTH:Direction.UP;
            var right=face.getAxis().isVertical()?Direction.EAST:face.getCounterClockWise();
            Direction[] ring={top,right,top.getOpposite(),right.getOpposite()};
            for(int i=0;i<4;i++){
                EDGES[face.ordinal()][i]=bit(ring[i]);
                LIPS[face.ordinal()][i]=DIAGONAL[face.ordinal()][ring[i].ordinal()]<<12;
                CORNERS[face.ordinal()][i]=DIAGONAL[ring[i].ordinal()][ring[(i+1)%4].ordinal()];
            }
        }
        for(int i=0;i<64;i++)BASIC[i]=ModelData.EMPTY.derive().with(LINKS,i).build();
    }
    // Low nibble: connected top/right/bottom/left. High nibble: missing diagonal after each edge.
    private static int faceMask(Direction face,int links){
        int m=0;
        int[] edges=EDGES[face.ordinal()],corners=CORNERS[face.ordinal()];
        int[] lips=LIPS[face.ordinal()];
        for(int i=0;i<4;i++)if((links & edges[i])!=0 && (links & lips[i])==0)m|=1<<i;
        int pairs=m & ((m>>1) | (m<<3));
        for(int i=0;i<4;i++)if((pairs&(1<<i))!=0 && (links&corners[i])!=0)m|=16<<i;
        return m;
    }
    private static boolean valid(int mask){
        int both=mask & ((mask>>1 & 7) | ((mask&1)<<3));
        return ((mask>>4) & ~both)==0;
    }
    private static String family(ResourceLocation id,String variant){
        String name=id.getPath();
        return switch(id.getNamespace()){
            case "newworldmatrix" -> HULL.contains(name)||MATRIX.contains(name)?name:null;
            case "newworldshipdecor" -> name.endsWith("_normal") && HULL.contains(name.substring(0,name.length()-7))
                    ?name.substring(0,name.length()-7):null;
            case "newworldcore" -> switch(name){
                case "decor_ayaz_panel" -> "ayaz";
                case "decor_koz_hull" -> "koz";
                case "decor_yorunge_panel" -> "yorunge";
                case "decor_yorunge_glass" -> "glass";
                case "decor_skin","decor_slab" -> variant.contains("style=2")?"yorunge":
                    variant.contains("style=1")?"koz":"ayaz";
                default -> null;
            };
            default -> null;
        };
    }
    private static TextureAtlasSprite[] sprites(ModelEvent.ModifyBakingResult event,String name){
        var sprites=new TextureAtlasSprite[17];
        for(int i=0;i<sprites.length;i++){
            ResourceLocation key;
            if(i<16 && HULL.contains(name))
                key=ResourceLocation.fromNamespaceAndPath("newworldshipdecor","block/"+name+"_normal_ctm_"+String.format(Locale.ROOT,"%02x",i));
            else if(i<16 && (name.endsWith("_glass")||name.equals("ship_window")||name.equals("ship_service_panel")))
                key=ResourceLocation.fromNamespaceAndPath("newworldmatrix","block/"+name+"_ctm_"+String.format(Locale.ROOT,"%02x",i));
            else key=ResourceLocation.fromNamespaceAndPath("newworldcore",
                "block/decor/skin_"+name+"_"+(i<10?"0":"")+i);
            sprites[i]=event.getTextureGetter().apply(new Material(TextureAtlas.LOCATION_BLOCKS,key));
            if(!sprites[i].contents().name().equals(key))throw new IllegalStateException("Missing "+key);
        }
        return sprites;
    }
    @SubscribeEvent public static void bake(ModelEvent.ModifyBakingResult event){
        var sets=new HashMap<String,TextureAtlasSprite[]>();
        // Legacy forms can have 64 saved states but use the same face layout.
        var meshes=new HashMap<String,Mesh>();
        event.getModels().replaceAll((id,original)->{
            var variant=id.getVariant();
            if(variant.equals("inventory")||variant.equals("standalone"))return original;
            String family=family(id.id(),variant);
            if(family==null)return original;
            var shape=switch(id.id().getPath()){
                case "decor_yorunge_glass" -> Shape.PANE;
                case "decor_skin" -> Shape.COVER;
                case "decor_slab" -> Shape.SLAB;
                default -> Shape.CUBE;
            };
            var tiles=sets.computeIfAbsent(family,key->sprites(event,key));
            String key=id.id().toString()+(shape==Shape.CUBE?"":variant);
            Mesh mesh=meshes.computeIfAbsent(key,k->new Mesh(original,tiles,shape));
            return mesh.axis==null && shape!=Shape.CUBE?original:new Joined(original,shape,mesh);
        });
    }

    // One quad for everyday joins. Only a re-entrant corner needs four quadrants.
    private static void emit(List<BakedQuad> out,BakedQuad q,int mask,TextureAtlasSprite[] tiles){
        var field=InstrumentFaces.withSprite(q,tiles[mask&15]);
        if(mask<16){out.add(field);return;}
        var corner=InstrumentFaces.withSprite(q,tiles[16]);
        for(int i=0;i<4;i++){
            var src=(mask&(16<<i))==0?field:corner;
            int[] v=src.getVertices().clone();
            int stride=IQuadTransformer.STRIDE;
            // Bring all vertices to half distance from the chosen corner, in position and UV space.
            int anchor=0;
            float best=-Float.MAX_VALUE;
            for(int j=0;j<v.length;j+=stride){
                float u=Float.intBitsToFloat(v[j+IQuadTransformer.UV0]);
                float w=Float.intBitsToFloat(v[j+IQuadTransformer.UV0+1]);
                float score=(i<2?u:-u)+(i==1||i==2?w:-w);
                if(score>best){best=score;anchor=j;}
            }
            for(int j=0;j<v.length;j+=stride){
                for(int k=0;k<5;k++){
                    int index=k<3?IQuadTransformer.POSITION+k:IQuadTransformer.UV0+k-3;
                    v[j+index]=Float.floatToRawIntBits((Float.intBitsToFloat(v[j+index])+
                        Float.intBitsToFloat(v[anchor+index]))*.5f);
                }
            }
            out.add(new BakedQuad(v,q.getTintIndex(),q.getDirection(),src.getSprite(),q.isShade(),q.hasAmbientOcclusion()));
        }
    }
    private static final class Mesh {
        final List<List<BakedQuad>>[] sides;
        Direction axis;
        @SuppressWarnings("unchecked")
        Mesh(BakedModel model,TextureAtlasSprite[] tiles,Shape shape){
            sides=new List[7];
            for(int j=0;j<7;j++){
                Direction side=j<6?DIRS[j]:null;
                var base=model.getQuads(null,side,RandomSource.create(0),ModelData.EMPTY,null);
                if(base.isEmpty())continue;
                if(shape!=Shape.CUBE){
                    if(side!=null)continue;
                    for(var q:base)if(q.getSprite().contents().name().getPath().startsWith("block/decor/skin_"))
                        axis=q.getDirection();
                    if(axis==null)continue;
                }else if(side==null||base.size()!=1)continue;
                var list=new ArrayList<List<BakedQuad>>(Collections.nCopies(256,null));
                for(int mask=0;mask<256;mask++)if(valid(mask)){
                    var out=new ArrayList<BakedQuad>();
                    for(var q:base){
                        Direction d=q.getDirection();
                        if(shape==Shape.CUBE || d==axis)emit(out,q,mask,tiles);
                        else if(d==axis.getOpposite()){
                            // Reverse face: map the same world neighbours, including the four corners.
                            int links=0;
                            for(int k=0;k<4;k++){
                                if((mask&(1<<k))!=0)links|=EDGES[axis.ordinal()][k];
                                if((mask&(16<<k))!=0)links|=CORNERS[axis.ordinal()][k];
                            }
                            emit(out,q,faceMask(d,links),tiles);
                        }else{
                            for(int k=0;k<4;k++)if(EDGES[axis.ordinal()][k]==bit(d) && (mask&(1<<k))==0)out.add(q);
                        }
                    }
                    list.set(mask,List.copyOf(out));
                }
                sides[j]=list;
            }
        }
    }
    private static final class Joined extends BakedModelWrapper<BakedModel>{
        final Shape shape;
        final Mesh mesh;
        Joined(BakedModel model,Shape shape,Mesh mesh){super(model);this.shape=shape;this.mesh=mesh;}
        private boolean joins(BlockState a,BlockState b){
            if(!b.is(a.getBlock()))return false;
            return switch(shape){
                case CUBE -> true;
                case PANE -> a.getValue(HORIZONTAL_FACING).getAxis()==b.getValue(HORIZONTAL_FACING).getAxis();
                case SLAB -> a.getValue(HALF)==b.getValue(HALF) && a.getValue(InteriorKit.THREE).equals(b.getValue(InteriorKit.THREE));
                case COVER -> a.getValue(InteriorKit.THREE).equals(b.getValue(InteriorKit.THREE))
                    && a.getValue(ATTACH_FACE)==b.getValue(ATTACH_FACE)
                    && (a.getValue(ATTACH_FACE)!=AttachFace.WALL || a.getValue(HORIZONTAL_FACING)==b.getValue(HORIZONTAL_FACING));
            };
        }
        @Override public ModelData getModelData(BlockAndTintGetter view,BlockPos p,BlockState state,ModelData data){
            ModelData base=super.getModelData(view,p,state,data);
            var cursor=new BlockPos.MutableBlockPos();
            int links=0;
            for(var d:DIRS)if((mesh.axis==null||mesh.axis.getAxis()!=d.getAxis())
                && joins(state,view.getBlockState(cursor.set(p).move(d))))links|=bit(d);
            // Each two-axis neighbour is read at most once. A shared diagonal fills a corner.
            // When only one edge is joined, a solid step in front of it ends the visible panel.
            for(var d:DIRS)for(int i=0;i<d.ordinal();i++){
                int diagonal=DIAGONAL[d.ordinal()][i];
                if(diagonal==0)continue;
                int pair=bit(d)|bit(DIRS[i]);
                if((links&pair)==pair){
                    if(!joins(state,view.getBlockState(cursor.set(p).move(d).move(DIRS[i]))))links|=diagonal;
                }else if(shape==Shape.CUBE && (links&pair)!=0){
                    var next=view.getBlockState(cursor.set(p).move(d).move(DIRS[i]));
                    if(next.is(state.getBlock())||next.isSolidRender(view,cursor))links|=diagonal<<12;
                }
            }
            return base==ModelData.EMPTY && links<64?BASIC[links]:base.derive().with(LINKS,links).build();
        }
        @Override public List<BakedQuad> getQuads(BlockState state,Direction side,RandomSource r,ModelData data,RenderType layer){
            var variants=mesh.sides[side==null?6:side.ordinal()];
            Integer links=data.get(LINKS);
            if(variants!=null && links!=null)
                return variants.get(faceMask(side==null?mesh.axis:side,links));
            return super.getQuads(state,side,r,data,layer);
        }
    }
}
