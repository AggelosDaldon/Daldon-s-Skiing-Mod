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
 private static void beam(PoseStack p,com.mojang.blaze3d.vertex.VertexConsumer v,Vec3 from,Vec3 to,double size,int light,int r,int g,int b){
  Vec3 d=to.subtract(from);double length=d.length();if(length<.0001)return;
  p.pushPose();p.translate(from.x,from.y,from.z);
  p.mulPose(new org.joml.Quaternionf().rotationTo(0,0,1,(float)(d.x/length),(float)(d.y/length),(float)(d.z/length)));
  box(v,p.last(),-size/2,-size/2,-.01,size/2,size/2,length+.01,r,g,b,light);p.popPose();
 }
 private static void drawSledHitch(PoseStack pose,MultiBufferSource buffers,int light,Vec3 h){
  var v=buffers.getBuffer(RenderType.entityCutoutNoCull(ExpeditionMesh.texture("white")));
  Vec3 base=new Vec3(0,20.5/64,53.0/64),yoke=h.lerp(base,.22);
  for(int side:new int[]{-1,1})beam(pose,v,base.add(side*26/64.0,0,0),yoke.add(side*.075,0,0),.049,light,74,80,86);
  beam(pose,v,yoke,h,.064,light,64,69,75);
  box(v,pose.last(),h.x-.042,h.y-.036,h.z-.042,h.x+.042,h.y+.036,h.z+.042,52,57,62,light);
 }
 @Override public ResourceLocation getTextureLocation(SnowTrailer t){return CargoSledAttachmentModel.TEXTURE;}
 @Override public void render(SnowTrailer e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  if(e.carrier()){NordcrestVisual.carrier(e,yaw,partial,pose,buffers,light);super.render(e,yaw,partial,pose,buffers,light);return;}
  if(e.car()){ExpeditionVisual.trailer(e,yaw,partial,pose,buffers,light);super.render(e,yaw,partial,pose,buffers,light);return;}
  pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.mulPose(Axis.XP.rotationDegrees(-e.pitch(partial)));
  Vec3 hitch=e.localHitch(yaw,partial);
  if(hitch!=null)drawSledHitch(pose,buffers,light,hitch);
  pose.translate(0,0,SnowTrailer.HITCH+SnowTrailer.DRAWBAR);
  SnowmobileRenderer.modelSpace(pose);model.hitch.visible=false;model.showDrawbar(hitch==null);model.setTrailerPose(0,0);model.setCargoStage(e.cargoStage());
  model.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(CargoSledAttachmentModel.TEXTURE)),light,OverlayTexture.NO_OVERLAY,1,1,1,1);
  pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
 }
}
