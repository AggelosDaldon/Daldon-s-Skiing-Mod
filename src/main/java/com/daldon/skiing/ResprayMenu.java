package com.daldon.skiing;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class ResprayMenu extends AbstractContainerMenu {
 public final Entity vehicle;
 public ResprayMenu(int id,Inventory inv,FriendlyByteBuf data){this(id,inv,inv.player.level().getEntity(data.readVarInt()));}
 public ResprayMenu(int id,Inventory inv,Entity vehicle){super(Skiing.RESPRAY_MENU.get(),id);this.vehicle=vehicle;}
 @Override public boolean stillValid(Player p){return VehicleWorkshop.valid(p,vehicle,VehicleWorkshopItem.Kind.RESPRAY);}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 @Override public boolean clickMenuButton(Player p,int button){
  if(!stillValid(p)||button<0||button>16)return false;
  int color=button-1;if(VehicleWorkshop.color(vehicle)==color)return false;
  // Only the base paint accessor changes. Decals, seats, attachments and cargo are untouched.
  VehicleWorkshop.setColor(vehicle,color);
  if(!p.getAbilities().instabuild)p.getMainHandItem().shrink(1);
  p.displayClientMessage(Component.translatable("vehicle.daldonsskiing.resprayed"),true);
  if(p instanceof ServerPlayer sp)sp.closeContainer();
  return true;
 }
}
