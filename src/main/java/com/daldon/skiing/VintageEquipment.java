package com.daldon.skiing;
import net.minecraft.world.item.*;
public enum VintageEquipment {
 RACK(1,40,"Roof rack"),ROOF_LIGHTS(2,41,"Front roof lights"),BEACON(4,42,"Rear floodlight"),PLOW(8,43,"Snow plow"),TRAILER(16,44,"Expedition trailer"),ROOF_BEACON(32,45,"Roof beacon");
 public static final int OPTIONAL=63;
 public final int bit,part; public final String label;
 VintageEquipment(int b,int p,String l){bit=b;part=p;label=l;}
 public boolean optional(){return true;}
 public Item item(){return switch(this){case RACK->Skiing.VINTAGE_RACK.get();case ROOF_LIGHTS->Skiing.VINTAGE_LIGHTS.get();case BEACON->Skiing.VINTAGE_FLOOD.get();case PLOW->Skiing.PICKUP_PLOW.get();case TRAILER->Skiing.VINTAGE_TRAILER.get();case ROOF_BEACON->Skiing.PICKUP_BEACON.get();};}
 public static VintageEquipment held(ItemStack stack){for(var g:values())if(stack.is(g.item()))return g;return null;}
 public static VintageEquipment part(int part){for(var g:values())if(g.part==part)return g;return null;}
}
