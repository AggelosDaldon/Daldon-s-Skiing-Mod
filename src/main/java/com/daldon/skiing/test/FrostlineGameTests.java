package com.daldon.skiing.test;
import com.daldon.skiing.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;
import java.util.*;
@GameTestHolder(Skiing.ID)
@PrefixGameTestTemplate(false)
public final class FrostlineGameTests {
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void bladeAndReverse(GameTestHelper h){
  FrostlineEntity truck=Skiing.FROSTLINE_ENTITY.get().create(h.getLevel());
  h.assertTrue(truck!=null&&Skiing.FROSTLINE_COLORS.size()==16,"Truck and all 16 dyes are registered");
  BlockPos origin=h.absolutePos(BlockPos.ZERO).above(6);truck.setPos(origin.getX()+.5,origin.getY(),origin.getZ()+.5);truck.setYRot(0);
  Set<BlockPos> targets=truck.snowTargets();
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
