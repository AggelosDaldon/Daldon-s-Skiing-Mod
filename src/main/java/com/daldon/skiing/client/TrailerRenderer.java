package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
public final class TrailerRenderer extends EntityRenderer<SnowTrailer>{
 static final ResourceLocation TEX=new ResourceLocation("minecraft","textures/block/iron_block.png");
 public TrailerRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=.7f;}
 @Override public ResourceLocation getTextureLocation(SnowTrailer t){return TEX;}
 @Override public void render(SnowTrailer e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));var v=buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));var p=pose.last();
 CableAnchorRenderer.beam(v,p,new Vec3(0,.52,-.72),new Vec3(0,.52,.72),.65,76,88,91,light);
 CableAnchorRenderer.beam(v,p,new Vec3(0,1.12,-.71),new Vec3(0,1.12,.71),.12,125,133,135,light);
 for(int side:new int[]{-1,1}){CableAnchorRenderer.beam(v,p,new Vec3(side*.78,.15,-.82),new Vec3(side*.78,.15,.82),.12,43,48,53,light);CableAnchorRenderer.beam(v,p,new Vec3(side*.50,.30,.68),new Vec3(0,.30,1.25),.06,72,78,80,light);}
 pose.popPose();super.render(e,yaw,partial,pose,buffers,light);}
}
