package com.daldon.skiing;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.*;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
public final class SnowTrailer extends Entity {
 private static final EntityDataAccessor<Integer> PARENT_ID=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> LOAD=SynchedEntityData.defineId(SnowTrailer.class,EntityDataSerializers.INT);
 UUID parent;final SimpleContainer[] cargo={new SimpleContainer(54){@Override public boolean stillValid(Player p){return !SnowTrailer.this.isRemoved()&&p.distanceToSqr(SnowTrailer.this)<64;}},new SimpleContainer(54){@Override public boolean stillValid(Player p){return !SnowTrailer.this.isRemoved()&&p.distanceToSqr(SnowTrailer.this)<64;}}};double x,y,z;float yaw;int lerp;
 public SnowTrailer(EntityType<? extends SnowTrailer> t,Level l){super(t,l);setNoGravity(true);for(SimpleContainer c:cargo)c.addListener(v->updateLoad());}
 @Override protected void defineSynchedData(){entityData.define(PARENT_ID,-1);entityData.define(LOAD,0);}
 public int parentId(){return entityData.get(PARENT_ID);}
 public int cargoStage(){return entityData.get(LOAD);}
 private void updateLoad(){
  if(level().isClientSide)return;
  int filled=0;for(SimpleContainer c:cargo)for(int i=0;i<c.getContainerSize();i++)if(!c.getItem(i).isEmpty())filled++;
  entityData.set(LOAD,filled==0?0:filled<=36?1:filled<=72?2:3);
 }
 public static final double HITCH=113.0/64.0,DRAWBAR=105.0/64.0;
 public void follow(SnowmobileEntity sled){
  entityData.set(PARENT_ID,sled.getId());
  Vec3 h=sled.position().subtract(Vec3.directionFromRotation(0,sled.getYRot()).scale(HITCH));
  Vec3 toward=h.subtract(position());float target=toward.horizontalDistance()<.05?sled.getYRot():(float)Math.toDegrees(Math.atan2(-toward.x,toward.z));
  float articulation=net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(target-sled.getYRot()),-35,35);
  setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(),sled.getYRot()+articulation,18));
  Vec3 q=h.subtract(Vec3.directionFromRotation(0,getYRot()).scale(DRAWBAR));
  // Articulated hitch is a constraint, not a second independently collision-driven vehicle.
  setPos(q.x,sled.getY(),q.z);
 }
 @Override public void tick(){super.tick();
  if(level().isClientSide){if(lerp>0){setPos(getX()+(x-getX())/lerp,getY()+(y-getY())/lerp,getZ()+(z-getZ())/lerp);setYRot(net.minecraft.util.Mth.rotLerp(1f/lerp,getYRot(),yaw));lerp--;}return;}
  if(parent==null)entityData.set(PARENT_ID,-1);
  else if(((ServerLevel)level()).getEntity(parent) instanceof SnowmobileEntity sled){if(sled.ownsTrailer(this))entityData.set(PARENT_ID,sled.getId());else{parent=null;entityData.set(PARENT_ID,-1);}}
 }
 @Override public void lerpTo(double a,double b,double c,float d,float p,int n,boolean tele){x=a;y=b;z=c;yaw=d;lerp=2;}
 @Override public boolean isPickable(){return true;}
 @Override public boolean isPushable(){return false;}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
 if(!level().isClientSide&&p instanceof ServerPlayer sp){
 if(p.getItemInHand(hand).is(Skiing.ATTACHMENT_TOOL.get())){
 if(!cargo[0].isEmpty()||!cargo[1].isEmpty()){p.displayClientMessage(Component.literal("Empty both cargo compartments first."),true);return InteractionResult.CONSUME;}
 if(parent!=null){if(((ServerLevel)level()).getEntity(parent) instanceof SnowmobileEntity sled)sled.detachTrailer();else {p.displayClientMessage(Component.literal("Move closer to the attached snowmobile first."),true);return InteractionResult.CONSUME;}}
 ItemStack item=new ItemStack(Skiing.TRAILER_ITEM.get());if(!p.addItem(item))p.drop(item,false);discard();
 }else {NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->new CargoMenu(id,inv,this),Component.literal("Cargo trailer")),buf->{});}
 }return InteractionResult.sidedSuccess(level().isClientSide);}
 @Override protected void readAdditionalSaveData(CompoundTag t){if(t.hasUUID("Parent"))parent=t.getUUID("Parent");for(int p=0;p<2;p++){ListTag list=t.getList("Cargo"+p,10);for(int j=0;j<list.size();j++){CompoundTag n=list.getCompound(j);int slot=n.getInt("Slot");if(slot>=0&&slot<54)cargo[p].setItem(slot,ItemStack.of(n));}}}
 @Override protected void addAdditionalSaveData(CompoundTag t){if(parent!=null)t.putUUID("Parent",parent);for(int p=0;p<2;p++){ListTag list=new ListTag();for(int i=0;i<54;i++){ItemStack s=cargo[p].getItem(i);if(!s.isEmpty()){CompoundTag n=s.save(new CompoundTag());n.putInt("Slot",i);list.add(n);}}t.put("Cargo"+p,list);}}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
