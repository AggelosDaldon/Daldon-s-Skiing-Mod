package com.daldon.skiing.test;
import com.daldon.skiing.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;
import java.util.*;
@GameTestHolder(Skiing.ID)
@PrefixGameTestTemplate(false)
public final class FrostlineGameTests {
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void compactCockpit(GameTestHelper h){
  var e=Skiing.FROSTLINE_ENTITY.get().create(h.getLevel());BlockPos origin=h.absolutePos(BlockPos.ZERO).above(5);
  e.setPos(origin.getX()+.5,origin.getY(),origin.getZ()+.5);e.setYRot(0);
  var fake=net.minecraftforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(UUID.randomUUID(),"FrostlineCockpit"));
  fake.setPos(e.getX()+2,e.getY(),e.getZ());int active=0;
  for(int i=0;i<4;i++){double x=FrostlineGeometry.switchX(i);var hit=FrostlinePicking.selectLocal(null,e,new Vec3(x,32,-25.5),new Vec3(x,28,-25.5),3.5,true);
   h.assertTrue(hit!=null&&hit.part()==FrostlineEntity.SWITCH_FIRST+i,"V3 switch "+(i+1)+" has its own target");
   h.assertTrue(e.interactPart(fake,hit.part()),"Switch interaction accepted");active|=FrostlineGeometry.switchFlag(i);
   for(int j=0;j<4;j++)h.assertTrue(e.flag(FrostlineGeometry.switchFlag(j))==((active&FrostlineGeometry.switchFlag(j))!=0),"No crossed switch wiring");}
  for(int i=0;i<4;i++)e.interactPart(fake,FrostlineEntity.SWITCH_FIRST+i);
  var k=FrostlineGeometry.KEY;var key=FrostlinePicking.selectLocal(null,e,k.add(0,0,3),k.add(0,0,-1),3.5,true);
  h.assertTrue(key!=null&&key.part()==FrostlineEntity.IGNITION,"Actual ignition key, not gear lever");
  h.assertTrue(e.interactPart(fake,key.part())&&e.engine()&&e.starting(),"Ignition starts engine");
  h.assertTrue(e.interactPart(fake,key.part())&&!e.engine(),"Ignition shuts down");
  var wheel=FrostlineGeometry.WHEEL;var horn=FrostlinePicking.selectLocal(null,e,wheel.add(0,0,3),wheel.add(0,0,-1),3.5,true);
  h.assertTrue(horn!=null&&horn.part()==FrostlineEntity.HORN,"Actual wheel hub horn");
  h.assertTrue(e.interactPart(fake,FrostlineEntity.HOPPER_LID)&&e.flag(FrostlineEntity.HOPPER_OPEN),"Lid opens independently");
  h.assertTrue(e.interactPart(fake,FrostlineEntity.HOPPER_LID)&&!e.flag(FrostlineEntity.HOPPER_OPEN),"Lid closes");
  h.assertTrue(e.interactPart(fake,FrostlineEntity.LEFT)&&e.flag(FrostlineEntity.LEFT),"Left door opens");
  h.assertTrue(e.interactPart(fake,FrostlineEntity.SEAT_FIRST)&&e.driver()==fake&&e.seat(fake)==0,"Left seat is driver");
  h.assertTrue(e.world(FrostlineGeometry.SEAT_X,FrostlineGeometry.SEAT_Y,FrostlineGeometry.SEAT_Z).x>e.getX(),"Driver is left of forward +Z");
  fake.stopRiding();e.discard();h.succeed();
 }
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void bladeAndReverse(GameTestHelper h){
  FrostlineEntity truck=Skiing.FROSTLINE_ENTITY.get().create(h.getLevel());
  h.assertTrue(truck!=null&&Skiing.FROSTLINE_COLORS.size()==16,"Truck and all 16 dyes are registered");
  BlockPos origin=h.absolutePos(BlockPos.ZERO).above(6);truck.setPos(origin.getX()+.5,origin.getY(),origin.getZ()+.5);truck.setYRot(0);
  Set<BlockPos> targets=truck.snowTargets();
  h.assertTrue(targets.stream().allMatch(p->Math.abs(p.getZ()-origin.getZ())<=4),"Blade footprint matches compact front edge");
  int width=(int)targets.stream().map(BlockPos::getX).distinct().count();h.assertTrue(width>=5&&width<=6,"Blade clears five to six block columns");
  truck.setYRot(90);h.assertTrue(truck.snowTargets().stream().map(BlockPos::getZ).distinct().count()==width,"Blade rotates with the chassis");truck.setYRot(0);
  h.assertTrue(!FrostlineEntity.reverseActive(true,.2f,2),"Braking forward is not reverse");
  h.assertTrue(FrostlineEntity.reverseActive(true,-.1f,2)&&FrostlineEntity.reverseActive(true,0,2),"Reverse warning starts at reverse engagement");
  h.assertTrue(!FrostlineEntity.reverseActive(false,-.1f,2)&&!FrostlineEntity.reverseActive(true,0,0),"No beep when off or idle");
  var level=h.getLevel();var fake=net.minecraftforge.common.util.FakePlayerFactory.get(level,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"FrostlineTest"));
  var row=targets.stream().filter(p->p.getY()==origin.getY()).sorted(Comparator.comparingLong(BlockPos::asLong)).toList();
  BlockPos snow=row.get(0),stone=row.get(1);var oldSnow=level.getBlockState(snow);var oldStone=level.getBlockState(stone);var oldBase=level.getBlockState(snow.below());
  try{level.setBlockAndUpdate(snow.below(),Blocks.STONE.defaultBlockState());level.setBlockAndUpdate(snow,Blocks.SNOW.defaultBlockState());level.setBlockAndUpdate(stone,Blocks.STONE.defaultBlockState());truck.clearSnow(fake);h.assertTrue(level.getBlockState(snow).isAir(),"Snow layer removed");h.assertTrue(level.getBlockState(stone).is(Blocks.STONE),"Solid block preserved");}
  finally{level.setBlockAndUpdate(snow,oldSnow);level.setBlockAndUpdate(stone,oldStone);level.setBlockAndUpdate(snow.below(),oldBase);}
  truck.setColor(DyeColor.ORANGE.getId());CompoundTag n=truck.saveWithoutId(new CompoundTag());var restored=Skiing.FROSTLINE_ENTITY.get().create(level);restored.load(n);h.assertTrue(restored.color()==DyeColor.ORANGE.getId(),"Color survives save/load");truck.discard();restored.discard();h.succeed();
 }
}
