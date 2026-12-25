package com.daldon.skiing.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import java.util.Set;

/** Original attachment fitted to Black Snowmobile V3. Forge 1.20.1. */
public final class WarningBeaconAttachmentModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("daldonsskiing", "warning_beacon"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation("daldonsskiing", "textures/entity/warning_beacon.png");
    private final ModelPart root, vehicle;
    public final ModelPart mast, rotor, glass;
    public WarningBeaconAttachmentModel(ModelPart root) {
        this.root = root;
        this.vehicle = root.getChild("vehicle");
        mast = vehicle.getChild("mast");
        rotor = vehicle.getChild("rotor");
        glass = vehicle.getChild("glass");
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition vehicle = root.addOrReplaceChild("vehicle", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition mast = vehicle.addOrReplaceChild("mast", CubeListBuilder.create(), PartPose.offset(24F, -36F, 80F));
        mast.addOrReplaceChild("rear_clamp", CubeListBuilder.create().texOffs(85, 76).addBox(-3F, -2.5F, -4F, 6F, 5F, 8F), PartPose.offsetAndRotation(0F, -2.5F, 0F, 0F, 0F, 0F));
        mast.addOrReplaceChild("clamp_bolt_front", CubeListBuilder.create().texOffs(1, 106).addBox(-2F, -1F, -0.5F, 4F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -2F, -4.5F, 0F, 0F, 0F));
        mast.addOrReplaceChild("lower_mast_sleeve", CubeListBuilder.create().texOffs(109, 1).addBox(-2F, -4.5F, -2F, 4F, 9F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -9.5F, 0F, 0F, 0F, 0F));
        mast.addOrReplaceChild("mast_shaft", CubeListBuilder.create().texOffs(1, 1).addBox(-1.5F, -25F, -1.5F, 3F, 50F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -39F, 0F, 0F, 0F, 0F));
        mast.addOrReplaceChild("upper_mast_collar", CubeListBuilder.create().texOffs(65, 92).addBox(-2.5F, -1.5F, -2.5F, 5F, 3F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -65.5F, 0F, 0F, 0F, 0F));
        mast.addOrReplaceChild("lamp_base_lower", CubeListBuilder.create().texOffs(1, 92).addBox(-5F, -1F, -5F, 10F, 2F, 10F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -68F, 0F, 0F, 0F, 0F));
        mast.addOrReplaceChild("lamp_base", CubeListBuilder.create().texOffs(1, 56).addBox(-7.5F, -1.5F, -7.5F, 15F, 3F, 15F), PartPose.offsetAndRotation(0F, -70.5F, 0F, 0F, 0F, 0F));
        PartDefinition rotor = vehicle.addOrReplaceChild("rotor", CubeListBuilder.create(), PartPose.offset(24F, -111F, 80F));
        rotor.addOrReplaceChild("rotor_drive_hub", CubeListBuilder.create().texOffs(115, 76).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, 1.5F, 0F, 0F, 0F, 0F));
        rotor.addOrReplaceChild("rotor_core", CubeListBuilder.create().texOffs(43, 92).addBox(-2.5F, -3F, -2.5F, 5F, 6F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -3F, 0F, 0F, 0F, 0F));
        rotor.addOrReplaceChild("rotor_reflector", CubeListBuilder.create().texOffs(87, 92).addBox(-3.5F, -3F, -1F, 7F, 6F, 2F), PartPose.offsetAndRotation(0F, -3F, -3.5F, 0F, 0F, 0F));
        rotor.addOrReplaceChild("rotor_backing", CubeListBuilder.create().texOffs(107, 92).addBox(-3F, -3F, -0.5F, 6F, 6F, 1F), PartPose.offsetAndRotation(0F, -3F, 3F, 0F, 0F, 0F));
        PartDefinition glass = vehicle.addOrReplaceChild("glass", CubeListBuilder.create(), PartPose.offset(24F, -111F, 80F));
        glass.addOrReplaceChild("lens_front", CubeListBuilder.create().texOffs(75, 1).addBox(-7.5F, -6.5F, -0.5F, 15F, 13F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -3.5F, -7F, 0F, 0F, 0F));
        glass.addOrReplaceChild("lens_back", CubeListBuilder.create().texOffs(1, 76).addBox(-7.5F, -6.5F, -0.5F, 15F, 13F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -3.5F, 7F, 0F, 0F, 0F));
        glass.addOrReplaceChild("lens_left", CubeListBuilder.create().texOffs(15, 1).addBox(-0.5F, -6.5F, -6.5F, 1F, 13F, 13F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-7F, -3.5F, 0F, 0F, 0F, 0F));
        glass.addOrReplaceChild("lens_right", CubeListBuilder.create().texOffs(45, 1).addBox(-0.5F, -6.5F, -6.5F, 1F, 13F, 13F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(7F, -3.5F, 0F, 0F, 0F, 0F));
        glass.addOrReplaceChild("lens_cap", CubeListBuilder.create().texOffs(63, 56).addBox(-7.5F, -1F, -7.5F, 15F, 2F, 15F), PartPose.offsetAndRotation(0F, -11F, 0F, 0F, 0F, 0F));
        glass.addOrReplaceChild("lens_top_bevel", CubeListBuilder.create().texOffs(35, 76).addBox(-6F, -0.5F, -6F, 12F, 1F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -12.5F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 128, 128);
    }
    /** Angle in radians, driven by a synchronized on/off timer. */
    public void setBeaconAngle(float radians) { rotor.yRot = radians; }
    public void setBeaconTime(float ageInTicks, boolean enabled) {
        rotor.yRot = enabled ? ageInTicks * 0.32F : 0F;
    }
    /** Render mast with an opaque buffer. Render rotor separately for optional full-bright. */
    public void renderMast(PoseStack pose, VertexConsumer buffer, int light, int overlay) {
        mast.getChild("lamp_base").visible=false;
        mast.getChild("lamp_base_lower").visible=false;
        renderPass(mast, pose, buffer, light, overlay);
    }
    public void renderRotor(PoseStack pose, VertexConsumer buffer, int light, int overlay) {
        renderPass(rotor, pose, buffer, light, overlay);
    }
    /** Use RenderType.entityTranslucent(TEXTURE) for the stationary amber lens. */
    public void renderLens(PoseStack pose, VertexConsumer buffer, int light, int overlay) {
        renderPass(glass, pose, buffer, light, overlay);
    }
    public float beamPulse(float viewAngle){
        return (float)Math.pow(.5+.5*Math.cos(rotor.yRot-viewAngle),4);
    }
    public void renderActiveLens(PoseStack pose,VertexConsumer buffer,int light,int overlay,float pulse){
        renderPass(glass,pose,buffer,light,overlay,.38f+.62f*pulse,.24f+.46f*pulse,.15f+.35f*pulse,.40f+.59f*pulse);
    }
    private void renderPass(ModelPart part, PoseStack pose, VertexConsumer buffer, int light, int overlay) {
        renderPass(part,pose,buffer,light,overlay,1,1,1,1);
    }
    private void renderPass(ModelPart part, PoseStack pose, VertexConsumer buffer, int light, int overlay,float r,float g,float b,float a) {
        pose.pushPose();
        pose.scale(0.25F, 0.25F, 0.25F);
        root.translateAndRotate(pose);
        vehicle.translateAndRotate(pose);
        part.render(pose, buffer, light, overlay,r,g,b,a);
        pose.popPose();
    }
    @Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) { }
    @Override public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha) {
        poseStack.pushPose();
        poseStack.scale(0.25F, 0.25F, 0.25F);
        root.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }
}
