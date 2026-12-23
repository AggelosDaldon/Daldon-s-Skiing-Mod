package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Mob;
/** DTN can reject vanilla's client passenger update too. Reconcile only a
 * server-authorized real vehicle passenger, not arbitrary local pets. */
public final class ClientDogSeat {
 public static void sync(SnowmobileNetwork.PetSeatSync p){
  var level=Minecraft.getInstance().level;if(level==null)return;
  var vehicle=level.getEntity(p.vehicle());var pet=level.getEntity(p.dog());
  if(!(vehicle instanceof PickupEntity||vehicle instanceof VintageEntity||vehicle instanceof SnowmobileEntity)||!(pet instanceof Mob mob)||!mob.getUUID().equals(p.uuid())||!PickupPetSeat.doggyTalents(mob)||mob.getVehicle()==vehicle)return;
  PickupPetSeat.authorizeDoggyTalents(mob);mob.startRiding(vehicle,true);
 }
}
