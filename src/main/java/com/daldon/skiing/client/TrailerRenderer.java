package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
public final class TrailerRenderer extends EntityRenderer<SnowTrailer>{
 static final ResourceLocation TEX=new ResourceLocation("minecraft","textures/block/iron_block.png");
 static void box(com.mojang.blaze3d.vertex.VertexConsumer v,PoseStack.Pose p,double x,double y,double z,double X,double Y,double Z,int r,int g,int b,int light){
 Vec3[] pts={new Vec3(x,y,z),new Vec3(X,y,z),new Vec3(X,Y,z),new Vec3(x,Y,z),new Vec3(x,y,Z),new Vec3(X,y,Z),new Vec3(X,Y,Z),new Vec3(x,Y,Z)};
 int[][] faces={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{3,7,6,2},{0,1,5,4}};
 for(int[] f:faces){Vec3 normal=pts[f[1]].subtract(pts[f[0]]).cross(pts[f[2]].subtract(pts[f[0]])).normalize();for(int i=0;i<4;i++)CableAnchorRenderer.vertex(v,p,pts[f[i]],normal,i>=2?1:0,i==1||i==2?1:0,light,r,g,b);}
 }
 public TrailerRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.7f;}
 @Override public ResourceLocation getTextureLocation(SnowTrailer t){return TEX;}
 @Override public void render(SnowTrailer e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));var v=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));var p=pose.last();
 box(v,p,-.78,.18,-.9,.78,.34,.9,64,71,76,light);
 box(v,p,-.72,.34,-.81,.72,.95,.81,88,103,109,light);
 box(v,p,-.76,.95,-.85,.76,1.05,.85,138,147,151,light);
 box(v,p,-.72,.68,-.824,.72,.72,-.811,54,60,63,light);
 box(v,p,-.72,.68,.811,.72,.72,.824,54,60,63,light);
 for(int side:new int[]{-1,1}){
    box(v,p,side*.77-.12,.04,-1.03,side*.77+.12,.18,1.03,39,45,49,light);
    box(v,p,side*.69-.10,.18,-.65,side*.69+.10,.32,-.35,110,117,122,light);
    box(v,p,side*.69-.10,.18,.35,side*.69+.10,.32,.65,110,117,122,light);
    CableAnchorRenderer.beam(v,p,new Vec3(side*.50,.30,.68),new Vec3(0,.30,1.25),.06,72,78,80,light);
 }
 box(v,p,-.10,.66,-.86,.10,.79,-.824,160,169,173,light);
 pose.popPose();super.render(e,yaw,partial,pose,buffers,light);}
}
