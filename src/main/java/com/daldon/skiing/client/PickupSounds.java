package com.daldon.skiing.client;

import com.daldon.skiing.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Independent exterior engine and private cabin sound layers for both cars. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class PickupSounds {
 private static final Map<Integer,Mix> sounds=new HashMap<>();
 private static ClientLevel world;
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  var mc=Minecraft.getInstance();
  if(mc.level!=world){sounds.values().forEach(m->m.close(mc));sounds.clear();world=mc.level;}
  if(world==null||mc.player==null)return;
  Set<Integer> seen=new HashSet<>();
  for(Entity truck:world.entitiesForRendering()){
   if(!(truck instanceof FrostlineEntity||truck instanceof PickupEntity||truck instanceof VintageEntity)||truck.isRemoved())continue;
   if(mc.player.getVehicle()!=truck&&mc.player.distanceToSqr(truck)>48*48)continue;
   seen.add(truck.getId());
   Mix mix=sounds.get(truck.getId());
   if(mix==null||mix.truck!=truck){if(mix!=null)mix.close(mc);mix=new Mix(truck);sounds.put(truck.getId(),mix);}
   mix.update(mc);
  }
  sounds.entrySet().removeIf(x->{if(seen.contains(x.getKey()))return false;x.getValue().close(mc);return true;});
 }
 private static boolean engine(Entity e){return e instanceof FrostlineEntity f?f.engine():e instanceof PickupEntity p?p.engine():((VintageEntity)e).engine();}
 private static boolean starting(Entity e){return e instanceof FrostlineEntity f?f.starting():e instanceof PickupEntity p?p.starting():((VintageEntity)e).starting();}
 private static float speed(Entity e){return e instanceof FrostlineEntity f?f.speed():e instanceof PickupEntity p?p.speed():((VintageEntity)e).speed();}
 private static boolean snow(Entity e){return e instanceof FrostlineEntity f?f.onSnow():e instanceof PickupEntity p?p.onSnow():((VintageEntity)e).onSnow();}
 private static int gear(Entity e){return e instanceof FrostlineEntity f?f.driveGear():e instanceof PickupEntity p?p.driveGear():((VintageEntity)e).driveGear();}
 private static boolean inside(Minecraft mc,Entity e){return mc.player!=null&&mc.player.getVehicle()==e&&mc.options.getCameraType().isFirstPerson();}
 private static float clamp(float x){return Math.max(0,Math.min(1,x));}
 private enum Layer{
  IDLE,RUN,REVERSE,SNOW,INTERIOR,FALLING;
  SoundEvent event(){return switch(this){
   case IDLE->Skiing.PICKUP_IDLE.get();case RUN->Skiing.PICKUP_RUNNING.get();
   case REVERSE->Skiing.PICKUP_REVERSE.get();case SNOW->Skiing.PICKUP_SNOW.get();
   case INTERIOR->Skiing.PICKUP_INTERIOR.get();case FALLING->Skiing.PICKUP_FALLING_SNOW.get();
  };}
  boolean privateCabin(){return this==INTERIOR||this==FALLING;}
 }
 private static final class Mix{
  final Entity truck;final EnumMap<Layer,Loop> loops=new EnumMap<>(Layer.class);
  float rpm,lastSpeed,acceleration;int lastGear,accelDelay=-1,weatherCheck;
  boolean snowfall;Acceleration transientSound;
  Mix(Entity t){truck=t;lastGear=gear(t);lastSpeed=Math.abs(speed(t));rpm=clamp(lastSpeed/.8f);}
  void update(Minecraft mc){
   boolean cabin=inside(mc,truck),ready=engine(truck)&&!starting(truck);
   float signed=speed(truck),absolute=Math.abs(signed);
   int direction=gear(truck);
   float load=clamp((absolute-lastSpeed)*10f);lastSpeed=absolute;
   acceleration+=(load-acceleration)*.25f;
   rpm+=(clamp(absolute/.82f+acceleration*.17f)-rpm)*.17f;
   float movement=clamp((absolute-.018f)/.12f),drive=ready?movement:0;
   boolean reverse=ready&&signed<-.025f;
   float motor=cabin?.47f:1f;
   // Crossfade idle to running, preserving the continuous RPM-controlled running layer.
   layer(mc,Layer.IDLE,ready?.60f*(1-drive)*motor:0,1f);
   layer(mc,Layer.RUN,ready?(.35f+.39f*rpm)*drive*motor*(reverse?.48f:1f):0,.74f+rpm*.68f);
   layer(mc,Layer.REVERSE,reverse&&!(truck instanceof FrostlineEntity)?(.40f+.19f*clamp(absolute/.32f))*motor*movement:0,.86f+clamp(absolute/.33f)*.16f);
   layer(mc,Layer.SNOW,snow(truck)&&!truck.isInWater()?movement*(.44f+.35f*rpm)*(cabin?.36f:1f):0,.86f+rpm*.20f);
   layer(mc,Layer.INTERIOR,cabin&&ready?movement*(.24f+.23f*rpm):0,.94f+rpm*.08f);
   if(cabin&&ready&&movement>.01f){if(weatherCheck--<=0){snowfall=VehicleSnowWeather.snowing(truck);weatherCheck=7;}}
   else{snowfall=false;weatherCheck=0;}
   layer(mc,Layer.FALLING,cabin&&ready&&snowfall&&movement>.01f?.43f*movement:0,1f);
   // One natural acceleration transient after a forward launch, behind the shift click.
   // RPM and load continue to control the sustained engine even when the transient finishes.
   if(direction!=lastGear){accelDelay=direction==1&&ready?8:-1;lastGear=direction;}
   if(!ready||direction!=1){accelDelay=-1;if(transientSound!=null)transientSound.finish();}
   else if(accelDelay>=0&&--accelDelay<0&&absolute>.035f){
    if(transientSound!=null)transientSound.finish();
    transientSound=new Acceleration(truck);mc.getSoundManager().play(transientSound);
   }
   if(transientSound!=null&&transientSound.isStopped())transientSound=null;
  }
  void layer(Minecraft mc,Layer kind,float volume,float pitch){
   Loop loop=loops.get(kind);
   if(loop!=null&&loop.isStopped()){loops.remove(kind);loop=null;}
   if(loop==null&&volume>.008f){loop=new Loop(truck,kind);loops.put(kind,loop);loop.target=volume;loop.wantedPitch=pitch;mc.getSoundManager().play(loop);}
   if(loop!=null){loop.target=volume;loop.wantedPitch=pitch;}
  }
  void close(Minecraft mc){for(Loop loop:loops.values())mc.getSoundManager().stop(loop);loops.clear();if(transientSound!=null)mc.getSoundManager().stop(transientSound);}
 }
 private static final class Loop extends AbstractTickableSoundInstance{
  final Entity truck;final Layer layer;float target,wantedPitch=1f;
  Loop(Entity truck,Layer layer){
   super(layer.event(),SoundSource.NEUTRAL,RandomSource.create());this.truck=truck;this.layer=layer;
   looping=true;delay=0;volume=.008f;pitch=1f;
   if(layer.privateCabin()){relative=true;attenuation=SoundInstance.Attenuation.NONE;x=y=z=0;}else place();
  }
  void place(){x=truck.getX();y=truck.getY()+.8;z=truck.getZ();}
  @Override public boolean canStartSilent(){return true;}
  @Override public void tick(){
   if(truck.isRemoved()){stop();return;}
   if(!layer.privateCabin())place();
   if(layer.privateCabin()&&(!inside(Minecraft.getInstance(),truck)||!engine(truck)||starting(truck)||Math.abs(speed(truck))<=.018f)){stop();return;}
   volume+=(target-volume)*.25f;pitch+=(wantedPitch-pitch)*.19f;
   if(target<=.001f&&volume<.004f)stop();
  }
 }
 private static final class Acceleration extends AbstractTickableSoundInstance{
  final Entity truck;int age;boolean fading;
  Acceleration(Entity truck){
   super(Skiing.PICKUP_ACCEL.get(),SoundSource.NEUTRAL,RandomSource.create());this.truck=truck;
   volume=.07f;pitch=1;position();
  }
  void position(){x=truck.getX();y=truck.getY()+.8;z=truck.getZ();}
  void finish(){fading=true;}
  @Override public void tick(){
   if(truck.isRemoved()){stop();return;}
   position();age++;
   if(!engine(truck)||gear(truck)!=1||age>=40)fading=true;
   float desired=fading?0:(inside(Minecraft.getInstance(),truck)?.12f:.28f);
   volume+=(desired-volume)*.28f;
   if(fading&&volume<.006f)stop();
  }
 }
}
