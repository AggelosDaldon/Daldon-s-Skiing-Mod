package com.daldon.skiing.mixin;

import com.daldon.skiing.client.FlashierVehicleBridge;
import net.minecraft.client.Camera;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Map;
import java.util.UUID;

/** Optional client-only integration; ignored if Flashier Flashlights is absent. */
@Pseudo
@Mixin(targets="com.keerdm.flashlightmod.client.render.FlashlightLightDataManager",remap=false)
public abstract class FlashierVehicleLightMixin {
 @Inject(method="buildFrameLights",at=@At("RETURN"),cancellable=true,require=0,remap=false)
 private static void skiing$advancedVehicleLights(Camera camera,Matrix4f view,Matrix4f projection,float partial,CallbackInfoReturnable<Map<UUID,Object>> cir){
  cir.setReturnValue(FlashierVehicleBridge.merge(cir.getReturnValue(),camera,partial));
 }
}
