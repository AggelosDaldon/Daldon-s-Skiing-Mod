package com.daldon.skiing;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;

/** Independent vehicle: no inherited snowmobile state or attachment registrations. */
public final class PickupEntity extends Entity {
 public static final int CARGO_SIZE=162,LEFT=1,RIGHT=2,GATE=4;
 public static final int LIGHT_MAIN=1,LIGHT_ROOF=2,LIGHT_BEACON=4,PLOW_DOWN=8;
 public static final double DRIVER_X=7.25/16.0,SEAT_Y=.34,SEAT_Z=-1.625/16.0;
 private static final EntityDataAccessor<Integer> COLOR=id(EntityDataSerializers.INT), OPEN=id(EntityDataSerializers.INT),LOAD=id(EntityDataSerializers.INT),SWITCHES=id(EntityDataSerializers.INT),EQUIPMENT=id(EntityDataSerializers.INT);
 private static final EntityDataAccessor<String> DECALS=id(EntityDataSerializers.STRING);
 private static final EntityDataAccessor<Integer> LIVERY=id(EntityDataSerializers.INT),LIVERY_TINT=id(EntityDataSerializers.INT),SEAT_TINT=id(EntityDataSerializers.INT),GRIME=id(EntityDataSerializers.INT),ROOF_LOAD=id(EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> SPEED=id(EntityDataSerializers.FLOAT),STEER=id(EntityDataSerializers.FLOAT),PITCH=id(EntityDataSerializers.FLOAT),ROLL=id(EntityDataSerializers.FLOAT),HEIGHT=id(EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Boolean> ENGINE=id(EntityDataSerializers.BOOLEAN),BRAKE=id(EntityDataSerializers.BOOLEAN),STARTING=id(EntityDataSerializers.BOOLEAN),ON_SNOW=id(EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Integer> DRIVE_GEAR=id(EntityDataSerializers.INT),RADIO_SERIAL=id(EntityDataSerializers.INT);
 private static final EntityDataAccessor<CompoundTag> MULTIMEDIA=id(EntityDataSerializers.COMPOUND_TAG);
 private static final EntityDataAccessor<CompoundTag> SEATS=id(EntityDataSerializers.COMPOUND_TAG);
 private static final EntityDataAccessor<ItemStack> RADIO_DISC=id(EntityDataSerializers.ITEM_STACK);
 private static final EntityDataAccessor<Boolean> GLOVE_OPEN=id(EntityDataSerializers.BOOLEAN);
 private static <T> EntityDataAccessor<T> id(EntityDataSerializer<T> s){return SynchedEntityData.defineId(PickupEntity.class,s);}
 public final TowLink towing=new TowLink(this);
 private final SnowmobilePhysics physics=new SnowmobilePhysics();
 final SimpleContainer cargo=new SimpleContainer(CARGO_SIZE),roof=new SimpleContainer(27);
 private int controls,lastInput=-100,lerpSteps,lastCockpitUse=-100,starterTicks;
 private final VehicleAudioState audioState=new VehicleAudioState();
 public final com.daldon.skiing.multimedia.MultimediaState multimedia=new com.daldon.skiing.multimedia.MultimediaState(this,MULTIMEDIA);
 public final VehicleCabin cabin=new VehicleCabin(this,2,SEATS,RADIO_DISC,RADIO_SERIAL,GLOVE_OPEN);
 private float ignitionVisual,previousIgnition,plowVisual=1f,previousPlow=1f,beaconAngle,previousBeacon;
 private Player previousDriver;
 private UUID petPassenger,petLoader;private boolean petWasOrdered,petWasSitting;
 private double lx,ly,lz,fallSpeed;
 private float lyaw,damage,posePitch,poseRoll,poseHeight;
 private final float[] opening=new float[3],previousOpening=new float[3];
 private float wheel,previousWheel,visualPitch,visualRoll,visualHeight,prevPitch,prevRoll,prevHeight,visualSteer,prevSteer;
 public PickupEntity(EntityType<? extends PickupEntity> t,Level l){super(t,l);setMaxUpStep(PickupRules.MAX_STEP_UP);blocksBuilding=true;cargo.addListener(c->updateLoad());roof.addListener(c->updateLoad());}
 @Override protected void defineSynchedData(){entityData.define(COLOR,-1);entityData.define(OPEN,0);entityData.define(LOAD,0);entityData.define(SPEED,0f);entityData.define(STEER,0f);entityData.define(PITCH,0f);entityData.define(ROLL,0f);entityData.define(HEIGHT,0f);entityData.define(ENGINE,false);entityData.define(SWITCHES,0);entityData.define(EQUIPMENT,0);entityData.define(BRAKE,false);entityData.define(STARTING,false);entityData.define(ON_SNOW,false);entityData.define(DRIVE_GEAR,0);entityData.define(SEATS,new CompoundTag());entityData.define(MULTIMEDIA,new CompoundTag());entityData.define(RADIO_DISC,ItemStack.EMPTY);entityData.define(RADIO_SERIAL,0);entityData.define(GLOVE_OPEN,false);entityData.define(DECALS,LiveryDesign.EMPTY);entityData.define(LIVERY,0);entityData.define(LIVERY_TINT,0);entityData.define(SEAT_TINT,-1);entityData.define(GRIME,0);entityData.define(ROOF_LOAD,0);}
 public boolean applyLivery(Player p,String design,int seat){
  if(level().isClientSide||isRemoved()||Math.abs(speed())>.05||p.isPassenger()||!p.mayBuild()||p.distanceToSqr(this)>64||!p.getMainHandItem().is(Skiing.LIVERY_TOOL.get()))return false;
  entityData.set(DECALS,LiveryDesign.valid(design));entityData.set(LIVERY,0);entityData.set(LIVERY_TINT,0);entityData.set(SEAT_TINT,Mth.clamp(seat,-1,15));return true;
 }
 public String decals(){return entityData.get(DECALS);}
 public int livery(){return entityData.get(LIVERY);}
 public int liveryTint(){return entityData.get(LIVERY_TINT);}
 public int seatTint(){return entityData.get(SEAT_TINT);}
 public int grime(){return entityData.get(GRIME);}
 public boolean cabinLight(){return switchOn(32);}
 public BlockPos cabinLampPos(){return BlockPos.containing(getX(),getY()+1.6,getZ());}
 public BlockPos beaconLampPos(){return BlockPos.containing(getX(),getY()+3.0,getZ());}
 public int color(){return entityData.get(COLOR);}
 public void setColor(int id){entityData.set(COLOR,id>=0&&id<16?id:-1);}
 public float speed(){return entityData.get(SPEED);}
 public boolean engine(){return entityData.get(ENGINE);}
 public boolean starting(){return entityData.get(STARTING);}
 public boolean onSnow(){return entityData.get(ON_SNOW);}
 public int driveGear(){return entityData.get(DRIVE_GEAR);}
 public boolean switchOn(int bit){return (entityData.get(SWITCHES)&bit)!=0;}
 public boolean lights(){return switchOn(LIGHT_MAIN);}
 public boolean hasEquipment(PickupEquipment gear){return !gear.optional()||(entityData.get(EQUIPMENT)&gear.bit)!=0;}
 public boolean roofLights(){return hasEquipment(PickupEquipment.ROOF_LIGHTS)&&switchOn(LIGHT_ROOF);}
 public boolean beacon(){return hasEquipment(PickupEquipment.BEACON)&&switchOn(LIGHT_BEACON);}
 public boolean plowDown(){return hasEquipment(PickupEquipment.PLOW)&&switchOn(PLOW_DOWN);}
 public boolean anyLights(){return lights()||roofLights()||beacon()||camperInstalled()&&multimedia.flag(com.daldon.skiing.multimedia.MultimediaState.EXTERIOR_LIGHT);}
 public float ignition(float partial){return Mth.lerp(partial,previousIgnition,ignitionVisual);}
 public float plowLift(float partial){return Mth.lerp(partial,previousPlow,plowVisual);}
 public float beaconAngle(float partial){return Mth.lerp(partial,previousBeacon,beaconAngle);}
 public boolean brake(){return entityData.get(BRAKE);}
 public int roofStage(){return entityData.get(ROOF_LOAD);}
 public int cargoStage(){return entityData.get(LOAD);}
 public boolean open(int bit){return (entityData.get(OPEN)&bit)!=0;}
 public float door(int bit,float part){int index=bit==LEFT?0:bit==RIGHT?1:2;return level().isClientSide?Mth.lerp(part,previousOpening[index],opening[index]):opening[index];}
 public float wheel(float part){return Mth.lerp(part,previousWheel,wheel);}
 public float steer(float part){return level().isClientSide?Mth.lerp(part,prevSteer,visualSteer):entityData.get(STEER);}
 public float pitch(float part){return level().isClientSide?Mth.lerp(part,prevPitch,visualPitch):entityData.get(PITCH);}
 public float roll(float part){return level().isClientSide?Mth.lerp(part,prevRoll,visualRoll):entityData.get(ROLL);}
 public float height(float part){return level().isClientSide?Mth.lerp(part,prevHeight,visualHeight):entityData.get(HEIGHT);}
 public Player driver(){return cabin.driver();}
 public int seatIndex(Entity e){return cabin.seat(e);}
 public Mob pet(){for(Entity e:getPassengers())if(e instanceof Mob mob)return mob;return null;}
 private boolean loadPet(ServerPlayer player,Mob mob){
  if(pet()!=null||getPassengers().size()>=2||!open(RIGHT)&&!open(LEFT))return false;
  boolean wasOrdered=mob instanceof TamableAnimal t&&t.isOrderedToSit(),wasSitting=mob instanceof TamableAnimal t&&t.isInSittingPose();
  if(mob.getLeashHolder()!=player||!mob.isAlive()||mob.isPassenger()||!PickupPetSeat.mount(player,this,mob))return false;
  petPassenger=mob.getUUID();petLoader=player.getUUID();petWasOrdered=wasOrdered;petWasSitting=wasSitting;
  
  if(mob instanceof TamableAnimal t){t.setOrderedToSit(true);t.setInSittingPose(true);}
  PickupPetSeat.clear(player);return true;
 }
 @Override protected void removePassenger(Entity e){
  super.removePassenger(e);
  if(petPassenger!=null&&petPassenger.equals(e.getUUID())){
   if(!level().isClientSide&&e instanceof Mob m)PickupPetSeat.restore(m);
   if(!level().isClientSide&&e instanceof TamableAnimal t){t.setOrderedToSit(petWasOrdered);t.setInSittingPose(petWasSitting);}
   petPassenger=null;petLoader=null;
  }
 }
 private boolean mayUnloadPet(Player p,Mob mob){return p.getUUID().equals(petLoader)||mob instanceof TamableAnimal t&&t.isOwnedBy(p)||p.getAbilities().instabuild;}
 public void input(Player p,int keys){if(driver()==p){controls=keys&31;lastInput=tickCount;}}
 private void updateLoad(){
  if(level().isClientSide)return;
  int filled=0;for(int i=0;i<CARGO_SIZE;i++)if(!cargo.getItem(i).isEmpty())filled++;
  entityData.set(LOAD,VintageRules.stage(filled,108));int r=0;for(int i=0;i<roof.getContainerSize();i++)if(!roof.getItem(i).isEmpty())r++;entityData.set(ROOF_LOAD,VintageRules.stage(r,27));
 }
 private void toggle(int bit){setOpen(bit,!open(bit));}
 private void setOpen(int bit,boolean value){
  if(open(bit)==value)return;entityData.set(OPEN,value?entityData.get(OPEN)|bit:entityData.get(OPEN)&~bit);
  var event=bit==GATE?(value?Skiing.PICKUP_GATE_OPEN:Skiing.PICKUP_GATE_CLOSE):(value?Skiing.PICKUP_DOOR_OPEN:Skiing.PICKUP_DOOR_CLOSE);
  level().playSound(null,blockPosition(),event.get(),SoundSource.NEUTRAL,value?.83f:1.0f,.97f+random.nextFloat()*.06f);
 }
 private boolean supported(){return level().getBlockCollisions(this,getBoundingBox().move(0,-.045,0)).iterator().hasNext();}
 private double supportDrop(){
  AABB box=getBoundingBox();double maxDrop=TerrainPose.MAX_STEP_DOWN;
  AABB scan=new AABB(box.minX,box.minY-maxDrop-.01,box.minZ,box.maxX,box.minY+.02,box.maxZ);
  double top=Double.NEGATIVE_INFINITY;
  for(var shape:level().getBlockCollisions(this,scan))for(AABB b:shape.toAabbs())if(b.maxY<=box.minY+.02)top=Math.max(top,b.maxY);
  return Double.isFinite(top)?Math.max(0,box.minY-top):Double.POSITIVE_INFINITY;
 }
 private Block ground(){
  for(double dep:new double[]{.02,-.16,-.45,-1.02}){
   var s=level().getBlockState(BlockPos.containing(getX(),getY()+dep,getZ()));
   if(!s.isAir()&&!s.is(Skiing.SNOWMOBILE_LIGHT.get()))return s.getBlock();
  }return Blocks.SNOW_BLOCK;
 }
 private boolean wallAhead(double dx,double dz){
  double length=Math.hypot(dx,dz);if(length<.001)return false;
  Vec3 forward=new Vec3(dx/length,0,dz/length);Vec3 nose=position().add(forward.scale(1.90+length));
  // Narrow upper bumper probe avoids driving through walls beyond the central collision box.
  AABB probe=new AABB(nose.x-.39,nose.y+PickupRules.MAX_STEP_UP+.015,nose.z-.39,nose.x+.39,nose.y+2.18,nose.z+.39);
  return level().getBlockCollisions(this,probe).iterator().hasNext();
 }
 @Override public void tick(){
  super.tick();var walking=multimedia.collectWalking();multimedia.tick();
  if(level().isClientSide){
   cabin.clientTick();
   for(int i=0;i<3;i++){previousOpening[i]=opening[i];opening[i]=Mth.approach(opening[i],open(1<<i)?1:0,.14f);}
   previousWheel=wheel;wheel+=speed()/.46875f;
   previousIgnition=ignitionVisual;ignitionVisual=Mth.approach(ignitionVisual,engine()?1f:0f,.19f);
   previousPlow=plowVisual;plowVisual=Mth.approach(plowVisual,plowDown()?0f:1f,.14f);
   previousBeacon=beaconAngle;if(beacon())beaconAngle+=.38f;
   prevPitch=visualPitch;prevRoll=visualRoll;prevHeight=visualHeight;prevSteer=visualSteer;
   visualPitch=Mth.approach(visualPitch,entityData.get(PITCH),1.25f);visualRoll=Mth.approach(visualRoll,entityData.get(ROLL),1.2f);visualSteer=Mth.approach(visualSteer,entityData.get(STEER),.26f);
   double prevBase=getY();
   if(lerpSteps>0){setPos(Mth.lerp(1d/lerpSteps,getX(),lx),Mth.lerp(1d/lerpSteps,getY(),ly),Mth.lerp(1d/lerpSteps,getZ(),lz));setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}
   visualHeight=TerrainPose.smoothOffset(visualHeight,prevBase,getY(),entityData.get(HEIGHT),.11f);multimedia.carryWalking(walking);return;
  }
  for(int i=0;i<3;i++)opening[i]=Mth.approach(opening[i],open(1<<i)?1:0,.14f);
  Player driver=driver();if(driver!=previousDriver){controls=0;lastInput=-100;previousDriver=driver;}
  if(driver==null||tickCount-lastInput>12)controls=0;
  if(pet() instanceof TamableAnimal t)t.setInSittingPose(true);
  boolean water=isInWater();if(water&&isUnderWater()&&driver!=null){ejectPassengers();driver=null;controls=0;}
  if(starterTicks>0&&--starterTicks==0)entityData.set(STARTING,false);
  boolean powered=engine()&&!starting()&&driver!=null&&!water;
  boolean movingInput=powered&&(controls&3)!=0;if(movingInput&&multimedia.tentDeployed())multimedia.warnDrive();
  int closing=PickupRules.autoCloseMask(driver!=null,movingInput||Math.abs(speed())>.045f);for(int bit:new int[]{LEFT,RIGHT,GATE})if((closing&bit)!=0)setOpen(bit,false);
  boolean on=supported(),near=!on&&!water&&!isNoGravity()&&TerrainPose.isStepDown(supportDrop());
  if(on)setOnGround(true);
  Block block=ground();boolean snow=block instanceof SnowLayerBlock||block==Blocks.SNOW_BLOCK||block==Blocks.POWDER_SNOW||block.defaultBlockState().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,new net.minecraft.resources.ResourceLocation(Skiing.ID,"snowmobile_snow")));
  boolean ice=block==Blocks.ICE||block==Blocks.PACKED_ICE||block==Blocks.BLUE_ICE||block==Blocks.FROSTED_ICE;
  SnowmobilePhysics.Surface surface=ice?SnowmobilePhysics.ICE:snow?SnowmobilePhysics.SNOW:SnowmobilePhysics.LAND;
  if(plowDown()){
   surface=new SnowmobilePhysics.Surface(Math.min(.28f,surface.topSpeed()),surface.grip(),surface.rollingDrag());
   physics.limitBoost();
   if(powered&&driver instanceof ServerPlayer sp&&sp.mayBuild()&&(controls&1)!=0)clearSnow(sp);
  }
  var motion=physics.tick(surface,getYRot(),on||near,powered,water,multimedia.tentDeployed()||com.daldon.skiing.multimedia.ModuleSleep.occupied(this)?0:plowDown()?controls&15:controls);
  setYRot(Mth.wrapDegrees(getYRot()+motion.yawChange()*.72f));entityData.set(STEER,motion.steering());
  if(driver!=null)driver.setYBodyRot(getYRot());
  if(on||near)fallSpeed=-.10;else fallSpeed=Math.max(-1.18,fallSpeed-.08);
  if(water)fallSpeed=Math.max(-.12,fallSpeed);if(isNoGravity())fallSpeed=0;
  Vec3 before=position();
  Vec3 towMotion=towing.limitMove(motion.x(),motion.z());double dx=towMotion.x,dz=towMotion.z;boolean crashed=wallAhead(dx,dz);
  if(crashed){dx=0;dz=0;}
  int steps=Math.max(1,(int)Math.ceil(Math.hypot(dx,dz)/.21));boolean follow=on||near;
  for(int i=0;i<steps;i++){
   double dy=follow&&!water&&!isNoGravity()?-.10:fallSpeed/steps;
   move(MoverType.SELF,new Vec3(dx/steps,dy,dz/steps));crashed|=horizontalCollision;
   boolean support=supported();
   if(follow&&!water&&!isNoGravity()&&!support){double drop=supportDrop();if(TerrainPose.isStepDown(drop)&&drop>.001){move(MoverType.SELF,new Vec3(0,-drop-.002,0));support=supported();}}
   follow=support;if(horizontalCollision)break;
  }
  Vec3 travelled=position().subtract(before);physics.afterMove(travelled.x,travelled.z,crashed);if(follow)fallSpeed=0;
  if(Math.abs(physics.actualSpeed())>.02||tickCount%3==0||!follow){
   var target=PickupTerrain.pose(this);
   posePitch=Mth.approach(posePitch,target.pitch(),1.35f);poseRoll=Mth.approach(poseRoll,target.roll(),1.15f);
   poseHeight=TerrainPose.smoothOffset(poseHeight,before.y,getY(),target.height(),.12f);
   entityData.set(PITCH,posePitch);entityData.set(ROLL,poseRoll);entityData.set(HEIGHT,poseHeight);
  }
  entityData.set(SPEED,physics.actualSpeed());entityData.set(BRAKE,powered&&(controls&2)!=0&&physics.actualSpeed()>=0);
  // Match the exact snow surface used by the vehicle physics, including seasonal snow tags.
  entityData.set(ON_SNOW,follow&&snow&&!water);
  int shift=audioState.update(engine()&&!starting(),physics.actualSpeed(),powered?controls:0);
  entityData.set(DRIVE_GEAR,audioState.direction());
  if(shift!=0)level().playSound(null,getX(),getY()+1,getZ(),Skiing.PICKUP_SHIFT.get(),SoundSource.NEUTRAL,.78f,1f);
  if(anyLights())for(BlockPos p:lightPositions())if(level().hasChunkAt(p)&&level().getBlockState(p).isAir()){
   int intensity=15;
   level().setBlock(p,Skiing.SNOWMOBILE_LIGHT.get().defaultBlockState().setValue(SnowmobileLightBlock.LEVEL,intensity),Block.UPDATE_ALL);
  }
  if(grime()!=0)entityData.set(GRIME,0);
  PickupPetSeat.syncDogSeat(this,false);
  towing.tick();
  setDeltaMovement(travelled.x,fallSpeed,travelled.z);com.daldon.skiing.multimedia.VehicleBodyCollision.impacts(this,before,driver);multimedia.carryWalking(walking);
 }
 private void clearSnow(ServerPlayer player){
  Vec3 forward=Vec3.directionFromRotation(0,getYRot()),side=new Vec3(forward.z,0,-forward.x);
  Set<BlockPos> cleared=new HashSet<>();
  // The actual blade spans 60 model pixels, and clears only snow layers.
  for(double x=-1.65;x<=1.651;x+=.55)for(double ahead:new double[]{2.53,2.85})for(int y=0;y<=1;y++){
   BlockPos pos=BlockPos.containing(position().add(forward.scale(ahead)).add(side.scale(x)).add(0,y-.20,0));
   if(!cleared.add(pos)||!level().hasChunkAt(pos)||!(level().getBlockState(pos).getBlock() instanceof SnowLayerBlock))continue;
   if(net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(level(),player.gameMode.getGameModeForPlayer(),player,pos)!=-1)level().destroyBlock(pos,false,player);
  }
 }
 public int lightLevelAt(BlockPos pos){
  if(!anyLights())return 0;
  return lightPositions().contains(pos)?15:0;
 }
 private int lightCacheTick=-1;private Vec3 lightCachePosition;private float lightCacheYaw;private int lightCacheMask;private Set<BlockPos> lightCache=Set.of();
 public Set<BlockPos> lightPositions(){
  int mask=(lights()?1:0)|(roofLights()?2:0)|(multimedia.flag(com.daldon.skiing.multimedia.MultimediaState.EXTERIOR_LIGHT)?4:0);if(lightCacheTick==tickCount&&position().equals(lightCachePosition)&&getYRot()==lightCacheYaw&&mask==lightCacheMask)return lightCache;
  Set<BlockPos> result=new HashSet<>();float yaw=(float)-Math.toRadians(getYRot());
  if(lights())for(double z:new double[]{2.1,4,6.1,8.3,10.2})for(double x:new double[]{-.7,.7})lightAt(result,new Vec3(x,.85+height(1),z),yaw);
  if(roofLights())for(double z:new double[]{2.5,5,7.5,10,12.5})for(double x:new double[]{-1.6,0,1.6})lightAt(result,new Vec3(x,1.85+height(1),z),yaw);

  
  if(camperInstalled()&&multimedia.flag(com.daldon.skiing.multimedia.MultimediaState.EXTERIOR_LIGHT))for(double x:new double[]{-3.1,3.1,-5.3,5.3})lightAt(result,new Vec3(x,1.5+height(1),-35.5/16),yaw);

  lightCacheTick=tickCount;lightCachePosition=position();lightCacheYaw=getYRot();lightCacheMask=mask;lightCache=Set.copyOf(result);return lightCache;
 }
 private void lightAt(Set<BlockPos> result,Vec3 local,float yaw){
  BlockPos base=BlockPos.containing(position().add(local.yRot(yaw)));
  for(int up=0;up<2;up++){BlockPos p=base.above(up);if(!level().hasChunkAt(p))break;var state=level().getBlockState(p);if(state.isAir()||state.is(Skiing.SNOWMOBILE_LIGHT.get())){result.add(p);break;}}
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=2;}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(5,3.8,5);}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean canBeCollidedWith(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof com.daldon.skiing.multimedia.ShelterPassenger?getPassengers().stream().filter(q->q instanceof com.daldon.skiing.multimedia.ShelterPassenger).count()<2:cabin.canAdd(e);}
 @Override protected void addPassenger(Entity e){super.addPassenger(e);if(!(e instanceof com.daldon.skiing.multimedia.ShelterPassenger))cabin.added(e);}
 @Override public boolean shouldRiderSit(){return true;}
 @Override protected void positionRider(Entity e,MoveFunction move){
  if(!hasPassenger(e))return;
  if(e instanceof com.daldon.skiing.multimedia.ShelterPassenger a){if(!level().isClientSide){Vec3 pos=a.world(this);move.accept(e,pos.x,pos.y,pos.z);}return;}
  Vec3 v=new Vec3((cabin.seat(e)&1)==0?DRIVER_X:-DRIVER_X,e instanceof Mob?1.06:SEAT_Y,SEAT_Z);
  v=v.zRot((float)Math.toRadians(roll(1))).xRot((float)Math.toRadians(pitch(1))).yRot((float)-Math.toRadians(getYRot()));
  move.accept(e,getX()+v.x,getY()+v.y+height(1),getZ()+v.z);e.fallDistance=0;
  if(e instanceof Mob mob){mob.setYRot(getYRot());mob.setYBodyRot(getYRot());mob.setYHeadRot(getYRot());}
 }
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity e){
  Vec3 exit=cabin.exit(e);return exit!=null?exit:position().add(0,2.4,0);
 }
 public boolean canInstallCamper(){return cargo.isEmpty()&&roof.isEmpty()&&!towing.linked();}
 public void closeCamperBed(){setOpen(GATE,false);}
 public boolean camperInstalled(){return multimedia.installed(com.daldon.skiing.multimedia.MultimediaState.Feature.CAMPER);}
 boolean cargoAccessible(Player p){return !camperInstalled()&&!isRemoved()&&open(GATE)&&!p.isPassenger()&&Math.abs(speed())<.05&&p.distanceToSqr(this)<64;}
 ItemStack asItem(){return new ItemStack(color()<0?Skiing.PICKUP.get():Skiing.PICKUP_COLORS.get(DyeColor.byId(color())).get());}
 @Override public ItemStack getPickResult(){return asItem();}
 public InteractionResult interactPart(Player p,int part){
  if(p.isSpectator())return InteractionResult.PASS;
  InteractionResult addon=com.daldon.skiing.multimedia.ExpeditionAttachment.install(p,this);if(addon!=InteractionResult.PASS)return addon;
  InteractionResult workshop=VehicleWorkshop.interact(p,this);if(workshop!=InteractionResult.PASS)return workshop;
  // Occupants may interact with either real hinged door, including the open panel, from inside.
  if(p.getVehicle()==this&&PickupPicking.isInteriorDoor(part)){
   if(level().isClientSide)return InteractionResult.SUCCESS;
   if(tickCount-lastCockpitUse<4)return InteractionResult.CONSUME;
   lastCockpitUse=tickCount;
   if(Math.abs(speed())>.05f){p.displayClientMessage(Component.literal("Stop the vehicle before opening a door."),true);return InteractionResult.CONSUME;}
   toggle(part);return InteractionResult.CONSUME;
  }
  if(PickupPicking.isCockpit(part)){
   if(!cabin.access(p))return InteractionResult.PASS;
   if(level().isClientSide)return InteractionResult.SUCCESS;
   if(tickCount-lastCockpitUse<4)return InteractionResult.CONSUME;
   lastCockpitUse=tickCount;
   if(part==com.daldon.skiing.multimedia.MultimediaParts.TENT_DEPLOY){if(p instanceof ServerPlayer sp)multimedia.toggleTent(sp);return InteractionResult.CONSUME;}
   if(part==com.daldon.skiing.multimedia.MultimediaParts.DISPLAY){if(!p.isPassenger()&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get()))com.daldon.skiing.multimedia.ExpeditionAttachment.remove(p,this,com.daldon.skiing.multimedia.MultimediaState.Feature.DISPLAY);else if(p instanceof ServerPlayer sp)multimedia.open(sp);return InteractionResult.CONSUME;}
   if(part==VehicleCabin.RADIO){cabin.clickRadio(p);return InteractionResult.CONSUME;}
   if(part==VehicleCabin.GLOVE){if(p instanceof ServerPlayer sp)cabin.openGlove(sp);return InteractionResult.CONSUME;}
   if(part==PickupPicking.HORN){level().playSound(null,getX(),getY()+1.1,getZ(),Skiing.PICKUP_HORN.get(),SoundSource.NEUTRAL,1.35f,1f);return InteractionResult.CONSUME;}
   if(part==PickupPicking.TOW_BUTTON){towing.toggle(p);return InteractionResult.CONSUME;}
   if(part==PickupPicking.CABIN_LIGHT){entityData.set(SWITCHES,entityData.get(SWITCHES)^32);return InteractionResult.CONSUME;}
   if(part==PickupPicking.IGNITION){
    boolean on=!engine();entityData.set(ENGINE,on);
    starterTicks=on?VehicleAudioState.START_TICKS:0;entityData.set(STARTING,on);audioState.reset();entityData.set(DRIVE_GEAR,0);
    level().playSound(null,blockPosition(),(on?Skiing.PICKUP_START:Skiing.PICKUP_STOP).get(),SoundSource.NEUTRAL,.8f,1f);
    p.displayClientMessage(Component.literal(on?"Engine started":"Engine stopped"),true);
   }else{
    int bit=1<<(part-PickupPicking.SWITCH_1);
    PickupEquipment required=switch(bit){case LIGHT_ROOF->PickupEquipment.ROOF_LIGHTS;case LIGHT_BEACON->PickupEquipment.BEACON;case PLOW_DOWN->PickupEquipment.PLOW;default->null;};
    if(required!=null&&!hasEquipment(required)){p.displayClientMessage(Component.literal(required.label+" is not installed."),true);return InteractionResult.CONSUME;}
    entityData.set(SWITCHES,entityData.get(SWITCHES)^bit);
    level().playSound(null,blockPosition(),Skiing.PICKUP_SWITCH.get(),SoundSource.NEUTRAL,.7f,1f);
    String label=switch(bit){case LIGHT_MAIN->"Headlights";case LIGHT_ROOF->"Roof lights";case LIGHT_BEACON->"Beacon";default->"Snow plow";};
    p.displayClientMessage(Component.literal(label+(bit==PLOW_DOWN?(plowDown()?" lowered":" raised"):(switchOn(bit)?" on":" off"))),true);
   }
   return InteractionResult.CONSUME;
  }
  if(p.isPassenger())return InteractionResult.PASS;
  if(level().isClientSide)return InteractionResult.SUCCESS;
  if(Math.abs(speed())>.05)return InteractionResult.CONSUME;
  if(TrailerItem.matches(p.getMainHandItem(),true)){
   if(p.mayBuild()&&towing.install(true,p.getMainHandItem().getItem() instanceof TrailerItem trailerItem&&trailerItem.carrier())&&!p.getAbilities().instabuild)p.getMainHandItem().shrink(1);
   return InteractionResult.CONSUME;
  }
  if(TrailerItem.matches(p.getMainHandItem(),false)){p.displayClientMessage(Component.literal("This sled is for a snowmobile."),true);return InteractionResult.CONSUME;}
  if(p.getMainHandItem().is(Skiing.LIVERY_TOOL.get())){
   return InteractionResult.CONSUME;
  }
  if(VehicleAttachmentItem.wrongVehicle(p.getMainHandItem(),this)){
   p.displayClientMessage(Component.translatable("attachment.daldonsskiing.incompatible"),true);return InteractionResult.CONSUME;
  }
  PickupEquipment held=PickupEquipment.held(p.getMainHandItem());
  if(held!=null){
   if(held==PickupEquipment.RACK&&multimedia.installed(com.daldon.skiing.multimedia.MultimediaState.Feature.ROOF_TENT)){p.displayClientMessage(Component.literal("Remove the roof tent first."),true);return InteractionResult.CONSUME;}
   if(!p.mayBuild())return InteractionResult.CONSUME;
   if(hasEquipment(held)){p.displayClientMessage(Component.literal(held.label+" is already installed."),true);return InteractionResult.CONSUME;}
   entityData.set(EQUIPMENT,entityData.get(EQUIPMENT)|held.bit);
   if(!p.getAbilities().instabuild)p.getMainHandItem().shrink(1);
   level().playSound(null,blockPosition(),Skiing.PICKUP_SWITCH.get(),SoundSource.NEUTRAL,.8f,.8f);
   p.displayClientMessage(Component.literal(held.label+" installed"),true);return InteractionResult.CONSUME;
  }
  PickupEquipment gear=PickupEquipment.part(part);
  if(gear!=null){
   if(p.mayBuild()&&hasEquipment(gear)&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get())){
    if(gear==PickupEquipment.RACK&&!roof.isEmpty()){p.displayClientMessage(Component.literal("Empty roof cargo first."),true);return InteractionResult.CONSUME;}
    entityData.set(EQUIPMENT,entityData.get(EQUIPMENT)&~gear.bit);clearUnavailableSwitches();
    ItemStack item=new ItemStack(gear.item());if(!p.addItem(item))p.drop(item,false);
    p.displayClientMessage(Component.literal(gear.label+" removed"),true);
   }else if(gear==PickupEquipment.RACK&&p instanceof ServerPlayer sp&&hasEquipment(gear))CargoMenu.open(sp,roof,27,()->!isRemoved()&&!sp.isPassenger()&&sp.distanceToSqr(this)<64&&hasEquipment(gear)&&Math.abs(speed())<.05,"Roof cargo");
   return InteractionResult.CONSUME;
  }
  if(part==LEFT||part==RIGHT||part==GATE){if(part==GATE&&camperInstalled())return InteractionResult.CONSUME;if(p.mayBuild())toggle(part);return InteractionResult.CONSUME;}
  if(part==PickupPicking.BED){
   if(camperInstalled()){p.displayClientMessage(Component.literal("The camper replaces the pickup bed."),true);return InteractionResult.CONSUME;}
   if(!open(GATE)){if(p.mayBuild())setOpen(GATE,true);return InteractionResult.CONSUME;}
   if(cargoAccessible(p)&&p instanceof ServerPlayer sp)CargoMenu.open(sp,cargo,108,()->cargoAccessible(sp),"Pickup bed");
   return InteractionResult.CONSUME;
  }
  if(part==PickupPicking.BODY&&p.isShiftKeyDown()&&p.getMainHandItem().isEmpty()&&p.mayBuild()){
   if(!isVehicle()&&!towing.linked()&&cargo.isEmpty()&&roof.isEmpty()&&cabin.empty()&&multimedia.data().getInt("Features")==0){
    ItemStack stack=asItem();if(!p.addItem(stack))p.drop(stack,false);
    for(PickupEquipment installed:PickupEquipment.values())if(installed.optional()&&hasEquipment(installed)){ItemStack item=new ItemStack(installed.item());if(!p.addItem(item))p.drop(item,false);}discard();
   }else p.displayClientMessage(Component.literal("Empty all storage and eject the CD before packing the vehicle."),true);
   return InteractionResult.CONSUME;
  }
  if(VehicleCabin.seatPart(part)){
   if(!cabin.anyDoor()){p.displayClientMessage(Component.literal("Open a door first, then click a seat."),true);return InteractionResult.CONSUME;}
   int seat=part-VehicleCabin.SEAT_FIRST;
   if(p instanceof ServerPlayer sp&&seat==1){
    Mob onboard=pet();
    if(onboard!=null&&p.isShiftKeyDown()&&mayUnloadPet(p,onboard)){onboard.stopRiding();p.displayClientMessage(Component.literal("Pet got out of the pickup."),true);return InteractionResult.CONSUME;}
    Mob selected=PickupPetSeat.selected(sp,this);
    if(selected!=null){if(cabin.available(seat)&&cabin.reserve(selected,seat,()->loadPet(sp,selected)))p.displayClientMessage(Component.literal("Pet seated."),true);else p.displayClientMessage(Component.literal("Passenger seat occupied or pet refused mounting."),true);return InteractionResult.CONSUME;}
   }
   if(p.isShiftKeyDown())return InteractionResult.CONSUME;
   if(cabin.board(p,seat)){setOpen(GATE,false);p.displayClientMessage(Component.literal("Open your door before pressing Shift to exit."),true);}
   else p.displayClientMessage(Component.literal("That seat is occupied."),true);
   return InteractionResult.CONSUME;
  }
  return InteractionResult.PASS;
 }
 @Override public InteractionResult interactAt(Player p,Vec3 hit,InteractionHand hand){
  if(hand!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
  var pick=PickupPicking.select(p);return pick!=null&&pick.entity()==this?interactPart(p,pick.part()):InteractionResult.PASS;
 }
 @Override public InteractionResult interact(Player p,InteractionHand hand){return InteractionResult.PASS;}
 @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){
  fallDistance=0;for(Entity rider:getPassengers())rider.fallDistance=0;return false;
 }
 @Override public boolean hurt(DamageSource s,float amount){
  if(s.getEntity() instanceof Player p&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get())){
   if(!level().isClientSide&&p instanceof ServerPlayer sp){var selection=com.daldon.skiing.multimedia.ModulePicking.select(p);if(selection!=null&&selection.car()==this&&selection.part()>=com.daldon.skiing.multimedia.MultimediaParts.DISPLAY&&selection.part()<=com.daldon.skiing.multimedia.MultimediaParts.CAMPER)com.daldon.skiing.multimedia.ModulePicking.interact(sp,selection);}
   return false;
  }
  if(WinterSafety.isFall(s)||isInvulnerableTo(s)||isRemoved())return false;if(level().isClientSide)return true;
  if(s.getEntity() instanceof Player p&&!p.mayBuild())return false;
  damage+=amount;if(damage>=30||s.getEntity() instanceof Player p&&p.getAbilities().instabuild){
   ejectPassengers();towing.detach();cabin.drop();multimedia.modules.drop();for(var a:com.daldon.skiing.multimedia.MultimediaState.Feature.values())if(multimedia.installed(a))spawnAtLocation(multimedia.attachmentItem(a));Containers.dropContents(level(),this,cargo);Containers.dropContents(level(),this,roof);
   if(level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOENTITYDROPS)&&!(s.getEntity() instanceof Player p&&p.getAbilities().instabuild)){spawnAtLocation(asItem());for(PickupEquipment gear:PickupEquipment.values())if(gear.optional()&&hasEquipment(gear))spawnAtLocation(new ItemStack(gear.item()));}discard();
  }return true;
 }
 private void clearUnavailableSwitches(){
  int bits=LIGHT_MAIN;
  if(hasEquipment(PickupEquipment.ROOF_LIGHTS))bits|=LIGHT_ROOF;
  if(hasEquipment(PickupEquipment.BEACON))bits|=LIGHT_BEACON;
  if(hasEquipment(PickupEquipment.PLOW))bits|=PLOW_DOWN;
  entityData.set(SWITCHES,entityData.get(SWITCHES)&(bits|32));
 }
 @Override protected void addAdditionalSaveData(CompoundTag t){
  towing.save(t);cabin.save(t);multimedia.save(t);t.putString("Decals",decals());t.putInt("Livery",livery());t.putInt("LiveryTint",liveryTint());t.putInt("SeatTint",seatTint());t.putInt("Grime",grime());
  if(petPassenger!=null){t.putUUID("PetPassenger",petPassenger);if(petLoader!=null)t.putUUID("PetLoader",petLoader);t.putBoolean("PetWasOrdered",petWasOrdered);t.putBoolean("PetWasSitting",petWasSitting);}
  t.putInt("Equipment",entityData.get(EQUIPMENT));
  t.putBoolean("Engine",engine());t.putInt("Switches",entityData.get(SWITCHES));
  t.putInt("Color",color());t.putInt("Open",entityData.get(OPEN));t.putFloat("Damage",damage);
  ListTag list=new ListTag();for(int i=0;i<CARGO_SIZE;i++)if(!cargo.getItem(i).isEmpty()){CompoundTag q=new CompoundTag();q.putInt("Slot",i);cargo.getItem(i).save(q);list.add(q);}t.put("Cargo",list);t.put("Roof",CargoMenu.save(roof));
 }
 @Override protected void readAdditionalSaveData(CompoundTag t){
  towing.load(t);multimedia.load(t);cabin.load(t);entityData.set(DECALS,t.contains("Decals")?LiveryDesign.valid(t.getString("Decals")):LiveryDesign.migrate(t.getInt("Livery"),t.getInt("LiveryTint")));entityData.set(LIVERY,Mth.clamp(t.getInt("Livery"),0,LiveryTool.PATTERNS.length-1));entityData.set(LIVERY_TINT,t.getInt("LiveryTint")&15);entityData.set(SEAT_TINT,t.contains("SeatTint")?Mth.clamp(t.getInt("SeatTint"),-1,15):-1);entityData.set(GRIME,t.getInt("Grime")&0xffffff);
  if(t.hasUUID("PetPassenger")){petPassenger=t.getUUID("PetPassenger");petLoader=t.hasUUID("PetLoader")?t.getUUID("PetLoader"):null;petWasOrdered=t.getBoolean("PetWasOrdered");petWasSitting=t.getBoolean("PetWasSitting");}
  // Previously placed 0.1.14 trucks already owned all of these visible parts.
  entityData.set(EQUIPMENT,t.contains("Equipment")?t.getInt("Equipment")&PickupEquipment.OPTIONAL:PickupEquipment.OPTIONAL&~PickupEquipment.RACK.bit);
  entityData.set(ENGINE,t.getBoolean("Engine"));entityData.set(SWITCHES,t.getInt("Switches")&47);clearUnavailableSwitches();
  setColor(t.contains("Color")?t.getInt("Color"):-1);entityData.set(OPEN,t.getInt("Open")&7);damage=t.getFloat("Damage");
  ListTag items=t.getList("Cargo",10);for(int i=0;i<items.size();i++){CompoundTag q=items.getCompound(i);int slot=q.getInt("Slot");if(slot>=0&&slot<CARGO_SIZE)cargo.setItem(slot,ItemStack.of(q));}CargoMenu.load(roof,t.getList("Roof",10));updateLoad();
 }
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
