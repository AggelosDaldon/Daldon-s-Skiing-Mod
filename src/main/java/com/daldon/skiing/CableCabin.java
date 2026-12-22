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
 static final EntityDataAccessor<Integer> NUMBER=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.INT);
 static final EntityDataAccessor<Integer> SIDE=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.INT);
 static final EntityDataAccessor<Integer> DOOR=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.INT);
 static final EntityDataAccessor<Boolean> STOPPED=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.BOOLEAN);
 static final EntityDataAccessor<String> RIDERS=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.STRING);
 UUID route;int point=0,dwell=160;double progress=0,speed=0;boolean stopped=true,evacuating=false;
 int lerpSteps;double lx,ly,lz;float lyaw;float lastDoor,visualDoor;
 final Map<UUID,Vec3> standing=new HashMap<>();final Map<UUID,Integer> inputs=new HashMap<>(),inputTime=new HashMap<>();
 public CableCabin(EntityType<? extends CableCabin> t,Level l){super(t,l);setNoGravity(true);}
 @Override protected void defineSynchedData(){entityData.define(NUMBER,1);entityData.define(SIDE,0);entityData.define(DOOR,20);entityData.define(STOPPED,true);entityData.define(RIDERS,"");}
 void configure(CableRoute.Line line,int start){route=line.id;point=start;entityData.set(SIDE,line.door[line.path.get(point).node()]);dwell=line.wait[line.path.get(point).node()]*20;Vec3 a=line.path.get(point).floor();setPos(a.x,a.y,a.z);setYRot(yawFor(line,point));}
 float yawFor(CableRoute.Line l,int i){Vec3 d=l.path.get((i+1)%l.path.size()).floor().subtract(l.path.get(i).floor());return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
 public int number(){return entityData.get(NUMBER);}
 public int doorSide(){return entityData.get(SIDE);}
 public float door(float partial){return Mth.lerp(partial,lastDoor,visualDoor)/20f;}
 public boolean canDismount(Player p){return evacuating||entityData.get(STOPPED);}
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
   // Exit by walking through the selected open door, or sneak to dismount.
   Vec3 localDoor=q.yRot(doorSide()*Mth.HALF_PI),movement=v.yRot(doorSide()*Mth.HALF_PI);
   if(canExit()&&Math.abs(localDoor.x)<.63&&localDoor.z<-.77&&movement.z<-.3){p.stopRiding();continue;}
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
  if(level().isClientSide){lastDoor=visualDoor;visualDoor+=Mth.clamp(entityData.get(DOOR)-visualDoor,-2f,2f);if(lerpSteps>0){setPos(getX()+(lx-getX())/lerpSteps,getY()+(ly-getY())/lerpSteps,getZ()+(lz-getZ())/lerpSteps);setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}return;}
  ServerLevel l=(ServerLevel)level();var data=CableRoute.get(l);var line=route==null?null:data.find(route);var car=line==null?null:line.car(getUUID());
  if(line==null||car==null||point<0||point>=line.path.size()){evacuate();return;}
  if(tickCount%100==0)recentExit.entrySet().removeIf(x->x.getValue()+100<tickCount);
  if(entityData.get(NUMBER)!=line.cars.indexOf(car)+1)entityData.set(NUMBER,line.cars.indexOf(car)+1);
  if(stopped&&canExit())boardWalkers();
  updateRiders();int next=(point+1)%line.path.size();
  var a=line.path.get(point);var b=line.path.get(next);
  car.last=blockPosition();car.point=point;car.location=a.node();car.progress=(int)(progress/Math.max(.001,a.floor().distanceTo(b.floor()))*1000);car.moving=!stopped&&!car.error;if(tickCount%20==0)data.setDirty();
  if(line.running||!stopped||!getPassengers().isEmpty())CableService.ticket(l,blockPosition(),car.id);
  if(stopped){
   entityData.set(STOPPED,true);
   if(entityData.get(DOOR)==0||getPassengers().isEmpty())entityData.set(SIDE,line.door[a.node()]);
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
  var blockedAt=CableService.obstacle(l,position(),pos);if(blockedAt!=null){speed=0;car.error=true;car.obstacle=blockedAt;line.blocked=true;data.setDirty();return;}
  car.error=false;car.obstacle=null;line.blocked=line.cars.stream().anyMatch(c->c.error);
  setPos(pos.x,pos.y,pos.z);setYRot(Mth.approachDegrees(getYRot(),yawFor(line,point),6f));progress=np;
  if(progress>=len-1e-5){point=next;progress=0;
   if(stop){entityData.set(SIDE,line.door[b.node()]);stopped=true;speed=0;dwell=line.wait[b.node()]*20;entityData.set(STOPPED,true);l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.BLOCKS,.5f,1.3f);}
  }
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){if(teleport){setPos(x,y,z);setYRot(yaw);lerpSteps=0;return;}lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=2;}
 // A real walkable floor, not a rider pose. Collision is only the floor slab.
 @Override public boolean canBeCollidedWith(){return !isRemoved();}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(.8,3.8,.8);}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().size()<4&&canExit();}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
  if(!level().isClientSide){if(!canExit())CableLinkItem.msg(p,"Wait for the doors.");else if(p.startRiding(this)){standing.put(p.getUUID(),Vec3.ZERO);dwell=Math.max(dwell,80);}}
  return InteractionResult.sidedSuccess(level().isClientSide);
 }
 @Override protected void positionRider(Entity p,MoveFunction move){Vec3 rel=offset(p);if(level().isClientSide){rel=standing.getOrDefault(p.getUUID(),rel).lerp(rel,.65);standing.put(p.getUUID(),rel);}Vec3 v=rel.yRot(-getYRot()*Mth.DEG_TO_RAD);move.accept(p,getX()+v.x,getY()+.26,getZ()+v.z);}
 private void boardWalkers(){
  for(Player p:level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(.25,1.8,.25))){
   if(p.isPassenger()||p.isSpectator()||p.getAbilities().flying||p.isShiftKeyDown()||recentExit.getOrDefault(p.getUUID(),-100)+60>tickCount)continue;
   Vec3 q=p.position().subtract(position()).yRot(getYRot()*Mth.DEG_TO_RAD);
   if(q.y>=.12&&q.y<.85&&Math.abs(q.x)<.85&&Math.abs(q.z)<.85&&p.startRiding(this))standing.put(p.getUUID(),new Vec3(q.x,0,q.z));
  }
 }
 final Map<UUID,Integer> recentExit=new HashMap<>();
 private Vec3 exitPosition(LivingEntity p){
  Vec3 f=new Vec3(0,0,-1).yRot(-getYRot()*Mth.DEG_TO_RAD-doorSide()*Mth.HALF_PI);
  for(double dist:new double[]{1.65,2.1,2.65}){
   Vec3 base=position().add(f.scale(dist)).add(0,.27,0);
   for(int y=Mth.floor(base.y+.65);y>=Mth.floor(base.y-.8);y--){
    BlockPos below=BlockPos.containing(base.x,y,base.z);
    for(AABB shape:level().getBlockState(below).getCollisionShape(level(),below).toAabbs()){
     if(base.x-below.getX()<shape.minX||base.x-below.getX()>shape.maxX||base.z-below.getZ()<shape.minZ||base.z-below.getZ()>shape.maxZ)continue;
     double top=y+shape.maxY;if(Math.abs(top-base.y)>.85)continue;Vec3 q=new Vec3(base.x,top+.001,base.z);
     if(level().noCollision(p,p.getBoundingBox().move(q.subtract(p.position()))))return q;
    }
   }
  }
  return null;
 }
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){recentExit.put(p.getUUID(),tickCount);Vec3 q=exitPosition(p);return q==null?position().add(new Vec3(0,.27,-1.62).yRot(-getYRot()*Mth.DEG_TO_RAD-doorSide()*Mth.HALF_PI)):q;}
 @Override public boolean hurt(DamageSource s,float a){return false;}
 @Override protected void readAdditionalSaveData(CompoundTag t){if(t.hasUUID("Route"))route=t.getUUID("Route");point=t.getInt("Point");progress=Math.max(0,t.getDouble("Progress"));stopped=t.getBoolean("Stopped");dwell=Math.max(20,t.getInt("Dwell"));entityData.set(STOPPED,stopped);entityData.set(DOOR,stopped?20:0);entityData.set(SIDE,Math.floorMod(t.getInt("DoorSide"),4));}
 @Override protected void addAdditionalSaveData(CompoundTag t){if(route!=null)t.putUUID("Route",route);t.putInt("Point",point);t.putDouble("Progress",progress);t.putBoolean("Stopped",stopped);t.putInt("Dwell",dwell);t.putInt("DoorSide",doorSide());}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
