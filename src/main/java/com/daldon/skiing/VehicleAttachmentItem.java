package com.daldon.skiing;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

/** Separate attachment inventory items, with explicit vehicle compatibility. */
public final class VehicleAttachmentItem extends Item {
 public enum Target { SNOWMOBILE,CARS,ROVER,PICKUP }
 private final Target target;
 public VehicleAttachmentItem(Target target){super(new Properties().stacksTo(1));this.target=target;}
 public boolean fits(Entity vehicle){return switch(target){
  case SNOWMOBILE->vehicle instanceof SnowmobileEntity;
  case CARS->vehicle instanceof PickupEntity||vehicle instanceof VintageEntity;
  case ROVER->vehicle instanceof VintageEntity;
  case PICKUP->vehicle instanceof PickupEntity;
 };}
 public static boolean wrongVehicle(ItemStack stack,Entity vehicle){
  return stack.getItem() instanceof VehicleAttachmentItem attachment&&!attachment.fits(vehicle);
 }
 @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tips,TooltipFlag flag){
  tips.add(Component.translatable(switch(target){
   case SNOWMOBILE->"attachment.daldonsskiing.snowmobile";
   case CARS->"attachment.daldonsskiing.cars";
   case ROVER->"attachment.daldonsskiing.rover";
   case PICKUP->"attachment.daldonsskiing.pickup";
  }));
  String n=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(this).getPath();
  tips.add(Component.literal(switch(n){case "pickup_roof_lights"->"Additional forward lights";case "pickup_plow","snow_plow"->"Clear snow in front of the vehicle";case "pickup_beacon","amber_beacon"->"Amber warning beacon";case "vintage_floodlight"->"Rear work light";case "pickup_roof_rack","vintage_roof_rack"->"Roof cargo storage";default->"Vehicle equipment";}));
 }
}
