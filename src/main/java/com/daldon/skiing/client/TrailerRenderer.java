package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
public final class TrailerRenderer extends EntityRenderer<SnowTrailer>{
 static final ResourceLocation TEX=SnowmobileRenderer.STEEL;
 static void box(com.mojang.blaze3d.vertex.VertexConsumer v,PoseStack.Pose p,double x,double y,double z,double X,double Y,double Z,int r,int g,int b,int light){
 Vec3[] pts={new Vec3(x,y,z),new Vec3(X,y,z),new Vec3(X,Y,z),new Vec3(x,Y,z),new Vec3(x,y,Z),new Vec3(X,y,Z),new Vec3(X,Y,Z),new Vec3(x,Y,Z)};
 int[][] faces={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{3,7,6,2},{0,1,5,4}};
 for(int[] f:faces){Vec3 normal=pts[f[1]].subtract(pts[f[0]]).cross(pts[f[2]].subtract(pts[f[0]])).normalize();for(int i=0;i<4;i++)CableAnchorRenderer.vertex(v,p,pts[f[i]],normal,i>=2?1:0,i==1||i==2?1:0,light,r,g,b);}
 }
 public TrailerRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.7f;}
 @Override public ResourceLocation getTextureLocation(SnowTrailer t){return TEX;}
 @Override public void render(SnowTrailer e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
 if(e.level().getEntity(e.parentId()) instanceof SnowmobileEntity sled&&sled.attachment(16))return;
 pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));draw(pose,buffers,light);pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
 }
 // Render from the towing vehicle's interpolated hitch, never from an independently
 // tracked entity when attached. The entity still owns the cargo and interaction box.
 static void draw(PoseStack pose,MultiBufferSource buffers,int light){
 var steel=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));var p=pose.last();
 box(steel,p,-.68,.16,-.87,.68,.30,.87,75,82,87,light);
 box(steel,p,-.68,.30,-.85,.68,.34,.85,123,131,135,light);
 var panel=buffers.getBuffer(RenderType.entityCutoutNoCull(SnowmobileRenderer.PANEL));
 box(panel,p,-.65,.34,-.81,.65,.73,.81,161,53,43,light);
 steel=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
 box(steel,p,-.68,.73,-.84,.68,.80,.84,114,124,128,light);
 box(steel,p,-.63,.80,-.79,.63,.835,.79,159,165,166,light);
 for(int side:new int[]{-1,1}){
   var rubber=buffers.getBuffer(RenderType.entityCutoutNoCull(SnowmobileRenderer.RUBBER));
   box(rubber,p,side*.56-.12,.015,-.98,side*.56+.12,.10,.95,68,72,76,light);
   steel=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
   box(steel,p,side*.56-.09,.10,-.62,side*.56+.09,.16,.62,162,171,174,light);
   CableAnchorRenderer.beam(steel,p,new Vec3(side*.46,.24,.85),new Vec3(0,.31,SnowTrailer.DRAWBAR),.045,150,159,164,light);
   box(steel,p,side*.49-.10,.37,-.835,side*.49+.10,.44,-.81,91,36,30,light);
 }
 box(steel,p,-.10,.59,-.84,.10,.67,-.81,73,81,85,light);
 box(steel,p,-.07,.26,SnowTrailer.DRAWBAR-.08,.07,.38,SnowTrailer.DRAWBAR+.03,115,124,128,light);
 }
}
