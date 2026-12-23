package com.daldon.skiing;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.biome.Biome;
public final class VehicleGrime {
 private VehicleGrime(){}
 public static int update(Entity e,int packed,boolean snow,Block ground,float speed){
  int s=packed&255,m=packed>>8&255,h=packed>>16&255;
  boolean moving=speed>.055f,falling=e.level().isRaining()&&e.level().canSeeSky(e.blockPosition().above(3))&&e.level().getBiome(e.blockPosition()).value().getPrecipitationAt(e.blockPosition())==Biome.Precipitation.SNOW;
  boolean dirt=ground==Blocks.MUD||ground==Blocks.DIRT||ground==Blocks.COARSE_DIRT||ground==Blocks.ROOTED_DIRT||ground==Blocks.GRASS_BLOCK||ground==Blocks.PODZOL||ground==Blocks.DIRT_PATH;
  s=clamp(s+(moving&&snow?5:moving? -3:-1));m=clamp(m+(moving&&dirt?4:moving&&snow?-3:-1));
  h=clamp(h+(falling&&e.level().getRainLevel(1)>.55f?(moving?1:3):moving?-3:-1));
  return s|(m<<8)|(h<<16);
 }
 private static int clamp(int x){return Math.max(0,Math.min(100,x));}
}
