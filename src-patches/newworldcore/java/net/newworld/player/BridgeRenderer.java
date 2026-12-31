package net.newworld.player;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import static java.lang.Math.*;

/** One reusable surface per instrument, even with several WorldEdit copies. Only the
 * foreground sweep, cube and drill use the frame clock. No framebuffer readbacks. */
@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class BridgeRenderer implements BlockEntityRenderer<BridgeWall.Display> {
    private static final Map<Integer,Surface> PANELS=new HashMap<>();
    private static final CompoundTag EMPTY=new CompoundTag();
    private static CompoundTag feed=EMPTY;
    private static long last;
    private static Object room;
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
        e.registerBlockEntityRenderer(BridgeWall.display,ctx->new BridgeRenderer());
        e.registerBlockEntityRenderer(InteriorKit.plateType,ctx->new PlateText());
    }
    private static final class PlateText implements BlockEntityRenderer<InteriorKit.Plate> {
        @Override public int getViewDistance(){return 24;}
        @Override public void render(InteriorKit.Plate plate,float dt,PoseStack ps,MultiBufferSource out,int light,int overlay){
            var font=Minecraft.getInstance().font;
            var name=plate.name;
            float width=font.width(name);
            float factor=min(.021f,.76f/max(1,width));
            ps.pushPose();
            ps.translate(.5,.5,.5);
            ps.mulPose(Axis.YP.rotationDegrees(switch(plate.getBlockState().getValue(DeckBlocks.FRONT)){
                case NORTH->180;case EAST->90;case WEST->-90;default->0;
            }));
            ps.translate(0,0,-.403);
            ps.scale(factor,-factor,factor);
            font.drawInBatch(name,-width/2,-4,0xff171b29,false,ps.last().pose(),out,
                net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,light);
            ps.popPose();
        }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){
        feed=EMPTY;room=null;PlayerShipScreen.environment=null;NanoVisor.reset();
        var manager=Minecraft.getInstance().getTextureManager();
        PANELS.values().forEach(s->manager.release(s.id));PANELS.clear();
    }
    static void receive(int page,CompoundTag t){
        if(page==-2){PlayerShipScreen.environment=t;NanoVisor.read(t);return;}
        var mc=Minecraft.getInstance();
        if(page==0||page==3||page==4){
            if(mc.player!=null&&mc.screen==null)mc.setScreen(new PlayerShipScreen(page));
        }else if(page==-1){
            feed=t;room=mc.level;last=mc.level==null?0:mc.level.getGameTime();
        }
    }
    @Override public int getViewDistance(){return 48;}
    @Override public AABB getRenderBoundingBox(BridgeWall.Display be){
        return new AABB(be.getBlockPos()).inflate(5.1,.1,5.1).expandTowards(0,7,0);
    }
    private static final class Surface {
        final ResourceLocation id;
        final DynamicTexture tex;
        final BufferedImage img;
        final int page;
        CompoundTag source,previous;
        boolean turkish;
        Surface(int page){
            this.page=page;
            int w=page==0?840:800,h=page==0?720:640;
            img=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
            tex=new DynamicTexture(w,h,true);
            id=MatrixStation.key("dynamic/bridge_"+page);
            Minecraft.getInstance().getTextureManager().register(id,tex);
        }
        void update(CompoundTag state,boolean tr){
            if(source==state&&tr==turkish)return;
            source=state;
            var snapshot=BridgeArt.select(state,page);
            if(turkish!=tr||!snapshot.equals(previous)){
                BridgeArt.paint(img,page,snapshot,tr);
                var buf=tex.getPixels();
                int[] argb=((DataBufferInt)img.getRaster().getDataBuffer()).getData();
                for(int y=0,i=0;y<img.getHeight();y++)for(int x=0;x<img.getWidth();x++){
                    int c=argb[i++];
                    buf.setPixelRGBA(x,y,(c&0xff00ff00)|((c&255)<<16)|((c>>16)&255));
                }
                tex.upload();tex.setFilter(true,false);
            }
            previous=snapshot;turkish=tr;
        }
    }
    @Override public void render(BridgeWall.Display be,float dt,PoseStack ps,MultiBufferSource out,int light,int overlay){
        var w=be.getLevel();
        if(w==null||be.isRemoved()||!(be.getBlockState().getBlock() instanceof BridgeWall))return;
        var eye=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        var at=be.getBlockPos().getCenter();
        if(eye.subtract(at).dot(net.minecraft.world.phys.Vec3.atLowerCornerOf(be.facing().getNormal()))<.45)return;
        var size=be.size();if(!size.ready())return;
        int page=be.page();
        boolean tr="tr_tr".equals(Minecraft.getInstance().getLanguageManager().getSelected());
        var state=room==w&&w.getGameTime()-last<=100&&w.getGameTime()>=last
                &&feed.getString("room").equals(w.dimension().location().toString())?feed:EMPTY;
        var surface=PANELS.computeIfAbsent(page,Surface::new);
        surface.update(state,tr);
        var img=surface.img;
        ps.pushPose();
        ps.translate(.5,size.height()*.5,.5);
        ps.mulPose(Axis.YP.rotationDegrees(switch(be.facing()){
            case NORTH->180;case EAST->90;case WEST->-90;default->0;
        }));
        ps.translate(0,0,.509);
        // Keep instruments round on custom walls. The unused area is matte display glass.
        float scale=min(size.width()/(float)img.getWidth(),size.height()/(float)img.getHeight());
        ps.scale(scale,-scale,scale);
        ps.translate(-img.getWidth()/2.,-img.getHeight()/2.,0);
        // The face and the hands are opaque. Translucent sorting by quad centre
        // used to paint the face over the farther half of the sweep at close range.
        var buf=out.getBuffer(RenderType.entityCutoutNoCull(surface.id));
        var painter=new Plane(ps,buf,overlay);
        float width=img.getWidth(),height=img.getHeight();
        painter.vertex(0,0,0,0,-1,0);painter.vertex(0,height,0,1,-1,0);
        painter.vertex(width,height,1,1,-1,0);painter.vertex(width,0,1,0,-1,0);
        if(!state.isEmpty()&&eye.distanceToSqr(at)<32*32){
            double tick=(w.getGameTime()%24000)+dt;
            if(page==0)painter.reactor(tick,state.getString("motor").equals("READY"));
            if(page==3&&state.contains("route"))painter.sweep(tick);
            if(page==4&&"ON".equals(state.getString("switch"))&&
                    ("SCANNING".equals(state.getString("status"))||"MINING".equals(state.getString("status"))))painter.beam(tick);
        }
        ps.popPose();
    }
    // Upper left texel is reserved white for untextured geometry.
    private record Plane(PoseStack ps,VertexConsumer out,int overlay){
        void vertex(double x,double y,float u,float v,int c,float z){
            out.addVertex(ps.last(),(float)x,(float)y,z).setColor(c).setUv(u,v).setOverlay(overlay)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(0,1,0);
        }
        void dot(double x,double y,int c){vertex(x,y,.001f,.001f,c,1.6f);}
        void bar(double x,double y,double X,double Y,double thick,int c){
            double dx=X-x,dy=Y-y,k=thick*.5/max(1,hypot(dx,dy)),a=-dy*k,b=dx*k;
            dot(x+a,y+b,c);dot(X+a,Y+b,c);dot(X-a,Y-b,c);dot(x-a,y-b,c);
        }
        void sweep(double tick){
            double a=tick*PI/60;
            // Emit far tail first so it cannot cover the bright leading edge.
            for(int i=15;i>=0;i--){
                double b=a-i*.022;
                int c=i==0?0xff7efcf8:0xff114056+(15-i)*0x00020808;
                bar(248+14*cos(b),274+14*sin(b),248+181*cos(b),274+181*sin(b),i==0?3.6:1.5,c);
            }
        }
        void reactor(double tick,boolean on){
            double a=on?tick*PI/120:.4;
            for(int i=0;i<4;i++){
                double b=a+i*PI/2, x=420+34*cos(b),y=285+15*sin(b),u=420-34*sin(b),v=285+15*cos(b);
                int color=on?(sin(b)>.1?0xffa3ffe5:0xff36c9a7):0xffffb967;
                bar(x,y-22,x,y+22,2.1,color);
                for(int h:new int[]{-22,22})bar(x,y+h,u,v+h,2.2,color);
            }
        }
        void beam(double tick){
            double y=220+tick*3%100;
            bar(228,y,228,y+12,5,0xffffefb0);
            for(int k=0;k<6;k++){
                double a=k*PI/3,r=6+(tick+k*2)%14;
                bar(228+r*cos(a),334+r*sin(a)*.55,228+(r+5)*cos(a),334+(r+5)*sin(a)*.55,2,0xffffce5e);
            }
        }
    }
}
