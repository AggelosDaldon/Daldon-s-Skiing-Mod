package com.daldon.skiing.client;

import com.daldon.skiing.PickupEntity;
import com.daldon.skiing.Skiing;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Only the world-rendered appearance is fitted to the passenger seat. The mob
 * remains the original entity with unchanged attributes, real size and hitbox. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class PickupPetRender {
 private static final Set<LivingEntity> scaled=Collections.newSetFromMap(new IdentityHashMap<>());
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void pre(RenderLivingEvent.Pre<?,?> event){
  var e=event.getEntity();
  if(!(e instanceof Mob)||!(e.getVehicle() instanceof PickupEntity||e.getVehicle() instanceof com.daldon.skiing.VintageEntity||e.getVehicle() instanceof com.daldon.skiing.SnowmobileEntity))return;
  float factor=Math.min(1f,Math.min(.95f/Math.max(.01f,e.getBbWidth()),1.2f/Math.max(.01f,e.getBbHeight())));
  if(factor>=.999f)return;
  event.getPoseStack().pushPose();event.getPoseStack().scale(factor,factor,factor);scaled.add(e);
 }
 @SubscribeEvent public static void post(RenderLivingEvent.Post<?,?> event){
  if(scaled.remove(event.getEntity()))event.getPoseStack().popPose();
 }
}
