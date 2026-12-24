package com.daldon.skiing.client;
import com.daldon.skiing.multimedia.ShelterPassenger;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
public final class ShelterPassengerRenderer extends EntityRenderer<ShelterPassenger> {
 public ShelterPassengerRenderer(EntityRendererProvider.Context c){super(c);}
 @Override public ResourceLocation getTextureLocation(ShelterPassenger e){return ExpeditionMesh.texture("white");}
}
