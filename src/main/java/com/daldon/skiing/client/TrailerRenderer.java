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
 @Override public Vec3 getRenderOffset(SnowTrailer e,float partial){
   var parent=e.level().getEntity(e.parentId());
   if(parent instanceof SnowmobileEntity sled){
    float sy=net.minecraft.util.Mth.rotLerp(partial,sled.yRotO,sled.getYRot()),ty=net.minecraft.util.Mth.rotLerp(partial,e.yRotO,e.getYRot());
    Vec3 hitch=sled.getPosition(partial).subtract(Vec3.directionFromRotation(0,sy).scale(SnowTrailer.HITCH));
    Vec3 target=hitch.subtract(Vec3.directionFromRotation(0,ty).scale(SnowTrailer.DRAWBAR)).add(0,sled.terrainHeight(partial),0);
    return target.subtract(e.getPosition(partial));
   }return Vec3.ZERO;
 }
 @Override public void render(SnowTrailer e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
 pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));java.util.function.Supplier<com.mojang.blaze3d.vertex.VertexConsumer> v=()->buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));var p=pose.last();
 box(v.get(),p,-.68,.16,-.87,.68,.30,.87,85,93,98,light);
 java.util.function.Supplier<com.mojang.blaze3d.vertex.VertexConsumer> paint=()->buffers.getBuffer(RenderType.entityCutoutNoCull(SnowmobileRenderer.PAINT));
 box(paint.get(),p,-.65,.30,-.83,.65,.75,.83,151,160,163,light);
 box(v.get(),p,-.68,.75,-.86,.68,.84,.86,127,137,142,light);
 for(int side:new int[]{-1,1}){
   double x=side*.66;
   box(v.get(),p,x-.025,.32,-.80,x+.025,.42,.80,104,115,119,light);
   box(v.get(),p,x-.025,.66,-.80,x+.025,.72,.80,124,134,137,light);
   java.util.function.Supplier<com.mojang.blaze3d.vertex.VertexConsumer> rubber=()->buffers.getBuffer(RenderType.entityCutoutNoCull(SnowmobileRenderer.RUBBER));
   box(rubber.get(),p,side*.56-.12,.015,-.97,side*.56+.12,.10,.95,68,72,76,light);
   box(v.get(),p,side*.56-.09,.10,-.62,side*.56+.09,.16,.62,162,171,174,light);
   CableAnchorRenderer.beam(v.get(),p,new Vec3(side*.46,.22,.85),new Vec3(0,.31,SnowTrailer.DRAWBAR),.055,150,159,164,light);
 }
 box(v.get(),p,-.09,.60,-.852,.09,.69,-.83,75,84,89,light);
 box(v.get(),p,-.065,.26,SnowTrailer.DRAWBAR-.08,.065,.38,SnowTrailer.DRAWBAR+.03,115,124,128,light);
 pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
 }
}
