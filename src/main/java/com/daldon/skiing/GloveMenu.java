package com.daldon.skiing;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class GloveMenu extends AbstractContainerMenu {
 private final VehicleCabin cabin;
 public GloveMenu(int id,Inventory inv,FriendlyByteBuf b){this(id,inv,VehicleCabin.of(inv.player.level().getEntity(b.readVarInt())),false);}
 public GloveMenu(int id,Inventory inv,VehicleCabin c){this(id,inv,c,true);}
 private GloveMenu(int id,Inventory inv,VehicleCabin c,boolean server){
  super(Skiing.GLOVE_MENU.get(),id);cabin=server?c:null;Container storage=server&&c!=null?c.glove:new SimpleContainer(9);
  if(cabin!=null)cabin.startGlove();
  for(int y=0;y<3;y++)for(int x=0;x<3;x++)addSlot(new Slot(storage,y*3+x,62+x*18,22+y*18));
  for(int y=0;y<3;y++)for(int x=0;x<9;x++)addSlot(new Slot(inv,9+y*9+x,8+x*18,97+y*18));
  for(int x=0;x<9;x++)addSlot(new Slot(inv,x,8+x*18,155));
 }
 @Override public boolean stillValid(Player p){return cabin==null||cabin.access(p);}
 @Override public void removed(Player p){super.removed(p);if(cabin!=null)cabin.stopGlove();}
 @Override public ItemStack quickMoveStack(Player p,int i){if(i<0||i>=slots.size())return ItemStack.EMPTY;Slot s=slots.get(i);if(!s.hasItem())return ItemStack.EMPTY;ItemStack item=s.getItem(),copy=item.copy();if(!moveItemStackTo(item,i<9?9:0,i<9?slots.size():9,i<9))return ItemStack.EMPTY;if(item.isEmpty())s.set(ItemStack.EMPTY);else s.setChanged();s.onTake(p,item);return copy;}
}
