package com.daldon.skiing.test;
import com.daldon.skiing.*;
import com.daldon.skiing.multimedia.*;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import java.util.List;
@GameTestHolder(Skiing.ID)
@PrefixGameTestTemplate(false)
public final class ExpeditionGameTests{
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void routeAndPersistentState(GameTestHelper h){
  String dim=h.getLevel().dimension().location().toString();
  RoutePlan plan=new RoutePlan("Winter pass",dim,List.of(new RoutePlan.Point(10,10),new RoutePlan.Point(30,10),new RoutePlan.Point(30,30)));
  h.assertTrue(plan.equals(RoutePlan.read(plan.save())),"Route round trip");
  h.assertTrue(plan.advance(new RoutePlan.Point(10,10),0)==1,"First point consumed");
  h.assertTrue(plan.advance(new RoutePlan.Point(30,30),1)==1,"No skipping later point");
  h.assertTrue(plan.nearest(new RoutePlan.Point(20,18),0).distance()>RoutePlan.OFF_ROUTE,"Off-route detection");
  var truck=Skiing.PICKUP_ENTITY.get().create(h.getLevel());h.assertTrue(truck!=null,"Create pickup");
  truck.multimedia.setInstalled(MultimediaState.Feature.DISPLAY,true);truck.multimedia.setInstalled(MultimediaState.Feature.CAMPER,true);
  CompoundTag save=new CompoundTag();truck.multimedia.save(save);
  var clone=Skiing.PICKUP_ENTITY.get().create(h.getLevel());clone.multimedia.load(save);
  h.assertTrue(clone.multimedia.installed(MultimediaState.Feature.CAMPER)&&clone.multimedia.installed(MultimediaState.Feature.DISPLAY),"Attachment persistence");
  Vec3 local=new Vec3(4,28,21);truck.setPos(14,32,-14);truck.setYRot(127);h.assertTrue(ModuleCollision.local(truck,ModuleCollision.world(truck,local)).distanceTo(local)<.0001,"Vehicle-relative pose round trip");
  h.succeed();
 }
}
