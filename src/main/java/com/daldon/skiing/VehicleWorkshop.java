package com.daldon.skiing;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

public final class VehicleWorkshop {
 private VehicleWorkshop(){}
 public static boolean car(Entity e){return e instanceof PickupEntity||e instanceof VintageEntity;}
 public static float speed(Entity e){return e instanceof PickupEntity p?p.speed():e instanceof VintageEntity v?v.speed():1;}
 public static int color(Entity e){return e instanceof PickupEntity p?p.color():e instanceof VintageEntity v?v.color():-1;}
 public static void setColor(Entity e,int color){if(e instanceof PickupEntity p)p.setColor(color);else if(e instanceof VintageEntity v)v.setColor(color);}
 public static VehicleUpgrades upgrades(Entity e){return e instanceof PickupEntity p?p.upgrades:e instanceof VintageEntity v?v.upgrades:null;}
 public static boolean valid(Player p,Entity e,VehicleWorkshopItem.Kind kind){
  return car(e)&&!e.isRemoved()&&p.level()==e.level()&&!p.isSpectator()&&p.mayBuild()&&!p.isPassenger()&&Math.abs(speed(e))<.05f&&p.distanceToSqr(e)<64
   &&p.getMainHandItem().getItem() instanceof VehicleWorkshopItem kit&&kit.kind()==kind;
 }
 /** Called only after the existing server-verified vehicle part ray pick. */
 public static InteractionResult interact(Player p,Entity e){
  ItemStack held=p.getMainHandItem();
  if(p.isPassenger()||!(held.getItem() instanceof VehicleWorkshopItem kit)||kit.kind()==VehicleWorkshopItem.Kind.BULBS)return InteractionResult.PASS;
  if(e.level().isClientSide)return InteractionResult.SUCCESS;
  if(!(p instanceof ServerPlayer sp)||!valid(p,e,kit.kind())){p.displayClientMessage(Component.translatable("vehicle.daldonsskiing.park_first"),true);return InteractionResult.CONSUME;}
  if(kit.kind()==VehicleWorkshopItem.Kind.RESPRAY){
   NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->new ResprayMenu(id,inv,e),Component.translatable("menu.daldonsskiing.respray")),buf->buf.writeVarInt(e.getId()));
  }else{
   NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->new MechanicsMenu(id,inv,e),Component.translatable("menu.daldonsskiing.mechanics")),buf->buf.writeVarInt(e.getId()));
  }
  return InteractionResult.CONSUME;
 }
}
