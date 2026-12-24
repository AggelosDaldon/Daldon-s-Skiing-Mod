package com.daldon.skiing.mixin;
import com.daldon.skiing.*;
import com.daldon.skiing.multimedia.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
/** Local player-model light only, not a light source in the world. */
@Mixin(EntityRenderer.class)
abstract class InteriorLightMixin{
 @Inject(method="getPackedLightCoords",at=@At("RETURN"),cancellable=true,require=0)
 private void skiing$interior(Entity entity,float partial,CallbackInfoReturnable<Integer> cir){
  if(!(entity instanceof Player player))return;boolean lit=false;
  Entity vehicle=player.getVehicle();
  if(vehicle instanceof PickupEntity p&&p.cabinLight()||vehicle instanceof VintageEntity v&&v.cabinLight())lit=true;
  if(!lit)for(Entity e:player.level().getEntities(player,player.getBoundingBox().inflate(4),v->v instanceof PickupEntity||v instanceof VintageEntity)){
   var state=MultimediaState.of(e);if(state.flag(MultimediaState.INTERIOR_LIGHT)&&(ModuleCollision.inside(e,player,false)||ModuleCollision.inside(e,player,true))){lit=true;break;}
  }
  if(lit){int packed=cir.getReturnValue();cir.setReturnValue(LightTexture.pack(Math.max(10,LightTexture.block(packed)),LightTexture.sky(packed)));}
 }
}
