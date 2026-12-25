package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.daldon.skiing.multimedia.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import java.util.Set;
/** The imported user-authored geometry, mounted on the existing car-local pose. */
public final class NordcrestVisual {
 static final Set<String> HIDE_BASE=Set.of("bed_sports_bar","cargo_1","cargo_2","cargo_3","roof_cargo_1","roof_cargo_2","roof_cargo_3","roof_rack","beacon_mount","beacon_lens","beacon_rotor","trailer_chassis","trailer_left_wheel","trailer_right_wheel","trailer_support_foot","trailer_support_mount","trailer_support_shaft","trailer_cargo_1","trailer_cargo_2","trailer_cargo_3");
 private static ResourceLocation dye(String model,int color){return ExpeditionMesh.texture(color<0?model+"_atlas":model+"_dye_"+DyeColor.byId(color).getName());}
 private static void draw(ExpeditionMesh.Group g,PoseStack pose,MultiBufferSource buffers,ResourceLocation tex,int light){if(g.material()==2)ExpeditionMesh.glass(g,pose,tex,light);else ExpeditionMesh.draw(g,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(tex)),light,0xffffff);}
 public static void car(Entity car,boolean jeep,int color,PoseStack pose,MultiBufferSource buffers,int light,float part,float gate,float wheel){MultimediaState s=MultimediaState.of(car);if(s==null)return;String model=jeep?"jeep":"pickup",elect="nord_electronics_"+model;boolean camper=s.installed(MultimediaState.Feature.CAMPER);
  for(var g:ExpeditionMesh.groups(elect)){String n=g.name();if(n.startsWith("multimedia_")&&!s.installed(MultimediaState.Feature.DISPLAY)||n.startsWith("radio_antenna_")&&!s.installed(MultimediaState.Feature.ANTENNA)||n.startsWith("reverse_camera")&&(!s.installed(MultimediaState.Feature.REAR_CAMERA)||camper)||n.startsWith("tent_deploy_button")&&!s.installed(MultimediaState.Feature.ROOF_TENT))continue;pose.pushPose();if(n.startsWith("multimedia_"))displayPose(jeep,pose);if(n.startsWith("reverse_camera")){float px=jeep?-13.25f/16:0,py=jeep?16f/16:16.25f/16,pz=jeep?-27.25f/16:-33.5f/16;pose.translate(px,py,pz);pose.mulPose(jeep?Axis.YP.rotationDegrees(95*gate):Axis.XP.rotationDegrees(-90*gate));pose.translate(-px,-py,-pz);}pose.translate(g.x(),g.y(),g.z());if(n.equals("tent_deploy_button"))pose.translate(0,-.12f/16*s.buttonPress(part),0);draw(g,pose,buffers,ExpeditionMesh.texture(elect+"_atlas"),n.equals("tent_deploy_button")&&s.warningFlash()?LightTexture.FULL_BRIGHT:light);pose.popPose();}
  if(s.installed(MultimediaState.Feature.DISPLAY)){pose.pushPose();displayPose(jeep,pose);screen(car,jeep,pose,buffers);pose.popPose();}
  if(s.installed(MultimediaState.Feature.ROOF_TENT)){String base="nord_tent_"+model,name=base+(s.tentVisual(part)>.02f?(s.flag(MultimediaState.TENT_DOOR)?"_open":"_closed"):"_travel");for(var g:ExpeditionMesh.groups(name)){String n=g.name();if(n.startsWith("tent_beacon_")&&(!n.equals("tent_beacon_pole")||!(car instanceof PickupEntity p)||!p.hasEquipment(PickupEquipment.BEACON)))continue;pose.pushPose();
   float open=s.tentVisual(part);boolean fixed=n.startsWith("tent_beacon_")||n.equals("tent_base")||n.equals("tent_roof_supports");if(!fixed&&open>.02f&&open<.999f){float roof=(jeep?44.64f:40.39f)/16;pose.translate(0,roof,0);pose.scale(Math.max(.12f,open),Math.max(.06f,open),Math.max(.3f,open));pose.translate(0,-roof,0);}
   pose.translate(g.x(),g.y(),g.z());if(n.equals("tent_beacon_rotor")&&car instanceof PickupEntity p&&p.beacon())pose.mulPose(Axis.YP.rotation(p.beaconAngle(part)));
   int lit=light;if(n.equals("tent_light_lens")&&s.flag(MultimediaState.INTERIOR_LIGHT)||n.equals("tent_heater_elements")&&s.flag(MultimediaState.HEATER)||n.startsWith("tent_beacon_lens")&&car instanceof PickupEntity p&&p.beacon())lit=LightTexture.FULL_BRIGHT;
   else if(s.flag(MultimediaState.INTERIOR_LIGHT)&&(n.startsWith("tent_bedding")||n.startsWith("tent_floor")||n.startsWith("tent_crafting")||n.startsWith("tent_heater")||n.endsWith("_inside")))lit=LightTexture.pack(Math.max(LightTexture.block(light),10),LightTexture.sky(light));
   draw(g,pose,buffers,dye(base,s.renderColor(MultimediaState.Feature.ROOF_TENT,color)),lit);pose.popPose();}}
  if(!camper)return;String base="nord_camper";color=s.renderColor(MultimediaState.Feature.CAMPER,color);ResourceLocation tex=dye(base,color);PickupEntity pickup=(PickupEntity)car;
  for(var g:ExpeditionMesh.groups(base)){String n=g.name();if(n.equals("camper_side_steps_stowed")&&s.flag(MultimediaState.CAMPER_STEPS)||n.equals("camper_side_steps_deployed")&&!s.flag(MultimediaState.CAMPER_STEPS)||n.equals("camper_roof_ladder_stowed")&&s.flag(MultimediaState.CAMPER_LADDER)||n.equals("camper_roof_ladder_deployed")&&!s.flag(MultimediaState.CAMPER_LADDER)||n.startsWith("camper_reverse_camera")&&!s.installed(MultimediaState.Feature.REAR_CAMERA)||n.startsWith("camper_beacon_")&&(!n.equals("camper_beacon_pole")||!pickup.hasEquipment(PickupEquipment.BEACON)))continue;
   if(n.startsWith("camper_roof_cargo_")&&stage(n)>s.stage(ModuleInventory.Compartment.CAMPER_ROOF)||n.startsWith("camper_L_compartment_stage_")&&stage(n)>s.stage(ModuleInventory.Compartment.CAMPER_LEFT)||n.startsWith("camper_R_compartment_stage_")&&stage(n)>s.stage(ModuleInventory.Compartment.CAMPER_RIGHT))continue;
   pose.pushPose();pose.translate(g.x(),g.y(),g.z());if(n.equals("camper_entry_door"))pose.mulPose(Axis.YP.rotationDegrees(90*s.opening(MultimediaState.CAMPER_DOOR,part)));if(n.equals("camper_L_compartment_hatch"))pose.mulPose(Axis.ZP.rotationDegrees(-90*s.opening(MultimediaState.LEFT_HATCH,part)));if(n.equals("camper_R_compartment_hatch"))pose.mulPose(Axis.ZP.rotationDegrees(90*s.opening(MultimediaState.RIGHT_HATCH,part)));if(n.contains("third_")&&n.endsWith("wheel"))pose.mulPose(Axis.XP.rotation(wheel));if(n.equals("camper_beacon_rotor")&&pickup.beacon())pose.mulPose(Axis.YP.rotation(pickup.beaconAngle(part)));
   int lit=light;if(s.flag(MultimediaState.INTERIOR_LIGHT)&&(n.startsWith("camper_bed")||n.startsWith("camper_floor_liner")||n.startsWith("camper_crafting")||n.startsWith("camper_interior_storage")||n.startsWith("camper_heater_housing")||n.startsWith("camper_terminal")||n.endsWith("_inside")))lit=LightTexture.pack(Math.max(LightTexture.block(light),11),LightTexture.sky(light));if(n.equals("camper_interior_light_lens")&&s.flag(MultimediaState.INTERIOR_LIGHT)||n.equals("camper_heater_elements")&&s.flag(MultimediaState.HEATER)||n.endsWith("flood_lens")&&s.flag(MultimediaState.EXTERIOR_LIGHT)||n.equals("camper_tail_lights")&&(pickup.lights()||pickup.brake())||n.equals("camper_reverse_lights")&&pickup.speed()<-.035||n.equals("camper_beacon_rotor")&&pickup.beacon())lit=LightTexture.FULL_BRIGHT;
   draw(g,pose,buffers,tex,lit);int decal=s.camperDecal();if(decal>0&&(n.equals("camper_shell")||n.equals("camper_cabover")||n.equals("camper_roof"))){String key=new String[]{"","alpine","compass","pine","polar","ridge","snowflake"}[decal];boolean dark=color==0||color==4||color==8||color==12;var mask=ExpeditionMesh.texture(base+"_decal_"+key+(dark?"_dark":"_light"));ExpeditionMesh.draw(g,pose,buffers.getBuffer(RenderType.entityTranslucent(mask)),light,0xffffff,.001f,g.vertices().length/32);}
   pose.popPose();}
  var rack=s.rackItem();if(!rack.isEmpty()){pose.pushPose();pose.translate(-12.5/16,38/16,-44.75/16);pose.mulPose(Axis.YP.rotationDegrees(180));pose.scale(.95f,1.35f,.85f);net.minecraft.client.Minecraft.getInstance().getItemRenderer().renderStatic(rack,net.minecraft.world.item.ItemDisplayContext.FIXED,light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,pose,buffers,car.level(),car.getId());pose.popPose();}
 }
 public static void carrier(SnowTrailer t,float yaw,float part,PoseStack pose,MultiBufferSource buffers,int light){
  pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.translate(0,t.axleHeight(),0);pose.mulPose(Axis.XP.rotationDegrees(-t.pitch(part)));pose.translate(0,-t.axleHeight(),0);
  var hitch=t.localHitch(yaw,part);var tex=ExpeditionMesh.texture("nord_carrier_atlas");String name=t.ramp(part)>.5f?"nord_carrier_open":"nord_carrier_closed";
  for(var g:ExpeditionMesh.groups(name)){String n=g.name();if(n.equals("snow_trailer_rear_ramp"))continue;pose.pushPose();pose.translate(g.x(),g.y(),g.z());if(n.contains("_wheel_"))pose.mulPose(Axis.XP.rotation(t.wheel(part)));
   if(n.startsWith("snow_trailer_support_")&&!t.attached()&&n.equals("snow_trailer_support_shaft"))pose.scale(1,3.8372f,1);if(n.equals("snow_trailer_support_foot")&&!t.attached())pose.translate(0,-6.1/16,0);
   if(hitch!=null&&(n.equals("snow_trailer_chassis")||n.startsWith("snow_trailer_support_")))ExpeditionMesh.drawCarrierHitch(g,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(tex)),light,hitch);else draw(g,pose,buffers,tex,light);pose.popPose();}
  for(var g:ExpeditionMesh.groups("nord_carrier_closed"))if(g.name().equals("snow_trailer_rear_ramp")){pose.pushPose();pose.translate(g.x(),g.y(),g.z());pose.mulPose(Axis.XP.rotationDegrees(-118.8f*t.ramp(part)));draw(g,pose,buffers,tex,light);pose.popPose();}pose.popPose();
 }
 private static void screen(Entity car,boolean jeep,PoseStack pose,MultiBufferSource buffers){var tex=com.daldon.skiing.client.multimedia.DashboardTexture.texture(car);if(tex==null)return;var v=buffers.getBuffer(RenderType.entityCutoutNoCull(tex));var p=pose.last();float y=(jeep?22.69f:22.44f)/16,z=(jeep?7.58f:8.78f)/16-.001f,h=3.95f/16,w=4.8f/16;float x=-.6f/16;
  // The widened glass now matches the logical display's 360:216 aspect ratio.
  float[][] quad={{x,y,z,0,0},{x-w,y,z,1,0},{x-w,y+h,z,1,1},{x,y+h,z,0,1}};
  for(float[] a:quad)v.vertex(p.pose(),a[0],a[1],a[2]).color(255,255,255,255).uv(a[3],a[4]).overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(p.normal(),0,0,-1).endVertex();
 }
 private static void displayPose(boolean jeep,PoseStack pose){
  var p=DisplayGeometry.pivot(jeep);
  pose.translate(-DisplayGeometry.SHIFT_X/16,DisplayGeometry.SHIFT_Y/16,-DisplayGeometry.SHIFT_Z/16);
  pose.translate(-p.x/16,p.y/16,-p.z/16);
  pose.mulPose(Axis.XP.rotationDegrees(DisplayGeometry.TILT));
  pose.scale(DisplayGeometry.WIDTH_SCALE,1,1);
  pose.translate(p.x/16,-p.y/16,p.z/16);
 }
 private static int stage(String n){return n.charAt(n.length()-1)-'0';}
 private NordcrestVisual(){}
}
