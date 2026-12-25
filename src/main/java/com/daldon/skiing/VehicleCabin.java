package com.daldon.skiing;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/** Persistent, synchronized cabin equipment and independently selectable seats. */
public final class VehicleCabin {
 public static final int SEAT_FIRST=50, RADIO=54,GLOVE=55;
 private final Entity car;private final int count;
 private final EntityDataAccessor<CompoundTag> seatData;
 private final EntityDataAccessor<ItemStack> discData;
 private final EntityDataAccessor<Integer> serialData;
 private final EntityDataAccessor<Boolean> gloveOpenData;
 public final SimpleContainer glove=new SimpleContainer(9);
 private final java.util.ArrayList<ItemStack> discs=new java.util.ArrayList<>();private int selectedDisc;
 private UUID reserved;private int requested=-1,openers;
 private float previousLid,visualLid;
 public VehicleCabin(Entity car,int count,EntityDataAccessor<CompoundTag> seats,EntityDataAccessor<ItemStack> disc,EntityDataAccessor<Integer> serial,EntityDataAccessor<Boolean> open){
  this.car=car;this.count=count;seatData=seats;discData=disc;serialData=serial;gloveOpenData=open;
 }
 public static VehicleCabin of(Entity car){return car instanceof PickupEntity p?p.cabin:car instanceof VintageEntity v?v.cabin:null;}
 public static boolean seatPart(int part){return part>=SEAT_FIRST&&part<SEAT_FIRST+4;}
 public static int doorForSeat(int seat){return (seat&1)==0?PickupEntity.LEFT:PickupEntity.RIGHT;}
 public int seat(Entity passenger){if(passenger instanceof com.daldon.skiing.multimedia.ShelterPassenger)return -1;
  CompoundTag tag=car.getEntityData().get(seatData);
  for(int i=0;i<count;i++){String key="Seat"+i;if(tag.hasUUID(key)&&tag.getUUID(key).equals(passenger.getUUID()))return i;}
  // Old saves and the brief client interval before entity data arrives.
  if(car.hasPassenger(passenger)){
   int i=car.getPassengers().indexOf(passenger);return Math.max(passenger instanceof Mob?1:0,Math.min(count-1,i));
  }
  return -1;
 }
 public Entity occupant(int index){for(Entity e:car.getPassengers())if(seat(e)==index)return e;return null;}
 public Player driver(){return occupant(0) instanceof Player p?p:null;}
 public boolean available(int index){return index>=0&&index<count&&occupant(index)==null;}
 public boolean canAdd(Entity e){if(car.getPassengers().stream().filter(q->!(q instanceof com.daldon.skiing.multimedia.ShelterPassenger)).count()>=count)return false;if(e instanceof Mob){for(int i=1;i<count;i++)if(available(i))return true;return false;}return e instanceof Player;}
 public void added(Entity e){
  if(car.level().isClientSide)return;
  CompoundTag tag=car.getEntityData().get(seatData).copy();
  int choice=reserved!=null&&reserved.equals(e.getUUID())?requested:seat(e);
  if(choice<0||choice>=count||(e instanceof Mob&&choice==0)||occupiedByOther(e,choice)){
   choice=-1;for(int i=e instanceof Mob?1:0;i<count;i++)if(!occupiedByOther(e,i)){choice=i;break;}
  }
  if(choice<0)return;
  for(int i=0;i<count;i++){String key="Seat"+i;if(tag.hasUUID(key)&&tag.getUUID(key).equals(e.getUUID()))tag.remove(key);}
  tag.putUUID("Seat"+choice,e.getUUID());car.getEntityData().set(seatData,tag);
 }
 private boolean occupiedByOther(Entity e,int index){for(Entity q:car.getPassengers())if(q!=e&&seat(q)==index)return true;return false;}
 public boolean reserve(Entity rider,int index,BooleanSupplier mount){
  if(!available(index)||rider instanceof Mob&&index==0)return false;
  reserved=rider.getUUID();requested=index;
  try{return mount.getAsBoolean();}finally{reserved=null;requested=-1;}
 }
 public boolean board(Player p,int index){
  if(!available(index)||p.isPassenger()||Math.abs(VehicleWorkshop.speed(car))>.05f)return false;
  return reserve(p,index,()->p.startRiding(car));
 }
 public boolean openDoor(int bit){return car instanceof PickupEntity p?p.open(bit):((VintageEntity)car).open(bit);}
 public boolean anyDoor(){return openDoor(PickupEntity.LEFT)||openDoor(PickupEntity.RIGHT);}
 public boolean access(Player p){
  return !car.isRemoved()&&p.level()==car.level()&&!p.isSpectator()&&(p.getVehicle()==car||
    !p.isPassenger()&&p.mayBuild()&&anyDoor()&&Math.abs(VehicleWorkshop.speed(car))<.05f&&p.distanceToSqr(car)<36);
 }
 public ItemStack disc(){return car.getEntityData().get(discData);}
 public int serial(){return car.getEntityData().get(serialData);}
 public boolean gloveOpen(){return car.getEntityData().get(gloveOpenData);}
 public void clientTick(){previousLid=visualLid;visualLid=net.minecraft.util.Mth.approach(visualLid,gloveOpen()?1f:0f,.20f);}
 public float gloveAngle(float part){return net.minecraft.util.Mth.lerp(part,previousLid,visualLid);}
 private static boolean room(Player p,ItemStack stack){
  for(int i=0;i<36;i++){ItemStack at=p.getInventory().getItem(i);if(at.isEmpty()||ItemStack.isSameItemSameTags(at,stack)&&at.getCount()<Math.min(at.getMaxStackSize(),p.getInventory().getMaxStackSize()))return true;}
  return false;
 }
 private void setDisc(ItemStack stack){
  car.getEntityData().set(discData,stack.copy());car.getEntityData().set(serialData,serial()+1);
 }
 public int discCount(){return (car.level().isClientSide?com.daldon.skiing.multimedia.MultimediaState.of(car).data().getInt("RadioCount"):discs.size());}
 public int discIndex(){return car.level().isClientSide?com.daldon.skiing.multimedia.MultimediaState.of(car).data().getInt("RadioIndex"):selectedDisc;}
 public int discCapacity(){return com.daldon.skiing.multimedia.MultimediaState.of(car).installed(com.daldon.skiing.multimedia.MultimediaState.Feature.DISPLAY)?8:1;}
 public boolean wantsPlayback(){return com.daldon.skiing.multimedia.MultimediaState.of(car).radioPlaying();}
 public boolean radioPowered(){return VehicleWorkshop.engine(car)&&wantsPlayback()&&!disc().isEmpty();}
 public boolean playback(boolean play){if(car.level().isClientSide||play&&discs.isEmpty())return false;com.daldon.skiing.multimedia.MultimediaState.of(car).setRadioPlaying(play);if(play)car.getEntityData().set(serialData,serial()+1);return true;}
 private void syncDiscs(){if(car.level().isClientSide)return;com.daldon.skiing.multimedia.MultimediaState.of(car).setRadioCount(discs.size(),selectedDisc);setDisc(discs.isEmpty()?ItemStack.EMPTY:discs.get(selectedDisc));}
 public boolean changeDisc(int step){if(car.level().isClientSide||discs.isEmpty())return false;selectedDisc=Math.floorMod(selectedDisc+step,discs.size());syncDiscs();return true;}
 public void clickRadio(Player p){
  if(!access(p))return;
  ItemStack held=p.getMainHandItem();
  if(VehicleRadio.isDisc(held)&&!p.isShiftKeyDown()){
   if(discs.size()>=discCapacity()){p.displayClientMessage(Component.literal(discCapacity()==1?"Only one CD without a multimedia screen. Eject it first.":"CD changer full (8 discs). Eject one first."),true);return;}
   ItemStack single=held.copy();single.setCount(1);held.shrink(1);discs.add(single);if(discs.size()==1){selectedDisc=0;syncDiscs();playback(true);}else com.daldon.skiing.multimedia.MultimediaState.of(car).setRadioCount(discs.size(),selectedDisc);
   car.level().playSound(null,car.blockPosition(),SoundEvents.LEVER_CLICK,SoundSource.BLOCKS,.55f,1.1f);return;
  }
  if(!disc().isEmpty()){ejectDisc(p);return;}
  if(!VehicleRadio.isDisc(held)){p.displayClientMessage(Component.literal("Hold a music disc and right-click the CD player."),true);return;}
  ItemStack single=held.copy();single.setCount(1);held.shrink(1);discs.add(single);selectedDisc=0;syncDiscs();playback(true);
  car.level().playSound(null,car.blockPosition(),SoundEvents.LEVER_CLICK,SoundSource.BLOCKS,.55f,1.1f);
  p.displayClientMessage(single.getHoverName(),true);
 }
 public boolean ejectDisc(Player p){
  if(car.level().isClientSide||!access(p)||discs.isEmpty())return false;
  ItemStack returned=discs.get(selectedDisc).copy();
  if(p.getMainHandItem().isEmpty())p.setItemInHand(InteractionHand.MAIN_HAND,returned);
  else if(!room(p,returned)||!p.addItem(returned)){p.displayClientMessage(Component.literal("Make room in your inventory to eject the disc."),true);return false;}
  discs.remove(selectedDisc);selectedDisc=Math.min(selectedDisc,Math.max(0,discs.size()-1));syncDiscs();if(discs.isEmpty())playback(false);
  car.level().playSound(null,car.blockPosition(),SoundEvents.LEVER_CLICK,SoundSource.BLOCKS,.55f,.9f);return true;
 }
 public void openGlove(ServerPlayer p){
  if(!access(p))return;
  NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,user)->new GloveMenu(id,inv,this),Component.literal("Glove compartment")),buf->buf.writeVarInt(car.getId()));
 }
 public void startGlove(){if(!car.level().isClientSide){openers++;car.getEntityData().set(gloveOpenData,true);}}
 public void stopGlove(){if(!car.level().isClientSide){openers=Math.max(0,openers-1);car.getEntityData().set(gloveOpenData,openers>0);}}
 public boolean empty(){return glove.isEmpty()&&disc().isEmpty();}
 public void drop(){
  Containers.dropContents(car.level(),car,glove);
  for(ItemStack stack:discs)car.spawnAtLocation(stack.copy());discs.clear();selectedDisc=0;syncDiscs();
 }
 public void save(CompoundTag t){t.put("VehicleSeats",car.getEntityData().get(seatData).copy());t.put("GloveItems",CargoMenu.save(glove));var list=new net.minecraft.nbt.ListTag();for(ItemStack stack:discs)list.add(stack.save(new CompoundTag()));t.put("RadioDiscs",list);t.putInt("RadioSelected",selectedDisc);}
 public void load(CompoundTag t){if(t.contains("VehicleSeats",10))car.getEntityData().set(seatData,t.getCompound("VehicleSeats").copy());CargoMenu.load(glove,t.getList("GloveItems",10));discs.clear();var list=t.getList("RadioDiscs",10);for(int i=0;i<Math.min(8,list.size());i++){ItemStack stack=ItemStack.of(list.getCompound(i));if(!stack.isEmpty())discs.add(stack);}if(discs.isEmpty()&&!t.contains("RadioDiscs")&&t.contains("RadioDisc",10)){ItemStack old=ItemStack.of(t.getCompound("RadioDisc"));if(!old.isEmpty())discs.add(old);}selectedDisc=Math.max(0,Math.min(discs.size()-1,t.getInt("RadioSelected")));syncDiscs();}
 /** Same-side door exit; find an actual nearby floor and never cross the cabin. */
 public Vec3 exit(LivingEntity passenger){
  int i=seat(passenger);double side=(Math.max(0,i)&1)==0?1:-1;
  for(double x:new double[]{1.65,1.92,2.18})for(double z:new double[]{.08,-.24,.40}){
   Vec3 local=new Vec3(side*x,0,z);Vec3 base=car.position().add(local.yRot((float)-Math.toRadians(car.getYRot())));
   var hit=car.level().clip(new ClipContext(base.add(0,1.65,0),base.add(0,-2.0,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,passenger));
   double y=hit.getType()==HitResult.Type.MISS?base.y+.10:hit.getLocation().y+.01;
   Vec3 p=new Vec3(base.x,y,base.z);
   if(car.level().noCollision(passenger,passenger.getBoundingBox().move(p.subtract(passenger.position()))))return p;
  }
  return null;
 }
 public boolean mayExit(Player p){
  int i=seat(p);return i>=0&&openDoor(doorForSeat(i))&&Math.abs(VehicleWorkshop.speed(car))<.05f&&exit(p)!=null;
 }
}
