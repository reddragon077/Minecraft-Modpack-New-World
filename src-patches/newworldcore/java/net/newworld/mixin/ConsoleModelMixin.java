package net.newworld.mixin;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Renderers are recreated on resource reload. Keep one mesh per renderer and
 * restore the baked pose before applying the current block's animation. */
@Mixin(targets="net.drgmes.dwm.blocks.tardis.consoleunits.tardisconsoleunittoyota.TardisConsoleUnitToyotaBlockRenderer",remap=false)
abstract class ConsoleModelMixin {
    @Unique private ModelPart newworldcore$root;
    @Unique private ModelPart[] newworldcore$parts;

    @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/renderer/blockentity/BlockEntityRendererProvider$Context;bakeLayer(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;"))
    private ModelPart newworldcore$bake(BlockEntityRendererProvider.Context context,ModelLayerLocation layer){
        if(newworldcore$root==null){
            newworldcore$root=context.bakeLayer(layer);
            newworldcore$parts=newworldcore$root.getAllParts().toArray(ModelPart[]::new);
        }else{
            for(var part:newworldcore$parts){
                part.resetPose();
                part.visible=true;
                part.skipDraw=false;
            }
        }
        return newworldcore$root;
    }
}
