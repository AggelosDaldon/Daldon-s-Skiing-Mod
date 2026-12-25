package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class CableSpanRenderer {
 static final RenderType TYPE=CableAnchorRenderer.TYPE;
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
  if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES)return;
  var rendered=CableAnchorRenderer.takeDrawn();
  var mc=Minecraft.getInstance();var data=CableVisualData.snapshot;if(mc.level==null||!data.dimension().equals(mc.level.dimension().location().toString()))return;
  var cam=e.getCamera().getPosition();var pose=e.getPoseStack();pose.pushPose();pose.translate(-cam.x,-cam.y,-cam.z);
  var buffers=mc.renderBuffers().bufferSource();var v=buffers.getBuffer(TYPE);
  for(var span:data.spans())if(!rendered.contains(span)&&CableVisualData.distanceSquared(cam,span)<1024*1024){
   var pos=net.minecraft.core.BlockPos.containing(span.a().lerp(span.b(),.5));int light=mc.level.hasChunkAt(pos)?LevelRenderer.getLightColor(mc.level,pos):LightTexture.pack(5,15);
   CableAnchorRenderer.draw(v,pose.last(),span,net.minecraft.world.phys.Vec3.ZERO,light);
  }
  buffers.endBatch(TYPE);pose.popPose();
 }
}
