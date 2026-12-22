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
 final GearModel gear=new GearModel();
 public AlpineRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.35f;}
 static final class GearModel {
 final ModelPart board,skis,boardHardware,skiHardware;
 GearModel(){
  MeshDefinition mesh=new MeshDefinition();var root=mesh.getRoot();
  var b=CubeListBuilder.create().texOffs(0,0).addBox(-3.65f,-.8f,-10.5f,7.3f,.8f,21);
  var bd=root.addOrReplaceChild("board",b,PartPose.ZERO);
  for(int sign:new int[]{-1,1}){
   bd.addOrReplaceChild("tip"+sign,CubeListBuilder.create().texOffs(0,0).addBox(-4,-.8f,sign<0?-3.8f:0,8,.8f,3.8f),PartPose.offsetAndRotation(0,0,sign*10.5f,sign*.20f,0,0));
   bd.addOrReplaceChild("end"+sign,CubeListBuilder.create().texOffs(0,0).addBox(-2.8f,-.8f,sign<0?-1.5f:0,5.6f,.8f,1.5f),PartPose.offsetAndRotation(0,-.7f,sign*14.1f,sign*.34f,0,0));
  }
  var h=CubeListBuilder.create();for(int z:new int[]{-5,5}){h.texOffs(0,0).addBox(-2.9f,-1.7f,z-2.1f,5.8f,.9f,4.2f);h.texOffs(0,0).addBox(-3,-3.3f,z-2.1f,.75f,1.6f,4.2f);h.texOffs(0,0).addBox(2.25f,-3.3f,z-2.1f,.75f,1.6f,4.2f);h.texOffs(0,0).addBox(-2.2f,-3.8f,z-1.6f,4.4f,.55f,1.1f);h.texOffs(0,0).addBox(-2.2f,-3.5f,z+.6f,4.4f,.55f,1.1f);}
  root.addOrReplaceChild("boardHardware",h,PartPose.ZERO);
  var ss=root.addOrReplaceChild("skis",CubeListBuilder.create(),PartPose.ZERO);
  var f=CubeListBuilder.create();
  for(int x:new int[]{-3,3}){
   ss.addOrReplaceChild("ski"+x,CubeListBuilder.create().texOffs(0,0).addBox(-1.35f,-.7f,-13,2.7f,.7f,26),PartPose.offset(x,0,0));
   for(int sign:new int[]{-1,1})ss.addOrReplaceChild("tip"+x+"_"+sign,CubeListBuilder.create().texOffs(0,0).addBox(-1.6f,-.7f,sign<0?-3:0,3.2f,.7f,3),PartPose.offsetAndRotation(x,0,13*sign,sign*.30f,0,0));
   f.texOffs(0,0).addBox(x-1.3f,-1.5f,-3,2.6f,.8f,6);f.texOffs(0,0).addBox(x-1.5f,-2.8f,-3,3,1.3f,1.4f);f.texOffs(0,0).addBox(x-1.3f,-3.1f,1.6f,2.6f,1.6f,1.4f);
  }
  root.addOrReplaceChild("skiHardware",f,PartPose.ZERO);
  var baked=LayerDefinition.create(mesh,64,64).bakeRoot();board=baked.getChild("board");boardHardware=baked.getChild("boardHardware");skis=baked.getChild("skis");skiHardware=baked.getChild("skiHardware");
 }
 void draw(boolean isBoard,int color,PoseStack pose,MultiBufferSource buffers,int light){
  var v=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));float[] c=color<0?new float[]{.24f,.61f,.65f}:DyeColor.byId(color).getTextureDiffuseColors();
  (isBoard?board:skis).render(pose,v,light,OverlayTexture.NO_OVERLAY,c[0],c[1],c[2],1);
  var hardware=buffers.getBuffer(RenderType.entityCutoutNoCull(new ResourceLocation(Skiing.ID,"textures/entity/alpine_hardware.png")));
  (isBoard?boardHardware:skiHardware).render(pose,hardware,light,OverlayTexture.NO_OVERLAY,.48f,.5f,.5f,1);
 }
 }
 @Override public ResourceLocation getTextureLocation(AlpineEntity e){return TEX;}
 @Override public void render(AlpineEntity e,float yaw,float p,PoseStack pose,MultiBufferSource buffers,int light){
  pose.pushPose();pose.translate(0,e.height(p),0);pose.mulPose(Axis.YP.rotationDegrees(180-yaw));pose.mulPose(Axis.XP.rotationDegrees(e.pitch(p)));pose.mulPose(Axis.ZP.rotationDegrees(e.lean(p)));pose.scale(-1,-1,1);
  gear.draw(e.board(),e.color(),pose,buffers,light);pose.popPose();super.render(e,yaw,p,pose,buffers,light);
 }
}
