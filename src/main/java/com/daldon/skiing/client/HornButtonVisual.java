package com.daldon.skiing.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

/** Small physical red horn button at each steering wheel's existing pivot.
 * Its rear face protrudes towards the driver's seat; picking matches this placement. */
final class HornButtonVisual {
 private static final ExpeditionMesh.Group PICKUP=button(-.0234375f);
 private static final ExpeditionMesh.Group ROVER=button(-.046875f);
 private static ExpeditionMesh.Group button(float hubRear){
  float x=.045f,y=.033f,back=hubRear-.017f,front=hubRear+.002f;
  float[][] corners={{-x,-y,back},{x,-y,back},{x,y,back},{-x,y,back},
   {-x,-y,front},{x,-y,front},{x,y,front},{-x,y,front}};
  int[][] faces={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{0,1,5,4},{3,7,6,2}};
  float[][] normals={{0,0,-1},{0,0,1},{-1,0,0},{1,0,0},{0,-1,0},{0,1,0}};
  float[] verts=new float[6*4*8];int offset=0;
  for(int f=0;f<6;f++)for(int i=0;i<4;i++){
   float[] p=corners[faces[f][i]],n=normals[f];
   for(float v:p)verts[offset++]=v;for(float v:n)verts[offset++]=v;
   verts[offset++]=i==0||i==3?0:1;verts[offset++]=i<2?1:0;
  }
  return new ExpeditionMesh.Group("red_horn_button",0,0,0,0,verts);
 }
 static void draw(boolean jeep,PoseStack pose,MultiBufferSource buffers,int light){
  ExpeditionMesh.draw(jeep?ROVER:PICKUP,pose,buffers.getBuffer(RenderType.entityCutoutNoCull(ExpeditionMesh.texture("white"))),light,0xc52724);
 }
}
