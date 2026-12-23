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
public final class WideSnowplowAttachmentModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("daldonsskiing", "wide_snowplow"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation("daldonsskiing", "textures/entity/wide_snowplow.png");
    private final ModelPart root, vehicle;
    public final ModelPart mount, blade, ram;
    public static final int CLEAR_LANE_WIDTH_BLOCKS = 3;
    private final float bladeStartY;
    public WideSnowplowAttachmentModel(ModelPart root) {
        this.root = root;
        this.vehicle = root.getChild("vehicle");
        mount = vehicle.getChild("mount");
        blade = vehicle.getChild("blade");
        ram = vehicle.getChild("ram");
        bladeStartY = blade.y;
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition vehicle = root.addOrReplaceChild("vehicle", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition mount = vehicle.addOrReplaceChild("mount", CubeListBuilder.create(), PartPose.offset(0F, -32F, -111F));
        mount.addOrReplaceChild("bumper_mount", CubeListBuilder.create().texOffs(145, 1).addBox(-12F, -5.5F, -1.5F, 24F, 11F, 3F), PartPose.offsetAndRotation(0F, -0.5F, 1.5F, 0F, 0F, 0F));
        mount.addOrReplaceChild("top_mount_cap", CubeListBuilder.create().texOffs(185, 85).addBox(-8F, -1F, -1.5F, 16F, 2F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -7F, 1.5F, 0F, 0F, 0F));
        mount.addOrReplaceChild("left_push_arm", CubeListBuilder.create().texOffs(1, 1).addBox(-1.5F, -2F, -13F, 3F, 4F, 26F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-9.5F, 2F, -13F, 0F, 0F, 0F));
        mount.addOrReplaceChild("right_push_arm", CubeListBuilder.create().texOffs(61, 1).addBox(-1.5F, -2F, -13F, 3F, 4F, 26F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(9.5F, 2F, -13F, 0F, 0F, 0F));
        mount.addOrReplaceChild("left_slide_guide", CubeListBuilder.create().texOffs(121, 1).addBox(-1.5F, -10F, -1F, 3F, 20F, 2F), PartPose.offsetAndRotation(-9.5F, 10F, -27F, 0F, 0F, 0F));
        mount.addOrReplaceChild("right_slide_guide", CubeListBuilder.create().texOffs(133, 1).addBox(-1.5F, -10F, -1F, 3F, 20F, 2F), PartPose.offsetAndRotation(9.5F, 10F, -27F, 0F, 0F, 0F));
        mount.addOrReplaceChild("guide_crossbrace", CubeListBuilder.create().texOffs(187, 45).addBox(-8F, -1.5F, -1.5F, 16F, 3F, 3F), PartPose.offsetAndRotation(0F, 0.5F, -24.5F, 0F, 0F, 0F));
        mount.addOrReplaceChild("actuator_bracket", CubeListBuilder.create().texOffs(227, 45).addBox(-6F, -2F, -1F, 12F, 4F, 2F), PartPose.offsetAndRotation(0F, -3F, -27F, 0F, 0F, 0F));
        mount.addOrReplaceChild("actuator_cylinder", CubeListBuilder.create().texOffs(201, 33).addBox(-3F, -3F, -1.5F, 6F, 6F, 3F), PartPose.offsetAndRotation(0F, -4F, -29.5F, 0F, 0F, 0F));
        mount.addOrReplaceChild("actuator_top_cap", CubeListBuilder.create().texOffs(233, 76).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -8F, -29.5F, 0F, 0F, 0F));
        PartDefinition blade = vehicle.addOrReplaceChild("blade", CubeListBuilder.create(), PartPose.offset(0F, -17F, -139F));
        blade.addOrReplaceChild("replaceable_cutting_edge_end_left", CubeListBuilder.create().texOffs(205, 67).addBox(-1.5F, -1F, -2.5F, 3F, 2F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offsetAndRotation(-66.5F, 15F, -2.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("replaceable_cutting_edge_left", CubeListBuilder.create().texOffs(1, 67).addBox(-22.5F, -1F, -2.5F, 45F, 2F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(-42.5F, 15F, -2.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("replaceable_cutting_edge_center", CubeListBuilder.create().texOffs(1, 85).addBox(-20F, -1F, -2.5F, 40F, 2F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, 15F, -2.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("replaceable_cutting_edge_right", CubeListBuilder.create().texOffs(103, 67).addBox(-22.5F, -1F, -2.5F, 45F, 2F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(42.5F, 15F, -2.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("replaceable_cutting_edge_end_right", CubeListBuilder.create().texOffs(223, 67).addBox(-1.5F, -1F, -2.5F, 3F, 2F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offsetAndRotation(66.5F, 15F, -2.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("lower_mouldboard_end_left", CubeListBuilder.create().texOffs(215, 1).addBox(-1.5F, -3F, -2F, 3F, 6F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offsetAndRotation(-66.5F, 11F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("lower_mouldboard_left", CubeListBuilder.create().texOffs(1, 33).addBox(-22.5F, -3F, -2F, 45F, 6F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(-42.5F, 11F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("lower_mouldboard_center", CubeListBuilder.create().texOffs(1, 45).addBox(-20F, -3F, -2F, 40F, 6F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, 11F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("lower_mouldboard_right", CubeListBuilder.create().texOffs(101, 33).addBox(-22.5F, -3F, -2F, 45F, 6F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(42.5F, 11F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("lower_mouldboard_end_right", CubeListBuilder.create().texOffs(231, 1).addBox(-1.5F, -3F, -2F, 3F, 6F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offsetAndRotation(66.5F, 11F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("center_mouldboard_end_left", CubeListBuilder.create().texOffs(221, 33).addBox(-1.5F, -3F, -1F, 3F, 6F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offsetAndRotation(-66.5F, 5F, -1F, 0F, 0F, 0F));
        blade.addOrReplaceChild("center_mouldboard_left", CubeListBuilder.create().texOffs(91, 45).addBox(-22.5F, -3F, -1F, 45F, 6F, 2F, Set.of(Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(-42.5F, 5F, -1F, 0F, 0F, 0F));
        blade.addOrReplaceChild("center_mouldboard_center", CubeListBuilder.create().texOffs(97, 57).addBox(-20F, -3F, -1F, 40F, 6F, 2F, Set.of(Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, 5F, -1F, 0F, 0F, 0F));
        blade.addOrReplaceChild("center_mouldboard_right", CubeListBuilder.create().texOffs(1, 57).addBox(-22.5F, -3F, -1F, 45F, 6F, 2F, Set.of(Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(42.5F, 5F, -1F, 0F, 0F, 0F));
        blade.addOrReplaceChild("center_mouldboard_end_right", CubeListBuilder.create().texOffs(233, 33).addBox(-1.5F, -3F, -1F, 3F, 6F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offsetAndRotation(66.5F, 5F, -1F, 0F, 0F, 0F));
        blade.addOrReplaceChild("upper_mouldboard_end_left", CubeListBuilder.create().texOffs(205, 76).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offsetAndRotation(-64.5F, 0F, -1.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("upper_mouldboard_left", CubeListBuilder.create().texOffs(1, 76).addBox(-21.5F, -2F, -1.5F, 43F, 4F, 3F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(-41.5F, 0F, -1.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("upper_mouldboard_center", CubeListBuilder.create().texOffs(1, 103).addBox(-20F, -2F, -1.5F, 40F, 4F, 3F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, 0F, -1.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("upper_mouldboard_right", CubeListBuilder.create().texOffs(95, 76).addBox(-21.5F, -2F, -1.5F, 43F, 4F, 3F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(41.5F, 0F, -1.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("upper_mouldboard_end_right", CubeListBuilder.create().texOffs(219, 76).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offsetAndRotation(64.5F, 0F, -1.5F, 0F, 0F, 0F));
        blade.addOrReplaceChild("rolled_top_lip_end_left", CubeListBuilder.create().texOffs(241, 67).addBox(-1.5F, -1.5F, -2F, 3F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offsetAndRotation(-62.5F, -3.5F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("rolled_top_lip_left", CubeListBuilder.create().texOffs(93, 85).addBox(-20.5F, -1.5F, -2F, 41F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(-40.5F, -3.5F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("rolled_top_lip_center", CubeListBuilder.create().texOffs(93, 94).addBox(-20F, -1.5F, -2F, 40F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -3.5F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("rolled_top_lip_right", CubeListBuilder.create().texOffs(1, 94).addBox(-20.5F, -1.5F, -2F, 41F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(40.5F, -3.5F, -2F, 0F, 0F, 0F));
        blade.addOrReplaceChild("rolled_top_lip_end_right", CubeListBuilder.create().texOffs(189, 76).addBox(-1.5F, -1.5F, -2F, 3F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offsetAndRotation(62.5F, -3.5F, -2F, 0F, 0F, 0F));
        PartDefinition ram = vehicle.addOrReplaceChild("ram", CubeListBuilder.create(), PartPose.offset(0F, -33F, -140.5F));
        ram.addOrReplaceChild("chrome_ram", CubeListBuilder.create().texOffs(201, 1).addBox(-1.5F, -5.5F, -1.5F, 3F, 11F, 3F), PartPose.offsetAndRotation(0F, 5.5F, 0F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 256, 128);
    }
    /** 0 = lowered, 1 = raised. Interpolate synchronized lift progress. */
    public void setLiftProgress(float progress) {
        float t = Math.max(0F, Math.min(1F, progress));
        blade.y = bladeStartY - 10F * t;
        ram.yScale = (2.75F - 2.5F * t) / 2.75F;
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
