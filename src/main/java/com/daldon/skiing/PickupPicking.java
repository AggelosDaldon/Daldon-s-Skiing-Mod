package com.daldon.skiing;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
public final class PickupPicking {
 private PickupPicking(){}
 public static final int CABIN=8,BODY=9,BED=16,IGNITION=32,SWITCH_1=33,SWITCH_2=34,SWITCH_3=35,SWITCH_4=36,TOW_BUTTON=37,CABIN_LIGHT=38,HORN=46;
 public static boolean isInteriorDoor(int part){return part==PickupEntity.LEFT||part==PickupEntity.RIGHT;}
 public static boolean isCockpit(int part){return part>=IGNITION&&part<=CABIN_LIGHT||part==HORN||part==VehicleCabin.RADIO||part==VehicleCabin.GLOVE||part==com.daldon.skiing.multimedia.MultimediaParts.DISPLAY||part==com.daldon.skiing.multimedia.MultimediaParts.TENT_DEPLOY;}
 public record Selection(PickupEntity entity,int part,double distance){}
 /** Exact local four-times model grid, including the chassis inclination. */
 private static Vec3 model(PickupEntity e,Vec3 p){
  Vec3 v=p.subtract(e.position().add(0,e.height(1),0)).yRot((float)Math.toRadians(e.getYRot())).xRot((float)-Math.toRadians(e.pitch(1))).zRot((float)-Math.toRadians(e.roll(1)));
  return new Vec3(-v.x*64,-v.y*64,-v.z*64);
 }
 private static Selection volume(Selection old,PickupEntity e,int part,Vec3 a,Vec3 b,AABB box,double max){
  double d=(box.contains(a)?0:box.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY))/64;
  if(d>max||old!=null&&d>=old.distance)return old;return new Selection(e,part,d);
 }
 private static Selection door(Selection best,PickupEntity e,int side,Vec3 a,Vec3 b,double max){
  int part=side<0?PickupEntity.LEFT:PickupEntity.RIGHT;
  Vec3 pivot=new Vec3(side*64,-55,-47);
  float angle=(float)Math.toRadians(side*65*e.door(part,1));
  Vec3 da=a.subtract(pivot).yRot(-angle),db=b.subtract(pivot).yRot(-angle);
  // Cover frame, glass, inside handle and outside handle; no whole-vehicle hitbox.
  return volume(best,e,part,da,db,new AABB(side<0?-5:-10,-94,-3,side<0?10:5,3,80),max);
 }
 private static AABB beaconBox(PickupEntity e){
  AABB b=com.daldon.skiing.multimedia.BeaconMount.sourceBox(e);
  return new AABB(b.minX*4,-b.maxY*4,b.minZ*4,b.maxX*4,-b.minY*4,b.maxZ*4);
 }
 private static Selection cockpit(Selection best,PickupEntity e,Vec3 a,Vec3 b,double max){
    if(e.multimedia.installed(com.daldon.skiing.multimedia.MultimediaState.Feature.DISPLAY)){
     double d=com.daldon.skiing.multimedia.DisplayGeometry.distance(false,new Vec3(a.x/4,-a.y/4,a.z/4),new Vec3(b.x/4,-b.y/4,b.z/4));
     if(d<=max&&(best==null||d<best.distance()))best=new Selection(e,com.daldon.skiing.multimedia.MultimediaParts.DISPLAY,d);
    }
    if(e.multimedia.installed(com.daldon.skiing.multimedia.MultimediaState.Feature.ROOF_TENT))best=volume(best,e,com.daldon.skiing.multimedia.MultimediaParts.TENT_DEPLOY,a,b,new AABB(-5.12,-87.8,-38.92,-.48,-86,-34.28),max);
    best=volume(best,e,HORN,a,b,new AABB(-33,-90,-27,-25,-82,-23),max);
    best=volume(best,e,IGNITION,a,b,new AABB(-18,-83,-37,-9,-74,-25),max);
    for(int i=0;i<4;i++){double x=-18+i*12;
     best=volume(best,e,SWITCH_1+i,a,b,new AABB(x-4,-147,-39,x+4,-137,-27),max);
    }
    best=volume(best,e,TOW_BUTTON,a,b,new AABB(-3,-70,-5,3,-65,2),max);
    best=volume(best,e,CABIN_LIGHT,a,b,new AABB(-6,-151,8,6,-146,16),max);
    best=volume(best,e,VehicleCabin.RADIO,a,b,new AABB(-8.5,-88.5,-35,8.5,-78,-30),max);
    best=volume(best,e,VehicleCabin.GLOVE,a,b,new AABB(14.5,-83,-35,47.5,-73,-31),max);
  return best;
 }
 private static boolean throughOpenDoor(PickupEntity e,Vec3 from,Vec3 to){
  int side=from.x<0?-1:1,bit=side<0?PickupEntity.LEFT:PickupEntity.RIGHT;
  if(!e.open(bit)||Math.abs(from.x)<52)return false;
  double x=side*64;
  AABB doorway=new AABB(x-5,-149,-48,x+5,-53,33);
  return doorway.contains(from)||doorway.clip(from,to).isPresent();
 }
 public static Selection select(Player p){
  if(p.isSpectator())return null;
  if(p.getVehicle() instanceof PickupEntity truck){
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
  double max=hit.getType()==HitResult.Type.MISS?reach:a.distanceTo(hit.getLocation());AABB search=new AABB(a,b).inflate(4);
  for(Entity e:level.getEntities(p,search,q->q.isPickable()&&!q.isSpectator()&&!(q instanceof PickupEntity))){
   var x=e.getBoundingBox().clip(a,b);if(x.isPresent())max=Math.min(max,a.distanceTo(x.get()));
  }
  Selection best=null;
  for(PickupEntity e:level.getEntitiesOfClass(PickupEntity.class,search,q->!q.isRemoved())){
   Vec3 from=model(e,a),to=model(e,b);
   // Mounts and accessory geometry use the supplied 4x model coordinates.
   // The tool can target the actual fitted hardware rather than the chassis.
   if(e.hasEquipment(PickupEquipment.RACK))best=volume(best,e,PickupEquipment.RACK.part,from,to,new AABB(-58,-188,-44,58,-157,45),max);
   if(p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get())){
    if(e.hasEquipment(PickupEquipment.BEACON))best=volume(best,e,PickupEquipment.BEACON.part,from,to,beaconBox(e),max);
    if(e.hasEquipment(PickupEquipment.ROOF_LIGHTS))best=volume(best,e,PickupEquipment.ROOF_LIGHTS.part,from,to,new AABB(-43,-174,-53,43,-151,-30),max);
    if(e.hasEquipment(PickupEquipment.PLOW))best=volume(best,e,PickupEquipment.PLOW.part,from,to,new AABB(-122,-46,-171,122,1,-152),max);
   }
   for(int side:new int[]{-1,1})best=door(best,e,side,from,to,max);
   Vec3 hinge=new Vec3(0,-65,134);
   float angle=(float)Math.toRadians(-90*e.door(PickupEntity.GATE,1));
   best=volume(best,e,PickupEntity.GATE,from.subtract(hinge).xRot(angle),to.subtract(hinge).xRot(angle),new AABB(-57,-26,-8,57,3,3),max);
   // Cargo is selectable even with no visible contents. Closed tailgate opens first.
   best=volume(best,e,BED,from,to,new AABB(-62,-116,40,62,-60,131),max);
   // Only the real door aperture exposes cabin controls and individual seats.
   if(Math.abs(e.speed())<.05&&throughOpenDoor(e,from,to)){
    best=cockpit(best,e,from,to,max);
   best=volume(best,e,VehicleCabin.SEAT_FIRST,from,to,new AABB(-51.5,-106,-8,-6.5,-49,24.5),max);
   best=volume(best,e,VehicleCabin.SEAT_FIRST+1,from,to,new AABB(6.5,-106,-8,51.5,-49,24.5),max);
   }
   if((!p.getMainHandItem().isEmpty()||p.isShiftKeyDown())&&(best==null||best.entity()!=e))best=volume(best,e,BODY,from,to,new AABB(-64,-151,-136,64,-30,132),max);
  }
  return best;
 }
}
