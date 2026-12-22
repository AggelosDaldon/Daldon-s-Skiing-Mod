package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class CablePreviewClient {
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
  if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
  Minecraft mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||!(mc.hitResult instanceof BlockHitResult hit))return;
  var stack=mc.player.getMainHandItem();if(!(stack.getItem() instanceof CableLinkItem)||!stack.hasTag())stack=mc.player.getOffhandItem();if(!(stack.getItem() instanceof CableLinkItem)||!stack.hasTag())return;
  CompoundTag tag=stack.getTag();if(!mc.level.dimension().location().toString().equals(tag.getString("Dimension")))return;var nodes=CableRoute.decode(tag.getList("Nodes",10));if(nodes.isEmpty())return;
  BlockPos start=nodes.get(nodes.size()-1).pos(),end=hit.getBlockPos();
  if(!mc.level.getBlockState(end).is(Skiing.CABLE_STATION.get())&&!mc.level.getBlockState(end).is(Skiing.CABLE_SUPPORT.get())&&!mc.level.getBlockState(end).canBeReplaced())end=end.relative(hit.getDirection());
  Vec3 a=Vec3.atCenterOf(start),b=Vec3.atCenterOf(end);double len=a.distanceTo(b);
  BlockPos prev=nodes.size()>1?nodes.get(nodes.size()-2).pos():null;
  int dx=end.getX()-start.getX(),dz=end.getZ()-start.getZ();
  boolean straight=dx==0||dz==0||Math.abs(dx)==Math.abs(dz);
  if(prev!=null){long ax=start.getX()-prev.getX(),az=start.getZ()-prev.getZ();straight=ax*dz-az*dx==0&&ax*dx+az*dz>0;}
  boolean ok=len>=8&&len<=CableRoute.MAX_SPAN&&straight&&(dx!=0||dz!=0);
  // Green only when both lanes have verified clearance in loaded client chunks.

  Vec3 cam=e.getCamera().getPosition();var pose=e.getPoseStack();pose.pushPose();pose.translate(-cam.x,-cam.y,-cam.z);
  var buffers=mc.renderBuffers().bufferSource();var v=buffers.getBuffer(RenderType.entityCutoutNoCull(new net.minecraft.resources.ResourceLocation("minecraft","textures/block/white_concrete.png")));
  for(int side:new int[]{-1,1})CableAnchorRenderer.beam(v,pose.last(),CableRoute.lane(prev,start,end,side),CableRoute.lane(start,end,null,side),.054,ok?40:245,ok?225:38,ok?108:38,15728880);
  buffers.endBatch();pose.popPose();
 }
}
