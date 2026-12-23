package com.daldon.skiing.client;
import com.daldon.skiing.VintageEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
public final class VintageRenderer extends EntityRenderer<VintageEntity> {
 public VintageRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.15f;}
 @Override public ResourceLocation getTextureLocation(VintageEntity e){return ExpeditionMesh.texture("jeep_atlas");}
 @Override public void render(VintageEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){ExpeditionVisual.render(e,yaw,partial,pose,buffers,light);super.render(e,yaw,partial,pose,buffers,light);}
}
