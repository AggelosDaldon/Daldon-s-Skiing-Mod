package com.daldon.skiing;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Vehicle-owned, server-persisted inventory. One instance of each upgrade type is accepted. */
public final class VehicleUpgrades extends SimpleContainer {
 public static final int SIZE=3;
 public VehicleUpgrades(Runnable changed){super(SIZE);addListener(c->changed.run());}
 public boolean advancedBulbs(){for(int i=0;i<SIZE;i++)if(getItem(i).is(Skiing.ADVANCED_LIGHT_BULBS.get()))return true;return false;}
 public boolean accepts(int slot,ItemStack stack){
  if(!stack.is(Skiing.ADVANCED_LIGHT_BULBS.get()))return false;
  for(int i=0;i<SIZE;i++)if(i!=slot&&getItem(i).is(stack.getItem()))return false;
  return true;
 }
 public void save(CompoundTag tag){tag.put("VehicleUpgrades",CargoMenu.save(this));}
 public void load(CompoundTag tag){
  clearContent();CargoMenu.load(this,tag.getList("VehicleUpgrades",10));
  boolean seen=false;
  for(int i=0;i<SIZE;i++){ItemStack s=getItem(i);if(s.isEmpty())continue;
   if(seen||!s.is(Skiing.ADVANCED_LIGHT_BULBS.get()))setItem(i,ItemStack.EMPTY);
   else{seen=true;if(s.getCount()!=1)setItem(i,new ItemStack(s.getItem()));}}
  setChanged();
 }
 public void returnTo(Player p){for(int i=0;i<SIZE;i++){ItemStack s=removeItemNoUpdate(i);if(!s.isEmpty()&&!p.addItem(s))p.drop(s,false);}setChanged();}
 public void dropAt(Entity e){for(int i=0;i<SIZE;i++){ItemStack s=removeItemNoUpdate(i);if(!s.isEmpty())e.spawnAtLocation(s);}setChanged();}
}
