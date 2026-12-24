package com.daldon.skiing.client;

import com.daldon.skiing.VehicleLightRig;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Compatibility haze layer: soft, camera-facing ribbons rather than a solid
 * translucent cone. COLOR_WRITE forbids depth writes (including on ice).
 * The full-screen shader supplies the higher-quality volumetric scattering. */
final class VehicleBeamRibbons extends RenderType {
 private VehicleBeamRibbons(String name,VertexFormat format,VertexFormat.Mode mode,int size,boolean crumbling,boolean sort,Runnable setup,Runnable clear){super(name,format,mode,size,crumbling,sort,setup,clear);}
 static final RenderType BEAM=create("daldon_vehicle_haze",DefaultVertexFormat.POSITION_COLOR,VertexFormat.Mode.QUADS,4096,false,false,
  CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY)
   .setDepthTestState(LEQUAL_DEPTH_TEST).setCullState(NO_CULL).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
 private static final double[] ALONG={0.05,0.6,2,4,8,13,20,30,40};
 private static final double[] WIDTH={-1,-.60,-.30,0,.30,.60,1};
 static void draw(List<AdvancedVehicleLighting.Source> sources,Vec3 eye,PoseStack pose,VertexConsumer v,boolean full){
  for(var source:sources){
   var lamp=source.lamp();
   if(lamp.range()<=5||lamp.key().startsWith("beacon"))continue;
   Vec3 origin=lamp.origin(),axis=lamp.direction();
   double extent=Math.min(lamp.range(),VehicleLightRig.reach(source.truck(),origin,axis,lamp.range())+.7);
   if(extent<.4)continue;
   Vec3 lateral=axis.cross(eye.subtract(origin)).normalize();
   if(lateral.lengthSqr()<.001)lateral=axis.cross(Math.abs(axis.y)>.94?new Vec3(1,0,0):new Vec3(0,1,0)).normalize();
   double slope=Math.tan(Math.toRadians(lamp.angle()))*.84;
   // One continuously camera-facing sheet with subdivided alpha across width
   // looks like a soft cone from the side; two crossed sheets fill head-on views.
   for(int layer=0;layer<2;layer++){
    Vec3 horizontal=layer==0?lateral:axis.cross(lateral).normalize();
    double gain=(full?64:28)*(layer==0?1:.40)*lamp.strength();
    for(int i=0;i<ALONG.length-1;i++){
     double a=ALONG[i],b=Math.min(extent,ALONG[i+1]);if(a>=extent||b<=a)break;
     for(int j=0;j<WIDTH.length-1;j++){
      double u=WIDTH[j],w=WIDTH[j+1];
      vertex(v,pose,origin,axis,horizontal,slope,a,u,extent,gain,lamp.rgb());
      vertex(v,pose,origin,axis,horizontal,slope,a,w,extent,gain,lamp.rgb());
      vertex(v,pose,origin,axis,horizontal,slope,b,w,extent,gain,lamp.rgb());
      vertex(v,pose,origin,axis,horizontal,slope,b,u,extent,gain,lamp.rgb());
     }
    }
   }
  }
 }
 private static void vertex(VertexConsumer v,PoseStack p,Vec3 origin,Vec3 axis,Vec3 side,double slope,double d,double w,double extent,double gain,int rgb){
  Vec3 q=origin.add(axis.scale(d)).add(side.scale((.08+slope*d)*w));
  double longitudinal=Math.pow(Math.max(0,1-d/extent),1.6);
  double lateral=Math.pow(Math.max(0,1-w*w),2.1);
  int alpha=(int)Math.min(255,gain*longitudinal*lateral);
  v.vertex(p.last().pose(),(float)q.x,(float)q.y,(float)q.z).color(rgb>>16&255,rgb>>8&255,rgb&255,alpha).endVertex();
 }
}
