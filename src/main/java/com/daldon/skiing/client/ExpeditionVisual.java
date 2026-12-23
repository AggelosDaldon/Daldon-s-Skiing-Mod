package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.Entity;
public final class ExpeditionVisual {
 private ExpeditionVisual(){}
 public static void render(Entity entity,float yaw,float part,PoseStack pose,MultiBufferSource buffers,int light){
  render(entity,yaw,part,pose,buffers,light,-1,-1,-2,false);
 }
 public static void preview(Entity entity,float yaw,PoseStack pose,MultiBufferSource buffers,int pattern,int tint,int seat){
  render(entity,yaw,1,pose,buffers,LightTexture.FULL_BRIGHT,pattern,tint,seat,true);
 }
 private static void render(Entity entity,float yaw,float part,PoseStack pose,MultiBufferSource buffers,int light,int choice,int decalTint,int seatChoice,boolean preview){
  boolean jeep=entity instanceof VintageEntity;PickupEntity p=jeep?null:(PickupEntity)entity;VintageEntity j=jeep?(VintageEntity)entity:null;
  String type=jeep?"jeep":"pickup";float height=jeep?j.height(part):p.height(part),pitch=jeep?j.pitch(part):p.pitch(part),roll=jeep?j.roll(part):p.roll(part);
  float left=jeep?j.door(1,part):p.door(1,part),right=jeep?j.door(2,part):p.door(2,part),gate=jeep?j.door(4,part):p.door(4,part);
  float wheel=jeep?j.wheel(part):p.wheel(part),steer=jeep?j.steer(part):p.steer(part);
  boolean rack=jeep?j.hasEquipment(VintageEquipment.RACK):p.hasEquipment(PickupEquipment.RACK);
  boolean roof=jeep?j.hasEquipment(VintageEquipment.ROOF_LIGHTS):p.hasEquipment(PickupEquipment.ROOF_LIGHTS);
  boolean beacon=jeep?j.hasEquipment(VintageEquipment.ROOF_BEACON):p.hasEquipment(PickupEquipment.BEACON);
  boolean beaconOn=jeep?j.roofBeacon():p.beacon();
  boolean plow=jeep?j.hasEquipment(VintageEquipment.PLOW):p.hasEquipment(PickupEquipment.PLOW);
  boolean rear=jeep&&j.hasEquipment(VintageEquipment.BEACON);
  boolean lights=jeep?j.lights():p.lights(),roofOn=jeep?j.roofLights():p.roofLights(),cabin=jeep?j.cabinLight():p.cabinLight();
  int roofStage=jeep?j.roofStage():p.roofStage(),cargoStage=jeep?j.cargoStage():p.cargoStage(),color=jeep?j.color():p.color(),livery=jeep?j.livery():p.livery(),tint=jeep?j.liveryTint():p.liveryTint();
  int dirt=jeep?j.grime():p.grime(),seat=jeep?j.seatTint():p.seatTint();
  if(preview){height=0;pitch=roll=0;left=right=gate=0;steer=wheel=0;livery=choice;tint=decalTint;seat=seatChoice;}
  var base=ExpeditionMesh.texture(type+"_atlas");var body=LiveryTextures.body(type,color,livery,tint);
  java.util.List<Runnable> previewGlass=new java.util.ArrayList<>();
  pose.pushPose();pose.translate(0,height,0);pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.mulPose(Axis.XP.rotationDegrees(-pitch));pose.mulPose(Axis.ZP.rotationDegrees(-roll));
  if(!preview)WeatherShield.drawWindshield(entity,pose,buffers,light,part);
  for(var group:ExpeditionMesh.groups(type)){
   String n=group.name();int mat=group.material();
   if(n.startsWith("beacon_"))continue;
   if(n.startsWith("roof_cargo_")&&(!rack||stage(n)>roofStage)||n.equals("roof_rack")&&!rack)continue;
   if((n.startsWith("cargo_")||n.startsWith("boot_cargo_"))&&stage(n)>cargoStage)continue;
   if((n.startsWith("roof_spot")||n.startsWith("roof_lamp"))&&!roof||n.startsWith("beacon_")&&!beacon||n.startsWith("flood_")&&!rear||n.startsWith("plow_")&&!plow)continue;
   pose.pushPose();
   if(n.startsWith("plow_"))pose.translate(0,(jeep?j.plowLift(part):p.plowLift(part))*.21,0);
   pose.translate(group.x(),group.y(),group.z());
   if(n.startsWith("left_door"))pose.mulPose(Axis.YP.rotationDegrees(-65*left));
   if(n.startsWith("right_door"))pose.mulPose(Axis.YP.rotationDegrees(65*right));
   if(n.startsWith("tailgate")||n.equals("spare_wheel")){if(jeep)pose.mulPose(Axis.YP.rotationDegrees(95*gate));else pose.mulPose(Axis.XP.rotationDegrees(-90*gate));}
   if(n.endsWith("_wheel")&&(n.startsWith("front_")||n.startsWith("rear_"))){
    if(n.startsWith("front"))pose.mulPose(Axis.YP.rotationDegrees(-steer*22));pose.mulPose(Axis.XP.rotation(wheel));
   }
   if(n.equals("steering_wheel"))pose.mulPose(Axis.ZP.rotation(-steer*.55f));
   if(n.equals("ignition_key"))pose.mulPose(Axis.ZP.rotationDegrees(65*(jeep?j.ignition(part):p.ignition(part))));
   if(n.startsWith("roof_switch_")){int sw=stage(n);boolean on=jeep?switch(sw){case 1->roofOn;case 2->j.beacon();case 3->j.plowDown();case 4->lights;case 5->beaconOn;default->false;}:switch(sw){case 1->lights;case 2->roofOn;case 3->beaconOn;case 4->p.plowDown();default->false;};pose.mulPose(Axis.XP.rotationDegrees(on?18:-18));}
   if(n.equals("beacon_rotor")&&beaconOn)pose.mulPose(Axis.YP.rotation((jeep?j.beaconAngle(part):p.beaconAngle(part))));
   int luminosity=0;
   if(n.equals("headlights")&&lights||n.equals("taillights")&&(lights||(jeep?j.brake():p.brake()))||n.equals("reverse_lights")&&(jeep?j.speed():p.speed())<-.035f)luminosity=15;
   if((n.equals("roof_spot_lights")||n.equals("roof_lamps"))&&roofOn||n.equals("flood_lens")&&jeep&&j.beacon())luminosity=15;
   if(n.equals("beacon_lens")||n.equals("beacon_rotor"))luminosity=beaconOn?5+(int)(2*(.5+.5*Math.sin((entity.tickCount+part)*.76))):2;
   if(n.equals("interior_light_lens"))luminosity=cabin?13:4;
   if(cabin&&(n.equals("interior")||n.endsWith("_seat")||n.equals("ignition_key")||n.startsWith("roof_switch")))luminosity=Math.max(luminosity,7);
   int lit=LightTexture.pack(Math.max(LightTexture.block(light),luminosity),LightTexture.sky(light));
   if(mat==2){
    if(preview){
     var copy=new PoseStack();copy.last().pose().set(pose.last().pose());copy.last().normal().set(pose.last().normal());
     previewGlass.add(()->ExpeditionMesh.draw(group,copy,buffers.getBuffer(RenderType.entityTranslucent(base)),light,0xffffff));
    }else ExpeditionMesh.glass(group,pose,base,light);
   }
   else if(mat==7||mat==8){
    int snow=(dirt&255),mud=(dirt>>8)&255,hood=(dirt>>16)&255,amount=mat==7?hood:Math.max(snow,mud);
    if(amount>0){int shade=mat==7||snow>=mud?0xe7edf1:0x725441;int quads=group.vertices().length/32;ExpeditionMesh.draw(group,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(ExpeditionMesh.texture("white"))),light,shade,0,quads*amount/100);}
   }else{
    boolean painted=mat==1,seated=mat==3&&seat>=0;int c=seated?DyeColor.byId(seat).getFireworkColor():0xffffff;
    ExpeditionMesh.draw(group,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(painted?body:seated?ExpeditionMesh.texture(type+"_seats"):base)),lit,c);
    if(n.equals("interior_light_lens"))ExpeditionMesh.draw(group,pose,buffers.getBuffer(RenderType.entityTranslucent(ExpeditionMesh.texture(type+"_interior_lights_emissive"))),LightTexture.FULL_BRIGHT,cabin?0xdccdb0:0x493c27,.001f,group.vertices().length/32);
    if((n.equals("beacon_lens")||n.equals("beacon_rotor"))&&beaconOn){
     int glow=85+(int)(65*(.5+.5*Math.sin((entity.tickCount+part)*.76)));
     ExpeditionMesh.draw(group,pose,buffers.getBuffer(RenderType.entityTranslucent(ExpeditionMesh.texture(type+"_beacon_emissive"))),LightTexture.FULL_BRIGHT,(glow<<16)|(glow<<8)|glow,.001f,group.vertices().length/32);
    }
   }
   pose.popPose();
  }
  if(beacon)legacyBeacon(pose,buffers,light,entity,jeep,beaconOn,part);
  if(preview){if(buffers instanceof MultiBufferSource.BufferSource source)source.endBatch();for(var draw:previewGlass)draw.run();}
  pose.popPose();
 }
 private static void legacyBeacon(PoseStack pose,MultiBufferSource buffers,int light,Entity entity,boolean jeep,boolean on,float part){
  pose.pushPose();pose.translate(jeep?-.725:0,jeep?44.45/16:40.5/16,jeep?-23.8/16:-7.75/16);
  var tex=ExpeditionMesh.texture("beacon_legacy_atlas");
  for(var group:ExpeditionMesh.groups("beacon_legacy")){
   String n=group.name();pose.pushPose();pose.translate(group.x(),group.y(),group.z());
   if(n.equals("beacon_rotor")&&on)pose.mulPose(Axis.YP.rotation(jeep?((VintageEntity)entity).beaconAngle(part):((PickupEntity)entity).beaconAngle(part)));
   boolean lens=n.equals("beacon_lens");int glow=lens||n.equals("beacon_rotor")?(on?5+(int)(2*(.5+.5*Math.sin((entity.tickCount+part)*.76))):2):0;
   int lit=LightTexture.pack(Math.max(LightTexture.block(light),glow),LightTexture.sky(light));
   ExpeditionMesh.draw(group,pose,buffers.getBuffer(lens?RenderType.entityTranslucent(tex):RenderType.entityCutoutNoCull(tex)),lit,0xffffff);pose.popPose();
  }
  pose.popPose();
 }
 static int stage(String n){char c=n.charAt(n.length()-1);return c>='0'&&c<='9'?c-'0':0;}
 public static void trailer(SnowTrailer t,float yaw,float part,PoseStack pose,MultiBufferSource buffers,int light){
  pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));pose.translate(0,.359375,0);pose.mulPose(Axis.XP.rotationDegrees(-t.pitch(part)));pose.translate(0,-.359375,0);
  var hitch=t.localHitch(yaw,part);
  var texture=ExpeditionMesh.texture("trailer_atlas");var v=buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
  for(var g:ExpeditionMesh.groups("trailer")){
   String n=g.name();if(n.startsWith("trailer_cargo_")&&stage(n)>t.cargoStage())continue;
   if(n.startsWith("trailer_support_shaft")||n.startsWith("trailer_support_foot")){if(n.endsWith("_parked")==t.attached())continue;}
   pose.pushPose();pose.translate(g.x(),g.y(),g.z());if(n.endsWith("_wheel"))pose.mulPose(Axis.XP.rotation(t.wheel(part)));
   if(hitch!=null&&n.equals("trailer_drawbar"))ExpeditionMesh.drawDrawbar(g,pose,v,light,hitch);else ExpeditionMesh.draw(g,pose,v,light,0xffffff);pose.popPose();
  }pose.popPose();
 }
}
