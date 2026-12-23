package com.daldon.skiing.client;
import com.daldon.skiing.PickupEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
public final class PickupRenderer extends EntityRenderer<PickupEntity> {
 public PickupRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.15f;}
 @Override public ResourceLocation getTextureLocation(PickupEntity e){return ExpeditionMesh.texture("pickup_atlas");}
 @Override public void render(PickupEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){ExpeditionVisual.render(e,yaw,partial,pose,buffers,light);super.render(e,yaw,partial,pose,buffers,light);}
}
