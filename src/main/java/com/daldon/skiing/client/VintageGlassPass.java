package com.daldon.skiing.client;

import com.daldon.skiing.Skiing;
import com.daldon.skiing.client.model.NordicVintage4x4Model;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.ArrayList;
import java.util.List;

/** Transparent vehicle panes are drawn AFTER rider bodies and translucent world blocks. Drawing them in the
 * individual truck renderer could write windshield depth before the player rendered. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class VintageGlassPass {
 private record Entry(NordicVintage4x4Model<?> model,PoseStack pose,float left,float right,float hatch,int light){}
 private static final List<Entry> pending=new ArrayList<>();
 private VintageGlassPass(){}
 static void enqueue(NordicVintage4x4Model<?> model,PoseStack source,float left,float right,float hatch,int light){
  var copy=new PoseStack();
  copy.last().pose().set(source.last().pose());copy.last().normal().set(source.last().normal());
  pending.add(new Entry(model,copy,left,right,hatch,light));
 }
 @SubscribeEvent public static void render(RenderLevelStageEvent event){
  if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){pending.clear();return;}
  if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||pending.isEmpty())return;
  var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
  // Finish all opaque player and vehicle buffers first, including skin layers.
  buffers.endBatch();
  var type=RenderType.entityTranslucent(NordicVintage4x4Model.TEXTURE);
  try{
   var glass=buffers.getBuffer(type);
   for(var entry:pending){
    // Renderer model is shared across trucks, so restore per-truck animated hinges.
    entry.model().setDoors(entry.left(),entry.right());
    entry.model().setTailgate(entry.hatch());
    entry.model().renderGlass(entry.pose(),glass,entry.light(),OverlayTexture.NO_OVERLAY);
   }
   buffers.endBatch(type);
  }finally{pending.clear();}
 }
}
