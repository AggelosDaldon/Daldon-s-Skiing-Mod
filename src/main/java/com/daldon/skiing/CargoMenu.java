package com.daldon.skiing;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class CargoMenu extends AbstractContainerMenu {
 private final SnowTrailer trailer;
 private final Container view;
 private final DataSlot page=DataSlot.standalone();
 public CargoMenu(int id,Inventory inv,FriendlyByteBuf buf){this(id,inv,(SnowTrailer)null);}
 public CargoMenu(int id,Inventory inv,SnowTrailer truck){
  super(Skiing.CARGO_MENU.get(),id);trailer=truck;addDataSlot(page);
  view=truck==null?new SimpleContainer(54):new Container(){
   private Container actual(){return truck.cargo[page.get()];}
   public int getContainerSize(){return 54;}
   public boolean isEmpty(){return actual().isEmpty();}
   public ItemStack getItem(int i){return actual().getItem(i);}
   public ItemStack removeItem(int i,int n){return actual().removeItem(i,n);}
   public ItemStack removeItemNoUpdate(int i){return actual().removeItemNoUpdate(i);}
   public void setItem(int i,ItemStack s){actual().setItem(i,s);}
   public void setChanged(){actual().setChanged();}
   public boolean stillValid(Player p){return actual().stillValid(p);}
   public void clearContent(){actual().clearContent();}
  };
  for(int row=0;row<6;row++)for(int col=0;col<9;col++)addSlot(new Slot(view,row*9+col,8+col*18,23+row*18));
  for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,9+row*9+col,8+col*18,151+row*18));
  for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,209));
 }
 public int page(){return page.get();}
 @Override public boolean clickMenuButton(Player p,int id){if(trailer==null||!stillValid(p)||id<0||id>1)return false;page.set(id);broadcastFullState();return true;}
 @Override public boolean stillValid(Player p){return trailer==null||(!trailer.isRemoved()&&p.distanceToSqr(trailer)<64);}
 @Override public ItemStack quickMoveStack(Player p,int i){if(i<0||i>=slots.size())return ItemStack.EMPTY;Slot slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;ItemStack s=slot.getItem(),copy=s.copy();if(!moveItemStackTo(s,i<54?54:0,i<54?slots.size():54,i<54))return ItemStack.EMPTY;if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();return copy;}
}
