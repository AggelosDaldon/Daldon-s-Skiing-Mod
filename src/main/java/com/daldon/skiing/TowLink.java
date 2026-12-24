package com.daldon.skiing;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
/** A persistent two-way hitch. A parked cart remains an independent entity and inventory. */
public final class TowLink {
 private static final TicketType<UUID> TICKET=TicketType.create("daldon_cargo_hitch",java.util.Comparator.<UUID>naturalOrder(),40);
 private final Entity vehicle;
 private UUID linked;private BlockPos last;
 public TowLink(Entity vehicle){this.vehicle=vehicle;}
 public boolean linked(){return linked!=null;}
 public boolean owns(SnowTrailer t){return t.getUUID().equals(linked);}
 public SnowTrailer cart(){return linked!=null&&vehicle.level() instanceof ServerLevel l&&l.getEntity(linked) instanceof SnowTrailer t?t:null;}
 public static TowLink of(Entity e){return e instanceof PickupEntity p?p.towing:e instanceof VintageEntity v?v.towing:e instanceof SnowmobileEntity s?s.towing:null;}
 public static double hitch(Entity e){return e instanceof SnowmobileEntity?SnowTrailer.HITCH:e instanceof PickupEntity p?36.625/16:31.625/16;}
 public static Vec3 hitchPosition(Entity e){return hitchPosition(e,1);}
 public static Vec3 hitchPosition(Entity e,float part){
  float yaw=net.minecraft.util.Mth.rotLerp(part,e.yRotO,e.getYRot()),pitch=0,roll=0,height=0;
  if(e instanceof SnowmobileEntity s){pitch=s.terrainPitch(part);roll=s.terrainRoll(part);height=s.terrainHeight(part);}
  else if(e instanceof PickupEntity p){pitch=p.pitch(part);roll=p.roll(part);height=p.height(part);}
  else if(e instanceof VintageEntity v){pitch=v.pitch(part);roll=v.roll(part);height=v.height(part);}
  if(!e.level().isClientSide)yaw=e.getYRot();
  var q=new org.joml.Quaternionf().rotationY((float)Math.toRadians(-yaw)).rotateX((float)Math.toRadians(-pitch)).rotateZ((float)Math.toRadians(-roll));
  var a=q.transform(new org.joml.Vector3f(0,e instanceof SnowmobileEntity?.4375f:.59375f,(float)-hitch(e)));
  return (e.level().isClientSide?e.getPosition(part):e.position()).add(a.x,a.y+height,a.z);
 }
 public boolean attach(SnowTrailer t){
  if(linked()||t.parent!=null||t.car()!=(vehicle instanceof PickupEntity||vehicle instanceof VintageEntity))return false;
  linked=t.getUUID();last=t.blockPosition();t.attach(vehicle);return true;
 }
 public boolean install(boolean car){return install(car,false);}
 public boolean install(boolean car,boolean carrier){if(linked()||carrier&&!car)return false;
  var t=Skiing.TRAILER.get().create(vehicle.level());if(t==null)return false;t.setCar(car);t.setCarrier(carrier);t.setYRot(vehicle.getYRot());
  Vec3 pos=hitchPosition(vehicle).subtract(Vec3.directionFromRotation(0,vehicle.getYRot()).scale(t.drawbar()));
  // Find terrain independently; never create a cart inside a solid block.
  boolean placed=false;for(double dy:new double[]{0,.5,1,1.5,-.5,-1}){t.setPos(pos.x,pos.y-t.hitchHeight()+dy+.01,pos.z);if(vehicle.level().noCollision(t)){placed=true;break;}}
  if(!placed||!vehicle.level().addFreshEntity(t))return false;
  if(!attach(t)){t.discard();return false;}return true;
 }
 public void detach(){SnowTrailer t=cart();if(t!=null)t.detach();linked=null;last=null;}
 public void toggle(Player p){
  if(vehicle.level().isClientSide||!p.mayBuild())return;
  if(linked()){
   if(cart()==null){p.displayClientMessage(Component.literal("Waiting for the attached trailer to load."),true);return;}
   detach();p.displayClientMessage(Component.literal("Trailer detached. Cargo remains in the trailer."),true);
  }else{
   Vec3 h=hitchPosition(vehicle);var nearest=vehicle.level().getEntitiesOfClass(SnowTrailer.class,vehicle.getBoundingBox().inflate(6),t->t.parent==null&&t.car()==!(vehicle instanceof SnowmobileEntity)&&t.hitchPoint().distanceToSqr(h)<=9&&t.position().subtract(vehicle.position()).dot(Vec3.directionFromRotation(0,vehicle.getYRot()))<.35)
     .stream().min(java.util.Comparator.comparingDouble(t->t.hitchPoint().distanceToSqr(h))).orElse(null);
   if(nearest==null||!attach(nearest)){p.displayClientMessage(Component.literal("Bring the rear hitch closer to a parked trailer."),true);return;}
   p.displayClientMessage(Component.literal("Trailer attached."),true);
  }
  vehicle.level().playSound(null,vehicle.blockPosition(),net.minecraft.sounds.SoundEvents.LEVER_CLICK,net.minecraft.sounds.SoundSource.NEUTRAL,.65f,.85f);
 }
 public boolean strained(){SnowTrailer t=cart();return linked()&&(t==null||t.hitchPoint().subtract(hitchPosition(vehicle)).horizontalDistance()>1.25);}
 public Vec3 limitMove(double x,double z){
  if(!linked())return new Vec3(x,0,z);SnowTrailer t=cart();if(t==null||t.carrier()&&t.rampOpen())return Vec3.ZERO;
  Vec3 gap=hitchPosition(vehicle).subtract(t.hitchPoint());
  if(gap.horizontalDistance()>.55&&gap.x*x+gap.z*z>0){double factor=Math.max(0,Math.min(1,(1.35-gap.horizontalDistance())/.80));return new Vec3(x*factor,0,z*factor);}
  return new Vec3(x,0,z);
 }
 public void tick(){
  if(!linked()||!(vehicle.level() instanceof ServerLevel l))return;
  SnowTrailer t=cart();
  if(t==null){if(last!=null)l.getChunkSource().addRegionTicket(TICKET,new ChunkPos(last),2,linked);return;}
  if(t.parent!=null&&!vehicle.getUUID().equals(t.parent)){linked=null;last=null;return;}
  t.attach(vehicle);t.follow(vehicle);last=t.blockPosition();
  if(vehicle.isVehicle()||vehicle.getDeltaMovement().horizontalDistance()>.03)l.getChunkSource().addRegionTicket(TICKET,new ChunkPos(last),2,linked);
 }
 public void save(CompoundTag n){if(linked!=null)n.putUUID("LinkedCart",linked);if(last!=null)n.putLong("LinkedCartPos",last.asLong());}
 public void load(CompoundTag n){if(n.hasUUID("LinkedCart"))linked=n.getUUID("LinkedCart");if(n.contains("LinkedCartPos"))last=BlockPos.of(n.getLong("LinkedCartPos"));}
 public void migrateSnow(CompoundTag n){load(n);if(linked==null&&n.hasUUID("Trailer"))linked=n.getUUID("Trailer");if(last==null&&n.contains("TrailerLast"))last=BlockPos.of(n.getLong("TrailerLast"));}
}
