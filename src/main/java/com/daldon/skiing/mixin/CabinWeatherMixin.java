package com.daldon.skiing.mixin;
import com.daldon.skiing.CableCabin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.phys.Vec3;
@Mixin(LevelRenderer.class)
public abstract class CabinWeatherMixin {
 @Inject(method="renderSnowAndRain",at=@At("HEAD"),cancellable=true)
 private void skiing$shelter(LightTexture light,float partial,double x,double y,double z,CallbackInfo ci){
 var l=Minecraft.getInstance().level;if(l==null)return;Vec3 p=new Vec3(x,y,z);
 for(var e:l.entitiesForRendering())if(e instanceof CableCabin c&&!c.chair()&&c.inside(p)){ci.cancel();return;}
 }
}
