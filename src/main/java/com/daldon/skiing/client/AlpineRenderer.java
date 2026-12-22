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
 final ModelPart board,skis,boardHardware,skiHardware;
 public AlpineRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.35f;
  MeshDefinition mesh=new MeshDefinition();var root=mesh.getRoot();
  var b=CubeListBuilder.create();b.texOffs(0,0).addBox(-4,-1,-12,8,1,24);b.texOffs(0,0).addBox(-3,-1.3F,-14,6,1,2);b.texOffs(0,0).addBox(-3,-1.3F,12,6,1,2);
  root.addOrReplaceChild("board",b,PartPose.ZERO);
  var h=CubeListBuilder.create();for(int z:new int[]{-5,5}){h.texOffs(0,0).addBox(-3,-2,z-2,6,1,4);h.texOffs(0,0).addBox(-3,-4,z-1,1,2,2);h.texOffs(0,0).addBox(2,-4,z-1,1,2,2);}root.addOrReplaceChild("boardHardware",h,PartPose.ZERO);
  var s=CubeListBuilder.create();var f=CubeListBuilder.create();for(int x:new int[]{-3,3}){s.texOffs(0,0).addBox(x-1.6f,-1,-13,3.2f,1,26);s.texOffs(0,0).addBox(x-1.4f,-2,-15,2.8f,1,2);f.texOffs(0,0).addBox(x-1.5f,-2,-2,3,1,4);f.texOffs(0,0).addBox(x-1.5f,-3,-2,3,1,1);f.texOffs(0,0).addBox(x-1.5f,-3,1,3,1,1);}
  root.addOrReplaceChild("skis",s,PartPose.ZERO);root.addOrReplaceChild("skiHardware",f,PartPose.ZERO);
  var baked=LayerDefinition.create(mesh,64,64).bakeRoot();board=baked.getChild("board");boardHardware=baked.getChild("boardHardware");skis=baked.getChild("skis");skiHardware=baked.getChild("skiHardware");
 }
 @Override public ResourceLocation getTextureLocation(AlpineEntity e){return TEX;}
 @Override public void render(AlpineEntity e,float yaw,float p,PoseStack pose,MultiBufferSource buffers,int light){
  pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-yaw));pose.mulPose(Axis.XP.rotationDegrees(e.pitch(p)));pose.mulPose(Axis.ZP.rotationDegrees(e.lean(p)));pose.scale(-1,-1,1);
  var v=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));float[] c=e.color()<0?new float[]{.24f,.61f,.65f}:DyeColor.byId(e.color()).getTextureDiffuseColors();
  (e.board()?board:skis).render(pose,v,light,OverlayTexture.NO_OVERLAY,c[0],c[1],c[2],1);(e.board()?boardHardware:skiHardware).render(pose,v,light,OverlayTexture.NO_OVERLAY,.25f,.28f,.28f,1);pose.popPose();super.render(e,yaw,p,pose,buffers,light);
 }
}
