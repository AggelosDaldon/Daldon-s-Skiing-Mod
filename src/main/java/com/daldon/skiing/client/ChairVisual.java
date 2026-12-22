package com.daldon.skiing.client;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.world.phys.Vec3;
final class ChairVisual {
 static void draw(PoseStack pose,MultiBufferSource buffers,int light){
 var v=buffers.getBuffer(RenderType.entityCutoutNoCull(SnowmobileRenderer.STEEL));var p=pose.last();
 // Seat faces +Z, same yaw and local coordinates as its passengers.
 TrailerRenderer.box(v,p,-1.12,.46,-.38,1.12,.63,.36,129,139,145,light);
 TrailerRenderer.box(v,p,-1.12,.63,-.39,1.12,1.10,-.28,141,151,157,light);
 for(int side:new int[]{-1,1}){
  CableAnchorRenderer.beam(v,p,new Vec3(side*1.10,.47,-.28),new Vec3(side*1.10,1.55,-.28),.05,119,128,134,light);
  CableAnchorRenderer.beam(v,p,new Vec3(side*1.10,1.55,-.28),new Vec3(0,2.18,0),.055,144,153,158,light);
  CableAnchorRenderer.beam(v,p,new Vec3(side*1.10,.85,-.28),new Vec3(side*1.10,.85,.39),.045,102,111,118,light);
 }
 CableAnchorRenderer.beam(v,p,new Vec3(0,2.18,0),new Vec3(0,3.37,0),.075,126,136,142,light);
 TrailerRenderer.box(v,p,-.14,3.25,-.30,.14,3.49,.30,87,98,104,light);
 for(int z:new int[]{-1,1})TrailerRenderer.box(v,p,-.19,3.30,z*.20-.10,.19,3.46,z*.20+.10,151,160,167,light);
 CableAnchorRenderer.beam(v,p,new Vec3(-1.11,.86,.46),new Vec3(1.11,.86,.46),.038,112,123,128,light);
 }
}
