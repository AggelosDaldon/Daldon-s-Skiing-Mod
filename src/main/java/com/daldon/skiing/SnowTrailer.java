package com.daldon.skiing;
import java.util.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.*;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;
public final class SnowTrailer extends Entity {
 private static final EntityDataAccessor<Integer> PARENT_ID=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.INT),LOAD=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Boolean> CARRIER=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.BOOLEAN), RAMP=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Boolean> CAR=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Float> PITCH=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.FLOAT);
 UUID parent;
 // Backing storage preserves previous 108/270-slot carts; legacy excess is withdrawal-only.
 final SimpleContainer cargo=new SimpleContainer(270);
 private int blockedFollow;private float rampVisual,oldRamp;private double x,y,z,fall;private float yaw,wheel,oldWheel,visualPitch,oldPitch;private int lerp;private Vec3 previousVisual;
 public SnowTrailer(EntityType<? extends SnowTrailer> t,Level l){super(t,l);setMaxUpStep(1.5f);cargo.addListener(v->updateLoad());}
 @Override protected void defineSynchedData(){entityData.define(PARENT_ID,-1);entityData.define(LOAD,0);entityData.define(CAR,false);entityData.define(CARRIER,false);entityData.define(RAMP,false);entityData.define(PITCH,0f);}
 public boolean car(){return entityData.get(CAR);}
 public boolean carrier(){return entityData.get(CARRIER);}
 public boolean rampOpen(){return entityData.get(RAMP);}
 public float ramp(float partial){return level().isClientSide?Mth.lerp(partial,oldRamp,rampVisual):rampOpen()?1:0;}
 public void setCarrier(boolean on){entityData.set(CARRIER,on);if(on)setCar(true);refreshDimensions();}
 public boolean parked(){Entity tow=level().getEntity(parentId());return tow==null?getDeltaMovement().horizontalDistance()<.04:Math.abs(VehicleWorkshop.speed(tow))<.035;}
 public SnowmobileEntity loadedSled(){for(Entity e:getPassengers())if(e instanceof SnowmobileEntity sled)return sled;return null;}
 private Vec3 local(Vec3 world){return world.subtract(position()).yRot((float)Math.toRadians(getYRot()));}
 @Override protected boolean canAddPassenger(Entity e){return carrier()&&e instanceof SnowmobileEntity&&getPassengers().isEmpty();}
 @Override protected void positionRider(Entity e,MoveFunction move){if(!carrier()||!(e instanceof SnowmobileEntity)||!hasPassenger(e))return;var geo=com.daldon.skiing.multimedia.CarrierGeometry.get();Vec3 pos=new Vec3(0,geo.deckY()+.03125,geo.deckCenterZ()).yRot((float)-Math.toRadians(getYRot())).add(position());move.accept(e,pos.x,pos.y,pos.z);e.setYRot(getYRot());e.setDeltaMovement(Vec3.ZERO);e.fallDistance=0;}
 public double rampSurface(Vec3 pos){if(!carrier()||!rampOpen()||!parked()||loadedSled()!=null)return Double.NaN;double y=com.daldon.skiing.multimedia.CarrierGeometry.get().surface(local(pos));return Double.isFinite(y)?getY()+y:Double.NaN;}
 public boolean tryLoad(SnowmobileEntity sled,Vec3 before){
  var geo=com.daldon.skiing.multimedia.CarrierGeometry.get();if(!carrier()||!rampOpen()||!parked()||!com.daldon.skiing.multimedia.CarrierGeometry.ready()||loadedSled()!=null||sled.getVehicle()!=null||sled.driver()==null||sled.getPassengers().size()!=1||sled.towing.linked()||Math.abs(Mth.wrapDegrees(sled.getYRot()-getYRot()))>24)return false;
  if(!geo.crossed(local(before),local(sled.position())))return false;
  Player driver=sled.driver();if(!sled.startRiding(this,true))return false;sled.ejectPassengers();sled.onCarrierMounted();safeExit(driver);level().playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,.7f,1);driver.displayClientMessage(Component.literal("Snowmobile secured to carrier."),true);return true;
 }
 private void safeExit(Player p){for(double side:new double[]{1.55,-1.55,2.1,-2.1})for(double z:new double[]{-.2,-1.3,1.3}){
  Vec3 pt=position().add(new Vec3(side,0,z).yRot((float)-Math.toRadians(getYRot())));var hit=level().clip(new net.minecraft.world.level.ClipContext(pt.add(0,2,0),pt.add(0,-2,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));if(hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS)continue;
  Vec3 at=hit.getLocation().add(0,.05,0);if(level().noCollision(p,p.getBoundingBox().move(at.subtract(p.position())))){p.teleportTo(at.x,at.y,at.z);p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;return;}
 }Vec3 at=position().add(new Vec3(1.7,.8,-1.1).yRot((float)-Math.toRadians(getYRot())));p.teleportTo(at.x,at.y,at.z);p.fallDistance=0;}
 public boolean releaseFor(Player p,SnowmobileEntity sled){if(!carrier()||loadedSled()!=sled||!rampOpen()||!parked()||p.isPassenger())return false;sled.stopRiding();sled.setDeltaMovement(Vec3.ZERO);return true;}

 public void setCar(boolean b){entityData.set(CAR,b);refreshDimensions();updateLoad();}
 @Override public EntityDimensions getDimensions(Pose p){return carrier()?EntityDimensions.scalable(2.2f,1.05f):car()?EntityDimensions.scalable(1.8f,1.35f):super.getDimensions(p);}
 @Override public void onSyncedDataUpdated(EntityDataAccessor<?> id){super.onSyncedDataUpdated(id);if(CAR.equals(id)||CARRIER.equals(id))refreshDimensions();}
 public int capacity(){return carrier()?0:car()?216:81;}
 public int parentId(){return entityData.get(PARENT_ID);}
 public int cargoStage(){return entityData.get(LOAD);}
 public float wheel(float p){return Mth.lerp(p,oldWheel,wheel);}
 public float pitch(float p){return level().isClientSide?Mth.lerp(p,oldPitch,visualPitch):entityData.get(PITCH);}
 public boolean attached(){return parentId()>=0;}
 public static final double HITCH=113.0/64.0,DRAWBAR=105.0/64.0;
 public double drawbar(){return carrier()?com.daldon.skiing.multimedia.CarrierGeometry.get().drawbar():car()?35.75/16:DRAWBAR;}
 public double hitchHeight(){return car()?.59375:.4375;}
 public double axleHeight(){return car()?.359375:0;}
 public Vec3 hitchPoint(){
  var q=new org.joml.Quaternionf().rotationY((float)Math.toRadians(-getYRot())).rotateX((float)Math.toRadians(-pitch(1)));
  var a=q.transform(new org.joml.Vector3f(0,(float)(hitchHeight()-axleHeight()),(float)drawbar()));
  return position().add(a.x,a.y+axleHeight(),a.z);
 }
 public Vec3 localHitch(float yaw,float partial){
  Entity v=level().getEntity(parentId());if(v==null)return null;
  Vec3 gap=TowLink.hitchPosition(v,partial).subtract(getPosition(partial)).subtract(0,axleHeight(),0);
  var q=new org.joml.Quaternionf().rotationY((float)Math.toRadians(-yaw)).rotateX((float)Math.toRadians(-pitch(partial))).invert();
  var a=q.transform(new org.joml.Vector3f((float)gap.x,(float)gap.y,(float)gap.z));
  return new Vec3(a.x,a.y+axleHeight(),a.z);
 }
 private void updateLoad(){if(level().isClientSide)return;int n=0;for(int i=0;i<cargo.getContainerSize();i++)if(!cargo.getItem(i).isEmpty())n++;entityData.set(LOAD,VintageRules.stage(n,capacity()));}
 void attach(Entity v){parent=v.getUUID();entityData.set(PARENT_ID,v.getId());}
 void detach(){parent=null;entityData.set(PARENT_ID,-1);entityData.set(PITCH,0f);}
 public void follow(Entity v){
  Vec3 h=TowLink.hitchPosition(v),d=h.subtract(position());
  float target=d.horizontalDistance()<.05?v.getYRot():(float)Math.toDegrees(Math.atan2(-d.x,d.z));
  float articulation=Mth.clamp(Mth.wrapDegrees(target-v.getYRot()),-72,72);
  // Solve the horizontal pin constraint after steering, not a delayed spring-follow.
  // The drawbar is rigid on level ground; the trailer still rolls on its own terrain.
  setYRot(Mth.wrapDegrees(v.getYRot()+articulation));
  Vec3 dir=Vec3.directionFromRotation(0,getYRot()).scale(car()?.62:.70);
  double front=support(position().add(dir)),back=support(position().subtract(dir));
  float grade=Double.isFinite(front)&&Double.isFinite(back)?(float)Math.toDegrees(Math.atan2(front-back,dir.horizontalDistance()*2)):0;
  entityData.set(PITCH,Mth.approach(entityData.get(PITCH),Mth.clamp(grade,car()?-4:-9,car()?4:9),3f));
  Vec3 pinOffset=hitchPoint().subtract(position());
  Vec3 q=h.subtract(pinOffset);
  Vec3 delta=new Vec3(q.x-getX(),0,q.z-getZ());
  // Block collision, not a visual teleport, determines whether the cart can reach the pin.
  double distance=delta.horizontalDistance();if(distance>2.5)delta=delta.scale(2.5/distance);drive(delta);
  if(hitchPoint().subtract(h).horizontalDistance()>.60||Math.abs(hitchPoint().y-h.y)>1.65){if(++blockedFollow>=5){recoverAtHitch(v,h);blockedFollow=0;}}else blockedFollow=0;
  // A loaded snowmobile follows the resolved carrier, even when its own tick ran first.
  SnowmobileEntity sled=loadedSled();if(sled!=null)positionRider(sled,(r,a,b,c)->r.setPos(a,b,c));
 }
 /** Last-resort recovery when a wall or awkward corner jams the trailer. Never delete or duplicate cargo. */
 private void recoverAtHitch(Entity tow,Vec3 h){
  float original=getYRot();for(float offset:new float[]{0,24,-24,48,-48,72,-72}){
   setYRot(Mth.wrapDegrees(original+offset));Vec3 pin=hitchPoint().subtract(position());Vec3 q=h.subtract(pin);
   for(double dy:new double[]{0,.5,1,1.5,2,-.5,-1}){Vec3 at=q.add(0,dy,0);if(!level().hasChunkAt(net.minecraft.core.BlockPos.containing(at)))continue;AABB b=getBoundingBox().move(at.subtract(position()));if(!level().noCollision(this,b))continue;
    if(!level().getBlockCollisions(this,b.move(0,-.2,0)).iterator().hasNext()&&dy!=0)continue;setPos(at.x,at.y,at.z);setDeltaMovement(Vec3.ZERO);fall=0;hasImpulse=true;return;}
  }setYRot(original);
 }
 private double support(Vec3 p){
  double top=Double.NEGATIVE_INFINITY;
  for(var shape:level().getBlockCollisions(this,new AABB(p.x-.15,p.y-1.6,p.z-.15,p.x+.15,p.y+.51,p.z+.15)))
   for(AABB a:shape.toAabbs())if(a.maxY<=p.y+.51)top=Math.max(top,a.maxY);
  return top;
 }
 private void drive(Vec3 delta){
  boolean supported=level().getBlockCollisions(this,getBoundingBox().move(0,-.045,0)).iterator().hasNext();
  fall=supported?-.085:Math.max(-.95,fall-.065);if(supported)setOnGround(true);
  int steps=Math.max(1,(int)Math.ceil(delta.horizontalDistance()/.19));Vec3 before=position();
  for(int i=0;i<steps;i++){
   move(MoverType.SELF,new Vec3(delta.x/steps,fall/steps,delta.z/steps));
   if(horizontalCollision)break;
  }
  // Descend onto the cart's OWN support surface, not the tow vehicle's height.
  if(supported&&!level().getBlockCollisions(this,getBoundingBox().move(0,-.045,0)).iterator().hasNext()){
   AABB b=getBoundingBox();double top=Double.NEGATIVE_INFINITY;
   for(var shape:level().getBlockCollisions(this,new AABB(b.minX,b.minY-1.51,b.minZ,b.maxX,b.minY+.01,b.maxZ)))for(AABB a:shape.toAabbs())if(a.maxY<=b.minY+.01)top=Math.max(top,a.maxY);
   if(Double.isFinite(top))move(MoverType.SELF,new Vec3(0,-Math.min(.68,Math.max(0,b.minY-top)),0));
  }
  if(onGround())fall=0;
  setDeltaMovement(position().subtract(before));
 }
 @Override public void tick(){super.tick();
  if(level().isClientSide){oldRamp=rampVisual;rampVisual=Mth.approach(rampVisual,rampOpen()?1:0,.12f);oldWheel=wheel;oldPitch=visualPitch;visualPitch=Mth.approach(visualPitch,entityData.get(PITCH),2.2f);
   if(lerp>0){setPos(getX()+(x-getX())/lerp,getY()+(y-getY())/lerp,getZ()+(z-getZ())/lerp);setYRot(Mth.rotLerp(1f/lerp,getYRot(),yaw));lerp--;}
   if(previousVisual!=null){Vec3 d=position().subtract(previousVisual);wheel+=(float)(d.dot(Vec3.directionFromRotation(0,getYRot()))/.359375);}previousVisual=position();return;}
  if(parent==null){entityData.set(PARENT_ID,-1);drive(Vec3.ZERO);}
  else {Entity v=((ServerLevel)level()).getEntity(parent);if(v==null)return;TowLink link=TowLink.of(v);if(link!=null&&link.owns(this))entityData.set(PARENT_ID,v.getId());else detach();}
 }
 @Override public void lerpTo(double a,double b,double c,float d,float p,int n,boolean tele){x=a;y=b;z=c;yaw=d;lerp=2;}
 @Override public AABB getBoundingBoxForCulling(){AABB box=getBoundingBox().inflate(carrier()?4:car()?2.9:1.9,carrier()?2.5:1.5,carrier()?4:car()?2.9:1.9);Entity tow=level().getEntity(parentId());if(tow!=null&&position().distanceToSqr(tow.position())<400)box=box.minmax(tow.getBoundingBox().inflate(1));return box;}
 @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){
  fallDistance=0;for(Entity rider:getPassengers())rider.fallDistance=0;return false;
 }
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
  if(!level().isClientSide&&p instanceof ServerPlayer sp){
   if(p.getItemInHand(hand).is(Skiing.ATTACHMENT_TOOL.get())){
    if(loadedSled()!=null||!cargo.isEmpty()){p.displayClientMessage(Component.literal("Empty cargo before packing the trailer."),true);return InteractionResult.CONSUME;}
    if(parent!=null){p.displayClientMessage(Component.literal("Detach the trailer first."),true);return InteractionResult.CONSUME;}
    if(p.mayBuild()){ItemStack item=new ItemStack(carrier()?Skiing.SNOWMOBILE_CARRIER.get():car()?Skiing.VINTAGE_TRAILER.get():Skiing.TRAILER_ITEM.get());if(!p.addItem(item))p.drop(item,false);discard();}
   }else if(carrier()){
    if(p.mayBuild()&&parked()){boolean open=!rampOpen();entityData.set(RAMP,open);level().playSound(null,blockPosition(),open?net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.BLOCKS,.85f,.7f);}else p.displayClientMessage(Component.literal("Stop the trailer before moving the ramp."),true);
   }else CargoMenu.open(sp,cargo,capacity(),()->!isRemoved()&&sp.distanceToSqr(this)<64,car()?"Expedition trailer":"Cargo sled");
  }return InteractionResult.sidedSuccess(level().isClientSide);
 }
 @Override protected void readAdditionalSaveData(CompoundTag t){setCar(t.getBoolean("Car"));setCarrier(t.getBoolean("Carrier"));entityData.set(RAMP,t.getBoolean("Ramp"));if(t.hasUUID("Parent"))parent=t.getUUID("Parent");CargoMenu.load(cargo,t.getList("Items",10));for(int p=0;p<2;p++){ListTag list=t.getList("Cargo"+p,10);for(int j=0;j<list.size();j++){CompoundTag n=list.getCompound(j);int slot=n.getInt("Slot");if(slot>=0&&slot<54)cargo.setItem(p*54+slot,ItemStack.of(n));}}updateLoad();}
 @Override protected void addAdditionalSaveData(CompoundTag t){t.putBoolean("Car",car());t.putBoolean("Carrier",carrier());t.putBoolean("Ramp",rampOpen());if(parent!=null)t.putUUID("Parent",parent);t.put("Items",CargoMenu.save(cargo));}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
