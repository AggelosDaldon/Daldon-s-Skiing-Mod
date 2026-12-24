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
 public static final int SIZE=256,CHUNKS=16;private static Provider provider;private static Object world;private static String dimension="";
 private static final LinkedHashMap<Long,Tile> tiles=new LinkedHashMap<>(64,.75f,true);private record Tile(ResourceLocation texture,long requested){}
 public static void register(Provider p){clear();provider=p;}
 public static boolean installed(){return ModList.get().isLoaded("journeymap")||ModList.get().isLoaded("xaeroworldmap")||provider!=null;}
 public static boolean ready(){return provider!=null;}
 public static String status(){return provider==null?installed()?"NO SIGNAL • adapter unavailable":"NO SIGNAL":provider.name();}
 /** Attach an actual JourneyMap API v2 instance supplied by its optional plugin registration. */
 public static boolean registerJourneyMap(Object api){
  try{Class<?> type=Class.forName("journeymap.api.v2.client.IClientAPI"),mapType=Class.forName("journeymap.api.v2.common.Context$MapType");if(!type.isInstance(api))return false;
   Method request=Arrays.stream(type.getMethods()).filter(m->m.getName().equals("requestMapTile")&&m.getParameterCount()==9).findFirst().orElseThrow();
   Object day=Arrays.stream(mapType.getEnumConstants()).filter(v->((Enum<?>)v).name().equals("DAY")).findFirst().orElseThrow();
   register(new Provider(){public String name(){return "JourneyMap";}public void request(int x,int z,Consumer<NativeImage> done){try{var mc=Minecraft.getInstance();if(mc.level==null){done.accept(null);return;}request.invoke(api,"daldonsskiing",mc.level.dimension(),day,new ChunkPos(x,z),new ChunkPos(x+15,z+15),null,0,false,done);}catch(ReflectiveOperationException|RuntimeException|LinkageError e){done.accept(null);}}});return true;
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){return false;}
 }
 public static void clear(){if(tiles.isEmpty())return;var tm=Minecraft.getInstance().getTextureManager();for(Tile t:tiles.values())if(t.texture!=null)tm.release(t.texture);tiles.clear();}
 public static ResourceLocation tile(int blockX,int blockZ){var mc=Minecraft.getInstance();String dim=mc.level==null?"":mc.level.dimension().location().toString();if(world!=mc.level||!dimension.equals(dim)){clear();world=mc.level;dimension=dim;}if(provider==null||mc.level==null)return null;
  int x=Math.floorDiv(blockX,SIZE),z=Math.floorDiv(blockZ,SIZE);long k=((long)x<<32)|(z&0xffffffffL);long now=System.currentTimeMillis();Tile old=tiles.get(k);if(old!=null&&old.texture!=null)return old.texture;if(old!=null&&now-old.requested<8000)return null;
  // Avoid unbounded simultaneous requests when zoomed out.
  long pending=tiles.values().stream().filter(t->t.texture==null&&now-t.requested<8000).count();if(pending>=4)return null;
  tiles.put(k,new Tile(null,now));Object bound=world;Provider source=provider;String requestedDim=dimension;
  source.request(x*CHUNKS,z*CHUNKS,img->mc.execute(()->{if(img==null)return;if(world!=bound||!dimension.equals(requestedDim)||provider!=source||!tiles.containsKey(k)){img.close();return;}ResourceLocation tex=mc.getTextureManager().register("ski_gps_tile",new DynamicTexture(img));Tile previous=tiles.put(k,new Tile(tex,now));if(previous!=null&&previous.texture!=null)mc.getTextureManager().release(previous.texture);}));
  while(tiles.size()>48){var it=tiles.entrySet().iterator();Tile t=it.next().getValue();it.remove();if(t.texture!=null)mc.getTextureManager().release(t.texture);}return null;
 }
 private MapSources(){}
}
