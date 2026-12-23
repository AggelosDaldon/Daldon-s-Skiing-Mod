package com.daldon.skiing.client;

import com.daldon.skiing.*;
import com.daldon.skiing.client.model.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

/** Supplied V3 Blockbench model and matched expedition attachments. */
public final class SnowmobileRenderer extends EntityRenderer<SnowmobileEntity> {
    // Shared only by the chairlift model; not part of the snowmobile's old geometry.
    static final ResourceLocation STEEL=new ResourceLocation(Skiing.ID,"textures/entity/utility_steel.png");
    private static final ResourceLocation DYE=new ResourceLocation(Skiing.ID,"textures/entity/snowmobile_dye.png");
    private final BlackSnowmobileModel<SnowmobileEntity> vehicle;
    private final WideSnowplowAttachmentModel<SnowmobileEntity> plow;
    private final WarningBeaconAttachmentModel<SnowmobileEntity> beacon;
    private final CargoSledAttachmentModel<SnowmobileEntity> cargo;

    public SnowmobileRenderer(EntityRendererProvider.Context c){
        super(c);shadowRadius=.75f;
        vehicle=new BlackSnowmobileModel<>(c.bakeLayer(BlackSnowmobileModel.LAYER));
        plow=new WideSnowplowAttachmentModel<>(c.bakeLayer(WideSnowplowAttachmentModel.LAYER));
        beacon=new WarningBeaconAttachmentModel<>(c.bakeLayer(WarningBeaconAttachmentModel.LAYER));
        cargo=new CargoSledAttachmentModel<>(c.bakeLayer(CargoSledAttachmentModel.LAYER));
    }
    @Override public ResourceLocation getTextureLocation(SnowmobileEntity e){return BlackSnowmobileModel.TEXTURE;}

    // Models face -Z, have Y pointing down and a conventional resting plane at 1.5.
    // The exported model itself performs its own .25 fine-grid conversion.
    static void modelSpace(PoseStack pose){
        pose.mulPose(Axis.XP.rotationDegrees(180));
        pose.translate(0,-1.5,0);
    }
    @Override public void render(SnowmobileEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        pose.translate(0,e.terrainHeight(partial),0);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(-e.terrainPitch(partial)));
        pose.mulPose(Axis.ZP.rotationDegrees(-e.terrainRoll(partial)));
        modelSpace(pose);
        int overlay=OverlayTexture.NO_OVERLAY;
        vehicle.setupAnim(e,0,0,e.tickCount+partial,0,0);
        vehicle.setTrackTravel(e.trackDistance(partial));
        vehicle.setSteering(e.steer()*(float)Math.toRadians(18));
        boolean dyed=e.color()>=0&&DyeColor.byId(e.color())!=DyeColor.BLACK;
        vehicle.renderBase(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(BlackSnowmobileModel.TEXTURE)),light,overlay,dyed,e.headlightActive());
        if(dyed){
            int c=DyeColor.byId(e.color()).getFireworkColor();
            vehicle.renderPaint(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(DYE)),light,overlay,
                ((c>>16)&255)/255f,((c>>8)&255)/255f,(c&255)/255f);
        }
        if(e.headlightActive())vehicle.renderHeadlights(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(BlackSnowmobileModel.TEXTURE)),LightTexture.FULL_BRIGHT,overlay);
        if(e.attachment(1)){
            plow.setLiftProgress(e.plowLift(partial));
            plow.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(WideSnowplowAttachmentModel.TEXTURE)),light,overlay,1,1,1,1);
        }
        if(e.attachment(4)){
            boolean on=e.attachment(8);beacon.setBeaconTime(e.tickCount+partial,on);
            beacon.renderMast(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(WarningBeaconAttachmentModel.TEXTURE)),light,overlay);
            beacon.renderRotor(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(WarningBeaconAttachmentModel.TEXTURE)),on?LightTexture.FULL_BRIGHT:light,overlay);
            var lens=buffers.getBuffer(RenderType.entityTranslucent(WarningBeaconAttachmentModel.TEXTURE));
            if(on){
                var camera=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(e.position());
                float view=(float)(Math.atan2(-camera.x,camera.z)-Math.toRadians(yaw));
                float pulse=beacon.beamPulse(view);
                beacon.renderActiveLens(pose,lens,LightTexture.pack(Math.max(LightTexture.block(light),7+(int)(8*pulse)),LightTexture.sky(light)),overlay,pulse);
            }else beacon.renderLens(pose,lens,light,overlay);
        }
        if(e.attachment(16)){
            cargo.hitch.visible=true;cargo.setCargoStage(e.trailerCargoStage());
            cargo.setTrailerPose((float)Math.toRadians(e.trailerAngle(partial)),(float)Math.toRadians(e.terrainPitch(partial)));
            cargo.renderToBuffer(pose,buffers.getBuffer(RenderType.entityCutoutNoCull(CargoSledAttachmentModel.TEXTURE)),light,overlay,1,1,1,1);
        }
        pose.popPose();
        super.render(e,yaw,partial,pose,buffers,light);
    }
}
