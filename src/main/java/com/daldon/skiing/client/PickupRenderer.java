package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.daldon.skiing.client.model.BlackExpeditionPickupModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
public final class PickupRenderer extends EntityRenderer<PickupEntity> {
 private final BlackExpeditionPickupModel<PickupEntity> model;
 private static final ResourceLocation DYE=new ResourceLocation(Skiing.ID,"textures/entity/expedition_pickup_dye.png");
 public PickupRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.15f;model=new BlackExpeditionPickupModel<>(c.bakeLayer(BlackExpeditionPickupModel.LAYER));}
 @Override public ResourceLocation getTextureLocation(PickupEntity e){return BlackExpeditionPickupModel.TEXTURE;}
 @Override public void render(PickupEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  pose.pushPose();pose.translate(0,e.height(partial),0);pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.mulPose(Axis.XP.rotationDegrees(-e.pitch(partial)));pose.mulPose(Axis.ZP.rotationDegrees(-e.roll(partial)));WeatherShield.drawWindshield(e,pose,buffers,light,partial);SnowmobileRenderer.modelSpace(pose);
  // Convert the supplied left-handed front-facing model to driver-left in Minecraft.
  pose.scale(-1f,1f,1f);
  model.setDoors(e.door(PickupEntity.LEFT,partial),e.door(PickupEntity.RIGHT,partial));model.setTailgate(e.door(PickupEntity.GATE,partial));
  model.setLights(e.lights(),e.lights()||e.brake(),e.speed()<-.035f);model.setCargoStage(e.cargoStage());
  // The model setter negates its argument; its X axis survives modelSpace unchanged.
  // Positive world-local +Z travel needs +X rotation at the bottom contact point.
  model.setWheels(-e.wheel(partial),-e.steer(partial)*(float)Math.toRadians(22));model.setSteeringWheel(e.steer(partial)*.55f);
  model.setAttachments(e.hasEquipment(PickupEquipment.BED_BAR),e.hasEquipment(PickupEquipment.BEACON),e.hasEquipment(PickupEquipment.ROOF_LIGHTS),e.hasEquipment(PickupEquipment.PLOW));
  model.setIgnitionKey(e.ignition(partial));
  model.setRoofSwitch(1,e.lights());model.setRoofSwitch(2,e.roofLights());model.setRoofSwitch(3,e.beacon());model.setRoofSwitch(4,e.plowDown());
  model.setRoofSpotsLit(e.roofLights());model.setBeaconAngle(e.beaconAngle(partial),e.beacon());model.setPlowLift(e.plowLift(partial));
  boolean dyed=e.color()>=0&&DyeColor.byId(e.color())!=DyeColor.BLACK;int overlay=OverlayTexture.NO_OVERLAY;
  model.renderBase(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(BlackExpeditionPickupModel.TEXTURE)),light,overlay,dyed);
  if(dyed){int c=DyeColor.byId(e.color()).getFireworkColor();model.renderPaint(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(DYE)),light,overlay,((c>>16)&255)/255f,((c>>8)&255)/255f,(c&255)/255f);}
  // No-cull transparent glass is always visible, including from the driver's seat.
  var glass=buffers.getBuffer(RenderType.entityTranslucent(BlackExpeditionPickupModel.TEXTURE));
  model.renderGlass(pose,glass,light,overlay);
  if(e.hasEquipment(PickupEquipment.BEACON)){
   var camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(e.position());
   var local=camera.yRot((float)Math.toRadians(yaw));
   // Reflection reverses X; the amber beam turns in the model's own plane.
   float view=(float)Math.atan2(-local.x,-local.z);
   float pulse=e.beacon()?(float)Math.pow(Math.max(0,Math.cos(e.beaconAngle(partial)-view)),5):0;
   int lensLight=e.beacon()?LightTexture.pack(Math.max(LightTexture.block(light),7+(int)(8*pulse)),LightTexture.sky(light)):light;
   model.renderBeaconLens(pose,glass,lensLight,overlay,e.beacon(),pulse);
  }
  pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
 }
}
