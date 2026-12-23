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
 public static final double DRIVER_X=-7.25/16.0,SEAT_Y=.34,SEAT_Z=-1.625/16.0;
 private static final EntityDataAccessor<Integer> COLOR=id(EntityDataSerializers.INT), OPEN=id(EntityDataSerializers.INT),LOAD=id(EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> SPEED=id(EntityDataSerializers.FLOAT),STEER=id(EntityDataSerializers.FLOAT),PITCH=id(EntityDataSerializers.FLOAT),ROLL=id(EntityDataSerializers.FLOAT),HEIGHT=id(EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Boolean> ENGINE=id(EntityDataSerializers.BOOLEAN),LIGHTS=id(EntityDataSerializers.BOOLEAN),BRAKE=id(EntityDataSerializers.BOOLEAN);
 private static <T> EntityDataAccessor<T> id(EntityDataSerializer<T> s){return SynchedEntityData.defineId(PickupEntity.class,s);}
 private final SnowmobilePhysics physics=new SnowmobilePhysics();
 final SimpleContainer cargo=new SimpleContainer(CARGO_SIZE);
 private int controls,lastInput=-100,lerpSteps;
 private Player previousDriver;
 private double lx,ly,lz,fallSpeed;
 private float lyaw,damage,posePitch,poseRoll,poseHeight;
 private final float[] opening=new float[3],previousOpening=new float[3];
 private float wheel,previousWheel,visualPitch,visualRoll,visualHeight,prevPitch,prevRoll,prevHeight,visualSteer,prevSteer;
 public PickupEntity(EntityType<? extends PickupEntity> t,Level l){super(t,l);setMaxUpStep(1.0f);blocksBuilding=true;cargo.addListener(c->updateLoad());}
 @Override protected void defineSynchedData(){entityData.define(COLOR,-1);entityData.define(OPEN,0);entityData.define(LOAD,0);entityData.define(SPEED,0f);entityData.define(STEER,0f);entityData.define(PITCH,0f);entityData.define(ROLL,0f);entityData.define(HEIGHT,0f);entityData.define(ENGINE,false);entityData.define(LIGHTS,false);entityData.define(BRAKE,false);}
 public int color(){return entityData.get(COLOR);}
 public void setColor(int id){entityData.set(COLOR,id>=0&&id<16?id:-1);}
 public float speed(){return entityData.get(SPEED);}
 public boolean engine(){return entityData.get(ENGINE);}
 public boolean lights(){return entityData.get(LIGHTS);}
 public boolean brake(){return entityData.get(BRAKE);}
 public int cargoStage(){return entityData.get(LOAD);}
 public boolean open(int bit){return (entityData.get(OPEN)&bit)!=0;}
 public float door(int bit,float part){int index=bit==LEFT?0:bit==RIGHT?1:2;return level().isClientSide?Mth.lerp(part,previousOpening[index],opening[index]):opening[index];}
 public float wheel(float part){return Mth.lerp(part,previousWheel,wheel);}
 public float steer(float part){return level().isClientSide?Mth.lerp(part,prevSteer,visualSteer):entityData.get(STEER);}
 public float pitch(float part){return level().isClientSide?Mth.lerp(part,prevPitch,visualPitch):entityData.get(PITCH);}
 public float roll(float part){return level().isClientSide?Mth.lerp(part,prevRoll,visualRoll):entityData.get(ROLL);}
 public float height(float part){return level().isClientSide?Mth.lerp(part,prevHeight,visualHeight):entityData.get(HEIGHT);}
 public Player driver(){return getFirstPassenger() instanceof Player p?p:null;}
 public void input(Player p,int keys){if(driver()==p){controls=keys&31;lastInput=tickCount;}}
 private void updateLoad(){
  if(level().isClientSide)return;
  int filled=0;for(int i=0;i<CARGO_SIZE;i++)if(!cargo.getItem(i).isEmpty())filled++;
  entityData.set(LOAD,PickupRules.cargoStage(filled));
 }
 private void toggle(int bit){setOpen(bit,!open(bit));}
 private void setOpen(int bit,boolean value){
  if(open(bit)==value)return;entityData.set(OPEN,value?entityData.get(OPEN)|bit:entityData.get(OPEN)&~bit);
  var event=bit==GATE?(value?Skiing.PICKUP_GATE_OPEN:Skiing.PICKUP_GATE_CLOSE):(value?Skiing.PICKUP_DOOR_OPEN:Skiing.PICKUP_DOOR_CLOSE);
  level().playSound(null,blockPosition(),event.get(),SoundSource.NEUTRAL,.85f,.97f+random.nextFloat()*.06f);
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
  AABB probe=new AABB(nose.x-.39,nose.y+1.02,nose.z-.39,nose.x+.39,nose.y+1.76,nose.z+.39);
  return level().getBlockCollisions(this,probe).iterator().hasNext();
 }
 @Override public void tick(){
  super.tick();
  if(level().isClientSide){
   for(int i=0;i<3;i++){previousOpening[i]=opening[i];opening[i]=Mth.approach(opening[i],open(1<<i)?1:0,.14f);}
   previousWheel=wheel;wheel+=speed()/.469f;
   prevPitch=visualPitch;prevRoll=visualRoll;prevHeight=visualHeight;prevSteer=visualSteer;
   visualPitch=Mth.approach(visualPitch,entityData.get(PITCH),1.25f);visualRoll=Mth.approach(visualRoll,entityData.get(ROLL),1.2f);visualSteer=Mth.approach(visualSteer,entityData.get(STEER),.26f);
   double prevBase=getY();
   if(lerpSteps>0){setPos(Mth.lerp(1d/lerpSteps,getX(),lx),Mth.lerp(1d/lerpSteps,getY(),ly),Mth.lerp(1d/lerpSteps,getZ(),lz));setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}
   visualHeight=TerrainPose.smoothOffset(visualHeight,prevBase,getY(),entityData.get(HEIGHT),.11f);return;
  }
  for(int i=0;i<3;i++)opening[i]=Mth.approach(opening[i],open(1<<i)?1:0,.14f);
  Player driver=driver();if(driver!=previousDriver){controls=0;lastInput=-100;previousDriver=driver;}
  if(driver==null||tickCount-lastInput>12)controls=0;
  boolean water=isInWater();if(water&&isUnderWater()&&driver!=null){ejectPassengers();driver=null;controls=0;}
  boolean powered=driver!=null&&!water;entityData.set(ENGINE,powered);
  boolean movingInput=powered&&(controls&3)!=0;
  int closing=PickupRules.autoCloseMask(driver!=null,movingInput||Math.abs(speed())>.045f);for(int bit:new int[]{LEFT,RIGHT,GATE})if((closing&bit)!=0)setOpen(bit,false);
  boolean on=supported(),near=!on&&!water&&!isNoGravity()&&TerrainPose.isStepDown(supportDrop());
  Block block=ground();boolean snow=block instanceof SnowLayerBlock||block==Blocks.SNOW_BLOCK||block==Blocks.POWDER_SNOW||block.defaultBlockState().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,new net.minecraft.resources.ResourceLocation(Skiing.ID,"snowmobile_snow")));
  boolean ice=block==Blocks.ICE||block==Blocks.PACKED_ICE||block==Blocks.BLUE_ICE||block==Blocks.FROSTED_ICE;
  SnowmobilePhysics.Surface surface=ice?SnowmobilePhysics.ICE:snow?SnowmobilePhysics.SNOW:SnowmobilePhysics.LAND;
  var motion=physics.tick(surface,getYRot(),on||near,powered,water,controls);
  setYRot(Mth.wrapDegrees(getYRot()+motion.yawChange()*.72f));entityData.set(STEER,motion.steering());
  if(driver!=null)driver.setYBodyRot(getYRot());
  if(on||near)fallSpeed=-.10;else fallSpeed=Math.max(-1.18,fallSpeed-.08);
  if(water)fallSpeed=Math.max(-.12,fallSpeed);if(isNoGravity())fallSpeed=0;
  Vec3 before=position();
  double dx=motion.x(),dz=motion.z();boolean crashed=wallAhead(dx,dz);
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
  long time=level().getDayTime()%24000L;boolean night=powered&&level().dimensionType().hasSkyLight()&&time>=12500&&time<=23500;
  entityData.set(LIGHTS,night);
  if(night)for(BlockPos p:lightPositions())if(level().getBlockState(p).isAir())level().setBlock(p,Skiing.SNOWMOBILE_LIGHT.get().defaultBlockState(),Block.UPDATE_ALL);
  setDeltaMovement(travelled.x,fallSpeed,travelled.z);
 }
 public Set<BlockPos> lightPositions(){
  Set<BlockPos> result=new HashSet<>();float yaw=(float)-Math.toRadians(getYRot());
  for(double z:new double[]{2.1,4,6.1,8.3,10.2})for(double x:new double[]{-.7,.7}){
   Vec3 v=position().add(new Vec3(x,.85+height(1),z).yRot(yaw));BlockPos base=BlockPos.containing(v);
   for(int up=0;up<2;up++){BlockPos p=base.above(up);if(!level().hasChunkAt(p))break;var s=level().getBlockState(p);if(s.isAir()||s.is(Skiing.SNOWMOBILE_LIGHT.get())){result.add(p);break;}}
  }return result;
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=2;}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(2,1.1,2);}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean canBeCollidedWith(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().size()<2;}
 @Override public boolean shouldRiderSit(){return true;}
 @Override protected void positionRider(Entity e,MoveFunction move){
  if(!hasPassenger(e))return;
  Vec3 v=new Vec3(getPassengers().indexOf(e)==0?DRIVER_X:-DRIVER_X,SEAT_Y,SEAT_Z);
  v=v.zRot((float)Math.toRadians(roll(1))).xRot((float)Math.toRadians(pitch(1))).yRot((float)-Math.toRadians(getYRot()));
  move.accept(e,getX()+v.x,getY()+v.y+height(1),getZ()+v.z);e.fallDistance=0;
 }
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity e){
  double side=getPassengers().indexOf(e)==0?-1:1;
  for(double sign:new double[]{side,-side}){Vec3 q=position().add(new Vec3(sign*1.65,.35,0).yRot((float)-Math.toRadians(getYRot())));if(level().noCollision(e,e.getBoundingBox().move(q.subtract(e.position()))))return q;}
  return position().add(0,2.4,0);
 }
 boolean cargoAccessible(Player p){return !isRemoved()&&open(GATE)&&!p.isPassenger()&&Math.abs(speed())<.05&&p.distanceToSqr(this)<64;}
 ItemStack asItem(){return new ItemStack(color()<0?Skiing.PICKUP.get():Skiing.PICKUP_COLORS.get(DyeColor.byId(color())).get());}
 @Override public ItemStack getPickResult(){return asItem();}
 public InteractionResult interactPart(Player p,int part){
  if(p.isSpectator()||p.isPassenger())return InteractionResult.PASS;
  if(level().isClientSide)return InteractionResult.SUCCESS;
  if(Math.abs(speed())>.05)return InteractionResult.CONSUME;
  if(part==LEFT||part==RIGHT||part==GATE){if(p.mayBuild())toggle(part);return InteractionResult.CONSUME;}
  if(part==PickupPicking.BED){
   if(!open(GATE)){if(p.mayBuild())setOpen(GATE,true);return InteractionResult.CONSUME;}
   if(cargoAccessible(p)&&p instanceof ServerPlayer sp)NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->new PickupMenu(id,inv,this),Component.literal("Expedition pickup cargo")),buf->{});
   return InteractionResult.CONSUME;
  }
  if(part==PickupPicking.CABIN){
   if(p.isShiftKeyDown()&&p.getMainHandItem().isEmpty()&&!isVehicle()&&cargo.isEmpty()&&p.mayBuild()){
    ItemStack s=asItem();if(!p.addItem(s))p.drop(s,false);discard();return InteractionResult.CONSUME;
   }
   if(!open(LEFT)&&!open(RIGHT)){p.displayClientMessage(Component.literal("Open a door first, then click inside the cabin."),true);return InteractionResult.CONSUME;}
   if(getPassengers().size()<2&&p.startRiding(this)){setOpen(GATE,false);p.displayClientMessage(Component.literal("W/S: drive or reverse • A/D: steer • Space: drift • Shift: exit"),true);}
   return InteractionResult.CONSUME;
  }
  return InteractionResult.PASS;
 }
 @Override public InteractionResult interactAt(Player p,Vec3 hit,InteractionHand hand){
  if(hand!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
  var pick=PickupPicking.select(p);return pick!=null&&pick.entity()==this?interactPart(p,pick.part()):InteractionResult.PASS;
 }
 @Override public InteractionResult interact(Player p,InteractionHand hand){return InteractionResult.PASS;}
 @Override public boolean hurt(DamageSource s,float amount){
  if(isInvulnerableTo(s)||isRemoved())return false;if(level().isClientSide)return true;
  if(s.getEntity() instanceof Player p&&!p.mayBuild())return false;
  damage+=amount;if(damage>=30||s.getEntity() instanceof Player p&&p.getAbilities().instabuild){
   ejectPassengers();Containers.dropContents(level(),this,cargo);
   if(level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOENTITYDROPS)&&!(s.getEntity() instanceof Player p&&p.getAbilities().instabuild))spawnAtLocation(asItem());discard();
  }return true;
 }
 @Override protected void addAdditionalSaveData(CompoundTag t){
  t.putInt("Color",color());t.putInt("Open",entityData.get(OPEN));t.putFloat("Damage",damage);
  ListTag list=new ListTag();for(int i=0;i<CARGO_SIZE;i++)if(!cargo.getItem(i).isEmpty()){CompoundTag q=new CompoundTag();q.putInt("Slot",i);cargo.getItem(i).save(q);list.add(q);}t.put("Cargo",list);
 }
 @Override protected void readAdditionalSaveData(CompoundTag t){
  setColor(t.contains("Color")?t.getInt("Color"):-1);entityData.set(OPEN,t.getInt("Open")&7);damage=t.getFloat("Damage");
  ListTag items=t.getList("Cargo",10);for(int i=0;i<items.size();i++){CompoundTag q=items.getCompound(i);int slot=q.getInt("Slot");if(slot>=0&&slot<CARGO_SIZE)cargo.setItem(slot,ItemStack.of(q));}updateLoad();
 }
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
