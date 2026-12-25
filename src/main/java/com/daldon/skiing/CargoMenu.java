package com.daldon.skiing;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;
public final class CargoMenu extends AbstractContainerMenu {
 private final int size,limit;
 private final BooleanSupplier valid;
 private final DataSlot page=DataSlot.standalone();
 private String query="";
 public CargoMenu(int id,Inventory inv,FriendlyByteBuf buf){this(id,inv,buf.readVarInt(),buf.readVarInt());}
 private CargoMenu(int id,Inventory inv,int size,int limit){this(id,inv,new SimpleContainer(size),size,limit,()->true);}
 public CargoMenu(int id,Inventory inv,Container cargo,int size,int limit,BooleanSupplier valid){
  super(Skiing.CARGO_MENU.get(),id);this.size=size;this.limit=limit;this.valid=valid;addDataSlot(page);
  for(int i=0;i<size;i++){int index=i,n=i%54;
   addSlot(new Slot(cargo,i,8+n%9*18,53+n/9*18){
    @Override public boolean isActive(){return index/54==page()&&(index<limit||hasItem())&&(query.isBlank()||VintageMenu.matches(getItem(),query));}
    @Override public boolean mayPlace(ItemStack s){return index<limit&&cargo.canPlaceItem(index,s);}
   });
  }
  for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inv,9+r*9+c,8+c*18,177+r*18));
  for(int c=0;c<9;c++)addSlot(new Slot(inv,c,8+c*18,235));
 }
 public static void open(ServerPlayer p,Container cargo,int limit,BooleanSupplier valid,String name){
  int size=limit;for(int i=limit;i<cargo.getContainerSize();i++)if(!cargo.getItem(i).isEmpty())size=i+1;
  int shown=size;NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,u)->new CargoMenu(id,inv,cargo,shown,limit,valid),Component.literal(name)),b->{b.writeVarInt(shown);b.writeVarInt(limit);});
 }
 public int pages(){return (size+53)/54;}
 public int page(){return page.get();}
 public void search(String s){query=s.toLowerCase(Locale.ROOT).strip();}
 public boolean searching(){return !query.isBlank();}
 public int countMatches(int p){int n=0;for(int i=p*54;i<Math.min(size,(p+1)*54);i++)if(VintageMenu.matches(getSlot(i).getItem(),query))n++;return n;}
 public static ListTag save(Container c){ListTag list=new ListTag();for(int i=0;i<c.getContainerSize();i++)if(!c.getItem(i).isEmpty()){CompoundTag q=c.getItem(i).save(new CompoundTag());q.putInt("Slot",i);list.add(q);}return list;}
 public static void load(Container c,ListTag list){for(int i=0;i<list.size();i++){CompoundTag q=list.getCompound(i);int slot=q.getInt("Slot");if(slot>=0&&slot<c.getContainerSize())c.setItem(slot,ItemStack.of(q));}}
 @Override public boolean clickMenuButton(Player p,int id){if(!stillValid(p)||id<0||id>=pages())return false;page.set(id);broadcastChanges();return true;}
 @Override public boolean stillValid(Player p){return valid.getAsBoolean();}
 @Override public ItemStack quickMoveStack(Player p,int i){if(i<0||i>=slots.size())return ItemStack.EMPTY;Slot s=slots.get(i);if(!s.hasItem())return ItemStack.EMPTY;ItemStack item=s.getItem(),copy=item.copy();if(i>=size&&limit==1&&!getSlot(0).mayPlace(item))return ItemStack.EMPTY;if(!moveItemStackTo(item,i<size?size:0,i<size?slots.size():limit,i<size))return ItemStack.EMPTY;if(item.isEmpty())s.set(ItemStack.EMPTY);else s.setChanged();s.onTake(p,item);return copy;}
}
