package com.daldon.skiing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.phys.*;
/** Wheel contact sampling against collision shapes and visible snow layers. */
final class VintageTerrain {
 static final double AXLE=1.15625, WIDTH=.921875;
 record Contact(double height,boolean snow,boolean ground){}
 static Contact contact(VintageEntity e,double side,double forward){
  Vec3 p=e.position().add(new Vec3(side,0,forward).yRot((float)-Math.toRadians(e.getYRot())));
  var level=e.level();double top=Double.NEGATIVE_INFINITY;boolean soft=false;
  int x=net.minecraft.util.Mth.floor(p.x),z=net.minecraft.util.Mth.floor(p.z);
  if(!level.hasChunkAt(BlockPos.containing(p)))return new Contact(-.58,false,false);
  for(int y=net.minecraft.util.Mth.floor(p.y+PickupRules.MAX_STEP_UP);y>=net.minecraft.util.Mth.floor(p.y-1.15);y--){
   BlockPos k=new BlockPos(x,y,z);var state=level.getBlockState(k);
   if(state.hasProperty(SnowLayerBlock.LAYERS)){
    double h=y+state.getValue(SnowLayerBlock.LAYERS)/8d;
    if(PickupRules.canStep(Math.max(0,h-p.y))&&h>top){top=h;soft=true;}
   }
   for(var box:state.getCollisionShape(level,k).toAabbs()){
    AABB b=box.move(k);if(p.x>=b.minX&&p.x<=b.maxX&&p.z>=b.minZ&&p.z<=b.maxZ&&PickupRules.canStep(Math.max(0,b.maxY-p.y))&&b.maxY>top){top=b.maxY;soft=false;}
   }
  }
  return new Contact(Double.isFinite(top)?top-p.y:-.58,soft,Double.isFinite(top));
 }
 static TerrainPose.Pose pose(VintageEntity e){
  Contact fl=contact(e,-WIDTH,AXLE),fr=contact(e,WIDTH,AXLE),rl=contact(e,-WIDTH,-AXLE),rr=contact(e,WIDTH,-AXLE);
  if(!fl.ground&&!fr.ground&&!rl.ground&&!rr.ground)return new TerrainPose.Pose(0,0,0);
  boolean soft=fl.snow||fr.snow||rl.snow||rr.snow;
  var raw=soft?TerrainPose.snowSupport(fl.height,fr.height,rl.height,rr.height,AXLE*2,WIDTH*2,WIDTH*2):TerrainPose.solve(fl.height,fr.height,rl.height,rr.height,AXLE*2,WIDTH*2,WIDTH*2);
  return PickupRules.suspension(raw);
 }
}
