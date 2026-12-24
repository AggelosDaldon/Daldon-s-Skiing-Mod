package com.daldon.skiing;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;
public final class VehicleWorkshopItem extends Item {
 public enum Kind { RESPRAY }
 private final Kind kind;
 public VehicleWorkshopItem(Kind kind){super(new Properties().stacksTo(1));this.kind=kind;}
 public Kind kind(){return kind;}
 @Override public void appendHoverText(ItemStack s,Level level,List<Component> out,TooltipFlag f){
  out.add(Component.translatable("item.daldonsskiing.vehicle_respray_kit.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
 }
}
