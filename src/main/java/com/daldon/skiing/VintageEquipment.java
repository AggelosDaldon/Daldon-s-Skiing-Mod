package com.daldon.skiing;
import net.minecraft.world.item.*;
public enum VintageEquipment {
 RACK(1,40,"Roof rack"),ROOF_LIGHTS(2,41,"Front roof lights"),REAR_FLOODLIGHT(4,42,"Rear floodlight"),PLOW(8,43,"Snow plow"),TRAILER(16,44,"Expedition trailer"),ROOF_BEACON(32,45,"Roof beacon");
 public static final int OPTIONAL=63;
 public final int bit,part; public final String label;
 VintageEquipment(int b,int p,String l){bit=b;part=p;label=l;}
 public boolean optional(){return true;}
 public Item item(){return switch(this){case RACK->Skiing.PICKUP_RACK.get();case ROOF_LIGHTS->Skiing.PICKUP_ROOF_LIGHTS.get();case REAR_FLOODLIGHT->Skiing.VINTAGE_FLOOD.get();case PLOW->Skiing.PICKUP_PLOW.get();case TRAILER->Skiing.VINTAGE_TRAILER.get();case ROOF_BEACON->Skiing.PICKUP_BEACON.get();};}
 public int installMask(){return bit;}
 public static VintageEquipment held(ItemStack stack){
  if(stack.is(Skiing.VINTAGE_RACK.get()))return RACK;
  if(stack.is(Skiing.VINTAGE_LIGHTS.get()))return ROOF_LIGHTS;
  if(stack.is(Skiing.PICKUP_PLOW.get()))return PLOW;
  if(stack.is(Skiing.PICKUP_BEACON.get()))return ROOF_BEACON;
  if(stack.is(Skiing.VINTAGE_TRAILER.get()))return TRAILER;for(var g:values())if(stack.is(g.item()))return g;return null;}
 public static VintageEquipment part(int part){for(var g:values())if(g.part==part)return g;return null;}
}
