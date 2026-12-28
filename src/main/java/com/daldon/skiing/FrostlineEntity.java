package com.daldon.skiing;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;
import java.util.*;

public final class FrostlineEntity extends Entity {
 public static final int LEFT=1,RIGHT=2,HEAD=4,BEACON=8,ROOF=16,PLOW=32,ENGINE=64,HOPPER_OPEN=128;
 private static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.INT),FLAGS=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.INT),GEAR=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> SPEED=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.FLOAT),STEER=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Boolean> START=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.BOOLEAN),SNOW=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.BOOLEAN),REVERSE=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.BOOLEAN),BRAKE=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.BOOLEAN);
 private static final EntityDataAccessor<Optional<UUID>> DRIVER=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.OPTIONAL_UUID),PASSENGER=SynchedEntityData.defineId(FrostlineEntity.class,EntityDataSerializers.OPTIONAL_UUID);
 private final SnowmobilePhysics physics=new SnowmobilePhysics();
 private final VehicleAudioState audio=new VehicleAudioState();
 private int controls,lastInput=-100,starter,beepDelay,lerpSteps;
 private double lx,ly,lz,fallSpeed;private float lyaw,damage,wheel,oldWheel,plow=1,oldPlow=1,ignition,oldIgnition,hopper,oldHopper,beaconAngle,oldBeacon;
 private final float[] switches=new float[4],oldSwitches=new float[4];
 private final float[] door={0,0},oldDoor={0,0};
 public static final int IGNITION=10,SWITCH_FIRST=11,HORN=15,HOPPER_LID=16,SEAT_FIRST=20;
 public FrostlineEntity(EntityType<? extends FrostlineEntity> t,Level l){super(t,l);setMaxUpStep(FrostlineGeometry.MAX_STEP_UP);blocksBuilding=true;}
 @Override protected void defineSynchedData(){entityData.define(COLOR,-1);entityData.define(FLAGS,0);entityData.define(GEAR,0);entityData.define(SPEED,0f);entityData.define(STEER,0f);entityData.define(START,false);entityData.define(SNOW,false);entityData.define(REVERSE,false);entityData.define(BRAKE,false);entityData.define(DRIVER,Optional.empty());entityData.define(PASSENGER,Optional.empty());}
 public int color(){return entityData.get(COLOR);}
 /** Normalize legacy dyed trucks without invalidating existing worlds. */
 public void setColor(int c){entityData.set(COLOR,-1);}
 public boolean flag(int bit){return (entityData.get(FLAGS)&bit)!=0;}
 private void setFlag(int bit,boolean on){entityData.set(FLAGS,on?entityData.get(FLAGS)|bit:entityData.get(FLAGS)&~bit);}
 public boolean engine(){return flag(ENGINE);}
 public boolean starting(){return entityData.get(START);}
 public boolean onSnow(){return entityData.get(SNOW);}
 public boolean reversing(){return entityData.get(REVERSE);}
 public boolean brake(){return entityData.get(BRAKE);}
 public float speed(){return entityData.get(SPEED);}
 public float steer(){return entityData.get(STEER);}
 public int driveGear(){return entityData.get(GEAR);}
 public float door(int bit,float part){int i=bit==LEFT?0:1;return Mth.lerp(part,oldDoor[i],door[i]);}
 public float wheel(float p){return Mth.lerp(p,oldWheel,wheel);}
 public float plow(float p){return Mth.lerp(p,oldPlow,plow);}
 public float ignition(float p){return Mth.lerp(p,oldIgnition,ignition);}
 public float hopper(float p){return Mth.lerp(p,oldHopper,hopper);}
 public float switchPosition(int i,float p){return Mth.lerp(p,oldSwitches[i],switches[i]);}
 public float beaconAngle(float p){return Mth.lerp(p,oldBeacon,beaconAngle);}
 public boolean anyLights(){return flag(HEAD)||flag(ROOF);}
 private EntityDataAccessor<Optional<UUID>> seatKey(int i){return i==0?DRIVER:PASSENGER;}
 public int seat(Entity e){if(entityData.get(DRIVER).filter(e.getUUID()::equals).isPresent())return 0;if(entityData.get(PASSENGER).filter(e.getUUID()::equals).isPresent())return 1;return -1;}
 public Player driver(){for(Entity e:getPassengers())if(e instanceof Player p&&seat(p)==0)return p;return null;}
 public void input(Player p,int keys){if(driver()==p){controls=keys&15;lastInput=tickCount;}}
 private void sound(SoundEvent event,float volume){level().playSound(null,getX(),getY()+1.5,getZ(),event,SoundSource.NEUTRAL,volume,1f);}
 private void setDoor(int bit,boolean open){if(flag(bit)==open)return;setFlag(bit,open);sound((open?Skiing.PICKUP_DOOR_OPEN:Skiing.PICKUP_DOOR_CLOSE).get(),.7f);}
 public Vec3 world(double x,double y,double z){return position().add(new Vec3(x,y,z).yRot((float)-Math.toRadians(getYRot())));}
 public boolean interactPart(Player p,int part){
  if(level().isClientSide||p.isSpectator()||p.distanceToSqr(this)>100)return false;
  boolean inside=p.getVehicle()==this;if(p.isPassenger()&&!inside)return false;
  if(part==LEFT||part==RIGHT){if(Math.abs(speed())>.05)return false;setDoor(part,!flag(part));return true;}
  if(part>=SEAT_FIRST&&part<SEAT_FIRST+2){int i=part-SEAT_FIRST;if(inside||Math.abs(speed())>.05||!flag(i==0?LEFT:RIGHT)&&!flag(i==0?RIGHT:LEFT)||entityData.get(seatKey(i)).isPresent())return false;
   entityData.set(seatKey(i),Optional.of(p.getUUID()));if(!p.startRiding(this)){entityData.set(seatKey(i),Optional.empty());return false;}p.setYRot(getYRot());p.setYHeadRot(getYRot());return true;}
  if(part==IGNITION){setFlag(ENGINE,!engine());starter=engine()?VehicleAudioState.START_TICKS:0;entityData.set(START,starter>0);sound((engine()?Skiing.PICKUP_START:Skiing.PICKUP_STOP).get(),.9f);if(!engine()){controls=0;audio.reset();}return true;}
  if(part==HOPPER_LID){if(inside||Math.abs(speed())>.05)return false;setFlag(HOPPER_OPEN,!flag(HOPPER_OPEN));sound(Skiing.PICKUP_SWITCH.get(),.65f);return true;}
  if(part>=SWITCH_FIRST&&part<SWITCH_FIRST+4){int bit=FrostlineGeometry.switchFlag(part-SWITCH_FIRST);setFlag(bit,!flag(bit));sound(Skiing.PICKUP_SWITCH.get(),.65f);return true;}
  if(part==HORN){sound(Skiing.PICKUP_HORN.get(),1f);return true;}
  return false;
 }
 @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().size()<2;}
 @Override protected void addPassenger(Entity e){super.addPassenger(e);if(!level().isClientSide&&seat(e)<0){int i=entityData.get(DRIVER).isEmpty()?0:1;entityData.set(seatKey(i),Optional.of(e.getUUID()));}}
 @Override protected void removePassenger(Entity e){int i=seat(e);super.removePassenger(e);if(!level().isClientSide&&i>=0){entityData.set(seatKey(i),Optional.empty());if(i==0){controls=0;lastInput=-100;}}}
 @Override public boolean shouldRiderSit(){return true;}
 @Override protected void positionRider(Entity e,MoveFunction move){if(!hasPassenger(e))return;Vec3 pos=world(seat(e)==1?-FrostlineGeometry.SEAT_X:FrostlineGeometry.SEAT_X,FrostlineGeometry.SEAT_Y,FrostlineGeometry.SEAT_Z);move.accept(e,pos.x,pos.y,pos.z);e.fallDistance=0;}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity e){int i=seat(e);if(i<0)i=e.position().subtract(position()).yRot((float)Math.toRadians(getYRot())).x<0?1:0;if(!level().isClientSide)setDoor(i==1?RIGHT:LEFT,true);Vec3 pos=world(i==1?-1.8:1.8,.2,FrostlineGeometry.SEAT_Z);for(int y=0;y<3;y++){Vec3 t=pos.add(0,y,0);if(level().noCollision(e,e.getBoundingBox().move(t.subtract(e.position()))))return t;}return world(0,3.6,0);}
 @Override public void tick(){
  super.tick();
  for(int i=0;i<2;i++){oldDoor[i]=door[i];door[i]=Mth.approach(door[i],flag(1<<i)?1:0,.14f);}
  oldPlow=plow;plow=Mth.approach(plow,flag(PLOW)?0:1,.14f);
  oldIgnition=ignition;ignition=Mth.approach(ignition,engine()?1:0,.19f);
  oldHopper=hopper;hopper=Mth.approach(hopper,flag(HOPPER_OPEN)?1:0,.12f);
  for(int i=0;i<4;i++){oldSwitches[i]=switches[i];switches[i]=Mth.approach(switches[i],flag(FrostlineGeometry.switchFlag(i))?1:0,.28f);}
  if(level().isClientSide){oldWheel=wheel;wheel+=speed()/(float)FrostlineGeometry.WHEEL_RADIUS;oldBeacon=beaconAngle;if(flag(BEACON))beaconAngle+=.38f;if(lerpSteps>0){setPos(Mth.lerp(1d/lerpSteps,getX(),lx),Mth.lerp(1d/lerpSteps,getY(),ly),Mth.lerp(1d/lerpSteps,getZ(),lz));setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}return;}
  if(tickCount%40==0)for(int i=0;i<2;i++){var id=entityData.get(seatKey(i));if(id.isPresent()&&getPassengers().stream().noneMatch(q->q.getUUID().equals(id.get())))entityData.set(seatKey(i),Optional.empty());}
  Player driver=driver();if(driver==null||tickCount-lastInput>12)controls=0;
  if(starter>0&&--starter==0)entityData.set(START,false);
  boolean water=isInWater(),powered=engine()&&!starting()&&driver!=null&&!water;
  if(powered&&(controls&3)!=0||Math.abs(speed())>.05){setDoor(LEFT,false);setDoor(RIGHT,false);if(flag(HOPPER_OPEN)){setFlag(HOPPER_OPEN,false);sound(Skiing.PICKUP_SWITCH.get(),.65f);}}
  boolean ground=supported(),near=!ground&&!water&&!isNoGravity()&&TerrainPose.isStepDown(supportDrop());
  if(ground)setOnGround(true);
  Block b=level().getBlockState(BlockPos.containing(getX(),getY()-.07,getZ())).getBlock();
  boolean snow=b instanceof SnowLayerBlock||b==Blocks.SNOW_BLOCK||b==Blocks.POWDER_SNOW||b.defaultBlockState().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,new net.minecraft.resources.ResourceLocation(Skiing.ID,"snowmobile_snow")));
  boolean ice=b==Blocks.ICE||b==Blocks.PACKED_ICE||b==Blocks.BLUE_ICE;
  
  var surface=new SnowmobilePhysics.Surface(flag(PLOW)?.25f:.46f,ice?.74f:.96f,.065f);
  var m=physics.tick(surface,getYRot(),ground||near||onGround(),powered,water,controls);
  setYRot(Mth.wrapDegrees(getYRot()+m.yawChange()*.50f));if(powered&&flag(PLOW)&&plow<.18f&&(controls&3)==1&&driver instanceof ServerPlayer sp&&sp.mayBuild())clearSnow(sp);entityData.set(STEER,m.steering());if(driver!=null)driver.setYBodyRot(getYRot());
  fallSpeed=ground||near?-.10:Math.max(-1.18,fallSpeed-.08);if(water)fallSpeed=Math.max(-.12,fallSpeed);if(isNoGravity())fallSpeed=0;
  Vec3 before=position();double dx=m.x(),dz=m.z();boolean crashed=terrainBlocked(dx,dz);
  if(crashed){dx=0;dz=0;}
  int steps=Math.max(1,(int)Math.ceil(Math.hypot(dx,dz)/.18));boolean follow=ground||near;
  for(int i=0;i<steps;i++){
   double dy=follow&&!water&&!isNoGravity()?-.10:fallSpeed/steps;
   move(MoverType.SELF,new Vec3(dx/steps,dy,dz/steps));crashed|=horizontalCollision;
   boolean support=supported();
   if(follow&&!water&&!isNoGravity()&&!support){double drop=supportDrop();if(TerrainPose.isStepDown(drop)&&drop>.001){move(MoverType.SELF,new Vec3(0,-drop-.002,0));support=supported();}}
   follow=support;if(horizontalCollision)break;
  }
  Vec3 travelled=position().subtract(before);physics.afterMove(travelled.x,travelled.z,crashed);if(follow)fallSpeed=0;
  entityData.set(SPEED,physics.actualSpeed());entityData.set(SNOW,snow&&onGround()&&!water);
  if(audio.update(engine()&&!starting(),speed(),powered?controls:0)!=0)sound(Skiing.PICKUP_SHIFT.get(),.78f);
  entityData.set(GEAR,audio.direction());boolean backing=reverseActive(powered,speed(),controls);entityData.set(REVERSE,backing);entityData.set(BRAKE,powered&&(controls&2)!=0&&speed()>=.015f);
  if(backing){if(beepDelay--<=0){Vec3 rear=world(0,1.1,-FrostlineGeometry.REAR);level().playSound(null,rear.x,rear.y,rear.z,Skiing.FROSTLINE_REVERSE_BEEP.get(),SoundSource.NEUTRAL,.9f,1f);beepDelay=12;}}else beepDelay=0;
  if(anyLights()&&tickCount%3==0)for(BlockPos p:lightPositions())if(level().hasChunkAt(p)&&level().getBlockState(p).isAir())level().setBlock(p,Skiing.SNOWMOBILE_LIGHT.get().defaultBlockState(),Block.UPDATE_ALL);
  setDeltaMovement(travelled.x,fallSpeed,travelled.z);com.daldon.skiing.multimedia.VehicleBodyCollision.impacts(this,before,driver);
 }
 public static boolean reverseActive(boolean powered,float speed,int controls){return powered&&(speed<-.025f||(controls&3)==2&&speed<=.015f);}
 /** Sample a continuous 5-block cutting edge, including adjacent rows on turns. */
 public Set<BlockPos> snowTargets(){Set<BlockPos> out=new HashSet<>();for(int i=-5;i<=5;i++)for(double z:new double[]{FrostlineGeometry.BLADE_EDGE_Z-.16,FrostlineGeometry.BLADE_EDGE_Z+.30})for(double y:new double[]{-.20,.50,1.20})out.add(BlockPos.containing(world(i*(FrostlineGeometry.BLADE_HALF-.05)/5,y,z)));return out;}
 public void clearSnow(ServerPlayer p){for(BlockPos pos:snowTargets())if(level().hasChunkAt(pos)&&level().getBlockState(pos).getBlock() instanceof SnowLayerBlock&&net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(level(),p.gameMode.getGameModeForPlayer(),p,pos)!=-1)level().destroyBlock(pos,false,p);}
 private boolean supported(){return level().getBlockCollisions(this,getBoundingBox().move(0,-.045,0)).iterator().hasNext();}
 private double supportDrop(){
  AABB box=getBoundingBox();double maxDrop=TerrainPose.MAX_STEP_DOWN;
  AABB scan=new AABB(box.minX,box.minY-maxDrop-.01,box.minZ,box.maxX,box.minY+.02,box.maxZ);double top=Double.NEGATIVE_INFINITY;
  for(var shape:level().getBlockCollisions(this,scan))for(AABB b:shape.toAabbs())if(b.maxY<=box.minY+.02)top=Math.max(top,b.maxY);
  return Double.isFinite(top)?Math.max(0,box.minY-top):Double.POSITIVE_INFINITY;
 }
 /** Guard tall walls beyond the central collision box, never climbable terrain. */
 public boolean terrainBlocked(double dx,double dz){
  if(Math.hypot(dx,dz)<.008)return false;boolean forward=dx*-Math.sin(Math.toRadians(getYRot()))+dz*Math.cos(Math.toRadians(getYRot()))>0;
  double z=forward?FrostlineGeometry.FRONT:-FrostlineGeometry.REAR;for(double x:new double[]{-1.15,0,1.15}){Vec3 pos=world(x,FrostlineGeometry.MAX_STEP_UP+.015,z).add(dx,0,dz);if(tallObstruction(new AABB(pos.x-.18,pos.y,pos.z-.18,pos.x+.18,pos.y+1.6,pos.z+.18)))return true;}
  if(forward&&flag(PLOW))for(int i=-5;i<=5;i++){Vec3 pos=world(i*(FrostlineGeometry.BLADE_HALF-.05)/5,FrostlineGeometry.MAX_STEP_UP+.015,FrostlineGeometry.BLADE_EDGE_Z).add(dx,0,dz);if(tallObstruction(new AABB(pos.x-.12,pos.y,pos.z-.12,pos.x+.12,pos.y+.95,pos.z+.12)))return true;}
  return false;
 }
 private boolean tallObstruction(AABB probe){
  for(var shape:level().getBlockCollisions(this,probe))for(AABB box:shape.toAabbs())if(box.intersects(probe)&&box.maxY>getY()+FrostlineGeometry.MAX_STEP_UP+.014)return true;
  return false;
 }
 public Set<BlockPos> lightPositions(){Set<BlockPos> p=new HashSet<>();if(flag(HEAD))for(double z:new double[]{2.85,5.5,8.5})p.add(BlockPos.containing(world(0,.8,z)));if(flag(ROOF))for(double z:new double[]{3,7,10})p.add(BlockPos.containing(world(0,2.9,z)));return p;}
 public int lightLevelAt(BlockPos p){return lightPositions().contains(p)?15:0;}
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=2;}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(4,1,4);}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean canBeCollidedWith(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override public boolean causeFallDamage(float d,float m,DamageSource s){fallDistance=0;return false;}
 @Override public InteractionResult interactAt(Player p,Vec3 v,InteractionHand h){return interact(p,h);}
 @Override public InteractionResult interact(Player p,InteractionHand h){if(h!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;var pick=FrostlinePicking.select(p);if(pick==null||pick.entity()!=this)return InteractionResult.PASS;if(!level().isClientSide)interactPart(p,pick.part());return InteractionResult.sidedSuccess(level().isClientSide);}
 private ItemStack item(){return new ItemStack(Skiing.FROSTLINE.get());}
 @Override public ItemStack getPickResult(){return item();}
 @Override public boolean hurt(DamageSource s,float amount){if(WinterSafety.isFall(s)||isInvulnerableTo(s)||isRemoved())return false;if(!(s.getEntity() instanceof Player p)||!p.mayBuild()||p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get()))return false;if(level().isClientSide)return true;damage+=amount;if(damage>=30||p.isCreative()){ejectPassengers();if(!p.isCreative()&&level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS))spawnAtLocation(item());discard();}return true;}
 @Override protected void addAdditionalSaveData(CompoundTag t){t.putInt("Color",color());t.putInt("Flags",entityData.get(FLAGS)&~ENGINE);t.putFloat("Damage",damage);for(int i=0;i<2;i++)if(entityData.get(seatKey(i)).isPresent())t.putUUID("Seat"+i,entityData.get(seatKey(i)).get());}
 @Override protected void readAdditionalSaveData(CompoundTag t){setColor(t.contains("Color")?t.getInt("Color"):-1);entityData.set(FLAGS,t.getInt("Flags")&(63|HOPPER_OPEN));damage=t.getFloat("Damage");for(int i=0;i<2;i++)entityData.set(seatKey(i),t.hasUUID("Seat"+i)?Optional.of(t.getUUID("Seat"+i)):Optional.empty());plow=oldPlow=flag(PLOW)?0:1;hopper=oldHopper=flag(HOPPER_OPEN)?1:0;for(int i=0;i<4;i++)switches[i]=oldSwitches[i]=flag(FrostlineGeometry.switchFlag(i))?1:0;}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
