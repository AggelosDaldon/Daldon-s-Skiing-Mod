package com.daldon.skiing;
public final class SnowTerrainTest {
 public static void main(String[] args){
  var raw=TerrainPose.solve(.125,.5,.25,.125,2.1,1.4,.7);
  var soft=TerrainPose.snowSupport(.125,.5,.25,.125,2.1,1.4,.7);
  if(Math.abs(soft.roll())>=Math.abs(raw.roll())||soft.height()<.35)throw new AssertionError("Layer clearance/stability");
  float down=TerrainPose.snowOffset(.4f,64,63.75f,.2f);
  if(down<.5f||down>.65f)throw new AssertionError("Step-down smoothing");
  var steep=TerrainPose.snowSupport(1,1,0,0,2.1,1.4,.7);
  if(steep.pitch()<20)throw new AssertionError("Actual slope must be preserved");
  System.out.println("Snow clearance and suspension tests passed.");
 }
}
