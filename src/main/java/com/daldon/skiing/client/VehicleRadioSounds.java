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
 * vanilla and Etched local sound events do the playback; no URL streaming. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class VehicleRadioSounds {
 private static final Map<Integer,Playing> PLAYING=new HashMap<>();
 private static ClientLevel world;
 private static final class Playing{
  final Entity car;final int serial;final List<VehicleRadio.LocalTrack> tracks;int index,ticks;SoundInstance sound;String title="";
  Playing(Entity car,int serial,List<VehicleRadio.LocalTrack> tracks){this.car=car;this.serial=serial;this.tracks=tracks;}
 }
 private static void stop(Minecraft mc,Playing p){if(p.sound!=null)mc.getSoundManager().stop(p.sound);}
 private static void play(Minecraft mc,Playing p,SoundEvent event,String title){p.sound=new VehicleRecord(event,p.car);p.title=title;p.ticks=0;mc.getSoundManager().play(p.sound);if(mc.player!=null&&mc.player.distanceToSqr(p.car)<24*24)mc.gui.setNowPlaying(net.minecraft.network.chat.Component.literal(title));}
 private static void next(Minecraft mc,Playing p){if(p.index>=p.tracks.size())return;var track=p.tracks.get(p.index++);play(mc,p,SoundEvent.createVariableRangeEvent(track.sound()),track.title());}
 public static String title(Entity car){Playing p=PLAYING.get(car.getId());if(p==null||p.car!=car)return "";return p.title;}
 private static Playing begin(Minecraft mc,Entity car,VehicleCabin cabin){
  ItemStack stack=cabin.disc();Playing p=new Playing(car,cabin.serial(),stack.getItem() instanceof RecordItem?List.of():VehicleRadio.localTracks(stack));
  if(stack.getItem() instanceof RecordItem record)play(mc,p,record.getSound(),record.getDisplayName().getString());else if(!p.tracks.isEmpty())next(mc,p);else p.title="Local audio unavailable";return p;
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
  if(mc.level!=world){PLAYING.values().forEach(p->stop(mc,p));PLAYING.clear();world=mc.level;}
  if(world==null||mc.player==null)return;
  Set<Integer> seen=new HashSet<>();
  for(Entity car:world.entitiesForRendering()){
   VehicleCabin cabin=VehicleCabin.of(car);if(cabin==null||car.isRemoved()||!cabin.radioPowered())continue;
   seen.add(car.getId());Playing old=PLAYING.get(car.getId());
   if(old==null||old.car!=car||old.serial!=cabin.serial()){if(old!=null)stop(mc,old);PLAYING.put(car.getId(),begin(mc,car,cabin));}else if(old.sound!=null&&++old.ticks>20&&!mc.getSoundManager().isActive(old.sound)){old.sound=null;old.title="Playback finished";next(mc,old);}
  }
  PLAYING.entrySet().removeIf(x->{if(seen.contains(x.getKey()))return false;stop(mc,x.getValue());return true;});
 }
 private static final class VehicleRecord extends AbstractTickableSoundInstance{
  final Entity car;
  VehicleRecord(SoundEvent event,Entity car){super(event,SoundSource.RECORDS,RandomSource.create());this.car=car;volume=1.55f;pitch=1;position();}
  private void position(){x=car.getX();y=car.getY()+1.2;z=car.getZ();}
  @Override public void tick(){if(car.isRemoved()||VehicleCabin.of(car)==null||!VehicleCabin.of(car).radioPowered()){stop();return;}position();volume=Minecraft.getInstance().player!=null&&Minecraft.getInstance().player.getVehicle()==car?1.55f:.85f;}
 }
}
