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
  h.assertTrue(Math.abs(plan.progress(new RoutePlan.Point(20,10),1,0)-.5)<.0001,"Continuous segment progress");
  h.assertTrue(plan.progress(new RoutePlan.Point(12,10),1,.5)==.5,"Progress never rewinds");
  h.assertTrue(plan.progress(new RoutePlan.Point(30,30),1,.5)==.5,"No jumping to later segment");
  h.assertTrue(plan.progress(new RoutePlan.Point(30,30),3,.5)==2,"Destination completed");
  Vec3 motion=new Vec3(.22,-.04,.07),rotated=motion.yRot(1.7f);
  h.assertTrue(VehicleBodyCollision.resolved(motion,rotated,rotated,-1.7f)==motion,"Near-car motion preserved exactly");
  var landed=VehicleBodyCollision.resolved(motion,rotated,new Vec3(rotated.x,0,rotated.z),-1.7f);
  h.assertTrue(landed.x==motion.x&&landed.z==motion.z&&landed.y==0,"Floor collision does not cancel sprint");
  h.assertTrue(plan.advance(new RoutePlan.Point(30,30),1)==1,"No skipping later point");
  h.assertTrue(plan.nearest(new RoutePlan.Point(20,18),0).distance()>RoutePlan.OFF_ROUTE,"Off-route detection");
  var truck=Skiing.PICKUP_ENTITY.get().create(h.getLevel());h.assertTrue(truck!=null,"Create pickup");
  truck.multimedia.setInstalled(MultimediaState.Feature.DISPLAY,true);truck.multimedia.setInstalled(MultimediaState.Feature.CAMPER,true);
  CompoundTag save=new CompoundTag();truck.multimedia.save(save);
  var clone=Skiing.PICKUP_ENTITY.get().create(h.getLevel());clone.multimedia.load(save);
  h.assertTrue(clone.multimedia.stored(MultimediaState.Feature.CAMPER)&&!clone.multimedia.installed(MultimediaState.Feature.CAMPER)&&clone.multimedia.installed(MultimediaState.Feature.DISPLAY),"Attachment persistence");
  Vec3 local=new Vec3(4,28,21);truck.setPos(14,32,-14);truck.setYRot(127);h.assertTrue(ModuleCollision.local(truck,ModuleCollision.world(truck,local)).distanceTo(local)<.0001,"Vehicle-relative pose round trip");
  h.succeed();
 }
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void physicalDisplayAndTentEntry(GameTestHelper h){
  for(boolean pickup:new boolean[]{true,false}){
   var center=DisplayGeometry.center(!pickup);var n=DisplayGeometry.normal();
   h.assertTrue(Math.abs(center.x)<.00001,"Centered V4 screen");
   h.assertTrue(n.y>.30&&n.z>.95,"V4 upward tilt");
   var a=center.add(n.scale(4));var b=center.subtract(n.scale(4));
   h.assertTrue(Double.isFinite(DisplayGeometry.distance(!pickup,a,b)),"Actual V4 screen selectable");
   h.assertTrue(!Double.isFinite(DisplayGeometry.distance(!pickup,a.add(10,0,0),b.add(10,0,0))),"No stale display target");
   var entry=TentAccess.of(pickup);
   h.assertTrue(entry.fits(.6,1.8),"Standing player fits doorway");
   Vec3 feet=new Vec3(entry.edge()+4,entry.floor()-2,entry.center()+1);
   h.assertTrue(entry.near(feet,4.8),"Top rung stays climbable");
   Vec3 step=entry.assist(feet,new Vec3(-.12,-.08,0),4.8,true);
   h.assertTrue(step.y>0&&step.z<0,"Climb and align with doorway");
   h.assertTrue(!entry.near(new Vec3(entry.edge()+4,entry.floor()+8,entry.center()),4.8),"No invisible ladder above tent");
   var closed=pickup?ModuleGeometry.PICKUP_TENT_SOLID:ModuleGeometry.JEEP_TENT_SOLID;
   var open=pickup?ModuleGeometry.PICKUP_TENT_OPEN_SOLID:ModuleGeometry.JEEP_TENT_OPEN_SOLID;
   h.assertTrue(closed.stream().anyMatch(p->p.group().equals("tent_entry_door"))&&!open.stream().anyMatch(p->p.group().equals("tent_entry_door")),"Open flap removes actual door volume");
   h.assertTrue(open.stream().anyMatch(p->p.group().equals("tent_ladder")),"Real ladder rungs solid");
  }
  var truck=Skiing.PICKUP_ENTITY.get().create(h.getLevel());h.assertTrue(truck!=null,"Create pickup");
  Vec3 original=BeaconMount.position(truck);truck.multimedia.setInstalled(MultimediaState.Feature.ROOF_TENT,true);
  h.assertTrue(BeaconMount.position(truck).equals(original),"Dormant roof tent keeps original beacon");
  truck.multimedia.setInstalled(MultimediaState.Feature.ROOF_TENT,false);truck.multimedia.setInstalled(MultimediaState.Feature.CAMPER,true);
  h.assertTrue(BeaconMount.position(truck).equals(original)&&ModuleCollision.parts(truck).isEmpty(),"Dormant camper has no physical geometry");
  truck.multimedia.setInstalled(MultimediaState.Feature.CAMPER,false);h.assertTrue(BeaconMount.position(truck).equals(original),"Removing module restores original beacon");
  h.succeed();
 }
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void cabinDisplayPower(GameTestHelper h){
  for(var car:List.of(Skiing.PICKUP_ENTITY.get().create(h.getLevel()),Skiing.VINTAGE_ENTITY.get().create(h.getLevel()))){
   var s=MultimediaState.of(car);h.assertTrue(s!=null,"Create cabin");
   var driver=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ScreenDriver"));
   var passenger=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ScreenPassenger"));
   s.setInstalled(MultimediaState.Feature.DISPLAY,true);
   h.assertTrue(!s.displayPowered(),"Empty cabin stays dark");
   h.assertTrue(driver.startRiding(car,true)&&s.displayPowered(),"Driver powers display");
   var saved=new CompoundTag();s.save(saved);var data=saved.getCompound("Multimedia");data.putInt("Page",MultimediaState.Page.GPS.ordinal());saved.put("Multimedia",data);s.load(saved);
   h.assertTrue(passenger.startRiding(car,true)&&s.displayPowered(),"Passenger also powers display");
   driver.stopRiding();h.assertTrue(s.displayPowered(),"Passenger keeps display on");
   passenger.stopRiding();h.assertTrue(!s.displayPowered()&&s.page()==MultimediaState.Page.GPS,"Last passenger out, screen off, page preserved");
   h.assertTrue(driver.startRiding(car,true)&&s.displayPowered()&&s.page()==MultimediaState.Page.GPS,"Re-entry restores prior page");
   s.setInstalled(MultimediaState.Feature.DISPLAY,false);h.assertTrue(!s.displayPowered(),"Detached display stays off");
   driver.stopRiding();car.discard();
  }
  h.succeed();
 }
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void shelterAndChanger(GameTestHelper h){
  var truck=Skiing.PICKUP_ENTITY.get().create(h.getLevel());var s=truck.multimedia;
  s.setInstalled(MultimediaState.Feature.ROOF_TENT,true);s.setAttachmentColor(MultimediaState.Feature.ROOF_TENT,net.minecraft.world.item.DyeColor.ORANGE.getId());
  h.assertTrue(s.attachmentItem(MultimediaState.Feature.ROOF_TENT).getItem() instanceof ExpeditionAttachment a&&a.color==net.minecraft.world.item.DyeColor.ORANGE.getId(),"Independent tent dye");
  var bounds=TentAccess.of(true);var q=new Vec3(0,bounds.floor()/16+.1,-.4);var d=ModuleCollision.confineTent(truck,q,new Vec3(0,0,-1),.3,1.8,false);
  h.assertTrue(q.z+d.z>=-9.25/16+.3-1e-6,"Thin wall remains solid");
  h.assertTrue(!s.modules.get(ModuleInventory.Compartment.SKI_RACK).canPlaceItem(0,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE)),"Rack rejects unrelated items");
  var player=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"ChangerTest"));player.startRiding(truck,true);
  player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MUSIC_DISC_13));truck.cabin.clickRadio(player);
  player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MUSIC_DISC_CAT));truck.cabin.clickRadio(player);
  h.assertTrue(truck.cabin.discCount()==1&&player.getMainHandItem().is(net.minecraft.world.item.Items.MUSIC_DISC_CAT),"Without display only one CD");
  h.assertTrue(!truck.cabin.radioPowered(),"Ignition off keeps radio silent");
  s.setInstalled(MultimediaState.Feature.DISPLAY,true);truck.cabin.clickRadio(player);
  h.assertTrue(truck.cabin.discCount()==2&&truck.cabin.changeDisc(1)&&truck.cabin.disc().is(net.minecraft.world.item.Items.MUSIC_DISC_CAT),"Changer next disc");
  h.assertTrue(truck.cabin.playback(false)&&!truck.cabin.wantsPlayback(),"Stop persists");
  h.assertTrue(truck.cabin.playback(true)&&truck.cabin.wantsPlayback(),"Play resumes");
  var saved=new CompoundTag();s.save(saved);truck.cabin.save(saved);var clone=Skiing.PICKUP_ENTITY.get().create(h.getLevel());clone.multimedia.load(saved);clone.cabin.load(saved);
  h.assertTrue(clone.cabin.discCount()==2&&clone.cabin.discIndex()==1&&clone.multimedia.attachmentColor(MultimediaState.Feature.ROOF_TENT)==net.minecraft.world.item.DyeColor.ORANGE.getId(),"Changer and color persist");
  h.assertTrue(truck.cabin.ejectDisc(player)&&player.getMainHandItem().is(net.minecraft.world.item.Items.MUSIC_DISC_CAT)&&truck.cabin.discCount()==1,"Eject returns selected disc directly");
  player.stopRiding();truck.discard();clone.discard();h.succeed();
 }
}
