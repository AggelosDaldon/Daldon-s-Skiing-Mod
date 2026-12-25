package com.daldon.skiing.client.multimedia;
import com.daldon.skiing.Skiing;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import java.util.ArrayDeque;
import java.util.function.Consumer;
/** Optional live terrain fallback when a map mod is installed but its map API is unavailable.
 * Never forces chunk loads, never pretends that these are the other mod's explored tiles. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT)
public final class LocalTerrainProvider implements MapSources.Provider {
 private static Object world;private static LocalTerrainProvider installed;
 private final ArrayDeque<Job> pending=new ArrayDeque<>();
 private static final class Job {final int x,z;final Consumer<NativeImage> done;final NativeImage img=new NativeImage(256,256,true);int row;boolean any;Job(int x,int z,Consumer<NativeImage> done){this.x=x;this.z=z;this.done=done;}}
 public String name(){return "LOCAL TERRAIN";}
 public void request(int chunkX,int chunkZ,Consumer<NativeImage> done){if(pending.size()>=8){done.accept(null);return;}pending.add(new Job(chunkX*16,chunkZ*16,done));}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.level!=world){world=mc.level;if(installed!=null){for(Job job:installed.pending){job.img.close();job.done.accept(null);}installed.pending.clear();}}
  if(mc.level==null)return;if(installed==null&&!MapSources.ready()&&(ModList.get().isLoaded("xaeroworldmap")||ModList.get().isLoaded("journeymap"))){installed=new LocalTerrainProvider();MapSources.register(installed);}
  if(installed==null||installed.pending.isEmpty())return;Job j=installed.pending.peek();var level=mc.level;BlockPos.MutableBlockPos pos=new BlockPos.MutableBlockPos();long deadline=System.nanoTime()+2_000_000L;for(int k=0;k<16&&j.row<256&&(k==0||System.nanoTime()<deadline);k++,j.row+=4)for(int col=0;col<256;col+=4){int x=j.x+col,z=j.z+j.row,rgb;
   if(!level.hasChunk(x>>4,z>>4))continue;{int y=level.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1;pos.set(x,y,z);var state=level.getBlockState(pos);rgb=state.getMapColor(level,pos).col;j.any=true;}
   int rgba=0xff000000|((rgb&255)<<16)|(rgb&0xff00)|((rgb>>16)&255);for(int dy=0;dy<4;dy++)for(int dx=0;dx<4;dx++)j.img.setPixelRGBA(col+dx,j.row+dy,rgba);}
  if(j.row>=256){installed.pending.remove();if(j.any)j.done.accept(j.img);else{j.img.close();j.done.accept(null);}}
 }
}
