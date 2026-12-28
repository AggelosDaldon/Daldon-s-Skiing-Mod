package com.daldon.skiing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

public final class FrostlinePicking {
 public record Selection(FrostlineEntity entity,int part,double distance){}
 private static Vec3 model(FrostlineEntity e,Vec3 p){Vec3 v=p.subtract(e.position()).yRot((float)Math.toRadians(e.getYRot()));return new Vec3(-v.x*16,v.y*16,-v.z*16);}
 private static Selection box(Selection old,FrostlineEntity e,int part,Vec3 a,Vec3 b,AABB bounds,double max){
  double d=(bounds.contains(a)?0:bounds.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY))/16;
  return d<=max&&(old==null||d<old.distance)?new Selection(e,part,d):old;
 }
 /** Exact V3 model-space picking, used on both client and authoritative server. */
 public static Selection selectLocal(Selection best,FrostlineEntity e,Vec3 a,Vec3 b,double max,boolean inside){
  for(int side:new int[]{-1,1}){
   int part=side<0?FrostlineEntity.LEFT:FrostlineEntity.RIGHT;Vec3 hinge=FrostlineGeometry.hinge(side);float angle=(float)Math.toRadians(side*70*e.door(part,1));
   best=box(best,e,part,a.subtract(hinge).yRot(-angle),b.subtract(hinge).yRot(-angle),new AABB(-1.6,-.65,-.65,1.6,27.1,18.75),max);
  }
  if(!inside&&Math.abs(e.speed())<.05){
   Vec3 h=FrostlineGeometry.HOPPER_HINGE;
   best=box(best,e,FrostlineEntity.HOPPER_LID,FrostlineGeometry.inverseZ(a.subtract(h),80*e.hopper(1)),FrostlineGeometry.inverseZ(b.subtract(h),80*e.hopper(1)),new AABB(-.8,-.25,-21.9,37.0,2.5,22.0),max);
  }
  int side=a.x<0?-1:1;double x=side*16.9136;int bit=side<0?FrostlineEntity.LEFT:FrostlineEntity.RIGHT;
  boolean aperture=e.flag(bit)&&Math.abs(a.x)>15.8&&new AABB(x-1.20,21.5,-33.5,x+1.20,48.7,-14.2).clip(a,b).isPresent();
  if(!inside&&(!aperture||Math.abs(e.speed())>.05))return best;
  Vec3 key=FrostlineGeometry.KEY;
  best=box(best,e,FrostlineEntity.IGNITION,FrostlineGeometry.inverseZ(a.subtract(key),65*e.ignition(1)),FrostlineGeometry.inverseZ(b.subtract(key),65*e.ignition(1)),FrostlineGeometry.keyBox(),max);
  for(int i=0;i<4;i++)best=box(best,e,FrostlineEntity.SWITCH_FIRST+i,a,b,FrostlineGeometry.switchBox(i),max);
  best=box(best,e,FrostlineEntity.HORN,a,b,FrostlineGeometry.hornBox(),max);
  if(!inside)for(int i=0;i<2;i++){double sx=i==0?-7.568:7.568;best=box(best,e,FrostlineEntity.SEAT_FIRST+i,a,b,new AABB(sx-4.8,23.5,-26.5,sx+4.8,39.0,-15.1),max);}
  return best;
 }
 public static Selection select(Player p){
  if(p.isSpectator())return null;double reach=p.getVehicle() instanceof FrostlineEntity?3.5:p.isCreative()?5:4.5;
  Vec3 a=p.getEyePosition(),b=a.add(p.getViewVector(1).scale(reach));
  if(p.getVehicle() instanceof FrostlineEntity e)return selectLocal(null,e,model(e,a),model(e,b),reach,true);
  if(p.isPassenger())return null;
  var hit=p.level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));double max=hit.getType()==HitResult.Type.MISS?reach:a.distanceTo(hit.getLocation());
  Selection best=null;for(FrostlineEntity e:p.level().getEntitiesOfClass(FrostlineEntity.class,new AABB(a,b).inflate(5),q->!q.isRemoved()))best=selectLocal(best,e,model(e,a),model(e,b),max,false);return best;
 }
}
