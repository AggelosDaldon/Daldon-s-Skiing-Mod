package com.daldon.skiing.client;
import com.daldon.skiing.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class PickupSounds {
 private static final Map<Integer,Loop[]> sounds=new HashMap<>();
 private static net.minecraft.client.multiplayer.ClientLevel world;
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
  if(mc.level!=world){for(var pair:sounds.values())for(var loop:pair)mc.getSoundManager().stop(loop);sounds.clear();world=mc.level;}
  if(world==null)return;
  Set<Integer> seen=new HashSet<>();for(var entity:world.entitiesForRendering())if(entity instanceof PickupEntity truck&&truck.engine()){
   seen.add(truck.getId());if(!sounds.containsKey(truck.getId())){Loop a=new Loop(truck,false),b=new Loop(truck,true);sounds.put(truck.getId(),new Loop[]{a,b});mc.getSoundManager().play(a);mc.getSoundManager().play(b);}
  }
  sounds.entrySet().removeIf(x->{if(seen.contains(x.getKey())&&!x.getValue()[0].isStopped())return false;for(var loop:x.getValue())mc.getSoundManager().stop(loop);return true;});
 }
 private static final class Loop extends AbstractTickableSoundInstance{
  final PickupEntity truck;final boolean rev;float rpm;
  Loop(PickupEntity e,boolean rev){super((rev?Skiing.PICKUP_REV:Skiing.PICKUP_ENGINE).get(),SoundSource.NEUTRAL,RandomSource.create());truck=e;this.rev=rev;looping=true;delay=0;volume=rev?.015f:.42f;pitch=.92f;x=e.getX();y=e.getY();z=e.getZ();}
  @Override public void tick(){
   if(truck.isRemoved()||!truck.engine()){stop();return;}
   x=truck.getX();y=truck.getY();z=truck.getZ();float target=Math.min(1,Math.abs(truck.speed())/.82f);
   rpm+=(target-rpm)*.15f;pitch=rev?.83f+rpm*.55f:.86f+rpm*.48f;volume=rev?.025f+rpm*.55f:.46f-rpm*.25f;
  }
 }
}
