package com.daldon.skiing.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
final class ChairVisual {
 static void draw(PoseStack pose,MultiBufferSource buffers,int light){
 var v=buffers.getBuffer(RenderType.entityCutoutNoCull(new ResourceLocation("minecraft","textures/block/iron_block.png")));var p=pose.last();
 for(int side:new int[]{-1,1}){
 CableAnchorRenderer.beam(v,p,new Vec3(side*1.08,.32,0),new Vec3(side*1.08,1.52,0),.055,75,82,88,light);
 CableAnchorRenderer.beam(v,p,new Vec3(side*1.08,1.52,0),new Vec3(0,2.1,0),.055,135,140,145,light);
 CableAnchorRenderer.beam(v,p,new Vec3(side*1.08,.49,-.40),new Vec3(side*1.08,.49,.40),.06,78,79,80,light);
 }
 CableAnchorRenderer.beam(v,p,new Vec3(0,2.1,0),new Vec3(0,3.38,0),.08,95,101,107,light);
 CableAnchorRenderer.beam(v,p,new Vec3(-1.1,.42,0),new Vec3(1.1,.42,0),.30,118,36,32,light);
 CableAnchorRenderer.beam(v,p,new Vec3(-1.1,.98,-.25),new Vec3(1.1,.98,-.25),.23,118,36,32,light);
 CableAnchorRenderer.beam(v,p,new Vec3(-1.15,.85,.48),new Vec3(1.15,.85,.48),.043,100,105,109,light);
 }
}
