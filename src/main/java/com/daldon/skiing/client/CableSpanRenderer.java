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
 static final RenderType TYPE=RenderType.entityCutoutNoCull(new ResourceLocation("minecraft","textures/block/white_concrete.png"));
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
  if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
  var mc=Minecraft.getInstance();var data=CableVisualData.snapshot;if(mc.level==null||!data.dimension().equals(mc.level.dimension().location().toString()))return;
  var cam=e.getCamera().getPosition();var pose=e.getPoseStack();pose.pushPose();pose.translate(-cam.x,-cam.y,-cam.z);
  var buffers=mc.renderBuffers().bufferSource();var v=buffers.getBuffer(TYPE);
  for(var span:data.spans())if(CableVisualData.distanceSquared(cam,span)<1024*1024)CableAnchorRenderer.beam(v,pose.last(),span.a(),span.b(),span.kind()==0?.085:span.kind()==1?.13:.10,span.kind()==0?91:157,span.kind()==0?97:165,span.kind()==0?102:169,LightTexture.pack(8,15));
  buffers.endBatch(TYPE);pose.popPose();
 }
}
