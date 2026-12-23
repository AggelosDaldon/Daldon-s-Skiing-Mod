package com.daldon.skiing.client.model;

import java.util.Set;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Original animation-ready 4x4 asset. Forge 1.20.1 official mappings. */
public final class NordicVintageTrailerModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("daldonsskiing", "nordic_vintage_trailer"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation("daldonsskiing", "textures/entity/nordic_vintage_4x4.png");
    private final ModelPart root, vehicle;
    public final ModelPart trailer_chassis, trailer_cargo_1, trailer_cargo_2, trailer_cargo_3, trailer_left_wheel, trailer_right_wheel;
    public final ModelPart trailerArticulation;
    private int cargoStage;
    public NordicVintageTrailerModel(ModelPart root) {
        this.root = root;
        this.vehicle = root.getChild("vehicle");
        this.trailerArticulation = vehicle.getChild("trailer_articulation");
        trailer_chassis = trailerArticulation.getChild("trailer_chassis");
        trailer_cargo_1 = trailerArticulation.getChild("trailer_cargo_1");
        trailer_cargo_2 = trailerArticulation.getChild("trailer_cargo_2");
        trailer_cargo_3 = trailerArticulation.getChild("trailer_cargo_3");
        trailer_left_wheel = trailerArticulation.getChild("trailer_left_wheel");
        trailer_right_wheel = trailerArticulation.getChild("trailer_right_wheel");
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition vehicle = mesh.getRoot().addOrReplaceChild("vehicle", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition rig = vehicle.addOrReplaceChild("trailer_articulation", CubeListBuilder.create(), PartPose.offset(0F, -38F, 126.5F));
        PartDefinition trailer_chassis = rig.addOrReplaceChild("trailer_chassis", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_trailer_chassis_0(trailer_chassis);
        PartDefinition trailer_cargo_1 = rig.addOrReplaceChild("trailer_cargo_1", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_trailer_cargo_1_0(trailer_cargo_1);
        PartDefinition trailer_cargo_2 = rig.addOrReplaceChild("trailer_cargo_2", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_trailer_cargo_2_0(trailer_cargo_2);
        PartDefinition trailer_cargo_3 = rig.addOrReplaceChild("trailer_cargo_3", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_trailer_cargo_3_0(trailer_cargo_3);
        PartDefinition trailer_left_wheel = rig.addOrReplaceChild("trailer_left_wheel", CubeListBuilder.create(), PartPose.offset(-52F, 15F, 143F));
        add_trailer_left_wheel_0(trailer_left_wheel);
        PartDefinition trailer_right_wheel = rig.addOrReplaceChild("trailer_right_wheel", CubeListBuilder.create(), PartPose.offset(52F, 15F, 143F));
        add_trailer_right_wheel_0(trailer_right_wheel);
        return LayerDefinition.create(mesh,2048,2048);
    }
    private static void add_trailer_chassis_0(PartDefinition g) {
        g.addOrReplaceChild("trailer_swivel_eye", CubeListBuilder.create().texOffs(685,1422).addBox(-3.5F, -2F, -3.5F, 7F, 4F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("trailer_tongue", CubeListBuilder.create().texOffs(1041,1091).addBox(-4.5F, -2.5F, -19.5F, 9F, 5F, 39F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 21F));
        g.addOrReplaceChild("trailer_yoke", CubeListBuilder.create().texOffs(1701,1369).addBox(-7F, -4F, -4F, 14F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 1F, 41.5F));
        g.addOrReplaceChild("trailer_drawbar_-1", CubeListBuilder.create().texOffs(349,744).addBox(-2F, -2F, -29.5F, 4F, 4F, 59F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-15.5F, 2.5F, 68F, -0.05115F, -0.440751F, 0F));
        g.addOrReplaceChild("trailer_drawbar_1", CubeListBuilder.create().texOffs(477,744).addBox(-2F, -2F, -29.5F, 4F, 4F, 59F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(15.5F, 2.5F, 68F, -0.05115F, 0.440751F, 0F));
        g.addOrReplaceChild("trailer_drawbar_crossbrace", CubeListBuilder.create().texOffs(625,1406).addBox(-33F, -3F, -3.5F, 66F, 6F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 4F, 95F));
        g.addOrReplaceChild("trailer_deck", CubeListBuilder.create().texOffs(1255,372).addBox(-42F, -2.5F, -49F, 84F, 5F, 98F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -4.5F, 141.5F));
        g.addOrReplaceChild("left_trailer_rail", CubeListBuilder.create().texOffs(1,491).addBox(-2.5F, -2.5F, -47F, 5F, 5F, 94F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-28F, 0.5F, 141.5F));
        g.addOrReplaceChild("left_trailer_sidewall", CubeListBuilder.create().texOffs(1409,223).addBox(-2F, -10F, -49F, 4F, 20F, 98F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-44F, -17F, 141.5F));
        g.addOrReplaceChild("left_trailer_top_rail", CubeListBuilder.create().texOffs(1621,372).addBox(-3F, -1.5F, -50F, 6F, 3F, 100F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-44F, -28.5F, 141.5F));
        g.addOrReplaceChild("left_trailer_fender", CubeListBuilder.create().texOffs(1911,744).addBox(-7F, -2.5F, -25F, 14F, 5F, 50F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-53F, -11.5F, 143.5F));
        g.addOrReplaceChild("right_trailer_rail", CubeListBuilder.create().texOffs(201,491).addBox(-2.5F, -2.5F, -47F, 5F, 5F, 94F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(28F, 0.5F, 141.5F));
        g.addOrReplaceChild("right_trailer_sidewall", CubeListBuilder.create().texOffs(1615,223).addBox(-2F, -10F, -49F, 4F, 20F, 98F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(44F, -17F, 141.5F));
        g.addOrReplaceChild("right_trailer_top_rail", CubeListBuilder.create().texOffs(1835,372).addBox(-3F, -1.5F, -50F, 6F, 3F, 100F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(44F, -28.5F, 141.5F));
        g.addOrReplaceChild("right_trailer_fender", CubeListBuilder.create().texOffs(463,873).addBox(-7F, -2.5F, -25F, 14F, 5F, 50F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(53F, -11.5F, 143.5F));
        g.addOrReplaceChild("trailer_front_wall", CubeListBuilder.create().texOffs(1867,1289).addBox(-42F, -10F, -2F, 84F, 20F, 4F, Set.of(Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -17F, 94.5F));
        g.addOrReplaceChild("trailer_rear_wall", CubeListBuilder.create().texOffs(233,1319).addBox(-42F, -10F, -2F, 84F, 20F, 4F, Set.of(Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -17F, 188.5F));
        g.addOrReplaceChild("trailer_rear_top", CubeListBuilder.create().texOffs(1487,1435).addBox(-41F, -1.5F, -2.5F, 82F, 3F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -28.5F, 189F));
        g.addOrReplaceChild("trailer_front_top", CubeListBuilder.create().texOffs(1663,1435).addBox(-41F, -1.5F, -2.5F, 82F, 3F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -28.5F, 94F));
        g.addOrReplaceChild("trailer_axle", CubeListBuilder.create().texOffs(841,1422).addBox(-46F, -2.5F, -2.5F, 92F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 15.5F, 143F));
        g.addOrReplaceChild("left_trailer_suspension", CubeListBuilder.create().texOffs(1181,1345).addBox(-3F, -5F, -5.5F, 6F, 10F, 11F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-28F, 8F, 143F));
        g.addOrReplaceChild("left_trailer_taillamp", CubeListBuilder.create().texOffs(2021,1446).addBox(-4F, -2.5F, -0.5F, 8F, 5F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-36F, -19.5F, 191F));
        g.addOrReplaceChild("right_trailer_suspension", CubeListBuilder.create().texOffs(1217,1345).addBox(-3F, -5F, -5.5F, 6F, 10F, 11F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(28F, 8F, 143F));
        g.addOrReplaceChild("right_trailer_taillamp", CubeListBuilder.create().texOffs(1,1456).addBox(-4F, -2.5F, -0.5F, 8F, 5F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(36F, -19.5F, 191F));
    }
    private static void add_trailer_cargo_1_0(PartDefinition g) {
        g.addOrReplaceChild("trailer_olive_case_body", CubeListBuilder.create().texOffs(1,931).addBox(-18F, -10F, -17F, 36F, 20F, 34F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-20F, -17F, 115.5F));
        g.addOrReplaceChild("trailer_olive_case_lid", CubeListBuilder.create().texOffs(1595,1137).addBox(-19F, -1.5F, -18F, 38F, 3F, 36F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-20F, -28.5F, 115.5F));
        g.addOrReplaceChild("trailer_olive_case_latch_0", CubeListBuilder.create().texOffs(339,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-32.5F, -25F, 98F));
        g.addOrReplaceChild("trailer_olive_case_latch_1", CubeListBuilder.create().texOffs(349,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, -25F, 98F));
        g.addOrReplaceChild("trailer_olive_case_handle", CubeListBuilder.create().texOffs(1795,1456).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-20F, -20.5F, 133F));
    }
    private static void add_trailer_cargo_2_0(PartDefinition g) {
        g.addOrReplaceChild("trailer_tall_gray_case_body", CubeListBuilder.create().texOffs(475,811).addBox(-18F, -13F, -17F, 36F, 26F, 34F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -20F, 115.5F));
        g.addOrReplaceChild("trailer_tall_gray_case_lid", CubeListBuilder.create().texOffs(1745,1137).addBox(-19F, -1.5F, -18F, 38F, 3F, 36F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -34.5F, 115.5F));
        g.addOrReplaceChild("trailer_tall_gray_case_latch_0", CubeListBuilder.create().texOffs(359,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, -31F, 98F));
        g.addOrReplaceChild("trailer_tall_gray_case_latch_1", CubeListBuilder.create().texOffs(369,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(32.5F, -31F, 98F));
        g.addOrReplaceChild("trailer_tall_gray_case_handle", CubeListBuilder.create().texOffs(1819,1456).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -26.5F, 133F));
    }
    private static void add_trailer_cargo_3_0(PartDefinition g) {
        g.addOrReplaceChild("trailer_long_tan_crate_body", CubeListBuilder.create().texOffs(1675,674).addBox(-26F, -11.5F, -21F, 52F, 23F, 42F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-12F, -18.5F, 158.5F));
        g.addOrReplaceChild("trailer_long_tan_crate_lid", CubeListBuilder.create().texOffs(829,1041).addBox(-27F, -1.5F, -22F, 54F, 3F, 44F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-12F, -31.5F, 158.5F));
        g.addOrReplaceChild("trailer_long_tan_crate_latch_0", CubeListBuilder.create().texOffs(379,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-32.5F, -28F, 137F));
        g.addOrReplaceChild("trailer_long_tan_crate_latch_1", CubeListBuilder.create().texOffs(389,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(8.5F, -28F, 137F));
        g.addOrReplaceChild("trailer_long_tan_crate_handle", CubeListBuilder.create().texOffs(1843,1456).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-12F, -23.5F, 180F));
        g.addOrReplaceChild("trailer_red_kit_body", CubeListBuilder.create().texOffs(407,987).addBox(-10F, -9.5F, -16.5F, 20F, 19F, 33F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(28F, -16.5F, 159F));
        g.addOrReplaceChild("trailer_red_kit_lid", CubeListBuilder.create().texOffs(79,1179).addBox(-11F, -1.5F, -17.5F, 22F, 3F, 35F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(28F, -27.5F, 159F));
        g.addOrReplaceChild("trailer_red_kit_latch_0", CubeListBuilder.create().texOffs(399,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(23.5F, -24F, 142F));
        g.addOrReplaceChild("trailer_red_kit_latch_1", CubeListBuilder.create().texOffs(409,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(32.5F, -24F, 142F));
        g.addOrReplaceChild("trailer_red_kit_handle", CubeListBuilder.create().texOffs(1867,1456).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(28F, -19.5F, 176F));
    }
    private static void add_trailer_left_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("trailer_left_wheel_tire_0", CubeListBuilder.create().texOffs(1485,1369).addBox(-6F, -1F, -7F, 12F, 2F, 14F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 21F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_1", CubeListBuilder.create().texOffs(687,1319).addBox(-6F, -1F, -11F, 12F, 2F, 22F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 19F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_2", CubeListBuilder.create().texOffs(1925,1220).addBox(-6F, -1F, -14F, 12F, 2F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 17F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_3", CubeListBuilder.create().texOffs(1943,1179).addBox(-6F, -1F, -16F, 12F, 2F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 15F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_4", CubeListBuilder.create().texOffs(195,1179).addBox(-6F, -1F, -18F, 12F, 2F, 36F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 13F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_5", CubeListBuilder.create().texOffs(977,1137).addBox(-6F, -1F, -19F, 12F, 2F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 11F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_6", CubeListBuilder.create().texOffs(1139,1091).addBox(-6F, -1F, -20F, 12F, 2F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 9F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_7", CubeListBuilder.create().texOffs(1927,987).addBox(-6F, -2F, -21F, 12F, 4F, 42F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 6F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_8", CubeListBuilder.create().texOffs(1935,931).addBox(-6F, -4F, -22F, 12F, 8F, 44F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_9", CubeListBuilder.create().texOffs(1027,1041).addBox(-6F, -2F, -21F, 12F, 4F, 42F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -6F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_10", CubeListBuilder.create().texOffs(1245,1091).addBox(-6F, -1F, -20F, 12F, 2F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -9F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_11", CubeListBuilder.create().texOffs(1079,1137).addBox(-6F, -1F, -19F, 12F, 2F, 38F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -11F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_12", CubeListBuilder.create().texOffs(293,1179).addBox(-6F, -1F, -18F, 12F, 2F, 36F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -13F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_13", CubeListBuilder.create().texOffs(111,1220).addBox(-6F, -1F, -16F, 12F, 2F, 32F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -15F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_14", CubeListBuilder.create().texOffs(277,1256).addBox(-6F, -1F, -14F, 12F, 2F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -17F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_15", CubeListBuilder.create().texOffs(757,1319).addBox(-6F, -1F, -11F, 12F, 2F, 22F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -19F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_tire_16", CubeListBuilder.create().texOffs(1539,1369).addBox(-6F, -1F, -7F, 12F, 2F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -21F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_0", CubeListBuilder.create().texOffs(1509,1406).addBox(-1F, -1F, -5F, 2F, 2F, 10F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, 11F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_1", CubeListBuilder.create().texOffs(547,1369).addBox(-1F, -1F, -8F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, 9F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_2", CubeListBuilder.create().texOffs(997,1345).addBox(-1F, -1F, -10F, 2F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, 7F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_3", CubeListBuilder.create().texOffs(967,1319).addBox(-1F, -1F, -11F, 2F, 2F, 22F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, 5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_4", CubeListBuilder.create().texOffs(1541,1220).addBox(-1F, -4F, -12F, 2F, 8F, 24F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, 0F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_5", CubeListBuilder.create().texOffs(1017,1319).addBox(-1F, -1F, -11F, 2F, 2F, 22F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, -5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_6", CubeListBuilder.create().texOffs(1043,1345).addBox(-1F, -1F, -10F, 2F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, -7F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_7", CubeListBuilder.create().texOffs(585,1369).addBox(-1F, -1F, -8F, 2F, 2F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, -9F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_rim_8", CubeListBuilder.create().texOffs(1535,1406).addBox(-1F, -1F, -5F, 2F, 2F, 10F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, -11F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_hub", CubeListBuilder.create().texOffs(1869,1369).addBox(-1F, -4F, -4F, 2F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-9F, 0F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_lug_low0", CubeListBuilder.create().texOffs(1037,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-4F, 22.5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_lug_top0", CubeListBuilder.create().texOffs(1059,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-4F, -22.5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_lug_front0", CubeListBuilder.create().texOffs(1757,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(-4F, 0F, -22.5F));
        g.addOrReplaceChild("trailer_left_wheel_lug_back0", CubeListBuilder.create().texOffs(1769,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-4F, 0F, 22.5F));
        g.addOrReplaceChild("trailer_left_wheel_lug_low1", CubeListBuilder.create().texOffs(1081,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, 22.5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_lug_top1", CubeListBuilder.create().texOffs(1103,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -22.5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_lug_front1", CubeListBuilder.create().texOffs(1781,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, 0F, -22.5F));
        g.addOrReplaceChild("trailer_left_wheel_lug_back1", CubeListBuilder.create().texOffs(1793,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 0F, 22.5F));
        g.addOrReplaceChild("trailer_left_wheel_lug_low2", CubeListBuilder.create().texOffs(1125,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(4F, 22.5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_lug_top2", CubeListBuilder.create().texOffs(1147,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(4F, -22.5F, 0F));
        g.addOrReplaceChild("trailer_left_wheel_lug_front2", CubeListBuilder.create().texOffs(1805,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(4F, 0F, -22.5F));
        g.addOrReplaceChild("trailer_left_wheel_lug_back2", CubeListBuilder.create().texOffs(1817,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(4F, 0F, 22.5F));
    }
    private static void add_trailer_right_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("trailer_right_wheel_tire_0", CubeListBuilder.create().texOffs(1593,1369).addBox(-6F, -1F, -7F, 12F, 2F, 14F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 21F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_1", CubeListBuilder.create().texOffs(827,1319).addBox(-6F, -1F, -11F, 12F, 2F, 22F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 19F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_2", CubeListBuilder.create().texOffs(359,1256).addBox(-6F, -1F, -14F, 12F, 2F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 17F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_3", CubeListBuilder.create().texOffs(201,1220).addBox(-6F, -1F, -16F, 12F, 2F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 15F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_4", CubeListBuilder.create().texOffs(391,1179).addBox(-6F, -1F, -18F, 12F, 2F, 36F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 13F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_5", CubeListBuilder.create().texOffs(1181,1137).addBox(-6F, -1F, -19F, 12F, 2F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 11F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_6", CubeListBuilder.create().texOffs(1351,1091).addBox(-6F, -1F, -20F, 12F, 2F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 9F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_7", CubeListBuilder.create().texOffs(1137,1041).addBox(-6F, -2F, -21F, 12F, 4F, 42F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 6F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_8", CubeListBuilder.create().texOffs(293,987).addBox(-6F, -4F, -22F, 12F, 8F, 44F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_9", CubeListBuilder.create().texOffs(1247,1041).addBox(-6F, -2F, -21F, 12F, 4F, 42F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -6F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_10", CubeListBuilder.create().texOffs(1457,1091).addBox(-6F, -1F, -20F, 12F, 2F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -9F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_11", CubeListBuilder.create().texOffs(1283,1137).addBox(-6F, -1F, -19F, 12F, 2F, 38F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -11F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_12", CubeListBuilder.create().texOffs(489,1179).addBox(-6F, -1F, -18F, 12F, 2F, 36F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -13F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_13", CubeListBuilder.create().texOffs(291,1220).addBox(-6F, -1F, -16F, 12F, 2F, 32F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -15F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_14", CubeListBuilder.create().texOffs(441,1256).addBox(-6F, -1F, -14F, 12F, 2F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -17F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_15", CubeListBuilder.create().texOffs(897,1319).addBox(-6F, -1F, -11F, 12F, 2F, 22F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -19F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_tire_16", CubeListBuilder.create().texOffs(1647,1369).addBox(-6F, -1F, -7F, 12F, 2F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -21F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_0", CubeListBuilder.create().texOffs(1561,1406).addBox(-1F, -1F, -5F, 2F, 2F, 10F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, 11F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_1", CubeListBuilder.create().texOffs(623,1369).addBox(-1F, -1F, -8F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, 9F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_2", CubeListBuilder.create().texOffs(1089,1345).addBox(-1F, -1F, -10F, 2F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, 7F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_3", CubeListBuilder.create().texOffs(1067,1319).addBox(-1F, -1F, -11F, 2F, 2F, 22F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, 5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_4", CubeListBuilder.create().texOffs(1595,1220).addBox(-1F, -4F, -12F, 2F, 8F, 24F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, 0F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_5", CubeListBuilder.create().texOffs(1117,1319).addBox(-1F, -1F, -11F, 2F, 2F, 22F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, -5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_6", CubeListBuilder.create().texOffs(1135,1345).addBox(-1F, -1F, -10F, 2F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, -7F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_7", CubeListBuilder.create().texOffs(661,1369).addBox(-1F, -1F, -8F, 2F, 2F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, -9F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_rim_8", CubeListBuilder.create().texOffs(1587,1406).addBox(-1F, -1F, -5F, 2F, 2F, 10F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, -11F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_hub", CubeListBuilder.create().texOffs(1891,1369).addBox(-1F, -4F, -4F, 2F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(9F, 0F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_lug_low0", CubeListBuilder.create().texOffs(1169,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-4F, 22.5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_lug_top0", CubeListBuilder.create().texOffs(1191,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-4F, -22.5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_lug_front0", CubeListBuilder.create().texOffs(1829,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(-4F, 0F, -22.5F));
        g.addOrReplaceChild("trailer_right_wheel_lug_back0", CubeListBuilder.create().texOffs(1841,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-4F, 0F, 22.5F));
        g.addOrReplaceChild("trailer_right_wheel_lug_low1", CubeListBuilder.create().texOffs(1213,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, 22.5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_lug_top1", CubeListBuilder.create().texOffs(1235,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -22.5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_lug_front1", CubeListBuilder.create().texOffs(1853,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, 0F, -22.5F));
        g.addOrReplaceChild("trailer_right_wheel_lug_back1", CubeListBuilder.create().texOffs(1865,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 0F, 22.5F));
        g.addOrReplaceChild("trailer_right_wheel_lug_low2", CubeListBuilder.create().texOffs(1257,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(4F, 22.5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_lug_top2", CubeListBuilder.create().texOffs(1279,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(4F, -22.5F, 0F));
        g.addOrReplaceChild("trailer_right_wheel_lug_front2", CubeListBuilder.create().texOffs(1877,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(4F, 0F, -22.5F));
        g.addOrReplaceChild("trailer_right_wheel_lug_back2", CubeListBuilder.create().texOffs(1889,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(4F, 0F, 22.5F));
    }
    private static float unit(float p) { return Math.max(0F, Math.min(1F, p)); }
    private static float limit(float p,float degrees) { float m=(float)Math.toRadians(degrees);return Math.max(-m,Math.min(m,p)); }
    private void begin(PoseStack pose) { pose.pushPose(); pose.scale(.25F,.25F,.25F); root.translateAndRotate(pose); vehicle.translateAndRotate(pose); }
    @Override public void setupAnim(T entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch) { }

    /** All cargo and spinning wheels inherit the real drawbar pivot. */
    public void setTrailerPose(float yawRadians,float pitchRadians) {
        trailerArticulation.yRot=limit(yawRadians,35F);trailerArticulation.xRot=-limit(pitchRadians,7F);
    }
    public void setWheelRoll(float forwardRadians) { trailer_left_wheel.xRot=trailer_right_wheel.xRot=forwardRadians; }
    public void setCargoStage(int stage) { cargoStage=Math.max(0,Math.min(3,stage)); }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer buffer,int light,int overlay,float r,float g,float b,float a) {
        trailer_cargo_1.visible=cargoStage>=1;trailer_cargo_2.visible=cargoStage>=2;trailer_cargo_3.visible=cargoStage>=3;
        begin(pose);trailerArticulation.render(pose,buffer,light,overlay,r,g,b,a);pose.popPose();
    }
}
