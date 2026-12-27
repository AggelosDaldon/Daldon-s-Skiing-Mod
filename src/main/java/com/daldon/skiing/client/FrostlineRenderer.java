package com.daldon.skiing.client;
import com.daldon.skiing.FrostlineEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

public final class FrostlineRenderer extends EntityRenderer<FrostlineEntity>{
 public FrostlineRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.6f;}
 @Override public ResourceLocation getTextureLocation(FrostlineEntity e){return ExpeditionMesh.texture(e.color()<0?"frostline_atlas":"frostline_dye_"+DyeColor.byId(e.color()).getName());}
 @Override public void render(FrostlineEntity e,float yaw,float part,PoseStack pose,MultiBufferSource buffers,int light){
  var tex=getTextureLocation(e);pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));
  for(var g:ExpeditionMesh.groups("frostline")){
   String n=g.name();if(n.startsWith("hopper_fill_stage_"))continue;
   pose.pushPose();
   if(n.equals("plow_yaw")){pose.translate(0,13.5/16.,45/16.);pose.mulPose(Axis.XP.rotationDegrees(-16*e.plow(part)));pose.translate(0,-13.5/16.,-45/16.);}
   pose.translate(g.x(),g.y(),g.z());
   if(n.equals("plow_lift"))pose.mulPose(Axis.XP.rotationDegrees(-16*e.plow(part)));
   if(n.equals("door_left"))pose.mulPose(Axis.YP.rotationDegrees(-70*e.door(FrostlineEntity.LEFT,part)));
   if(n.equals("door_right"))pose.mulPose(Axis.YP.rotationDegrees(70*e.door(FrostlineEntity.RIGHT,part)));
   if(n.startsWith("wheel_")){if(n.startsWith("wheel_1_"))pose.mulPose(Axis.YP.rotationDegrees(-22*e.steer()));pose.mulPose(Axis.XP.rotation(e.wheel(part)));}
   if(n.equals("steering_wheel"))pose.mulPose(Axis.ZP.rotationDegrees(-62*e.steer()));
   if(n.startsWith("dash_switch_")){int index=n.charAt(n.length()-1)-'1';if(index>=0&&index<4)pose.mulPose(Axis.XP.rotationDegrees(e.flag(new int[]{FrostlineEntity.HEAD,FrostlineEntity.BEACON,FrostlineEntity.ROOF,FrostlineEntity.PLOW}[index])?18:-18));}
   if(n.equals("gear_lever"))pose.mulPose(Axis.XP.rotationDegrees(e.engine()?(e.reversing()?-13:12):0));
   if(n.startsWith("beacon_rotor")&&e.flag(FrostlineEntity.BEACON))pose.mulPose(Axis.YP.rotationDegrees((e.tickCount+part)*24));
   boolean lit=(n.equals("headlights")||n.equals("front_markers")||n.equals("taillights"))&&e.flag(FrostlineEntity.HEAD)||n.equals("roof_lights")&&e.flag(FrostlineEntity.ROOF)||n.startsWith("beacon_")&&e.flag(FrostlineEntity.BEACON)||n.equals("reverse_lights")&&e.reversing();
   int l=lit?LightTexture.FULL_BRIGHT:light;
   if(g.material()==2)ExpeditionMesh.glass(g,pose,tex,l);
   else ExpeditionMesh.draw(g,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(tex)),l,0xffffff);
   pose.popPose();
  }
  pose.popPose();super.render(e,yaw,part,pose,buffers,light);
 }
}
