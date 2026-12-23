package com.daldon.skiing.mixin;
import com.daldon.skiing.client.WeatherShield;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
 private static boolean sheltered(Particle p){return WeatherShield.weather(p)&&WeatherShield.sheltered(p.getBoundingBox().getCenter());}
 @Inject(method="add(Lnet/minecraft/client/particle/Particle;)V",at=@At("HEAD"),cancellable=true)
 private void skiing$add(Particle p,CallbackInfo ci){if(sheltered(p))ci.cancel();}
 @Inject(method="tickParticle",at=@At("TAIL"))
 private void skiing$tick(Particle p,CallbackInfo ci){if(sheltered(p))p.remove();}
}
