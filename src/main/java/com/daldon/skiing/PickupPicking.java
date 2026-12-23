package com.daldon.skiing;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
public final class PickupPicking {
 private PickupPicking(){}
 public static final int CABIN=8,BED=16;
 public record Selection(PickupEntity entity,int part,double distance){}
 /** Exact local four-times model grid, including the chassis inclination. */
 private static Vec3 model(PickupEntity e,Vec3 p){
  Vec3 v=p.subtract(e.position().add(0,e.height(1),0)).yRot((float)Math.toRadians(e.getYRot())).xRot((float)-Math.toRadians(e.pitch(1))).zRot((float)-Math.toRadians(e.roll(1)));
  return new Vec3(v.x*64,-v.y*64,-v.z*64);
 }
 private static Selection volume(Selection old,PickupEntity e,int part,Vec3 a,Vec3 b,AABB box,double max){
  double d=(box.contains(a)?0:box.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY))/64;
  if(d>max||old!=null&&d>=old.distance)return old;return new Selection(e,part,d);
 }
 public static Selection select(Player p){
  if(p.isSpectator()||p.isPassenger())return null;
  double reach=p.isCreative()?5:4.5;Vec3 a=p.getEyePosition(),b=a.add(p.getViewVector(1).scale(reach));var level=p.level();
  var hit=level.clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
  double max=hit.getType()==HitResult.Type.MISS?reach:a.distanceTo(hit.getLocation());AABB search=new AABB(a,b).inflate(4);
  for(Entity e:level.getEntities(p,search,q->q.isPickable()&&!q.isSpectator()&&!(q instanceof PickupEntity))){
   var x=e.getBoundingBox().clip(a,b);if(x.isPresent())max=Math.min(max,a.distanceTo(x.get()));
  }
  Selection best=null;
  for(PickupEntity e:level.getEntitiesOfClass(PickupEntity.class,search,q->!q.isRemoved())){
   Vec3 from=model(e,a),to=model(e,b);
   for(int side:new int[]{-1,1}){
    int part=side<0?PickupEntity.LEFT:PickupEntity.RIGHT;
    Vec3 pivot=new Vec3(side*64,-55,-46);
    float angle=(float)Math.toRadians(side*65*e.door(part,1));
    Vec3 da=from.subtract(pivot).yRot(-angle),db=to.subtract(pivot).yRot(-angle);
    best=volume(best,e,part,da,db,new AABB(side<0?-5:-10,-76,-3,side<0?10:5,3,80),max);
   }
   Vec3 hinge=new Vec3(0,-65,134);
   float angle=(float)Math.toRadians(-90*e.door(PickupEntity.GATE,1));
   best=volume(best,e,PickupEntity.GATE,from.subtract(hinge).xRot(angle),to.subtract(hinge).xRot(angle),new AABB(-57,-26,-8,57,3,3),max);
   // Cargo is selectable even with no visible contents. Closed tailgate opens first.
   best=volume(best,e,BED,from,to,new AABB(-62,-116,40,62,-60,131),max);
   // Interior/cushions are behind the actual door geometry, rather than a full side wall.
   best=volume(best,e,CABIN,from,to,new AABB(-53,-123,-47,53,-51,38),max);
   best=volume(best,e,CABIN,from,to,new AABB(-64,-84,-136,64,-39,-53),max);
   best=volume(best,e,CABIN,from,to,new AABB(-64,-59,-135,64,-30,135),max);
  }
  return best;
 }
}
