package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.daldon.skiing.client.model.CargoSledAttachmentModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
public final class TrailerRenderer extends EntityRenderer<SnowTrailer>{
 private final CargoSledAttachmentModel<SnowTrailer> model;
 static void box(com.mojang.blaze3d.vertex.VertexConsumer v,PoseStack.Pose p,double x,double y,double z,double X,double Y,double Z,int r,int g,int b,int light){
 Vec3[] pts={new Vec3(x,y,z),new Vec3(X,y,z),new Vec3(X,Y,z),new Vec3(x,Y,z),new Vec3(x,y,Z),new Vec3(X,y,Z),new Vec3(X,Y,Z),new Vec3(x,Y,Z)};
 int[][] faces={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{3,7,6,2},{0,1,5,4}};
 for(int[] f:faces){Vec3 normal=pts[f[1]].subtract(pts[f[0]]).cross(pts[f[2]].subtract(pts[f[0]])).normalize();for(int i=0;i<4;i++)CableAnchorRenderer.vertex(v,p,pts[f[i]],normal,i>=2?1:0,i==1||i==2?1:0,light,r,g,b);}
 }
 public TrailerRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.7f;model=new CargoSledAttachmentModel<>(c.bakeLayer(CargoSledAttachmentModel.LAYER));}
 @Override public ResourceLocation getTextureLocation(SnowTrailer t){return CargoSledAttachmentModel.TEXTURE;}
 @Override public void render(SnowTrailer e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  // The towing vehicle draws its own model from the interpolated hitch. The server entity
  // remains the authoritative interaction hitbox, inventory, and persistent cargo.
  if(e.level().getEntity(e.parentId()) instanceof SnowmobileEntity sled&&sled.attachment(16))return;
  pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));
  pose.translate(0,0,SnowTrailer.HITCH+SnowTrailer.DRAWBAR);
  SnowmobileRenderer.modelSpace(pose);model.hitch.visible=false;model.setTrailerPose(0,0);model.setCargoStage(e.cargoStage());
  model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(CargoSledAttachmentModel.TEXTURE)),light,OverlayTexture.NO_OVERLAY,1,1,1,1);
  pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
 }
}
