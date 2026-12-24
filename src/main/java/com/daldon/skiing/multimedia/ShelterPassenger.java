package com.daldon.skiing.multimedia;

import com.daldon.skiing.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
/** Invisible upright mobile floor anchor. The player rides this rather than the tilted car. */
public final class ShelterPassenger extends Entity {
 private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> TENT=net.minecraft.network.syncher.SynchedEntityData.defineId(ShelterPassenger.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);private double localX,localZ;private int keys,lastInput=-100;
 public ShelterPassenger(EntityType<? extends ShelterPassenger> type,Level level){super(type,level);setNoGravity(true);}
 public static ShelterPassenger of(Player p){return p.getVehicle() instanceof ShelterPassenger a?a:null;}
 public Entity car(){return getVehicle();}
 public boolean tent(){return entityData.get(TENT);}
 public boolean belongs(Entity e){return getVehicle()==e;}
 public static boolean enter(ServerPlayer p,Entity car,boolean tent){var s=MultimediaState.of(car);if(s==null||p.isPassenger()||Math.abs(VehicleWorkshop.speed(car))>.035||!p.isAlive()||p.distanceToSqr(car)>32)return false;
  if(tent&&(!s.tentDeployed()||!s.flag(MultimediaState.TENT_DOOR))||!tent&&(!s.installed(MultimediaState.Feature.CAMPER)||!s.flag(MultimediaState.CAMPER_DOOR)))return false;
  long occupied=car.getPassengers().stream().filter(e->e instanceof ShelterPassenger).count();if(occupied>=2)return false;ShelterPassenger a=Skiing.SHELTER_PASSENGER.get().create(car.level());if(a==null)return false;
  a.entityData.set(TENT,tent);a.localX=tent?(car instanceof PickupEntity?43.2:34.7)/-16.:3.7/-16.;a.localZ=tent?(car instanceof PickupEntity?7:6.55)/-16.:39.5/-16.;Vec3 start=a.world(car);a.setPos(start.x,start.y,start.z);if(!car.level().addFreshEntity(a)||!a.startRiding(car,true)){a.discard();return false;}if(!p.startRiding(a,true)){a.discard();return false;}return true;
 }
 public Vec3 world(Entity car){double floor=tent()?(car instanceof PickupEntity?42.4:46.65)/16:24.22/16.;float height=car instanceof PickupEntity p?p.height(1):car instanceof VintageEntity v?v.height(1):0;return car.position().add(new Vec3(localX,floor+height,localZ).yRot((float)-Math.toRadians(car.getYRot())));}
 public void input(Player p,int mask){if(getFirstPassenger()==p){keys=mask&15;lastInput=tickCount;}}
 @Override public void tick(){super.tick();if(level().isClientSide)return;Entity car=getVehicle();if(car==null||car.isRemoved()||getFirstPassenger()==null){ejectPassengers();discard();return;}if(!(getFirstPassenger() instanceof Player p))return;
  if(tickCount-lastInput>10)keys=0;Vec3 f=Vec3.directionFromRotation(0,p.getYRot()).yRot((float)Math.toRadians(car.getYRot())),right=new Vec3(-f.z,0,f.x);double x=f.x*((keys&1)!=0?1:0)-f.x*((keys&2)!=0?1:0)+right.x*((keys&8)!=0?1:0)-right.x*((keys&4)!=0?1:0),z=f.z*((keys&1)!=0?1:0)-f.z*((keys&2)!=0?1:0)+right.z*((keys&8)!=0?1:0)-right.z*((keys&4)!=0?1:0);double len=Math.hypot(x,z);if(len>0){x*=.095/Math.max(1,len);z*=.095/Math.max(1,len);double nx=localX+x,nz=localZ+z;
   if(tent()){double minX=car instanceof PickupEntity?-2.68:-2.15,maxX=car instanceof PickupEntity?.58:.57;localX=clamp(nx,minX,maxX);localZ=clamp(nz,car instanceof PickupEntity?-.68:-1.12,car instanceof PickupEntity?.89:.28);}
   else{ // clear walking aisle: avoid bed on one side and crafting bench/heater on the other.
    localX=clamp(nx,-.29,.035);localZ=clamp(nz,-2.83,-.92);
   }
  }Vec3 target=world(car);setPos(target.x,target.y,target.z);setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
 }
 public boolean mayExit(){Entity car=getVehicle();var state=MultimediaState.of(car);return state==null||Math.abs(VehicleWorkshop.speed(car))<.035&&(tent()?state.flag(MultimediaState.TENT_DOOR):state.flag(MultimediaState.CAMPER_DOOR));}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){Entity car=getVehicle();if(car==null)return position();double x=tent()?(car instanceof PickupEntity?-58.45:-49.95)/16.:-25.79/16.-.3;double z=tent()?-(car instanceof PickupEntity?7:6.55)/16.:-42.4/16.;Vec3 a=car.position().add(new Vec3(x,0,z).yRot((float)-Math.toRadians(car.getYRot())));var hit=level().clip(new net.minecraft.world.level.ClipContext(a.add(0,3,0),a.add(0,-2,0),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,p));return hit.getType()==net.minecraft.world.phys.HitResult.Type.MISS?a:hit.getLocation().add(0,.01,0);}
 private static double clamp(double n,double a,double b){return Math.max(a,Math.min(b,n));}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().isEmpty();}
 @Override protected void positionRider(Entity e,MoveFunction move){if(hasPassenger(e))move.accept(e,getX(),getY(),getZ());}
 @Override public boolean shouldRiderSit(){return false;}
 @Override protected void defineSynchedData(){entityData.define(TENT,false);}
 @Override protected void readAdditionalSaveData(CompoundTag t){entityData.set(TENT,t.getBoolean("Tent"));localX=t.getDouble("LocalX");localZ=t.getDouble("LocalZ");}
 @Override protected void addAdditionalSaveData(CompoundTag t){t.putBoolean("Tent",tent());t.putDouble("LocalX",localX);t.putDouble("LocalZ",localZ);}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
