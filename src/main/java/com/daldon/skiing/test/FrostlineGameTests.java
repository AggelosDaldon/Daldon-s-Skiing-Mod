package com.daldon.skiing.test;
import com.daldon.skiing.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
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
  h.assertTrue(truck!=null&&Skiing.FROSTLINE_COLORS.size()==16,"Legacy dye IDs remain registered for existing saves");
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
  truck.setColor(DyeColor.BLUE.getId());CompoundTag n=truck.saveWithoutId(new CompoundTag());n.putInt("Color",DyeColor.BLUE.getId());var restored=Skiing.FROSTLINE_ENTITY.get().create(level);restored.load(n);h.assertTrue(restored.color()==-1&&truck.color()==-1,"Legacy dyed trucks normalize to original orange");h.assertTrue(restored.getPickResult().is(Skiing.FROSTLINE.get()),"Pick and drop use canonical orange item");var offers=new VendorMenu(0,fake.getInventory(),origin,VendorBlock.Kind.VEHICLE).offers;h.assertTrue(offers.stream().filter(o->o.item() instanceof FrostlineItem).count()==1&&offers.stream().anyMatch(o->o.item()==Skiing.FROSTLINE.get()),"Only orange Frostline sold");truck.discard();restored.discard();h.succeed();
 }

 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void raisedTerrainStep(GameTestHelper h){
  var level=h.getLevel();var truck=Skiing.FROSTLINE_ENTITY.get().create(level);BlockPos origin=h.absolutePos(BlockPos.ZERO).above(24);
  truck.setPos(origin.getX()+.5,origin.getY(),origin.getZ()+.5);truck.setYRot(0);
  var fake=net.minecraftforge.common.util.FakePlayerFactory.get(level,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"FrostlineTerrain"));
  fake.setPos(truck.getX()+2,truck.getY(),truck.getZ());truck.interactPart(fake,FrostlineEntity.SWITCH_FIRST+3);
  Map<BlockPos,BlockState> old=new HashMap<>();
  try{
   // GameTest worlds can have generated terrain and neighboring test structures.
   // Isolate a collision fixture in the air so only our floor and ledge exist.
   for(int x=-4;x<=4;x++)for(int z=-4;z<=6;z++)for(int y=0;y<=6;y++){
    BlockPos p=origin.offset(x,y,z);old.put(p,level.getBlockState(p));if(!level.getBlockState(p).isAir())level.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
   }
   for(int x=-3;x<=3;x++)for(int z=-2;z<=5;z++){BlockPos p=origin.offset(x,-1,z);old.putIfAbsent(p,level.getBlockState(p));level.setBlockAndUpdate(p,Blocks.STONE.defaultBlockState());}
   for(int x=-3;x<=3;x++)for(int z=2;z<=5;z++){
    BlockPos p=origin.offset(x,0,z);old.putIfAbsent(p,level.getBlockState(p));level.setBlockAndUpdate(p,Blocks.STONE.defaultBlockState());
    BlockPos snow=p.above();old.putIfAbsent(snow,level.getBlockState(snow));level.setBlockAndUpdate(snow,Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS,6));
   }
   h.assertTrue(truck.maxUpStep()>PickupRules.MAX_STEP_UP,"Snowplow can climb higher than passenger cars");
   h.assertTrue(level.getBlockState(origin.offset(0,1,3)).is(Blocks.SNOW)&&level.getBlockState(origin.offset(0,2,3)).isAir(),"Isolated test ledge has snow and no ceiling");
   h.assertTrue(!truck.terrainBlocked(0,.35),"Lowered blade and nose allow a block topped with snow (position "+truck.position()+", origin "+origin+")");
   BlockPos wall=origin.offset(0,2,4);old.putIfAbsent(wall,level.getBlockState(wall));level.setBlockAndUpdate(wall,Blocks.STONE.defaultBlockState());
   h.assertTrue(truck.terrainBlocked(0,.35),"Tall solid obstacle is still blocked");level.setBlockAndUpdate(wall,Blocks.AIR.defaultBlockState());
   truck.setOnGround(true);double z=truck.getZ();
   truck.move(MoverType.SELF,new Vec3(0,-.10,.35));
   h.assertTrue(truck.getY()>=origin.getY()+1.60&&truck.getZ()>z+.20,"Vanilla collision solver actually climbs a block plus six snow layers, not just a raised limit (position "+truck.position()+", origin "+origin+")");
  }finally{truck.discard();for(var entry:old.entrySet().stream().sorted(Comparator.comparingInt(e->e.getKey().getY())).toList())level.setBlockAndUpdate(entry.getKey(),entry.getValue());}
  h.succeed();
 }
}
