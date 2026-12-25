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
public final class VintageEntity extends Entity {
 public static final int CARGO_SIZE=81,LEFT=1,RIGHT=2,GATE=4;
 public static final int LIGHT_ROOF=1,LIGHT_BEACON=2,PLOW_DOWN=4,LIGHT_MAIN=8;
 public static final double DRIVER_X=6.5/16.0,SEAT_Y=VintageRules.SEAT_Y,SEAT_Z=-2/16.0;
 private static final EntityDataAccessor<Integer> COLOR=id(EntityDataSerializers.INT), OPEN=id(EntityDataSerializers.INT),LOAD=id(EntityDataSerializers.INT),SWITCHES=id(EntityDataSerializers.INT),EQUIPMENT=id(EntityDataSerializers.INT), ROOF_LOAD=id(EntityDataSerializers.INT), TRAILER_LOAD=id(EntityDataSerializers.INT);
 private static final EntityDataAccessor<String> DECALS=id(EntityDataSerializers.STRING);
 private static final EntityDataAccessor<Integer> LIVERY=id(EntityDataSerializers.INT),LIVERY_TINT=id(EntityDataSerializers.INT),SEAT_TINT=id(EntityDataSerializers.INT),GRIME=id(EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> SPEED=id(EntityDataSerializers.FLOAT),STEER=id(EntityDataSerializers.FLOAT),PITCH=id(EntityDataSerializers.FLOAT),ROLL=id(EntityDataSerializers.FLOAT),HEIGHT=id(EntityDataSerializers.FLOAT), TOW=id(EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Boolean> ENGINE=id(EntityDataSerializers.BOOLEAN),BRAKE=id(EntityDataSerializers.BOOLEAN),STARTING=id(EntityDataSerializers.BOOLEAN),ON_SNOW=id(EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Integer> DRIVE_GEAR=id(EntityDataSerializers.INT),RADIO_SERIAL=id(EntityDataSerializers.INT);
 private static final EntityDataAccessor<CompoundTag> MULTIMEDIA=id(EntityDataSerializers.COMPOUND_TAG);
 private static final EntityDataAccessor<CompoundTag> SEATS=id(EntityDataSerializers.COMPOUND_TAG);
 private static final EntityDataAccessor<ItemStack> RADIO_DISC=id(EntityDataSerializers.ITEM_STACK);
 private static final EntityDataAccessor<Boolean> GLOVE_OPEN=id(EntityDataSerializers.BOOLEAN);
 private static <T> EntityDataAccessor<T> id(EntityDataSerializer<T> s){return SynchedEntityData.defineId(VintageEntity.class,s);}
 public final TowLink towing=new TowLink(this);
 private final SnowmobilePhysics physics=new SnowmobilePhysics();
 final SimpleContainer cargo=new SimpleContainer(CARGO_SIZE), roof=new SimpleContainer(54), trailer=new SimpleContainer(270);
 private float oldTow,visualTow;
 private int controls,lastInput=-100,lerpSteps,lastCockpitUse=-100,starterTicks;
 private final VehicleAudioState audioState=new VehicleAudioState();
 public final com.daldon.skiing.multimedia.MultimediaState multimedia=new com.daldon.skiing.multimedia.MultimediaState(this,MULTIMEDIA);
 public final VehicleCabin cabin=new VehicleCabin(this,4,SEATS,RADIO_DISC,RADIO_SERIAL,GLOVE_OPEN);
 private float ignitionVisual,previousIgnition,plowVisual=1f,previousPlow=1f,beaconAngle,previousBeacon;
 private Player previousDriver;

 private double lx,ly,lz,fallSpeed;
 private float lyaw,damage,posePitch,poseRoll,poseHeight;
 private final float[] opening=new float[3],previousOpening=new float[3];
 private float wheel,previousWheel,visualPitch,visualRoll,visualHeight,prevPitch,prevRoll,prevHeight,visualSteer,prevSteer;
 public VintageEntity(EntityType<? extends VintageEntity> t,Level l){super(t,l);setMaxUpStep(PickupRules.MAX_STEP_UP);blocksBuilding=true;cargo.addListener(c->updateLoad());roof.addListener(c->updateLoad());trailer.addListener(c->updateLoad());}
 @Override protected void defineSynchedData(){entityData.define(COLOR,-1);entityData.define(OPEN,0);entityData.define(LOAD,0);entityData.define(SPEED,0f);entityData.define(STEER,0f);entityData.define(PITCH,0f);entityData.define(ROLL,0f);entityData.define(HEIGHT,0f);entityData.define(ENGINE,false);entityData.define(SWITCHES,0);entityData.define(EQUIPMENT,0);entityData.define(BRAKE,false);entityData.define(STARTING,false);entityData.define(ON_SNOW,false);entityData.define(DRIVE_GEAR,0);entityData.define(SEATS,new CompoundTag());entityData.define(MULTIMEDIA,new CompoundTag());entityData.define(RADIO_DISC,ItemStack.EMPTY);entityData.define(RADIO_SERIAL,0);entityData.define(GLOVE_OPEN,false);entityData.define(DECALS,LiveryDesign.EMPTY);entityData.define(LIVERY,0);entityData.define(LIVERY_TINT,0);entityData.define(SEAT_TINT,-1);entityData.define(GRIME,0);entityData.define(ROOF_LOAD,0);entityData.define(TRAILER_LOAD,0);entityData.define(TOW,0f);}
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
 public boolean hasEquipment(VintageEquipment gear){return !gear.optional()||(entityData.get(EQUIPMENT)&gear.bit)!=0;}
 public boolean roofLights(){return hasEquipment(VintageEquipment.ROOF_LIGHTS)&&switchOn(LIGHT_ROOF);}
 public boolean beacon(){return hasEquipment(VintageEquipment.REAR_FLOODLIGHT)&&switchOn(LIGHT_BEACON);}
 public boolean roofBeacon(){return hasEquipment(VintageEquipment.ROOF_BEACON)&&switchOn(16);}
 public boolean plowDown(){return hasEquipment(VintageEquipment.PLOW)&&switchOn(PLOW_DOWN);}
 public boolean anyLights(){return lights()||roofLights()||beacon()||roofBeacon();}
 public float ignition(float partial){return Mth.lerp(partial,previousIgnition,ignitionVisual);}
 public float plowLift(float partial){return Mth.lerp(partial,previousPlow,plowVisual);}
 public float beaconAngle(float partial){return Mth.lerp(partial,previousBeacon,beaconAngle);}
 public boolean brake(){return entityData.get(BRAKE);}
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
 public int roofStage(){return entityData.get(ROOF_LOAD);}
 public int trailerStage(){return entityData.get(TRAILER_LOAD);}
 public float tow(float partial){return level().isClientSide?Mth.lerp(partial,oldTow,visualTow):entityData.get(TOW);}
 public Container cargo(int part){return part==VintageEquipment.RACK.part?roof:part==VintageEquipment.TRAILER.part?trailer:cargo;}
 private int used(Container c){int n=0;for(int i=0;i<c.getContainerSize();i++)if(!c.getItem(i).isEmpty())n++;return n;}
 private boolean empty(){return cargo.isEmpty()&&roof.isEmpty()&&trailer.isEmpty();}
 public Vec3 hitch(Vec3 pos,float yaw){return pos.add(Vec3.directionFromRotation(0,yaw).scale(-VintageRules.HITCH));}
 private Vec3 trailerCenter(Vec3 pos,float yaw,float angle){return hitch(pos,yaw).add(Vec3.directionFromRotation(0,yaw+angle).scale(-VintageRules.DRAWBAR));}
 private boolean loaded(AABB box){return level().hasChunkAt(BlockPos.containing(box.minX,getY(),box.minZ))&&level().hasChunkAt(BlockPos.containing(box.minX,getY(),box.maxZ))&&level().hasChunkAt(BlockPos.containing(box.maxX,getY(),box.minZ))&&level().hasChunkAt(BlockPos.containing(box.maxX,getY(),box.maxZ));}
 private boolean trailerClear(Vec3 pos,float yaw,float angle){if(!hasEquipment(VintageEquipment.TRAILER))return true;Vec3 a=trailerCenter(pos,yaw,angle);AABB bb=new AABB(a.x-.86,a.y+1.50,a.z-.86,a.x+.86,a.y+2.55,a.z+.86);return loaded(bb)&&!level().getBlockCollisions(this,bb).iterator().hasNext();}
 public void input(Player p,int keys){if(driver()==p){controls=keys&31;lastInput=tickCount;}}
 private void updateLoad(){
  if(level().isClientSide)return;
  int filled=0;for(int i=0;i<CARGO_SIZE;i++)if(!cargo.getItem(i).isEmpty())filled++;
  entityData.set(LOAD,VintageRules.stage(filled,CARGO_SIZE));entityData.set(ROOF_LOAD,VintageRules.stage(used(roof),27));entityData.set(TRAILER_LOAD,VintageRules.stage(used(trailer),VintageRules.TRAILER));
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
  AABB probe=new AABB(nose.x-.39,nose.y+PickupRules.MAX_STEP_UP+.015,nose.z-.39,nose.x+.39,nose.y+2.72,nose.z+.39);
  return level().getBlockCollisions(this,probe).iterator().hasNext();
 }
 @Override public void tick(){
  super.tick();var walking=multimedia.collectWalking();multimedia.tick();
  if(level().isClientSide){
   cabin.clientTick();
   for(int i=0;i<3;i++){previousOpening[i]=opening[i];opening[i]=Mth.approach(opening[i],open(1<<i)?1:0,.14f);}
   oldTow=visualTow;visualTow=Mth.approach(visualTow,entityData.get(TOW),5f);previousWheel=wheel;wheel+=speed()/.46875f;
   previousIgnition=ignitionVisual;ignitionVisual=Mth.approach(ignitionVisual,engine()?1f:0f,.19f);
   previousPlow=plowVisual;plowVisual=Mth.approach(plowVisual,plowDown()?0f:1f,.14f);
   previousBeacon=beaconAngle;if(roofBeacon())beaconAngle+=.38f;
   prevPitch=visualPitch;prevRoll=visualRoll;prevHeight=visualHeight;prevSteer=visualSteer;
   visualPitch=Mth.approach(visualPitch,entityData.get(PITCH),1.25f);visualRoll=Mth.approach(visualRoll,entityData.get(ROLL),1.2f);visualSteer=Mth.approach(visualSteer,entityData.get(STEER),.26f);
   double prevBase=getY();
   if(lerpSteps>0){setPos(Mth.lerp(1d/lerpSteps,getX(),lx),Mth.lerp(1d/lerpSteps,getY(),ly),Mth.lerp(1d/lerpSteps,getZ(),lz));setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}
   visualHeight=TerrainPose.smoothOffset(visualHeight,prevBase,getY(),entityData.get(HEIGHT),.11f);multimedia.carryWalking(walking);return;
  }
  for(int i=0;i<3;i++)opening[i]=Mth.approach(opening[i],open(1<<i)?1:0,.14f);
  Player driver=driver();if(driver!=previousDriver){controls=0;lastInput=-100;previousDriver=driver;}
  if(driver==null||tickCount-lastInput>12)controls=0;

  if((hasEquipment(VintageEquipment.TRAILER)||!trailer.isEmpty())&&!towing.linked()&&towing.install(true)){
   SnowTrailer t=towing.cart();if(t!=null&&!t.carrier()){for(int i=0;i<trailer.getContainerSize();i++)t.cargo.setItem(i,trailer.getItem(i));trailer.clearContent();entityData.set(EQUIPMENT,entityData.get(EQUIPMENT)&~VintageEquipment.TRAILER.bit);}
  }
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
  float oldYaw=getYRot(),oldAngle=tow(1);Vec3 previousTrailer=trailerCenter(position(),oldYaw,oldAngle);setYRot(Mth.wrapDegrees(getYRot()+motion.yawChange()*.72f));entityData.set(STEER,motion.steering());
  if(driver!=null)driver.setYBodyRot(getYRot());
  if(on||near)fallSpeed=-.10;else fallSpeed=Math.max(-1.18,fallSpeed-.08);
  if(water)fallSpeed=Math.max(-.12,fallSpeed);if(isNoGravity())fallSpeed=0;
  Vec3 before=position();
  Vec3 towMotion=towing.limitMove(motion.x(),motion.z());double dx=towMotion.x,dz=towMotion.z;boolean crashed=wallAhead(dx,dz);
  if(crashed||!loaded(getBoundingBox().move(dx,0,dz))){dx=0;dz=0;crashed=true;setYRot(oldYaw);}
  int steps=Math.max(1,(int)Math.ceil(Math.hypot(dx,dz)/.21));boolean follow=on||near;
  for(int i=0;i<steps;i++){
   double dy=follow&&!water&&!isNoGravity()?-.10:fallSpeed/steps;
   move(MoverType.SELF,new Vec3(dx/steps,dy,dz/steps));crashed|=horizontalCollision;
   boolean support=supported();
   if(follow&&!water&&!isNoGravity()&&!support){double drop=supportDrop();if(TerrainPose.isStepDown(drop)&&drop>.001){move(MoverType.SELF,new Vec3(0,-drop-.002,0));support=supported();}}
   follow=support;if(horizontalCollision)break;
  }
  if(hasEquipment(VintageEquipment.TRAILER)){
   Vec3 newHitch=hitch(position(),getYRot());Vec3 d=newHitch.subtract(previousTrailer);
   float target=Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(-d.x,d.z))-getYRot());
   entityData.set(TOW,VintageRules.articulation(Mth.approach(oldAngle,target,4f),open(GATE)));
  }else entityData.set(TOW,0f);
  Vec3 travelled=position().subtract(before);physics.afterMove(travelled.x,travelled.z,crashed);if(follow)fallSpeed=0;
  if(Math.abs(physics.actualSpeed())>.02||tickCount%3==0||!follow){
   var target=VintageTerrain.pose(this);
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
  for(double x=-2.0;x<=2.001;x+=.5)for(double ahead:new double[]{2.1,2.52})for(int y=0;y<=1;y++){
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
  if(beacon())for(double z:new double[]{-2.6,-4.8,-7.0,-9.5,-11.5})for(double x:new double[]{-1.25,0,1.25})lightAt(result,new Vec3(x,1.7+height(1),z),yaw);
  

  lightCacheTick=tickCount;lightCachePosition=position();lightCacheYaw=getYRot();lightCacheMask=mask;lightCache=Set.copyOf(result);return lightCache;
 }
 private void lightAt(Set<BlockPos> result,Vec3 local,float yaw){
  BlockPos base=BlockPos.containing(position().add(local.yRot(yaw)));
  for(int up=0;up<2;up++){BlockPos p=base.above(up);if(!level().hasChunkAt(p))break;var state=level().getBlockState(p);if(state.isAir()||state.is(Skiing.SNOWMOBILE_LIGHT.get())){result.add(p);break;}}
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=2;}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(hasEquipment(VintageEquipment.TRAILER)?6:3,2,hasEquipment(VintageEquipment.TRAILER)?6:3);}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean canBeCollidedWith(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof com.daldon.skiing.multimedia.ShelterPassenger?getPassengers().stream().filter(q->q instanceof com.daldon.skiing.multimedia.ShelterPassenger).count()<2:cabin.canAdd(e);}
 @Override protected void addPassenger(Entity e){super.addPassenger(e);if(!(e instanceof com.daldon.skiing.multimedia.ShelterPassenger))cabin.added(e);}
 @Override protected void removePassenger(Entity e){super.removePassenger(e);if(!level().isClientSide&&e instanceof Mob m)PickupPetSeat.restore(m);}
 @Override public boolean shouldRiderSit(){return true;}
 @Override protected void positionRider(Entity e,MoveFunction move){
  if(!hasPassenger(e))return;
  if(e instanceof com.daldon.skiing.multimedia.ShelterPassenger a){if(!level().isClientSide){Vec3 pos=a.world(this);move.accept(e,pos.x,pos.y,pos.z);}return;}
  int i=Math.max(0,cabin.seat(e));Vec3 v=new Vec3(VintageRules.seatX(i),e instanceof Mob?1.12:SEAT_Y,VintageRules.seatZ(i));
  v=v.zRot((float)Math.toRadians(roll(1))).xRot((float)Math.toRadians(pitch(1))).yRot((float)-Math.toRadians(getYRot()));
  move.accept(e,getX()+v.x,getY()+v.y+height(1),getZ()+v.z);e.fallDistance=0;
  if(e instanceof Mob mob){mob.setYRot(getYRot());mob.setYBodyRot(getYRot());mob.setYHeadRot(getYRot());}
 }
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity e){
  Vec3 exit=cabin.exit(e);return exit!=null?exit:position().add(0,2.4,0);
 }
 boolean cargoAccessible(Player p,int part){return !isRemoved()&&!p.isPassenger()&&Math.abs(speed())<.05&&p.distanceToSqr(this)<100&&(part==VintagePicking.BED?open(GATE):VintageEquipment.part(part)!=null&&hasEquipment(VintageEquipment.part(part)));}
 ItemStack asItem(){return new ItemStack(color()<0?Skiing.VINTAGE_ITEM.get():Skiing.VINTAGE_COLORS.get(DyeColor.byId(color())).get());}
 @Override public ItemStack getPickResult(){return asItem();}
 public InteractionResult interactPart(Player p,int part){
  if(p.isSpectator())return InteractionResult.PASS;
  InteractionResult addon=com.daldon.skiing.multimedia.ExpeditionAttachment.install(p,this);if(addon!=InteractionResult.PASS)return addon;
  InteractionResult workshop=VehicleWorkshop.interact(p,this);if(workshop!=InteractionResult.PASS)return workshop;
  // Occupants may interact with either real hinged door, including the open panel, from inside.
  if(p.getVehicle()==this&&VintagePicking.isInteriorDoor(part)){
   if(level().isClientSide)return InteractionResult.SUCCESS;
   if(tickCount-lastCockpitUse<4)return InteractionResult.CONSUME;
   lastCockpitUse=tickCount;
   if(Math.abs(speed())>.05f){p.displayClientMessage(Component.literal("Stop the vehicle before opening a door."),true);return InteractionResult.CONSUME;}
   toggle(part);return InteractionResult.CONSUME;
  }
  if(VintagePicking.isCockpit(part)){
   if(!cabin.access(p))return InteractionResult.PASS;
   if(level().isClientSide)return InteractionResult.SUCCESS;
   if(tickCount-lastCockpitUse<4)return InteractionResult.CONSUME;
   lastCockpitUse=tickCount;
   if(part==com.daldon.skiing.multimedia.MultimediaParts.TENT_DEPLOY){if(p instanceof ServerPlayer sp)multimedia.toggleTent(sp);return InteractionResult.CONSUME;}
   if(part==com.daldon.skiing.multimedia.MultimediaParts.DISPLAY){if(!p.isPassenger()&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get()))com.daldon.skiing.multimedia.ExpeditionAttachment.remove(p,this,com.daldon.skiing.multimedia.MultimediaState.Feature.DISPLAY);else if(p instanceof ServerPlayer sp)multimedia.open(sp);return InteractionResult.CONSUME;}
   if(part==VehicleCabin.RADIO){cabin.clickRadio(p);return InteractionResult.CONSUME;}
   if(part==VehicleCabin.GLOVE){if(p instanceof ServerPlayer sp)cabin.openGlove(sp);return InteractionResult.CONSUME;}
   if(part==VintagePicking.HORN){level().playSound(null,getX(),getY()+1.1,getZ(),Skiing.PICKUP_HORN.get(),SoundSource.NEUTRAL,1.35f,1f);return InteractionResult.CONSUME;}
   if(part==VintagePicking.TOW_BUTTON){towing.toggle(p);return InteractionResult.CONSUME;}
   if(part==VintagePicking.CABIN_LIGHT){entityData.set(SWITCHES,entityData.get(SWITCHES)^32);return InteractionResult.CONSUME;}
   if(part==VintagePicking.IGNITION){
    boolean on=!engine();entityData.set(ENGINE,on);
    starterTicks=on?VehicleAudioState.START_TICKS:0;entityData.set(STARTING,on);audioState.reset();entityData.set(DRIVE_GEAR,0);
    level().playSound(null,blockPosition(),(on?Skiing.PICKUP_START:Skiing.PICKUP_STOP).get(),SoundSource.NEUTRAL,.8f,1f);
    p.displayClientMessage(Component.literal(on?"Engine started":"Engine stopped"),true);
   }else{
    int bit=1<<(part-VintagePicking.SWITCH_1);
    VintageEquipment required=switch(bit){case LIGHT_ROOF->VintageEquipment.ROOF_LIGHTS;case LIGHT_BEACON->VintageEquipment.REAR_FLOODLIGHT;case PLOW_DOWN->VintageEquipment.PLOW;case 16->VintageEquipment.ROOF_BEACON;default->null;};
    if(required!=null&&!hasEquipment(required)){p.displayClientMessage(Component.literal(required.label+" is not installed."),true);return InteractionResult.CONSUME;}
    entityData.set(SWITCHES,entityData.get(SWITCHES)^bit);
    level().playSound(null,blockPosition(),Skiing.PICKUP_SWITCH.get(),SoundSource.NEUTRAL,.7f,1f);
    String label=switch(bit){case LIGHT_MAIN->"Headlights";case LIGHT_ROOF->"Front roof lights";case LIGHT_BEACON->"Rear floodlight";case 16->"Roof beacon";default->"Snow plow";};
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
  VintageEquipment held=VintageEquipment.held(p.getMainHandItem());
  if(held!=null){
   if(held==VintageEquipment.RACK&&multimedia.installed(com.daldon.skiing.multimedia.MultimediaState.Feature.ROOF_TENT)){p.displayClientMessage(Component.literal("Remove the roof tent first."),true);return InteractionResult.CONSUME;}
   if(!p.mayBuild())return InteractionResult.CONSUME;
   if((entityData.get(EQUIPMENT)&held.installMask())==held.installMask()){p.displayClientMessage(Component.literal(held.label+" is already installed."),true);return InteractionResult.CONSUME;}
   entityData.set(EQUIPMENT,entityData.get(EQUIPMENT)|held.installMask());
   if(!p.getAbilities().instabuild)p.getMainHandItem().shrink(1);
   level().playSound(null,blockPosition(),Skiing.PICKUP_SWITCH.get(),SoundSource.NEUTRAL,.8f,.8f);
   p.displayClientMessage(Component.literal(held.label+" installed"),true);return InteractionResult.CONSUME;
  }
  VintageEquipment gear=VintageEquipment.part(part);
  if(gear!=null){
   if(p.mayBuild()&&hasEquipment(gear)&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get())){
    if((gear==VintageEquipment.RACK&&!roof.isEmpty())||(gear==VintageEquipment.TRAILER&&!trailer.isEmpty())){p.displayClientMessage(Component.literal("Empty storage before removing equipment."),true);return InteractionResult.CONSUME;}
    entityData.set(EQUIPMENT,entityData.get(EQUIPMENT)&~gear.installMask());clearUnavailableSwitches();
    ItemStack item=new ItemStack(gear.item());if(!p.addItem(item))p.drop(item,false);
    p.displayClientMessage(Component.literal(gear.label+" removed"),true);
   }else if((gear==VintageEquipment.RACK||gear==VintageEquipment.TRAILER)&&p instanceof ServerPlayer sp&&cargoAccessible(p,part))openCargo(sp,part);
   return InteractionResult.CONSUME;
  }
  
  if(part==LEFT||part==RIGHT||part==GATE){if(p.mayBuild())toggle(part);return InteractionResult.CONSUME;}
  if(part==VintagePicking.BED){
   if(!open(GATE)){if(p.mayBuild())setOpen(GATE,true);return InteractionResult.CONSUME;}
   if(cargoAccessible(p,part)&&p instanceof ServerPlayer sp)openCargo(sp,part);
   return InteractionResult.CONSUME;
  }
  if(part==VintagePicking.BODY&&p.isShiftKeyDown()&&p.getMainHandItem().isEmpty()&&p.mayBuild()){
   if(!isVehicle()&&!towing.linked()&&empty()&&cabin.empty()&&multimedia.data().getInt("Features")==0){
    ItemStack stack=asItem();if(!p.addItem(stack))p.drop(stack,false);
    for(VintageEquipment installed:VintageEquipment.values())if(installed.optional()&&hasEquipment(installed)){ItemStack item=new ItemStack(installed.item());if(!p.addItem(item))p.drop(item,false);}discard();
   }else p.displayClientMessage(Component.literal("Empty all storage and eject the CD before packing the vehicle."),true);
   return InteractionResult.CONSUME;
  }
  if(VehicleCabin.seatPart(part)){
   if(!cabin.anyDoor()){p.displayClientMessage(Component.literal("Open a door first, then click a seat."),true);return InteractionResult.CONSUME;}
   int seat=part-VehicleCabin.SEAT_FIRST;
   if(p instanceof ServerPlayer sp&&seat!=0){
    if(p.isShiftKeyDown()&&PickupPetSeat.unload(sp,this))return InteractionResult.CONSUME;
    Mob selected=PickupPetSeat.selected(sp,this);
    if(selected!=null){if(cabin.available(seat)&&cabin.reserve(selected,seat,()->PickupPetSeat.mount(sp,this,selected)))p.displayClientMessage(Component.literal("Pet seated."),true);else p.displayClientMessage(Component.literal("Seat occupied or pet refused mounting."),true);return InteractionResult.CONSUME;}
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
  var pick=VintagePicking.select(p);return pick!=null&&pick.entity()==this?interactPart(p,pick.part()):InteractionResult.PASS;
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
   ejectPassengers();towing.detach();cabin.drop();multimedia.modules.drop();for(var a:com.daldon.skiing.multimedia.MultimediaState.Feature.values())if(multimedia.installed(a))spawnAtLocation(multimedia.attachmentItem(a));Containers.dropContents(level(),this,cargo);Containers.dropContents(level(),this,roof);Containers.dropContents(level(),this,trailer);
   if(level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOENTITYDROPS)&&!(s.getEntity() instanceof Player p&&p.getAbilities().instabuild)){spawnAtLocation(asItem());for(VintageEquipment gear:VintageEquipment.values())if(gear.optional()&&hasEquipment(gear))spawnAtLocation(new ItemStack(gear.item()));}discard();
  }return true;
 }
 private void openCargo(ServerPlayer p,int part){Container c=cargo(part);CargoMenu.open(p,c,part==VintageEquipment.RACK.part?27:part==VintageEquipment.TRAILER.part?216:81,()->cargoAccessible(p,part),part==VintagePicking.BED?"Boot storage":"Roof cargo");}
 private void clearUnavailableSwitches(){
  int bits=LIGHT_MAIN;
  if(hasEquipment(VintageEquipment.ROOF_LIGHTS))bits|=LIGHT_ROOF;
  if(hasEquipment(VintageEquipment.REAR_FLOODLIGHT))bits|=LIGHT_BEACON;
  if(hasEquipment(VintageEquipment.PLOW))bits|=PLOW_DOWN;if(hasEquipment(VintageEquipment.ROOF_BEACON))bits|=16;
  entityData.set(SWITCHES,entityData.get(SWITCHES)&(bits|32));
 }
 @Override protected void addAdditionalSaveData(CompoundTag t){
  towing.save(t);cabin.save(t);multimedia.save(t);t.putString("Decals",decals());t.putInt("Livery",livery());t.putInt("LiveryTint",liveryTint());t.putInt("SeatTint",seatTint());t.putInt("Grime",grime());
  t.putInt("Equipment",entityData.get(EQUIPMENT));
  t.putBoolean("Engine",engine());t.putInt("Switches",entityData.get(SWITCHES));
  t.putInt("Color",color());t.putInt("Open",entityData.get(OPEN));t.putFloat("Damage",damage);
  ListTag list=new ListTag();for(int i=0;i<CARGO_SIZE;i++)if(!cargo.getItem(i).isEmpty()){CompoundTag q=new CompoundTag();q.putInt("Slot",i);cargo.getItem(i).save(q);list.add(q);}t.put("Cargo",list);t.put("Roof",saveCargo(roof));t.put("Trailer",saveCargo(trailer));t.putFloat("Tow",tow(1));
 }
 @Override protected void readAdditionalSaveData(CompoundTag t){
  towing.load(t);multimedia.load(t);cabin.load(t);entityData.set(DECALS,t.contains("Decals")?LiveryDesign.valid(t.getString("Decals")):LiveryDesign.migrate(t.getInt("Livery"),t.getInt("LiveryTint")));entityData.set(LIVERY,Mth.clamp(t.getInt("Livery"),0,LiveryTool.PATTERNS.length-1));entityData.set(LIVERY_TINT,t.getInt("LiveryTint")&15);entityData.set(SEAT_TINT,t.contains("SeatTint")?Mth.clamp(t.getInt("SeatTint"),-1,15):-1);entityData.set(GRIME,t.getInt("Grime")&0xffffff);
  // Previously placed 0.1.14 trucks already owned all of these visible parts.
  entityData.set(EQUIPMENT,t.getInt("Equipment")&VintageEquipment.OPTIONAL);
  entityData.set(ENGINE,t.getBoolean("Engine"));entityData.set(SWITCHES,t.getInt("Switches")&63);clearUnavailableSwitches();
  setColor(t.contains("Color")?t.getInt("Color"):-1);entityData.set(OPEN,t.getInt("Open")&7);damage=t.getFloat("Damage");
  ListTag items=t.getList("Cargo",10);for(int i=0;i<items.size();i++){CompoundTag q=items.getCompound(i);int slot=q.getInt("Slot");if(slot>=0&&slot<CARGO_SIZE)cargo.setItem(slot,ItemStack.of(q));}loadCargo(roof,t.getList("Roof",10));loadCargo(trailer,t.getList("Trailer",10));entityData.set(TOW,VintageRules.articulation(t.getFloat("Tow"),open(GATE)));updateLoad();
 }
 private ListTag saveCargo(Container c){ListTag list=new ListTag();for(int i=0;i<c.getContainerSize();i++)if(!c.getItem(i).isEmpty()){CompoundTag q=new CompoundTag();q.putInt("Slot",i);c.getItem(i).save(q);list.add(q);}return list;}
 private void loadCargo(Container c,ListTag list){for(int i=0;i<list.size();i++){CompoundTag q=list.getCompound(i);int slot=q.getInt("Slot");if(slot>=0&&slot<c.getContainerSize())c.setItem(slot,ItemStack.of(q));}}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
