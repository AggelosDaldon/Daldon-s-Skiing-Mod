package com.daldon.skiing.client.multimedia;
import com.daldon.skiing.*;
import com.daldon.skiing.multimedia.*;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.multiplayer.ClientLevel;
/** Progressive textured parking view. Never invokes the world renderer or loads chunks. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT)
public final class ReverseCameraFeed {
 public static final int WIDTH=96,HEIGHT=54;
 private static DynamicTexture image;private static ResourceLocation key;private static Entity owner;private static long time,demand;private static Entity wanted;private static ClientLevel world;private static Job job;
 private static boolean powered(Entity car){var s=MultimediaState.of(car);return s!=null&&s.displayPowered();}
 public static ResourceLocation texture(Entity e){if(!powered(e))return null;update(e);return owner==e?key:null;}
 private static Vec3 carLocal(Entity car,Vec3 v,boolean translate){float pitch=car instanceof PickupEntity p?p.pitch(1):((VintageEntity)car).pitch(1),roll=car instanceof PickupEntity p?p.roll(1):((VintageEntity)car).roll(1);
  Vec3 result=v.zRot((float)-Math.toRadians(roll)).xRot((float)-Math.toRadians(pitch)).yRot((float)-Math.toRadians(car.getYRot()));if(!translate)return result;
  return car.position().add(0,car instanceof PickupEntity p?p.height(1):((VintageEntity)car).height(1),0).add(result);}
 public static void update(Entity car){var s=MultimediaState.of(car);if(s==null||!s.displayPowered()||!s.installed(MultimediaState.Feature.REAR_CAMERA)||s.displayedPage()!=MultimediaState.Page.CAMERA)return;var mc=Minecraft.getInstance();if(mc.player!=null&&mc.player.getVehicle()!=null&&MultimediaState.of(mc.player.getVehicle())!=null&&mc.player.getVehicle()!=car&&MultimediaState.of(mc.player.getVehicle()).displayedPage()==MultimediaState.Page.CAMERA)return;wanted=car;demand=System.nanoTime();}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.level!=world){world=mc.level;job=null;wanted=null;owner=null;time=0;}if(world==null||!powered(wanted)||System.nanoTime()-demand>1_500_000_000L){job=null;wanted=null;owner=null;return;}if(job!=null&&job.car!=wanted)job=null;if(job==null){if(owner==wanted&&System.nanoTime()-time<300_000_000L)return;start(wanted);}if(job!=null){long deadline=System.nanoTime()+2_500_000L;int count=0;do{job.pixel();count++;}while(job.index<WIDTH*HEIGHT&&count<900&&System.nanoTime()<deadline);if(job.index==WIDTH*HEIGHT){if(image==null){image=new DynamicTexture(WIDTH,HEIGHT,true);key=mc.getTextureManager().register("ski_reverse_feed",image);}var pixels=image.getPixels();if(pixels!=null){for(int i=0;i<job.colors.length;i++)pixels.setPixelRGBA(i%WIDTH,i/WIDTH,job.colors[i]);image.upload();owner=job.car;time=System.nanoTime();}job=null;}}}
 private static void start(Entity car){var s=MultimediaState.of(car);var mc=Minecraft.getInstance();if(s==null||!s.displayPowered()||mc.level==null||!s.installed(MultimediaState.Feature.REAR_CAMERA)||s.displayedPage()!=MultimediaState.Page.CAMERA)return;
  boolean jeep=car instanceof VintageEntity,camper=s.installed(MultimediaState.Feature.CAMPER);Vec3 pos=camper?new Vec3(1,55.25,-43.05).scale(1/16.):jeep?new Vec3(-8.40,24.5,-28.08).scale(1/16.):new Vec3(0,20.98,-34.58).scale(1/16.);
  Vec3 direction=new Vec3(0,camper?-.24:-.18,-1);
  if(!camper){float gate=jeep?((VintageEntity)car).door(4,1):((PickupEntity)car).door(4,1);Vec3 hinge=jeep?new Vec3(-13.25,16,-27.25).scale(1/16.):new Vec3(0,16.25,-33.5).scale(1/16.);
   // Match the exact base tailgate pose (same pivots and signed rotations as the renderer).
   float a=(float)Math.toRadians(jeep?-95*gate:90*gate);Vec3 delta=pos.subtract(hinge);pos=hinge.add(jeep?delta.yRot(a):delta.xRot(a));direction=jeep?direction.yRot(a):direction.xRot(a);
  }
  Vec3 origin=carLocal(car,pos,true),forward=carLocal(car,direction,false).normalize(),right=forward.cross(new Vec3(0,1,0)).normalize(),up=right.cross(forward).normalize();if(right.lengthSqr()<.001){right=new Vec3(1,0,0);up=right.cross(forward).normalize();}
  var level=mc.level;List<Entity> nearby=level.getEntities(car,new AABB(origin,origin).inflate(18),e->e.isPickable()&&e!=mc.player&&!car.hasPassenger(e)).stream().sorted(java.util.Comparator.comparingDouble(e->e.distanceToSqr(origin))).limit(16).toList();
  job=new Job(car,level,origin,forward,right,up,nearby);
 }
 private static final class Job {
  final Entity car;final ClientLevel level;final Vec3 origin,forward,right,up;final List<Entity> nearby;final int[] colors=new int[WIDTH*HEIGHT];final CameraTextures textures=new CameraTextures();final double daylight;int index;
  Job(Entity car,ClientLevel level,Vec3 origin,Vec3 forward,Vec3 right,Vec3 up,List<Entity> nearby){this.car=car;this.level=level;this.origin=origin;this.forward=forward;this.right=right;this.up=up;this.nearby=nearby;daylight=level.isDay()?1:.24;}
  void pixel(){int x=index%WIDTH,y=index/WIDTH;
   Vec3 ray=forward.add(right.scale((2*(x+.5)/WIDTH-1)*.92)).add(up.scale((1-2*(y+.5)/HEIGHT)*.55)).normalize();Vec3 end=origin.add(ray.scale(22));
   var hit=level.clip(new ClipContext(origin,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.ANY,car));double depth=origin.distanceTo(hit.getLocation());int rgb=level.isDay()?0x8cabc7:0x101b2c;
   if(hit.getType()==HitResult.Type.BLOCK){var bp=hit.getBlockPos();var state=level.getBlockState(bp);rgb=textures.color(level,state,hit);double ambient=Math.max(.18,Math.max(daylight*.75,level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK,bp.relative(hit.getDirection()))/15.0));double face=switch(hit.getDirection()){case UP->1;case DOWN->.5;case NORTH,SOUTH->.8;default->.67;};rgb=tint(rgb,ambient*face,depth);}
   for(Entity e:nearby){var clip=e.getBoundingBox().clip(origin,end);if(clip.isPresent()){double d=clip.get().distanceTo(origin);if(d<depth){depth=d;rgb=tint(e instanceof net.minecraft.world.entity.LivingEntity?0xc2a482:0x687883,Math.max(.35,daylight),depth);}}}
   colors[index++]=0xff000000|((rgb&255)<<16)|(rgb&0xff00)|((rgb>>16)&255);
  }
 }
 private static int tint(int rgb,double light,double depth){double f=light*(1-Mth.clamp(depth/60,0,.35));return (int)((rgb>>16&255)*f)<<16|(int)((rgb>>8&255)*f)<<8|(int)((rgb&255)*f);}
 private ReverseCameraFeed(){}
}
