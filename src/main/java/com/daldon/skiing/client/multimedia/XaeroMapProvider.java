package com.daldon.skiing.client.multimedia;
import com.daldon.skiing.Skiing;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.function.Consumer;
/** Optional read-only adapter for Xaero's already-uploaded map textures. No disk scanning,
 * chunk forcing, or private map data mutation. Unknown versions fail closed. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT)
public final class XaeroMapProvider implements MapSources.Provider {
 private static XaeroMapProvider adapter;private static Object world;private static boolean checked;
 private final Method session,processor,mapWorld,dimension,region,layer,texture,uploaded,glTexture;
 private final ArrayDeque<Job> jobs=new ArrayDeque<>();
 private final ByteBuffer pixels=ByteBuffer.allocateDirect(64*64*4);
 private static final class Job {final int x,z;final Consumer<NativeImage> done;final NativeImage image=new NativeImage(256,256,true);int index;boolean any;Job(int x,int z,Consumer<NativeImage> done){this.x=x;this.z=z;this.done=done;}}
 private XaeroMapProvider()throws ReflectiveOperationException{
  var ws=Class.forName("xaero.map.WorldMapSession");var mp=Class.forName("xaero.map.MapProcessor");var mw=Class.forName("xaero.map.world.MapWorld");var mr=Class.forName("xaero.map.region.MapRegion");var rt=Class.forName("xaero.map.region.texture.RegionTexture");
  session=ws.getMethod("getCurrentSession");processor=ws.getMethod("getMapProcessor");mapWorld=mp.getMethod("getMapWorld");dimension=mw.getMethod("getCurrentDimensionId");region=mp.getMethod("getLeafMapRegion",int.class,int.class,int.class,boolean.class);layer=mp.getMethod("getCurrentCaveLayer");texture=mr.getMethod("getTexture",int.class,int.class);uploaded=rt.getMethod("isUploaded");glTexture=rt.getMethod("getGlColorTexture");
 }
 public String name(){return "XAERO + LIVE TERRAIN";}
 public void request(int x,int z,Consumer<NativeImage> done){if(jobs.size()>=8){done.accept(null);return;}jobs.add(new Job(x*16,z*16,done));}
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.level!=world){world=mc.level;if(adapter!=null){for(Job j:adapter.jobs){j.image.close();j.done.accept(null);}adapter.jobs.clear();}}
  if(mc.level==null)return;if(!checked){checked=true;if(ModList.get().isLoaded("xaeroworldmap"))try{adapter=new XaeroMapProvider();}catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){}}
  if(adapter==null)return;if(!MapSources.nativeReady())MapSources.register(adapter);long deadline=System.nanoTime()+3_000_000L;for(int i=0;i<8&&!adapter.jobs.isEmpty()&&(i==0||System.nanoTime()<deadline);i++)adapter.step();
 }
 private void step(){var mc=Minecraft.getInstance();Job j=jobs.peek();try{
   Object s=session.invoke(null);Object proc=s==null?null:processor.invoke(s);Object mw=proc==null?null:mapWorld.invoke(proc);if(mw==null||!mc.level.dimension().equals(dimension.invoke(mw))){finish(j);return;}
   int i=j.index++,xx=j.x+(i%4)*64,zz=j.z+(i/4)*64;Object reg=region.invoke(proc,(int)layer.invoke(proc),Math.floorDiv(xx,512),Math.floorDiv(zz,512),false);Object leaf=reg==null?null:texture.invoke(reg,Math.floorMod(xx,512)/64,Math.floorMod(zz,512)/64);
   if(leaf!=null&&Boolean.TRUE.equals(uploaded.invoke(leaf))){int id=(int)glTexture.invoke(leaf);if(id>0){int old=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D),oldPack=GL11.glGetInteger(GL21.GL_PIXEL_PACK_BUFFER_BINDING);try{GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,0);RenderSystem.bindTexture(id);int w=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_WIDTH),h=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_HEIGHT);if(w==64&&h==64){pixels.clear();GL11.glGetTexImage(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);for(int y=0;y<64;y++)for(int x=0;x<64;x++){int at=(y*64+x)*4;int r=pixels.get(at)&255,g=pixels.get(at+1)&255,b=pixels.get(at+2)&255,a=pixels.get(at+3)&255;if(a!=0){j.image.setPixelRGBA((i%4)*64+x,(i/4)*64+y,0xff000000|b<<16|g<<8|r);j.any=true;}}}}finally{RenderSystem.bindTexture(old);GL15.glBindBuffer(GL21.GL_PIXEL_PACK_BUFFER,oldPack);}}}
   // Fill only missing pixels from client-loaded terrain; never fake unexplored or force chunks.
   var level=mc.level;var pos=new net.minecraft.core.BlockPos.MutableBlockPos();
   for(int y=0;y<64;y+=4)for(int x=0;x<64;x+=4){
    if((j.image.getPixelRGBA((i%4)*64+x,(i/4)*64+y)>>>24)!=0)continue;
    int bx=xx+x,bz=zz+y;if(!level.hasChunk(bx>>4,bz>>4))continue;
    int by=level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,bx,bz)-1;pos.set(bx,by,bz);int rgb=level.getBlockState(pos).getMapColor(level,pos).col;
    int rgba=0xff000000|((rgb&255)<<16)|(rgb&0xff00)|((rgb>>16)&255);
    for(int dy=0;dy<4;dy++)for(int dx=0;dx<4;dx++){int ix=(i%4)*64+x+dx,iy=(i/4)*64+y+dy;if((j.image.getPixelRGBA(ix,iy)>>>24)==0)j.image.setPixelRGBA(ix,iy,rgba);}
    j.any=true;
   }
   if(j.index>=16)finish(j);
  }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){finish(j);}
 }
 private void finish(Job j){jobs.remove();if(j.any)j.done.accept(j.image);else{j.image.close();j.done.accept(null);}}
}
