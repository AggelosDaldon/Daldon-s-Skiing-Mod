package com.daldon.skiing.client;
import com.daldon.skiing.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class DistantCabins {
 private record State(CableVisualData.CarVisual target,Vec3 from,float yawFrom,float hangFrom,double start){
  float t(double time){return (float)Math.max(0,Math.min(1,(time-start)/4.0));}
  Vec3 pos(double time){return from.lerp(target.pos(),t(time));}
  float hang(double time){return Mth.lerp(t(time),hangFrom,target.hang());}
  float yaw(double time){return Mth.rotLerp(t(time),yawFrom,target.yaw());}
 }
 private static Map<UUID,State> active=new HashMap<>();
 private static CableVisualData.CarSnapshot previous;
 private static net.minecraft.client.multiplayer.ClientLevel world;
 @SubscribeEvent public static void render(RenderLevelStageEvent e){
  if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_PARTICLES)return;
  var rendered=Set.copyOf(CableCabinRenderer.RENDERED);CableCabinRenderer.RENDERED.clear();
  var mc=Minecraft.getInstance();if(mc.level!=world){active.clear();previous=null;world=mc.level;}
  var snapshot=CableVisualData.carSnapshot;if(world==null||!snapshot.dimension().equals(world.dimension().location().toString()))return;
  double time=world.getGameTime()+e.getPartialTick();
  if(snapshot!=previous){
   var next=new HashMap<UUID,State>();for(var car:snapshot.cars()){State old=active.get(car.uuid());next.put(car.uuid(),new State(car,old==null?car.pos():old.pos(time),old==null?car.yaw():old.yaw(time),old==null?car.hang():old.hang(time),time));}active=next;previous=snapshot;
  }
  if(CableCabinRenderer.instance==null)return;var cam=e.getCamera().getPosition();var pose=e.getPoseStack();var buffers=mc.renderBuffers().bufferSource();boolean drawn=false;
  for(var state:active.values()){
   var car=state.target();if(rendered.contains(car.uuid()))continue;
   if(time-state.start()>30)continue;Vec3 p=state.pos(time);double d=p.distanceToSqr(cam);if(d>1024*1024)continue;
   pose.pushPose();pose.translate(p.x-cam.x,p.y-cam.y,p.z-cam.z);CableCabinRenderer.instance.drawVisual(car.uuid(),p,car.number(),car.side(),car.chair(),car.door(),state.hang(time),state.yaw(time),pose,buffers,LightTexture.pack(10,15));pose.popPose();drawn=true;
  }
  if(drawn)buffers.endBatch();
 }
}
