package com.daldon.skiing.multimedia;
import com.daldon.skiing.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.core.Direction;
import java.util.*;
/** Low, model-sized chassis solids; individual walls, not an opaque whole-car cube. */
public final class VehicleBodyCollision {
 private static final List<VoxelShape> PICKUP=List.of(Shapes.box(-1.0,.29,-2.14,1.0,.98,2.1),Shapes.box(-1.0,.98,1.0,1.0,1.38,2.1),Shapes.box(-.98,.98,-2.12,.98,1.16,-.71),Shapes.box(-1.08,.04,-1.45,-.66,.72,-.63),Shapes.box(.66,.04,-1.45,1.08,.72,-.63),Shapes.box(-1.08,.04,.64,-.66,.72,1.51),Shapes.box(.66,.04,.64,1.08,.72,1.51));
 private static final List<VoxelShape> JEEP=List.of(Shapes.box(-.93,.24,-1.83,.93,.95,1.83),Shapes.box(-.91,.95,.79,.91,1.30,1.82),Shapes.box(-1.01,.03,-1.44,-.64,.72,-.63),Shapes.box(.64,.03,-1.44,1.01,.72,-.63),Shapes.box(-1.01,.03,.56,-.64,.72,1.43),Shapes.box(.64,.03,.56,1.01,.72,1.43));
 private static final List<VoxelShape> SLED=List.of(Shapes.box(-.56,.04,-1.64,.56,.67,1.63),Shapes.box(-.44,.65,-.3,.44,1.03,1.21),Shapes.box(-.69,.035,.43,-.37,.28,1.78),Shapes.box(.37,.035,.43,.69,.28,1.78));
 private static final List<VoxelShape> CARRIER=List.of(Shapes.box(-.84,.12,-1.79,.84,.59,2.30));
 private static final List<VoxelShape> TRAILER=List.of(Shapes.box(-.82,.12,-1.1,.82,.62,1.27));
 // The cab roof, glass and closed doors are separate physical panels, allowing normal seat access.
 private static List<VoxelShape> body(Entity v){
  if(v instanceof FrostlineEntity f){List<VoxelShape> a=new ArrayList<>();a.add(Shapes.box(-1.22,.31,-FrostlineGeometry.REAR,1.22,1.35,FrostlineGeometry.FRONT));a.add(Shapes.box(-1.16,1.05,-2.42,1.15,2.46,.304));a.add(Shapes.box(-1.108,3.02,.45,1.108,3.207,2.31));a.add(Shapes.box(-1.02,1.35,2.14,1.02,3.02,2.31));a.add(Shapes.box(-1.02,1.35,.45,1.02,3.02,.53));if(!f.flag(FrostlineEntity.LEFT))a.add(Shapes.box(.99,1.35,.90,1.12,3.04,2.06));if(!f.flag(FrostlineEntity.RIGHT))a.add(Shapes.box(-1.12,1.35,.90,-.99,3.04,2.06));for(double z:FrostlineGeometry.WHEEL_Z){a.add(Shapes.box(-1.35,.014,z-.60,-.91,1.212,z+.60));a.add(Shapes.box(.91,.014,z-.60,1.35,1.212,z+.60));}if(f.flag(FrostlineEntity.PLOW))a.add(Shapes.box(-2.51,.01,2.94,2.51,1.47,3.51));return a;}
  if(v instanceof PickupEntity p){List<VoxelShape> shapes=new ArrayList<>(PICKUP);shapes.add(Shapes.box(-.92,2.32,-.61,.92,2.47,.84));shapes.add(Shapes.box(-.88,1.39,.76,.88,2.32,.83));shapes.add(Shapes.box(-.88,1.40,-.62,.88,2.32,-.54));
   if(!p.open(1))shapes.add(Shapes.box(.86,.87,-.50,1.01,2.33,.74));if(!p.open(2))shapes.add(Shapes.box(-1.01,.87,-.50,-.86,2.33,.74));
   if(!MultimediaState.of(p).installed(MultimediaState.Feature.CAMPER)){shapes.add(Shapes.box(-.99,1.04,-2.05,-.82,1.40,-.60));shapes.add(Shapes.box(.82,1.04,-2.05,.99,1.40,-.60));if(!p.open(4))shapes.add(Shapes.box(-.84,1.04,-2.13,.84,1.42,-2.02));}return shapes;}
  if(v instanceof VintageEntity p){List<VoxelShape> shapes=new ArrayList<>(JEEP);shapes.add(Shapes.box(-.92,2.55,-1.62,.92,2.73,.79));shapes.add(Shapes.box(-.84,1.45,.66,.84,2.57,.79));shapes.add(Shapes.box(-.93,1.0,-1.57,-.82,2.54,-.48));shapes.add(Shapes.box(.82,1.0,-1.57,.93,2.54,-.48));
   if(!p.open(1))shapes.add(Shapes.box(.83,1.0,-.47,.96,2.60,.65));if(!p.open(2))shapes.add(Shapes.box(-.96,1.0,-.47,-.83,2.60,.65));if(!p.open(4))shapes.add(Shapes.box(-.82,1.02,-1.71,.82,2.45,-1.6));return shapes;}
  return v instanceof SnowmobileEntity?SLED:v instanceof SnowTrailer t?t.carrier()?CARRIER:TRAILER:List.of();}
 private static boolean vehicle(Entity e){return e instanceof FrostlineEntity||e instanceof PickupEntity||e instanceof VintageEntity||e instanceof SnowmobileEntity||e instanceof SnowTrailer;}
 private static double height(Entity e){return e instanceof PickupEntity p?p.height(1):e instanceof VintageEntity v?v.height(1):e instanceof SnowmobileEntity s?s.terrainHeight(1):0;}
 public static Vec3 move(LivingEntity p,Vec3 motion){if(p.isPassenger()||p.isSpectator()||p instanceof Player player&&player.getAbilities().flying)return motion;
  for(Entity e:p.level().getEntities(p,p.getBoundingBox().expandTowards(motion).inflate(4.5),VehicleBodyCollision::vehicle)){if(p==e||e.hasPassenger(p))continue;Vec3 a=p.position().subtract(e.position().add(0,height(e),0)).yRot((float)Math.toRadians(e.getYRot())),d=motion.yRot((float)Math.toRadians(e.getYRot()));double w=p.getBbWidth()/2;AABB box=new AABB(a.x-w,a.y,a.z-w,a.x+w,a.y+p.getBbHeight(),a.z+w);List<VoxelShape> shapes=body(e);double y=Shapes.collide(Direction.Axis.Y,box,shapes,d.y);box=box.move(0,y,0);double x=Shapes.collide(Direction.Axis.X,box,shapes,d.x);box=box.move(x,0,0);double z=Shapes.collide(Direction.Axis.Z,box,shapes,d.z);motion=resolved(motion,d,new Vec3(x,y,z),(float)-Math.toRadians(e.getYRot()));}
  return motion;
 }
 public static void impacts(Entity car,Vec3 before,Player driver){if(car.level().isClientSide||car.isPassenger())return;Vec3 delta=car.position().subtract(before);double speed=delta.horizontalDistance();if(speed<.035)return;double half=car instanceof FrostlineEntity f&&f.flag(FrostlineEntity.PLOW)?2.5:car instanceof FrostlineEntity?FrostlineGeometry.BODY_HALF:car instanceof SnowmobileEntity?.78:1.15,front=car instanceof FrostlineEntity f&&f.flag(FrostlineEntity.PLOW)?3.51:car instanceof FrostlineEntity?FrostlineGeometry.FRONT:car instanceof SnowmobileEntity?1.8:2.18,back=car instanceof FrostlineEntity?FrostlineGeometry.REAR:car instanceof SnowmobileEntity?1.65:2.10;
  for(Mob mob:car.level().getEntitiesOfClass(Mob.class,new AABB(before,car.position()).inflate(car instanceof FrostlineEntity?4.6:3.0,1.8,car instanceof FrostlineEntity?4.6:3.0),m->m.isAlive()&&!m.isPassenger()&&!(m instanceof TamableAnimal t&&driver!=null&&t.isOwnedBy(driver)))){
   Vec3 local=mob.position().subtract(car.position()).yRot((float)Math.toRadians(car.getYRot()));double r=mob.getBbWidth()/2;if(Math.abs(local.x)>half+r||local.z>front+r+speed||local.z<-back-r-speed||local.y>1.3||local.y+mob.getBbHeight()<.1)continue;
   Vec3 outward=mob.position().subtract(car.position());if(outward.horizontalDistanceSqr()<.001)outward=delta;outward=new Vec3(outward.x,0,outward.z).normalize();
   if(speed>.11){float damage=(float)Math.min(14,2+speed*10);if(mob.hurt(driver==null?car.damageSources().generic():car.damageSources().playerAttack(driver),damage))mob.setDeltaMovement(mob.getDeltaMovement().add(outward.scale(Math.min(1.05,.28+speed))).add(0,.18,0));}
   // Push even at crawling speed rather than leave a mob embedded in the chassis.
   mob.setDeltaMovement(mob.getDeltaMovement().add(outward.scale(Math.min(.56,.12+speed))).add(0,.08,0));mob.hasImpulse=true;
   // Resolve any remaining overlap before the next tick, without pushing through world blocks.
   double sideGap=half+r-Math.abs(local.x),foreGap=front+r-local.z,aftGap=local.z+back+r;if(sideGap>0&&foreGap>0&&aftGap>0){Vec3 exit=sideGap<=Math.min(foreGap,aftGap)?new Vec3(Math.copySign(sideGap+.03,local.x==0?1:local.x),0,0):foreGap<aftGap?new Vec3(0,0,foreGap+.03):new Vec3(0,0,-aftGap-.03);mob.move(MoverType.SELF,exit.yRot((float)-Math.toRadians(car.getYRot())));}
  }
 }
 /** Avoid floating point yaw-roundtrip drift being interpreted as horizontal collision. */
 public static Vec3 resolved(Vec3 original,Vec3 local,Vec3 clipped,float inverseYaw){
  boolean horizontal=Math.abs(local.x-clipped.x)>1e-7||Math.abs(local.z-clipped.z)>1e-7;
  if(!horizontal)return Math.abs(local.y-clipped.y)<=1e-7?original:new Vec3(original.x,clipped.y,original.z);
  return clipped.yRot(inverseYaw);
 }
 private VehicleBodyCollision(){}
}
