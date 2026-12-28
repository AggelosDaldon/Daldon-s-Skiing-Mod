package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.daldon.skiing.multimedia.BeaconMount;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.world.entity.Entity;
/** Single shared amber beacon optic, rotor and directional flash. */
public final class BeaconVisual {
 private BeaconVisual(){}
 /** Shared pulse and strobe used by all amber beacons, including the two
  * compact Frostline heads that keep their supplied individual meshes. */
 public static float flash(float angle,float view,float ticks){
  float pulse=(float)Math.pow(.5+.5*Math.cos(angle-view),5);
  float strobe=(float)Math.pow(.5+.5*Math.sin(ticks*.76),4);
  return Math.max(pulse,.72f*strobe);
 }
 public static void draw(PoseStack pose,MultiBufferSource buffers,int light,Entity entity,boolean on,float part,boolean preview,float yaw){
  pose.pushPose();var pos=BeaconMount.position(entity);pose.translate(pos.x,pos.y,pos.z);
  var tex=ExpeditionMesh.texture("beacon_legacy_atlas");var glowTex=ExpeditionMesh.texture("beacon_legacy_glow");
  float angle=entity instanceof VintageEntity j?j.beaconAngle(part):entity instanceof PickupEntity p?p.beaconAngle(part):(entity.tickCount+part)*.38f;
  var camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(entity.position());
  float view=preview?(float)Math.toRadians(yaw):(float)(Math.atan2(-camera.x,camera.z)-Math.toRadians(entity.getYRot()));
  float flash=flash(angle,view,entity.tickCount+part);
  for(var group:ExpeditionMesh.groups("beacon_legacy")){
   String n=group.name();pose.pushPose();pose.translate(group.x(),group.y(),group.z());
   if(n.equals("beacon_rotor")&&on)pose.mulPose(Axis.YP.rotation(angle));
   boolean lens=n.equals("beacon_lens"),rotor=n.equals("beacon_rotor");
   int glow=on?(rotor?15:lens?3+(int)(flash*12):0):lens?2:0;
   int lit=LightTexture.pack(Math.max(LightTexture.block(light),glow),LightTexture.sky(light));
   int shade=lens&&on?((int)(115+140*flash)<<16)|((int)(110+145*flash)<<8)|(int)(90+165*flash):0xffffff;
   ExpeditionMesh.draw(group,pose,buffers.getBuffer(lens?RenderType.entityTranslucent(tex):RenderType.entityCutoutNoCull(tex)),lit,shade);
   if(lens&&on){
    int g=(int)(18+237*flash),b=(int)(12+198*flash);
    ExpeditionMesh.draw(group,pose,buffers.getBuffer(RenderType.eyes(glowTex)),LightTexture.FULL_BRIGHT,(g<<16)|(g<<8)|b,.0016f,group.vertices().length/32);
   }
   pose.popPose();
  }
  pose.popPose();
 }
}
