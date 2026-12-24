package com.daldon.skiing.mixin;
import com.daldon.skiing.multimedia.ModuleCollision;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public abstract class ModuleLadderMixin {
 @Inject(method="onClimbable",at=@At("HEAD"),cancellable=true)
 private void skiing$moduleLadder(CallbackInfoReturnable<Boolean> ci){if((Object)this instanceof Player p&&ModuleCollision.climb(p))ci.setReturnValue(true);}
}
