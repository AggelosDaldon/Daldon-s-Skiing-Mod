package com.daldon.skiing;
/** Independent gameplay rules covered by the plain-Java build tests. */
public final class PickupRules {
 private PickupRules(){}
 public static int cargoStage(int usedSlots){return usedSlots<=0?0:usedSlots<=54?1:usedSlots<=108?2:3;}
 public static int autoCloseMask(boolean seated,boolean driving){return driving?7:seated?4:0;}
 public static TerrainPose.Pose suspension(TerrainPose.Pose raw){return new TerrainPose.Pose(TerrainPose.clamp(raw.pitch()*.55f,-8f,13f),TerrainPose.clamp(raw.roll()*.50f,-9f,9f),raw.height());}
}
