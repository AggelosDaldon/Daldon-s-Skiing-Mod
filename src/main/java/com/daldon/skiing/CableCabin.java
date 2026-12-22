package com.daldon.skiing;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;
public final class CableCabin extends Entity {
 static final EntityDataAccessor<Integer> DOOR=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.INT);
 static final EntityDataAccessor<Boolean> STOPPED=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.BOOLEAN);
 static final EntityDataAccessor<String> RIDERS=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.STRING);
 UUID route;int point=0,dwell=160;double progress=0,speed=0;boolean stopped=true,evacuating=false;
 int lerpSteps;double lx,ly,lz;float lyaw;float lastDoor,visualDoor;
 final Map<UUID,Vec3> standing=new HashMap<>();final Map<UUID,Integer> inputs=new HashMap<>(),inputTime=new HashMap<>();
 public CableCabin(EntityType<? extends CableCabin> t,Level l){super(t,l);setNoGravity(true);}
 @Override protected void defineSynchedData(){entityData.define(DOOR,20);entityData.define(STOPPED,true);entityData.define(RIDERS,"");}
 void configure(CableRoute.Line line,int start){route=line.id;point=start;dwell=line.wait[line.path.get(point).node()]*20;Vec3 a=line.path.get(point).floor();setPos(a.x,a.y,a.z);setYRot(yawFor(line,point));}
 float yawFor(CableRoute.Line l,int i){Vec3 d=l.path.get((i+1)%l.path.size()).floor().subtract(l.path.get(i).floor());return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
 public float door(float partial){return Mth.lerp(partial,lastDoor,visualDoor)/20f;}
 public boolean canExit(){return evacuating||entityData.get(STOPPED)&&entityData.get(DOOR)>=18;}
 @Override public boolean shouldRiderSit(){return false;}
 public void input(Player p,int keys){if(hasPassenger(p)){inputs.put(p.getUUID(),keys&31);inputTime.put(p.getUUID(),tickCount);}}
 void announce(String s){for(Entity e:getPassengers())if(e instanceof Player p)CableLinkItem.msg(p,s);}
 void updateRiders(){
  var active=new HashSet<UUID>();StringBuilder b=new StringBuilder();
  for(Entity en:getPassengers())if(en instanceof Player p){UUID id=p.getUUID();active.add(id);Vec3 q=standing.computeIfAbsent(id,k->new Vec3(getPassengers().indexOf(p)%2==0?-.44:.44,0,getPassengers().indexOf(p)<2?-.55:.55));
   int k=tickCount-inputTime.getOrDefault(id,-100)>10?0:inputs.getOrDefault(id,0);
   double forward=((k&1)!=0?1:0)-((k&2)!=0?1:0),side=((k&8)!=0?1:0)-((k&4)!=0?1:0);
   Vec3 v=new Vec3(side,0,forward).yRot(-Mth.wrapDegrees(p.getYRot()-getYRot())*Mth.DEG_TO_RAD);
   if(v.lengthSqr()>1)v=v.normalize();
   // Stand-up cabin: keep players inside the walls, off the door track.
   Vec3 proposed=new Vec3(Mth.clamp(q.x+v.x*.095,-.83,.83),0,Mth.clamp(q.z+v.z*.095,-.91,.91));
   boolean occupied=false;for(var other:standing.entrySet())if(!other.getKey().equals(id)&&other.getValue().distanceToSqr(proposed)<.30&&other.getValue().distanceToSqr(proposed)<other.getValue().distanceToSqr(q))occupied=true;
   if(!occupied)q=proposed;
   standing.put(id,q);b.append(id).append(":").append(Math.round(q.x*1000)).append(":").append(Math.round(q.z*1000)).append(";");
  }
  standing.keySet().retainAll(active);inputs.keySet().retainAll(active);inputTime.keySet().retainAll(active);
  String value=b.toString();if(!value.equals(entityData.get(RIDERS)))entityData.set(RIDERS,value);
 }
 Vec3 offset(Entity p){if(!level().isClientSide)return standing.getOrDefault(p.getUUID(),Vec3.ZERO);for(String s:entityData.get(RIDERS).split(";")){String[] a=s.split(":");if(a.length==3&&a[0].equals(p.getUUID().toString()))try{return new Vec3(Integer.parseInt(a[1])/1000d,0,Integer.parseInt(a[2])/1000d);}catch(NumberFormatException ignored){}}return Vec3.ZERO;}
 void evacuate(){
  evacuating=true;
  if(level() instanceof ServerLevel l && route!=null){
   var line=CableRoute.get(l).find(route);if(line!=null&&!getPassengers().isEmpty()){
    int best=0;double dist=Double.MAX_VALUE;for(int i=0;i<line.nodes.size();i++)if(line.nodes.get(i).station()){double d=line.path.get(i).floor().distanceToSqr(position());if(d<dist){dist=d;best=i;}}
    Vec3 dest=line.path.get(best).floor();setPos(dest.x,dest.y,dest.z);setYRot(yawFor(line,best));
   }
  }
  ejectPassengers();discard();
 }
 @Override public void tick(){
  super.tick();
  Vec3 oldPos=position();float oldYaw=getYRot();
  try{
  if(level().isClientSide){lastDoor=visualDoor;visualDoor+=Mth.clamp(entityData.get(DOOR)-visualDoor,-2f,2f);if(lerpSteps>0){setPos(getX()+(lx-getX())/lerpSteps,getY()+(ly-getY())/lerpSteps,getZ()+(lz-getZ())/lerpSteps);setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}return;}
  ServerLevel l=(ServerLevel)level();var data=CableRoute.get(l);var line=route==null?null:data.find(route);var car=line==null?null:line.car(getUUID());
  if(line==null||car==null||point<0||point>=line.path.size()){evacuate();return;}
  updateRiders();int next=(point+1)%line.path.size();
  var a=line.path.get(point);var b=line.path.get(next);
  car.last=blockPosition();car.point=point;car.location=a.node();car.progress=(int)(progress/Math.max(.001,a.floor().distanceTo(b.floor()))*1000);car.moving=!stopped&&!car.error;if(tickCount%20==0)data.setDirty();
  if(line.running||!stopped||!getPassengers().isEmpty())CableService.ticket(l,blockPosition(),car.id);
  if(stopped){
   entityData.set(STOPPED,true);
   if(!line.running){entityData.set(DOOR,Math.min(20,entityData.get(DOOR)+1));return;}
   if(dwell>0)dwell--;
   if(dwell>20){entityData.set(DOOR,Math.min(20,entityData.get(DOOR)+1));return;}
   if(entityData.get(DOOR)>0){entityData.set(DOOR,entityData.get(DOOR)-1);return;}
   stopped=false;entityData.set(STOPPED,false);l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.BLOCKS,.5f,1f);
  }
  if(line.blocked&&!car.error)return;
  double len=a.floor().distanceTo(b.floor());
  boolean stop=line.stopAt(next)||!line.running&&b.stop()&&line.nodes.get(b.node()).station();
  double cap=line.speed/72d;
  if(a.node()==b.node())cap=Math.min(cap,.13);
  double remaining=len-progress;
  double max=stop?Math.min(cap,Math.sqrt(Math.max(.001,2*.02*remaining))):cap;
  speed=Math.max(.025,Math.min(max,speed+.014));
  double np=Math.min(len,progress+speed);Vec3 pos=a.floor().lerp(b.floor(),len<.0001?1:np/len);
  CableService.ticket(l,BlockPos.containing(pos),car.id);
  // Maintain distance along the physical route, including terminal curves.
  for(var other:line.cars)if(other!=car&&l.getEntity(other.id) instanceof CableCabin c&&c.position().distanceTo(pos)<3.05&&c.position().distanceTo(pos)<c.position().distanceTo(position())){speed=0;return;}
  if(!CableService.clear(l,pos)){speed=0;car.error=true;line.blocked=true;data.setDirty();return;}
  car.error=false;line.blocked=line.cars.stream().anyMatch(c->c.error);
  setPos(pos.x,pos.y,pos.z);setYRot(Mth.approachDegrees(getYRot(),yawFor(line,point),6f));progress=np;
  if(progress>=len-1e-5){point=next;progress=0;
   if(stop){stopped=true;speed=0;dwell=line.wait[b.node()]*20;entityData.set(STOPPED,true);l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.BLOCKS,.5f,1.3f);}
  }
  }finally{carryWalkers(oldPos,oldYaw);}
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){if(teleport){setPos(x,y,z);setYRot(yaw);lerpSteps=0;return;}lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=3;}
 // A real walkable floor, not a rider pose. Collision is only the floor slab.
 @Override public boolean canBeCollidedWith(){return !isRemoved();}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(.5,3,.5);}
 private void carryWalkers(Vec3 old,float oldYaw){
  if(isRemoved())return;
  boolean closed=entityData.get(DOOR)<18;
  for(Player p:level().getEntitiesOfClass(Player.class,new AABB(old.x-2,old.y-.2,old.z-2,old.x+2,old.y+2.6,old.z+2))){
   if(p.isSpectator()||p.isPassenger()||p.getAbilities().flying)continue;
   Vec3 local=p.position().subtract(old).yRot(oldYaw*Mth.DEG_TO_RAD);
   if(local.y<.10||local.y>1.75||Math.abs(local.x)>1.30||Math.abs(local.z)>1.30)continue;
   double x=Mth.clamp(local.x,-.94,.94),z=Math.min(.94,local.z);
   if(closed||Math.abs(x)>.55)z=Math.max(-.94,z);
   Vec3 dest=position().add(new Vec3(x,local.y,z).yRot(-getYRot()*Mth.DEG_TO_RAD));
   if(dest.y<getY()+.24)dest=new Vec3(dest.x,getY()+.24,dest.z);
   if(dest.distanceToSqr(p.position())>1e-8)p.setPos(dest.x,dest.y,dest.z);
   p.fallDistance=0;
  }
 }
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return false;}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
  if(!level().isClientSide){if(!canExit())CableLinkItem.msg(p,"Wait for the doors.");else dwell=Math.max(dwell,80);}
  return InteractionResult.sidedSuccess(level().isClientSide);
 }
 @Override protected void positionRider(Entity p,MoveFunction move){Vec3 v=offset(p).yRot(-getYRot()*Mth.DEG_TO_RAD);move.accept(p,getX()+v.x,getY()+.26,getZ()+v.z);}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){
  Vec3 f=new Vec3(0,0,-1).yRot(-getYRot()*Mth.DEG_TO_RAD);
  for(double dist:new double[]{1.65,2.1,2.65,-1.65}){Vec3 q=position().add(f.scale(dist));BlockPos below=BlockPos.containing(q.x,q.y-.15,q.z);if(!level().getBlockState(below).getCollisionShape(level(),below).isEmpty()&&level().noCollision(p,p.getBoundingBox().move(q.subtract(p.position()))))return q;}
  return position().add(0,.27,0);
 }
 @Override public boolean hurt(DamageSource s,float a){return false;}
 @Override protected void readAdditionalSaveData(CompoundTag t){if(t.hasUUID("Route"))route=t.getUUID("Route");point=t.getInt("Point");progress=Math.max(0,t.getDouble("Progress"));stopped=t.getBoolean("Stopped");dwell=Math.max(20,t.getInt("Dwell"));entityData.set(STOPPED,stopped);entityData.set(DOOR,stopped?20:0);}
 @Override protected void addAdditionalSaveData(CompoundTag t){if(route!=null)t.putUUID("Route",route);t.putInt("Point",point);t.putDouble("Progress",progress);t.putBoolean("Stopped",stopped);t.putInt("Dwell",dwell);}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
