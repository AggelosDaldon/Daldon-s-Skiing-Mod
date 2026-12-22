package com.daldon.skiing;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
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
 UUID parent;final SimpleContainer[] cargo={new SimpleContainer(54){@Override public boolean stillValid(Player p){return !SnowTrailer.this.isRemoved()&&p.distanceToSqr(SnowTrailer.this)<64;}},new SimpleContainer(54){@Override public boolean stillValid(Player p){return !SnowTrailer.this.isRemoved()&&p.distanceToSqr(SnowTrailer.this)<64;}}};double x,y,z;float yaw;int lerp;
 public SnowTrailer(EntityType<? extends SnowTrailer> t,Level l){super(t,l);setNoGravity(true);}
 @Override protected void defineSynchedData(){}
 @Override public void tick(){super.tick();if(level().isClientSide){if(lerp>0){setPos(x,y,z);setYRot(yaw);lerp=0;}return;}
 if(parent!=null&&level() instanceof ServerLevel l&&l.getEntity(parent) instanceof SnowmobileEntity sled){
 Vec3 f=Vec3.directionFromRotation(0,sled.getYRot()),h=sled.position().subtract(f.scale(1.85));Vec3 delta=h.subtract(position());double angle=Math.atan2(-delta.x,delta.z);if(delta.horizontalDistance()>.15)setYRot((float)Math.toDegrees(angle));Vec3 facing=Vec3.directionFromRotation(0,getYRot());Vec3 target=h.subtract(facing.scale(1.22));
 double dy=sled.getY()-getY();setMaxUpStep(1.05f);move(MoverType.SELF,new Vec3(target.x-getX(),Math.max(-.35,Math.min(.6,dy)),target.z-getZ()));}
 }
 @Override public void lerpTo(double a,double b,double c,float d,float p,int n,boolean tele){x=a;y=b;z=c;yaw=d;lerp=1;}
 @Override public boolean isPickable(){return true;}
 @Override public boolean isPushable(){return false;}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
 if(!level().isClientSide&&p instanceof ServerPlayer sp){
 if(p.getItemInHand(hand).is(Skiing.ATTACHMENT_TOOL.get())){
 if(!cargo[0].isEmpty()||!cargo[1].isEmpty()){p.displayClientMessage(Component.literal("Empty both cargo compartments first."),true);return InteractionResult.CONSUME;}
 if(parent!=null&&((ServerLevel)level()).getEntity(parent) instanceof SnowmobileEntity sled)sled.detachTrailer();
 ItemStack item=new ItemStack(Skiing.TRAILER_ITEM.get());if(!p.addItem(item))p.drop(item,false);discard();
 }else {int page=p.isShiftKeyDown()?1:0;sp.openMenu(new SimpleMenuProvider((id,inv,user)->ChestMenu.sixRows(id,inv,cargo[page]),Component.literal("Cargo "+(page+1)+" / 2 (Shift: other compartment)")));}
 }return InteractionResult.sidedSuccess(level().isClientSide);}
 @Override protected void readAdditionalSaveData(CompoundTag t){if(t.hasUUID("Parent"))parent=t.getUUID("Parent");for(int p=0;p<2;p++){ListTag list=t.getList("Cargo"+p,10);for(int j=0;j<list.size();j++){CompoundTag n=list.getCompound(j);int slot=n.getInt("Slot");if(slot>=0&&slot<54)cargo[p].setItem(slot,ItemStack.of(n));}}}
 @Override protected void addAdditionalSaveData(CompoundTag t){if(parent!=null)t.putUUID("Parent",parent);for(int p=0;p<2;p++){ListTag list=new ListTag();for(int i=0;i<54;i++){ItemStack s=cargo[p].getItem(i);if(!s.isEmpty()){CompoundTag n=s.save(new CompoundTag());n.putInt("Slot",i);list.add(n);}}t.put("Cargo"+p,list);}}
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
