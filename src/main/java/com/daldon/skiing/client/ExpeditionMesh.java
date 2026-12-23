package com.daldon.skiing.client;
import com.daldon.skiing.Skiing;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import java.io.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Exact original model groups, triangulated only by the GPU. Each group has an
 * independent pivot, including the transparent door panes and the wheel hubs. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ExpeditionMesh {
 public record Group(String name,int material,float x,float y,float z,float[] vertices){}
 private record Glass(Group group,PoseStack pose,ResourceLocation texture,int light){}
 private static final Map<String,List<Group>> CACHE=new HashMap<>();
 private static final List<Glass> GLASS=new ArrayList<>();
 public static ResourceLocation texture(String name){return new ResourceLocation(Skiing.ID,"expedition/"+name+".png");}
 public static List<Group> groups(String type){return CACHE.computeIfAbsent(type,k->{
  try(var stream=Minecraft.getInstance().getResourceManager().getResourceOrThrow(new ResourceLocation(Skiing.ID,"expedition/"+type+".mesh.gz")).open();
      var in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(stream)))){
   int n=in.readInt();if(n<0||n>500)throw new IOException("Invalid group count");List<Group> g=new ArrayList<>(n);
   for(int i=0;i<n;i++){String name=in.readUTF();int material=in.readUnsignedByte();float x=in.readFloat(),y=in.readFloat(),z=in.readFloat();int count=in.readInt();if(count<0||count>100000||count%4!=0)throw new IOException("Invalid vertex count");float[] vertices=new float[count*8];for(int j=0;j<vertices.length;j++)vertices[j]=in.readFloat();g.add(new Group(name,material,x,y,z,vertices));}
   return List.copyOf(g);
  }catch(IOException e){throw new IllegalStateException("Cannot load supplied expedition mesh "+type,e);}
 });}
 public static void draw(Group group,PoseStack pose,VertexConsumer v,int light,int color,float offset,int maxQuads){
  var p=pose.last();float[] a=group.vertices;int limit=Math.min(a.length,Math.max(0,maxQuads)*32);
  int r=color>>16&255,g=color>>8&255,b=color&255;
  for(int i=0;i<limit;i+=8){
   v.vertex(p.pose(),a[i]+a[i+3]*offset,a[i+1]+a[i+4]*offset,a[i+2]+a[i+5]*offset).color(r,g,b,255).uv(a[i+6],a[i+7]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.normal(),a[i+3],a[i+4],a[i+5]).endVertex();
  }
 }
 public static void draw(Group group,PoseStack pose,VertexConsumer v,int light,int color){draw(group,pose,v,light,color,0,group.vertices.length/32);}
 public static void glass(Group group,PoseStack pose,ResourceLocation texture,int light){
  var copy=new PoseStack();copy.last().pose().set(pose.last().pose());copy.last().normal().set(pose.last().normal());GLASS.add(new Glass(group,copy,texture,light));
 }
 @SubscribeEvent public static void render(RenderLevelStageEvent event){
  if(event.getStage()==RenderLevelStageEvent.Stage.AFTER_SKY){GLASS.clear();return;}
  if(event.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS||GLASS.isEmpty())return;
  var buffers=Minecraft.getInstance().renderBuffers().bufferSource();buffers.endBatch();
  try{for(var g:GLASS)draw(g.group,g.pose,buffers.getBuffer(RenderType.entityTranslucent(g.texture)),g.light,0xffffff);buffers.endBatch();}
  finally{GLASS.clear();}
 }
}
