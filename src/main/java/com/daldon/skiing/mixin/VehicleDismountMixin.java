package com.daldon.skiing.mixin;

import com.daldon.skiing.VehicleCabin;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gate only the normal sneaking dismount. Death, vehicle removal and emergency
 * ejection still use vanilla stopRiding and are never trapped in the vehicle. */
@Mixin(Player.class)
public abstract class VehicleDismountMixin {
 @Inject(method="wantsToStopRiding",at=@At("HEAD"),cancellable=true)
 private void skiing$doorFirst(CallbackInfoReturnable<Boolean> ci){
  Player p=(Player)(Object)this;
  if(p.getVehicle() instanceof com.daldon.skiing.multimedia.ShelterPassenger a&&p.isAlive()&&p.isShiftKeyDown()&&!a.mayExit()){ci.setReturnValue(false);return;}
  if(p.getVehicle() instanceof com.daldon.skiing.FrostlineEntity f&&p.isAlive()&&p.isShiftKeyDown()&&(Math.abs(f.speed())>.05||!f.flag(f.seat(p)==1?com.daldon.skiing.FrostlineEntity.RIGHT:com.daldon.skiing.FrostlineEntity.LEFT))){if(p.level().isClientSide&&p.tickCount%20==0)p.displayClientMessage(Component.literal("Stop and open your side door before exiting."),true);ci.setReturnValue(false);return;}
  VehicleCabin cabin=VehicleCabin.of(p.getVehicle());
  if(cabin!=null&&p.isAlive()&&p.isShiftKeyDown()&&!cabin.mayExit(p)){
   if(p.level().isClientSide&&p.tickCount%20==0)p.displayClientMessage(Component.literal("Stop and open your side door before exiting."),true);
   ci.setReturnValue(false);
  }
 }
}
