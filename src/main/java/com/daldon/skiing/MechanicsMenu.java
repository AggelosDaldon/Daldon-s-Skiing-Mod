package com.daldon.skiing;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class MechanicsMenu extends AbstractContainerMenu {
 public final Entity vehicle;
 private final VehicleUpgrades upgrades;
 public MechanicsMenu(int id,Inventory inv,FriendlyByteBuf data){this(id,inv,inv.player.level().getEntity(data.readVarInt()),new VehicleUpgrades(()->{}));}
 public MechanicsMenu(int id,Inventory inv,Entity e){this(id,inv,e,VehicleWorkshop.upgrades(e));}
 private MechanicsMenu(int id,Inventory inv,Entity e,VehicleUpgrades storage){
  super(Skiing.MECHANICS_MENU.get(),id);vehicle=e;upgrades=storage==null?new VehicleUpgrades(()->{}):storage;
  for(int i=0;i<VehicleUpgrades.SIZE;i++){
   final int slot=i;
   addSlot(new Slot(upgrades,i,58+i*24,42){
    @Override public boolean mayPlace(ItemStack s){return upgrades.accepts(slot,s);}
    @Override public int getMaxStackSize(){return 1;}
    @Override public boolean mayPickup(Player p){return stillValid(p);}
   });
  }
  for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,col+row*9+9,8+col*18,91+row*18));
  for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,149));
 }
 @Override public boolean stillValid(Player p){return VehicleWorkshop.valid(p,vehicle,VehicleWorkshopItem.Kind.MECHANICS);}
 @Override public ItemStack quickMoveStack(Player p,int index){
  if(!stillValid(p)||index<0||index>=slots.size())return ItemStack.EMPTY;
  Slot s=slots.get(index);if(!s.hasItem())return ItemStack.EMPTY;ItemStack current=s.getItem(),copy=current.copy();
  if(index<VehicleUpgrades.SIZE){if(!moveItemStackTo(current,VehicleUpgrades.SIZE,slots.size(),true))return ItemStack.EMPTY;}
  else if(!moveItemStackTo(current,0,VehicleUpgrades.SIZE,false))return ItemStack.EMPTY;
  if(current.isEmpty())s.set(ItemStack.EMPTY);else s.setChanged();
  if(current.getCount()==copy.getCount())return ItemStack.EMPTY;
  s.onTake(p,current);return copy;
 }
}
