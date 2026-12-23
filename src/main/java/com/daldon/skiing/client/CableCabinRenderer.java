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
    final List<Batch> batches=new ArrayList<>();static CableCabinRenderer instance; static final Set<UUID> RENDERED=new HashSet<>();
    static ResourceLocation texture(int i){return new ResourceLocation(Skiing.ID,"textures/entity/cable/m"+i+".png");}
    public CableCabinRenderer(EntityRendererProvider.Context c){
        super(c);shadowRadius=0;instance=this;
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
    @Override public boolean shouldRender(CableCabin e,net.minecraft.client.renderer.culling.Frustum f,double x,double y,double z){return e.shouldRenderAtSqrDistance(e.distanceToSqr(x,y,z));}
    @Override public ResourceLocation getTextureLocation(CableCabin e){return texture(0);}
    @Override public void render(CableCabin e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        RENDERED.add(e.getUUID());
        drawVisual(e.number(),e.doorSide(),e.chair(),e.door(partial),e.hanger(partial),yaw,pose,buffers,light);
        super.render(e,yaw,partial,pose,buffers,light);
    }
    void drawVisual(int number,int sideSetting,boolean chair,float door,float hang,float yaw,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw-(chair?0:sideSetting*90f)));var p=pose.last();
        if(chair){ChairVisual.draw(pose,buffers,light);pose.popPose();return;}
        for(Batch b:batches){
            VertexConsumer v=buffers.getBuffer(b.material==6?RenderType.entityTranslucent(texture(b.material)):RenderType.entityCutoutNoCull(texture(b.material)));
            int brightness=b.material==12?LightTexture.FULL_BRIGHT:LightTexture.pack(Math.max(10,LightTexture.block(light)),LightTexture.sky(light));
            float o=door;float offset=b.door*.76f*Math.max(0,(o-.22f)/.78f);float slide=b.door==0?0:-.24f*Math.min(1,o/.22f);
            float[] vs=b.vertices;for(int i=0;i<vs.length;i+=8)
                v.vertex(p.pose(),vs[i]+offset,vs[i+1]+hang*Math.max(0,Math.min(1,(vs[i+1]-2.915f)/.218f)),vs[i+2]+slide).color(255,255,255,255).uv(vs[i+6],vs[i+7]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(brightness).normal(p.normal(),vs[i+3],vs[i+4],vs[i+5]).endVertex();
        }
        // Painted fleet number on the two side panels, not floating above the cabin.
        for(int side:new int[]{-1,1}){
            pose.pushPose();pose.translate(side*1.23,0.69,0);pose.mulPose(Axis.YP.rotationDegrees(side*90));pose.scale(.016f,-.016f,.016f);
            String n=String.format(java.util.Locale.ROOT,"%02d",number);var font=Minecraft.getInstance().font;
            font.drawInBatch(n,-font.width(n)/2f,-4,0xffeee6d4,false,pose.last().pose(),buffers,net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,light);
            pose.popPose();
        }
        pose.popPose();
    }
}
