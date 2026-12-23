package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class CableSounds {
 private static Loop active;
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
  CableCabin nearest=null;double best=24*24;
  if(mc.level!=null&&mc.player!=null)for(var entity:mc.level.entitiesForRendering())if(entity instanceof CableCabin c&&c.moving()&&!c.isRemoved()){
   double d=mc.player.distanceToSqr(c);if(d<best){best=d;nearest=c;}
  }
  if(active!=null&&(active.cabin!=nearest||active.isStopped())){mc.getSoundManager().stop(active);active=null;}
  if(nearest!=null&&active==null){active=new Loop(nearest);mc.getSoundManager().play(active);}
 }
 private static final class Loop extends AbstractTickableSoundInstance{
  final CableCabin cabin;
  Loop(CableCabin c){super(Skiing.CABLE_MOTOR.get(),SoundSource.NEUTRAL,RandomSource.create());cabin=c;looping=true;delay=0;volume=.33f;pitch=c.chair()?1.10f:.94f;x=c.getX();y=c.getY()+3;z=c.getZ();}
  @Override public void tick(){if(cabin.isRemoved()||!cabin.moving()){stop();return;}x=cabin.getX();y=cabin.getY()+3;z=cabin.getZ();}
 }
}
