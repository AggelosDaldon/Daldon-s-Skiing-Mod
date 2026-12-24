package com.daldon.skiing.client;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;

/** Optional interoperability using Flashier Flashlights' existing public light record.
 * No external shader, texture or implementation is included in Skiing. */
public final class FlashierVehicleBridge {
 private static Constructor<?> light;
 private static boolean checked;
 private static int maxLights=8,shadowSlots=2;
 private static Set<UUID> current=Set.of();private static long lastFrame;
 private static UUID id(AdvancedVehicleLighting.Source s){
  return UUID.nameUUIDFromBytes((s.truck().getUUID()+"/daldon/advanced/"+s.lamp().key()).getBytes(StandardCharsets.UTF_8));
 }
 private static void init(){
  if(checked)return;checked=true;
  try{
   Class<?> a=Class.forName("com.keerdm.flashlightmod.client.render.ActiveFlashlight");
   light=a.getConstructor(Vec3.class,Vec3.class,float.class,float.class,boolean.class,float.class);
   Class<?> manager=Class.forName("com.keerdm.flashlightmod.client.render.FlashlightRenderManager");
   maxLights=Math.min(16,manager.getField("MAX_LIGHTS").getInt(null));
   shadowSlots=Math.min(2,manager.getField("MAX_SHADOW_SLOTS").getInt(null));
  }catch(ReflectiveOperationException|LinkageError|SecurityException ex){light=null;}
 }
 public static Map<UUID,Object> merge(Map<UUID,Object> original,Camera camera,float partial){
  init();current=Set.of();lastFrame=System.nanoTime();if(light==null||original==null)return original;
  int room=Math.min(8,maxLights-original.size());if(room<=0)return original;
  var result=new LinkedHashMap<>(original);Set<UUID> seen=new HashSet<>();
  try{
   int shadowBudget=Math.max(0,shadowSlots-original.size());
   for(var s:AdvancedVehicleLighting.nearby(camera.getPosition(),partial)){
    if(room<=0)break;var lamp=s.lamp();if(!lamp.shader())continue;
    UUID id=id(s);if(result.containsKey(id))continue;
    boolean shadows=shadowBudget>0&&lamp.range()>12;if(shadows)shadowBudget--;
    result.put(id,light.newInstance(lamp.origin(),lamp.direction(),(float)Math.cos(Math.toRadians(lamp.angle())),lamp.range(),shadows,lamp.strength()));
    seen.add(id);room--;
   }
   current=Set.copyOf(seen);return result;
  }catch(ReflectiveOperationException|LinkageError|RuntimeException ex){light=null;current=Set.of();return original;}
 }
 static boolean shaded(AdvancedVehicleLighting.Source s){return System.nanoTime()-lastFrame<500_000_000L&&current.contains(id(s));}
}
