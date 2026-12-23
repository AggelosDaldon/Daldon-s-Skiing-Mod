package com.daldon.skiing.mixin;
import com.daldon.skiing.client.WeatherShield;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(LevelRenderer.class)
public abstract class CabinWeatherMixin {
 @Redirect(method="renderSnowAndRain",at=@At(value="INVOKE",target="Lnet/minecraft/client/multiplayer/ClientLevel;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),require=0)
 private int skiing$roof(ClientLevel l,Heightmap.Types type,int x,int z){return WeatherShield.roof(l.getHeight(type,x,z),x,z);}
 @Redirect(method="renderSnowAndRain",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I"),require=0)
 private int skiing$roofBase(Level l,Heightmap.Types type,int x,int z){return WeatherShield.roof(l.getHeight(type,x,z),x,z);}
}
