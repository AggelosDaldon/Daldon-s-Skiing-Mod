package com.daldon.skiing;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
/** Explicitly retire only the two removed upgrade items and their unused menu. */
@Mod.EventBusSubscriber(modid=Skiing.ID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class RemovedWorkshopItems {
 @SubscribeEvent public static void missing(MissingMappingsEvent event){
  for(var m:event.getMappings(ForgeRegistries.Keys.ITEMS,Skiing.ID))
   if(m.getKey().getPath().equals("mechanics_kit")||m.getKey().getPath().equals("advanced_light_bulbs"))m.ignore();
  for(var m:event.getMappings(ForgeRegistries.Keys.MENU_TYPES,Skiing.ID))
   if(m.getKey().getPath().equals("vehicle_mechanics"))m.ignore();
 }
}
