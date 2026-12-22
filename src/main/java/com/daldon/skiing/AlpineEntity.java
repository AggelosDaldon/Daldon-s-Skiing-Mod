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
 final SnowmobilePhysics physics=new SnowmobilePhysics();int keys,last=-100,lerp,jumpCharge;boolean jumpHeld;double lx,ly,lz,fall;float lyaw;float lastPitch,renderPitch,lastLean,renderLean;
 public AlpineEntity(EntityType<? extends AlpineEntity> t,Level l){super(t,l);setMaxUpStep(.35f);}
 @Override protected void defineSynchedData(){entityData.define(BOARD,true);entityData.define(DRIFT,false);entityData.define(SNOW,false);entityData.define(COLOR,-1);entityData.define(CHARGE,0);entityData.define(SPEED,0f);entityData.define(LEAN,0f);entityData.define(PITCH,0f);}
 public void setup(boolean board,int color){entityData.set(BOARD,board);entityData.set(COLOR,color);}
 public boolean board(){return entityData.get(BOARD);}public int color(){return entityData.get(COLOR);}
 public float speed(){return entityData.get(SPEED);}public boolean drifting(){return entityData.get(DRIFT);}public int charge(){return entityData.get(CHARGE);}public boolean snow(){return entityData.get(SNOW);}
 public float pitch(float p){return Mth.lerp(p,lastPitch,renderPitch);}public float lean(float p){return Mth.lerp(p,lastLean,renderLean);}
 public void input(Player p,int k){if(getFirstPassenger()==p){keys=k&63;last=tickCount;}}
 boolean snowy(BlockPos p){var s=level().getBlockState(p);return s.is(SNOW_TAG)||s.is(Blocks.SNOW)||s.is(Blocks.SNOW_BLOCK)||s.is(Blocks.POWDER_SNOW)||s.is(Blocks.ICE)||s.is(Blocks.PACKED_ICE)||s.is(Blocks.BLUE_ICE);}
 double ground(double x,double z){
  for(int y=Mth.floor(getY()+1.05);y>=Mth.floor(getY()-3);y--){BlockPos p=BlockPos.containing(x,y,z);var state=level().getBlockState(p);if(snowy(p)&&state.hasProperty(SnowLayerBlock.LAYERS)){double top=y+state.getValue(SnowLayerBlock.LAYERS)/8d;if(top<=getY()+1.1)return top;}var s=state.getCollisionShape(level(),p);for(AABB b:s.toAabbs())if(x-p.getX()>=b.minX&&x-p.getX()<=b.maxX&&z-p.getZ()>=b.minZ&&z-p.getZ()<=b.maxZ&&p.getY()+b.maxY<=getY()+1.08)return p.getY()+b.maxY;}return Double.NaN;
 }
 @Override public void tick(){
  super.tick();
  if(level().isClientSide){lastPitch=renderPitch;lastLean=renderLean;renderPitch=Mth.lerp(.35f,renderPitch,entityData.get(PITCH));renderLean=Mth.lerp(.4f,renderLean,entityData.get(LEAN));if(lerp>0){setPos(Mth.lerp(1d/lerp,getX(),lx),Mth.lerp(1d/lerp,getY(),ly),Mth.lerp(1d/lerp,getZ(),lz));setYRot(Mth.rotLerp(1f/lerp,getYRot(),lyaw));lerp--;}return;}
  boolean rider=getFirstPassenger() instanceof Player;int input=rider&&tickCount-last<12?keys:0;
  double rad=getYRot()*Mth.DEG_TO_RAD,dx=-Math.sin(rad),dz=Math.cos(rad);
  double front=ground(getX()+dx*.8,getZ()+dz*.8),rear=ground(getX()-dx*.8,getZ()-dz*.8);
  double grade=Double.isFinite(front)&&Double.isFinite(rear)?Mth.clamp((rear-front)/1.6,-1.3,1.3):0;
  double under=ground(getX(),getZ());boolean supported=onGround()||Double.isFinite(under)&&Math.abs(getY()-under)<.22;
  boolean snow=snowy(BlockPos.containing(getX(),getY()-.03,getZ()))||snowy(BlockPos.containing(getX(),getY()-.4,getZ()));
  entityData.set(SNOW,snow&&supported);float cap=snow?(board()?1.92f:2.08f):.44f;
  if(supported&&rider){float downhill=(float)(grade*(snow?.115:.030));physics.gravity(downhill,cap);}
  int control=input;
  // W is a kick/pole push at low speed; gravity provides the high-speed acceleration.
  if(physics.engineSpeed()>(snow?.74f:.30f))control&=~1;
  if((control&2)!=0){physics.gravity(-.10f,cap);control&=~2;}
  var surface=new SnowmobilePhysics.Surface(cap,snow?.84f:.98f,snow?.007f:.065f);
  boolean press=(input&32)!=0;boolean jump=false;
  if(press&&supported){jumpCharge=Math.min(16,jumpCharge+1);}
  if(!press&&jumpHeld&&jumpCharge>0&&supported){fall=.28+Math.min(.48,Math.abs(physics.actualSpeed())*.38)+jumpCharge*.009;jump=true;}
  if(!press)jumpCharge=0;jumpHeld=press;
  setMaxUpStep(Math.abs(physics.actualSpeed())>.32f?1.05f:.35f);
  var motion=physics.tick(surface,getYRot(),supported,rider&&!isInWater(),isInWater(),control);
  setYRot(Mth.wrapDegrees(getYRot()+motion.yawChange()*(board()?.8f:1.1f)));
  if(!jump)fall=supported&&fall<=0?-.09:Math.max(-1.1,fall-.08);
  Vec3 before=position();int steps=Math.max(1,(int)Math.ceil(Math.hypot(motion.x(),motion.z())/.3));boolean wall=false,follow=supported&&!jump&&fall<=0;
  for(int i=0;i<steps;i++){
   move(MoverType.SELF,new Vec3(motion.x()/steps,follow?-.08:fall/steps,motion.z()/steps));wall|=horizontalCollision;
   if(follow){double h=ground(getX(),getZ());if(Double.isFinite(h)&&Math.abs(getY()-h)<1.12){double diff=h-getY();if(diff>0||diff<-.02)move(MoverType.SELF,new Vec3(0,diff,0));}else follow=false;}
   if(wall)break;
  }
  Vec3 moved=position().subtract(before);physics.afterMove(moved.x,moved.z,wall);
  if(onGround()&&fall<0)fall=0;
  if(rider&&snow&&!jump&&moved.y<-.075&&Math.hypot(moved.x,moved.z)>.08)physics.gravity((float)Math.min(.33,-moved.y*.28),cap);
  entityData.set(SPEED,physics.actualSpeed());entityData.set(DRIFT,physics.drifting());entityData.set(CHARGE,physics.driftCharge());entityData.set(LEAN,motion.steering()*(physics.drifting()?23f:12f));entityData.set(PITCH,(float)Mth.clamp(-Math.toDegrees(Math.atan(grade)),-27,27));
  setDeltaMovement(moved.x,fall,moved.z);
 }
 public boolean polePush(Player who){if(board()||getFirstPassenger()!=who||tickCount-lastPole<12)return false;lastPole=tickCount;physics.gravity(.27f,1.25f);return true;}
 int lastPole=-100;
 @Override public boolean shouldRiderSit(){return false;}
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){if(teleport){setPos(x,y,z);setYRot(yaw);lerp=0;return;}lx=x;ly=y;lz=z;lyaw=yaw;lerp=2;}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean isPushable(){return false;}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().isEmpty();}
 @Override protected void positionRider(Entity p,MoveFunction move){move.accept(p,getX(),getY()+.13,getZ());}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){return position().add(0,.15,0);}
 ItemStack item(){ItemStack s=new ItemStack(color()<0?(board()?Skiing.SNOWBOARD.get():Skiing.SKIS.get()):(board()?Skiing.BOARD_COLORS:Skiing.SKI_COLORS).get(DyeColor.byId(color())).get());if(hasCustomName())s.setHoverName(getCustomName());return s;}
 @Override public ItemStack getPickResult(){return item();}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
  ItemStack held=p.getItemInHand(hand);
  if(!level().isClientSide){
   if(held.getItem() instanceof DyeItem dye&&!isVehicle()){entityData.set(COLOR,dye.getDyeColor().getId());if(!p.isCreative())held.shrink(1);}
   else if(p.isShiftKeyDown()&&!isVehicle()){ItemStack s=item();if(!p.addItem(s))p.drop(s,false);discard();}
   else if(!isVehicle())p.startRiding(this);
  }return InteractionResult.sidedSuccess(level().isClientSide);
 }
 @Override public boolean hurt(DamageSource s,float a){if(!level().isClientSide&&!isVehicle()){spawnAtLocation(item());discard();}return true;}
 @Override protected void readAdditionalSaveData(CompoundTag t){setup(t.getBoolean("Board"),t.contains("Color")?t.getInt("Color"):-1);}
 @Override protected void addAdditionalSaveData(CompoundTag t){t.putBoolean("Board",board());t.putInt("Color",color());}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
