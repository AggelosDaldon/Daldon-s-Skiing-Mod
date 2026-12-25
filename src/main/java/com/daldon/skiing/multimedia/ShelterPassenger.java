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
/** Seat anchor ONLY. Walking, stairs, ladders and roofs use real collision and platform movement. */
public final class ShelterPassenger extends Entity {
 private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> TENT=net.minecraft.network.syncher.SynchedEntityData.defineId(ShelterPassenger.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
 private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> SEATED=net.minecraft.network.syncher.SynchedEntityData.defineId(ShelterPassenger.class,net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);
 private double mx=-13.5,my=31.22,mz=18;
 public ShelterPassenger(EntityType<? extends ShelterPassenger> type,Level level){super(type,level);setNoGravity(true);}
 public static ShelterPassenger of(Player p){return p.getVehicle() instanceof ShelterPassenger a?a:null;}
 public Entity car(){return getVehicle();}
 public boolean tent(){return entityData.get(TENT);}
 public boolean seated(){return entityData.get(SEATED);}
 public boolean belongs(Entity e){return getVehicle()==e;}
 public static boolean sit(ServerPlayer p,Entity car){if(p.isPassenger()||!ModuleCollision.inside(car,p,false)||!p.isAlive())return false;double chosen=-1;for(double z:new double[]{17,26})if(car.getPassengers().stream().noneMatch(e->e instanceof ShelterPassenger a&&a.seated()&&Math.abs(a.mz-z)<1)){chosen=z;break;}if(chosen<0)return false;ShelterPassenger a=Skiing.SHELTER_PASSENGER.get().create(car.level());if(a==null)return false;a.entityData.set(SEATED,true);a.mz=chosen;Vec3 at=a.world(car);a.setPos(at.x,at.y,at.z);if(!car.level().addFreshEntity(a)||!a.startRiding(car,true)){a.discard();return false;}if(!p.startRiding(a,true)){a.discard();return false;}p.setYRot(car.getYRot()-90);return true;}
 public Vec3 world(Entity car){return ModuleCollision.world(car,new Vec3(mx,my,mz));}
 public void input(Player p,int mask){} // intentionally no walking by riding packet
 @Override public void tick(){super.tick();if(level().isClientSide)return;Entity car=getVehicle();if(car==null||car.isRemoved()||getFirstPassenger()==null||!seated()||!MultimediaState.SHELTERS_ENABLED){ejectPassengers();discard();return;}Vec3 target=world(car);setPos(target.x,target.y,target.z);setDeltaMovement(Vec3.ZERO);getFirstPassenger().fallDistance=0;}
 public boolean mayExit(){return true;}
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){Entity car=getVehicle();if(car==null)return position();if(!MultimediaState.SHELTERS_ENABLED){var cabin=VehicleCabin.of(car);Vec3 exit=cabin==null?null:cabin.exit(p);return exit==null?car.position().add(new Vec3(1.9,.2,0).yRot((float)-Math.toRadians(car.getYRot()))):exit;}return ModuleCollision.world(car,new Vec3(-3.3,24.3,mz));}
 @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().isEmpty();}
 @Override protected void positionRider(Entity e,MoveFunction move){if(hasPassenger(e))move.accept(e,getX(),getY(),getZ());}
 @Override public boolean shouldRiderSit(){return seated();}
 @Override protected void defineSynchedData(){entityData.define(TENT,false);entityData.define(SEATED,false);}
 @Override protected void readAdditionalSaveData(CompoundTag t){entityData.set(TENT,t.getBoolean("Tent"));entityData.set(SEATED,t.getBoolean("Seated"));if(t.contains("SeatZ"))mz=t.getDouble("SeatZ");}
 @Override protected void addAdditionalSaveData(CompoundTag t){t.putBoolean("Tent",tent());t.putBoolean("Seated",seated());t.putDouble("SeatZ",mz);}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
