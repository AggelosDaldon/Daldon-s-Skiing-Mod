package com.daldon.skiing;
/** Independent gameplay rules covered by the plain-Java build tests. */
public final class PickupRules {
 private PickupRules(){}
 public static final float MAX_STEP_UP=1.5f;
 public static boolean canStep(double height){return Double.isFinite(height)&&height>=0&&height<=MAX_STEP_UP+1e-6;}
 public static float cameraYawDelta(float from,float to){float d=(to-from)%360f;return d>=180f?d-360f:d< -180f?d+360f:d;}
 public static int cargoStage(int usedSlots){return usedSlots<=0?0:usedSlots<=54?1:usedSlots<=108?2:3;}
 public static int autoCloseMask(boolean seated,boolean driving){return driving?7:seated?4:0;}
 public static TerrainPose.Pose suspension(TerrainPose.Pose raw){return new TerrainPose.Pose(TerrainPose.clamp(raw.pitch()*.55f,-8f,13f),TerrainPose.clamp(raw.roll()*.50f,-9f,9f),raw.height());}
}
