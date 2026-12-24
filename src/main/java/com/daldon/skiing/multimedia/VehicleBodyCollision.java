package com.daldon.skiing.multimedia;
import com.daldon.skiing.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.TamableAnimal;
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
 private static List<VoxelShape> body(Entity v){return v instanceof PickupEntity?PICKUP:v instanceof VintageEntity?JEEP:v instanceof SnowmobileEntity?SLED:v instanceof SnowTrailer t?t.carrier()?CARRIER:TRAILER:List.of();}
 private static boolean vehicle(Entity e){return e instanceof PickupEntity||e instanceof VintageEntity||e instanceof SnowmobileEntity||e instanceof SnowTrailer;}
 private static double height(Entity e){return e instanceof PickupEntity p?p.height(1):e instanceof VintageEntity v?v.height(1):e instanceof SnowmobileEntity s?s.terrainHeight(1):0;}
 public static Vec3 move(LivingEntity p,Vec3 motion){if(p.isPassenger()||p.isSpectator()||p instanceof Player player&&player.getAbilities().flying)return motion;
  for(Entity e:p.level().getEntities(p,p.getBoundingBox().expandTowards(motion).inflate(3),VehicleBodyCollision::vehicle)){if(p==e||e.hasPassenger(p))continue;Vec3 a=p.position().subtract(e.position().add(0,height(e),0)).yRot((float)Math.toRadians(e.getYRot())),d=motion.yRot((float)Math.toRadians(e.getYRot()));double w=p.getBbWidth()/2;AABB box=new AABB(a.x-w,a.y,a.z-w,a.x+w,a.y+p.getBbHeight(),a.z+w);List<VoxelShape> shapes=body(e);double y=Shapes.collide(Direction.Axis.Y,box,shapes,d.y);box=box.move(0,y,0);double x=Shapes.collide(Direction.Axis.X,box,shapes,d.x);box=box.move(x,0,0);double z=Shapes.collide(Direction.Axis.Z,box,shapes,d.z);motion=new Vec3(x,y,z).yRot((float)-Math.toRadians(e.getYRot()));}
  return motion;
 }
 public static void impacts(Entity car,Vec3 before,Player driver){if(car.level().isClientSide||car.isPassenger())return;Vec3 delta=car.position().subtract(before);double speed=delta.horizontalDistance();if(speed<.035)return;double half=car instanceof SnowmobileEntity?.78:1.15,front=car instanceof SnowmobileEntity?1.8:2.18,back=car instanceof SnowmobileEntity?1.65:2.10;
  for(Mob mob:car.level().getEntitiesOfClass(Mob.class,new AABB(before,car.position()).inflate(3.0,1.8,3.0),m->m.isAlive()&&!m.isPassenger()&&!(m instanceof TamableAnimal t&&driver!=null&&t.isOwnedBy(driver)))){
   Vec3 local=mob.position().subtract(car.position()).yRot((float)Math.toRadians(car.getYRot()));double r=mob.getBbWidth()/2;if(Math.abs(local.x)>half+r||local.z>front+r+speed||local.z<-back-r-speed||local.y>1.3||local.y+mob.getBbHeight()<.1)continue;
   Vec3 outward=mob.position().subtract(car.position());if(outward.horizontalDistanceSqr()<.001)outward=delta;outward=new Vec3(outward.x,0,outward.z).normalize();
   if(speed>.11){float damage=(float)Math.min(14,2+speed*10);if(mob.hurt(driver==null?car.damageSources().generic():car.damageSources().playerAttack(driver),damage))mob.setDeltaMovement(mob.getDeltaMovement().add(outward.scale(Math.min(1.05,.28+speed))).add(0,.18,0));}
   // Push even at crawling speed rather than leave a mob embedded in the chassis.
   mob.setDeltaMovement(mob.getDeltaMovement().add(outward.scale(Math.min(.56,.12+speed))).add(0,.08,0));mob.hasImpulse=true;
  }
 }
 private VehicleBodyCollision(){}
}
