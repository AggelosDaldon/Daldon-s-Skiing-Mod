package com.daldon.skiing.client;

import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class SnowmobileRenderer extends EntityRenderer<SnowmobileEntity> {
    private static final ResourceLocation TEXTURE=new ResourceLocation(Skiing.ID,"textures/entity/snowmobile.png");
    // Original, low-poly snow machine. Each chunky assembly has a distinct material.
    private final ModelPart body, lamps, lit, leftSki,rightSki,bars,plow,beacon,beaconLight;
    private final ModelPart[] wheels=new ModelPart[6], treads=new ModelPart[12];
    public SnowmobileRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=0.84F;
        MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
        PartDefinition b=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
        box(b,"track",2,-4.75F,18F,-1F,9.5F,5.25F,18F);
        box(b,"chassis",3,-5.7F,15.2F,-11F,11.4F,2.4F,27F);
        box(b,"rear_tunnel",0,-5.5F,12.2F,0,11,3,16.3F);
        box(b,"rear_fender",0,-5.8F,10.2F,5.2F,11.6F,1.96F,11.3F);
        box(b,"seat_base",8,-2.8F,9.1F,-.2F,5.6F,1.7F,12.4F);
        box(b,"saddle",1,-2.55F,7.3F,.3F,5.1F,1.8F,13.4F);
        
        box(b,"rear_handle",3,-4.8F,10F,15.3F,9.6F,1.0F,1.2F);
        box(b,"engine_cradle",0,-5.8F,12.8F,-12.5F,11.6F,2.4F,12.5F);
        b.addOrReplaceChild("bonnet",add(CubeListBuilder.create(),0,-5.7F,-2.8F,-5.9F,11.4F,4.6F,11.8F),PartPose.offsetAndRotation(0,9.5F,-8.1F,.40F,0,0));
        b.addOrReplaceChild("bonnet_nose",add(CubeListBuilder.create(),0,-4.45F,-1.8F,-2.8F,8.9F,3.8F,5.6F),PartPose.offsetAndRotation(0,11.4F,-14.2F,.19F,0,0));
        box(b,"nose",0,-4.6F,11.3F,-16.7F,9.2F,2.9F,2.0F);
        box(b,"lamp_bezel",8,-2.05F,9.85F,-16.85F,4.1F,4.1F,.4F);
        box(b,"bumper",3,-5.4F,14.4F,-17.2F,10.8F,1F,1.3F);
        box(b,"console",0,-3.8F,5.9F,-4.3F,7.6F,2.5F,3.8F);
        b.addOrReplaceChild("windscreen",add(CubeListBuilder.create(),4,-3.75F,-5F,-.3F,7.5F,5F,.6F),PartPose.offsetAndRotation(0,6.1F,-4.6F,-.48F,0,0));
        for(int side:new int[]{-1,1}){
         float x=side<0?-6.65F:5.25F;
         b.addOrReplaceChild("side_panel"+side,add(CubeListBuilder.create(),0,-.75F,-2.4F,-5.4F,1.5F,4.8F,10.8F),PartPose.offsetAndRotation(side*5.25F,11.3F,-6F,.22F,0,side*.13F));
         box(b,"floor"+side,3,x,14.52F,0,1.4F,1.1F,11.2F);
         box(b,"running_board"+side,5,side<0?-7.7F:5.7F,14.1F,0,2F,.4F,10.8F);
         for(int j=0;j<4;j++)box(b,"cleat"+side+"_"+j,3,side<0?-7.65F:5.75F,13.85F,1+j*2.7F,1.9F,.25F,.65F);
         box(b,"vent"+side,8,side<0?-6.1F:5.8F,11.4F,-4.5F,.3F,2.6F,3.6F);
         for(int j=0;j<3;j++)box(b,"vent_slit"+side+"_"+j,3,side<0?-6.17F:6.1F,11.6F+j*.7F,-4.2F,.08F,.25F,3F);
         box(b,"axle"+side,5,side<0?-9F:0,17.2F,-11.8F,9F,1.05F,1.6F);
         b.addOrReplaceChild("strut"+side,add(CubeListBuilder.create(),5,-.65F,-4F,-.6F,1.3F,8F,1.2F),PartPose.offsetAndRotation(side*9F,17.8F,-11.3F,0,0,-side*.21F));
         b.addOrReplaceChild("shock"+side,add(CubeListBuilder.create(),3,-.88F,-1.45F,-.85F,1.76F,3.1F,1.7F),PartPose.offsetAndRotation(side*9F,17.8F,-11.3F,0,0,-side*.21F));
         b.addOrReplaceChild("arm"+side,add(CubeListBuilder.create(),3,-.55F,-4.3F,-.5F,1.1F,8.6F,1F),PartPose.offsetAndRotation(side*7.7F,17.5F,-10.9F,0,0,side*.47F));
        }
        PartDefinition left=root.addOrReplaceChild("leftSki",ski(),PartPose.offset(-9F,22.5F,-11));
        left.addOrReplaceChild("tip",add(CubeListBuilder.create(),3,-1.58F,-0.45F,-2.0F,3.16F,1.05F,4.0F),PartPose.offsetAndRotation(0F,-0.1F,-8.6F,-0.40143F,0.0F,0.0F));
        PartDefinition right=root.addOrReplaceChild("rightSki",ski(),PartPose.offset(9F,22.5F,-11));
        right.addOrReplaceChild("tip",add(CubeListBuilder.create(),3,-1.58F,-0.45F,-2.0F,3.16F,1.05F,4.0F),PartPose.offsetAndRotation(0F,-0.1F,-8.6F,-0.40143F,0.0F,0.0F));
        CubeListBuilder handle=CubeListBuilder.create();
        add(handle,5,-0.65F,-3.0F,-0.65F,1.3F,4F,1.3F);
        add(handle,5,-5.3F,-3.0F,-0.5F,10.6F,1.0F,1.0F);
        add(handle,1,-6F,-3.25F,-0.8F,2.8F,1.5F,1.6F);
        add(handle,1,3.2F,-3.25F,-0.8F,2.8F,1.5F,1.6F);
        root.addOrReplaceChild("bars",handle,PartPose.offset(0,6.0F,-1.0F));
        CubeListBuilder w0=CubeListBuilder.create();
        add(w0,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w0,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w0,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel0",w0,PartPose.offset(-4.7F,20.55F,0.1F));
        CubeListBuilder w1=CubeListBuilder.create();
        add(w1,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w1,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w1,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel1",w1,PartPose.offset(4.7F,20.55F,0.1F));
        CubeListBuilder w2=CubeListBuilder.create();
        add(w2,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w2,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w2,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel2",w2,PartPose.offset(-4.7F,20.55F,7.7F));
        CubeListBuilder w3=CubeListBuilder.create();
        add(w3,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w3,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w3,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel3",w3,PartPose.offset(4.7F,20.55F,7.7F));
        CubeListBuilder w4=CubeListBuilder.create();
        add(w4,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w4,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w4,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel4",w4,PartPose.offset(-4.7F,20.55F,15.3F));
        CubeListBuilder w5=CubeListBuilder.create();
        add(w5,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w5,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w5,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel5",w5,PartPose.offset(4.7F,20.55F,15.3F));
        for(int i=0;i<treads.length;i++){
            CubeListBuilder tread=CubeListBuilder.create();
            add(tread,3,-4.98F,-0.43F,-0.65F,9.96F,0.86F,1.3F);
            root.addOrReplaceChild("tread"+i,tread,PartPose.ZERO);
        }
        CubeListBuilder lamp=CubeListBuilder.create();
        add(lamp,6,-1.7F,10.2F,-17.12F,3.4F,3.4F,.35F);
        add(lamp,7,-2.55F,11.4F,17.03F,5.1F,0.85F,0.25F);
        root.addOrReplaceChild("lamps",lamp,PartPose.ZERO);
        root.addOrReplaceChild("lit",lamp,PartPose.ZERO);
        root.addOrReplaceChild("plow",add(CubeListBuilder.create(),5,-12F,-2F,-1F,24F,5F,2F),PartPose.offset(0,19F,-20F));
        root.addOrReplaceChild("beacon",add(CubeListBuilder.create(),8,-1.7F,-1F,-1.7F,3.4F,1F,3.4F),PartPose.offset(0,2.4F,13F));
        root.addOrReplaceChild("beaconLight",add(CubeListBuilder.create(),6,-1.4F,-3F,-1.4F,2.8F,2F,2.8F),PartPose.offset(0,2.4F,13F));
        ModelPart r=LayerDefinition.create(mesh,512,512).bakeRoot();
        plow=r.getChild("plow");beacon=r.getChild("beacon");beaconLight=r.getChild("beaconLight");body=r.getChild("body");lamps=r.getChild("lamps");lit=r.getChild("lit");
        leftSki=r.getChild("leftSki");rightSki=r.getChild("rightSki");bars=r.getChild("bars");
        for(int i=0;i<wheels.length;i++)wheels[i]=r.getChild("wheel"+i);
        for(int i=0;i<treads.length;i++)treads[i]=r.getChild("tread"+i);
    }
    private static final java.util.Map<String,int[]> UV=new java.util.HashMap<>();
    static {
        UV.put("0:150:480:1080",new int[]{1,225});
        UV.put("0:760:250:380",new int[]{31,225});
        UV.put("0:890:380:560",new int[]{59,225});
        UV.put("0:920:290:200",new int[]{93,225});
        UV.put("0:1100:300:1630",new int[]{121,225});
        UV.put("0:1140:460:1180",new int[]{181,225});
        UV.put("0:1160:196:1130",new int[]{233,225});
        UV.put("0:1160:240:1250",new int[]{285,225});
        UV.put("1:160:400:400",new int[]{339,225});
        UV.put("1:280:150:160",new int[]{355,225});
        UV.put("1:510:180:1340",new int[]{369,225});
        UV.put("2:950:525:1800",new int[]{413,225});
        UV.put("3:8:25:300",new int[]{473,225});
        UV.put("3:110:860:100",new int[]{485,225});
        UV.put("3:140:110:1120",new int[]{1,253});
        UV.put("3:176:310:170",new int[]{33,253});
        UV.put("3:190:25:65",new int[]{45,253});
        UV.put("3:210:90:90",new int[]{55,253});
        UV.put("3:316:105:400",new int[]{67,253});
        UV.put("3:340:115:1640",new int[]{87,253});
        UV.put("3:960:100:120",new int[]{133,253});
        UV.put("3:996:86:130",new int[]{161,253});
        UV.put("3:1080:100:130",new int[]{189,253});
        UV.put("3:1140:240:2700",new int[]{219,253});
        UV.put("4:750:500:60",new int[]{301,253});
        UV.put("5:90:40:1480",new int[]{323,253});
        UV.put("5:130:400:130",new int[]{359,253});
        UV.put("5:130:800:120",new int[]{371,253});
        UV.put("5:190:264:264",new int[]{383,253});
        UV.put("5:200:40:1080",new int[]{397,253});
        UV.put("5:900:105:160",new int[]{427,253});
        UV.put("5:1060:100:100",new int[]{453,253});
        UV.put("5:2400:500:200",new int[]{1,287});
        UV.put("6:280:200:280",new int[]{57,287});
        UV.put("6:340:340:35",new int[]{73,287});
        UV.put("7:510:85:25",new int[]{87,287});
        UV.put("8:30:260:360",new int[]{105,287});
        UV.put("8:220:75:920",new int[]{119,287});
        UV.put("8:340:100:340",new int[]{149,287});
        UV.put("8:410:410:40",new int[]{169,287});
        UV.put("8:560:170:1240",new int[]{185,287});
    }
    private static CubeListBuilder add(CubeListBuilder c,int mat,float x,float y,float z,float w,float h,float d){
        int[] uv=UV.get(mat+":"+Math.round(w*100)+":"+Math.round(h*100)+":"+Math.round(d*100));return c.texOffs(uv==null?(mat%4)*128:uv[0],uv==null?(mat/4)*64:uv[1]).addBox(x,y,z,w,h,d);
    }
    private static void box(PartDefinition p,String name,int mat,float x,float y,float z,float w,float h,float d){
        p.addOrReplaceChild(name,add(CubeListBuilder.create(),mat,x,y,z,w,h,d),PartPose.ZERO);
    }
    private static CubeListBuilder ski(){
        CubeListBuilder c=CubeListBuilder.create();
        add(c,3,-1.7F,0.05F,-7.2F,3.4F,1.15F,16.4F);
        add(c,5,-0.45F,1.0F,-6.6F,0.9F,0.4F,14.8F);
        add(c,8,-1.1F,-0.65F,-4.3F,2.2F,0.75F,9.2F);
        return c;
    }
    private static final ResourceLocation[] COLORS=new ResourceLocation[16];
    static {
        for(var dye:net.minecraft.world.item.DyeColor.values())
            COLORS[dye.getId()]=new ResourceLocation(Skiing.ID,"textures/entity/snowmobile_"+dye.getName()+".png");
    }
    @Override public ResourceLocation getTextureLocation(SnowmobileEntity e){return e.color()<0?TEXTURE:COLORS[e.color()];}
    @Override public void render(SnowmobileEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        pose.translate(0,e.terrainHeight(partial),0);
        pose.mulPose(Axis.YP.rotationDegrees(180F-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(e.terrainPitch(partial)));
        pose.mulPose(Axis.ZP.rotationDegrees(e.terrainRoll(partial)));
        pose.scale(-SnowmobileEntity.MODEL_SCALE,-SnowmobileEntity.MODEL_SCALE,SnowmobileEntity.MODEL_SCALE);pose.translate(0,-1.5,0);
        float steering=e.steer()*0.32F;
        leftSki.yRot=steering;rightSki.yRot=steering;bars.yRot=steering*0.8F;
        var vb=buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(e)));
        body.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        if(e.attachment(1)){plow.y=e.attachment(2)?20F:17F;plow.render(pose,vb,light,OverlayTexture.NO_OVERLAY);}
        if(e.attachment(4)){beacon.render(pose,vb,light,OverlayTexture.NO_OVERLAY);beaconLight.yRot=(e.tickCount+partial)*.30F;beaconLight.render(pose,vb,e.attachment(8)&&e.tickCount%8<5?LightTexture.FULL_BRIGHT:light,OverlayTexture.NO_OVERLAY,1f,.58f,.20f,1f); }
        leftSki.render(pose,vb,light,OverlayTexture.NO_OVERLAY);rightSki.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        bars.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        float distance=e.trackDistance(partial);
        for(ModelPart wheel:wheels){wheel.xRot=distance*16F/SnowmobileEntity.MODEL_SCALE/2F;wheel.render(pose,vb,light,OverlayTexture.NO_OVERLAY);}
        // Belt loop: two 19-unit straight sections and two 5.2-unit risers.
        float loop=48.4F;
        for(int i=0;i<treads.length;i++){
            ModelPart t=treads[i];
            float p=(i*loop/treads.length+distance*16F/SnowmobileEntity.MODEL_SCALE)%loop;
            if(p<0)p+=loop;
            if(p<19){t.y=23.45F;t.z=-1+p;t.xRot=0;}
            else if(p<24.2F){t.y=23.45F-(p-19);t.z=18.4F;t.xRot=1.5708F;}
            else if(p<43.2F){t.y=18.25F;t.z=18-(p-24.2F);t.xRot=0;}
            else{t.y=18.25F+(p-43.2F);t.z=-1.4F;t.xRot=1.5708F;}
            t.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        }
        if(e.headlightActive())lit.render(pose,vb,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        else lamps.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e,yaw,partial,pose,buffers,light);
    }
}


