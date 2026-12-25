package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.*;
public final class WeatherShield {
 private static ClientLevel world;
 private static long tick=Long.MIN_VALUE;
 private static List<Entity> vehicles=List.of();
 private static final Map<UUID,Long> recentHits=new HashMap<>();
 private static void refresh(){
  var mc=Minecraft.getInstance();var l=mc.level;if(l==null){world=null;vehicles=List.of();return;}
  if(l==world&&tick==l.getGameTime())return;if(l!=world)recentHits.clear();world=l;tick=l.getGameTime();recentHits.entrySet().removeIf(x->tick-x.getValue()>35);
  var list=new ArrayList<Entity>();for(var e:l.entitiesForRendering())if(!e.isRemoved()&&(e instanceof PickupEntity||e instanceof VintageEntity||e instanceof CableCabin c&&!c.chair())&&mc.player!=null&&e.distanceToSqr(mc.player)<48*48)list.add(e);vehicles=list;
 }
 private static Vec3 pickupLocal(PickupEntity e,Vec3 p){return p.subtract(e.position().add(0,e.height(1),0)).yRot((float)Math.toRadians(e.getYRot())).xRot((float)-Math.toRadians(e.pitch(1))).zRot((float)-Math.toRadians(e.roll(1)));}
 public static boolean weather(Particle p){
  String name=p.getClass().getName().toLowerCase(Locale.ROOT);
  return name.startsWith("com.daldon.winterphenomena.")||name.contains("snowflake")||name.contains("snowparticle")||name.contains("snow_particle")||name.contains("rain")||name.contains("waterdrop")||name.contains("weather")||name.contains("hail")||name.contains("sleet");
 }
 public static boolean sheltered(Vec3 p){
  refresh();for(var v:vehicles){
   if(com.daldon.skiing.multimedia.ModuleCollision.sheltered(v,p))return true;
   if(v instanceof CableCabin c){if(c.inside(p))return true;}
   else if(v instanceof VintageEntity e){
    Vec3 q=p.subtract(e.position().add(0,e.height(1),0)).yRot((float)Math.toRadians(e.getYRot())).xRot((float)-Math.toRadians(e.pitch(1))).zRot((float)-Math.toRadians(e.roll(1)));
    if(Math.abs(q.x)<.88&&q.y>.85&&q.y<2.64&&q.z>-1.55&&q.z<.70){if(e.open(VintageEntity.LEFT)&&q.x>.60||e.open(VintageEntity.RIGHT)&&q.x<-.60)continue;recentHits.put(e.getUUID(),tick);return true;}
   }
   else if(v instanceof PickupEntity e){
    Vec3 q=pickupLocal(e,p);
    if(Math.abs(q.x)<.96&&q.y>.84&&q.y<2.32&&q.z>-.56&&q.z<.82){
     if(e.open(PickupEntity.LEFT)&&q.x>.6||e.open(PickupEntity.RIGHT)&&q.x<-.6)continue;
     recentHits.put(e.getUUID(),tick);return true;
    }
   }
  }return false;
 }
 /** A few short-lived droplets/flakes just outside the original windscreen pane.
  * The same visual responds to actual custom particle collisions and vanilla precipitation. */
 static void drawWindshield(Entity e,com.mojang.blaze3d.vertex.PoseStack pose,net.minecraft.client.renderer.MultiBufferSource buffers,int light,float partial){
  refresh();if(world==null)return;
  boolean wet=world.isRaining()&&world.canSeeSky(e.blockPosition().above(3));
  if(!wet&&!recentHits.containsKey(e.getUUID()))return;
  var type=world.getBiome(e.blockPosition()).value().getPrecipitationAt(e.blockPosition());
  if(wet&&type==net.minecraft.world.level.biome.Biome.Precipitation.NONE&&!recentHits.containsKey(e.getUUID()))return;
  boolean snow=type!=net.minecraft.world.level.biome.Biome.Precipitation.RAIN;
  var v=buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(new net.minecraft.resources.ResourceLocation(Skiing.ID,"textures/entity/chair_metal.png")));
  var p=pose.last();double clock=world.getGameTime()+partial;
  for(int i=0;i<9;i++){
   double time=(clock+i*3.47)/18,phase=time-Math.floor(time);if(phase>.65)continue;
   Random rand=new Random(e.getId()*137L+i*977L+(long)Math.floor(time)*677L);
   double x=(rand.nextDouble()-.5)*1.48,y=(e instanceof VintageEntity?1.49:1.39)+rand.nextDouble()*.74;
   y-=phase*(snow?.035:.14);
   float width=snow?.022f:.011f,height=snow?.022f:.031f;
   int alpha=(int)((1-phase/.65)*(snow?126:103));
   double z=e instanceof VintageEntity?.708:.815;
   float[][] points={{(float)x-width,(float)y-height,0,1},{(float)x+width,(float)y-height,1,1},{(float)x+width,(float)y+height,1,0},{(float)x-width,(float)y+height,0,0}};
   for(float[] a:points)v.vertex(p.pose(),a[0],a[1],(float)z).color(212,232,240,alpha).uv(a[2],a[3]).overlayCoords(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).uv2(light).normal(p.normal(),0,0,1).endVertex();
  }
 }
 /** Clamp vanilla precipitation columns to the car roof. Exterior columns remain visible. */
 public static int roof(int terrain,int x,int z){
  refresh();int roof=terrain;
  for(var v:vehicles){
   roof=com.daldon.skiing.multimedia.ModuleCollision.shelterRoof(v,x,z,roof);
   if(v instanceof CableCabin c){
    Vec3 q=new Vec3(x+.5,c.getY(),z+.5).subtract(c.position()).yRot((float)Math.toRadians(c.getYRot()+c.doorSide()*90));
    if(Math.abs(q.x)<1.35&&Math.abs(q.z)<1.35)roof=Math.max(roof,(int)Math.ceil(c.getY()+2.835));
   }else if(v instanceof VintageEntity e){
    Vec3 q=new Vec3(x+.5,e.getY(),z+.5).subtract(e.position()).yRot((float)Math.toRadians(e.getYRot()));
    if(Math.abs(q.x)<1.02&&q.z>-1.72&&q.z<.75)roof=Math.max(roof,(int)Math.ceil(e.getY()+e.height(1)+2.75));
   }else if(v instanceof PickupEntity e){
    Vec3 q=new Vec3(x+.5,e.getY(),z+.5).subtract(e.position()).yRot((float)Math.toRadians(e.getYRot()));
    if(Math.abs(q.x)<1.08&&q.z>-.65&&q.z<.95)roof=Math.max(roof,(int)Math.ceil(e.getY()+e.height(1)+2.5));
   }
  }return roof;
 }
}
