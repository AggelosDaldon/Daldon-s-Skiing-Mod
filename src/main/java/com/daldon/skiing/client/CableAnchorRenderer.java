package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
public final class CableAnchorRenderer implements BlockEntityRenderer<CableAnchorEntity>{
 // Native opaque entity render layer: shader packs receive these during normal
 // block-entity rendering, not after their deferred lighting/composite pass.
 static final RenderType TYPE=RenderType.entitySolid(new ResourceLocation("minecraft","textures/block/white_concrete.png"));
 private static final java.util.Set<CableVisualData.Span> DRAWN=new java.util.HashSet<>();
 public CableAnchorRenderer(BlockEntityRendererProvider.Context c){}
 @Override public boolean shouldRenderOffScreen(CableAnchorEntity b){return b.route!=null;}
 @Override public int getViewDistance(){return 1024;}
 @Override public void render(CableAnchorEntity b,float p,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
  if(b.route==null)return;var pos=b.getBlockPos();Vec3 origin=Vec3.atLowerCornerOf(pos);
  VertexConsumer v=buffers.getBuffer(TYPE);
  for(var span:CableRoute.anchorSpans(b.prev,pos,b.next,b.after)){
   draw(v,pose.last(),span,origin,light);DRAWN.add(span);
  }
 }
 static java.util.Set<CableVisualData.Span> takeDrawn(){var result=java.util.Set.copyOf(DRAWN);DRAWN.clear();return result;}
 static void draw(VertexConsumer v,PoseStack.Pose pose,CableVisualData.Span span,Vec3 origin,int light){
  int kind=span.kind();beam(v,pose,span.a().subtract(origin),span.b().subtract(origin),kind==0?.085:kind==1?.13:.10,kind==0?91:157,kind==0?97:165,kind==0?102:169,light);
 }
 static void beam(VertexConsumer v,PoseStack.Pose p,Vec3 start,Vec3 end,double radius,int r,int g,int b,int light){
  if(start.distanceToSqr(end)<.00001)return;
  Vec3 dir=end.subtract(start).normalize(),u=dir.cross(new Vec3(0,1,0));if(u.lengthSqr()<.01)u=dir.cross(new Vec3(1,0,0));u=u.normalize().scale(radius);Vec3 w=dir.cross(u).normalize().scale(radius);
  Vec3[] offsets={u.add(w),u.subtract(w),u.scale(-1).subtract(w),w.subtract(u)};
  for(int i=0;i<4;i++){Vec3 a=offsets[i],c=offsets[(i+1)%4],n=a.add(c).normalize();vertex(v,p,start.add(a),n,0,0,light,r,g,b);vertex(v,p,end.add(a),n,1,0,light,r,g,b);vertex(v,p,end.add(c),n,1,1,light,r,g,b);vertex(v,p,start.add(c),n,0,1,light,r,g,b);}
 }
 static void vertex(VertexConsumer v,PoseStack.Pose p,Vec3 q,Vec3 n,float u,float w,int light,int r,int g,int b){
  v.vertex(p.pose(),(float)q.x,(float)q.y,(float)q.z).color(r,g,b,255).uv(u,w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
 }
}
