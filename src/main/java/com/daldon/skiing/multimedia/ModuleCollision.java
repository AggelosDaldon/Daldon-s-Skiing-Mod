package com.daldon.skiing.multimedia;
import com.daldon.skiing.*;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import java.util.*;
/** Model-local collision without fake world blocks. AABB volumes are calculated once from V3 export. */
public final class ModuleCollision {
 public static Vec3 local(Entity car,Vec3 p){Vec3 v=p.subtract(car.position().add(0,height(car),0)).yRot((float)Math.toRadians(car.getYRot()));return new Vec3(-v.x*16,v.y*16,-v.z*16);}
 public static Vec3 pickLocal(Entity car,Vec3 p){
  float pitch=car instanceof PickupEntity q?q.pitch(1):car instanceof VintageEntity q?q.pitch(1):0;
  float roll=car instanceof PickupEntity q?q.roll(1):car instanceof VintageEntity q?q.roll(1):0;
  Vec3 v=p.subtract(car.position().add(0,height(car),0)).yRot((float)Math.toRadians(car.getYRot())).xRot((float)-Math.toRadians(pitch)).zRot((float)-Math.toRadians(roll));
  return new Vec3(-v.x*16,v.y*16,-v.z*16);
 }
 public static Vec3 world(Entity car,Vec3 p){return car.position().add(0,height(car),0).add(new Vec3(-p.x/16,p.y/16,-p.z/16).yRot((float)-Math.toRadians(car.getYRot())));}
 private static float height(Entity e){return e instanceof PickupEntity p?p.height(1):e instanceof VintageEntity v?v.height(1):0;}
 public static boolean inside(Entity car,Player p,boolean tent){return insidePoint(car,p.position(),tent);}
 public static boolean insidePoint(Entity car,Vec3 pos,boolean tent){var s=MultimediaState.of(car);if(s==null)return false;Vec3 a=local(car,pos);if(tent){if(!s.tentDeployed())return false;return car instanceof PickupEntity?a.x>-15.8&&a.x<50.5&&a.y>=39.7&&a.y<76&&a.z>-9.4&&a.z<20:a.x>-13&&a.x<40&&a.y>=44&&a.y<80&&a.z>-9&&a.z<22;}return s.installed(MultimediaState.Feature.CAMPER)&&a.x>-18.3&&a.x<18.5&&a.y>=23.4&&a.y<57.5&&a.z>-7&&a.z<43;}
 public static boolean anyInside(Entity e,boolean tent){return !e.level().getEntitiesOfClass(Player.class,e.getBoundingBox().inflate(5),p->!p.isSpectator()&&(inside(e,p,tent)||tent&&MultimediaState.of(e).tentDeployed()&&TentAccess.of(e instanceof PickupEntity).near(local(e,p.position()),p.getBbWidth()*8)||ShelterPassenger.of(p)!=null&&ShelterPassenger.of(p).belongs(e)&&ShelterPassenger.of(p).tent()==tent)).isEmpty();}
 public static List<ModuleGeometry.Part> parts(Entity e){var s=MultimediaState.of(e);if(s==null)return List.of();if(s.installed(MultimediaState.Feature.CAMPER))return ModuleGeometry.CAMPER_SOLID;if(s.installed(MultimediaState.Feature.ROOF_TENT)){if(e instanceof PickupEntity)return s.tentDeployed()?(s.flag(MultimediaState.TENT_DOOR)?ModuleGeometry.PICKUP_TENT_OPEN_SOLID:ModuleGeometry.PICKUP_TENT_SOLID):ModuleGeometry.PICKUP_TRAVEL_SOLID;return s.tentDeployed()?(s.flag(MultimediaState.TENT_DOOR)?ModuleGeometry.JEEP_TENT_OPEN_SOLID:ModuleGeometry.JEEP_TENT_SOLID):ModuleGeometry.JEEP_TRAVEL_SOLID;}return List.of();}
 private static boolean solid(MultimediaState s,String n){return switch(n){case "tent_entry_door"->!s.flag(MultimediaState.TENT_DOOR);case "camper_entry_door"->true;case "camper_side_steps_deployed"->s.flag(MultimediaState.CAMPER_STEPS);default->true;};}
 // Use local blocks (not model units) for VoxelShape operations; Minecraft handles all other world collisions.
 private static AABB scale(AABB a,double f){return new AABB(a.minX*f,a.minY*f,a.minZ*f,a.maxX*f,a.maxY*f,a.maxZ*f);}
 private static List<VoxelShape> localShapes(Entity car,AABB area){ArrayList<VoxelShape> out=new ArrayList<>();var s=MultimediaState.of(car);for(var p:parts(car)){if(!solid(s,p.group()))continue;AABB model=p.box();if(p.group().equals("camper_entry_door")&&s.flag(MultimediaState.CAMPER_DOOR))model=openCamperDoor(model);AABB b=scale(model,1/16.);if(b.intersects(area)&&b.getXsize()>.001&&b.getYsize()>.001&&b.getZsize()>.001)out.add(Shapes.box(b.minX,b.minY,b.minZ,b.maxX,b.maxY,b.maxZ));}return out;}
 /** Continuous inner boundary prevents thin-wall overlap from bypassing the normal shape sweep. */
 public static Vec3 confineTent(Entity car,Vec3 q,Vec3 d,double r,double h,boolean door){
  boolean pickup=car instanceof PickupEntity;var entry=TentAccess.of(pickup);
  double minX=(pickup?-16:-12.7)/16,maxX=entry.edge()/16,minZ=(pickup?-9.25:-8.7)/16,maxZ=(pickup?19.85:21.8)/16,floor=entry.floor()/16;
  if(q.x<minX-.03||q.x>maxX+.03||q.z<minZ-.03||q.z>maxZ+.03||q.y<floor-.08||q.y>floor+2.25)return d;
  double x=q.x+d.x,z=q.z+d.z;boolean exit=door&&q.y>=floor-.05&&q.y+h<=floor+1.88&&q.z-r>=entry.minZ()/16-.025&&q.z+r<=entry.maxZ()/16+.025&&z-r>=entry.minZ()/16-.025&&z+r<=entry.maxZ()/16+.025;
  x=Math.max(minX+r,exit?x:Math.min(maxX-r,x));z=Math.max(minZ+r,Math.min(maxZ-r,z));
  return new Vec3(x-q.x,d.y,z-q.z);
 }
 public static boolean sheltered(Entity car,Vec3 pos){return insidePoint(car,pos,true)||insidePoint(car,pos,false);}
 public static int shelterRoof(Entity car,int x,int z,int terrain){var s=MultimediaState.of(car);if(s==null)return terrain;Vec3 a=local(car,new Vec3(x+.5,car.getY(),z+.5));boolean pickup=car instanceof PickupEntity;
  if(s.tentDeployed()&&a.x>=(pickup?-16:-12.7)&&a.x<=TentAccess.of(pickup).edge()&&a.z>=(pickup?-9.25:-8.7)&&a.z<=(pickup?19.85:21.8))return Math.max(terrain,(int)Math.ceil(world(car,new Vec3(a.x,pickup?77.3:81.5,a.z)).y));
  if(s.installed(MultimediaState.Feature.CAMPER)&&a.x>=-19&&a.x<=19&&a.z>=-7&&a.z<=43)return Math.max(terrain,(int)Math.ceil(world(car,new Vec3(a.x,59,a.z)).y));return terrain;
 }
 private static AABB openCamperDoor(AABB b){
  // The door's hinge is the supplied source pivot (19,24,27.5); rotate 90 degrees around Y.
  return new AABB(19+(b.minZ-27.5),b.minY,27.5-(b.maxX-19),19+(b.maxZ-27.5),b.maxY,27.5-(b.minX-19));
 }
 private static Vec3 slide(AABB a,List<VoxelShape> walls,Vec3 d){double y=Shapes.collide(Direction.Axis.Y,a,walls,d.y);a=a.move(0,y,0);double x=Shapes.collide(Direction.Axis.X,a,walls,d.x);a=a.move(x,0,0);double z=Shapes.collide(Direction.Axis.Z,a,walls,d.z);return new Vec3(x,y,z);}
 public static Vec3 move(net.minecraft.world.entity.LivingEntity p,Vec3 motion){if(!MultimediaState.SHELTERS_ENABLED)return motion;if(p.isPassenger()||p.isSpectator()||motion.lengthSqr()<1e-10)return motion;
  for(Entity e:p.level().getEntities(p,p.getBoundingBox().expandTowards(motion).inflate(5),q->q instanceof PickupEntity||q instanceof VintageEntity)){
   if(parts(e).isEmpty())continue;Vec3 q=local(e,p.position()).scale(1/16.),t=motion.yRot((float)Math.toRadians(e.getYRot()));Vec3 d=new Vec3(-t.x,t.y,-t.z);double r=p.getBbWidth()/2,h=p.getBbHeight();var state=MultimediaState.of(e);if(p instanceof Player&&state.tentDeployed())d=TentAccess.of(e instanceof PickupEntity).assist(q.scale(16),d,r*16,state.flag(MultimediaState.TENT_DOOR));AABB a=new AABB(q.x-r,q.y,q.z-r,q.x+r,q.y+h,q.z+r);
   List<VoxelShape> walls=localShapes(e,a.expandTowards(d).inflate(.65));Vec3 v=slide(a,walls,d);
   if(p.onGround()&&v.horizontalDistanceSqr()+1e-7<d.horizontalDistanceSqr()){
    double step=Shapes.collide(Direction.Axis.Y,a,walls,.6);if(step>.05){Vec3 stepped=slide(a.move(0,step,0),walls,new Vec3(d.x,0,d.z));AABB moved=a.move(stepped.x,step,stepped.z);double down=Shapes.collide(Direction.Axis.Y,moved,walls,-step+Math.min(0,d.y));if(stepped.horizontalDistanceSqr()>v.horizontalDistanceSqr()+1e-7)v=new Vec3(stepped.x,step+down,stepped.z);}
   }
   if(state.tentDeployed())v=confineTent(e,q,v,r,h,state.flag(MultimediaState.TENT_DOOR));
   motion=new Vec3(-v.x,v.y,-v.z).yRot((float)-Math.toRadians(e.getYRot()));
  }return motion;
 }
 public static boolean climb(Player p){if(p.isPassenger()||p.isSpectator())return false;for(Entity e:p.level().getEntities(p,p.getBoundingBox().inflate(4),q->q instanceof PickupEntity||q instanceof VintageEntity)){
  var s=MultimediaState.of(e);Vec3 pos=local(e,p.position());List<ModuleGeometry.Part> pick=s.installed(MultimediaState.Feature.CAMPER)?ModuleGeometry.CAMPER_PICK:e instanceof PickupEntity?ModuleGeometry.PICKUP_TENT_PICK:ModuleGeometry.JEEP_TENT_PICK;
  if(s.tentDeployed()&&TentAccess.of(e instanceof PickupEntity).near(pos,p.getBbWidth()*8))return true;
  if(s.installed(MultimediaState.Feature.CAMPER)&&(near(pick,"camper_loft_access",pos)||s.flag(MultimediaState.CAMPER_LADDER)&&(near(pick,"camper_roof_ladder_upper",pos)||near(pick,"camper_roof_ladder_deployed",pos))))return true;
 }return false;}
 private static boolean near(List<ModuleGeometry.Part> parts,String g,Vec3 p){AABB b=ModuleGeometry.group(parts,g);return b!=null&&b.inflate(4.5,2,4.5).contains(p.add(0,5,0));}
 private ModuleCollision(){}
}
