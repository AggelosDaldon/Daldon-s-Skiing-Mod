package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
/** Original compact utility snow machine, all coordinates in world blocks. */
public final class SnowmobileRenderer extends EntityRenderer<SnowmobileEntity> {
 static final ResourceLocation STEEL=new ResourceLocation(Skiing.ID,"textures/entity/utility_steel.png");
 static final ResourceLocation RUBBER=new ResourceLocation(Skiing.ID,"textures/entity/utility_rubber.png");
 static final ResourceLocation PAINT=new ResourceLocation(Skiing.ID,"textures/entity/utility_paint.png");
 static final ResourceLocation PANEL=new ResourceLocation(Skiing.ID,"textures/entity/utility_panel.png");
 static final ResourceLocation BEACON_CORE=new ResourceLocation(Skiing.ID,"textures/entity/utility_beacon_core.png");
 static final ResourceLocation GLASS=new ResourceLocation(Skiing.ID,"textures/entity/utility_glass.png");
 static final ResourceLocation LAMP=new ResourceLocation(Skiing.ID,"textures/entity/utility_lamp.png");
 static final ResourceLocation AMBER=new ResourceLocation(Skiing.ID,"textures/entity/utility_amber.png");
 public SnowmobileRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.75f;}
 @Override public ResourceLocation getTextureLocation(SnowmobileEntity e){return PAINT;}
 private static void box(java.util.function.Supplier<VertexConsumer> v,PoseStack.Pose p,double x,double y,double z,double X,double Y,double Z,int c,int light){
  TrailerRenderer.box(v.get(),p,x,y,z,X,Y,Z,(c>>16)&255,(c>>8)&255,c&255,light);
 }
 private static void beam(java.util.function.Supplier<VertexConsumer> v,PoseStack.Pose p,Vec3 a,Vec3 b,double radius,int c,int light){CableAnchorRenderer.beam(v.get(),p,a,b,radius,(c>>16)&255,(c>>8)&255,c&255,light);}
 private static int paint(SnowmobileEntity e){if(e.color()<0)return 0xb33330;int c=DyeColor.byId(e.color()).getFireworkColor();return ((int)(((c>>16)&255)*.78+35)<<16)|((int)(((c>>8)&255)*.78+35)<<8)|(int)((c&255)*.78+35);}
 @Override public void render(SnowmobileEntity e,float yaw,float partial,PoseStack stack,MultiBufferSource buffers,int light){
  stack.pushPose();stack.translate(0,e.terrainHeight(partial),0);stack.mulPose(Axis.YP.rotationDegrees(-yaw));stack.mulPose(Axis.XP.rotationDegrees(-e.terrainPitch(partial)));stack.mulPose(Axis.ZP.rotationDegrees(-e.terrainRoll(partial)));
  var p=stack.last();java.util.function.Supplier<VertexConsumer> steel=()->buffers.getBuffer(RenderType.entityCutoutNoCull(STEEL));java.util.function.Supplier<VertexConsumer> paint=()->buffers.getBuffer(RenderType.entityCutoutNoCull(PAINT));java.util.function.Supplier<VertexConsumer> rubber=()->buffers.getBuffer(RenderType.entityCutoutNoCull(RUBBER));
  java.util.function.Supplier<VertexConsumer> panel=()->buffers.getBuffer(RenderType.entityCutoutNoCull(PANEL));
  int shell=paint(e),dark=0x555d62,metal=0xaeb5b7,black=0x424649;
  // Continuous lower chassis; separated from the body by an intentional trim seam.
  box(steel,p,-.54,.25,-1.40,.54,.42,1.30,dark,light);
  box(panel,p,-.50,.42,-1.36,.50,.66,.45,shell,light);
  box(panel,p,-.51,.42,.45,.51,.76,1.30,shell,light);
  box(panel,p,-.46,.76,.45,.46,.91,1.06,shell,light);
  box(panel,p,-.39,.91,.45,.39,1.03,.82,shell,light);
  box(steel,p,-.42,.51,1.30,.42,.76,1.36,dark,light);
  // One connected two-person saddle, with raised rear passenger section.
  box(rubber,p,-.29,.66,-1.18,.29,.80,.12,black,light);
  box(rubber,p,-.28,.80,-1.18,.28,.85,-.56,0x35383b,light);
  box(steel,p,-.33,.68,-1.32,.33,.76,-1.18,metal,light);
  for(int side:new int[]{-1,1}){
   double x=side*.51;
   box(steel,p,x-.13,.42,-1.14,x+.13,.49,.21,metal,light);
   for(int j=0;j<5;j++)box(rubber,p,x-.10,.49,-1.04+j*.23,x+.10,.52,-.96+j*.23,black,light);
   // Vent panel and suspension, tied to the chassis.
   double v=side*.505;box(steel,p,v-.007,.54,.62,v+.007,.73,.92,dark,light);
   beam(steel,p,new Vec3(side*.40,.35,.92),new Vec3(side*.71,.16,1.00),.055,metal,light);
   beam(steel,p,new Vec3(side*.44,.65,.82),new Vec3(side*.71,.15,1.00),.065,metal,light);
   stack.pushPose();stack.translate(side*.71,.11,1.00);stack.mulPose(Axis.YP.rotationDegrees(-e.steer()*18));var ski=stack.last();
   box(rubber,ski,-.12,-.07,-.65,.12,.02,.66,black,light);
   box(steel,ski,-.105,.02,-.64,.105,.065,.66,metal,light);
   stack.pushPose();stack.translate(0,.035,.66);stack.mulPose(Axis.XP.rotationDegrees(-24));box(steel,stack.last(),-.105,0,0,.105,.045,.27,metal,light);stack.popPose();
   stack.popPose();
  }
  // Track belt is a continuous loop, not exposed spinning cubes.
  box(rubber,p,-.38,.025,-1.29,.38,.25,.19,black,light);
  for(int side:new int[]{-1,1})for(int j=0;j<3;j++){double x=side*.382,z=-1.05+j*.51;box(steel,p,x-.025,.08,z-.115,x+.025,.22,z+.115,0x8c9395,light);}
  double travel=e.trackDistance(partial);
  for(int j=0;j<10;j++){double z=-1.28+((j*.145+Math.abs(travel))%1.45);box(rubber,p,-.39,.005,z,.39,.025,z+.06,0x606467,light);}
  // Steering column, crossbar and grips share one pivot.
  beam(steel,p,new Vec3(0,.98,.59),new Vec3(0,1.24,.25),.055,metal,light);
  stack.pushPose();stack.translate(0,1.24,.25);stack.mulPose(Axis.YP.rotationDegrees(-e.steer()*18));var bars=stack.last();
  box(steel,bars,-.34,-.037,-.037,.34,.037,.037,metal,light);
  box(rubber,bars,-.44,-.055,-.055,-.34,.055,.055,black,light);
  box(rubber,bars,.34,-.055,-.055,.44,.055,.055,black,light);
  stack.popPose();
  // Square light with a metal frame.
  box(steel,p,-.21,.66,1.36,.21,.92,1.40,0x565e62,light);
  java.util.function.Supplier<VertexConsumer> lamp=()->buffers.getBuffer(RenderType.entityCutoutNoCull(LAMP));
  box(lamp,p,-.17,.69,1.40,.17,.89,1.42,0xffffff,e.headlightActive()?LightTexture.FULL_BRIGHT:light);
  box(steel,p,-.12,.51,-1.43,.12,.60,-1.40,0x942f27,light);
  // Hitch bracket and attachments connect to the actual chassis.
  if(e.attachment(16)){box(steel,p,-.09,.24,-1.48,.09,.38,-1.40,metal,light);}
  if(e.attachment(1)){
   double y=e.attachment(2)?.19:.39;
   for(int side:new int[]{-1,1})beam(steel,p,new Vec3(side*.31,.31,1.22),new Vec3(side*.40,y+.12,1.71),.055,metal,light);
   stack.pushPose();stack.translate(0,y,1.72);stack.mulPose(Axis.XP.rotationDegrees(-13));var blade=stack.last();
   box(steel,blade,-.88,0,-.045,.88,.36,.045,0xb6bdbf,light);
   box(steel,blade,-.90,-.05,-.055,.90,0,.055,0x4c555a,light);
   box(paint,blade,-.88,.36,-.045,.88,.405,.045,0xc0a24d,light);
   stack.popPose();
  }
  if(e.attachment(4)){
   box(steel,p,.30,.61,-1.25,.44,1.14,-1.11,metal,light);
   box(steel,p,.24,1.14,-1.31,.50,1.20,-1.05,dark,light);
   box(steel,p,.26,1.20,-1.29,.48,1.24,-1.07,metal,light);
   stack.pushPose();stack.translate(.37,1.24,-1.18);
   var beaconPose=stack.last();
   box(steel,beaconPose,-.042,0,-.042,.042,.125,.042,metal,light);
   stack.pushPose();if(e.attachment(8))stack.mulPose(Axis.YP.rotationDegrees((e.tickCount+partial)*24));
   java.util.function.Supplier<VertexConsumer> core=()->buffers.getBuffer(RenderType.entityCutoutNoCull(BEACON_CORE));
   box(core,stack.last(),-.073,.025,-.027,.073,.12,.027,0xffffff,e.attachment(8)?LightTexture.FULL_BRIGHT:light);
   stack.popPose();
   java.util.function.Supplier<VertexConsumer> amber=()->buffers.getBuffer(RenderType.entityTranslucent(AMBER));
   box(amber,beaconPose,-.105,0,-.105,.105,.14,.105,0xffffff,e.attachment(8)?LightTexture.FULL_BRIGHT:light);
   box(amber,beaconPose,-.085,.14,-.085,.085,.17,.085,0xffffff,e.attachment(8)?LightTexture.FULL_BRIGHT:light);
   stack.popPose();
  }
  // Glass drawn last, same subtle clear-glass style as the gondola.
  stack.pushPose();stack.translate(0,.99,.77);stack.mulPose(Axis.XP.rotationDegrees(-23));
  var win=stack.last();
  box(steel,win,-.39,0,-.035,-.34,.35,.035,metal,light);box(steel,win,.34,0,-.035,.39,.35,.035,metal,light);
  box(steel,win,-.34,.31,-.035,.34,.35,.035,metal,light);
  java.util.function.Supplier<VertexConsumer> glass=()->buffers.getBuffer(RenderType.entityTranslucent(GLASS));box(glass,win,-.34,0,-.012,.34,.31,.012,0xffffff,light);
  stack.popPose();stack.popPose();
  if(e.attachment(16)){
   float trailerYaw=yaw+e.trailerAngle(partial);
   Vec3 hitch=Vec3.directionFromRotation(0,yaw).scale(-SnowTrailer.HITCH);
   Vec3 offset=hitch.subtract(Vec3.directionFromRotation(0,trailerYaw).scale(SnowTrailer.DRAWBAR));
   stack.pushPose();stack.translate(offset.x,e.terrainHeight(partial),offset.z);stack.mulPose(Axis.YP.rotationDegrees(-trailerYaw));
   TrailerRenderer.draw(stack,buffers,light);stack.popPose();
  }
  super.render(e,yaw,partial,stack,buffers,light);
 }
}
