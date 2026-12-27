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
 private static Selection pick(Selection best,FrostlineEntity e,Vec3 a,Vec3 b,double max,boolean inside){
  for(int side:new int[]{-1,1}){int part=side<0?FrostlineEntity.LEFT:FrostlineEntity.RIGHT;Vec3 hinge=new Vec3(side*19.22,25,-37.36);float angle=(float)Math.toRadians(side*70*e.door(part,1));
   best=box(best,e,part,a.subtract(hinge).yRot(-angle),b.subtract(hinge).yRot(-angle),new AABB(-1.5,-1,-1,1.5,28,21.5),max);}
  int side=a.x<0?-1:1;double x=side*19.22;int bit=side<0?FrostlineEntity.LEFT:FrostlineEntity.RIGHT;
  boolean aperture=e.flag(bit)&&Math.abs(a.x)>17&&new AABB(x-1.4,24,-37.5,x+1.4,52,-16).clip(a,b).isPresent();
  if(!inside&&(!aperture||Math.abs(e.speed())>.05))return best;
  best=box(best,e,FrostlineEntity.IGNITION,a,b,new AABB(-1.3,31,-24,1.3,35.8,-20.4),max);
  for(int i=0;i<4;i++){double sx=-2+i*1.33333;best=box(best,e,FrostlineEntity.SWITCH_FIRST+i,a,b,new AABB(sx-.62,30.5,-29.3,sx+.62,33.6,-26.3),max);}
  best=box(best,e,FrostlineEntity.HORN,a,b,new AABB(-10.2,37,-33.5,-7,40.2,-30.7),max);
  if(!inside)for(int i=0;i<2;i++){double sx=i==0?-8.6:8.6;best=box(best,e,FrostlineEntity.SEAT_FIRST+i,a,b,new AABB(sx-6,26,-27,sx+6,44,-14),max);}
  return best;
 }
 public static Selection select(Player p){
  if(p.isSpectator())return null;double reach=p.getVehicle() instanceof FrostlineEntity?3.5:p.isCreative()?5:4.5;
  Vec3 a=p.getEyePosition(),b=a.add(p.getViewVector(1).scale(reach));
  if(p.getVehicle() instanceof FrostlineEntity e)return pick(null,e,model(e,a),model(e,b),reach,true);
  if(p.isPassenger())return null;
  var hit=p.level().clip(new ClipContext(a,b,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));double max=hit.getType()==HitResult.Type.MISS?reach:a.distanceTo(hit.getLocation());
  Selection best=null;for(FrostlineEntity e:p.level().getEntitiesOfClass(FrostlineEntity.class,new AABB(a,b).inflate(5),q->!q.isRemoved()))best=pick(best,e,model(e,a),model(e,b),max,false);return best;
 }
}
