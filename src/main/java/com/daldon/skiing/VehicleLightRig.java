package com.daldon.skiing;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.*;
import java.util.*;

/** Original light rig at the actual pickup/rover lens positions.
 * Server-side vanilla light nodes are limited, occlusion-aware, and never replace terrain.
 * The same emitter description feeds independent client surface lighting. */
public final class VehicleLightRig {
 private VehicleLightRig(){}
 public record Emitter(String key,Vec3 origin,Vec3 direction,float angle,float range,float strength,int rgb,int light){}
 public static boolean upgraded(Entity e){return e instanceof PickupEntity p?p.advancedBulbs():e instanceof VintageEntity v&&v.advancedBulbs();}
 public static boolean active(Entity e){
  return e instanceof PickupEntity p?p.lights()||p.roofLights()||p.beacon()||p.cabinLight()||p.brake()||p.speed()<-.035f:
   e instanceof VintageEntity v&&(v.lights()||v.roofLights()||v.beacon()||v.roofBeacon()||v.cabinLight()||v.brake()||v.speed()<-.035f);
 }
 private record Basis(Vec3 pos,float yaw,float pitch,float roll){
  Vec3 rotate(Vec3 v){return v.zRot((float)Math.toRadians(roll)).xRot((float)Math.toRadians(pitch)).yRot((float)-Math.toRadians(yaw));}
  Emitter put(String key,Vec3 local,Vec3 dir,float angle,float range,float strength,int rgb,int light){
   Vec3 worldDir=rotate(dir).normalize();return new Emitter(key,pos.add(rotate(local)),worldDir,angle,range,strength,rgb,light);
  }
 }
 public static List<Emitter> emitters(Entity e,float part){
  if(!upgraded(e)||!active(e)||e.isRemoved())return List.of();
  boolean jeep=e instanceof VintageEntity;PickupEntity p=jeep?null:(PickupEntity)e;VintageEntity j=jeep?(VintageEntity)e:null;
  float yaw=e.level().isClientSide?Mth.rotLerp(part,e.yRotO,e.getYRot()):e.getYRot();
  Basis b=new Basis((e.level().isClientSide?e.getPosition(part):e.position()).add(0,jeep?j.height(part):p.height(part),0),yaw,jeep?j.pitch(part):p.pitch(part),jeep?j.roll(part):p.roll(part));
  List<Emitter> lights=new ArrayList<>(13);
  boolean main=jeep?j.lights():p.lights(),roof=jeep?j.roofLights():p.roofLights(),reverse=(jeep?j.speed():p.speed())<-.035f,brake=jeep?j.brake():p.brake(),cabin=jeep?j.cabinLight():p.cabinLight();
  int white=0xffecd0;
  if(main)for(int side:new int[]{-1,1})lights.add(b.put("head"+side,new Vec3(side*(jeep?.72:.85),jeep?.99:1.10,jeep?1.925:2.13),new Vec3(side*.045,-.065,1),19,30,1.3f,white,15));
  if(roof)for(int side:new int[]{-1,1})lights.add(b.put("roof"+side,new Vec3(side*.43,jeep?2.91:2.62,.78),new Vec3(side*.08,-.09,1),24,33,1.35f,0xfff4df,15));
  if(jeep&&j.beacon())lights.add(b.put("rear_flood",new Vec3(0,2.95,-1.62),new Vec3(0,-.085,-1),31,24,1.05f,white,15));
  if(reverse)for(int side:new int[]{-1,1})lights.add(b.put("reverse"+side,new Vec3(side*(jeep?.79:.87),1.13,jeep?-1.755:-2.145),new Vec3(side*.12,-.07,-1),30,13,.75f,0xf6f5eb,13));
  if(main||brake)for(int side:new int[]{-1,1})lights.add(b.put("tail"+side,new Vec3(side*(jeep?.79:.87),1.27,jeep?-1.755:-2.145),new Vec3(side*.1,-.20,-1),48,brake?5:3,brake?.75f:.41f,0xf94e40,brake?9:5));
  if(cabin)lights.add(b.put("cabin",new Vec3(0,jeep?2.58:2.30,-.188),new Vec3(0,-1,0),62,3.8f,.55f,0xffdcb3,9));
  if(jeep?j.roofBeacon():p.beacon()){
   float a=e.level().isClientSide?(jeep?j.beaconAngle(part):p.beaconAngle(part)):e.tickCount*.38f;
   double x=jeep?-.725:0,y=jeep?2.89:2.68,z=jeep?-1.487:-.484;
   for(int side:new int[]{-1,1})lights.add(b.put("beacon"+side,new Vec3(x,y,z),new Vec3(side*Math.sin(a),-.13,side*Math.cos(a)),26,8,.70f,0xffae38,10));
  }
  return lights;
 }
 /** Clamp the light to loaded terrain and solid geometry. */
 public static double reach(Entity e,Vec3 start,Vec3 direction,double range){
  var level=e.level();double r=range;
  if(!level.hasChunkAt(BlockPos.containing(start)))return 0;
  for(double d=2;d<=r;d+=2)if(!level.hasChunkAt(BlockPos.containing(start.add(direction.scale(d))))){r=Math.max(0,d-2);break;}
  if(r<=.05)return 0;
  Vec3 end=start.add(direction.scale(r));
  var hit=level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,e));
  return hit.getType()==HitResult.Type.MISS?r:Math.max(0,start.distanceTo(hit.getLocation())-.10);
 }
 private static int signature(Entity e){
  if(e instanceof PickupEntity p)return (p.lights()?1:0)|(p.roofLights()?2:0)|(p.beacon()?4:0)|(p.cabinLight()?8:0)|(p.brake()?16:0)|(p.speed()<-.035f?32:0);
  VintageEntity v=(VintageEntity)e;return (v.lights()?1:0)|(v.roofLights()?2:0)|(v.beacon()?4:0)|(v.cabinLight()?8:0)|(v.brake()?16:0)|(v.speed()<-.035f?32:0)|(v.roofBeacon()?64:0);
 }
 /** Cache is per vehicle; block scheduled ticks never recast dozens of rays. */
 public static final class Cache {
  private long last=Long.MIN_VALUE;private int sig=-1;private Map<BlockPos,Integer> levels=Map.of();
  public Map<BlockPos,Integer> levels(Entity e){
   if(!upgraded(e)||!active(e)){levels=Map.of();sig=-1;last=Long.MIN_VALUE;return levels;}
   int signature=signature(e);long now=e.level().getGameTime();
   if(last==Long.MIN_VALUE||now-last>=4||signature!=sig){last=now;sig=signature;levels=sample(e);}
   return levels;
  }
 }
 private static Map<BlockPos,Integer> sample(Entity e){
  List<Emitter> lights=emitters(e,1);Map<BlockPos,Integer> positions=new LinkedHashMap<>();
  // Place light in open air immediately in front of every lens, then prioritize
  // the headlight/roof/flood pools. No translucent meshes or world depth writes.
  for(Emitter lamp:lights)node(e,positions,lamp.origin.add(lamp.direction.scale(.55)),lamp.light);
  for(Emitter lamp:lights){
   if(lamp.range<5)continue;
   Vec3 start=lamp.origin,dir=lamp.direction;
   Vec3 side=dir.cross(new Vec3(0,1,0)).normalize();
   double range=reach(e,start,dir,Math.min(27,lamp.range));
   for(double d=2;d<range&&positions.size()<40;d+=3.0){
    int intensity=Math.max(7,lamp.light-(int)(d/lamp.range*3));
    node(e,positions,start.add(dir.scale(d)),intensity);
   }
   if(lamp.range>12&&positions.size()<40){
    for(int sign:new int[]{-1,1}){
     Vec3 ray=dir.add(side.scale(sign*Math.tan(Math.toRadians(lamp.angle*.50)))).normalize();
     double limit=reach(e,start,ray,lamp.range*.85);
     for(double d:new double[]{5,10,16})if(d<limit&&positions.size()<40)
      node(e,positions,start.add(ray.scale(d)),Math.max(7,lamp.light-(int)(d/lamp.range*6)));
    }
   }
  }
  return Map.copyOf(positions);
 }
 private static void node(Entity e,Map<BlockPos,Integer> out,Vec3 pos,int light){
  if(out.size()>=40)return;
  BlockPos block=BlockPos.containing(pos);var level=e.level();
  if(!level.hasChunkAt(block))return;var state=level.getBlockState(block);
  if(state.isAir()||state.is(Skiing.SNOWMOBILE_LIGHT.get()))out.merge(block,light,Math::max);
 }
 /** Existing light blocks are shared with other vehicles; only raise their light here.
  * Scheduled block checks calculate the remaining desired level or remove the block. */
 public static void install(Entity e,Map<BlockPos,Integer> wanted){
  var level=e.level();for(var item:wanted.entrySet()){
   BlockPos p=item.getKey();if(!level.hasChunkAt(p))continue;var s=level.getBlockState(p);int light=item.getValue();
   if(s.isAir()||s.is(Skiing.SNOWMOBILE_LIGHT.get())&&s.getValue(SnowmobileLightBlock.LEVEL)<light)
    level.setBlock(p,Skiing.SNOWMOBILE_LIGHT.get().defaultBlockState().setValue(SnowmobileLightBlock.LEVEL,light),Block.UPDATE_ALL);
  }
 }
}
