package com.daldon.skiing;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Server-validated selection of a nearby pet that is actually leashed to this player. */
@Mod.EventBusSubscriber(modid=Skiing.ID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class PickupPetSeat {
 private static final String PET="DaldonPickupSelectedPet",TIME="DaldonPickupSelectedPetTime";
 private PickupPetSeat(){}
 private static boolean eligible(ServerPlayer p,Mob mob){
  // The actual leash holder is checked when loading. Do not filter by species, size or taming.
  return mob.isAlive()&&!mob.isPassenger();
 }
 private static void select(PlayerInteractEvent event,net.minecraft.world.entity.Entity target){
  if(event.getHand()!=InteractionHand.MAIN_HAND||!(event.getEntity() instanceof ServerPlayer p)||!(target instanceof Mob mob)
   ||!p.getMainHandItem().is(Items.LEAD)||!eligible(p,mob))return;
  // First lead use is handled by vanilla, including item consumption and leash attachment.
  // A second lead click selects an already leashed animal instead of untying it.
  p.getPersistentData().putUUID(PET,mob.getUUID());p.getPersistentData().putLong(TIME,p.level().getGameTime());
  if(mob.getLeashHolder()==p){
   event.setCancellationResult(InteractionResult.CONSUME);event.setCanceled(true);
   p.displayClientMessage(Component.literal("Pet selected. Click the vehicle seat to board your pet."),true);
  }
 }
 @SubscribeEvent public static void specific(PlayerInteractEvent.EntityInteractSpecific event){select(event,event.getTarget());}
 @SubscribeEvent public static void general(PlayerInteractEvent.EntityInteract event){select(event,event.getTarget());}
 static Mob selected(ServerPlayer p,net.minecraft.world.entity.Entity truck){
  var data=p.getPersistentData();
  if(data.hasUUID(PET)&&p.level().getGameTime()-data.getLong(TIME)<=1200&&p.level().getGameTime()>=data.getLong(TIME)){
   if(p.serverLevel().getEntity(data.getUUID(PET)) instanceof Mob mob&&eligible(p,mob)&&mob.getLeashHolder()==p&&mob.distanceToSqr(truck)<64)return mob;
  }
  // Also support pets already on a lead before this interaction, without selecting a random mob
  // if several are tied to the player. The lead can be the last one consumed by vanilla.
  {
   var pets=p.level().getEntitiesOfClass(Mob.class,truck.getBoundingBox().inflate(5),m->eligible(p,m)&&m.getLeashHolder()==p);
   if(pets.size()==1)return pets.get(0);
  }
  return null;
 }
 static boolean mount(ServerPlayer p,net.minecraft.world.entity.Entity vehicle,Mob mob){
  if(!eligible(p,mob)||mob.getLeashHolder()!=p)return false;
  boolean ordered=mob instanceof net.minecraft.world.entity.TamableAnimal t&&t.isOrderedToSit();
  boolean sitting=mob instanceof net.minecraft.world.entity.TamableAnimal t&&t.isInSittingPose();
  mob.dropLeash(true,false);mob.getNavigation().stop();
  if(mob instanceof net.minecraft.world.entity.TamableAnimal t){t.setOrderedToSit(false);t.setInSittingPose(false);}
  if(!mob.startRiding(vehicle,true)){
   mob.setLeashedTo(p,true);
   if(mob instanceof net.minecraft.world.entity.TamableAnimal t){t.setOrderedToSit(ordered);t.setInSittingPose(sitting);}
   return false;
  }
  mob.spawnAtLocation(Items.LEAD);
  mob.getPersistentData().putUUID("SkiPetLoader",p.getUUID());mob.getPersistentData().putBoolean("SkiPetOrdered",ordered);mob.getPersistentData().putBoolean("SkiPetSitting",sitting);
  if(mob instanceof net.minecraft.world.entity.TamableAnimal t){t.setOrderedToSit(true);t.setInSittingPose(true);}
  clear(p);return true;
 }
 static boolean tryLoad(ServerPlayer p,net.minecraft.world.entity.Entity vehicle,int seats){
  Mob mob=selected(p,vehicle);if(mob==null)return false;
  if(vehicle.getPassengers().size()>=seats||vehicle.getPassengers().stream().anyMatch(e->e instanceof Mob)){
   p.displayClientMessage(Component.literal("The pet seat is occupied."),true);
  }else if(mount(p,vehicle,mob))p.displayClientMessage(Component.literal("Pet seated. Sneak-click to let it out."),true);
  else p.displayClientMessage(Component.literal("This animal refused mounting. Its lead has been restored."),true);
  return true;
 }
 static void restore(Mob mob){
  var d=mob.getPersistentData();if(d.hasUUID("SkiPetLoader")){
   if(mob instanceof net.minecraft.world.entity.TamableAnimal t){t.setOrderedToSit(d.getBoolean("SkiPetOrdered"));t.setInSittingPose(d.getBoolean("SkiPetSitting"));}
   d.remove("SkiPetLoader");d.remove("SkiPetOrdered");d.remove("SkiPetSitting");
  }
 }
 static boolean unload(ServerPlayer p,net.minecraft.world.entity.Entity vehicle){
  for(var e:vehicle.getPassengers())if(e instanceof Mob mob&&(p.getAbilities().instabuild||mob.getPersistentData().hasUUID("SkiPetLoader")&&p.getUUID().equals(mob.getPersistentData().getUUID("SkiPetLoader"))||mob instanceof net.minecraft.world.entity.TamableAnimal t&&t.isOwnedBy(p))){
   mob.stopRiding();restore(mob);p.displayClientMessage(Component.literal("Pet got out."),true);return true;
  }return false;
 }
 static void clear(ServerPlayer p){p.getPersistentData().remove(PET);p.getPersistentData().remove(TIME);}
}
