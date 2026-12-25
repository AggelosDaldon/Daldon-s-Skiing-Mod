package com.daldon.skiing.client.multimedia;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.fml.ModList;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Consumer;

/** Optional map-mod adapters. Cache is per connected client world, bounded and never forces chunks. */
public final class MapSources {
 public interface Provider {String name();void request(int chunkX,int chunkZ,Consumer<NativeImage> done);}
 public static final int SIZE=256,CHUNKS=16;private static Provider provider;private static Object world;private static String dimension="";private static final Map<Long,Long> inFlight=new HashMap<>();
 private static final LinkedHashMap<Long,Tile> tiles=new LinkedHashMap<>(64,.75f,true);private record Tile(ResourceLocation texture,long requested){}
 public static void register(Provider p){clear();provider=p;}
 public static boolean installed(){return ModList.get().isLoaded("journeymap")||ModList.get().isLoaded("xaeroworldmap")||provider!=null;}
 public static boolean ready(){return provider!=null;}
 public static boolean loading(){return !inFlight.isEmpty();}
 public static boolean nativeReady(){return provider!=null&&!(provider instanceof LocalTerrainProvider);}
 public static String status(){return provider==null?installed()?"NO SIGNAL • adapter unavailable":"NO SIGNAL":provider.name();}
 /** Attach an actual JourneyMap API v2 instance supplied by its optional plugin registration. */
 public static boolean registerJourneyMap(Object api){
  try{Class<?> type,mapType;try{type=Class.forName("journeymap.api.v2.client.IClientAPI");if(!type.isInstance(api))throw new ClassNotFoundException();mapType=Class.forName("journeymap.api.v2.common.Context$MapType");}catch(ClassNotFoundException absent){type=Class.forName("journeymap.client.api.IClientAPI");mapType=Class.forName("journeymap.client.api.display.Context$MapType");}if(!type.isInstance(api))return false;
   Method request=Arrays.stream(type.getMethods()).filter(m->m.getName().equals("requestMapTile")&&m.getParameterCount()==9).findFirst().orElseThrow();
   Object day=Arrays.stream(mapType.getEnumConstants()).filter(v->((Enum<?>)v).name().equalsIgnoreCase("DAY")).findFirst().orElseThrow();
   register(new Provider(){public String name(){return "JourneyMap";}public void request(int x,int z,Consumer<NativeImage> done){try{var mc=Minecraft.getInstance();if(mc.level==null){done.accept(null);return;}request.invoke(api,"daldonsskiing",mc.level.dimension(),day,new ChunkPos(x,z),new ChunkPos(x+15,z+15),null,0,false,done);}catch(ReflectiveOperationException|RuntimeException|LinkageError e){done.accept(null);}}});return true;
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){return false;}
 }
 public static void clear(){inFlight.clear();if(tiles.isEmpty())return;var tm=Minecraft.getInstance().getTextureManager();for(Tile t:tiles.values())if(t.texture!=null)tm.release(t.texture);tiles.clear();}
 public static ResourceLocation tile(int blockX,int blockZ){var mc=Minecraft.getInstance();String dim=mc.level==null?"":mc.level.dimension().location().toString();if(world!=mc.level||!dimension.equals(dim)){clear();world=mc.level;dimension=dim;}if(provider==null||mc.level==null)return null;
  int x=Math.floorDiv(blockX,SIZE),z=Math.floorDiv(blockZ,SIZE);long k=((long)x<<32)|(z&0xffffffffL);long now=System.currentTimeMillis();Tile old=tiles.get(k);if(old!=null&&old.texture!=null&&now-old.requested<60_000)return old.texture;if(old!=null&&now-old.requested<5000)return old.texture;
  // Multiple nearest tiles may load together, but never start unbounded readbacks.
  inFlight.entrySet().removeIf(e->now-e.getValue()>10_000);
  if(inFlight.containsKey(k)||inFlight.size()>=8)return old==null?null:old.texture;
  inFlight.put(k,now);
  tiles.put(k,new Tile(old==null?null:old.texture,now));Object bound=world;Provider source=provider;String requestedDim=dimension;
  source.request(x*CHUNKS,z*CHUNKS,img->mc.execute(()->{if(!Objects.equals(inFlight.get(k),now)){if(img!=null)img.close();return;}inFlight.remove(k);if(img==null){Tile miss=tiles.get(k);if(world==bound&&provider==source&&miss!=null&&miss.requested==now)tiles.put(k,new Tile(miss.texture,now-3000));return;}if(world!=bound||!dimension.equals(requestedDim)||provider!=source||!tiles.containsKey(k)||tiles.get(k).requested!=now){img.close();return;}NativeImage src=img;if(img.getWidth()!=SIZE||img.getHeight()!=SIZE){src=new NativeImage(SIZE,SIZE,true);img.resizeSubRectTo(0,0,img.getWidth(),img.getHeight(),src);img.close();}Tile prior=tiles.get(k);if(prior!=null&&prior.texture!=null&&mc.getTextureManager().getTexture(prior.texture) instanceof DynamicTexture t&&t.getPixels()!=null){var px=t.getPixels();for(int yy=0;yy<SIZE;yy++)for(int xx=0;xx<SIZE;xx++)if((src.getPixelRGBA(xx,yy)>>>24)==0)src.setPixelRGBA(xx,yy,px.getPixelRGBA(xx,yy));}
  ResourceLocation tex=mc.getTextureManager().register("ski_gps_tile",new DynamicTexture(src));Tile previous=tiles.put(k,new Tile(tex,now));if(previous!=null&&previous.texture!=null)mc.getTextureManager().release(previous.texture);}));
  while(tiles.size()>180){var it=tiles.entrySet().iterator();Tile t=it.next().getValue();it.remove();if(t.texture!=null)mc.getTextureManager().release(t.texture);}Tile ready=tiles.get(k);return ready==null?null:ready.texture;
 }
 private MapSources(){}
}
