package com.daldon.skiing;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class GearRackMenu extends AbstractContainerMenu{
 public final GearRackEntity rack;
 public GearRackMenu(int id,Inventory inv,FriendlyByteBuf buf){this(id,inv,(GearRackEntity)inv.player.level().getBlockEntity(buf.readBlockPos()));}
 public GearRackMenu(int id,Inventory inv,GearRackEntity r){super(Skiing.RACK_MENU.get(),id);rack=r;int n=r.getContainerSize();
  for(int i=0;i<n;i++)addSlot(new Slot(r,i,80-(n-1)*9+i*18,25){@Override public boolean mayPlace(ItemStack s){return rack.accepts(s);}});
  for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,9+row*9+col,8+col*18,62+row*18));
  for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,120));
 }
 @Override public boolean stillValid(Player p){return rack.stillValid(p);}
 @Override public ItemStack quickMoveStack(Player p,int i){Slot slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;ItemStack s=slot.getItem(),copy=s.copy();int n=rack.getContainerSize();if(i<n){if(!moveItemStackTo(s,n,slots.size(),true))return ItemStack.EMPTY;}else if(!moveItemStackTo(s,0,n,false))return ItemStack.EMPTY;if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();return copy;}
}
