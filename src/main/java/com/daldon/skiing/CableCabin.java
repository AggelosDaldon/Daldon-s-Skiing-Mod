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
 static final EntityDataAccessor<Float> HANGER=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.FLOAT);
 static final EntityDataAccessor<Boolean> CHAIR=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.BOOLEAN);
 UUID route;int point=0,dwell=160;double progress=0,speed=0;boolean stopped=true,evacuating=false;
 int lerpSteps;double lx,ly,lz;float lyaw;float lastDoor,visualDoor,lastHang,visualHang;
 private boolean rising;
 public CableCabin(EntityType<? extends CableCabin> t,Level l){super(t,l);setNoGravity(true);}
 @Override protected void defineSynchedData(){entityData.define(NUMBER,1);entityData.define(SIDE,0);entityData.define(DOOR,20);entityData.define(STOPPED,true);entityData.define(CHAIR,false);entityData.define(HANGER,0f);}
 void configure(CableRoute.Line line,int start){route=line.id;entityData.set(CHAIR,line.chair);point=start;entityData.set(SIDE,line.door[line.path.get(point).node()]);dwell=line.wait[line.path.get(point).node()]*20;Vec3 a=line.floorAt(point,0);entityData.set(HANGER,(float)line.extraHang(point,0));setPos(a.x,a.y,a.z);setYRot(yawFor(line,point));}
 float yawFor(CableRoute.Line l,int i){Vec3 d=l.path.get((i+1)%l.path.size()).floor().subtract(l.path.get(i).floor());return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
 private boolean chairDimensions;
 @Override public EntityDimensions getDimensions(Pose p){return EntityDimensions.scalable(2.5F,chairDimensions?1.65F:.24F);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key){super.onSyncedDataUpdated(key);if(CHAIR.equals(key)){chairDimensions=chair();refreshDimensions();}}
 public boolean chair(){return entityData.get(CHAIR);}
 public List<BlockPos> lightPositions(){return List.of(BlockPos.containing(position().add(0,1.2,0)),BlockPos.containing(position().add(0,2.1,0)));}
 public int number(){return entityData.get(NUMBER);}
 public int doorSide(){return entityData.get(SIDE);}
 public float serverHang(){return entityData.get(HANGER);}
 public float hanger(float partial){return Mth.lerp(partial,lastHang,visualHang);}
 public boolean rising(){return rising;}
 // Only passengers inside this cabin bypass the ascending physical deck; outsiders retain normal collision.
 public boolean ascendingOccupant(Player p){
  if(chair()||!rising||p.isPassenger()||p.isSpectator()||p.getAbilities().flying)return false;
  Vec3 q=p.position().subtract(position()).yRot((getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD);
  return Math.abs(q.x)<1.12&&Math.abs(q.z)<1.12&&q.y<2.0&&(q.y>=.17||occupants.contains(p.getUUID())&&q.y>=-2.0);
 }
 public float serverDoor(){return entityData.get(DOOR)/20f;}
 public float door(float partial){return Mth.lerp(partial,lastDoor,visualDoor)/20f;}
 public boolean canDismount(Player p){return true;}
 public boolean canExit(){return evacuating||entityData.get(STOPPED)&&entityData.get(DOOR)>=18;}
 public boolean inside(Vec3 p){Vec3 q=p.subtract(position()).yRot((getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD);return Math.abs(q.x)<1.12&&Math.abs(q.z)<1.12&&q.y>=.18&&q.y<2.41;}
 private final Set<UUID> occupants=new HashSet<>();
 private java.util.List<Player> walking(){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(.6,3,.6),p->!p.isSpectator()&&!p.getAbilities().flying&&!p.isPassenger());}
 private Map<Player,Vec3> collect(){
  Map<Player,Vec3> people=new HashMap<>();if(chair())return people;Set<UUID> active=new HashSet<>();
  float angle=(getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD;
  for(Player p:walking()){
   if(level().isClientSide&&!p.isLocalPlayer())continue;
   Vec3 q=p.position().subtract(position()).yRot(angle);
   boolean previous=occupants.contains(p.getUUID());
   if(q.y<(previous?(rising?-2.0:-.65):.06)||q.y>2.0)continue;
   boolean exit=canExit()&&Math.abs(q.x)<.62&&q.z<-.91;
   if(previous&&exit)continue;
   if(!previous&&(Math.abs(q.x)>.91||Math.abs(q.z)>.91))continue;
   if(previous&&(Math.abs(q.x)>1.65||Math.abs(q.z)>1.65))continue;
   double xx=Mth.clamp(q.x,-.86,.86),zz=Mth.clamp(q.z,-.86,.86);
   people.put(p,new Vec3(xx,Math.max(.271,q.y),zz));active.add(p.getUUID());
  }
  occupants.clear();occupants.addAll(active);return people;
 }
 private void carry(Map<Player,Vec3> people){
  float angle=-(getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD;
  for(var entry:people.entrySet()){
   Player p=entry.getKey();Vec3 dest=position().add(entry.getValue().yRot(angle));
   // Local player follows interpolated platform once; on server only correct
   // feet falling below the deck, preserving the player's own movement packets.
   if(level().isClientSide||!(p instanceof net.minecraft.server.level.ServerPlayer)||
      (!rising && (p.getY()<dest.y-.20||p.distanceToSqr(dest.x,dest.y,dest.z)>1.44))||
      (rising && (p.getY()<dest.y-1.8||p.distanceToSqr(dest.x,dest.y,dest.z)>5.0)))
       p.setPos(dest.x,dest.y,dest.z);
   p.fallDistance=0;
   if(entry.getValue().y<.32){p.setOnGround(true);Vec3 velocity=p.getDeltaMovement();if(velocity.y<0)p.setDeltaMovement(velocity.x,0,velocity.z);}
  }
 }
 void evacuate(){
  evacuating=true;
  if(level() instanceof ServerLevel l && route!=null){
   var line=CableRoute.get(l).find(route);if(line!=null&&!occupants.isEmpty()){
    int best=0;double dist=Double.MAX_VALUE;for(int i=0;i<line.nodes.size();i++)if(line.nodes.get(i).station()){double d=line.path.get(i).floor().distanceToSqr(position());if(d<dist){dist=d;best=i;}}
    var people=collect();Vec3 dest=line.floorAt(best,0);setPos(dest.x,dest.y,dest.z);setYRot(yawFor(line,best));for(var entry:people.entrySet()){Vec3 q=position().add(entry.getValue().yRot(-(getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD));entry.getKey().setPos(q.x,q.y,q.z);}
   }
  }
  ejectPassengers();discard();
 }
 @Override public void tick(){
  super.tick();
  if(!level().isClientSide&&!chair()&&isVehicle())ejectPassengers();
  var people=collect();
  if(level().isClientSide){lastDoor=visualDoor;visualDoor+=Mth.clamp(entityData.get(DOOR)-visualDoor,-2f,2f);lastHang=visualHang;visualHang+=(serverHang()-visualHang)*.5f;if(lerpSteps>0){rising=ly>getY()+.0001;setPos(getX()+(lx-getX())/lerpSteps,getY()+(ly-getY())/lerpSteps,getZ()+(lz-getZ())/lerpSteps);setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}else rising=false;carry(people);return;}
  ServerLevel l=(ServerLevel)level();setDeltaMovement(Vec3.ZERO);var data=CableRoute.get(l);var line=route==null?null:data.find(route);var car=line==null?null:line.car(getUUID());
  if(line==null||car==null||point<0||point>=line.path.size()){evacuate();return;}
  if(chair()!=line.chair){entityData.set(CHAIR,line.chair);if(!line.chair)ejectPassengers();}
  if(!chair()&&tickCount%5==0)for(BlockPos lamp:lightPositions())if(l.getBlockState(lamp).isAir())l.setBlock(lamp,Skiing.SNOWMOBILE_LIGHT.get().defaultBlockState(),3);
  
  if(entityData.get(NUMBER)!=line.cars.indexOf(car)+1)entityData.set(NUMBER,line.cars.indexOf(car)+1);
  int next=(point+1)%line.path.size();
  var a=line.path.get(point);var b=line.path.get(next);
  car.last=blockPosition();car.point=point;car.location=a.node();car.progress=(int)(progress/Math.max(.001,a.floor().distanceTo(b.floor()))*1000);car.moving=!stopped&&!car.error;car.inTransit=!stopped;if(tickCount%20==0)data.setDirty();
  
  if(stopped){
   rising=false;entityData.set(STOPPED,true);
   if(entityData.get(DOOR)==0||occupants.isEmpty())entityData.set(SIDE,line.door[a.node()]);
   if(!line.running){entityData.set(DOOR,Math.min(20,entityData.get(DOOR)+1));carry(people);return;}
   if(dwell>0)dwell--;
   if(dwell>20){entityData.set(DOOR,Math.min(20,entityData.get(DOOR)+1));carry(people);return;}
   if(entityData.get(DOOR)>0){entityData.set(DOOR,entityData.get(DOOR)-1);carry(people);return;}
   stopped=false;entityData.set(STOPPED,false);l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.BLOCKS,.5f,1f);
  }
  if(line.blocked&&!car.error){car.moving=false;carry(people);return;}
  double len=a.floor().distanceTo(b.floor());
  boolean stop=line.stopAt(next)||!line.running&&b.stop()&&line.nodes.get(b.node()).station();
  double cap=line.speed/72d;
  if(a.node()==b.node())cap=Math.min(cap,.13);
  double remaining=len-progress;
  double max=stop?Math.min(cap,Math.sqrt(Math.max(.001,2*.02*remaining))):cap;
  speed=Math.max(.025,Math.min(max,speed+.014));
  double np=Math.min(len,progress+speed);double fraction=len<.0001?1:np/len;
  double targetHang=line.extraHang(point,fraction);
  Vec3 pos=line.anchorAt(point,fraction).add(0,-CableRoute.HANG-targetHang,0);
  
  // Maintain distance along the physical route, including terminal curves.
  for(var other:line.cars)if(other!=car&&l.getEntity(other.id) instanceof CableCabin c){double gap=-progress;int i=point;while(i!=c.point){gap+=line.path.get(i).floor().distanceTo(line.path.get((i+1)%line.path.size()).floor());i=(i+1)%line.path.size();}gap+=c.progress;if(gap>0&&gap<3.05+speed){speed=0;car.moving=false;carry(people);return;}}
  if(!l.hasChunkAt(BlockPos.containing(pos))){car.moving=false;carry(people);return;}
  var blockedAt=CableService.obstacle(l,position(),pos);if(blockedAt!=null){speed=0;car.moving=false;car.error=true;car.obstacle=blockedAt;line.blocked=true;data.setDirty();return;}
  car.error=false;car.obstacle=null;line.blocked=line.cars.stream().anyMatch(c->c.error);
  Vec3 old=position();rising=pos.y>old.y+.0001;setPos(pos.x,pos.y,pos.z);entityData.set(HANGER,(float)targetHang);setDeltaMovement(pos.subtract(old));setYRot(Mth.approachDegrees(getYRot(),yawFor(line,point),12f));progress=np;carry(people);
  if(progress>=len-1e-5){point=next;progress=0;
   if(stop){setYRot(yawFor(line,point));entityData.set(SIDE,line.door[b.node()]);stopped=true;speed=0;dwell=line.wait[b.node()]*20;entityData.set(STOPPED,true);l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.BLOCKS,.5f,1.3f);}
  }
  // Publish the actual post-move location before the level's ticket/snapshot update.
  car.last=blockPosition();car.point=point;car.location=line.path.get(point).node();
  double remainingLength=line.path.get(point).floor().distanceTo(line.path.get((point+1)%line.path.size()).floor());
  car.progress=(int)(progress/Math.max(.001,remainingLength)*1000);car.inTransit=!stopped;car.moving=!stopped&&!car.error;
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){if(teleport&&position().distanceToSqr(new Vec3(x,y,z))>100){var people=collect();setPos(x,y,z);setYRot(yaw);carry(people);lerpSteps=0;return;}lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=2;}
 // A real walkable floor, not a rider pose. Collision is only the floor slab.
 @Override public boolean canBeCollidedWith(){return !isRemoved()&&!chair();}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(.8,3.8+serverHang(),.8);}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return chair()&&getPassengers().size()<3&&e instanceof Player;}
 @Override protected void positionRider(Entity passenger,MoveFunction move){if(!hasPassenger(passenger))return;int i=getPassengers().indexOf(passenger);Vec3 q=new Vec3((i-1)*.70,-.04,.04).yRot(-getYRot()*Mth.DEG_TO_RAD);move.accept(passenger,getX()+q.x,getY()+q.y,getZ()+q.z);passenger.fallDistance=0;}
 @Override public boolean shouldRiderSit(){return chair();}

 @Override public InteractionResult interact(Player p,InteractionHand hand){if(chair()&&entityData.get(STOPPED)&&getPassengers().size()<3){if(!level().isClientSide)p.startRiding(this);return InteractionResult.sidedSuccess(level().isClientSide);}return InteractionResult.PASS;}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){return position().add(0,.28,0);}
 @Override public boolean shouldRenderAtSqrDistance(double distance){return distance<384d*384d;}
 @Override public boolean hurt(DamageSource s,float a){return false;}
 @Override protected void readAdditionalSaveData(CompoundTag t){if(t.hasUUID("Route"))route=t.getUUID("Route");point=t.getInt("Point");progress=Math.max(0,t.getDouble("Progress"));stopped=t.getBoolean("Stopped");dwell=Math.max(20,t.getInt("Dwell"));entityData.set(CHAIR,t.getBoolean("Chair"));entityData.set(HANGER,Math.max(0,t.getFloat("Hanger")));entityData.set(STOPPED,stopped);entityData.set(DOOR,stopped?20:0);entityData.set(SIDE,Math.floorMod(t.getInt("DoorSide"),4));}
 @Override protected void addAdditionalSaveData(CompoundTag t){if(route!=null)t.putUUID("Route",route);t.putBoolean("Chair",chair());t.putFloat("Hanger",serverHang());t.putInt("Point",point);t.putDouble("Progress",progress);t.putBoolean("Stopped",stopped);t.putInt("Dwell",dwell);t.putInt("DoorSide",doorSide());}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
