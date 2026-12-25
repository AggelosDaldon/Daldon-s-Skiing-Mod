package com.daldon.skiing.multimedia;
import com.daldon.skiing.Skiing;
import com.daldon.skiing.VehicleWorkshop;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.SleepingLocationCheckEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;
/** Native sleeping pose and sleep percentage on the vehicle's model bed. No temporary bed blocks. */
@Mod.EventBusSubscriber(modid=Skiing.ID)
public final class ModuleSleep {
 private record Sleep(Entity car,boolean tent,BlockPos block,Vec3 position){}
 private static final Map<UUID,Sleep> sleeping=new HashMap<>();
 public static boolean occupied(Entity car){return MultimediaState.SHELTERS_ENABLED&&sleeping.values().stream().anyMatch(x->x.car==car);}
 public static void sleep(ServerPlayer p,Entity car,boolean tent){if(!MultimediaState.SHELTERS_ENABLED||p.isPassenger()||p.isSleeping()||!p.isAlive()||occupied(car)||Math.abs(VehicleWorkshop.speed(car))>.035)return;
  if(!car.level().dimensionType().bedWorks()||(p.level().isDay()&&!p.level().isThundering())){p.displayClientMessage(Component.translatable("block.minecraft.bed.no_sleep"),true);return;}
  Vec3 model=tent?car instanceof com.daldon.skiing.PickupEntity?new Vec3(32.65,44.07,-.5):new Vec3(4.15,48.32,-.05):new Vec3(0,47.8,.8);
  Vec3 pos=ModuleCollision.world(car,model);BlockPos bp=BlockPos.containing(pos);sleeping.put(p.getUUID(),new Sleep(car,tent,bp,pos));p.startSleeping(bp);p.setPos(pos.x,pos.y,pos.z);p.serverLevel().updateSleepingPlayerList();}
 @SubscribeEvent public static void check(SleepingLocationCheckEvent e){if(!(e.getEntity() instanceof ServerPlayer p))return;Sleep s=sleeping.get(p.getUUID());if(s!=null&&!s.car.isRemoved()&&s.car.level()==p.level()&&e.getSleepingLocation().equals(s.block)&&Math.abs(VehicleWorkshop.speed(s.car))<.035)e.setResult(Event.Result.ALLOW);}
 @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p))return;Sleep s=sleeping.get(p.getUUID());if(s==null)return;if(!MultimediaState.SHELTERS_ENABLED||!p.isSleeping()||s.car.isRemoved()||p.level()!=s.car.level()||Math.abs(VehicleWorkshop.speed(s.car))>.035){sleeping.remove(p.getUUID());if(p.isSleeping())p.stopSleeping();return;}p.setPos(s.position.x,s.position.y,s.position.z);p.fallDistance=0;}
 @SubscribeEvent public static void logout(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e){sleeping.remove(e.getEntity().getUUID());}
 private ModuleSleep(){}
}
