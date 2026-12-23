package com.daldon.skiing;
public final class PickupRulesTest {
 public static void main(String[] args){
  if(PickupRules.cargoStage(0)!=0||PickupRules.cargoStage(1)!=1||PickupRules.cargoStage(54)!=1||PickupRules.cargoStage(55)!=2||PickupRules.cargoStage(108)!=2||PickupRules.cargoStage(109)!=3||PickupRules.cargoStage(162)!=3)throw new AssertionError("Cargo stages");
  if(PickupRules.autoCloseMask(false,false)!=0||PickupRules.autoCloseMask(true,false)!=4||PickupRules.autoCloseMask(true,true)!=7)throw new AssertionError("Door and gate auto-close");
  var pose=PickupRules.suspension(new TerrainPose.Pose(-30,20,.14f));if(pose.pitch()!=-8||pose.roll()!=9||pose.height()!=.14f)throw new AssertionError("Downhill stability");
  if(!PickupRules.canStep(1.5)||PickupRules.canStep(1.625)||PickupRules.canStep(-.1))throw new AssertionError("Step-up ceiling");
  if(PickupRules.cameraYawDelta(179,-179)!=2||PickupRules.cameraYawDelta(-179,179)!=-2||PickupRules.cameraYawDelta(3,5)!=2)throw new AssertionError("Camera yaw wrap");
  System.out.println("Pickup cargo, auto-close and downhill suspension checks passed.");
 }
}
