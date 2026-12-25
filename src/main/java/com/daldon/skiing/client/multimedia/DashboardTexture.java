package com.daldon.skiing.client.multimedia;
import com.daldon.skiing.Skiing;
import com.daldon.skiing.multimedia.MultimediaState;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import java.util.LinkedHashMap;
import java.util.List;
/** One shared-size dashboard framebuffer per client, rendered before the normal world frame.
 * No nested LevelRenderer call and no per-car framebuffer allocations. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT)
public final class DashboardTexture {
 private static TextureTarget target;private record ScreenTexture(DynamicTexture texture,ResourceLocation key){}
 private static final LinkedHashMap<Entity,ScreenTexture> cache=new LinkedHashMap<>(4,.75f,true);
 private static Entity displayed;private static Object world;private static long last;private static boolean drawing,disabled;
 private static boolean powered(Entity e){var s=MultimediaState.of(e);return s!=null&&s.displayPowered();}
 public static ResourceLocation texture(Entity e){if(!powered(e))return null;ScreenTexture t=cache.get(e);return t==null?null:t.key();}
 public static boolean drawing(){return drawing;}
 public static void clip(GuiGraphics g,int x,int y,int X,int Y){if(drawing){g.flush();RenderSystem.enableScissor(x,MultimediaView.HEIGHT-Y,X-x,Y-y);}else g.enableScissor(x,y,X,Y);}
 public static void unclip(GuiGraphics g){if(drawing){g.flush();RenderSystem.disableScissor();}else g.disableScissor();}
 @SubscribeEvent public static void render(TickEvent.RenderTickEvent e){if(e.phase!=TickEvent.Phase.START)return;var mc=Minecraft.getInstance();if(mc.level!=world){for(var entry:cache.values())mc.getTextureManager().release(entry.key());cache.clear();world=mc.level;displayed=null;last=0;disabled=false;}
  if(mc.level==null||mc.player==null||disabled)return;
  // Drop parked displays before rendering any scene, preventing a stale luminous frame.
  for(var it=cache.entrySet().iterator();it.hasNext();){var entry=it.next();if(!powered(entry.getKey())){mc.getTextureManager().release(entry.getValue().key());it.remove();}}
  if(!powered(displayed))displayed=null;
  long now=System.nanoTime();if(now-last<180_000_000L)return;last=now;
  Entity car=mc.player.getVehicle();MultimediaState s=MultimediaState.of(car);
  if(s==null||!s.displayPowered()){car=mc.level.getEntities(mc.player,mc.player.getBoundingBox().inflate(9),DashboardTexture::powered).stream().min(java.util.Comparator.comparingDouble(v->v.distanceToSqr(mc.player))).orElse(null);s=MultimediaState.of(car);}
  if(s==null||!s.displayPowered()){displayed=null;return;}
  if(s.displayedPage()==MultimediaState.Page.CAMERA)ReverseCameraFeed.update(car);
  boolean saved=false,pushed=false;int oldDraw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING),oldRead=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);int[] oldViewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,oldViewport);boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),blend=GL11.glIsEnabled(GL11.GL_BLEND),scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);int[] oldScissor=new int[4];if(scissor)GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX,oldScissor);
  try{
   if(target==null){target=new TextureTarget(MultimediaView.WIDTH,MultimediaView.HEIGHT,true,Minecraft.ON_OSX);target.setClearColor(0,0,0,1);}ScreenTexture cached=cache.get(car);if(cached==null){var texture=new DynamicTexture(MultimediaView.WIDTH,MultimediaView.HEIGHT,true);cached=new ScreenTexture(texture,mc.getTextureManager().register("ski_dashboard",texture));cache.put(car,cached);while(cache.size()>3){var it=cache.entrySet().iterator();var old=it.next().getValue();it.remove();mc.getTextureManager().release(old.key());}}
   RenderSystem.backupProjectionMatrix();saved=true;
   var model=RenderSystem.getModelViewStack();model.pushPose();pushed=true;model.setIdentity();model.translate(0,0,-2000);RenderSystem.applyModelViewMatrix();
   target.clear(Minecraft.ON_OSX);target.bindWrite(true);RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0,MultimediaView.WIDTH,MultimediaView.HEIGHT,0,1000,3000),VertexSorting.ORTHOGRAPHIC_Z);
   RenderSystem.disableDepthTest();RenderSystem.disableScissor();drawing=true;GuiGraphics g=new GuiGraphics(mc,MultiBufferSource.immediate(new BufferBuilder(2048)));
   if(mc.screen instanceof MultimediaScreen screen&&screen.displays(car))screen.renderDashboard(g);else MultimediaView.render(g,s,new MultimediaView.Viewport(s.mapView().x(),s.mapView().z(),s.mapView().scale()),List.of(),false);g.flush();drawing=false;
   RenderSystem.bindTexture(cached.texture().getId());GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,0,0,MultimediaView.WIDTH,MultimediaView.HEIGHT);displayed=car;
  }catch(RuntimeException|LinkageError failure){disabled=true;displayed=null;com.mojang.logging.LogUtils.getLogger().warn("Dashboard render disabled for this world",failure);}
  finally{drawing=false;RenderSystem.disableScissor();if(pushed){RenderSystem.getModelViewStack().popPose();RenderSystem.applyModelViewMatrix();}if(saved)RenderSystem.restoreProjectionMatrix();GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,oldDraw);GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,oldRead);RenderSystem.viewport(oldViewport[0],oldViewport[1],oldViewport[2],oldViewport[3]);if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();if(scissor)RenderSystem.enableScissor(oldScissor[0],oldScissor[1],oldScissor[2],oldScissor[3]);RenderSystem.setShaderColor(1,1,1,1);}
 }
 private DashboardTexture(){}
}
