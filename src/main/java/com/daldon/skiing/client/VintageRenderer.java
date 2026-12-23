package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.daldon.skiing.client.model.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
public final class VintageRenderer extends EntityRenderer<VintageEntity>{
 private final NordicVintage4x4Model<VintageEntity> model;private final NordicVintageTrailerModel<VintageEntity> trailer;
 public VintageRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.15f;model=new NordicVintage4x4Model<>(c.bakeLayer(NordicVintage4x4Model.LAYER));trailer=new NordicVintageTrailerModel<>(c.bakeLayer(NordicVintageTrailerModel.LAYER));}
 @Override public ResourceLocation getTextureLocation(VintageEntity e){return NordicVintage4x4Model.TEXTURE;}
 @Override public void render(VintageEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
  pose.pushPose();pose.translate(0,e.height(partial),0);pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.mulPose(Axis.XP.rotationDegrees(-e.pitch(partial)));pose.mulPose(Axis.ZP.rotationDegrees(-e.roll(partial)));SnowmobileRenderer.modelSpace(pose);pose.scale(-1,1,1);
  float l=e.door(VintageEntity.LEFT,partial),r=e.door(VintageEntity.RIGHT,partial),h=e.door(VintageEntity.GATE,partial);
  model.setDoors(l,r);model.setTailgate(h);model.setWheelPose(e.wheel(partial),-e.steer(partial)*(float)Math.toRadians(22));model.setSteeringWheel(-e.steer(partial)*.55f);
  model.setIgnitionKey(e.ignition(partial));model.setRoofSwitch(1,e.roofLights());model.setRoofSwitch(2,e.beacon());model.setRoofSwitch(3,e.plowDown());model.setRoofSwitch(4,e.lights());
  model.setAttachments(e.hasEquipment(VintageEquipment.RACK),e.hasEquipment(VintageEquipment.ROOF_LIGHTS),e.hasEquipment(VintageEquipment.BEACON),e.hasEquipment(VintageEquipment.PLOW));
  model.setRoofCargoStage(e.roofStage());model.setBootCargoStage(e.cargoStage());model.setLights(e.lights(),e.lights()||e.brake(),e.speed()<-.035f);model.setRoofLampsLit(e.roofLights());model.setFloodlight(e.beacon(),0,0);model.setPlowLift(e.plowLift(partial));
  var v=buffers.getBuffer(RenderType.entityCutoutNoCull(NordicVintage4x4Model.TEXTURE));model.renderToBuffer(pose,v,light,OverlayTexture.NO_OVERLAY,1,1,1,1);
  if(e.hasEquipment(VintageEquipment.TRAILER)){trailer.setTrailerPose((float)Math.toRadians(-e.tow(partial)),0);trailer.setWheelRoll(e.wheel(partial)*.46875f/.359375f);trailer.setCargoStage(e.trailerStage());trailer.renderToBuffer(pose,v,light,OverlayTexture.NO_OVERLAY,1,1,1,1);}
  VintageGlassPass.enqueue(model,pose,l,r,h,light);pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
 }
}
