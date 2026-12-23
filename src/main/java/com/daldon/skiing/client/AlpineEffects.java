package com.daldon.skiing.client;
import java.util.*;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class AlpineEffects {
 static final Map<Integer,Slide> sounds=new HashMap<>();static final Map<Integer,Vec3> prev=new HashMap<>();
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.level==null){for(var s:sounds.values())s.finish();sounds.clear();prev.clear();return;}sounds.entrySet().removeIf(x->x.getValue().isStopped());
  Set<Integer> seen=new HashSet<>();
  for(var ent:mc.level.entitiesForRendering())if(ent instanceof AlpineEntity g){
   seen.add(g.getId());Vec3 now=g.position(),old=prev.put(g.getId(),now);float speed=Math.abs(g.speed());if(speed>.02&&!sounds.containsKey(g.getId())){Slide s=new Slide(g);sounds.put(g.getId(),s);mc.getSoundManager().play(s);}
   if(speed<.035||!g.snow()||mc.player==null||g.distanceToSqr(mc.player)>48*48)continue;
   if(old==null||old.distanceToSqr(now)>9)old=now;
   double rad=Math.toRadians(g.getYRot()),dx=Math.sin(rad),dz=-Math.cos(rad);int count=Math.min(12,2+(int)(speed*6)+(g.drifting()?3:0));
   for(int i=0;i<count;i++){Vec3 p=old.lerp(now,(i+.5)/count);double side=(mc.level.random.nextDouble()-.5)*.62;double x=p.x+dx*.6+Math.cos(rad)*side,z=p.z+dz*.6+Math.sin(rad)*side;
    mc.level.addParticle(ParticleTypes.SNOWFLAKE,x,p.y+.065,z,dx*speed*.2,.04+speed*.12,dz*speed*.2);
    if(i%3==0)mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.SNOW_BLOCK.defaultBlockState()),x,p.y+.06,z,dx*.05,.03,dz*.05);
    if(g.drifting()&&g.charge()>=35&&i%3==0)mc.level.addParticle(new DustParticleOptions(g.charge()>=115?new org.joml.Vector3f(.8f,.3f,1):g.charge()>=70?new org.joml.Vector3f(1,.6f,.2f):new org.joml.Vector3f(.3f,.8f,1),.6f),x,p.y+.08,z,0,0,0);
   }
  }prev.keySet().retainAll(seen);
 }
 static final class Slide extends AbstractTickableSoundInstance{
  final AlpineEntity gear;Slide(AlpineEntity g){super(Skiing.ALPINE_SLIDE.get(),SoundSource.NEUTRAL,RandomSource.create());gear=g;looping=true;delay=0;volume=.05f;pitch=.6f;x=g.getX();y=g.getY();z=g.getZ();}
  void finish(){stop();}
  @Override public void tick(){float s=Math.abs(gear.speed());if(gear.isRemoved()){stop();return;}x=gear.getX();y=gear.getY();z=gear.getZ();float target=s<.015f?.001f:Math.min(.65f,.025f+s*.43f+(gear.drifting()?.12f:0))*(gear.snow()?1:.43f);volume+=(target-volume)*.18f;pitch+=(.65f+Math.min(.8f,s*.55f)-pitch)*.18f;}
 }
}
