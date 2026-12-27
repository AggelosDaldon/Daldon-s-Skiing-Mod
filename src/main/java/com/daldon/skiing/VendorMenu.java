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
 public final VendorBlock.Kind kind;
 public final List<Offer> offers;
 public VendorMenu(int id,Inventory inv,FriendlyByteBuf b){this(id,inv,b.readBlockPos(),b.readEnum(VendorBlock.Kind.class));}
 public VendorMenu(int id,Inventory inv,BlockPos pos,VendorBlock.Kind kind){
  super(Skiing.VENDOR_MENU.get(),id);this.pos=pos;this.kind=kind;
  offers=Skiing.ITEMS.getEntries().stream().filter(r->belongs(kind,r.getId().getPath())).sorted(Comparator.<net.minecraftforge.registries.RegistryObject<Item>>comparingInt(r->category(r.getId().getPath())).thenComparing(r->r.getId().getPath())).map(r->offer(r.get(),r.getId().getPath())).toList();
 }
 static boolean belongs(VendorBlock.Kind kind,String n){
  if(n.equals("field_manual"))return true;
  if(!com.daldon.skiing.multimedia.MultimediaState.SHELTERS_ENABLED&&(n.startsWith("expedition_attachment_roof_tent")||n.startsWith("expedition_attachment_camper")))return false;
  if(Set.of("pickup_bed_bar","vintage_roof_rack","vintage_roof_lights").contains(n))return false;
  return switch(kind){
   case SKI->n.endsWith("skis")||n.endsWith("snowboard")||Set.of("ski_pole","pole_rack","ski_rack","snowboard_rack").contains(n);
   case VEHICLE->n.endsWith("frostline_6x6")||n.endsWith("nordic_vintage_4x4")||n.startsWith("vintage_")||n.endsWith("expedition_pickup")||n.endsWith("snowmobile")||n.startsWith("pickup_")||n.startsWith("expedition_attachment_")||Set.of("cargo_trailer","snowmobile_transport_trailer","snow_plow","amber_beacon","attachment_tool","livery_tool","vehicle_respray_kit").contains(n);
   case CABLE->n.startsWith("cable_")&&!n.equals("cable_vendor");
  };
 }
 public static int filterCategory(Item item){
  String n=String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item).getPath());
  if(n.equals("field_manual")||n.endsWith("_tool")||n.endsWith("_kit")||n.equals("cable_linker"))return 3;
  if(n.endsWith("frostline_6x6")||n.endsWith("nordic_vintage_4x4")||n.endsWith("expedition_pickup")||n.endsWith("snowmobile")||n.endsWith("snowboard")||n.endsWith("skis")||n.equals("cable_station")||n.equals("cable_support"))return 1;
  return 2;
 }
 static int category(String n){
  if(Set.of("frostline_6x6","nordic_vintage_4x4","expedition_pickup","snowboard","cable_station").contains(n))return 0;
  if(Set.of("snowmobile","skis","cable_support").contains(n))return 1;
  if(n.startsWith("vintage_")||n.startsWith("pickup_")||n.startsWith("expedition_attachment_")||Set.of("cargo_trailer","snowmobile_transport_trailer","snow_plow","amber_beacon","attachment_tool","livery_tool","vehicle_respray_kit","ski_pole","pole_rack","ski_rack","snowboard_rack","cable_controller","cable_display","cable_linker").contains(n))return 2;
  return 3;
 }
 static Offer offer(Item i,String n){
  boolean diamond=n.startsWith("expedition_attachment_")||Set.of("vehicle_respray_kit").contains(n)||n.endsWith("frostline_6x6")||n.endsWith("nordic_vintage_4x4")||n.startsWith("vintage_")||n.endsWith("expedition_pickup")||n.startsWith("pickup_")||n.equals("amber_beacon")||n.endsWith("snowmobile")||n.equals("cargo_trailer")||n.equals("snowmobile_transport_trailer")||n.equals("snow_plow")||n.equals("cable_controller")||n.endsWith("snowboard")||n.endsWith("skis");
  int price=n.startsWith("expedition_attachment_roof_tent")?12:n.startsWith("expedition_attachment_camper")?25:n.startsWith("expedition_attachment_")?switch(n){case "expedition_attachment_display"->6;case "expedition_attachment_antenna","expedition_attachment_rear_camera"->3;case "expedition_attachment_roof_tent"->12;case "expedition_attachment_camper"->25;default->5;}:n.equals("vehicle_respray_kit")?5:n.endsWith("frostline_6x6")?40:n.endsWith("nordic_vintage_4x4")?25:n.equals("vintage_roof_rack")?4:n.equals("vintage_roof_lights")?5:n.equals("vintage_floodlight")?4:n.equals("vintage_trailer")?12:(n.equals("field_manual")||n.equals("livery_tool"))?0:n.equals("pickup_roof_rack")?4:n.endsWith("expedition_pickup")?25:n.equals("pickup_beacon")?4:n.equals("pickup_roof_lights")?5:n.equals("pickup_plow")?9:n.equals("amber_beacon")?3:n.equals("attachment_tool")?4:n.endsWith("snowmobile")?10:n.equals("snowmobile_transport_trailer")?15:n.equals("cargo_trailer")?8:n.equals("snow_plow")?7:n.equals("cable_controller")?8:n.equals("cable_station")?10:n.equals("cable_support")?8:n.equals("cable_display")?9:n.equals("cable_linker")?6:5;
  return new Offer(i,diamond?Items.DIAMOND:Items.IRON_INGOT,price);
 }
 @Override public boolean stillValid(Player p){
  var state=p.level().getBlockState(pos);
  return state.getBlock() instanceof VendorBlock vendor&&vendor.kind==kind&&state.getValue(VendorBlock.HALF)==net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER&&p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<64;
 }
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
