package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.io.*;
import java.util.*;
import java.nio.file.Files;
import net.minecraftforge.fml.ModList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class CableCabinRenderer extends EntityRenderer<CableCabin> {
    record Batch(int material,int door,float[] vertices){}
    final List<Batch> batches=new ArrayList<>();
    static ResourceLocation texture(int i){return new ResourceLocation(Skiing.ID,"textures/entity/cable/m"+i+".png");}
    public CableCabinRenderer(EntityRendererProvider.Context c){
        super(c);shadowRadius=.4f;
        try(DataInputStream in=new DataInputStream(openCabinModel())){
            int n=in.readInt();for(int i=0;i<n;i++){int m=in.readInt(),door=in.readInt(),size=in.readInt();float[] vs=new float[size*8];for(int j=0;j<vs.length;j++)vs[j]=in.readFloat();batches.add(new Batch(m,door,vs));}
        }catch(IOException ex){throw new IllegalStateException("Cabin model missing",ex);}
    }
    private static InputStream openCabinModel() throws IOException {
        var path = new ResourceLocation(Skiing.ID,"models/entity/cable_cabin.bin");
        var resource = Minecraft.getInstance().getResourceManager().getResource(path);
        if(resource.isPresent()) return resource.get().open();
        // Fall back to the packaged mesh if another resource loader omits the mod pack.
        return Files.newInputStream(ModList.get().getModFileById(Skiing.ID).getFile()
            .findResource("assets", Skiing.ID, "models", "entity", "cable_cabin.bin"));
    }
    @Override public ResourceLocation getTextureLocation(CableCabin e){return texture(0);}
    @Override public void render(CableCabin e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw-e.doorSide()*90f));var p=pose.last();
        for(Batch b:batches){
            VertexConsumer v=buffers.getBuffer(b.material==6?RenderType.entityTranslucent(texture(b.material)):RenderType.entityCutoutNoCull(texture(b.material)));
            int brightness=b.material==12?LightTexture.FULL_BRIGHT:light;
            float offset=b.door*.66f*e.door(partial);
            float[] vs=b.vertices;for(int i=0;i<vs.length;i+=8)
                v.vertex(p.pose(),vs[i]+offset,vs[i+1],vs[i+2]).color(255,255,255,255).uv(vs[i+6],vs[i+7]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(brightness).normal(p.normal(),vs[i+3],vs[i+4],vs[i+5]).endVertex();
        }
        pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
    }
}
