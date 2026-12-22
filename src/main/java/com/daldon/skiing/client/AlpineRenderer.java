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
import net.minecraft.world.item.DyeColor;
public final class AlpineRenderer extends EntityRenderer<AlpineEntity> {
 static final ResourceLocation TEX=new ResourceLocation(Skiing.ID,"textures/entity/alpine.png");
 final ModelPart board,skis,boardHardware,skiHardware,poles;
 public AlpineRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.35f;
  MeshDefinition mesh=new MeshDefinition();var root=mesh.getRoot();
  var b=CubeListBuilder.create();b.texOffs(0,0).addBox(-3.7f,-1,-10,7.4f,1,20);b.texOffs(0,0).addBox(-4.2f,-1,-12.5f,8.4f,1,2.5f);b.texOffs(0,0).addBox(-4.2f,-1,10,8.4f,1,2.5f);b.texOffs(0,0).addBox(-3.2f,-1.5F,-14,6.4f,1,1.5f);b.texOffs(0,0).addBox(-3.2f,-1.5F,12.5f,6.4f,1,1.5f);
  root.addOrReplaceChild("board",b,PartPose.ZERO);
  var h=CubeListBuilder.create();for(int z:new int[]{-5,5}){h.texOffs(0,0).addBox(-3,-2,z-2,6,1,4);h.texOffs(0,0).addBox(-3,-4,z-1,1,2,2);h.texOffs(0,0).addBox(2,-4,z-1,1,2,2);}root.addOrReplaceChild("boardHardware",h,PartPose.ZERO);
  var s=CubeListBuilder.create();var f=CubeListBuilder.create();for(int x:new int[]{-3,3}){s.texOffs(0,0).addBox(x-1.6f,-1,-13,3.2f,1,26);s.texOffs(0,0).addBox(x-1.4f,-2,-15,2.8f,1,2);f.texOffs(0,0).addBox(x-1.5f,-2,-2,3,1,4);f.texOffs(0,0).addBox(x-1.5f,-3,-2,3,1,1);f.texOffs(0,0).addBox(x-1.5f,-3,1,3,1,1);}
  root.addOrReplaceChild("skis",s,PartPose.ZERO);root.addOrReplaceChild("skiHardware",f,PartPose.ZERO);
  var pole=CubeListBuilder.create();for(int x:new int[]{-9,9}){pole.texOffs(0,0).addBox(x-.4f,-17,-3,.8f,16,.8f);pole.texOffs(0,0).addBox(x-.8f,-20,-3.4f,1.6f,3,1.6f);pole.texOffs(0,0).addBox(x-1.6f,-2.5f,-4.2f,3.2f,.6f,3.2f);}root.addOrReplaceChild("poles",pole,PartPose.ZERO);
  var baked=LayerDefinition.create(mesh,64,64).bakeRoot();board=baked.getChild("board");boardHardware=baked.getChild("boardHardware");skis=baked.getChild("skis");skiHardware=baked.getChild("skiHardware");poles=baked.getChild("poles");
 }
 @Override public ResourceLocation getTextureLocation(AlpineEntity e){return TEX;}
 @Override public void render(AlpineEntity e,float yaw,float p,PoseStack pose,MultiBufferSource buffers,int light){
  pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-yaw));pose.mulPose(Axis.XP.rotationDegrees(e.pitch(p)));pose.mulPose(Axis.ZP.rotationDegrees(e.lean(p)));pose.scale(-1,-1,1);
  var v=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));float[] c=e.color()<0?new float[]{.24f,.61f,.65f}:DyeColor.byId(e.color()).getTextureDiffuseColors();
  (e.board()?board:skis).render(pose,v,light,OverlayTexture.NO_OVERLAY,c[0],c[1],c[2],1);var hardware=buffers.getBuffer(RenderType.entityCutoutNoCull(new ResourceLocation(Skiing.ID,"textures/entity/alpine_hardware.png")));(e.board()?boardHardware:skiHardware).render(pose,hardware,light,OverlayTexture.NO_OVERLAY,.48f,.5f,.5f,1);if(!e.board()&&e.isVehicle())poles.render(pose,hardware,light,OverlayTexture.NO_OVERLAY,.9f,.9f,.9f,1);pose.popPose();super.render(e,yaw,p,pose,buffers,light);
 }
}
