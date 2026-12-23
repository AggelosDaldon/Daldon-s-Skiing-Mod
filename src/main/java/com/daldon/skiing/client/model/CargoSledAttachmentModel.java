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
public final class CargoSledAttachmentModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("daldonsskiing", "cargo_sled"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation("daldonsskiing", "textures/entity/cargo_sled.png");
    private final ModelPart root, vehicle;
    public final ModelPart hitch, sled, cargo;
    public CargoSledAttachmentModel(ModelPart root) {
        this.root = root;
        this.vehicle = root.getChild("vehicle");
        hitch = vehicle.getChild("hitch");
        sled = vehicle.getChild("sled");
        cargo = vehicle.getChild("cargo");
        // Preserve the supplied UVs: lengthen the metal members at their own pivots.
        hitch.getChild("hitch_clevis").zScale=2.15f;
        hitch.getChild("tow_pin").zScale=3.0f;
        sled.getChild("drawbar_neck").zScale=1.48f;
        sled.getChild("drawbar_neck").z=3.8f;
        sled.getChild("left_a_frame").zScale=1.13f;
        sled.getChild("right_a_frame").zScale=1.13f;
        sled.getChild("drawbar_crossbrace").zScale=1.7f;
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition vehicle = root.addOrReplaceChild("vehicle", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition hitch = vehicle.addOrReplaceChild("hitch", CubeListBuilder.create(), PartPose.offset(0F, -26F, 104F));
        hitch.addOrReplaceChild("rear_hitch_plate", CubeListBuilder.create().texOffs(315, 380).addBox(-6F, -2F, -2F, 12F, 4F, 4F), PartPose.offsetAndRotation(0F, -2F, 2F, 0F, 0F, 0F));
        hitch.addOrReplaceChild("hitch_clevis", CubeListBuilder.create().texOffs(1001, 330).addBox(-3F, -2F, -2F, 6F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -2F, 6F, 0F, 0F, 0F));
        hitch.addOrReplaceChild("tow_pin", CubeListBuilder.create().texOffs(975, 380).addBox(-1F, -1.5F, -0.5F, 2F, 3F, 1F), PartPose.offsetAndRotation(0F, -0.5F, 8.5F, 0F, 0F, 0F));
        PartDefinition sled = vehicle.addOrReplaceChild("sled", CubeListBuilder.create(), PartPose.offset(0F, -26F, 114F));
        sled.addOrReplaceChild("drawbar_neck", CubeListBuilder.create().texOffs(987, 1).addBox(-3F, -4.5F, -3.5F, 6F, 9F, 7F), PartPose.offsetAndRotation(0F, 2.5F, 4.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_a_frame", CubeListBuilder.create().texOffs(1, 330).addBox(-1.5F, 2.4F, -22.5F, 3F, 3F, 45F), PartPose.offsetAndRotation(-14.9F, 1.6F, 28.3F, 0F, -0.485087F, 0F));
        sled.addOrReplaceChild("right_a_frame", CubeListBuilder.create().texOffs(99, 330).addBox(-1.5F, 2.4F, -22.5F, 3F, 3F, 45F), PartPose.offsetAndRotation(14.9F, 1.6F, 28.3F, 0F, 0.485087F, 0F));
        sled.addOrReplaceChild("drawbar_crossbrace", CubeListBuilder.create().texOffs(641, 380).addBox(-27F, -1.5F, -1.5F, 54F, 3F, 3F), PartPose.offsetAndRotation(0F, 5.5F, 50.9F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_runner_main", CubeListBuilder.create().texOffs(783, 115).addBox(-4F, -2F, -50F, 8F, 4F, 100F), PartPose.offsetAndRotation(-29F, 23F, 104F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_main", CubeListBuilder.create().texOffs(1, 224).addBox(-4F, -2F, -50F, 8F, 4F, 100F), PartPose.offsetAndRotation(29F, 23F, 104F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_runner_front_rise", CubeListBuilder.create().texOffs(971, 330).addBox(-4F, -2F, -3F, 8F, 4F, 6F), PartPose.offsetAndRotation(-29F, 21F, 51F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_front_rise", CubeListBuilder.create().texOffs(285, 380).addBox(-4F, -2F, -3F, 8F, 4F, 6F), PartPose.offsetAndRotation(29F, 21F, 51F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_runner_front_tip", CubeListBuilder.create().texOffs(757, 380).addBox(-3F, -1.5F, -1.5F, 6F, 3F, 3F), PartPose.offsetAndRotation(-29F, 19.5F, 46.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_front_tip", CubeListBuilder.create().texOffs(777, 380).addBox(-3F, -1.5F, -1.5F, 6F, 3F, 3F), PartPose.offsetAndRotation(29F, 19.5F, 46.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_runner_rear_tip", CubeListBuilder.create().texOffs(797, 380).addBox(-3F, -1.5F, -1.5F, 6F, 3F, 3F), PartPose.offsetAndRotation(-29F, 21.5F, 155.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_rear_tip", CubeListBuilder.create().texOffs(817, 380).addBox(-3F, -1.5F, -1.5F, 6F, 3F, 3F), PartPose.offsetAndRotation(29F, 21.5F, 155.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_frame_rail", CubeListBuilder.create().texOffs(219, 224).addBox(-1.5F, -2F, -50F, 3F, 4F, 100F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-27.5F, 19F, 104F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_frame_rail", CubeListBuilder.create().texOffs(427, 224).addBox(-1.5F, -2F, -50F, 3F, 4F, 100F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(27.5F, 19F, 104F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_support_post_0", CubeListBuilder.create().texOffs(1001, 115).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-27.5F, 10.5F, 61.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_support_post_0", CubeListBuilder.create().texOffs(955, 224).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(27.5F, 10.5F, 61.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_support_post_1", CubeListBuilder.create().texOffs(969, 224).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-27.5F, 10.5F, 93.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_support_post_1", CubeListBuilder.create().texOffs(983, 224).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(27.5F, 10.5F, 93.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_support_post_2", CubeListBuilder.create().texOffs(997, 224).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-27.5F, 10.5F, 137.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_support_post_2", CubeListBuilder.create().texOffs(1011, 224).addBox(-1.5F, -6.5F, -1.5F, 3F, 13F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(27.5F, 10.5F, 137.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("tub_floor", CubeListBuilder.create().texOffs(445, 115).addBox(-34F, -2F, -50F, 68F, 4F, 100F), PartPose.offsetAndRotation(0F, 2F, 100F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_tub_lower_side", CubeListBuilder.create().texOffs(437, 1).addBox(-2F, -4F, -50F, 4F, 8F, 100F), PartPose.offsetAndRotation(-34F, -4F, 100F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_tub_lower_side", CubeListBuilder.create().texOffs(647, 1).addBox(-2F, -4F, -50F, 4F, 8F, 100F), PartPose.offsetAndRotation(34F, -4F, 100F, 0F, 0F, 0F));
        sled.addOrReplaceChild("front_lower_wall", CubeListBuilder.create().texOffs(1, 380).addBox(-32F, -4F, -3F, 64F, 8F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -4F, 53F, 0F, 0F, 0F));
        sled.addOrReplaceChild("rear_lower_wall", CubeListBuilder.create().texOffs(143, 380).addBox(-32F, -4F, -3F, 64F, 8F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -4F, 147F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_tub_upper_side", CubeListBuilder.create().texOffs(1, 1).addBox(-2F, -4F, -52F, 4F, 8F, 104F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-36F, -12F, 100F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_tub_upper_side", CubeListBuilder.create().texOffs(219, 1).addBox(-2F, -4F, -52F, 4F, 8F, 104F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(36F, -12F, 100F, 0F, 0F, 0F));
        sled.addOrReplaceChild("front_upper_wall", CubeListBuilder.create().texOffs(671, 330).addBox(-34F, -4F, -3F, 68F, 8F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -12F, 51F, 0F, 0F, 0F));
        sled.addOrReplaceChild("rear_upper_wall", CubeListBuilder.create().texOffs(821, 330).addBox(-34F, -4F, -3F, 68F, 8F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -12F, 149F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_side_rolled_lip", CubeListBuilder.create().texOffs(1, 115).addBox(-3F, -1.5F, -52F, 6F, 3F, 104F), PartPose.offsetAndRotation(-37F, -17.5F, 100F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_side_rolled_lip", CubeListBuilder.create().texOffs(223, 115).addBox(-3F, -1.5F, -52F, 6F, 3F, 104F), PartPose.offsetAndRotation(37F, -17.5F, 100F, 0F, 0F, 0F));
        sled.addOrReplaceChild("front_rolled_lip", CubeListBuilder.create().texOffs(349, 380).addBox(-34F, -1.5F, -2F, 68F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -17.5F, 50F, 0F, 0F, 0F));
        sled.addOrReplaceChild("rear_rolled_lip", CubeListBuilder.create().texOffs(495, 380).addBox(-34F, -1.5F, -2F, 68F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -17.5F, 150F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_tail_reflector", CubeListBuilder.create().texOffs(943, 380).addBox(-3F, -1.5F, -0.5F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-25F, -11.5F, 152.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_tail_reflector", CubeListBuilder.create().texOffs(959, 380).addBox(-3F, -1.5F, -0.5F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(25F, -11.5F, 152.5F, 0F, 0F, 0F));
        PartDefinition cargo = vehicle.addOrReplaceChild("cargo", CubeListBuilder.create(), PartPose.offset(0F, -26F, 114F));
        cargo.addOrReplaceChild("olive_supply_case_body", CubeListBuilder.create().texOffs(857, 1).addBox(-14F, -11F, -18F, 28F, 22F, 36F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-16F, -11F, 76F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("olive_supply_case_lid", CubeListBuilder.create().texOffs(395, 330).addBox(-15F, -1.5F, -19F, 30F, 3F, 38F), PartPose.offsetAndRotation(-16F, -23.5F, 76F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("olive_supply_case_latch_0", CubeListBuilder.create().texOffs(1015, 1).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-24.5F, -20F, 57.5F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("olive_supply_case_latch_1", CubeListBuilder.create().texOffs(1015, 115).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-7.5F, -20F, 57.5F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("olive_supply_case_handle", CubeListBuilder.create().texOffs(837, 380).addBox(-4F, -1.5F, -1F, 8F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-16F, -16.5F, 95F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("charcoal_supply_case_body", CubeListBuilder.create().texOffs(825, 224).addBox(-14F, -9F, -18F, 28F, 18F, 36F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(16F, -9F, 76F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("charcoal_supply_case_lid", CubeListBuilder.create().texOffs(533, 330).addBox(-15F, -1.5F, -19F, 30F, 3F, 38F), PartPose.offsetAndRotation(16F, -19.5F, 76F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("charcoal_supply_case_latch_0", CubeListBuilder.create().texOffs(903, 380).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(7.5F, -16F, 57.5F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("charcoal_supply_case_latch_1", CubeListBuilder.create().texOffs(913, 380).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(24.5F, -16F, 57.5F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("charcoal_supply_case_handle", CubeListBuilder.create().texOffs(859, 380).addBox(-4F, -1.5F, -1F, 8F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(16F, -12.5F, 95F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("large_rear_supply_case_body", CubeListBuilder.create().texOffs(635, 224).addBox(-28F, -10F, -19F, 56F, 20F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -10F, 119F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("large_rear_supply_case_lid", CubeListBuilder.create().texOffs(197, 330).addBox(-29F, -1.5F, -20F, 58F, 3F, 40F), PartPose.offsetAndRotation(0F, -21.5F, 119F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("large_rear_supply_case_latch_0", CubeListBuilder.create().texOffs(923, 380).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-22.5F, -18F, 99.5F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("large_rear_supply_case_latch_1", CubeListBuilder.create().texOffs(933, 380).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(22.5F, -18F, 99.5F, 0F, 0F, 0F));
        cargo.addOrReplaceChild("large_rear_supply_case_handle", CubeListBuilder.create().texOffs(881, 380).addBox(-4F, -1.5F, -1F, 8F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -14.5F, 139F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
    /** Articulation at drawbar pivot. All supplies turn with the sled. */
    public void setTrailerPose(float yawRadians, float pitchRadians) {
        float ymax = (float) Math.toRadians(35.0), pmax = (float) Math.toRadians(7.0);
        float y = Math.max(-ymax, Math.min(ymax, yawRadians));
        float p = Math.max(-pmax, Math.min(pmax, pitchRadians));
        sled.yRot = cargo.yRot = y;
        sled.xRot = cargo.xRot = p;
    }
    public void setCargoVisible(boolean visible) { cargo.visible = visible; }
    @Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) { }
    @Override public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha) {
        poseStack.pushPose();
        poseStack.scale(0.25F, 0.25F, 0.25F);
        root.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }
}
