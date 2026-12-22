package com.daldon.skiing.mixin;
import com.daldon.skiing.CableCabin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
 private static net.minecraft.client.multiplayer.ClientLevel skiing$level;
 private static long skiing$tick=-1;
 private static java.util.List<CableCabin> skiing$cabins=java.util.List.of();
 private static boolean sheltered(Particle p){
  var level=Minecraft.getInstance().level;if(level==null)return false;
  if(skiing$level!=level||skiing$tick!=level.getGameTime()){skiing$level=level;skiing$tick=level.getGameTime();var list=new java.util.ArrayList<CableCabin>();for(var e:level.entitiesForRendering())if(e instanceof CableCabin c)list.add(c);skiing$cabins=list;}
  Vec3 center=p.getBoundingBox().getCenter();
  for(var ent:skiing$cabins)if(!ent.isRemoved()&&!ent.chair()&&ent.inside(center))return true;
  return false;
 }
 @Inject(method="add(Lnet/minecraft/client/particle/Particle;)V",at=@At("HEAD"),cancellable=true)
 private void skiing$add(Particle p,CallbackInfo ci){if(sheltered(p))ci.cancel();}
 @Inject(method="tickParticle",at=@At("TAIL"))
 private void skiing$tick(Particle p,CallbackInfo ci){if(sheltered(p))p.remove();}
}
