package com.daldon.skiing.client;

import com.daldon.skiing.*;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import java.io.IOException;
import java.util.*;

/**
 * Standalone depth-aware directional surface lighting. No cone geometry is
 * drawn into the world. Sample a separate color/depth copy to avoid feedback
 * or writing into translucent ice, water, glass, or the world depth buffer.
 * Vanilla server light nodes remain the fallback with any unsupported renderer.
 */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class AdvancedVehicleLighting {
 private static final int MAX_LIGHTS=12;
 private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
 private static ShaderInstance shader;
 private static TextureTarget scene;
 private static boolean failed;
 private static Matrix4f frameInverse;
 public record Source(Entity truck,VehicleLightRig.Emitter lamp){}
 @Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
 public static final class Shaders {
  @SubscribeEvent public static void register(RegisterShadersEvent event){
   try{
    event.registerShader(new ShaderInstance(event.getResourceProvider(),new ResourceLocation(Skiing.ID,"vehicle_lighting"),DefaultVertexFormat.POSITION_TEX),s->{shader=s;failed=false;});
   }catch(IOException|RuntimeException ex){shader=null;failed=true;LOG.warn("Vehicle surface shader unavailable; using vanilla light nodes",ex);}
  }
 }
 private static List<Source> nearby(Vec3 eye,float partial){
  var mc=Minecraft.getInstance();if(mc.level==null)return List.of();
  List<Entity> cars=new ArrayList<>();
  for(Entity e:mc.level.entitiesForRendering())if(VehicleLightRig.upgraded(e)&&VehicleLightRig.active(e)&&e.distanceToSqr(eye.x,eye.y,eye.z)<124*124)cars.add(e);
  cars.sort(Comparator.comparingDouble(e->e.distanceToSqr(eye.x,eye.y,eye.z)));
  List<Source> result=new ArrayList<>();
  for(int i=0;i<Math.min(3,cars.size());i++)for(var lamp:VehicleLightRig.emitters(cars.get(i),partial))
   if(result.size()<MAX_LIGHTS)result.add(new Source(cars.get(i),lamp));
  return result;
 }
 @SubscribeEvent public static void render(RenderLevelStageEvent event){
  // Cache the actual world-camera projection before any postprocessing.
  if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_PARTICLES){
   frameInverse=new Matrix4f(event.getProjectionMatrix()).mul(event.getPoseStack().last().pose()).invert();
   var client=Minecraft.getInstance();if(client.level==null)return;
   Vec3 camera=event.getCamera().getPosition();var active=nearby(camera,event.getPartialTick());
   if(!active.isEmpty()){
    var buffers=client.renderBuffers().bufferSource();var pose=event.getPoseStack();
    pose.pushPose();pose.translate(-camera.x,-camera.y,-camera.z);
    try{VehicleBeamRibbons.draw(active,camera,pose,buffers.getBuffer(VehicleBeamRibbons.BEAM),shader==null||failed);}
    finally{pose.popPose();buffers.endBatch(VehicleBeamRibbons.BEAM);}
   }
   return;
  }
  if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_LEVEL||shader==null||failed)return;
  var mc=Minecraft.getInstance();if(mc.level==null)return;
  Vec3 eye=event.getCamera().getPosition();
  var lamps=nearby(eye,event.getPartialTick());if(lamps.isEmpty())return;
  var target=mc.getMainRenderTarget();
  if(target.width<=0||target.height<=0||target.getDepthTextureId()<=0)return;
  // The buffer has its own depth and color texture. No shader samples an attached output.
  try{
   if(scene==null||scene.width!=target.width||scene.height!=target.height){
    if(scene!=null)scene.destroyBuffers();
    scene=new TextureTarget(target.width,target.height,true,Minecraft.ON_OSX);
   }
   GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,target.frameBufferId);
   GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,scene.frameBufferId);
   GL30.glBlitFramebuffer(0,0,target.width,target.height,0,0,scene.width,scene.height,GL11.GL_COLOR_BUFFER_BIT|GL11.GL_DEPTH_BUFFER_BIT,GL11.GL_NEAREST);

   target.bindWrite(true);
   Matrix4f inverse=frameInverse!=null?frameInverse:new Matrix4f(event.getProjectionMatrix()).mul(event.getPoseStack().last().pose()).invert();
   shader.safeGetUniform("InverseViewProjection").set(inverse);
   shader.safeGetUniform("LightCount").set(lamps.size());
   shader.safeGetUniform("Atmosphere").set(mc.level.isRaining()?1.10f:.78f);
   for(int i=0;i<MAX_LIGHTS;i++){
    if(i>=lamps.size())break;
    Source source=lamps.get(i);var lamp=source.lamp();Vec3 pos=lamp.origin().subtract(eye),dir=lamp.direction();
    float distance=lamp.range();
    // Camera depth clips scattering and surface light; avoid truncating full
    // floodlights just because their central axis meets the road.
    int rgb=lamp.rgb();
    shader.safeGetUniform("LightPosition"+i).set((float)pos.x,(float)pos.y,(float)pos.z,Math.max(.25f,distance));
    shader.safeGetUniform("LightDirection"+i).set((float)dir.x,(float)dir.y,(float)dir.z,(float)Math.cos(Math.toRadians(lamp.angle())));
    float strength=lamp.strength()*(lamp.key().startsWith("tail")?.78f:2.0f);
    shader.safeGetUniform("LightColor"+i).set((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,strength);
   }
   shader.setSampler("SceneSampler",scene.getColorTextureId());
   shader.setSampler("DepthSampler",scene.getDepthTextureId());
   RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableBlend();RenderSystem.disableCull();
   RenderSystem.setShader(()->shader);
   var builder=Tesselator.getInstance().getBuilder();
   builder.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
   builder.vertex(-1,-1,0).uv(0,0).endVertex();
   builder.vertex(1,-1,0).uv(1,0).endVertex();
   builder.vertex(1,1,0).uv(1,1).endVertex();
   builder.vertex(-1,1,0).uv(0,1).endVertex();
   BufferUploader.drawWithShader(builder.end());
  }catch(RuntimeException|LinkageError ex){failed=true;LOG.warn("Vehicle surface lighting disabled; using vanilla light nodes",ex);}
  finally{
   target.bindWrite(true);
   RenderSystem.depthMask(true);RenderSystem.enableDepthTest();RenderSystem.enableCull();
   RenderSystem.defaultBlendFunc();RenderSystem.disableBlend();
  }
 }
}
