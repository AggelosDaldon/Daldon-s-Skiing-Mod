package com.daldon.skiing;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
public final class VintagePicking {
 private VintagePicking(){}
 public static final int CABIN=8,BODY=9,BED=16,IGNITION=32,SWITCH_1=33,SWITCH_2=34,SWITCH_3=35,SWITCH_4=36,SWITCH_5=37,TOW_BUTTON=38,CABIN_LIGHT=39,HORN=46;
 public static boolean isInteriorDoor(int part){return part==VintageEntity.LEFT||part==VintageEntity.RIGHT;}
 public static boolean isCockpit(int part){return part>=IGNITION&&part<=CABIN_LIGHT||part==HORN||part==VehicleCabin.RADIO||part==VehicleCabin.GLOVE||part==com.daldon.skiing.multimedia.MultimediaParts.DISPLAY||part==com.daldon.skiing.multimedia.MultimediaParts.TENT_DEPLOY;}
 public record Selection(VintageEntity entity,int part,double distance){}
 /** Exact local four-times model grid, including the chassis inclination. */
 private static Vec3 model(VintageEntity e,Vec3 p){
  Vec3 v=p.subtract(e.position().add(0,e.height(1),0)).yRot((float)Math.toRadians(e.getYRot())).xRot((float)-Math.toRadians(e.pitch(1))).zRot((float)-Math.toRadians(e.roll(1)));
  return new Vec3(-v.x*16,v.y*16,-v.z*16);
 }
 private static Selection volume(Selection old,VintageEntity e,int part,Vec3 a,Vec3 b,AABB box,double max){
  double d=(box.contains(a)?0:box.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY))/16;
  if(d>max||old!=null&&d>=old.distance)return old;return new Selection(e,part,d);
 }
 private static Selection door(Selection best,VintageEntity e,int side,Vec3 a,Vec3 b,double max){
  int part=side<0?VintageEntity.LEFT:VintageEntity.RIGHT;
  Vec3 pivot=new Vec3(side*15.25,15.5,-10.25);
  float angle=(float)Math.toRadians(side*65*e.door(part,1));
  Vec3 da=a.subtract(pivot).yRot(-angle),db=b.subtract(pivot).yRot(-angle);
  // Cover frame, glass, inside handle and outside handle; no whole-vehicle hitbox.
  return volume(best,e,part,da,db,new AABB(-4.5,0,-.7,4.5,26.5,18.5),max);
 }
 private static Selection cockpit(Selection best,VintageEntity e,Vec3 a,Vec3 b,double max){
    if(e.multimedia.installed(com.daldon.skiing.multimedia.MultimediaState.Feature.DISPLAY)){
     double d=com.daldon.skiing.multimedia.DisplayGeometry.distance(true,a,b);
     if(d<=max&&(best==null||d<best.distance()))best=new Selection(e,com.daldon.skiing.multimedia.MultimediaParts.DISPLAY,d);
    }
    if(e.multimedia.installed(com.daldon.skiing.multimedia.MultimediaState.Feature.ROOF_TENT))best=volume(best,e,com.daldon.skiing.multimedia.MultimediaParts.TENT_DEPLOY,a,b,new AABB(-1.28,21.75,-8.53,-.12,22.2,-7.37),max);
    best=volume(best,e,HORN,a,b,new AABB(-7.5,19.5,-6.2,-5.5,21.5,-5.0),max);
    best=volume(best,e,IGNITION,a,b,new AABB(-3.25,18.7,-8,-1,21,-4.8),max);
    for(int i=0;i<5;i++){double x=-4.5+i*3;
     best=volume(best,e,SWITCH_1+i,a,b,new AABB(x-1,38.0,-10,x+1,42,-7),max);
    }
    best=volume(best,e,TOW_BUTTON,a,b,new AABB(-.75,17.35,-2.75,.75,18,-1.25),max);
    best=volume(best,e,CABIN_LIGHT,a,b,new AABB(-1.6,41.35,2.1,1.6,42,3.95),max);
    best=volume(best,e,VehicleCabin.RADIO,a,b,new AABB(-1.5,18.75,-7.7,2,20.5,-6.4),max);
    best=volume(best,e,VehicleCabin.GLOVE,a,b,new AABB(3.2,18.4,-7.7,10.8,20.7,-6.65),max);
  return best;
 }
 private static boolean throughOpenDoor(VintageEntity e,Vec3 from,Vec3 to){
  int side=from.x<0?-1:1,bit=side<0?VintageEntity.LEFT:VintageEntity.RIGHT;
  if(!e.open(bit)||Math.abs(from.x)<12)return false;
  double x=side*15.25;
  AABB doorway=new AABB(x-1.5,15,-10.5,x+1.5,42,8.3);
  return doorway.contains(from)||doorway.clip(from,to).isPresent();
 }
 public static Selection select(Player p){
  if(p.isSpectator())return null;
  if(p.getVehicle() instanceof VintageEntity truck){
   // Use the same animated hinge geometry for people inside and outside.
   double reach=3.35;Vec3 eye=p.getEyePosition(),end=eye.add(p.getViewVector(1).scale(reach));
   Vec3 a=model(truck,eye),b=model(truck,end);Selection best=null;
   best=cockpit(best,truck,a,b,reach);
   for(int side:new int[]{-1,1})best=door(best,truck,side,a,b,reach);
   return best;
  }
  if(p.isPassenger())return null;
  double reach=p.isCreative()?5:4.5;Vec3 a=p.getEyePosition(),b=a.add(p.getViewVector(1).scale(reach));var level=p.level();
  var hit=level.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
  double max=hit.getType()==HitResult.Type.MISS?reach:a.distanceTo(hit.getLocation());AABB search=new AABB(a,b).inflate(7);
  for(Entity e:level.getEntities(p,search,q->q.isPickable()&&!q.isSpectator()&&!(q instanceof VintageEntity))){
   var x=e.getBoundingBox().clip(a,b);if(x.isPresent())max=Math.min(max,a.distanceTo(x.get()));
  }
  Selection best=null;
  for(VintageEntity e:level.getEntitiesOfClass(VintageEntity.class,search,q->!q.isRemoved())){
   Vec3 from=model(e,a),to=model(e,b);
   // Mounts and accessory geometry use the supplied 4x model coordinates.
   // The tool can target the actual fitted hardware rather than the chassis.
   if(e.hasEquipment(VintageEquipment.RACK))best=volume(best,e,VintageEquipment.RACK.part,from,to,new AABB(-12.2,43.65,-8.7,12.2,51,22.7),max);
   if(e.hasEquipment(VintageEquipment.ROOF_LIGHTS))best=volume(best,e,VintageEquipment.ROOF_LIGHTS.part,from,to,new AABB(-11.2,43.65,-12.4,11.2,48,-9),max);
   if(e.hasEquipment(VintageEquipment.REAR_FLOODLIGHT))best=volume(best,e,VintageEquipment.REAR_FLOODLIGHT.part,from,to,new AABB(-3,43.65,23,3,49,26),max);
   if(e.hasEquipment(VintageEquipment.ROOF_BEACON))best=volume(best,e,VintageEquipment.ROOF_BEACON.part,from,to,com.daldon.skiing.multimedia.BeaconMount.sourceBox(e),max);
   if(e.hasEquipment(VintageEquipment.PLOW))best=volume(best,e,VintageEquipment.PLOW.part,from,to,new AABB(-27.3,.15,-40.3,27.3,12,-31.2),max);

   for(int side:new int[]{-1,1})best=door(best,e,side,from,to,max);
   Vec3 hinge=new Vec3(13.25,16,27.25);
   float angle=(float)Math.toRadians(95*e.door(VintageEntity.GATE,1));
   best=volume(best,e,VintageEntity.GATE,from.subtract(hinge).yRot(-angle),to.subtract(hinge).yRot(-angle),new AABB(-28,-1,-1,1,25,7.5),max);
   best=volume(best,e,BED,from,to,new AABB(-12,15,16,12,39,27.4),max);
   // Only the real door aperture exposes cabin controls and individual seats.
   if(Math.abs(e.speed())<.05&&throughOpenDoor(e,from,to)){
    best=cockpit(best,e,from,to,max);
   best=volume(best,e,VehicleCabin.SEAT_FIRST,from,to,new AABB(-11.6,14,-1.7,-1.1,28,5.6),max);
   best=volume(best,e,VehicleCabin.SEAT_FIRST+1,from,to,new AABB(1.1,14,-1.7,11.6,28,5.6),max);
   best=volume(best,e,VehicleCabin.SEAT_FIRST+2,from,to,new AABB(-11.6,14,8,-1.1,28,15.4),max);
   best=volume(best,e,VehicleCabin.SEAT_FIRST+3,from,to,new AABB(1.1,14,8,11.6,28,15.4),max);
   }
   if((!p.getMainHandItem().isEmpty()||p.isShiftKeyDown())&&(best==null||best.entity()!=e))best=volume(best,e,BODY,from,to,new AABB(-15,7,-29,15,43.75,27),max);
  }
  return best;
 }
}
