package com.daldon.skiing.multimedia;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Shared transform for the physical screen and its ray targets. Coordinates are 1/16 block. */
public final class DisplayGeometry {
 public static final float TILT=24f, WIDTH_SCALE=1.35f;
 public static final double SHIFT_X=-2.4, SHIFT_Y=.45, SHIFT_Z=1.20;
 public static Vec3 pivot(boolean jeep){return new Vec3(3,jeep?24.665:24.415,jeep?-7.64:-8.84);}
 private static Vec3 rotate(Vec3 v,double radians){double c=Math.cos(radians),s=Math.sin(radians);return new Vec3(v.x,v.y*c+v.z*s,v.z*c-v.y*s);}
 public static Vec3 original(boolean jeep,Vec3 v){
  Vec3 p=pivot(jeep),d=rotate(v.subtract(SHIFT_X,SHIFT_Y,SHIFT_Z).subtract(p),-Math.toRadians(TILT));
  return p.add(d.x/WIDTH_SCALE,d.y,d.z);
 }
 public static Vec3 installed(boolean jeep,Vec3 v){
  Vec3 p=pivot(jeep),d=v.subtract(p);
  return p.add(rotate(new Vec3(d.x*WIDTH_SCALE,d.y,d.z),Math.toRadians(TILT))).add(SHIFT_X,SHIFT_Y,SHIFT_Z);
 }
 public static double distance(boolean jeep,Vec3 from,Vec3 to){
  Vec3 a=original(jeep,from),b=original(jeep,to);double length=a.distanceTo(b);
  if(length<1e-8)return Double.POSITIVE_INFINITY;
  double best=Double.POSITIVE_INFINITY;
  List<ModuleGeometry.Part> list=jeep?ModuleGeometry.JEEP_ELECTRONICS_PICK:ModuleGeometry.PICKUP_ELECTRONICS_PICK;
  for(var part:list)if(part.group().startsWith("multimedia_")){
   AABB box=part.box().inflate(.07);
   double fraction=box.contains(a)?0:box.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY)/length;
   best=Math.min(best,fraction*from.distanceTo(to)/16);
  }
  return best;
 }
 private DisplayGeometry(){}
}

