package com.daldon.skiing.client;

import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.lang.reflect.Method;
import java.util.*;

/** One moving record source per tracked vehicle. The player supplies the disc;
 * vanilla local record events or Etched's native entity-disc API do the playback. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class VehicleRadioSounds {
 private static final Map<Integer,Playing> PLAYING=new HashMap<>();
 private static ClientLevel world;
 private static boolean bridgeChecked;
 private static Method etchedPlay,etchedStop;
 private static void initEtched(){
  if(bridgeChecked)return;bridgeChecked=true;
  try{Class<?> tracker=Class.forName("gg.moonflower.etched.api.sound.SoundTracker");etchedPlay=tracker.getMethod("playEntityRecord",ItemStack.class,int.class,int.class,int.class,boolean.class);etchedStop=tracker.getMethod("setEntitySound",int.class,SoundInstance.class);}
  catch(ReflectiveOperationException|LinkageError|SecurityException ignored){}
 }
 private record Playing(Entity car,int serial,SoundInstance sound,boolean etched){}
 private static void stop(Minecraft mc,Playing p){
  if(p.etched()&&etchedStop!=null)try{etchedStop.invoke(null,p.car().getId(),null);}catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){}
  if(p.sound()!=null)mc.getSoundManager().stop(p.sound());
 }
 private static Playing begin(Minecraft mc,Entity car,VehicleCabin cabin){
  ItemStack stack=cabin.disc();
  if(stack.getItem() instanceof RecordItem record){
   VehicleRecord sound=new VehicleRecord(record.getSound(),car);mc.getSoundManager().play(sound);
   if(mc.player!=null&&mc.player.distanceToSqr(car)<24*24)mc.gui.setNowPlaying(record.getDisplayName());
   return new Playing(car,cabin.serial(),sound,false);
  }
  if(VehicleRadio.etched(stack)){
   initEtched();
   if(etchedPlay!=null&&etchedStop!=null)try{
    // Use the installed mod's own user-selected disc playback, not a new URL downloader.
    etchedPlay.invoke(null,stack.copy(),car.getId(),0,16,false);return new Playing(car,cabin.serial(),null,true);
   }catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){}
  }
  return new Playing(car,cabin.serial(),null,false);
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
  if(mc.level!=world){PLAYING.values().forEach(p->stop(mc,p));PLAYING.clear();world=mc.level;}
  if(world==null||mc.player==null)return;
  Set<Integer> seen=new HashSet<>();
  for(Entity car:world.entitiesForRendering()){
   VehicleCabin cabin=VehicleCabin.of(car);if(cabin==null||car.isRemoved()||cabin.disc().isEmpty())continue;
   seen.add(car.getId());Playing old=PLAYING.get(car.getId());
   if(old==null||old.car()!=car||old.serial()!=cabin.serial()){if(old!=null)stop(mc,old);PLAYING.put(car.getId(),begin(mc,car,cabin));}
  }
  PLAYING.entrySet().removeIf(x->{if(seen.contains(x.getKey()))return false;stop(mc,x.getValue());return true;});
 }
 private static final class VehicleRecord extends AbstractTickableSoundInstance{
  final Entity car;
  VehicleRecord(SoundEvent event,Entity car){super(event,SoundSource.RECORDS,RandomSource.create());this.car=car;volume=1.55f;pitch=1;position();}
  private void position(){x=car.getX();y=car.getY()+1.2;z=car.getZ();}
  @Override public void tick(){if(car.isRemoved()){stop();return;}position();volume=Minecraft.getInstance().player!=null&&Minecraft.getInstance().player.getVehicle()==car?1.55f:.85f;}
 }
}
