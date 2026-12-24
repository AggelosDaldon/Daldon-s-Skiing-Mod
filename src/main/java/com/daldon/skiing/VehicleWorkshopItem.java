package com.daldon.skiing;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;

public final class VehicleWorkshopItem extends Item {
 public enum Kind { RESPRAY, MECHANICS, BULBS }
 private final Kind kind;
 public VehicleWorkshopItem(Kind kind){super(new Properties().stacksTo(kind==Kind.BULBS?16:1));this.kind=kind;}
 public Kind kind(){return kind;}
 @Override public void appendHoverText(ItemStack s,Level level,List<Component> out,TooltipFlag f){
  out.add(Component.translatable(switch(kind){
   case RESPRAY->"item.daldonsskiing.vehicle_respray_kit.tip";
   case MECHANICS->"item.daldonsskiing.mechanics_kit.tip";
   case BULBS->"item.daldonsskiing.advanced_light_bulbs.tip";
  }).withStyle(net.minecraft.ChatFormatting.GRAY));
 }
}
