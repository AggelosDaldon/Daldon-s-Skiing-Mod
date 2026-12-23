package com.daldon.skiing;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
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
  return !(mob instanceof Enemy)&&!(mob instanceof TamableAnimal pet&&pet.isTame()&&!pet.isOwnedBy(p))
   &&mob.getBbWidth()<=.9f&&mob.getBbHeight()<=1.25f&&mob.isAlive()&&!mob.isPassenger()&&!mob.isVehicle();
 }
 private static void select(PlayerInteractEvent event,net.minecraft.world.entity.Entity target){
  if(event.getHand()!=InteractionHand.MAIN_HAND||!(event.getEntity() instanceof ServerPlayer p)||!(target instanceof Mob mob)
   ||!p.getMainHandItem().is(Items.LEAD)||!eligible(p,mob))return;
  // First lead use is handled by vanilla, including item consumption and leash attachment.
  // A second lead click selects an already leashed animal instead of untying it.
  p.getPersistentData().putUUID(PET,mob.getUUID());p.getPersistentData().putLong(TIME,p.level().getGameTime());
  if(mob.getLeashHolder()==p){
   event.setCancellationResult(InteractionResult.CONSUME);event.setCanceled(true);
   p.displayClientMessage(Component.literal("Pet selected. Open the pickup door and click inside."),true);
  }
 }
 @SubscribeEvent public static void specific(PlayerInteractEvent.EntityInteractSpecific event){select(event,event.getTarget());}
 @SubscribeEvent public static void general(PlayerInteractEvent.EntityInteract event){select(event,event.getTarget());}
 static Mob selected(ServerPlayer p,PickupEntity truck){
  var data=p.getPersistentData();
  if(data.hasUUID(PET)&&p.level().getGameTime()-data.getLong(TIME)<=1200&&p.level().getGameTime()>=data.getLong(TIME)){
   if(p.serverLevel().getEntity(data.getUUID(PET)) instanceof Mob mob&&eligible(p,mob)&&mob.getLeashHolder()==p&&mob.distanceToSqr(truck)<64)return mob;
  }
  // Also support pets already on a lead before this interaction, without selecting a random mob
  // if several are tied to the player. The lead can be the last one consumed by vanilla.
  if(p.getMainHandItem().is(Items.LEAD)){
   var pets=p.level().getEntitiesOfClass(Mob.class,truck.getBoundingBox().inflate(5),m->eligible(p,m)&&m.getLeashHolder()==p);
   if(pets.size()==1)return pets.get(0);
  }
  return null;
 }
 static void clear(ServerPlayer p){p.getPersistentData().remove(PET);p.getPersistentData().remove(TIME);}
}
