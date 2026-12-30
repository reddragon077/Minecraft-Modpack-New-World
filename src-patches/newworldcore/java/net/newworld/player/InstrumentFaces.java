package net.newworld.player;

import java.util.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.*;

/** Select a faceplate when a chunk mesh is built. No ticks, packets or new saved states. */
@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class InstrumentFaces {
    private static final String CORE="newworldcore";
    private static final ModelProperty<String> PANEL=new ModelProperty<>();
    private static final Map<String,String> BRIDGE=Map.of(
        "newworldcore:structure_radar","radar","newworldcore:mining_terminal","strata");
    private static ResourceLocation texture(String key){
        return ResourceLocation.fromNamespaceAndPath(CORE,"block/industrial/"+key);
    }

    @SubscribeEvent public static void bake(ModelEvent.ModifyBakingResult event){
        event.getModels().replaceAll((id,original)->{
            if(!id.id().getNamespace().equals(CORE) || !id.getVariant().startsWith("facing="))return original;
            String key=id.id().getPath();
            boolean bridge=key.equals("bridge_scope");
            if(!bridge && !key.equals("lab_display"))return original;
            // Only our own static, unculled screen surface gets replaced.
            var base=original.getQuads(null,null,RandomSource.create(0),ModelData.EMPTY,null);
            var src=texture(bridge?"sky":"analysis");
            if(base.stream().noneMatch(q->q.getSprite().contents().name().equals(src)))return original;
            Map<String,List<BakedQuad>> choices=new HashMap<>();
            for(String name:bridge?List.of("radar","strata"):List.of("pulse","galley","sky","refit")){
                var sprite=event.getTextureGetter().apply(new Material(TextureAtlas.LOCATION_BLOCKS,texture(name)));
                choices.put(name,base.stream().map(q->q.getSprite().contents().name().equals(src)
                    ? withSprite(q,sprite):q).toList());
            }
            return new Face(original,bridge,Map.copyOf(choices));
        });
    }
    private static BakedQuad withSprite(BakedQuad q,TextureAtlasSprite next){
        var last=q.getSprite();
        int[] data=q.getVertices().clone();
        for(int i=IQuadTransformer.UV0;i+1<data.length;i+=IQuadTransformer.STRIDE){
            data[i]=Float.floatToRawIntBits(next.getU(last.getUOffset(Float.intBitsToFloat(data[i]))));
            data[i+1]=Float.floatToRawIntBits(next.getV(last.getVOffset(Float.intBitsToFloat(data[i+1]))));
        }
        return new BakedQuad(data,q.getTintIndex(),q.getDirection(),next,q.isShade(),q.hasAmbientOcclusion());
    }
    private static final class Face extends BakedModelWrapper<BakedModel> {
        private final boolean bridge;
        private final Map<String,List<BakedQuad>> variants;
        Face(BakedModel original,boolean bridge,Map<String,List<BakedQuad>> variants){
            super(original);
            this.bridge=bridge;
            this.variants=variants;
        }
        private static String key(BlockAndTintGetter view,BlockPos p){
            return BuiltInRegistries.BLOCK.getKey(view.getBlockState(p).getBlock()).toString();
        }
        @Override public ModelData getModelData(BlockAndTintGetter view,BlockPos p,BlockState s,ModelData data){
            ModelData base=super.getModelData(view,p,s,data);
            String below=key(view,p.below());
            String chart=bridge?BRIDGE.get(below):switch(below){
                case "newworldcore:lab_drawer" -> "pulse";
                case "newworldcore:lab_housing" -> "galley";
                default -> null;
            };
            if(!bridge){
                var left=s.getValue(DeckBlocks.FRONT).getClockWise();
                for(var d:List.of(left,left.getOpposite())){
                    switch(key(view,p.relative(d))){
                        case "newworldcore:star_chart" -> chart="sky";
                        case "newworldcore:refit_arm" -> chart="refit";
                        case "newworldcore:sample_scanner" -> chart="analysis";
                    }
                }
            }
            return chart==null?base:base.derive().with(PANEL,chart).build();
        }
        @Override public List<BakedQuad> getQuads(BlockState s,Direction side,RandomSource random,ModelData data,RenderType layer){
            var key=data.get(PANEL);
            if(side==null && key!=null && variants.containsKey(key))return variants.get(key);
            return super.getQuads(s,side,random,data,layer);
        }
    }
}
