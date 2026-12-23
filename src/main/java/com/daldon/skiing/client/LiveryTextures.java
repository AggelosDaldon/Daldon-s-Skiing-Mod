package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import java.util.*;
import java.io.*;

/** Blend decals into the actual body atlas; no second coplanar surface, depth sorting,
 * or transparent decal layer. Original body dye is an immutable input. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class LiveryTextures {
 private record Key(String type,int paint,int pattern,int tint){}
 private static final class Entry{final ResourceLocation id;long used;Entry(ResourceLocation id){this.id=id;touch();}void touch(){used=tick;}}
 private static final Map<Key,Entry> cache=new LinkedHashMap<>();
 private static final Map<String,int[]> masks=new HashMap<>();
 private static long tick,serial;
 private static NativeImage read(ResourceLocation r)throws IOException{
  try(var stream=Minecraft.getInstance().getResourceManager().getResourceOrThrow(r).open()){return NativeImage.read(stream);}
 }
 private static int[] mask(String name)throws IOException{
  int[] found=masks.get(name);if(found!=null)return found;
  try(NativeImage img=read(ExpeditionMesh.texture(name))){
   if(img.getWidth()!=2048||img.getHeight()!=2048)throw new IOException("Unexpected decal atlas dimensions");
   int count=0;int[] list=new int[8192];
   for(int y=0;y<2048;y++)for(int x=0;x<2048;x++){
    int a=img.getPixelRGBA(x,y)>>>24;if(a==0)continue;
    if(count==list.length)list=Arrays.copyOf(list,count*2);
    list[count++]=(a<<24)|(y<<11)|x;
   }
   found=Arrays.copyOf(list,count);masks.put(name,found);return found;
  }
 }
 public static ResourceLocation body(String type,int paint,int pattern,int tint){
  ResourceLocation base=ExpeditionMesh.texture(type+(paint<0?"_atlas":"_dye_"+DyeColor.byId(paint).getName()));
  if(pattern<=0||pattern>=LiveryTool.PATTERNS.length)return base;
  Key key=new Key(type,paint,pattern,tint&15);Entry e=cache.get(key);if(e!=null){e.touch();return e.id;}
  NativeImage image=null;
  try{
   int[] pixels=mask(type+"_"+LiveryTool.PATTERNS[pattern]);
   image=read(base);
   int rgb=DyeColor.byId(tint).getTextColor(),r=rgb>>16&255,g=rgb>>8&255,b=rgb&255;
   for(int p:pixels){int x=p&2047,y=(p>>>11)&2047,a=p>>>24,old=image.getPixelRGBA(x,y),oa=old>>>24;if(oa==0)continue;
    int rr=((old&255)*(255-a)+r*a+127)/255,gg=((old>>8&255)*(255-a)+g*a+127)/255,bb=((old>>16&255)*(255-a)+b*a+127)/255;
    image.setPixelRGBA(x,y,oa<<24|bb<<16|gg<<8|rr);
   }
   ResourceLocation id=new ResourceLocation(Skiing.ID,"dynamic/livery_"+serial++);
   Minecraft.getInstance().getTextureManager().register(id,new DynamicTexture(image));image=null;
   cache.put(key,new Entry(id));return id;
  }catch(Exception ex){if(image!=null)image.close();LogUtils.getLogger().error("Unable to compose expedition decal {}",key,ex);cache.put(key,new Entry(base));return base;}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;tick++;
  // Evict old preview variants only outside active rendering. Visible cars refresh their entries.
  var it=cache.entrySet().iterator();
  while(it.hasNext()){var x=it.next();Entry entry=x.getValue();
   if(tick-entry.used>200||cache.size()>8&&tick-entry.used>3){
    if(entry.id.getPath().startsWith("dynamic/livery_"))Minecraft.getInstance().getTextureManager().release(entry.id);it.remove();
   }
  }
 }
}
