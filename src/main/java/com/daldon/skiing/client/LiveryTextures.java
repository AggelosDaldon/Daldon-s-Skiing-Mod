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

/** Blend symbolic decals directly onto the exact exterior UVs of each panel.
 * No decal polygon overlaps, no text on the hood, no change to main body paint. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class LiveryTextures {
 private record Key(String type,int paint,String design){}
 private record Symbol(int width,int height,int[] alpha){}
 private static final class Entry{final ResourceLocation id;long used;Entry(ResourceLocation id){this.id=id;touch();}void touch(){used=tick;}}
 private static final Map<Key,Entry> cache=new LinkedHashMap<>();
 private static final Symbol[] symbols=new Symbol[LiveryDesign.PATTERNS.length];
 private static long tick,serial;
 public static final ResourceLocation SYMBOLS=ExpeditionMesh.texture("livery_symbols");
 // UV rectangles in the exact V3 body atlas: hood, doors, roof, rear gate, sides, front wings.
 static final int[][] PICKUP={{1648,788,70,55},{1,337,79,31},{255,337,79,31},{525,370,114,86},{867,1055,108,23},{1651,91,90,23},{1947,91,90,23},{1913,323,65,12},{1977,530,65,12}};
 static final int[][] ROVER={{443,931,68,50},{1821,294,71,46},{77,443,71,46},{1569,1,110,146},{707,878,104,49},{685,433,61,46},{885,433,61,46},{479,653,61,17},{694,653,61,17}};
 private static NativeImage read(ResourceLocation r)throws IOException{
  try(var stream=Minecraft.getInstance().getResourceManager().getResourceOrThrow(r).open()){return NativeImage.read(stream);}
 }
 private static Symbol symbol(int i)throws IOException{
  if(symbols[i]!=null)return symbols[i];
  try(NativeImage img=read(SYMBOLS)){
   int ox=i%4*128,oy=i/4*64,minX=128,minY=64,maxX=-1,maxY=-1;
   for(int y=0;y<64;y++)for(int x=0;x<128;x++)if(img.getPixelRGBA(ox+x,oy+y)>>>24!=0){minX=Math.min(minX,x);minY=Math.min(minY,y);maxX=Math.max(maxX,x);maxY=Math.max(maxY,y);}
   if(maxX<0)return symbols[i]=new Symbol(1,1,new int[]{0});
   int w=maxX-minX+1,h=maxY-minY+1;int[] a=new int[w*h];
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)a[y*w+x]=img.getPixelRGBA(ox+x+minX,oy+y+minY)>>>24;
   return symbols[i]=new Symbol(w,h,a);
  }
 }
 private static void paint(NativeImage image,int[] rect,int index,int tint,int zone)throws IOException{
  Symbol icon=symbol(index);int rgb=DyeColor.byId(tint).getTextColor(),r=rgb>>16&255,g=rgb>>8&255,b=rgb&255;
  // Respect the original flat face aspect ratio. Leave clearance from hinges and edges.
  double scale=Math.min(rect[2]*(zone==3?.70:.86)/icon.width,rect[3]*(zone==8||zone==7?.72:.78)/icon.height);
  int w=Math.max(1,(int)Math.round(icon.width*scale)),h=Math.max(1,(int)Math.round(icon.height*scale));
  int x0=rect[0]+(rect[2]-w)/2,y0=rect[1]+(rect[3]-h)/2;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   int a=icon.alpha[Math.min(icon.height-1,y*icon.height/h)*icon.width+Math.min(icon.width-1,x*icon.width/w)];
   if(a==0)continue;int old=image.getPixelRGBA(x0+x,y0+y),oa=old>>>24;if(oa==0)continue;
   // slight paint texture carried through opaque graphics
   int rr=((old&255)*(255-a)+r*a+127)/255,gg=((old>>8&255)*(255-a)+g*a+127)/255,bb=((old>>16&255)*(255-a)+b*a+127)/255;
   image.setPixelRGBA(x0+x,y0+y,oa<<24|bb<<16|gg<<8|rr);
  }
 }
 public static ResourceLocation body(String type,int paint,String design){
  ResourceLocation base=ExpeditionMesh.texture(type+(paint<0?"_atlas":"_dye_"+DyeColor.byId(paint).getName()));
  design=LiveryDesign.valid(design);boolean any=false;for(int z=0;z<LiveryDesign.ZONES.length;z++)any|=LiveryDesign.pattern(design,z)>0;if(!any)return base;
  Key key=new Key(type,paint,design);Entry e=cache.get(key);if(e!=null){e.touch();return e.id;}
  NativeImage image=null;
  try{
   image=read(base);int[][] layout=type.equals("jeep")?ROVER:PICKUP;
   for(int z=0;z<layout.length;z++){int n=LiveryDesign.pattern(design,z);if(n>0)paint(image,layout[z],n,LiveryDesign.tint(design,z),z);}
   ResourceLocation id=new ResourceLocation(Skiing.ID,"dynamic/livery_"+serial++);
   Minecraft.getInstance().getTextureManager().register(id,new DynamicTexture(image));image=null;
   cache.put(key,new Entry(id));return id;
  }catch(Exception ex){if(image!=null)image.close();LogUtils.getLogger().error("Unable to compose expedition decal {}",key,ex);cache.put(key,new Entry(base));return base;}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;tick++;
  var it=cache.entrySet().iterator();
  while(it.hasNext()){var x=it.next();Entry entry=x.getValue();
   if(tick-entry.used>200||cache.size()>8&&tick-entry.used>3){
    if(entry.id.getPath().startsWith("dynamic/livery_"))Minecraft.getInstance().getTextureManager().release(entry.id);it.remove();
   }
  }
 }
}
