package net.newworld.player;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.*;
import net.newworld.core.*;

/** One renderer per controller type. One atlas, no tickers, generated entities or synthetic items. */
@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class MatrixRenderer implements BlockEntityRenderer<RoomControllerBlockEntity> {
    private static final ModelProperty<Boolean> BUILT=new ModelProperty<>();
    private static final ResourceLocation ATLAS=ResourceLocation.parse("newworldcore:textures/entity/matrix_metals.png");

    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
        e.registerBlockEntityRenderer(NewWorldCore.ROOM_CONTROLLER_BE.get(),context->new MatrixRenderer());
        e.registerBlockEntityRenderer(ShipMachine.type,context->new BlockEntityRenderer<ShipMachine.Hub>(){
            @Override public AABB getRenderBoundingBox(ShipMachine.Hub h){return new AABB(h.getBlockPos()).inflate(1.2);}
            @Override public int getViewDistance(){return 64;}
            @Override public void render(ShipMachine.Hub h,float dt,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
                var pos=h.getBlockPos();
                double dist=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(
                    pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5);
                float tick=dist<24*24?((h.getLevel().getGameTime()%36000)+dt)*(float)(2*Math.PI/240):0;
                pose.pushPose();
                pose.translate(.5,-1,.5);
                pose.mulPose(Axis.YP.rotationDegrees(switch(h.face()){case EAST->-90;case WEST->90;case SOUTH->180;default->0;}));
                var mesh=new Mesh(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS)),light,overlay,dist<18*18);
                mesh.module(h.device(),tick);
                if(dist<24*24){
                    pose.translate(0,0,1);
                    text(pose,buffers,h.device().title,0,.59,1.89,.16,0xffdcf4fa);
                }
                pose.popPose();
            }
        });
        e.registerBlockEntityRenderer(MatrixStation.displayType,context->new BlockEntityRenderer<MatrixStation.Display>(){
            @Override public AABB getRenderBoundingBox(MatrixStation.Display be){
                return new AABB(be.getBlockPos()).inflate(be.bank().width/2,2,be.bank().width/2).inflate(.35);
            }
            @Override public int getViewDistance(){return 64;}
            @Override public void render(MatrixStation.Display be,float dt,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
                draw(be.bank(),be.face(),be.getLevel(),be.getBlockPos(),dt,pose,buffers,light,overlay);
            }
        });
    }
    // The existing controller retains its block, item and legacy room model. In a bank the service strip replaces it.
    @SubscribeEvent public static void bake(ModelEvent.ModifyBakingResult e){
        e.getModels().replaceAll((key,old)->key.id().getNamespace().equals("newworldcore")
            &&key.id().getPath().endsWith("_room_controller")&&!key.variant().equals("inventory")
            ?new BakedModelWrapper<BakedModel>(old){
                @Override public ModelData getModelData(BlockAndTintGetter level,BlockPos p,BlockState state,ModelData data){
                    var original=super.getModelData(level,p,state,data);
                    if(level.getBlockState(p.below()).getBlock() instanceof MatrixBank.Part)
                        return original.derive().with(BUILT,true).build();
                    return original;
                }
                @Override public List<BakedQuad> getQuads(BlockState s,Direction dir,RandomSource rand,ModelData data,RenderType type){
                    return data.has(BUILT)?List.of():super.getQuads(s,dir,rand,data,type);
                }
            }:old);
    }
    @Override public AABB getRenderBoundingBox(RoomControllerBlockEntity be){
        var m=MatrixBank.containing(be.getBlockPos());
        return m==null?new AABB(be.getBlockPos()):AABB.encapsulatingFullBlocks(m.min,m.max).inflate(.1);
    }
    @Override public int getViewDistance(){return 64;}
    @Override public void render(RoomControllerBlockEntity be,float dt,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        var m=MatrixBank.of(be);
        if(m==null)return;
        draw(m,m.face,be.getLevel(),be.getBlockPos(),dt,pose,buffers,light,overlay);
    }
    private static void draw(MatrixBank m,Direction front,Level w,BlockPos pos,float dt,PoseStack pose,
                              MultiBufferSource buffers,int light,int overlay){
        boolean station=w.getBlockState(pos).getBlock() instanceof MatrixStation;
        double dist=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(
            pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5);
        float t=dist<24*24?((w.getGameTime()%36000)+dt)*(float)(2*Math.PI/360):0;
        pose.pushPose();
        pose.translate(.5,-2,.5);
        pose.mulPose(Axis.YP.rotationDegrees(switch(front){case EAST->-90;case WEST->90;case SOUTH->180;default->0;}));
        if(!station)pose.translate((m.width-5)*.5,0,2);
        var mesh=new Mesh(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS)),light,overlay,dist<18*18);
        mesh.frame(m,w);
        switch(m){
            case FE -> mesh.power(m,w,t);
            case WARP -> mesh.warp(m,w,t);
            case ENGINE -> mesh.drive(m,w,t);
        }
        rack(mesh,m,w,pose,buffers,dist<14*14);
        pose.popPose();
    }

    private static void rack(Mesh mesh,MatrixBank m,Level w,PoseStack pose,MultiBufferSource buffers,boolean labels){
        int tint=m==MatrixBank.ENGINE?Mesh.AMBER:m==MatrixBank.FE?Mesh.CYAN:Mesh.PURPLE;
        double edge=m.width/2.0;
        mesh.box(Mesh.STEEL,0,.56,-2.46,m.width-.12,.86,.12);
        mesh.box(Mesh.BLACK,0,.56,-2.52,2.33,.59,.06);
        mesh.box(tint,0,.35,-2.555,2.08,.025,.008);
        for(int s:new int[]{-1,1}){
            mesh.box(Mesh.VENT,s*(edge+1.2)/2,.56,-2.54,edge-1.39,.52,.07);
            mesh.box(Mesh.WHITE,s*(edge-.18),.57,-2.54,.18,.72,.11);
            mesh.box(tint,s*(edge-.18),.55,-2.61,.064,.28,.032);
        }
        if(labels)text(pose,buffers,m.title,0,.61,1.95,.195,0xffd5edf2);
    }
    private static void text(PoseStack pose,MultiBufferSource buffers,String text,double x,double y,double width,double height,int color){
        var font=Minecraft.getInstance().font;
        float scale=(float)Math.min(height/8,width/Math.max(1,font.width(text)));
        pose.pushPose();
        pose.translate(x,y,-2.56);
        pose.scale(-scale,-scale,scale);
        font.drawInBatch(text,-font.width(text)*.5f,-4,color,false,pose.last().pose(),buffers,
                net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    private static final class Mesh {
        static final int BLACK=0,DARK=1,STEEL=2,EDGE=3,WHITE=4,LOCK=5,RED=6,COPPER=7,
            VENT=8,JOINT=9,CAUTION=10,KEYS=11,CYAN=12,PURPLE=13,AMBER=14,ALARM=15;
        final PoseStack p;
        final VertexConsumer out;
        final int lit,overlay;
        final boolean near;
        Mesh(PoseStack p,VertexConsumer out,int light,int overlay,boolean near){
            this.p=p;this.out=out;this.lit=light;this.overlay=overlay;this.near=near;
        }
        void vertex(int mat,float u,float v,float x,float y,float z,float nx,float ny,float nz){
            out.addVertex(p.last(),x,y,z).setColor(-1)
                .setUv(((mat%4)*64+1+62*u)/256,((mat/4)*64+1+62*v)/256)
                .setOverlay(overlay).setLight(mat>=12?LightTexture.FULL_BRIGHT:lit).setNormal(p.last(),nx,ny,nz);
        }
        // Centre and full extents in local machine space. Negative Z is the control face.
        void box(int mat,double x,double y,double z,double dx,double dy,double dz){
            float l=(float)(x-dx/2),r=(float)(x+dx/2),a=(float)(y-dy/2),b=(float)(y+dy/2),f=(float)(z-dz/2),h=(float)(z+dz/2);
            vertex(mat,0,0,l,b,f,0,0,-1);vertex(mat,1,0,r,b,f,0,0,-1);vertex(mat,1,1,r,a,f,0,0,-1);vertex(mat,0,1,l,a,f,0,0,-1);
            vertex(mat,0,0,r,b,h,0,0,1);vertex(mat,1,0,l,b,h,0,0,1);vertex(mat,1,1,l,a,h,0,0,1);vertex(mat,0,1,r,a,h,0,0,1);
            vertex(mat,0,0,l,b,h,-1,0,0);vertex(mat,1,0,l,b,f,-1,0,0);vertex(mat,1,1,l,a,f,-1,0,0);vertex(mat,0,1,l,a,h,-1,0,0);
            vertex(mat,0,0,r,b,f,1,0,0);vertex(mat,1,0,r,b,h,1,0,0);vertex(mat,1,1,r,a,h,1,0,0);vertex(mat,0,1,r,a,f,1,0,0);
            vertex(mat,0,0,l,b,h,0,1,0);vertex(mat,1,0,r,b,h,0,1,0);vertex(mat,1,1,r,b,f,0,1,0);vertex(mat,0,1,l,b,f,0,1,0);
            vertex(mat,0,0,l,a,f,0,-1,0);vertex(mat,1,0,r,a,f,0,-1,0);vertex(mat,1,1,r,a,h,0,-1,0);vertex(mat,0,1,l,a,h,0,-1,0);
        }
        void start(double x,double y,double z){p.pushPose();p.translate(x,y,z);}
        void end(){p.popPose();}
        void ring(int material,double radius,double thickness,double depth,int parts,float angle){
            int n=near?parts:Math.min(parts,12);
            double width=2*(radius+thickness*.4)*Math.tan(Math.PI/n);
            p.pushPose();p.mulPose(Axis.ZP.rotation(angle));
            for(int i=0;i<n;i++){
                p.mulPose(Axis.ZP.rotationDegrees(360f/n));
                box(material,0,radius,0,width,thickness,depth);
            }
            end();
        }
        void module(ShipMachine.Device device,float t){
            int lamp=switch(device){case RADAR,SHIELD->CYAN;case GRAVITY->PURPLE;case ARC->AMBER;case MINING->ALARM;};
            box(STEEL,0,.57,0,2.93,.84,2.96);
            box(BLACK,0,.61,-1.497,2.59,.54,.053);
            box(lamp,0,.405,-1.53,1.81,.033,.02);
            box(DARK,0,.97,0,2.92,.21,2.88);
            box(EDGE,0,1.085,0,2.73,.061,2.75);
            for(int s=-1;s<=1;s+=2){
                box(WHITE,1.29*s,.55,-1.45,.29,.77,.2);
                box(LOCK,1.29*s,.68,-1.56,.15,.13,.05);
                box(VENT,1.485*s,.53,0,.048,.49,2.26);
                box(WHITE,1.19*s,1.21,.84,.42,.31,.82);
                box(BLACK,1.23*s,1.23,-.75,.38,.39,1.09);
                box(lamp,1.235*s,1.37,-.76,.21,.05,.77);
            }
            switch(device){
                case ARC -> {
                    box(DARK,0,1.85,.56,2.67,1.57,1.32);
                    for(int s=-1;s<=1;s+=2){
                        box(WHITE,s*1.14,1.94,.08,.43,1.53,1.77);
                        box(VENT,s*1.15,1.93,-.831,.32,1.04,.09);
                        box(COPPER,s*1.37,1.83,.07,.09,.9,1.22);
                    }
                    start(0,1.95,-.7);
                    ring(STEEL,.86,.17,.85,24,0);ring(COPPER,.73,.1,.92,24,0);
                    ring(AMBER,.63,.074,.78,24,0);ring(DARK,.495,.18,.55,24,0);
                    ring(CYAN,.28,.19,.58,20,t);
                    box(WHITE,0,0,0,.32,.32,.59);
                    for(int i=0;i<12;i++){
                        p.mulPose(Axis.ZP.rotationDegrees(30));
                        box(EDGE,0,.758,-.5,.118,.254,.095);
                        if(near)box(LOCK,0,.8,-.556,.07,.064,.038);
                    }
                    end();
                }
                case GRAVITY -> {
                    box(STEEL,0,1.19,0,1.63,.27,1.64);
                    for(int i=0;i<3;i++){
                        start(0,2.04,0);
                        p.mulPose(Axis.YP.rotation(t*(i+1)*.33f));
                        p.mulPose(Axis.XP.rotationDegrees(24+53*i));
                        ring(i==2?WHITE:STEEL,.59+i*.174,.086,.11,24,t);
                        ring(PURPLE,.56+i*.174,.028,.122,24,t);
                        box(COPPER,0,.6+i*.174,0,.18,.12,.17);
                        end();
                    }
                    start(0,2.04,0);p.mulPose(Axis.YP.rotation(-t));p.mulPose(Axis.XP.rotationDegrees(45));
                    box(PURPLE,0,0,0,.35,.35,.35);end();
                }
                case SHIELD -> {
                    for(int i=0;i<6;i++){
                        start(0,1.14,0);
                        p.mulPose(Axis.YP.rotationDegrees(i*60+30));
                        box(STEEL,0,.62,1.07,.275,1.3,.31);
                        box(WHITE,0,1.09,1.08,.4,.41,.38);
                        box(CYAN,0,1.31,1.08,.27,.058,.28);
                        box(CYAN,0,.64,1.24,.078,.64,.03);
                        end();
                    }
                    start(0,1.74,0);p.mulPose(Axis.XP.rotationDegrees(90));
                    ring(STEEL,.48,.4,1.14,18,0);ring(CYAN,.31,.27,1.31,18,0);
                    for(int i=0;i<4;i++){start(0,0,(i-1.5)*.31);ring(CYAN,.73,.05,.045,20,t);end();}
                    end();
                    for(int i=0;i<3;i++){
                        start(0,1.87,0);p.mulPose(Axis.YP.rotationDegrees(i*60));
                        ring(EDGE,1.021,.043,.048,28,0);end();
                    }
                }
                case RADAR -> {
                    box(EDGE,0,1.46,0,.48,.81,.5);
                    box(STEEL,0,1.93,.67,1.32,1.05,.39);
                    start(0,1.99,-.31);p.mulPose(Axis.XP.rotationDegrees(18));
                    for(int i=0;i<5;i++){
                        start(0,0,.12-i*i*.019);
                        ring(i==4?EDGE:WHITE,.113+i*.208,.21,.115,24,0);end();
                    }
                    ring(CYAN,.59,.03,.321,24,t);
                    box(DARK,0,0,-.36,.11,.11,.92);
                    box(CYAN,0,0,-.83,.18,.18,.22);
                    p.mulPose(Axis.ZP.rotation(-t));
                    box(CYAN,0,.452,-.273,.041,.92,.04);end();
                }
                case MINING -> {
                    box(STEEL,0,2.66,.1,2.47,.32,1.78);
                    box(CAUTION,0,2.66,-.835,2.01,.17,.07);
                    for(int s=-1;s<=1;s+=2){
                        box(EDGE,s*.96,1.96,.05,.18,1.62,.24);
                        box(COPPER,s*.96,1.52,.06,.37,.75,.43);
                        box(WHITE,s*.96,2.32,.08,.36,.38,.72);
                        box(AMBER,s*.96,2.33,-.3,.16,.06,.05);
                    }
                    start(0,1.9,-.28);p.mulPose(Axis.XP.rotationDegrees(90));
                    for(int i=0;i<6;i++){
                        start(0,0,-.53+i*.21);ring(i%2==0?STEEL:EDGE,.5-i*.08,.196,.203,10,t+i*.4f);
                        box(i<3?ALARM:AMBER,0,.5-i*.08,.109,.124,.1,.022);end();
                    }
                    end();
                }
            }
        }
        void frame(MatrixBank m,Level w){
            double edge=m.width*.5;
            int tint=m==MatrixBank.FE?CYAN:m==MatrixBank.WARP?PURPLE:AMBER;
            box(DARK,0,1.04,0,m.width-.34,.09,4.44);
            for(int sign=-1;sign<=1;sign+=2){
                box(STEEL,0,.92,sign*2.39,m.width-.08,.21,.16);
                box(BLACK,0,.5,sign*2.45,m.width-.13,.64,.08);
                box(DARK,0,.14,sign*2.45,m.width-.09,.17,.13);
                box(EDGE,sign*(edge-.1),.91,0,.21,.21,4.74);
                box(VENT,sign*(edge-.04),.53,0,.12,.48,3.37);
                { // Rear bumpers. The front panel occupies the other face.
                    double x=sign*(edge-.49);
                    box(DARK,x,.51,2.34,.92,.93,.41);
                    box(WHITE,x,.63,2.38,.78,.61,.36);
                    box(STEEL,x,.19,2.42,.91,.29,.37);
                    box(BLACK,x,.51,2.56,.54,.19,.07);
                    box(tint,x,.51,2.6,.39,.055,.023);
                    box(LOCK,x,.96,2.43,.19,.14,.23);
                    if(near)box(JOINT,x,.79,2.57,.28,.17,.03);
                }

            }
            if(near){
                // Recessed side service rails, paired fasteners and secondary status light.
                for(int side=-1;side<=1;side+=2){
                    box(EDGE,side*(edge-.045),.76,0,.135,.07,3.49);
                    box(BLACK,side*(edge-.03),.305,0,.15,.17,3.5);
                    box(tint,side*edge,.306,0,.12,.033,2.45);
                    for(int end=-1;end<=1;end+=2){
                        box(STEEL,side*(edge-.37),1.07,end*1.64,.54,.105,.44);
                        box(JOINT,side*(edge-.37),1.134,end*1.64,.22,.025,.22);
                    }
                }
            }
            for(int i=0;i<m.bays.length;i++){
                double x=(i-(m.bays.length-1)*.5)*.66;
                box(VENT,x,.56,2.52,.58,.53,.13);
                if(m.count(w,i)>0)box(tint,x,.93,2.535,.33,.046,.03);
            }
        }
        void power(MatrixBank m,Level w,float tick){
            box(DARK,0,2.91,.64,4.35,3.68,2.66);
            box(VENT,0,2.98,1.97,3.75,2.89,.13);
            box(BLACK,0,2.92,-.76,3.95,3.11,.24);
            for(int s=-1;s<=1;s+=2){
                box(STEEL,2.13*s,2.82,0,.55,3.62,3.84);
                box(WHITE,2.2*s,2.84,-1.68,.5,3.22,.71);
                box(WHITE,2.3*s,3.09,.41,.29,2.99,3.16);
                box(VENT,2.45*s,3.04,.4,.06,1.84,2.33);
                box(JOINT,2.19*s,1.37,-1.67,.61,.73,.91);
                box(LOCK,2.19*s,1.37,-2.15,.25,.35,.11);
                box(WHITE,2.08*s,4.57,-.04,.64,.55,4);
                box(STEEL,2.15*s,4.29,-1.94,.61,.49,.41);
                if(m.count(w,2)>0)box(CYAN,2.48*s,2.02,.4,.035,.066,2);
            }
            box(WHITE,0,4.65,0,3.72,.51,3.86);
            box(VENT,0,4.94,0,3.49,.1,2.83);
            box(DARK,0,4.38,-1.79,3.93,.21,.59);
            box(EDGE,0,1.23,-1.61,3.91,.41,1.15);
            for(int j=0;j<7;j++){
                double x=(3-j)*.47;
                box(STEEL,x,2.86,-1.32,.072,2.8,.88);
                box(EDGE,x,2.86,-1.77,.043,2.62,.036);
            }
            for(int i=0;i<8;i++){
                double x=(3.5-i)*.47;
                int mk=m.tier(w,0,i);
                box(VENT,x,2.88,-.98,.405,2.67,.33);
                box(BLACK,x,2.86,-1.14,.37,2.31,.12);
                box(DARK,x,4.27,-1.67,.425,.31,.83);
                box(mk>0?CYAN:LOCK,x,4.28,-2.1,.23,.073,.06);
                box(m.tier(w,1,i)>0?AMBER:BLACK,x,1.24,-2.21,.31,.09,.06);
                if(mk==0){
                    if(near){
                        box(STEEL,x,2.84,-1.23,.085,2,.07);
                        box(JOINT,x,2.84,-1.31,.31,.36,.1);
                    }
                    continue;
                }
                start(x,2.86,-1.69);
                p.mulPose(Axis.XP.rotationDegrees(90));
                ring(CYAN,.099,.174,2.24,10,0);
                for(int s=-1;s<=1;s+=2){
                    start(0,0,s*1.13);ring(STEEL,.117,.189,.3,10,0);end();
                    start(0,0,s*.94);ring(EDGE,.172,.035,.06,10,0);end();
                }
                end();
                if(near){
                    box(EDGE,x-.123,2.87,-1.891,.024,1.85,.015);
                    for(int k=1;k<mk;k++)box(WHITE,x+.08,2.09+k*.18,-1.93,.11,.047,.02);
                    box(CYAN,x,2.9+.81*Math.sin(2*tick),-1.93,.26,.071,.02);
                }
            }
        }
        void warp(MatrixBank m,Level w,float t){
            int cells=m.count(w,0),coils=m.count(w,2),boost=m.count(w,3);
            for(int s=-1;s<=1;s+=2){
                double x=2.09*s;
                box(STEEL,x,2.45,0,.61,2.83,3.12);
                box(DARK,x,1.34,0,.77,.56,3.97);
                box(WHITE,x,2.04,0,.69,1.12,3.43);
                box(WHITE,x,3.67,0,.68,1.4,3.34);
                box(EDGE,x,4.44,0,.46,.23,2.89);
                box(STEEL,x,2.8,0,.47,.44,3.23);
                box(WHITE,x,1.85,-1.77,.57,.71,.16);
                box(JOINT,x,2.78,-1.61,.67,.53,.61);
                box(PURPLE,x,2.78,-1.93,.118,.29,.039);
                box(LOCK,x,3.93,-1.71,.15,.45,.09);
                box(VENT,s*2.45,3.56,0,.05,.8,2.53);
                box(BLACK,x,1.67,-1.87,.51,.26,.06);
                box(PURPLE,x,1.67,-1.91,.4,.07,.04);
                start(0,2.94,s*1.21);
                ring(DARK,1.65,.39,.44,24,0);
                ring(EDGE,1.645,.20,.5,24,0);
                ring(coils>0?PURPLE:STEEL,1.445,.08,.32,24,-t);
                end();
            }
            start(0,2.94,0);
            ring(BLACK,1.77,.27,2.1,24,0);
            ring(STEEL,1.54,.19,2.1,24,0);
            ring(PURPLE,1.335,.12,.24,24,t);
            for(int j=0;j<16;j++){
                p.mulPose(Axis.ZP.rotationDegrees(22.5f));
                box(j%4==3?LOCK:STEEL,0,1.632,-1.51,.38,.27,.19);
                box(j<cells*2?PURPLE:BLACK,0,1.62,-1.62,.22,.085,.06);
            }
            p.mulPose(Axis.ZP.rotation(t*2));
            for(int i=0;i<4;i++){
                p.mulPose(Axis.ZP.rotationDegrees(90));
                box(EDGE,0,1.255,0,.39,.29,.29);
                box(PURPLE,0,1.215,-.18,.21,.09,.12);
            }
            if(cells>0){
                double r=.38+.05*cells+.03*Math.sin(t*4);
                ring(PURPLE,r*.49,r,.52,16,-t);
                ring(PURPLE,r+.08,.055,.65,16,t);
                ring(boost>0?CYAN:EDGE,.92,.042,.13,16,t);
                box(PURPLE,0,0,0,.23,.23,.59);
                if(near){
                    for(int k=0;k<3;k++){
                        start(0,0,-.34-k*.015);
                        ring(k==0?PURPLE:EDGE,r*(.34+.23*k),.018,.018,18,-t*(k+1));
                        end();
                    }
                }
            }
            end();
            box(DARK,0,1.14,-1.45,2.78,.28,.72);
            for(int j=0;j<8;j++){
                box(STEEL,(3.5-j)*.32,1.17,-1.82,.31,.22,.07);
                box(m.tier(w,1,j)>0?PURPLE:BLACK,(3.5-j)*.32,1.17,-1.87,.21,.09,.04);
            }
        }
        void drive(MatrixBank m,Level w,float t){
            int stabilizers=m.count(w,2);
            for(int s=-1;s<=1;s+=2){
                start(2.75*s,2.83,0);
                p.mulPose(Axis.YP.rotationDegrees(90));
                ring(BLACK,.71,1.37,.88,16,0);
                ring(WHITE,1.49,.41,.83,16,0);
                ring(STEEL,1.21,.17,.97,16,0);
                ring(EDGE,.83,.26,1.16,16,0);
                ring(m.count(w,s<0?3:4)>0?AMBER:DARK,.59,.132,1.29,16,t);
                ring(STEEL,.235,.48,1.46,12,0);
                end();
                box(DARK,2.75*s,1.27,0,1.08,.51,3.65);
                for(int side=-1;side<=1;side+=2){
                    start(2.75*s,1.86,side*1.42);
                    p.mulPose(Axis.XP.rotationDegrees(-side*22));
                    box(STEEL,0,0,0,.51,1.69,.49);
                    box(JOINT,0,.62,0,.57,.44,.55);
                    box(LOCK,0,.66,side*.31,.19,.21,.084);
                    if(stabilizers>0)box(AMBER,0,-.09,side*.255,.122,.68,.057);
                    end();
                }
                box(EDGE,0,1.35,1.54*s,4.68,.18,.19);
            }
            start(0,2.83,0);
            p.mulPose(Axis.YP.rotationDegrees(90));
            ring(EDGE,.23,.44,5.31,12,0);
            for(int j=0;j<6;j++){
                start(0,0,(2.5-j)*.874);
                ring(DARK,1.19,.26,.169,18,0);
                ring(EDGE,1.35,.107,.128,18,0);
                if(j<5&&m.tier(w,1,j)>0)ring(AMBER,1.13,.08,.21,18,0);
                end();
            }
            for(int j=0;j<5;j++){
                double dz=(2-j)*.874;
                if(m.tier(w,0,j)>0){
                    start(0,0,dz);
                    ring(COPPER,.735,.55,.689,16,t*2);
                    if(near)for(int k=-2;k<=2;k++){
                        start(0,0,k*.131);
                        ring(k==0?AMBER:LOCK,1.016,.073,.057,16,t*2);
                        end();
                    }
                    end();
                }
                if(m.tier(w,2,j)>0){
                    start(1.52,0,dz);
                    box(STEEL,0,-.36,0,.21,1.94,.39);
                    box(AMBER,0,.21+.26*Math.sin(t*3+j),0,.27,.21,.39);
                    end();
                }
            }
            end();
            for(int s=-1;s<=1;s+=2){
                box(STEEL,1.79*s,1.9,1.68,.21,1.74,.21);
                box(VENT,1.79*s,2.78,1.68,.39,.81,.29);
                box(m.count(w,s<0?3:4)>0?AMBER:BLACK,1.79*s,2.85,1.86,.15,.51,.08);
            }
        }
    }
}
