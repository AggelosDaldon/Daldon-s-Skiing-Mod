package com.daldon.skiing.client;
import com.daldon.skiing.FrostlineEntity;
import com.daldon.skiing.FrostlineGeometry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

public final class FrostlineRenderer extends EntityRenderer<FrostlineEntity>{
 public FrostlineRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.5f;}
 @Override public ResourceLocation getTextureLocation(FrostlineEntity e){return ExpeditionMesh.texture(e.color()<0?"frostline_atlas":"frostline_dye_"+DyeColor.byId(e.color()).getName());}
 @Override public void render(FrostlineEntity e,float yaw,float part,PoseStack pose,MultiBufferSource buffers,int light){
  var tex=getTextureLocation(e);pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));
  var cam=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(e.position());
  float view=(float)(Math.atan2(-cam.x,cam.z)-Math.toRadians(yaw));
  for(var g:ExpeditionMesh.groups("frostline")){
   String n=g.name();if(n.startsWith("hopper_fill_stage_"))continue;
   pose.pushPose();
   if(n.equals("plow_yaw")){var pivot=FrostlineGeometry.LIFT_PIVOT;pose.translate(pivot.x,pivot.y,pivot.z);pose.mulPose(Axis.XP.rotationDegrees(-16*e.plow(part)));pose.translate(-pivot.x,-pivot.y,-pivot.z);}
   pose.translate(g.x(),g.y(),g.z());
   if(n.equals("plow_lift"))pose.mulPose(Axis.XP.rotationDegrees(-16*e.plow(part)));
   if(n.equals("door_left"))pose.mulPose(Axis.YP.rotationDegrees(-70*e.door(FrostlineEntity.LEFT,part)));
   if(n.equals("door_right"))pose.mulPose(Axis.YP.rotationDegrees(70*e.door(FrostlineEntity.RIGHT,part)));
   if(n.startsWith("wheel_")){if(n.startsWith("wheel_1_"))pose.mulPose(Axis.YP.rotationDegrees(-22*e.steer()));pose.mulPose(Axis.XP.rotation(e.wheel(part)));}
   if(n.equals("steering_wheel"))pose.mulPose(Axis.ZP.rotation(-e.steer()*.55f));
   if(n.startsWith("dash_switch_")){int index=n.charAt(n.length()-1)-'1';if(index>=0&&index<4)pose.mulPose(Axis.XP.rotationDegrees(-10*e.switchPosition(index,part)));}
   if(n.equals("ignition_key"))pose.mulPose(Axis.ZP.rotationDegrees(-65*e.ignition(part)));
   if(n.equals("gear_lever"))pose.mulPose(Axis.XP.rotationDegrees(e.engine()?(e.reversing()?-13:e.driveGear()==1?12:0):0));
   if(n.equals("hopper_lid"))pose.mulPose(Axis.ZP.rotationDegrees(-80*e.hopper(part)));
   boolean lens=n.startsWith("beacon_lens_"),rotor=n.startsWith("beacon_rotor_"),enabled=e.flag(FrostlineEntity.BEACON);
   if(lens||rotor){
    float angle=e.beaconAngle(part)+(n.endsWith("_-1")?0:(float)Math.PI);
    float flash=enabled?BeaconVisual.flash(angle,view,e.tickCount+part):0;
    if(rotor&&enabled)pose.mulPose(Axis.YP.rotation(angle));
    int glow=enabled?(rotor?5+(int)(flash*10):3+(int)(flash*12)):lens?2:0;
    int lit=LightTexture.pack(Math.max(LightTexture.block(light),glow),LightTexture.sky(light));
    int shade=enabled?((int)(115+140*flash)<<16)|((int)(110+145*flash)<<8)|(int)(90+165*flash):0xffffff;
    ExpeditionMesh.draw(g,pose,buffers.getBuffer(lens?RenderType.entityTranslucent(tex):RenderType.entityCutoutNoCull(tex)),lit,shade);
    if(enabled){
     int r=(int)(18+237*flash),b=(int)(12+198*flash);
     var glowTex=ExpeditionMesh.texture(lens?"frostline_beacon_lens_emissive":"frostline_beacons_emissive");
     ExpeditionMesh.draw(g,pose,buffers.getBuffer(RenderType.eyes(glowTex)),LightTexture.FULL_BRIGHT,(r<<16)|(r<<8)|b,.0016f,g.vertices().length/32);
    }
    pose.popPose();continue;
   }
   String emissive=null;
   if(e.flag(FrostlineEntity.HEAD)){if(n.equals("headlights"))emissive="headlights";else if(n.equals("front_markers"))emissive="markers";}
   if(n.equals("roof_lights")&&e.flag(FrostlineEntity.ROOF))emissive="roof_lights";
   if(n.equals("taillights")&&(e.flag(FrostlineEntity.HEAD)||e.brake())||n.equals("reverse_lights")&&e.reversing())emissive="rear_lights";
   if(g.material()==2)ExpeditionMesh.glass(g,pose,tex,light);
   else {
    ExpeditionMesh.draw(g,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(tex)),emissive!=null?LightTexture.FULL_BRIGHT:light,0xffffff);
    if(emissive!=null)ExpeditionMesh.draw(g,pose,buffers.getBuffer(RenderType.eyes(ExpeditionMesh.texture("frostline_"+emissive+"_emissive"))),LightTexture.FULL_BRIGHT,0xffffff,.0008f,g.vertices().length/32);
   }
   if(n.equals("steering_wheel"))HornButtonVisual.draw(false,pose,buffers,light);
   pose.popPose();
  }
  pose.popPose();super.render(e,yaw,part,pose,buffers,light);
 }
}
