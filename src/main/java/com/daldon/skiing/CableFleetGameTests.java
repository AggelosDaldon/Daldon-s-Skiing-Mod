package com.daldon.skiing;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Route placement, save data and native shader geometry share the same loop. */
@GameTestHolder(Skiing.ID)
@PrefixGameTestTemplate(false)
public final class CableFleetGameTests {
 @GameTest(template="compat_empty",timeoutTicks=200)
 public static void fiveCabinsOnOneCable(GameTestHelper h){
  var level=h.getLevel();BlockPos test=h.absolutePos(BlockPos.ZERO);
  // The Forge test world may be generated with natural terrain above its templates.
  // Place the test route high above ordinary terrain, not inside the ground.
  BlockPos origin=new BlockPos(test.getX(),level.getMaxBuildHeight()-24,test.getZ());
  var nodes=List.of(new CableRoute.Node(origin,true),new CableRoute.Node(origin.offset(35,0,0),false),new CableRoute.Node(origin.offset(80,0,10),true));
  var data=CableRoute.get(level);var line=new CableRoute.Line(UUID.randomUUID(),nodes);data.add(line);
  try{
   h.assertTrue(CableService.spawn(level,line,0),"First station");
   h.assertTrue(line.canPlace(1,0),"Support passes spacing check");
   CableService.loadFootprint(level,line.floorAt(1,0));
   h.assertTrue(CableService.clear(level,line.floorAt(1,0)),"Support cabin corridor clear at "+line.floorAt(1,0));
   h.assertTrue(CableService.spawn(level,line,1),"Support without configured stop");
   h.assertTrue(line.cars.get(1).parked&&line.cars.get(1).motion.door==0,"Parked support cabin keeps door closed");
   h.assertTrue(CableService.spawnAt(level,line,1,.45),"Mid-span location");
   h.assertTrue(!CableService.spawnAt(level,line,1,.45),"Cannot overlap cabin");
   h.assertTrue(CableService.spawnSpaced(level,line)&&CableService.spawnSpaced(level,line),"Two automatically spaced cabins");
   h.assertTrue(line.cars.size()==5,"Five cabins on a single route");
   for(var a:line.cars)for(var b:line.cars)if(a!=b){
    double gap=Math.abs(line.offset(a)-line.offset(b));
    h.assertTrue(Math.min(gap,line.loopLength()-gap)>=CableRoute.MIN_CABIN_GAP-1e-6,"Safe circular spacing");
   }
   var parked=line.cars.get(1);var at=line.position(parked);CableService.advance(level,line,parked);
   h.assertTrue(line.position(parked).equals(at)&&parked.motion.door==0,"Does not drift while shut down");
   var saved=data.save(new net.minecraft.nbt.CompoundTag());var restored=CableRoute.load(saved).find(line.id);
   h.assertTrue(restored!=null&&restored.cars.size()==5&&restored.cars.get(1).parked,"Fleet persists");
   h.assertTrue(restored.position(restored.cars.get(2)).distanceTo(line.position(line.cars.get(2)))<.00001,"Midspan placement persists");
   CableService.start(level,line);
   h.assertTrue(!parked.parked&&!parked.motion.stopped&&parked.motion.door==0,"Start releases parked cabin");
   CableService.advance(level,line,parked);
   h.assertTrue(line.position(parked).distanceTo(at)>0,"Support cabin circulates");
  }finally{CableService.remove(level,line.id);}
  h.succeed();
 }
 @GameTest(template="compat_empty",timeoutTicks=40)
 public static void cableGeometryMatchesMotion(GameTestHelper h){
  var nodes=List.of(new CableRoute.Node(new BlockPos(0,90,0),true),new CableRoute.Node(new BlockPos(37,103,7),false),new CableRoute.Node(new BlockPos(65,108,28),true));
  var path=CableRoute.path(nodes);var spans=new ArrayList<CableVisualData.Span>();
  for(int i=0;i<nodes.size();i++)spans.addAll(CableRoute.anchorSpans(i==0?null:nodes.get(i-1).pos(),nodes.get(i).pos(),i+1<nodes.size()?nodes.get(i+1).pos():null,i+2<nodes.size()?nodes.get(i+2).pos():null));
  var cable=spans.stream().filter(s->s.kind()==0).toList();
  h.assertTrue(cable.size()==path.size(),"Complete double-lane cable, including turns");
  for(int i=0;i<path.size();i++){
   var a=path.get(i).anchor();var b=path.get((i+1)%path.size()).anchor();
   h.assertTrue(cable.stream().anyMatch(s->s.a().distanceToSqr(a)<1e-12&&s.b().distanceToSqr(b)<1e-12),"Rendered cable follows every motion segment");
  }
  h.succeed();
 }
}
