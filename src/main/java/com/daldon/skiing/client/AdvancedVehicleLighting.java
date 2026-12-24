package com.daldon.skiing.client;

import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

/** Independent low-overhead light cones/colored glow, even without the optional shader mod. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class AdvancedVehicleLighting {
 public record Source(Entity truck,VehicleLightRig.Emitter lamp){}
 public static List<Source> nearby(Vec3 eye,float partial){
  var mc=Minecraft.getInstance();if(mc.level==null)return List.of();
  List<Entity> cars=new ArrayList<>();
  for(Entity e:mc.level.entitiesForRendering())if(VehicleLightRig.upgraded(e)&&VehicleLightRig.active(e)&&e.distanceToSqr(eye.x,eye.y,eye.z)<64*64)cars.add(e);
  cars.sort(Comparator.comparingDouble(e->e.distanceToSqr(eye.x,eye.y,eye.z)));
  List<Source> result=new ArrayList<>();for(int i=0;i<Math.min(3,cars.size());i++)for(var lamp:VehicleLightRig.emitters(cars.get(i),partial))result.add(new Source(cars.get(i),lamp));
  return result;
 }
 @SubscribeEvent public static void render(RenderLevelStageEvent event){
  if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
  var mc=Minecraft.getInstance();if(mc.level==null)return;
  Vec3 eye=event.getCamera().getPosition();var lamps=nearby(eye,event.getPartialTick());if(lamps.isEmpty())return;
  var buffers=mc.renderBuffers().bufferSource();var type=RenderType.lightning();var v=buffers.getBuffer(type);var pose=event.getPoseStack();
  pose.pushPose();pose.translate(-eye.x,-eye.y,-eye.z);
  int cones=0;
  for(Source source:lamps){
   var lamp=source.lamp();boolean interior=lamp.key().equals("cabin");
   // The white shader beam replaces, not doubles, the fallback light geometry.
   boolean shader=FlashierVehicleBridge.shaded(source);
   if(!shader&&cones<10&&!interior&&lamp.origin().distanceToSqr(eye)<42*42){drawBeam(source,pose.last(),v);cones++;}
   // Real bloom from the optional mod; colored lenses still get a subtle halo.
   if(!shader)glow(lamp,eye,pose.last(),v);
  }
  pose.popPose();buffers.endBatch(type);
 }
 private static void drawBeam(Source source,PoseStack.Pose pose,VertexConsumer v){
  var lamp=source.lamp();Vec3 start=lamp.origin(),dir=lamp.direction();
  double range=VehicleLightRig.reach(source.truck(),start,dir,lamp.range());if(range<.3)return;
  Vec3 right=dir.cross(Math.abs(dir.y)>.96?new Vec3(1,0,0):new Vec3(0,1,0)).normalize(),up=right.cross(dir).normalize();
  double slope=Math.tan(Math.toRadians(lamp.angle()));
  int n=6;Vec3[] far=new Vec3[n],near=new Vec3[n],mid=new Vec3[n];
  for(int i=0;i<n;i++){
   double a=2*Math.PI*i/n;Vec3 radial=right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
   Vec3 edge=dir.add(radial.scale(slope)).normalize();
   double extent=VehicleLightRig.reach(source.truck(),start,edge,Math.min(lamp.range(),range/Math.cos(Math.toRadians(lamp.angle()))));
   near[i]=start.add(edge.scale(Math.min(.15,extent)));
   mid[i]=start.add(edge.scale(extent*.32));far[i]=start.add(edge.scale(extent));
  }
  boolean rain=source.truck().level().isRaining()||VehicleSnowWeather.snowing(source.truck());
  int alpha=(int)((rain?18:9)*lamp.strength());
  for(int i=0;i<n;i++){
   int j=(i+1)%n;quad(v,pose,near[i],near[j],mid[j],mid[i],lamp.rgb(),alpha,alpha,alpha/2,alpha/2);
   quad(v,pose,mid[i],mid[j],far[j],far[i],lamp.rgb(),alpha/2,alpha/2,0,0);
  }
 }
 private static void glow(VehicleLightRig.Emitter lamp,Vec3 eye,PoseStack.Pose pose,VertexConsumer v){
  Vec3 toward=eye.subtract(lamp.origin());if(toward.lengthSqr()<.05)return;toward=toward.normalize();
  double facing=Math.max(.0,toward.dot(lamp.direction()));if(facing<.08)return;
  Vec3 x=toward.cross(Math.abs(toward.y)>.95?new Vec3(1,0,0):new Vec3(0,1,0)).normalize(),y=x.cross(toward).normalize();
  Vec3 center=lamp.origin().add(toward.scale(.045));
  double radius=(lamp.range()>12?.30:.20)*(.60+.40*facing);
  int count=12,alpha=(int)(48*lamp.strength()*facing);
  for(int i=0;i<count;i++){
   double a=2*Math.PI*i/count,b=2*Math.PI*(i+1)/count;
   Vec3 r1=x.scale(Math.cos(a)).add(y.scale(Math.sin(a))),r2=x.scale(Math.cos(b)).add(y.scale(Math.sin(b)));
   quad(v,pose,center,center,center.add(r2.scale(radius*.28)),center.add(r1.scale(radius*.28)),lamp.rgb(),alpha,alpha,alpha/2,alpha/2);
   quad(v,pose,center.add(r1.scale(radius*.28)),center.add(r2.scale(radius*.28)),center.add(r2.scale(radius)),center.add(r1.scale(radius)),lamp.rgb(),alpha/2,alpha/2,0,0);
  }
 }
 private static void quad(VertexConsumer v,PoseStack.Pose p,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int rgb,int aa,int ab,int ac,int ad){
  vertex(v,p,a,rgb,aa);vertex(v,p,b,rgb,ab);vertex(v,p,c,rgb,ac);vertex(v,p,d,rgb,ad);
 }
 private static void vertex(VertexConsumer v,PoseStack.Pose p,Vec3 q,int rgb,int alpha){
  v.vertex(p.pose(),(float)q.x,(float)q.y,(float)q.z).color(rgb>>16&255,rgb>>8&255,rgb&255,alpha).endVertex();
 }
}
