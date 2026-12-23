package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A single nearby roller loop; cabin occupants get priority over passing chairs. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class CableSounds {
 private static Loop active;
 private static boolean aboard(Minecraft mc,CableCabin c){
  return mc.player!=null&&(mc.player.getVehicle()==c||!c.chair()&&c.inside(mc.player.getEyePosition()));
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();
  CableCabin nearest=null;double best=32*32;
  if(mc.level!=null&&mc.player!=null){
   Vec3 listener=mc.gameRenderer.getMainCamera().getPosition();
   for(var entity:mc.level.entitiesForRendering())if(entity instanceof CableCabin c&&c.moving()&&!c.isRemoved()){
    if(aboard(mc,c)){nearest=c;break;}
    double d=listener.distanceToSqr(c.position().add(0,2.4,0));
    // Keep an existing nearby source rather than restarting the loop on every pass.
    if(active!=null&&active.cabin==c)d*=.78;
    if(d<best){best=d;nearest=c;}
   }
  }
  if(active!=null&&(active.cabin!=nearest||active.isStopped())){mc.getSoundManager().stop(active);active=null;}
  if(nearest!=null&&active==null){active=new Loop(nearest,aboard(mc,nearest));mc.getSoundManager().play(active);}
 }
 private static final class Loop extends AbstractTickableSoundInstance{
  final CableCabin cabin;
  Loop(CableCabin c,boolean inside){
   super(Skiing.CABLE_MOTOR.get(),SoundSource.NEUTRAL,RandomSource.create());
   cabin=c;looping=true;delay=0;
   volume=inside?.70f:.45f;pitch=c.chair()?1.10f:.94f;updateSource(inside);
  }
  private void updateSource(boolean inside){
   x=cabin.getX();z=cabin.getZ();
   // Hear the mechanism through the cabin roof, even when the hanger is extended.
   y=cabin.getY()+(inside?1.8:2.55+Math.min(1.0,cabin.serverHang()));
  }
  @Override public void tick(){
   if(cabin.isRemoved()||!cabin.moving()||Minecraft.getInstance().level!=cabin.level()){stop();return;}
   boolean inside=aboard(Minecraft.getInstance(),cabin);
   volume+=( (inside?.70f:.45f)-volume)*.14f;
   updateSource(inside);
  }
 }
}
