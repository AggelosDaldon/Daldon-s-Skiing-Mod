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
 public boolean moving(){return !entityData.get(STOPPED);}
 public boolean chair(){return entityData.get(CHAIR);}
 public List<BlockPos> lightPositions(){return List.of(BlockPos.containing(position().add(0,1.2,0)),BlockPos.containing(position().add(0,2.1,0)));}
 public int number(){return entityData.get(NUMBER);}
 public int doorSide(){return entityData.get(SIDE);}
 public float serverHang(){return entityData.get(HANGER);}
 public float hanger(float partial){return Mth.lerp(partial,lastHang,visualHang);}
 public boolean rising(){return rising;}
 // Only passengers inside this cabin bypass the ascending physical deck; outsiders retain normal collision.
 public boolean movingOccupant(Player p){
  if(chair()||entityData.get(STOPPED)||p.isPassenger()||p.isSpectator()||p.getAbilities().flying)return false;
  Vec3 q=p.position().subtract(position()).yRot((getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD);
  boolean known=occupants.contains(p.getUUID());
  return (known?Math.abs(q.x)<2.5&&Math.abs(q.z)<2.5&&q.y>=-2.5&&q.y<3.0:Math.abs(q.x)<1.0&&Math.abs(q.z)<1.0&&q.y>=.15&&q.y<2.0);
 }
 public float serverDoor(){return entityData.get(DOOR)/20f;}
 public float door(float partial){return Mth.lerp(partial,lastDoor,visualDoor)/20f;}
 public boolean canDismount(Player p){return true;}
 public boolean canExit(){return evacuating||entityData.get(STOPPED)&&entityData.get(DOOR)>=18;}
 public boolean inside(Vec3 p){Vec3 q=p.subtract(position()).yRot((getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD);return Math.abs(q.x)<1.12&&Math.abs(q.z)<1.12&&q.y>=.18&&q.y<2.41;}
 private final Set<UUID> occupants=new HashSet<>();
 private java.util.List<Player> walking(){return level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(2,3,2),p->!p.isSpectator()&&!p.getAbilities().flying&&!p.isPassenger());}
 private Map<Player,Vec3> collect(){
  Map<Player,Vec3> people=new HashMap<>();if(chair())return people;Set<UUID> active=new HashSet<>();
  float angle=(getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD;
  for(Player p:walking()){
   if(level().isClientSide&&!p.isLocalPlayer())continue;
   Vec3 q=p.position().subtract(position()).yRot(angle);
   boolean previous=occupants.contains(p.getUUID());
   if(q.y<(previous?(entityData.get(STOPPED)?-.65:-2.5):.06)||q.y>(previous&&!entityData.get(STOPPED)?2.7:2.0))continue;
   boolean exit=canExit()&&Math.abs(q.x)<.62&&q.z<-.91;
   if(previous&&exit)continue;
   if(!previous&&(Math.abs(q.x)>.91||Math.abs(q.z)>.91))continue;
   if(previous&&(Math.abs(q.x)>2.35||Math.abs(q.z)>2.35))continue;
   double xx=Mth.clamp(q.x,-.82,.82),zz=Mth.clamp(q.z,-.82,.82);
   people.put(p,new Vec3(xx,Math.max(.271,q.y),zz));active.add(p.getUUID());
  }
  occupants.clear();occupants.addAll(active);return people;
 }
 private void carry(Map<Player,Vec3> people){
  float angle=-(getYRot()+doorSide()*90f)*Mth.DEG_TO_RAD;
  for(var entry:people.entrySet()){
   Player p=entry.getKey();Vec3 dest=position().add(entry.getValue().yRot(angle));
   // The local client carries its walking player in the interpolated cabin frame.
   // A moving server deck is ahead of that frame: never push a normal walking packet
   // back to the current deck or clamp it against the server's future wall position.
   boolean remotePlayer=!level().isClientSide&&p instanceof net.minecraft.server.level.ServerPlayer;
   if(!remotePlayer||entityData.get(STOPPED)&&p.getY()<dest.y-.45||
       remotePlayer&&!entityData.get(STOPPED)&&p.distanceToSqr(dest.x,dest.y,dest.z)>9.0)
       p.setPos(dest.x,dest.y,dest.z);
   p.fallDistance=0;
   if(entry.getValue().y<.32&&(!remotePlayer||entityData.get(STOPPED))){p.setOnGround(true);Vec3 velocity=p.getDeltaMovement();if(velocity.y<0)p.setDeltaMovement(velocity.x,0,velocity.z);}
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
 // The level route clock owns motion. A cabin entity is only the physical passenger
 // platform and visual representation; unloaded/absent entities cannot pause the route.
 boolean hasWalkingOccupants(){return !chair()&&!collect().isEmpty();}
 void adoptLegacy(CableRoute.Line line,CableRoute.Car car){
  var m=car.motion;m.point=Math.max(0,Math.min(line.path.size()-1,point));m.distance=Math.max(0,Math.min(line.length(m.point),progress));
  m.speed=speed;m.stopped=stopped;m.dwell=dwell;m.door=entityData.get(DOOR);m.side=doorSide();m.yaw=getYRot();
 }
 void applyRoutePose(CableRoute.Line line,CableRoute.Car car,boolean initial){
  var m=car.motion;var people=initial?Map.<Player,Vec3>of():collect();
  if(chair()!=line.chair){entityData.set(CHAIR,line.chair);if(!line.chair)ejectPassengers();}
  entityData.set(NUMBER,line.cars.indexOf(car)+1);entityData.set(SIDE,m.side);entityData.set(DOOR,m.door);entityData.set(STOPPED,m.stopped);
  Vec3 old=position(),pos=line.position(car);rising=pos.y>old.y+.0001;
  setPos(pos.x,pos.y,pos.z);setYRot(m.yaw);entityData.set(HANGER,(float)line.extraHang(m.point,line.fraction(car)));
  setDeltaMovement(initial?Vec3.ZERO:pos.subtract(old));
  point=m.point;progress=m.distance;speed=m.speed;stopped=m.stopped;dwell=m.dwell;
  if(!initial){carry(people);if(chair())for(Entity rider:getPassengers())positionRider(rider,Entity::setPos);}
 }
 @Override public void tick(){
  super.tick();
  if(level().isClientSide){
   var people=collect();lastDoor=visualDoor;visualDoor+=Mth.clamp(entityData.get(DOOR)-visualDoor,-2f,2f);
   lastHang=visualHang;visualHang+=(serverHang()-visualHang)*.5f;
   if(lerpSteps>0){rising=ly>getY()+.0001;setPos(getX()+(lx-getX())/lerpSteps,getY()+(ly-getY())/lerpSteps,getZ()+(lz-getZ())/lerpSteps);setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}
   else rising=false;
   carry(people);return;
  }
  ServerLevel l=(ServerLevel)level();var line=route==null?null:CableRoute.get(l).find(route);
  if(line==null||line.car(getUUID())==null){evacuate();return;}
  if(!chair()&&isVehicle())ejectPassengers();
  if(!chair()&&tickCount%5==0)for(BlockPos lamp:lightPositions())if(l.getBlockState(lamp).isAir())l.setBlock(lamp,Skiing.SNOWMOBILE_LIGHT.get().defaultBlockState(),3);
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

 @Override public InteractionResult interact(Player p,InteractionHand hand){if(chair()&&!p.isSpectator()&&!p.isPassenger()&&getPassengers().size()<3){if(!level().isClientSide)p.startRiding(this,true);return InteractionResult.sidedSuccess(level().isClientSide);}return InteractionResult.PASS;}
 @Override public InteractionResult interactAt(Player p,Vec3 hit,InteractionHand hand){return chair()?interact(p,hand):super.interactAt(p,hit,hand);}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){return position().add(0,.28,0);}
 @Override public boolean shouldRenderAtSqrDistance(double distance){return distance<1024d*1024d;}
 @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){
  fallDistance=0;for(Entity rider:getPassengers())rider.fallDistance=0;return false;
 }
 @Override public boolean hurt(DamageSource s,float a){return false;}
 @Override protected void readAdditionalSaveData(CompoundTag t){if(t.hasUUID("Route"))route=t.getUUID("Route");point=t.getInt("Point");progress=Math.max(0,t.getDouble("Progress"));stopped=t.getBoolean("Stopped");dwell=Math.max(20,t.getInt("Dwell"));entityData.set(CHAIR,t.getBoolean("Chair"));entityData.set(HANGER,Math.max(0,t.getFloat("Hanger")));entityData.set(STOPPED,stopped);entityData.set(DOOR,stopped?20:0);entityData.set(SIDE,Math.floorMod(t.getInt("DoorSide"),4));}
 @Override protected void addAdditionalSaveData(CompoundTag t){if(route!=null)t.putUUID("Route",route);t.putBoolean("Chair",chair());t.putFloat("Hanger",serverHang());t.putInt("Point",point);t.putDouble("Progress",progress);t.putBoolean("Stopped",stopped);t.putInt("Dwell",dwell);t.putInt("DoorSide",doorSide());}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
