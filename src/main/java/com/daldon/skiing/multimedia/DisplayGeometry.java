package com.daldon.skiing.multimedia;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
/** V4 screen geometry generated from the supplied model, in model units (1/16 block). */
public final class DisplayGeometry {
 private record Part(AABB box,Vec3 pivot,float angle){}
 private static final Part[] PICKUP={
  new Part(new AABB(-1.6,21.5,-9.58,1.6,21.8,-8.86),new Vec3(0.0,21.65,-9.22),0f),
  new Part(new AABB(-0.8,21.8,-9.39,0.8,22.07,-8.91),new Vec3(0.0,21.935,-9.15),0f),
  new Part(new AABB(-2.725,21.95645112,-10.17691943,2.725,26.59645112,-9.61691943),new Vec3(0.0,24.27645112,-9.89691943),-18.0f),
  new Part(new AABB(-2.725,22.17528174,-8.97527723,2.725,22.54528174,-8.79527723),new Vec3(0.0,22.36028174,-8.88527723),-18.0f),
  new Part(new AABB(-2.725,26.28506948,-10.30250522,2.725,26.60506948,-10.12250522),new Vec3(0.0,26.44506948,-10.21250522),-18.0f),
  new Part(new AABB(-2.725,22.43956382,-9.64275394,-2.4,26.38956382,-9.46275394),new Vec3(-2.5625,24.41456382,-9.55275394),-18.0f),
  new Part(new AABB(2.4,22.43956382,-9.64275394,2.725,26.38956382,-9.46275394),new Vec3(2.5625,24.41456382,-9.55275394),-18.0f),
  new Part(new AABB(-2.4,22.43029331,-9.64128564,2.4,26.38029331,-9.52128564),new Vec3(0.0,24.40529331,-9.58128564),-18.0f),
  new Part(new AABB(-2.1,22.31187901,-8.80107367,-1.6,22.49187901,-8.68107367),new Vec3(-1.85,22.40187901,-8.74107367),-18.0f),
  new Part(new AABB(1.6,22.31187901,-8.80107367,2.1,22.49187901,-8.68107367),new Vec3(1.85,22.40187901,-8.74107367),-18.0f)};
 private static final Part[] JEEP={
  new Part(new AABB(-1.6,21.75,-8.38,1.6,22.05,-7.66),new Vec3(0.0,21.9,-8.02),0f),
  new Part(new AABB(-0.8,22.05,-8.19,0.8,22.32,-7.71),new Vec3(0.0,22.185,-7.95),0f),
  new Part(new AABB(-2.725,22.20645112,-8.97691943,2.725,26.84645112,-8.41691943),new Vec3(0.0,24.52645112,-8.69691943),-18.0f),
  new Part(new AABB(-2.725,22.42528174,-7.77527723,2.725,22.79528174,-7.59527723),new Vec3(0.0,22.61028174,-7.68527723),-18.0f),
  new Part(new AABB(-2.725,26.53506948,-9.10250522,2.725,26.85506948,-8.92250522),new Vec3(0.0,26.69506948,-9.01250522),-18.0f),
  new Part(new AABB(-2.725,22.68956382,-8.44275394,-2.4,26.63956382,-8.26275394),new Vec3(-2.5625,24.66456382,-8.35275394),-18.0f),
  new Part(new AABB(2.4,22.68956382,-8.44275394,2.725,26.63956382,-8.26275394),new Vec3(2.5625,24.66456382,-8.35275394),-18.0f),
  new Part(new AABB(-2.4,22.68029331,-8.44128564,2.4,26.63029331,-8.32128564),new Vec3(0.0,24.65529331,-8.38128564),-18.0f),
  new Part(new AABB(-2.1,22.56187901,-7.60107367,-1.6,22.74187901,-7.48107367),new Vec3(-1.85,22.65187901,-7.54107367),-18.0f),
  new Part(new AABB(1.6,22.56187901,-7.60107367,2.1,22.74187901,-7.48107367),new Vec3(1.85,22.65187901,-7.54107367),-18.0f)};
 private static final Vec3[] PICKUP_QUAD={new Vec3(-2.4,22.54549771,-8.91391368),new Vec3(2.4,22.54549771,-8.91391368),new Vec3(2.4,26.30217095,-10.13453081),new Vec3(-2.4,26.30217095,-10.13453081)};
 private static final Vec3[] JEEP_QUAD={new Vec3(-2.4,22.79549771,-7.71391368),new Vec3(2.4,22.79549771,-7.71391368),new Vec3(2.4,26.55217095,-8.93453081),new Vec3(-2.4,26.55217095,-8.93453081)};
 public static Vec3[] quad(boolean jeep){return (jeep?JEEP_QUAD:PICKUP_QUAD).clone();}
 public static Vec3 normal(){return new Vec3(0,.30901699,.95105652);}
 public static Vec3 center(boolean jeep){Vec3[] q=jeep?JEEP_QUAD:PICKUP_QUAD;return q[0].add(q[2]).scale(.5);}
 public static double distance(boolean jeep,Vec3 from,Vec3 to){
  double length=from.distanceTo(to);if(length<1e-8)return Double.POSITIVE_INFINITY;
  double best=Double.POSITIVE_INFINITY;
  for(Part p:jeep?JEEP:PICKUP){
   float angle=(float)Math.toRadians(p.angle);
   Vec3 a=from.subtract(p.pivot).xRot(angle).add(p.pivot),b=to.subtract(p.pivot).xRot(angle).add(p.pivot);
   AABB box=p.box.inflate(.04);
   double fraction=box.contains(a)?0:box.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY)/length;
   best=Math.min(best,fraction*length/16);
  }
  return best;
 }
 private DisplayGeometry(){}
}
