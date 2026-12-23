package com.daldon.skiing;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
public final class VendorMenu extends AbstractContainerMenu {
 public record Offer(Item item,Item currency,int price){}
 private final BlockPos pos;
 public final List<Offer> offers;
 public VendorMenu(int id,Inventory inv,FriendlyByteBuf b){this(id,inv,b.readBlockPos());}
 public VendorMenu(int id,Inventory inv,BlockPos pos){super(Skiing.VENDOR_MENU.get(),id);this.pos=pos;
  offers=Skiing.ITEMS.getEntries().stream().sorted(Comparator.<net.minecraftforge.registries.RegistryObject<Item>>comparingInt(r->category(r.getId().getPath())).thenComparing(r->r.getId().getPath())).map(r->offer(r.get(),r.getId().getPath())).toList();}
 static int category(String name){
  // Base vehicles and their accessories first, then winter equipment, lift hardware and dyes.
  if(name.equals("expedition_pickup"))return 0;
  if(name.equals("snowmobile"))return 1;
  if(Set.of("cargo_trailer","snow_plow","amber_beacon","attachment_tool").contains(name))return 2;
  if(Set.of("snowboard","skis","ski_pole","snowball_launcher").contains(name))return 3;
  if(name.startsWith("cable_"))return 4;
  if(name.endsWith("_expedition_pickup"))return 5;
  if(name.endsWith("_snowmobile"))return 6;
  if(name.endsWith("_skis")||name.endsWith("_snowboard"))return 7;
  return 8;
 }
 static Offer offer(Item i,String n){
  boolean diamond=n.endsWith("expedition_pickup")||n.equals("amber_beacon")||n.endsWith("snowmobile")||n.equals("cargo_trailer")||n.equals("snow_plow")||n.equals("cable_controller")||n.equals("snowball_launcher")||n.endsWith("snowboard")||n.endsWith("skis");
  int price=n.endsWith("expedition_pickup")?18:n.equals("amber_beacon")?3:n.equals("attachment_tool")?4:n.endsWith("snowmobile")?10:n.equals("cargo_trailer")?8:n.equals("snow_plow")?7:n.equals("cable_controller")?8:n.equals("snowball_launcher")?7:n.equals("cable_station")?10:n.equals("cable_support")?8:n.equals("cable_display")?9:n.equals("cable_linker")?6:5;
  return new Offer(i,diamond?Items.DIAMOND:Items.IRON_INGOT,price);
 }
 @Override public boolean stillValid(Player p){return p.level().getBlockState(pos).is(Skiing.VENDOR.get())&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<64;}
 @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int id){
  if(!stillValid(p)||id<0||id>=offers.size())return false;
  Offer o=offers.get(id);Inventory inv=p.getInventory();int count=0;for(int j=0;j<36;j++){ItemStack s=inv.getItem(j);if(s.is(o.currency))count+=s.getCount();}
  if(count<o.price){p.displayClientMessage(Component.literal("Not enough "+o.currency.getDescription().getString()),true);return false;}
  ItemStack result=new ItemStack(o.item);if(!p.addItem(result)){p.displayClientMessage(Component.literal("Inventory is full"),true);return false;}
  int left=o.price;for(int j=0;j<36&&left>0;j++){ItemStack s=inv.getItem(j);if(s.is(o.currency)){int take=Math.min(left,s.getCount());s.shrink(take);left-=take;}}
  inv.setChanged();p.displayClientMessage(Component.literal("Purchased "+o.item.getDescription().getString()),true);return true;
 }
}
