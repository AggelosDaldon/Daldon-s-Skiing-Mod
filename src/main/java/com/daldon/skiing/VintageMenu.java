package com.daldon.skiing;
import java.util.Locale;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
public final class VintageMenu extends AbstractContainerMenu {
 public static final int PAGE_SIZE=54; private final int SIZE,PAGES,part;
 private final VintageEntity truck;
 private final Container cargo;
 private final DataSlot page=DataSlot.standalone();
 private String query="";
 public VintageMenu(int id,Inventory inv,FriendlyByteBuf buf){this(id,inv,null,buf.readVarInt());}
 public VintageMenu(int id,Inventory inv,VintageEntity pickup,int part){
  super(Skiing.VINTAGE_MENU.get(),id);truck=pickup;this.part=part;SIZE=part==VintageEquipment.TRAILER.part?270:54;PAGES=SIZE/PAGE_SIZE;cargo=pickup==null?new SimpleContainer(SIZE):pickup.cargo(part);
  addDataSlot(page);
  for(int i=0;i<SIZE;i++){final int index=i;int n=i%PAGE_SIZE;
   addSlot(new Slot(cargo,i,8+(n%9)*18,53+(n/9)*18){
    @Override public boolean isActive(){return index/PAGE_SIZE==page()&&(query.isBlank()||matches(getItem(),query));}
   });
  }
  for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(inv,9+row*9+col,8+col*18,177+row*18));
  for(int col=0;col<9;col++)addSlot(new Slot(inv,col,8+col*18,235));
 }
 public int pages(){return PAGES;}
 public int page(){return page.get();}
 public void search(String value){query=value.toLowerCase(Locale.ROOT).strip();}
 public static boolean matches(ItemStack s,String q){
  if(s.isEmpty())return false;
  String id=String.valueOf(ForgeRegistries.ITEMS.getKey(s.getItem())).toLowerCase(Locale.ROOT);
  String name=s.getHoverName().getString().toLowerCase(Locale.ROOT);
  return name.contains(q)||id.contains(q);
 }
 public int countMatches(int p){int count=0;for(int i=p*PAGE_SIZE;i<(p+1)*PAGE_SIZE;i++)if(matches(getSlot(i).getItem(),query))count++;return count;}
 public boolean searching(){return !query.isBlank();}
 @Override public boolean clickMenuButton(Player p,int id){if(truck==null||!stillValid(p)||id<0||id>=PAGES)return false;page.set(id);broadcastChanges();return true;}
 @Override public boolean stillValid(Player p){return truck==null||truck.cargoAccessible(p,part);}
 @Override public ItemStack quickMoveStack(Player p,int i){
  if(i<0||i>=slots.size())return ItemStack.EMPTY;Slot slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;
  ItemStack s=slot.getItem(),copy=s.copy();
  if(!moveItemStackTo(s,i<SIZE?SIZE:0,i<SIZE?slots.size():SIZE,i<SIZE))return ItemStack.EMPTY;
  if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
  slot.onTake(p,s);return copy;
 }
}
