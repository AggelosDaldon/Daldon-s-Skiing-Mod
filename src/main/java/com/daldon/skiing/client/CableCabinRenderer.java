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
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;

public final class CableCabinRenderer extends EntityRenderer<CableCabin> {
    // Rig ids: 0 = cabin body, 1/2 = rear/front rotating rollers, 3 = stationary grip hardware.
    record Batch(int material,int door,int rig,float[] vertices){}
    private final CableWheelMotion wheelMotion=new CableWheelMotion();
    final List<Batch> batches=new ArrayList<>();static CableCabinRenderer instance; static final Set<UUID> RENDERED=new HashSet<>();
    static ResourceLocation texture(int i){return new ResourceLocation(Skiing.ID,"textures/entity/cable/m"+i+".png");}
    public CableCabinRenderer(EntityRendererProvider.Context c){
        super(c);shadowRadius=0;instance=this;
        try(DataInputStream in=new DataInputStream(openCabinModel())){
            int n=in.readInt();for(int i=0;i<n;i++){int m=in.readInt(),door=in.readInt(),size=in.readInt();float[] vs=new float[size*8];for(int j=0;j<vs.length;j++)vs[j]=in.readFloat();addMeshBatch(m,door,vs);}
        }catch(IOException ex){throw new IllegalStateException("Cabin model missing",ex);}
    }
    /** Preserve every original vertex. The known mesh has two distinct eight-sided
     * sheaves in materials 0 and 5, plus fixed axle and grip-plate quads. Splitting
     * the baked batches lets the sheaves rotate independently of the door setting. */
    private void addMeshBatch(int material,int door,float[] v){
        int count=v.length/8;
        if(material==0&&door==0&&count==216){
            slice(material,door,0,v,0,24);
            slice(material,door,1,v,24,120);
            slice(material,door,2,v,120,216);
        }else if(material==5&&door==0&&count==456){
            slice(material,door,0,v,0,48);
            slice(material,door,3,v,48,72);
            slice(material,door,1,v,72,264);
            slice(material,door,2,v,264,456);
        }else if(material==7&&door==0&&count==384){
            slice(material,door,0,v,0,336);
            slice(material,door,3,v,336,384);
        }else batches.add(new Batch(material,door,0,v));
    }
    private void slice(int material,int door,int rig,float[] v,int start,int end){
        batches.add(new Batch(material,door,rig,Arrays.copyOfRange(v,start*8,end*8)));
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
        Vec3 floor=new Vec3(Mth.lerp((double)partial,e.xo,e.getX()),Mth.lerp((double)partial,e.yo,e.getY()),Mth.lerp((double)partial,e.zo,e.getZ()));
        drawVisual(e.getUUID(),floor,e.number(),e.doorSide(),e.chair(),e.door(partial),e.hanger(partial),yaw,pose,buffers,light);
        super.render(e,yaw,partial,pose,buffers,light);
    }
    void drawVisual(UUID id,Vec3 floor,int number,int sideSetting,boolean chair,float door,float hang,float yaw,PoseStack pose,MultiBufferSource buffers,int light){
        var level=Minecraft.getInstance().level;
        double travel=wheelMotion.distance(level,id,floor,hang,yaw);
        if(chair){
            Vec3 anchor=floor.add(0,CableRoute.HANG,0);
            float pitch=level!=null&&CableVisualData.snapshot.dimension().equals(level.dimension().location().toString())?CableWheelMotion.cablePitch(anchor,yaw):0;
            pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));ChairVisual.draw(pose,buffers,light,travel,pitch);pose.popPose();return;
        }
        // The cabin shell, door animation, lamps and numbering are unmodified.
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw-sideSetting*90f));var p=pose.last();
        for(Batch b:batches)if(b.rig==0)drawBatch(b,p,buffers,light,door,hang,0);
        // Painted fleet number on the two side panels, not floating above the cabin.
        for(int side:new int[]{-1,1}){
            pose.pushPose();pose.translate(side*1.23,0.69,0);pose.mulPose(Axis.YP.rotationDegrees(side*90));pose.scale(.016f,-.016f,.016f);
            String n=String.format(java.util.Locale.ROOT,"%02d",number);var font=Minecraft.getInstance().font;
            font.drawInBatch(n,-font.width(n)/2f,-4,0xffeee6d4,false,pose.last().pose(),buffers,net.minecraft.client.gui.Font.DisplayMode.NORMAL,0,light);
            pose.popPose();
        }
        pose.popPose();

        // A shared galvanized grip, with the original cable centre and yaw, independent of the cabin's doors.
        Vec3 anchor=floor.add(0,CableRoute.HANG+hang,0);
        float pitch=level!=null&&CableVisualData.snapshot.dimension().equals(level.dimension().location().toString())?CableWheelMotion.cablePitch(anchor,yaw):0;
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        ChairVisual.drawGrip(pose,buffers,light,travel,pitch,2.835,hang);pose.popPose();
    }
    private void drawBatch(Batch b,PoseStack.Pose p,MultiBufferSource buffers,int light,float door,float hang,float spin){
        VertexConsumer v=buffers.getBuffer(b.material==6?RenderType.entityTranslucent(texture(b.material)):RenderType.entityCutoutNoCull(texture(b.material)));
        int brightness=b.material==12?LightTexture.FULL_BRIGHT:LightTexture.pack(Math.max(10,LightTexture.block(light)),LightTexture.sky(light));
        float offset=b.door*.76f*Math.max(0,(door-.22f)/.78f);float slide=b.door==0?0:-.24f*Math.min(1,door/.22f);
        boolean roller=b.rig==1||b.rig==2;
        // The delivered mesh vertically compresses its top mechanism. Rotate in
        // the original wheel's circular coordinates, then reapply that compression.
        final float compression=(3.375f-2.8348f)/.815f;
        final float centerY=2.8348f+(3.22f-2.56f)*compression;
        final float centerZ=b.rig==1?-.20f:.20f;
        final float cos=(float)Math.cos(spin),sin=(float)Math.sin(spin);
        float[] vs=b.vertices;
        for(int i=0;i<vs.length;i+=8){
            float x=vs[i],y=vs[i+1],z=vs[i+2],nx=vs[i+3],ny=vs[i+4],nz=vs[i+5];
            if(roller){
                float dy=(y-centerY)/compression,dz=z-centerZ;
                y=centerY+compression*(dy*cos-dz*sin);z=centerZ+dy*sin+dz*cos;
                float rny=ny*cos-nz*sin,rnz=ny*sin+nz*cos;
                ny=rny;nz=rnz;
            }
            float extra=hang*Math.max(0,Math.min(1,(y-2.915f)/.218f));
            v.vertex(p.pose(),x+offset,y+extra,z+slide).color(255,255,255,255).uv(vs[i+6],vs[i+7]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(brightness).normal(p.normal(),nx,ny,nz).endVertex();
        }
    }
}
