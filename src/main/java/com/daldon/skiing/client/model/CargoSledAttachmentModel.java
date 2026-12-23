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
    public final ModelPart hitch, sled, cargo_1, cargo_2, cargo_3;
    public CargoSledAttachmentModel(ModelPart root) {
        this.root = root;
        this.vehicle = root.getChild("vehicle");
        hitch = vehicle.getChild("hitch");
        sled = vehicle.getChild("sled");
        cargo_1 = vehicle.getChild("cargo_1");
        cargo_2 = vehicle.getChild("cargo_2");
        cargo_3 = vehicle.getChild("cargo_3");
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition vehicle = root.addOrReplaceChild("vehicle", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition hitch = vehicle.addOrReplaceChild("hitch", CubeListBuilder.create(), PartPose.offset(0F, -28F, 113F));
        hitch.addOrReplaceChild("rear_hitch_plate", CubeListBuilder.create().texOffs(419, 382).addBox(-6F, -3F, -2.5F, 12F, 6F, 5F), PartPose.offsetAndRotation(0F, 0F, -7.5F, 0F, 0F, 0F));
        hitch.addOrReplaceChild("hitch_receiver", CubeListBuilder.create().texOffs(533, 382).addBox(-3F, -1F, -3F, 6F, 2F, 6F), PartPose.offsetAndRotation(0F, 0F, -3F, 0F, 0F, 0F));
        hitch.addOrReplaceChild("tow_pin", CubeListBuilder.create().texOffs(1015, 225).addBox(-1F, -3.5F, -1F, 2F, 7F, 2F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        PartDefinition sled = vehicle.addOrReplaceChild("sled", CubeListBuilder.create(), PartPose.offset(0F, -28F, 113F));
        sled.addOrReplaceChild("left_runner_main", CubeListBuilder.create().texOffs(783, 116).addBox(-4F, -2F, -50F, 8F, 4F, 100F), PartPose.offsetAndRotation(-29F, 25F, 105F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_main", CubeListBuilder.create().texOffs(1, 225).addBox(-4F, -2F, -50F, 8F, 4F, 100F), PartPose.offsetAndRotation(29F, 25F, 105F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_runner_front_rise", CubeListBuilder.create().texOffs(455, 382).addBox(-3F, -2F, -3.5F, 6F, 4F, 7F), PartPose.offsetAndRotation(-29F, 23F, 52.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_front_rise", CubeListBuilder.create().texOffs(483, 382).addBox(-3F, -2F, -3.5F, 6F, 4F, 7F), PartPose.offsetAndRotation(29F, 23F, 52.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_runner_front_tip", CubeListBuilder.create().texOffs(895, 382).addBox(-2.5F, -1.5F, -2F, 5F, 3F, 4F), PartPose.offsetAndRotation(-29F, 21.5F, 48F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_front_tip", CubeListBuilder.create().texOffs(915, 382).addBox(-2.5F, -1.5F, -2F, 5F, 3F, 4F), PartPose.offsetAndRotation(29F, 21.5F, 48F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_runner_rear_tip", CubeListBuilder.create().texOffs(851, 382).addBox(-3F, -1.5F, -2F, 6F, 3F, 4F), PartPose.offsetAndRotation(-29F, 23.5F, 156F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_runner_rear_tip", CubeListBuilder.create().texOffs(873, 382).addBox(-3F, -1.5F, -2F, 6F, 3F, 4F), PartPose.offsetAndRotation(29F, 23.5F, 156F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_frame_rail", CubeListBuilder.create().texOffs(219, 225).addBox(-2F, -2.5F, -49.5F, 4F, 5F, 99F), PartPose.offsetAndRotation(-27.5F, 21.5F, 105F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_frame_rail", CubeListBuilder.create().texOffs(427, 225).addBox(-2F, -2.5F, -49.5F, 4F, 5F, 99F), PartPose.offsetAndRotation(27.5F, 21.5F, 105F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_support_post_0", CubeListBuilder.create().texOffs(1001, 116).addBox(-1F, -7.5F, -1F, 2F, 15F, 2F), PartPose.offsetAndRotation(-27.5F, 12.5F, 62.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_support_post_0", CubeListBuilder.create().texOffs(1011, 116).addBox(-1F, -7.5F, -1F, 2F, 15F, 2F), PartPose.offsetAndRotation(27.5F, 12.5F, 62.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_support_post_1", CubeListBuilder.create().texOffs(955, 225).addBox(-1F, -7.5F, -1F, 2F, 15F, 2F), PartPose.offsetAndRotation(-27.5F, 12.5F, 94.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_support_post_1", CubeListBuilder.create().texOffs(965, 225).addBox(-1F, -7.5F, -1F, 2F, 15F, 2F), PartPose.offsetAndRotation(27.5F, 12.5F, 94.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_support_post_2", CubeListBuilder.create().texOffs(975, 225).addBox(-1F, -7.5F, -1F, 2F, 15F, 2F), PartPose.offsetAndRotation(-27.5F, 12.5F, 138.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_support_post_2", CubeListBuilder.create().texOffs(985, 225).addBox(-1F, -7.5F, -1F, 2F, 15F, 2F), PartPose.offsetAndRotation(27.5F, 12.5F, 138.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("tub_floor", CubeListBuilder.create().texOffs(445, 116).addBox(-34F, -2F, -50F, 68F, 4F, 100F), PartPose.offsetAndRotation(0F, 4F, 101F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_tub_lower_side", CubeListBuilder.create().texOffs(437, 1).addBox(-2F, -4.5F, -49.5F, 4F, 9F, 99F), PartPose.offsetAndRotation(-34F, -1.5F, 101F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_tub_lower_side", CubeListBuilder.create().texOffs(645, 1).addBox(-2F, -4.5F, -49.5F, 4F, 9F, 99F), PartPose.offsetAndRotation(34F, -1.5F, 101F, 0F, 0F, 0F));
        sled.addOrReplaceChild("front_lower_wall", CubeListBuilder.create().texOffs(1, 382).addBox(-32F, -4.5F, -3F, 64F, 9F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -1.5F, 54.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("rear_lower_wall", CubeListBuilder.create().texOffs(143, 382).addBox(-32F, -4.5F, -3F, 64F, 9F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -1.5F, 147.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_tub_upper_side", CubeListBuilder.create().texOffs(1, 1).addBox(-2F, -4.5F, -52F, 4F, 9F, 104F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-36F, -9.5F, 101F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_tub_upper_side", CubeListBuilder.create().texOffs(219, 1).addBox(-2F, -4.5F, -52F, 4F, 9F, 104F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(36F, -9.5F, 101F, 0F, 0F, 0F));
        sled.addOrReplaceChild("front_upper_wall", CubeListBuilder.create().texOffs(675, 331).addBox(-34F, -4.5F, -3F, 68F, 9F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -9.5F, 52F, 0F, 0F, 0F));
        sled.addOrReplaceChild("rear_upper_wall", CubeListBuilder.create().texOffs(825, 331).addBox(-34F, -4.5F, -3F, 68F, 9F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -9.5F, 150F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_side_rolled_lip", CubeListBuilder.create().texOffs(1, 116).addBox(-3F, -1.5F, -52F, 6F, 3F, 104F), PartPose.offsetAndRotation(-37F, -15.5F, 101F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_side_rolled_lip", CubeListBuilder.create().texOffs(223, 116).addBox(-3F, -1.5F, -52F, 6F, 3F, 104F), PartPose.offsetAndRotation(37F, -15.5F, 101F, 0F, 0F, 0F));
        sled.addOrReplaceChild("front_rolled_lip", CubeListBuilder.create().texOffs(559, 382).addBox(-34F, -1.5F, -2F, 68F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -15.5F, 51F, 0F, 0F, 0F));
        sled.addOrReplaceChild("rear_rolled_lip", CubeListBuilder.create().texOffs(705, 382).addBox(-34F, -1.5F, -2F, 68F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offsetAndRotation(0F, -15.5F, 151F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_tail_reflector", CubeListBuilder.create().texOffs(31, 399).addBox(-3F, -1.5F, -0.5F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-25F, -9.5F, 153.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_tail_reflector", CubeListBuilder.create().texOffs(47, 399).addBox(-3F, -1.5F, -0.5F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(25F, -9.5F, 153.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("tow_swivel_eye", CubeListBuilder.create().texOffs(511, 382).addBox(-2.5F, -2F, -2.5F, 5F, 4F, 5F), PartPose.offsetAndRotation(0F, 0F, 0F, 0F, 0F, 0F));
        sled.addOrReplaceChild("drawbar_yoke", CubeListBuilder.create().texOffs(975, 331).addBox(-6F, -2.5F, -3F, 12F, 5F, 6F), PartPose.offsetAndRotation(0F, 7.5F, 12F, 0F, 0F, 0F));
        sled.addOrReplaceChild("drawbar_neck", CubeListBuilder.create().texOffs(983, 1).addBox(-1.5F, -1.5F, -7F, 3F, 3F, 14F), PartPose.offsetAndRotation(0F, 3.75F, 6F, -0.558599F, 0F, 0F));
        sled.addOrReplaceChild("left_a_frame", CubeListBuilder.create().texOffs(1, 331).addBox(-1.5F, -1.5F, -23F, 3F, 3F, 46F), PartPose.offsetAndRotation(-14.5F, 7.5F, 32F, 0F, -0.506674F, 0F));
        sled.addOrReplaceChild("right_a_frame", CubeListBuilder.create().texOffs(101, 331).addBox(-1.5F, -1.5F, -23F, 3F, 3F, 46F), PartPose.offsetAndRotation(14.5F, 7.5F, 32F, 0F, 0.506674F, 0F));
        sled.addOrReplaceChild("drawbar_crossbrace", CubeListBuilder.create().texOffs(285, 382).addBox(-30F, -2.5F, -3F, 60F, 5F, 6F), PartPose.offsetAndRotation(0F, 7.5F, 52F, 0F, 0F, 0F));
        sled.addOrReplaceChild("left_drawbar_support", CubeListBuilder.create().texOffs(995, 225).addBox(-1F, -6.5F, -1F, 2F, 13F, 2F), PartPose.offsetAndRotation(-27.5F, 15.5F, 51.5F, 0F, 0F, 0F));
        sled.addOrReplaceChild("right_drawbar_support", CubeListBuilder.create().texOffs(1005, 225).addBox(-1F, -6.5F, -1F, 2F, 13F, 2F), PartPose.offsetAndRotation(27.5F, 15.5F, 51.5F, 0F, 0F, 0F));
        PartDefinition cargo_1 = vehicle.addOrReplaceChild("cargo_1", CubeListBuilder.create(), PartPose.offset(0F, -28F, 113F));
        cargo_1.addOrReplaceChild("olive_supply_case_body", CubeListBuilder.create().texOffs(853, 1).addBox(-14F, -11F, -18F, 28F, 22F, 36F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-16F, -9F, 77F, 0F, 0F, 0F));
        cargo_1.addOrReplaceChild("olive_supply_case_lid", CubeListBuilder.create().texOffs(399, 331).addBox(-15F, -1.5F, -19F, 30F, 3F, 38F), PartPose.offsetAndRotation(-16F, -21.5F, 77F, 0F, 0F, 0F));
        cargo_1.addOrReplaceChild("olive_supply_case_latch_0", CubeListBuilder.create().texOffs(1013, 331).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-24.5F, -18F, 58.5F, 0F, 0F, 0F));
        cargo_1.addOrReplaceChild("olive_supply_case_latch_1", CubeListBuilder.create().texOffs(1001, 382).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-7.5F, -18F, 58.5F, 0F, 0F, 0F));
        cargo_1.addOrReplaceChild("olive_supply_case_handle", CubeListBuilder.create().texOffs(935, 382).addBox(-4F, -1.5F, -1F, 8F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-16F, -14.5F, 96F, 0F, 0F, 0F));
        PartDefinition cargo_2 = vehicle.addOrReplaceChild("cargo_2", CubeListBuilder.create(), PartPose.offset(0F, -28F, 113F));
        cargo_2.addOrReplaceChild("charcoal_supply_case_body", CubeListBuilder.create().texOffs(825, 225).addBox(-14F, -9F, -18F, 28F, 18F, 36F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(16F, -7F, 77F, 0F, 0F, 0F));
        cargo_2.addOrReplaceChild("charcoal_supply_case_lid", CubeListBuilder.create().texOffs(537, 331).addBox(-15F, -1.5F, -19F, 30F, 3F, 38F), PartPose.offsetAndRotation(16F, -17.5F, 77F, 0F, 0F, 0F));
        cargo_2.addOrReplaceChild("charcoal_supply_case_latch_0", CubeListBuilder.create().texOffs(1011, 382).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(7.5F, -14F, 58.5F, 0F, 0F, 0F));
        cargo_2.addOrReplaceChild("charcoal_supply_case_latch_1", CubeListBuilder.create().texOffs(1, 399).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(24.5F, -14F, 58.5F, 0F, 0F, 0F));
        cargo_2.addOrReplaceChild("charcoal_supply_case_handle", CubeListBuilder.create().texOffs(957, 382).addBox(-4F, -1.5F, -1F, 8F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(16F, -10.5F, 96F, 0F, 0F, 0F));
        PartDefinition cargo_3 = vehicle.addOrReplaceChild("cargo_3", CubeListBuilder.create(), PartPose.offset(0F, -28F, 113F));
        cargo_3.addOrReplaceChild("large_rear_supply_case_body", CubeListBuilder.create().texOffs(635, 225).addBox(-28F, -10F, -19F, 56F, 20F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -8F, 120F, 0F, 0F, 0F));
        cargo_3.addOrReplaceChild("large_rear_supply_case_lid", CubeListBuilder.create().texOffs(201, 331).addBox(-29F, -1.5F, -20F, 58F, 3F, 40F), PartPose.offsetAndRotation(0F, -19.5F, 120F, 0F, 0F, 0F));
        cargo_3.addOrReplaceChild("large_rear_supply_case_latch_0", CubeListBuilder.create().texOffs(11, 399).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-22.5F, -16F, 100.5F, 0F, 0F, 0F));
        cargo_3.addOrReplaceChild("large_rear_supply_case_latch_1", CubeListBuilder.create().texOffs(21, 399).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(22.5F, -16F, 100.5F, 0F, 0F, 0F));
        cargo_3.addOrReplaceChild("large_rear_supply_case_handle", CubeListBuilder.create().texOffs(979, 382).addBox(-4F, -1.5F, -1F, 8F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(0F, -12.5F, 140F, 0F, 0F, 0F));
        return LayerDefinition.create(mesh, 1024, 512);
    }
    /** Articulation at drawbar pivot. All supplies turn with the sled. */
    public void setTrailerPose(float yawRadians, float pitchRadians) {
        float ymax = (float) Math.toRadians(35.0), pmax = (float) Math.toRadians(7.0);
        float y = Math.max(-ymax, Math.min(ymax, yawRadians));
        float p = Math.max(-pmax, Math.min(pmax, pitchRadians));
        sled.yRot = cargo_1.yRot = cargo_2.yRot = cargo_3.yRot = y;
        sled.xRot = cargo_1.xRot = cargo_2.xRot = cargo_3.xRot = p;
    }
    public void showDrawbar(boolean show){
        for(String name:new String[]{"tow_swivel_eye","drawbar_yoke","drawbar_neck","left_a_frame","right_a_frame"})sled.getChild(name).visible=show;
    }
    public void renderHitch(PoseStack pose,VertexConsumer v,int light,int overlay){
        pose.pushPose();pose.scale(.25f,.25f,.25f);vehicle.translateAndRotate(pose);
        hitch.visible=true;hitch.render(pose,v,light,overlay);pose.popPose();
    }
    public void setCargoVisible(boolean visible) { setCargoStage(visible ? 3 : 0); }
    /** 0 = empty, 1..3 = cumulative supply cases. */
    public void setCargoStage(int stage) {
        int n = Math.max(0, Math.min(3, stage));
        cargo_1.visible = n >= 1;
        cargo_2.visible = n >= 2;
        cargo_3.visible = n >= 3;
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
