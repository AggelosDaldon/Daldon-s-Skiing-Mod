package com.daldon.skiing.client.multimedia;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.*;
/** Samples the actual block atlas, face, UVs and biome tint without a second world render. */
final class CameraTextures {
 private record Face(BlockPos pos,Direction direction){}
 private record Material(List<BakedQuad> quads,TextureAtlasSprite fallback){}
 private final Map<Face,Material> materials=new HashMap<>();
 int color(ClientLevel level,BlockState state,BlockHitResult hit){
  var mc=Minecraft.getInstance();var p=hit.getBlockPos();var face=hit.getDirection();int fallback=state.getMapColor(level,p).col;
  try{
   var material=materials.computeIfAbsent(new Face(p,face),k->{var model=mc.getBlockRenderer().getBlockModel(state);var rnd=RandomSource.create(state.getSeed(p));List<BakedQuad> quads=new ArrayList<>(model.getQuads(state,face,rnd));rnd.setSeed(state.getSeed(p));for(var q:model.getQuads(state,null,rnd))if(q.getDirection()==face)quads.add(q);return new Material(quads,model.getParticleIcon());});
   Vec3 local=hit.getLocation().subtract(p.getX(),p.getY(),p.getZ());double best=.10;int result=fallback;
   for(var q:material.quads){int[] a=q.getVertices();int stride=a.length/4;if(stride<6)continue;
    for(int[] tri:TRIS){int i=tri[0]*stride,j=tri[1]*stride,k=tri[2]*stride;Vec3 v0=point(a,i),v1=point(a,j),v2=point(a,k),e=v1.subtract(v0),f=v2.subtract(v0),d=local.subtract(v0);double ee=e.dot(e),ef=e.dot(f),ff=f.dot(f),de=d.dot(e),df=d.dot(f),det=ee*ff-ef*ef;if(Math.abs(det)<1e-10)continue;double b=(ff*de-ef*df)/det,c=(ee*df-ef*de)/det,w=1-b-c;if(Math.min(w,Math.min(b,c))<-.012)continue;double distance=d.subtract(e.scale(b)).subtract(f.scale(c)).lengthSqr();if(distance>best)continue;var sprite=q.getSprite();double u=w*Float.intBitsToFloat(a[i+4])+b*Float.intBitsToFloat(a[j+4])+c*Float.intBitsToFloat(a[k+4]),v=w*Float.intBitsToFloat(a[i+5])+b*Float.intBitsToFloat(a[j+5])+c*Float.intBitsToFloat(a[k+5]);int rgba=pixel(sprite,(u-sprite.getU0())/(sprite.getU1()-sprite.getU0()),(v-sprite.getV0())/(sprite.getV1()-sprite.getV0()));if((rgba>>>24)<80)continue;int rgb=rgb(rgba);if(q.isTinted()){int tint=mc.getBlockColors().getColor(state,level,p,q.getTintIndex());if(tint!=-1)rgb=multiply(rgb,tint);}result=rgb;best=distance;}
   }
   if(best<.10)return result;
   var sprite=material.fallback;if(sprite!=null){double u=face.getAxis()==Direction.Axis.X?local.z:local.x,v=face.getAxis()==Direction.Axis.Y?local.z:1-local.y;int rgba=pixel(sprite,u,v);if((rgba>>>24)>80)return rgb(rgba);}
  }catch(RuntimeException|LinkageError ignored){}
  return fallback;
 }
 private static final int[][] TRIS={{0,1,2},{0,2,3}};
 private static Vec3 point(int[] a,int i){return new Vec3(Float.intBitsToFloat(a[i]),Float.intBitsToFloat(a[i+1]),Float.intBitsToFloat(a[i+2]));}
 private static int pixel(TextureAtlasSprite sprite,double u,double v){int w=sprite.contents().width(),h=sprite.contents().height();return sprite.getPixelRGBA(0,Math.max(0,Math.min(w-1,(int)(u*w))),Math.max(0,Math.min(h-1,(int)(v*h))));}
 private static int rgb(int abgr){return (abgr&255)<<16|(abgr&0xff00)|(abgr>>>16&255);}
 private static int multiply(int a,int b){return ((a>>16&255)*(b>>16&255)/255)<<16|((a>>8&255)*(b>>8&255)/255)<<8|(a&255)*(b&255)/255;}
}
