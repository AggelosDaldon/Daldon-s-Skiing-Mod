package com.daldon.skiing;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID)
public final class WinterSafety {
 @SubscribeEvent public static void fall(LivingHurtEvent e){if(e.getSource().is(DamageTypes.FALL)&&(e.getEntity().getVehicle() instanceof SnowmobileEntity||e.getEntity().getVehicle() instanceof AlpineEntity))e.setCanceled(true);}
}
