package com.daldon.skiing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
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
public final class AlpineEntity extends Entity {
 static final EntityDataAccessor<Boolean> BOARD=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.BOOLEAN),DRIFT=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.BOOLEAN),SNOW=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.BOOLEAN);
 static final EntityDataAccessor<Integer> COLOR=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.INT),CHARGE=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.INT);
 static final EntityDataAccessor<Float> SPEED=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.FLOAT),LEAN=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.FLOAT),PITCH=SynchedEntityData.defineId(AlpineEntity.class,EntityDataSerializers.FLOAT);
 static final TagKey<Block> SNOW_TAG=TagKey.create(Registries.BLOCK,new ResourceLocation(Skiing.ID,"snowmobile_snow"));
 final SnowmobilePhysics physics=new SnowmobilePhysics();int keys,last=-100,lerp,jumpCharge;boolean jumpHeld;double lx,ly,lz,fall;float lyaw;float lastPitch,renderPitch,lastLean,renderLean,lastHeight,renderHeight;
 public AlpineEntity(EntityType<? extends AlpineEntity> t,Level l){super(t,l);setMaxUpStep(.35f);}
 @Override protected void defineSynchedData(){entityData.define(BOARD,true);entityData.define(DRIFT,false);entityData.define(SNOW,false);entityData.define(COLOR,-1);entityData.define(CHARGE,0);entityData.define(SPEED,0f);entityData.define(LEAN,0f);entityData.define(PITCH,0f);}
 public void setup(boolean board,int color){entityData.set(BOARD,board);entityData.set(COLOR,color);}
 public boolean board(){return entityData.get(BOARD);}public int color(){return entityData.get(COLOR);}
 public float speed(){return entityData.get(SPEED);}public boolean drifting(){return entityData.get(DRIFT);}public int charge(){return entityData.get(CHARGE);}public boolean snow(){return entityData.get(SNOW);}
 public float height(float p){return Mth.lerp(p,lastHeight,renderHeight);}
 public float pitch(float p){return Mth.lerp(p,lastPitch,renderPitch);}public float lean(float p){return Mth.lerp(p,lastLean,renderLean);}
 public void input(Player p,int k){if(getFirstPassenger()==p){keys=k&63;last=tickCount;}}
 boolean snowy(BlockPos p){if(!level().hasChunkAt(p))return false;var s=level().getBlockState(p);return s.getBlock() instanceof SnowLayerBlock||s.is(SNOW_TAG)||net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(s.getBlock()).getPath().contains("tracked_snow")||s.is(Blocks.SNOW)||s.is(Blocks.SNOW_BLOCK)||s.is(Blocks.POWDER_SNOW)||s.is(Blocks.ICE)||s.is(Blocks.PACKED_ICE)||s.is(Blocks.BLUE_ICE);}
 double ground(double x,double z){
  if(!level().hasChunkAt(BlockPos.containing(x,getY(),z)))return Double.NaN;
  for(int y=Mth.floor(getY()+1.05);y>=Mth.floor(getY()-3);y--){BlockPos p=BlockPos.containing(x,y,z);var state=level().getBlockState(p);if(snowy(p)&&state.hasProperty(SnowLayerBlock.LAYERS)){double top=y+state.getValue(SnowLayerBlock.LAYERS)/8d;if(top<=getY()+1.1)return top;}var s=state.getCollisionShape(level(),p);for(AABB b:s.toAabbs())if(x-p.getX()>=b.minX&&x-p.getX()<=b.maxX&&z-p.getZ()>=b.minZ&&z-p.getZ()<=b.maxZ&&p.getY()+b.maxY<=getY()+1.08)return p.getY()+b.maxY;}return Double.NaN;
 }
 @Override public void tick(){
  super.tick();
  if(level().isClientSide){double prior=getY();lastHeight=renderHeight;lastPitch=renderPitch;lastLean=renderLean;renderPitch=Mth.lerp(.35f,renderPitch,entityData.get(PITCH));renderLean=Mth.lerp(.4f,renderLean,entityData.get(LEAN));if(lerp>0){setPos(Mth.lerp(1d/lerp,getX(),lx),Mth.lerp(1d/lerp,getY(),ly),Mth.lerp(1d/lerp,getZ(),lz));setYRot(Mth.rotLerp(1f/lerp,getYRot(),lyaw));lerp--;}renderHeight=TerrainPose.smoothOffset(renderHeight,prior,getY(),0,.10f);return;}
  boolean rider=getFirstPassenger() instanceof Player;int input=rider&&tickCount-last<12?keys:0;
  double rad=getYRot()*Mth.DEG_TO_RAD,dx=-Math.sin(rad),dz=Math.cos(rad);
  double front=ground(getX()+dx*.8,getZ()+dz*.8),rear=ground(getX()-dx*.8,getZ()-dz*.8);
  double grade=Double.isFinite(front)&&Double.isFinite(rear)?Mth.clamp((rear-front)/1.6,-1.3,1.3):0;
  double under=ground(getX(),getZ());boolean supported=onGround()||Double.isFinite(under)&&getY()-under>=-.16&&getY()-under<.16;boolean near=Double.isFinite(under)&&getY()-under>=0&&getY()-under<=1.05;
  boolean snow=snowy(BlockPos.containing(getX(),getY()-.03,getZ()))||snowy(BlockPos.containing(getX(),getY()-.4,getZ()))||Double.isFinite(under)&&getY()-under<1.15&&snowy(BlockPos.containing(getX(),under-.03,getZ()));
  entityData.set(SNOW,snow&&supported);float cap=snow?(board()?1.08f:1.16f):.44f;
  if((supported||near)&&rider&&physics.engineSpeed()>.08f){float downhill=(float)(grade*(snow?.050:.012));physics.gravity(downhill,cap);}
  int control=input;
  // W is a kick/pole push at low speed; gravity provides the high-speed acceleration.
  if((control&1)!=0&&(supported||near)&&physics.engineSpeed()<(snow?.96f:.31f))physics.gravity(snow?.041f:.027f,cap);
  control&=~1;
  if((control&2)!=0){physics.gravity(-.10f,cap);control&=~2;}
  var surface=new SnowmobilePhysics.Surface(cap,snow?.84f:.98f,snow?.012f:.050f);
  boolean press=(input&32)!=0;boolean jump=false;
  if(press&&supported){jumpCharge=Math.min(16,jumpCharge+1);}
  if(!press&&jumpHeld&&jumpCharge>0&&supported){fall=.28+Math.min(.48,Math.abs(physics.actualSpeed())*.38)+jumpCharge*.009;jump=true;level().playSound(null,blockPosition(),Skiing.POWER_JUMP.get(),net.minecraft.sounds.SoundSource.PLAYERS,.8f,.9f+(float)Math.min(.4,Math.abs(physics.actualSpeed())*.2));}
  if(!press)jumpCharge=0;jumpHeld=press;
  setMaxUpStep(Math.abs(physics.actualSpeed())>.18f?1.05f:.35f);
  if(supported&&!jump)setOnGround(true);
  boolean wasDrifting=physics.drifting();var motion=physics.tick(surface,getYRot(),supported&&!jump||near&&!jump&&fall<=0,rider&&!isInWater(),isInWater(),control);
  if(!wasDrifting&&physics.drifting())level().playSound(null,blockPosition(),Skiing.ALPINE_DRIFT.get(),net.minecraft.sounds.SoundSource.PLAYERS,.65f,.9f);
  setYRot(Mth.wrapDegrees(getYRot()+motion.yawChange()*(board()?.8f:1.1f)));
  if(!jump)fall=supported&&fall<=0?-.08:Math.max(-.86,fall-.08);
  Vec3 before=position();
  double horizontal=Math.hypot(motion.x(),motion.z()),scale=horizontal>cap?cap/horizontal:1;
  double mx=motion.x()*scale,mz=motion.z()*scale;
  setDeltaMovement(mx,fall,mz);
  int steps=Math.max(1,Math.min(4,(int)Math.ceil(Math.max(Math.hypot(mx,mz),Math.abs(fall))/.34)));boolean wall=false;
  for(int i=0;i<steps;i++){
   double sx=mx/steps,sz=mz/steps;Vec3 at=position();
   // Check the swept footprint and its step-up margin before any collision/shape access.
   AABB sweep=getBoundingBox().expandTowards(sx,fall/steps,sz).inflate(.12,0,.12);
   if(!level().hasChunkAt(BlockPos.containing(sweep.minX,getY(),sweep.minZ))||!level().hasChunkAt(BlockPos.containing(sweep.minX,getY(),sweep.maxZ))||!level().hasChunkAt(BlockPos.containing(sweep.maxX,getY(),sweep.minZ))||!level().hasChunkAt(BlockPos.containing(sweep.maxX,getY(),sweep.maxZ))){wall=true;fall=0;break;}
   move(MoverType.SELF,new Vec3(sx,fall/steps,sz));
   boolean collided=horizontalCollision;
   if(collided&&supported&&!jump&&fall>=-.12&&Math.abs(physics.engineSpeed())>.18f){
    double h=ground(at.x+sx,at.z+sz),rise=h-getY();
    if(Double.isFinite(h)&&rise>.04&&rise<=1.05&&level().noCollision(this,getBoundingBox().move(0,rise+.015,0))){
     move(MoverType.SELF,new Vec3(0,rise+.015,0));move(MoverType.SELF,new Vec3(at.x+sx-getX(),0,at.z+sz-getZ()));collided=horizontalCollision;
    }
   }
   wall|=collided;
   if(!jump&&fall<=0){
    double h=ground(getX(),getZ());double diff=h-getY();
    // Snow layer visual surface is raised gently; a down-step is ridden down with gravity.
    if(Double.isFinite(h)&&diff>.001&&diff<=.14)move(MoverType.SELF,new Vec3(0,diff,0));
   }
   if(wall)break;
  }
  Vec3 moved=position().subtract(before);physics.afterMove(moved.x,moved.z,wall);
  if(onGround()&&fall<0||moved.y>fall+.12&&verticalCollision&&fall<0)fall=0;
  if(rider&&snow&&supported&&!jump&&moved.y<-.075&&Math.hypot(moved.x,moved.z)>.08)physics.gravity((float)Math.min(.14,-moved.y*.15),cap);
  entityData.set(SPEED,physics.actualSpeed());entityData.set(DRIFT,physics.drifting());entityData.set(CHARGE,physics.driftCharge());entityData.set(LEAN,motion.steering()*(physics.drifting()?23f:12f));entityData.set(PITCH,(float)Mth.clamp(-Math.toDegrees(Math.atan(grade)),-27,27));
  setDeltaMovement(moved.x,fall,moved.z);
 }
 public boolean polePush(Player who){if(board()||getFirstPassenger()!=who||tickCount-lastPole<12)return false;lastPole=tickCount;physics.gravity(.27f,1.25f);return true;}
 int lastPole=-100;
 @Override public boolean shouldRiderSit(){return false;}
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){if(teleport&&position().distanceToSqr(new Vec3(x,y,z))>16){setPos(x,y,z);setYRot(yaw);lerp=0;renderHeight=lastHeight=0;return;}lx=x;ly=y;lz=z;lyaw=yaw;lerp=3;}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().isEmpty();}
 @Override protected void positionRider(Entity p,MoveFunction move){p.fallDistance=0;move.accept(p,getX(),getY()+.13,getZ());}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){return position().add(0,.15,0);}
 ItemStack item(){ItemStack s=new ItemStack(color()<0?(board()?Skiing.SNOWBOARD.get():Skiing.SKIS.get()):(board()?Skiing.BOARD_COLORS:Skiing.SKI_COLORS).get(DyeColor.byId(color())).get());if(hasCustomName())s.setHoverName(getCustomName());return s;}
 @Override public ItemStack getPickResult(){return item();}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
  ItemStack held=p.getItemInHand(hand);
  if(!level().isClientSide){
   if(held.getItem() instanceof DyeItem dye&&!isVehicle()){entityData.set(COLOR,dye.getDyeColor().getId());if(!p.isCreative())held.shrink(1);}
   else if(p.isShiftKeyDown()&&(!isVehicle()||getFirstPassenger()==p)){if(isVehicle())ejectPassengers();ItemStack s=item();if(!p.addItem(s))p.drop(s,false);discard();}
   else if(!isVehicle())p.startRiding(this);
  }return InteractionResult.sidedSuccess(level().isClientSide);
 }
 @Override public boolean causeFallDamage(float distance,float multiplier,DamageSource source){
  fallDistance=0;for(Entity rider:getPassengers())rider.fallDistance=0;return false;
 }
 @Override public boolean hurt(DamageSource s,float a){if(WinterSafety.isFall(s))return false;if(!level().isClientSide&&!isVehicle()){spawnAtLocation(item());discard();}return true;}
 @Override protected void readAdditionalSaveData(CompoundTag t){setup(t.getBoolean("Board"),t.contains("Color")?t.getInt("Color"):-1);}
 @Override protected void addAdditionalSaveData(CompoundTag t){t.putBoolean("Board",board());t.putInt("Color",color());}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
