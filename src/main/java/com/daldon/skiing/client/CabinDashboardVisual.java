package com.daldon.skiing.client;
import com.daldon.skiing.VehicleCabin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;

/** Existing dash geometry stays intact. A dark inner pocket and a tiny CD
 * indicator are rendered at the real model locations, not as floating UI. */
final class CabinDashboardVisual {
 private static ExpeditionMesh.Group face(String name,float x0,float x1,float y0,float y1,float z){
  float[] v={x0,y0,z,0,0,-1,0,1,x0,y1,z,0,0,-1,0,0,x1,y1,z,0,0,-1,1,0,x1,y0,z,0,0,-1,1,1};
  return new ExpeditionMesh.Group(name,0,0,0,0,v);
 }
 private static final ExpeditionMesh.Group P_POCKET=face("pocket",-.730f,-.236f,1.158f,1.279f,.514f);
 private static final ExpeditionMesh.Group J_POCKET=face("pocket",-.652f,-.220f,1.174f,1.279f,.436f);
 private static final ExpeditionMesh.Group P_LED=face("cd_led",-.102f,-.067f,1.264f,1.280f,.498f);
 private static final ExpeditionMesh.Group J_LED=face("cd_led",-.091f,-.060f,1.207f,1.223f,.420f);
 static void draw(VehicleCabin cabin,boolean jeep,PoseStack pose,MultiBufferSource buffers,int light,float part){
  var consumer=buffers.getBuffer(RenderType.entityCutoutNoCull(ExpeditionMesh.texture("white")));
  if(cabin.gloveAngle(part)>.08f)ExpeditionMesh.draw(jeep?J_POCKET:P_POCKET,pose,consumer,light,0x15191d);
  if(!cabin.disc().isEmpty())ExpeditionMesh.draw(jeep?J_LED:P_LED,pose,consumer,LightTexture.FULL_BRIGHT,0x65bd75);
 }
}
