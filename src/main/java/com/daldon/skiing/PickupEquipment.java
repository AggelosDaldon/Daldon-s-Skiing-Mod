package com.daldon.skiing;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Independent optional equipment for the expedition vehicle. */
public enum PickupEquipment {
 BED_BAR(1,40,"Bed sports bar"),BEACON(2,41,"Pickup beacon"),ROOF_LIGHTS(4,42,"Pickup roof lights"),PLOW(8,43,"Pickup snow plow"),RACK(16,45,"Pickup roof rack");
 public static final int ALL=31, OPTIONAL=ALL&~1;
 public boolean optional(){return this!=BED_BAR;}
 public final int bit,part;
 public final String label;
 PickupEquipment(int bit,int part,String label){this.bit=bit;this.part=part;this.label=label;}
 public Item item(){return switch(this){
  case BED_BAR->Skiing.PICKUP_BED_BAR.get();
  case BEACON->Skiing.BEACON_ITEM.get();
  case ROOF_LIGHTS->Skiing.PICKUP_ROOF_LIGHTS.get();
  case RACK->Skiing.PICKUP_RACK.get();
  case PLOW->Skiing.PLOW_ITEM.get();
 };}
 public static PickupEquipment held(ItemStack stack){
  if(stack.is(Skiing.PICKUP_BEACON.get()))return BEACON;
  if(stack.is(Skiing.PICKUP_PLOW.get()))return PLOW;
  if(stack.is(Skiing.VINTAGE_RACK.get()))return RACK;
  if(stack.is(Skiing.VINTAGE_LIGHTS.get())||stack.is(Skiing.VINTAGE_FLOOD.get()))return ROOF_LIGHTS;for(PickupEquipment gear:values())if(gear.optional()&&stack.is(gear.item()))return gear;return null;}
 public static PickupEquipment part(int part){for(PickupEquipment gear:values())if(gear.optional()&&gear.part==part)return gear;return null;}
}
