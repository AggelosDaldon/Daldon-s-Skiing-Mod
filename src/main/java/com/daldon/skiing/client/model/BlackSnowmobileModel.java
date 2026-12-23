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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import java.util.Set;

/** Non-overlapping cuboids; 4x UV grid rendered at 1/4 scale. Forge 1.20.1. */
public final class BlackSnowmobileModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
        new ResourceLocation("daldonsskiing", "black_snowmobile"), "main");
    public static final ResourceLocation TEXTURE =
        new ResourceLocation("daldonsskiing", "textures/entity/black_snowmobile.png");
    private final ModelPart root, vehicle;
    private final ModelPart[] paintParts, headlights;
    private final ModelPart[] upperTread=new ModelPart[9], lowerTread=new ModelPart[9];
    private final float[] treadZ=new float[9];
    public final ModelPart body, track, leftSki, rightSki, steering;
    public BlackSnowmobileModel(ModelPart root) {
        this.root = root;
        vehicle = root.getChild("vehicle");
        body = vehicle.getChild("body");
        track = vehicle.getChild("track");
        leftSki = vehicle.getChild("left_ski");
        rightSki = vehicle.getChild("right_ski");
        steering = vehicle.getChild("steering");
        for(int i=0;i<9;i++){
            int index=-4+3*i;
            upperTread[i]=track.getChild("top_track_lug_"+index);
            lowerTread[i]=track.getChild("bottom_track_lug_"+index);
            treadZ[i]=lowerTread[i].z;
        }
        paintParts = new ModelPart[]{body.getChild("hood_center_crown"), body.getChild("hood_tip_cap"),
            body.getChild("hood_primary"), body.getChild("left_hood_shoulder"), body.getChild("right_hood_shoulder"),
            body.getChild("left_side_lower_fairing"),body.getChild("right_side_lower_fairing")};
        headlights = new ModelPart[]{body.getChild("left_headlight_reflector"),body.getChild("right_headlight_reflector")};
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition vehicle = root.addOrReplaceChild("vehicle", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition body = vehicle.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_body(body);
        PartDefinition track = vehicle.addOrReplaceChild("track", CubeListBuilder.create(), PartPose.offset(0F, -16F, 32F));
        add_track(track);
        PartDefinition left_ski = vehicle.addOrReplaceChild("left_ski", CubeListBuilder.create(), PartPose.offset(-36F, -8F, -72F));
        add_left_ski(left_ski);
        PartDefinition right_ski = vehicle.addOrReplaceChild("right_ski", CubeListBuilder.create(), PartPose.offset(36F, -8F, -72F));
        add_right_ski(right_ski);
        PartDefinition steering = vehicle.addOrReplaceChild("steering", CubeListBuilder.create(), PartPose.offset(0F, -60F, -12F));
        add_steering(steering);
        return LayerDefinition.create(mesh, 1024, 2048);
    }
    private static void add_body(PartDefinition group) {
        build_body_0(group);
        build_body_1(group);
        build_body_2(group);
        build_body_3(group);
    }
    private static void build_body_0(PartDefinition group) {
        group.addOrReplaceChild("hood_center_crown", CubeListBuilder.create()
            .texOffs(373, 794).addBox(-16F, -2F, -26F, 32F, 4F, 52F)
            , PartPose.offsetAndRotation(0F, -58F, -54F, 0.191986F, 0F, 0F));
        group.addOrReplaceChild("hood_tip_cap", CubeListBuilder.create()
            .texOffs(623, 1045).addBox(-20F, -4F, -10F, 40F, 8F, 20F)
            , PartPose.offsetAndRotation(0F, -48F, -90F, 0.279253F, 0F, 0F));
        group.addOrReplaceChild("windshield_glass", CubeListBuilder.create()
            .texOffs(949, 1077).addBox(-14F, -20F, -2F, 28F, 20F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -68F, -26F, -0.488692F, 0F, 0F));
        group.addOrReplaceChild("windshield_base", CubeListBuilder.create()
            .texOffs(473, 1260).addBox(-20F, -2F, -4F, 6F, 4F, 8F)
            .texOffs(257, 1310).addBox(-14F, -2F, -4F, 34F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(179, 1320).addBox(14F, -2F, 0F, 6F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(833, 1380).addBox(-14F, -2F, 0F, 28F, 1F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -70F, -28F, 0F, 0F, 0F));
        group.addOrReplaceChild("dash_panel", CubeListBuilder.create()
            .texOffs(345, 1178).addBox(-12F, -2F, -5.8F, 24F, 4F, 12F)
            , PartPose.offsetAndRotation(0F, -70F, -13.2F, 0.20944F, 0F, 0F));
        group.addOrReplaceChild("center_intake", CubeListBuilder.create()
            .texOffs(575, 1355).addBox(-8F, 3F, -2.4F, 16F, 1F, 4F)
            .texOffs(653, 1369).addBox(-8F, 1F, -2.4F, 16F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(691, 1369).addBox(-8F, -2F, -2.4F, 16F, 3F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -44F, -98.6F, 0F, 0F, 0F));
        group.addOrReplaceChild("windshield_top_frame", CubeListBuilder.create()
            .texOffs(557, 1310).addBox(-14F, -24F, -2F, 28F, 4F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -68F, -26F, -0.488692F, 0F, 0F));
        group.addOrReplaceChild("tail_light", CubeListBuilder.create()
            .texOffs(687, 1310).addBox(-12F, -2F, -2.2F, 24F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -40F, 99.2F, 0F, 0F, 0F));
        group.addOrReplaceChild("windshield_side_frame_-4.5", CubeListBuilder.create()
            .texOffs(1007, 1045).addBox(-17.9F, -20F, 1F, 4F, 17F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1013, 234).addBox(-17.9F, -20F, -2F, 4F, 16F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1003, 420).addBox(-17.9F, -20F, -1F, 4F, 15F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST))
            , PartPose.offsetAndRotation(-0.1F, -68F, -26F, -0.488692F, 0F, 0F));
        group.addOrReplaceChild("windshield_side_frame_3.5", CubeListBuilder.create()
            .texOffs(1003, 1).addBox(13.9F, -20F, 1F, 4F, 17F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(995, 1007).addBox(13.9F, -20F, -2F, 4F, 16F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(999, 234).addBox(13.9F, -20F, -1F, 4F, 15F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST))
            , PartPose.offsetAndRotation(0.1F, -68F, -26F, -0.488692F, 0F, 0F));
        group.addOrReplaceChild("fuel_cap", CubeListBuilder.create()
            .texOffs(405, 1260).addBox(-4F, -2F, -4F, 8F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, -62F, -12F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_headlight_reflector", CubeListBuilder.create()
            .texOffs(745, 1310).addBox(-8F, -1.8F, -2.2F, 16F, 4F, 4F)
            , PartPose.offsetAndRotation(-13F, -52.2F, -98.8F, 0.139626F, 0F, 0F));
        group.addOrReplaceChild("right_headlight_reflector", CubeListBuilder.create()
            .texOffs(787, 1310).addBox(-8F, -1.8F, -2.2F, 16F, 4F, 4F)
            , PartPose.offsetAndRotation(15F, -52.2F, -98.8F, 0.139626F, 0F, 0F));
        group.addOrReplaceChild("hood_primary", CubeListBuilder.create()
            .texOffs(123, 727).addBox(-24F, 1F, -28F, 48F, 7F, 56F)
            .texOffs(1, 727).addBox(-24F, -8F, -28F, 4F, 9F, 56F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 854).addBox(-20F, -3F, -23F, 44F, 4F, 51F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(1005, 1197).addBox(20F, -8F, -28F, 4F, 9F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(89, 1330).addBox(-20F, -8F, -24F, 40F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(663, 794).addBox(-20F, -8F, -23F, 4F, 5F, 51F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(543, 794).addBox(16F, -8F, -23F, 8F, 5F, 51F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -52F, -56F, 0.191986F, 0F, 0F));
        group.addOrReplaceChild("nose_fascia", CubeListBuilder.create()
            .texOffs(573, 1133).addBox(-24F, 4F, -10F, 4F, 2F, 18F)
            .texOffs(619, 1133).addBox(-24F, 1F, -10F, 4F, 3F, 17F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(977, 1133).addBox(-24F, -2F, -10F, 4F, 3F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(277, 1157).addBox(-24F, -5F, -10F, 3F, 3F, 15F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(505, 1197).addBox(-24F, -6F, -10F, 3F, 1F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(541, 1197).addBox(-21F, -3F, -9F, 1F, 1F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(451, 1215).addBox(-21F, -5F, -7F, 1F, 2F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(503, 1260).addBox(-21F, -6F, -7F, 1F, 1F, 11F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(793, 1369).addBox(-20F, 3F, -10F, 12F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(111, 1197).addBox(-20F, 5F, -6F, 44F, 1F, 14F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(619, 1215).addBox(-20F, 4F, -4F, 44F, 1F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(207, 1287).addBox(-20F, 3F, -1F, 44F, 1F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(607, 1320).addBox(-20F, 2F, 1F, 44F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(777, 1362).addBox(-20F, 1F, 4F, 44F, 1F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(95, 1375).addBox(-20F, -6F, -7F, 44F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(1, 1375).addBox(-20F, -6F, -6F, 44F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(821, 1369).addBox(-5F, -6F, -10F, 12F, 3F, 1F)
            .texOffs(763, 1369).addBox(-5F, -6F, -9F, 12F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(727, 1369).addBox(8F, 3F, -10F, 16F, 3F, 1F)
            .texOffs(823, 1260).addBox(20F, -3F, -9F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(839, 1260).addBox(20F, -5F, -6F, 4F, 10F, 2F, Set.of(Direction.EAST, Direction.WEST))
            .texOffs(425, 1231).addBox(20F, -6F, -4F, 4F, 10F, 3F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(651, 1347).addBox(20F, -2F, -10F, 4F, 5F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(489, 1274).addBox(20F, -6F, -1F, 4F, 9F, 2F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(457, 1274).addBox(20F, -6F, 1F, 4F, 8F, 3F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(419, 1362).addBox(20F, -2F, 4F, 4F, 3F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(881, 1369).addBox(20F, -5F, 4F, 4F, 3F, 1F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 1385).addBox(20F, -4F, -7F, 4F, 1F, 1F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(771, 1362).addBox(23F, -6F, -10F, 1F, 4F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(763, 1362).addBox(23F, -6F, -9F, 1F, 3F, 2F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -46F, -90F, -0.10472F, 0F, 0F));
        group.addOrReplaceChild("left_hood_shoulder", CubeListBuilder.create()
            .texOffs(881, 420).addBox(-4F, -10F, -28F, 4F, 20F, 56F)
            .texOffs(657, 727).addBox(0F, 4F, -28F, 4F, 6F, 56F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(575, 911).addBox(0F, 3F, -16F, 4F, 1F, 44F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(435, 1077).addBox(0F, 2F, 3F, 4F, 1F, 25F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(687, 1330).addBox(0F, 1F, 22F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(-24F, -46F, -56F, 0.139626F, 0F, 0F));
        group.addOrReplaceChild("right_hood_shoulder", CubeListBuilder.create()
            .texOffs(527, 727).addBox(-4F, 4F, -28F, 8F, 6F, 56F)
            .texOffs(641, 654).addBox(0F, -10F, -28F, 4F, 14F, 56F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(673, 911).addBox(-4F, 3F, -16F, 4F, 1F, 44F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(495, 1077).addBox(-4F, 2F, 3F, 4F, 1F, 25F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(709, 1330).addBox(-4F, 1F, 22F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(24F, -46F, -56F, 0.139626F, 0F, 0F));
        group.addOrReplaceChild("nose_lower_skidplate", CubeListBuilder.create()
            .texOffs(1, 1107).addBox(-20F, -4F, -8F, 40F, 8F, 16F)
            , PartPose.offsetAndRotation(0F, -32F, -96F, -0.20944F, 0F, 0F));
        group.addOrReplaceChild("seat_front_raise", CubeListBuilder.create()
            .texOffs(745, 1045).addBox(-16F, -4F, -10F, 32F, 8F, 20F)
            , PartPose.offsetAndRotation(0F, -60F, 6F, 0.20944F, 0F, 0F));
        group.addOrReplaceChild("seat_rear_bolster", CubeListBuilder.create()
            .texOffs(851, 1045).addBox(-16F, -4.4F, -10F, 32F, 8F, 20F)
            , PartPose.offsetAndRotation(0F, -57.6F, 62F, -0.279253F, 0F, 0F));
    }
    private static void build_body_1(PartDefinition group) {
        group.addOrReplaceChild("left_headlight_housing", CubeListBuilder.create()
            .texOffs(1, 1347).addBox(-8F, -4F, 2F, 16F, 4F, 2F)
            .texOffs(981, 1320).addBox(-8F, -4F, -2F, 16F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(847, 1375).addBox(-8F, -4F, -4F, 16F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-13F, -52F, -94F, 0.139626F, 0F, 0F));
        group.addOrReplaceChild("right_headlight_housing", CubeListBuilder.create()
            .texOffs(39, 1347).addBox(-8F, -4F, 2F, 16F, 4F, 2F)
            .texOffs(385, 1330).addBox(-8F, -4F, -2F, 16F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(885, 1375).addBox(-8F, -4F, -4F, 16F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(15F, -52F, -94F, 0.139626F, 0F, 0F));
        group.addOrReplaceChild("instrument_cowl", CubeListBuilder.create()
            .texOffs(781, 1077).addBox(-18F, 1F, -10F, 2F, 5F, 20F)
            .texOffs(229, 1197).addBox(-16F, 1F, -10F, 34F, 3F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(1, 1133).addBox(16F, 4F, -10F, 2F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(733, 1215).addBox(-16F, 4F, -9F, 32F, 2F, 11F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(97, 1274).addBox(-18F, 0F, -6F, 36F, 1F, 10F)
            .texOffs(431, 1339).addBox(-18F, -4F, -5F, 36F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(949, 1369).addBox(-18F, -6F, -4F, 36F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(85, 1157).addBox(-18F, -6F, -3F, 6F, 6F, 13F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(959, 1362).addBox(-12F, -3F, -3F, 30F, 3F, 1F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(781, 1375).addBox(-12F, -6F, -3F, 30F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(465, 1197).addBox(12F, -5F, -3F, 6F, 2F, 13F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(769, 1380).addBox(-12F, -1F, -2F, 30F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(865, 1197).addBox(12F, -3F, -2F, 6F, 2F, 12F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(333, 1260).addBox(12F, -1F, -1F, 6F, 1F, 11F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(369, 1260).addBox(12F, -6F, -1F, 6F, 1F, 11F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(647, 1287).addBox(-12F, -1F, 0F, 24F, 1F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(875, 1215).addBox(-16F, 1F, 2F, 12F, 5F, 8F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(945, 1380).addBox(-4F, 5F, 2F, 20F, 1F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            .texOffs(291, 1260).addBox(4F, 1F, 2F, 12F, 4F, 8F, Set.of(Direction.SOUTH, Direction.WEST))
            .texOffs(391, 1274).addBox(16F, 1F, 2F, 2F, 3F, 8F, Set.of(Direction.SOUTH, Direction.EAST))
            .texOffs(623, 1310).addBox(-12F, -2F, 3F, 24F, 1F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(913, 1310).addBox(4F, 5F, 3F, 12F, 1F, 7F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(427, 1330).addBox(-18F, 0F, 4F, 14F, 1F, 6F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(469, 1330).addBox(4F, 0F, 4F, 14F, 1F, 6F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(945, 1339).addBox(-12F, -3F, 5F, 24F, 1F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(977, 1355).addBox(-4F, 5F, 6F, 8F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(503, 1369).addBox(-12F, -4F, 7F, 24F, 1F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(951, 1375).addBox(-12F, -1F, 8F, 8F, 1F, 2F, Set.of(Direction.SOUTH, Direction.EAST))
            .texOffs(973, 1375).addBox(4F, -1F, 8F, 8F, 1F, 2F, Set.of(Direction.SOUTH, Direction.WEST))
            .texOffs(893, 1380).addBox(-12F, -5F, 9F, 24F, 1F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -66F, -18F, -0.226893F, 0F, 0F));
        group.addOrReplaceChild("tank_top", CubeListBuilder.create()
            .texOffs(115, 1107).addBox(-16F, 3F, -14F, 32F, 1F, 23F)
            .texOffs(649, 1157).addBox(-16F, 2F, -14F, 32F, 1F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(77, 1347).addBox(-16F, 1F, 5F, 12F, 2F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(599, 1197).addBox(-16F, 1F, -14F, 32F, 1F, 13F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(935, 1246).addBox(-16F, 0F, -14F, 32F, 1F, 11F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(853, 1355).addBox(-16F, -1F, 6F, 12F, 2F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(497, 1287).addBox(-16F, -1F, -14F, 32F, 1F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(173, 1330).addBox(-16F, -2F, -14F, 32F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(873, 1274).addBox(-16F, -4F, 7F, 32F, 3F, 7F)
            .texOffs(247, 1355).addBox(-16F, -3F, -14F, 32F, 1F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(525, 1355).addBox(-4F, 2F, 5F, 20F, 1F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(559, 1369).addBox(-4F, 1F, 6F, 20F, 1F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(607, 1369).addBox(-4F, -1F, 7F, 20F, 2F, 2F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(989, 1380).addBox(4F, 1F, 5F, 12F, 1F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(923, 1375).addBox(4F, -1F, 6F, 12F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -60F, -14F, 0.174533F, 0F, 0F));
        group.addOrReplaceChild("left_upper_shoulder_chamfer", CubeListBuilder.create()
            .texOffs(725, 854).addBox(-4F, -4F, -24F, 3F, 1F, 48F)
            .texOffs(773, 961).addBox(-4F, -3F, -13F, 3F, 1F, 37F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(931, 1133).addBox(-4F, -2F, 6F, 4F, 1F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(559, 1362).addBox(-4F, -1F, 20F, 1F, 1F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(245, 1320).addBox(-3F, -3F, -20F, 2F, 1F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(243, 1362).addBox(-3F, -2F, 2F, 3F, 1F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(13, 1385).addBox(-3F, -1F, 23F, 4F, 1F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(571, 1362).addBox(-2F, -3F, -24F, 1F, 1F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(265, 1320).addBox(-2F, -2F, -5F, 2F, 1F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(731, 1330).addBox(-2F, -1F, 17F, 3F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(943, 579).addBox(-1F, -4F, -15F, 1F, 1F, 39F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(255, 1007).addBox(-1F, -3F, -10F, 1F, 1F, 34F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(285, 1320).addBox(-1F, -1F, 10F, 1F, 1F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(327, 1107).addBox(0F, -4F, 1F, 1F, 1F, 23F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(125, 1157).addBox(0F, -3F, 6F, 1F, 1F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(1, 1215).addBox(0F, -2F, 11F, 1F, 1F, 13F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(303, 1320).addBox(1F, -4F, 17F, 1F, 1F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(79, 1380).addBox(1F, -3F, 22F, 1F, 1F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(-24F, -56F, -56F, 0.191986F, 0F, -0.314159F));
        group.addOrReplaceChild("right_upper_shoulder_chamfer", CubeListBuilder.create()
            .texOffs(103, 1320).addBox(-2F, -4F, 17F, 6F, 1F, 7F)
            .texOffs(995, 1375).addBox(-2F, -3F, 22F, 6F, 1F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(747, 1157).addBox(-1F, -4F, 1F, 5F, 1F, 16F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(791, 1157).addBox(-1F, -3F, 6F, 5F, 1F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(903, 1197).addBox(-1F, -2F, 11F, 5F, 1F, 13F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(201, 1320).addBox(-1F, -1F, 17F, 3F, 1F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(835, 1157).addBox(0F, -4F, -15F, 4F, 1F, 16F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(877, 1157).addBox(0F, -3F, -10F, 4F, 1F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(919, 1157).addBox(0F, -2F, -5F, 2F, 1F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(321, 1320).addBox(0F, -1F, 10F, 1F, 1F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(413, 1274).addBox(1F, -4F, -24F, 1F, 2F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(533, 1347).addBox(1F, -3F, -15F, 2F, 1F, 5F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(43, 1287).addBox(2F, -4F, -24F, 2F, 1F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(581, 1347).addBox(2F, -3F, -20F, 1F, 1F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(67, 1287).addBox(2F, -2F, 2F, 1F, 1F, 9F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(1017, 1380).addBox(2F, -1F, 23F, 2F, 1F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(929, 1369).addBox(3F, -3F, -13F, 1F, 1F, 3F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(595, 1347).addBox(3F, -2F, 6F, 1F, 1F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(939, 1369).addBox(3F, -1F, 20F, 1F, 1F, 3F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(24F, -56F, -56F, 0.191986F, 0F, 0.314159F));
        group.addOrReplaceChild("rear_mud_flap", CubeListBuilder.create()
            .texOffs(263, 1339).addBox(-20F, -8F, 1F, 40F, 5F, 1F)
            .texOffs(1, 1355).addBox(-20F, -8F, 0F, 40F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 1369).addBox(-20F, -8F, -1F, 40F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(531, 1375).addBox(-20F, -8F, -2F, 40F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -20F, 94F, 0.261799F, 0F, 0F));
        group.addOrReplaceChild("left_side_service_plate", CubeListBuilder.create()
            .texOffs(959, 911).addBox(-2.4F, -6F, -14F, 4F, 12F, 28F)
            , PartPose.offsetAndRotation(-29.6F, -46F, -42F, -0.069813F, 0F, 0F));
        group.addOrReplaceChild("right_side_service_plate", CubeListBuilder.create()
            .texOffs(937, 1).addBox(-1.6F, -6F, -14F, 4F, 12F, 28F)
            , PartPose.offsetAndRotation(29.6F, -46F, -42F, -0.069813F, 0F, 0F));
        group.addOrReplaceChild("left_front_footrest", CubeListBuilder.create()
            .texOffs(377, 1107).addBox(-3.9F, -4F, -8F, 8F, 8F, 16F)
            , PartPose.offsetAndRotation(-28.1F, -28F, -20F, 0.314159F, 0F, 0F));
        group.addOrReplaceChild("right_front_footrest", CubeListBuilder.create()
            .texOffs(427, 1107).addBox(-4.1F, -4F, -8F, 8F, 8F, 16F)
            , PartPose.offsetAndRotation(28.1F, -28F, -20F, 0.314159F, 0F, 0F));
        group.addOrReplaceChild("left_lower_control_arm_-12", CubeListBuilder.create()
            .texOffs(829, 1310).addBox(-7.8F, -2F, -2F, 16F, 4F, 4F)
            , PartPose.offsetAndRotation(-27.2F, -18F, -46F, 0F, 0F, -0.314159F));
        group.addOrReplaceChild("left_lower_control_arm_-17", CubeListBuilder.create()
            .texOffs(583, 1362).addBox(-7.990212F, 1.061804F, -2F, 1F, 1F, 4F)
            .texOffs(27, 1362).addBox(1.009788F, 1.061804F, -2F, 7F, 1F, 4F)
            .texOffs(1003, 1355).addBox(2.009788F, 0.061804F, -2F, 6F, 1F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(145, 1362).addBox(3.009788F, -0.938196F, -2F, 5F, 1F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(225, 1362).addBox(4.009788F, -1.938196F, -2F, 4F, 1F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-27.009788F, -18.061804F, -66F, 0F, 0F, -0.314159F));
        group.addOrReplaceChild("left_upper_control_arm_-12", CubeListBuilder.create()
            .texOffs(511, 1330).addBox(-8F, -2F, -2F, 16F, 3F, 4F)
            .texOffs(819, 1355).addBox(-4F, 1F, -2F, 12F, 1F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-24F, -24F, -46F, 0F, 0F, -0.488692F));
        group.addOrReplaceChild("left_upper_control_arm_-17", CubeListBuilder.create()
            .texOffs(51, 1362).addBox(1F, 1F, -2F, 7F, 1F, 4F)
            .texOffs(487, 1347).addBox(1F, -2F, -2F, 7F, 2F, 4F)
            .texOffs(123, 1362).addBox(2F, 0F, -2F, 6F, 1F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-24F, -24F, -66F, 0F, 0F, -0.488692F));
        group.addOrReplaceChild("right_lower_control_arm_-12", CubeListBuilder.create()
            .texOffs(871, 1310).addBox(-8.2F, -2F, -2F, 16F, 4F, 4F)
            , PartPose.offsetAndRotation(27.2F, -18F, -46F, 0F, 0F, 0.314159F));
        group.addOrReplaceChild("right_lower_control_arm_-17", CubeListBuilder.create()
            .texOffs(339, 1320).addBox(-8.009788F, -1.938196F, -2F, 4F, 4F, 4F)
            .texOffs(969, 1330).addBox(-4.009788F, -0.938196F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(663, 1347).addBox(-3.009788F, 0.061804F, -2F, 1F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(595, 1362).addBox(-2.009788F, 1.061804F, -2F, 1F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(607, 1362).addBox(6.990212F, 1.061804F, -2F, 1F, 1F, 4F)
            , PartPose.offsetAndRotation(27.009788F, -18.061804F, -66F, 0F, 0F, 0.314159F));
        group.addOrReplaceChild("right_upper_control_arm_-12", CubeListBuilder.create()
            .texOffs(1, 1320).addBox(-8F, -2F, -2F, 12F, 4F, 4F)
            .texOffs(791, 1330).addBox(4F, -2F, -2F, 4F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(24F, -24F, -46F, 0F, 0F, 0.488692F));
        group.addOrReplaceChild("right_upper_control_arm_-17", CubeListBuilder.create()
            .texOffs(223, 1320).addBox(-8F, -2F, -2F, 6F, 4F, 4F)
            .texOffs(619, 1362).addBox(-2F, 1F, -2F, 1F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(675, 1347).addBox(-2F, -2F, -2F, 1F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(24F, -24F, -66F, 0F, 0F, 0.488692F));
        group.addOrReplaceChild("left_seat_piping", CubeListBuilder.create()
            .texOffs(779, 727).addBox(-2.4F, -1.8F, -28.1F, 4F, 4F, 56F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(-19.6F, -55.2F, 32.1F, 0F, 0F, 0F));
    }
    private static void build_body_2(PartDefinition group) {
        group.addOrReplaceChild("right_seat_piping", CubeListBuilder.create()
            .texOffs(901, 727).addBox(-1.6F, -1.8F, -28.1F, 4F, 4F, 56F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(19.6F, -55.2F, 32.1F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_side_rub_rail", CubeListBuilder.create()
            .texOffs(375, 1320).addBox(-2.1F, -2F, -25.9F, 4F, 4F, 4F)
            .texOffs(479, 911).addBox(-2.1F, -2F, -17.9F, 4F, 4F, 43F)
            .texOffs(893, 1369).addBox(-2.1F, -2F, 25.1F, 4F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(461, 1362).addBox(-0.1F, -2F, -21.9F, 2F, 1F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(679, 1362).addBox(0.9F, 1F, -21.9F, 1F, 1F, 4F, Set.of(Direction.DOWN, Direction.WEST))
            , PartPose.offsetAndRotation(-29.9F, -34F, -46.1F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_side_rub_rail", CubeListBuilder.create()
            .texOffs(619, 854).addBox(-1.9F, 1F, -25.9F, 1F, 1F, 51F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(827, 1330).addBox(-1.9F, -2F, -25.9F, 4F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(381, 911).addBox(-1.9F, -2F, -17.9F, 4F, 3F, 44F)
            .texOffs(475, 1362).addBox(-1.9F, -2F, -21.9F, 2F, 1F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(339, 1362).addBox(-0.9F, 1F, -25.9F, 3F, 1F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(771, 911).addBox(-0.9F, 1F, -17.9F, 3F, 1F, 43F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(29.9F, -34F, -46.1F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_rack_side", CubeListBuilder.create()
            .texOffs(495, 1007).addBox(-2.64F, -2F, -14.64F, 5F, 4F, 29F)
            , PartPose.offsetAndRotation(-18.36F, -46F, 81.64F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_rack_side", CubeListBuilder.create()
            .texOffs(565, 1007).addBox(-2.36F, -2F, -14.64F, 5F, 4F, 29F)
            , PartPose.offsetAndRotation(18.36F, -46F, 81.64F, 0F, 0F, 0F));
        group.addOrReplaceChild("rack_crossbar_17", CubeListBuilder.create()
            .texOffs(335, 1310).addBox(-16F, -2F, -2.1F, 32F, 4F, 4F, Set.of(Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -46F, 70.1F, 0F, 0F, 0F));
        group.addOrReplaceChild("rack_crossbar_20", CubeListBuilder.create()
            .texOffs(409, 1310).addBox(-16F, -2F, -2F, 32F, 4F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -46F, 82F, 0F, 0F, 0F));
        group.addOrReplaceChild("rack_crossbar_23", CubeListBuilder.create()
            .texOffs(483, 1310).addBox(-16F, -2F, -2F, 32F, 4F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -46F, 94F, 0F, 0F, 0F));
        group.addOrReplaceChild("rear_tunnel_skin", CubeListBuilder.create()
            .texOffs(215, 1).addBox(-20F, -6F, -52F, 40F, 12F, 104F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -34F, 36F, 0F, 0F, 0F));
        group.addOrReplaceChild("seat_saddle", CubeListBuilder.create()
            .texOffs(333, 727).addBox(-18F, 2F, -30F, 36F, 2F, 60F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(763, 654).addBox(-18F, -4F, -30F, 2F, 6F, 60F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(889, 654).addBox(16F, -4F, -30F, 2F, 6F, 60F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(195, 794).addBox(-16F, 1F, -28F, 32F, 1F, 56F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(1, 911).addBox(-16F, 0F, -23F, 32F, 1F, 47F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(437, 961).addBox(-16F, -1F, -18F, 32F, 1F, 39F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(855, 961).addBox(-16F, -2F, -14F, 32F, 1F, 35F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(1, 1007).addBox(-16F, -4F, -13F, 32F, 2F, 34F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -56F, 30F, 0F, 0F, 0F));
        group.addOrReplaceChild("rear_deck", CubeListBuilder.create()
            .texOffs(151, 1178).addBox(-20F, -4F, 6F, 40F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(827, 1077).addBox(-20F, -4F, -14F, 40F, 4F, 20F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -40F, 82F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_rear_side_rail", CubeListBuilder.create()
            .texOffs(1, 1).addBox(-2F, -8F, -52F, 2F, 16F, 104F)
            .texOffs(435, 1274).addBox(0F, 5F, -52F, 2F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(723, 1).addBox(0F, -8F, -52F, 2F, 8F, 104F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            .texOffs(167, 1287).addBox(0F, 0F, -44F, 2F, 6F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(1, 234).addBox(0F, 5F, -40F, 2F, 1F, 92F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(15, 1299).addBox(0F, 0F, -32F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(301, 1215).addBox(0F, 6F, -28F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(29, 1299).addBox(0F, 0F, -20F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(43, 1299).addBox(0F, 0F, -8F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(331, 1215).addBox(0F, 6F, 0F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(57, 1299).addBox(0F, 0F, 4F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(71, 1299).addBox(0F, 0F, 16F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(89, 1287).addBox(0F, 6F, 28F, 2F, 2F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(85, 1299).addBox(0F, 0F, 28F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(99, 1299).addBox(0F, 0F, 40F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(-22F, -28F, 36F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_rear_side_rail", CubeListBuilder.create()
            .texOffs(365, 1274).addBox(-2F, 5F, -52F, 4F, 3F, 8F)
            .texOffs(505, 1).addBox(-2F, -8F, -52F, 4F, 8F, 104F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(1, 123).addBox(0F, 0F, -52F, 2F, 5F, 104F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(181, 1287).addBox(-2F, 0F, -44F, 2F, 6F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(497, 123).addBox(0F, 5F, -44F, 2F, 3F, 96F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(191, 234).addBox(-2F, 5F, -40F, 2F, 1F, 92F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(113, 1299).addBox(-2F, 0F, -32F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(361, 1215).addBox(-2F, 6F, -28F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(127, 1299).addBox(-2F, 0F, -20F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(141, 1299).addBox(-2F, 0F, -8F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(391, 1215).addBox(-2F, 6F, 0F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(155, 1299).addBox(-2F, 0F, 4F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(169, 1299).addBox(-2F, 0F, 16F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(111, 1287).addBox(-2F, 6F, 28F, 2F, 2F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(183, 1299).addBox(-2F, 0F, 28F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(197, 1299).addBox(-2F, 0F, 40F, 2F, 5F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(22F, -28F, 36F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_side_lower_fairing", CubeListBuilder.create()
            .texOffs(917, 1215).addBox(-4F, 1.2F, -34F, 8F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(379, 854).addBox(-4F, 0.2F, -27F, 8F, 1F, 51F)
            .texOffs(865, 911).addBox(-4F, 1.2F, -26F, 7F, 5F, 39F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(775, 794).addBox(3F, 1.2F, -26F, 1F, 4F, 52F, Set.of(Direction.UP, Direction.EAST))
            .texOffs(957, 1157).addBox(3F, 5.2F, -22F, 1F, 1F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(161, 911).addBox(-4F, -0.8F, -20F, 8F, 1F, 46F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(581, 961).addBox(-4F, -1.8F, -13F, 8F, 1F, 39F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(95, 961).addBox(-4F, -2.8F, -6F, 8F, 1F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(503, 1045).addBox(3F, 5.2F, -2F, 1F, 1F, 28F, Set.of(Direction.UP, Direction.NORTH))
            .texOffs(327, 1007).addBox(-4F, -3.8F, 1F, 8F, 1F, 33F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(299, 1077).addBox(-4F, -4.8F, 9F, 8F, 1F, 25F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(581, 1157).addBox(0F, 1.2F, 13F, 3F, 5F, 13F, Set.of(Direction.UP, Direction.WEST))
            .texOffs(489, 1362).addBox(-4F, 1.2F, 13F, 4F, 3F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(355, 1362).addBox(-4F, 1.2F, 15F, 4F, 2F, 3F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(823, 1133).addBox(-4F, -5.8F, 16F, 8F, 1F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(849, 1369).addBox(-4F, 1.2F, 18F, 4F, 1F, 3F, Set.of(Direction.UP, Direction.SOUTH))
            .texOffs(29, 1380).addBox(0F, 0.2F, 24F, 4F, 1F, 2F, Set.of(Direction.EAST, Direction.WEST))
            .texOffs(1013, 1375).addBox(-4F, -1.8F, 26F, 4F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(131, 1320).addBox(-4F, -1.8F, 27F, 4F, 1F, 7F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(751, 1330).addBox(-4F, -0.8F, 29F, 4F, 2F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(845, 1330).addBox(-4F, 1.2F, 30F, 4F, 3F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(371, 1362).addBox(-4F, 4.2F, 31F, 4F, 2F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(-24F, -34.2F, -42F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_side_lower_fairing", CubeListBuilder.create()
            .texOffs(951, 1215).addBox(-4F, 1.2F, -34F, 8F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(499, 854).addBox(-4F, 0.2F, -27F, 8F, 1F, 51F)
            .texOffs(1, 961).addBox(-3F, 1.2F, -26F, 7F, 5F, 39F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(883, 794).addBox(-4F, 1.2F, -26F, 1F, 4F, 52F, Set.of(Direction.UP, Direction.WEST))
            .texOffs(1, 1178).addBox(-4F, 5.2F, -22F, 1F, 1F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(271, 911).addBox(-4F, -0.8F, -20F, 8F, 1F, 46F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(677, 961).addBox(-4F, -1.8F, -13F, 8F, 1F, 39F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(193, 961).addBox(-4F, -2.8F, -6F, 8F, 1F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(563, 1045).addBox(-4F, 5.2F, -2F, 1F, 1F, 28F, Set.of(Direction.UP, Direction.NORTH))
            .texOffs(411, 1007).addBox(-4F, -3.8F, 1F, 8F, 1F, 33F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(367, 1077).addBox(-4F, -4.8F, 9F, 8F, 1F, 25F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(615, 1157).addBox(-3F, 1.2F, 13F, 3F, 5F, 13F, Set.of(Direction.UP, Direction.EAST))
            .texOffs(503, 1362).addBox(0F, 1.2F, 13F, 4F, 3F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(387, 1362).addBox(0F, 1.2F, 15F, 4F, 2F, 3F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(877, 1133).addBox(-4F, -5.8F, 16F, 8F, 1F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(865, 1369).addBox(0F, 1.2F, 18F, 4F, 1F, 3F, Set.of(Direction.UP, Direction.SOUTH))
            .texOffs(43, 1380).addBox(-4F, 0.2F, 24F, 4F, 1F, 2F, Set.of(Direction.EAST, Direction.WEST))
            .texOffs(57, 1380).addBox(0F, -1.8F, 26F, 4F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(155, 1320).addBox(0F, -1.8F, 27F, 4F, 1F, 7F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(771, 1330).addBox(0F, -0.8F, 29F, 4F, 2F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(863, 1330).addBox(0F, 1.2F, 30F, 4F, 3F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(403, 1362).addBox(0F, 4.2F, 31F, 4F, 2F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(24F, -34.2F, -42F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_running_board", CubeListBuilder.create()
            .texOffs(1, 420).addBox(-6.1F, -0.1F, -38F, 8F, 2F, 76F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(713, 420).addBox(-6.1F, -2.1F, -37F, 8F, 2F, 75F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(-25.9F, -25.9F, 26F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_running_board", CubeListBuilder.create()
            .texOffs(171, 420).addBox(-1.9F, -0.1F, -38F, 8F, 2F, 76F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(1, 500).addBox(-1.9F, -2.1F, -37F, 8F, 2F, 75F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(25.9F, -25.9F, 26F, 0F, 0F, 0F));
        group.addOrReplaceChild("front_bumper_center", CubeListBuilder.create()
            .texOffs(751, 1178).addBox(-24F, -4F, -4F, 4F, 8F, 8F)
            .texOffs(1, 1274).addBox(-20F, -4F, -4F, 44F, 8F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(387, 1231).addBox(20F, -4F, -1F, 4F, 8F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(173, 1310).addBox(-20F, -4F, -1F, 40F, 7F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            .texOffs(1, 1339).addBox(-20F, -4F, 0F, 40F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -36F, -104F, 0F, 0F, 0F));
        group.addOrReplaceChild("rear_bumper", CubeListBuilder.create()
            .texOffs(37, 1178).addBox(-24F, -4F, -4F, 48F, 8F, 8F)
            , PartPose.offsetAndRotation(0F, -28F, 100F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_running_board_outer_edge", CubeListBuilder.create()
            .texOffs(643, 234).addBox(-2F, -4F, -42F, 4F, 8F, 84F)
            , PartPose.offsetAndRotation(-34F, -28F, 26F, 0F, 0F, 0F));
    }
    private static void build_body_3(PartDefinition group) {
        group.addOrReplaceChild("right_running_board_outer_edge", CubeListBuilder.create()
            .texOffs(821, 234).addBox(-2F, -4F, -42F, 4F, 8F, 84F)
            , PartPose.offsetAndRotation(34F, -28F, 26F, 0F, 0F, 0F));
        group.addOrReplaceChild("rear_tail_housing", CubeListBuilder.create()
            .texOffs(805, 1260).addBox(-16F, -4F, 0F, 4F, 8F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(813, 1339).addBox(-12F, 2F, 0F, 28F, 2F, 4F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(325, 1330).addBox(-12F, -4F, 0F, 28F, 6F, 1F, Set.of(Direction.DOWN, Direction.EAST))
            .texOffs(461, 1355).addBox(-12F, -4F, 1F, 28F, 2F, 3F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(897, 1330).addBox(12F, -2F, 1F, 4F, 4F, 3F, Set.of(Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -40F, 96F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_front_bumper_return", CubeListBuilder.create()
            .texOffs(957, 1045).addBox(-4F, -4F, -10F, 4F, 8F, 20F)
            .texOffs(231, 1133).addBox(0F, 0F, -10F, 4F, 4F, 17F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(663, 1133).addBox(0F, -4F, -10F, 4F, 4F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(-28F, -36F, -90F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_front_bumper_return", CubeListBuilder.create()
            .texOffs(179, 1133).addBox(-4F, 0F, -10F, 8F, 4F, 17F)
            .texOffs(523, 1133).addBox(-4F, -4F, -10F, 8F, 4F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(473, 1274).addBox(0F, -4F, 7F, 4F, 8F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(691, 1362).addBox(0F, -4F, 6F, 4F, 4F, 1F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(28F, -36F, -90F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_rear_bumper_arm", CubeListBuilder.create()
            .texOffs(777, 1178).addBox(-2F, -4F, -2F, 4F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-22F, -28F, 90F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_rear_bumper_arm", CubeListBuilder.create()
            .texOffs(803, 1178).addBox(-2F, -4F, -2F, 4F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(22F, -28F, 90F, 0F, 0F, 0F));
        group.addOrReplaceChild("welded_tunnel", CubeListBuilder.create()
            .texOffs(853, 1260).addBox(-20F, 7F, -66F, 40F, 1F, 10F)
            .texOffs(227, 1107).addBox(-20F, -8F, -66F, 40F, 15F, 9F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(779, 1197).addBox(-20F, -8F, -57F, 40F, 12F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(691, 1197).addBox(-20F, -8F, -55F, 40F, 11F, 3F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(205, 1260).addBox(-20F, -8F, -52F, 40F, 10F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(279, 1274).addBox(-20F, -8F, -50F, 40F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(703, 1274).addBox(-20F, -8F, -48F, 40F, 8F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(211, 1299).addBox(-20F, -4F, -34F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(301, 1299).addBox(-20F, -4F, -22F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(391, 1299).addBox(-20F, -4F, -10F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(481, 1299).addBox(-20F, -4F, 2F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(571, 1299).addBox(-20F, -4F, 14F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(661, 1299).addBox(-20F, -4F, 26F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(751, 1299).addBox(-20F, -4F, 38F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(841, 1299).addBox(-20F, -4F, 50F, 40F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(411, 1287).addBox(-20F, -8F, -46F, 40F, 7F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(931, 1299).addBox(-20F, -8F, -44F, 40F, 6F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(359, 1375).addBox(-20F, -3F, 62F, 40F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(347, 1339).addBox(-20F, -8F, 62F, 40F, 5F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(893, 1320).addBox(-20F, -8F, 63F, 40F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -24F, 26F, 0F, 0F, 0F));
        group.addOrReplaceChild("central_engine_cradle", CubeListBuilder.create()
            .texOffs(635, 1007).addBox(-20F, -8F, -30F, 40F, 16F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(749, 1007).addBox(-20F, -8F, -10F, 40F, 16F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(433, 1133).addBox(-20F, -8F, 10F, 40F, 16F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(503, 1274).addBox(-20F, -8F, -14F, 1F, 7F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(515, 1274).addBox(-20F, -8F, 6F, 1F, 7F, 4F, Set.of(Direction.UP, Direction.EAST))
            .texOffs(319, 1133).addBox(-20F, -8F, 14F, 40F, 4F, 16F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(1, 1310).addBox(-19F, 4F, -14F, 38F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(87, 1310).addBox(-19F, 4F, 6F, 38F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(527, 1274).addBox(-19F, -8F, -14F, 39F, 6F, 4F, Set.of(Direction.UP, Direction.EAST))
            .texOffs(615, 1274).addBox(-19F, -8F, 6F, 39F, 6F, 4F, Set.of(Direction.UP))
            .texOffs(947, 1347).addBox(-17F, 3F, -14F, 34F, 1F, 4F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(169, 1355).addBox(-17F, 3F, 6F, 34F, 1F, 4F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(509, 1339).addBox(-17F, -2F, -14F, 34F, 2F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(587, 1339).addBox(-17F, -2F, 6F, 34F, 2F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(665, 1339).addBox(-16F, 0F, -14F, 32F, 2F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(739, 1339).addBox(-16F, 0F, 6F, 32F, 2F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(321, 1355).addBox(-15F, 2F, -14F, 30F, 1F, 4F, Set.of(Direction.EAST, Direction.WEST))
            .texOffs(391, 1355).addBox(-15F, 2F, 6F, 30F, 1F, 4F, Set.of(Direction.EAST, Direction.WEST))
            .texOffs(703, 1362).addBox(19F, -2F, -14F, 1F, 1F, 4F, Set.of(Direction.UP, Direction.WEST))
            .texOffs(715, 1362).addBox(19F, -2F, 6F, 1F, 1F, 4F, Set.of(Direction.UP, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -28F, -54F, 0F, 0F, 0F));
        group.addOrReplaceChild("lower_belly_pan", CubeListBuilder.create()
            .texOffs(705, 1133).addBox(-24F, 2F, -32F, 4F, 4F, 16F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(747, 1133).addBox(20F, 2F, -32F, 4F, 4F, 16F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(803, 1320).addBox(-20F, 3F, -28F, 40F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            .texOffs(191, 1274).addBox(-20F, -5F, -27F, 40F, 8F, 3F, Set.of(Direction.DOWN, Direction.NORTH))
            .texOffs(61, 1231).addBox(-24F, -2F, -32F, 4F, 4F, 9F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(89, 1231).addBox(20F, -2F, -32F, 4F, 4F, 9F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1, 1330).addBox(-20F, -5F, -30F, 40F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            .texOffs(755, 1347).addBox(-24F, -5F, -32F, 48F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            .texOffs(893, 1287).addBox(-24F, -5F, -30F, 4F, 3F, 6F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(915, 1287).addBox(20F, -5F, -30F, 4F, 3F, 6F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(1, 794).addBox(-20F, -4F, -24F, 40F, 2F, 56F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(445, 1375).addBox(-20F, -5F, -24F, 40F, 1F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(193, 854).addBox(-20F, -5F, -20F, 40F, 1F, 52F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(103, 1380).addBox(-24F, -6F, -32F, 48F, 1F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(829, 854).addBox(-20F, -6F, -15F, 40F, 1F, 47F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -34F, -60F, 0F, 0F, 0F));
        group.addOrReplaceChild("seat_base", CubeListBuilder.create()
            .texOffs(725, 579).addBox(-20F, 2F, -36F, 40F, 4F, 68F, Set.of(Direction.EAST, Direction.WEST))
            .texOffs(169, 500).addBox(-20F, -6F, -36F, 40F, 8F, 67F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(579, 1287).addBox(-16F, -6F, 31F, 32F, 8F, 1F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(981, 1287).addBox(-20F, -6F, 31F, 4F, 4F, 5F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(1001, 1287).addBox(16F, -6F, 31F, 4F, 4F, 5F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(251, 1330).addBox(-16F, -5F, 32F, 32F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(701, 1380).addBox(-16F, -6F, 35F, 32F, 1F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -46F, 36F, 0F, 0F, 0F));
        group.addOrReplaceChild("fuel_tank", CubeListBuilder.create()
            .texOffs(291, 961).addBox(-20F, 0F, -18F, 40F, 8F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 1045).addBox(-20F, -1F, -15F, 40F, 1F, 29F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(141, 1045).addBox(-20F, -5F, -12F, 40F, 4F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(337, 1369).addBox(-20F, -5F, -13F, 40F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(477, 1320).addBox(-20F, -8F, 14F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST))
            .texOffs(491, 1320).addBox(18F, -8F, 14F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(961, 123).addBox(-20F, -8F, -13F, 4F, 3F, 27F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(275, 1045).addBox(16F, -8F, -13F, 4F, 3F, 27F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(667, 1077).addBox(-16F, -6F, -10F, 32F, 1F, 24F, Set.of(Direction.DOWN, Direction.NORTH))
            .texOffs(249, 1178).addBox(-16F, -7F, -5F, 32F, 1F, 15F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(25, 1385).addBox(-20F, -8F, -14F, 4F, 1F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(37, 1385).addBox(16F, -8F, -14F, 4F, 1F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(789, 1274).addBox(-16F, -8F, 1F, 32F, 1F, 9F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -48F, -14F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_shock_tower", CubeListBuilder.create()
            .texOffs(987, 1231).addBox(-6F, 6F, 2F, 10F, 4F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(505, 1320).addBox(2F, 6F, -10F, 2F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(519, 1320).addBox(2F, 6F, -2F, 2F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(913, 1330).addBox(0F, 6F, -10F, 2F, 3F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(927, 1330).addBox(0F, 6F, -2F, 2F, 3F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(421, 1215).addBox(-3F, 6F, -10F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(711, 1347).addBox(-1F, 6F, -10F, 1F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(723, 1347).addBox(-1F, 6F, -2F, 1F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH))
            .texOffs(985, 1215).addBox(-5F, 6F, -10F, 2F, 1F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(517, 1362).addBox(-1F, 6F, -6F, 2F, 1F, 4F, Set.of(Direction.UP, Direction.EAST))
            .texOffs(897, 1107).addBox(-6F, 3F, -10F, 2F, 3F, 20F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(531, 1362).addBox(-6F, 2F, -10F, 2F, 1F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1, 1231).addBox(-6F, 2F, -2F, 2F, 1F, 12F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(727, 1362).addBox(-5F, 2F, -6F, 1F, 1F, 4F, Set.of(Direction.WEST))
            .texOffs(523, 1107).addBox(-6F, -6F, -10F, 2F, 4F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(205, 1157).addBox(-6F, -10F, -10F, 2F, 4F, 15F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 1157).addBox(4F, -7F, -8F, 2F, 1F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(941, 1197).addBox(4F, -8F, -3F, 2F, 1F, 13F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(937, 1287).addBox(4F, -9F, 2F, 2F, 1F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(905, 1369).addBox(4F, -10F, 7F, 2F, 1F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-24F, -34F, -62F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_shock_tower", CubeListBuilder.create()
            .texOffs(533, 1320).addBox(-4F, 6F, -10F, 2F, 4F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(609, 1178).addBox(-4F, 6F, -2F, 2F, 4F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(439, 1260).addBox(-2F, 6F, 2F, 8F, 4F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(941, 1330).addBox(-2F, 6F, -10F, 2F, 3F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(955, 1330).addBox(-2F, 6F, -2F, 2F, 3F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(549, 1347).addBox(0F, 6F, -10F, 3F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(565, 1347).addBox(0F, 6F, -2F, 3F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(637, 1347).addBox(1F, 6F, -6F, 2F, 2F, 4F, Set.of(Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(545, 1362).addBox(-1F, 6F, -6F, 2F, 1F, 4F, Set.of(Direction.UP, Direction.WEST))
            .texOffs(31, 1231).addBox(3F, 6F, -10F, 2F, 1F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(943, 1107).addBox(4F, 3F, -10F, 2F, 3F, 20F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(275, 1133).addBox(4F, 2F, -10F, 1F, 1F, 20F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(739, 1362).addBox(5F, 2F, -10F, 1F, 1F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(117, 1231).addBox(5F, 2F, -2F, 1F, 1F, 12F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(569, 1107).addBox(4F, -6F, -10F, 2F, 4F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(43, 1157).addBox(-6F, -7F, -8F, 2F, 1F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(241, 1157).addBox(4F, -10F, -10F, 2F, 4F, 15F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(973, 1197).addBox(-6F, -8F, -3F, 2F, 1F, 13F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(959, 1287).addBox(-6F, -9F, 2F, 2F, 1F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(917, 1369).addBox(-6F, -10F, 7F, 2F, 1F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(24F, -34F, -62F, 0F, 0F, 0F));
    }
    private static void add_track(PartDefinition group) {
        build_track_0(group);
        build_track_1(group);
        build_track_2(group);
    }
    private static void build_track_0(PartDefinition group) {
        group.addOrReplaceChild("right_bogie_0_face", CubeListBuilder.create()
            .texOffs(615, 1107).addBox(-2.6F, -6F, -6F, 5F, 12F, 12F)
            , PartPose.offsetAndRotation(22.6F, 2F, -32F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_1_face", CubeListBuilder.create()
            .texOffs(651, 1107).addBox(-2.6F, -6F, -6F, 5F, 12F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(22.6F, 2F, -4F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_2_face", CubeListBuilder.create()
            .texOffs(687, 1107).addBox(-2.6F, -6F, -6F, 5F, 12F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(22.6F, 2F, 24F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_3_face", CubeListBuilder.create()
            .texOffs(723, 1107).addBox(-2.6F, -6F, -6F, 5F, 12F, 12F)
            , PartPose.offsetAndRotation(22.6F, 2F, 48F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_0_face", CubeListBuilder.create()
            .texOffs(991, 794).addBox(-1.8F, -6F, -6F, 4F, 12F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-21.2F, 2F, -32F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_1_face", CubeListBuilder.create()
            .texOffs(991, 961).addBox(-1.8F, -6F, -6F, 4F, 12F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST))
            , PartPose.offsetAndRotation(-21.2F, 2F, -4F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_2_face", CubeListBuilder.create()
            .texOffs(759, 1107).addBox(-1.8F, -6F, -6F, 4F, 12F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST))
            , PartPose.offsetAndRotation(-21.2F, 2F, 24F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_3_face", CubeListBuilder.create()
            .texOffs(793, 1107).addBox(-1.8F, -6F, -6F, 4F, 12F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-21.2F, 2F, 48F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_0_axle", CubeListBuilder.create()
            .texOffs(393, 1320).addBox(-2.2F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(-22.8F, 2F, -32F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_1_axle", CubeListBuilder.create()
            .texOffs(407, 1320).addBox(-2.2F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(-22.8F, 2F, -4F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_2_axle", CubeListBuilder.create()
            .texOffs(421, 1320).addBox(-2.2F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(-22.8F, 2F, 24F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_3_axle", CubeListBuilder.create()
            .texOffs(435, 1320).addBox(-2.2F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(-22.8F, 2F, 48F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_0_axle", CubeListBuilder.create()
            .texOffs(547, 1320).addBox(1F, -2F, -2F, 1F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(24F, 2F, -32F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_1_axle", CubeListBuilder.create()
            .texOffs(559, 1320).addBox(1F, -2F, -2F, 1F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(24F, 2F, -4F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_2_axle", CubeListBuilder.create()
            .texOffs(571, 1320).addBox(1F, -2F, -2F, 1F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(24F, 2F, 24F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_3_axle", CubeListBuilder.create()
            .texOffs(583, 1320).addBox(1F, -2F, -2F, 1F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(24F, 2F, 48F, 0F, 0F, 0F));
        group.addOrReplaceChild("track_back_wrap", CubeListBuilder.create()
            .texOffs(97, 1077).addBox(-20F, -8F, 0F, 40F, 16F, 10F)
            .texOffs(199, 1077).addBox(-19F, -8F, -10F, 39F, 16F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1019, 1007).addBox(-20F, -8F, -1F, 1F, 15F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(1019, 1045).addBox(-20F, -8F, -2F, 1F, 13F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(1019, 1133).addBox(-20F, -8F, -3F, 1F, 11F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(1015, 1215).addBox(-20F, -8F, -4F, 1F, 8F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(1017, 1260).addBox(-20F, -8F, -10F, 1F, 7F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(195, 1287).addBox(-20F, -8F, -8F, 1F, 6F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 0F, 58F, -0.436332F, 0F, 0F));
        group.addOrReplaceChild("track_front_wrap", CubeListBuilder.create()
            .texOffs(135, 1007).addBox(-20F, -8F, -10F, 40F, 16F, 19F)
            .texOffs(323, 1197).addBox(-20F, -8F, 9F, 40F, 14F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(699, 1375).addBox(-19F, 6F, 9F, 39F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 0F, -50F, 0.453786F, 0F, 0F));
        group.addOrReplaceChild("track_core", CubeListBuilder.create()
            .texOffs(215, 123).addBox(-20F, 6F, -50F, 40F, 4F, 100F)
            .texOffs(313, 1287).addBox(-20F, 5F, -48F, 40F, 1F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(709, 1320).addBox(-20F, 4F, -46F, 40F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH))
            .texOffs(857, 1347).addBox(-20F, 3F, -44F, 40F, 1F, 4F, Set.of(Direction.DOWN, Direction.NORTH))
            .texOffs(695, 123).addBox(-20F, -10F, -44F, 40F, 1F, 92F)
            .texOffs(381, 234).addBox(-20F, -9F, -43F, 40F, 2F, 90F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(873, 1362).addBox(-20F, -7F, -42F, 40F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH))
            .texOffs(203, 1380).addBox(-20F, 2F, -41F, 40F, 1F, 1F, Set.of(Direction.DOWN, Direction.NORTH))
            .texOffs(615, 1375).addBox(-20F, -5F, -41F, 40F, 2F, 1F, Set.of(Direction.UP, Direction.NORTH))
            .texOffs(499, 329).addBox(-20F, -7F, -40F, 40F, 1F, 86F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 329).addBox(-19F, 2F, -40F, 39F, 4F, 85F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(251, 329).addBox(-19F, -6F, -40F, 39F, 5F, 84F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(753, 329).addBox(-19F, -1F, -39F, 39F, 3F, 82F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(985, 500).addBox(-20F, -6F, -28F, 1F, 12F, 16F, Set.of(Direction.WEST))
            .texOffs(1, 1077).addBox(-20F, -6F, 0F, 1F, 12F, 16F, Set.of(Direction.WEST))
            .texOffs(997, 329).addBox(-20F, -6F, 28F, 1F, 12F, 12F, Set.of(Direction.WEST))
            .texOffs(455, 1380).addBox(-19F, -1F, 43F, 39F, 1F, 1F, Set.of(Direction.UP, Direction.SOUTH))
            .texOffs(421, 1369).addBox(-19F, -6F, 44F, 39F, 3F, 1F, Set.of(Direction.UP, Direction.SOUTH))
            .texOffs(85, 1355).addBox(-19F, 3F, 45F, 39F, 3F, 2F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(537, 1380).addBox(-19F, -6F, 45F, 39F, 1F, 1F, Set.of(Direction.UP, Direction.SOUTH))
            .texOffs(85, 1369).addBox(-19F, 4F, 47F, 39F, 2F, 2F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(619, 1380).addBox(-19F, 5F, 49F, 39F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, 2F, 2F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_-1", CubeListBuilder.create()
            .texOffs(145, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(425, 1246).addBox(-20F, -2.8F, -4F, 42F, 4F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(739, 1287).addBox(20F, 1.2F, -4F, 2F, 1F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -9.2F, -32F, 0F, 0F, 0F));
    }
    private static void build_track_1(PartDefinition group) {
        group.addOrReplaceChild("top_track_lug_-4", CubeListBuilder.create()
            .texOffs(167, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F)
            .texOffs(189, 1231).addBox(20F, -2.8F, -4F, 2F, 5F, 8F)
            .texOffs(91, 1339).addBox(-20F, -2.8F, 2F, 40F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(169, 1369).addBox(-20F, -2.8F, 1F, 40F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            .texOffs(187, 1375).addBox(-20F, -2.8F, -4F, 40F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(287, 1380).addBox(-20F, -2.8F, 0F, 40F, 1F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            , PartPose.offsetAndRotation(0F, -9.2F, -44F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_11", CubeListBuilder.create()
            .texOffs(211, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(527, 1246).addBox(-20F, -2.8F, -4F, 42F, 4F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(761, 1287).addBox(20F, 1.2F, -4F, 2F, 1F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -9.2F, 16F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_14", CubeListBuilder.create()
            .texOffs(233, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(629, 1246).addBox(-20F, -2.8F, -4F, 42F, 4F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(783, 1287).addBox(20F, 1.2F, -4F, 2F, 1F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -9.2F, 28F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_17", CubeListBuilder.create()
            .texOffs(255, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(731, 1246).addBox(-20F, -2.8F, -4F, 42F, 4F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(805, 1287).addBox(20F, 1.2F, -4F, 2F, 1F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -9.2F, 40F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_2", CubeListBuilder.create()
            .texOffs(277, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(833, 1246).addBox(-20F, -2.8F, -4F, 42F, 4F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(827, 1287).addBox(20F, 1.2F, -4F, 2F, 1F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -9.2F, -20F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_20", CubeListBuilder.create()
            .texOffs(299, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F)
            .texOffs(321, 1231).addBox(20F, -2.8F, -4F, 2F, 5F, 8F)
            .texOffs(177, 1339).addBox(-20F, -2.8F, -4F, 40F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            .texOffs(253, 1369).addBox(-20F, -2.8F, -2F, 40F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            .texOffs(371, 1380).addBox(-20F, -2.8F, -1F, 40F, 1F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            .texOffs(273, 1375).addBox(-20F, -2.8F, 2F, 40F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -9.2F, 52F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_5", CubeListBuilder.create()
            .texOffs(343, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1, 1260).addBox(-20F, -2.8F, -4F, 42F, 4F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(849, 1287).addBox(20F, 1.2F, -4F, 2F, 1F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -9.2F, -8F, 0F, 0F, 0F));
        group.addOrReplaceChild("top_track_lug_8", CubeListBuilder.create()
            .texOffs(365, 1231).addBox(-22F, -2.8F, -4F, 2F, 5F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(103, 1260).addBox(-20F, -2.8F, -4F, 42F, 4F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(871, 1287).addBox(20F, 1.2F, -4F, 2F, 1F, 8F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -9.2F, 4F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_-1", CubeListBuilder.create()
            .texOffs(457, 1231).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, -32F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_-4", CubeListBuilder.create()
            .texOffs(563, 1231).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, -44F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_11", CubeListBuilder.create()
            .texOffs(669, 1231).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, 16F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_14", CubeListBuilder.create()
            .texOffs(775, 1231).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, 28F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_17", CubeListBuilder.create()
            .texOffs(881, 1231).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, 40F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_2", CubeListBuilder.create()
            .texOffs(1, 1246).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, -20F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_20", CubeListBuilder.create()
            .texOffs(107, 1246).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, 52F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_5", CubeListBuilder.create()
            .texOffs(213, 1246).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, -8F, 0F, 0F, 0F));
        group.addOrReplaceChild("bottom_track_lug_8", CubeListBuilder.create()
            .texOffs(319, 1246).addBox(-22F, -2F, -4F, 44F, 4F, 8F)
            , PartPose.offsetAndRotation(0F, 14F, 4F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_0_outer", CubeListBuilder.create()
            .texOffs(315, 1157).addBox(-1.6F, 6F, -8.1F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1015, 1).addBox(-1.6F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1015, 654).addBox(-1.6F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST))
            .texOffs(31, 1215).addBox(-1.6F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.WEST))
            , PartPose.offsetAndRotation(-20.4F, 2F, -31.9F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_1_outer", CubeListBuilder.create()
            .texOffs(353, 1157).addBox(-1.6F, 6F, -8.1F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1015, 1077).addBox(-1.6F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST))
            .texOffs(997, 1178).addBox(-1.6F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST))
            .texOffs(61, 1215).addBox(-1.6F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.WEST))
            , PartPose.offsetAndRotation(-20.4F, 2F, -3.9F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_2_outer", CubeListBuilder.create()
            .texOffs(391, 1157).addBox(-1.6F, 6F, -8.1F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(1007, 1178).addBox(-1.6F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST))
            .texOffs(1, 1197).addBox(-1.6F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST))
            .texOffs(91, 1215).addBox(-1.6F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.WEST))
            , PartPose.offsetAndRotation(-20.4F, 2F, 24.1F, 0F, 0F, 0F));
    }
    private static void build_track_2(PartDefinition group) {
        group.addOrReplaceChild("left_bogie_3_outer", CubeListBuilder.create()
            .texOffs(429, 1157).addBox(-1.6F, 6F, -8.1F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(11, 1197).addBox(-1.6F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST))
            .texOffs(21, 1197).addBox(-1.6F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(121, 1215).addBox(-1.6F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(623, 1347).addBox(0.4F, 6F, 3.9F, 2F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(87, 1380).addBox(1.4F, 5F, 3.9F, 1F, 1F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(-20.4F, 2F, 48.1F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_0_outer", CubeListBuilder.create()
            .texOffs(467, 1157).addBox(0.4F, 6F, -8.1F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(31, 1197).addBox(0.4F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(41, 1197).addBox(0.4F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(151, 1215).addBox(0.4F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.EAST))
            , PartPose.offsetAndRotation(19.6F, 2F, -31.9F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_1_outer", CubeListBuilder.create()
            .texOffs(505, 1157).addBox(0.4F, 6F, -8.1F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(51, 1197).addBox(0.4F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST))
            .texOffs(61, 1197).addBox(0.4F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(181, 1215).addBox(0.4F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.EAST))
            , PartPose.offsetAndRotation(19.6F, 2F, -3.9F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_2_outer", CubeListBuilder.create()
            .texOffs(543, 1157).addBox(0.4F, 6F, -8.1F, 2F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(71, 1197).addBox(0.4F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST))
            .texOffs(81, 1197).addBox(0.4F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(211, 1215).addBox(0.4F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.EAST))
            , PartPose.offsetAndRotation(19.6F, 2F, 24.1F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_3_outer", CubeListBuilder.create()
            .texOffs(1005, 1339).addBox(-1.6F, 6F, 3.9F, 4F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(69, 1380).addBox(-1.6F, 5F, 3.9F, 2F, 1F, 2F, Set.of(Direction.DOWN, Direction.SOUTH))
            .texOffs(241, 1215).addBox(0.4F, 6F, -8.1F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(91, 1197).addBox(0.4F, -8F, -8.1F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST))
            .texOffs(101, 1197).addBox(0.4F, -8F, 5.9F, 2F, 14F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(271, 1215).addBox(0.4F, -8F, -6.1F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(19.6F, 2F, 48.1F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_0_edge", CubeListBuilder.create()
            .texOffs(901, 1178).addBox(-2.2F, -6F, -10F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(913, 1178).addBox(-2.2F, -6F, 6F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(499, 1215).addBox(-1.2F, -6F, -10F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(509, 1215).addBox(-1.2F, -6F, 8F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            , PartPose.offsetAndRotation(-20.8F, 2F, -32F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_1_edge", CubeListBuilder.create()
            .texOffs(925, 1178).addBox(-2.2F, -6F, -10F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(937, 1178).addBox(-2.2F, -6F, 6F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(519, 1215).addBox(-1.2F, -6F, -10F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            .texOffs(529, 1215).addBox(-1.2F, -6F, 8F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            , PartPose.offsetAndRotation(-20.8F, 2F, -4F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_2_edge", CubeListBuilder.create()
            .texOffs(949, 1178).addBox(-2.2F, -6F, -10F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(961, 1178).addBox(-2.2F, -6F, 6F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(539, 1215).addBox(-1.2F, -6F, -10F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            .texOffs(549, 1215).addBox(-1.2F, -6F, 8F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH))
            , PartPose.offsetAndRotation(-20.8F, 2F, 24F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_bogie_3_edge", CubeListBuilder.create()
            .texOffs(973, 1178).addBox(-2.2F, -6F, -10F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST))
            .texOffs(985, 1178).addBox(-2.2F, -6F, 6F, 1F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(559, 1215).addBox(-1.2F, -6F, -10F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH))
            .texOffs(569, 1215).addBox(-1.2F, -6F, 8F, 2F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(-20.8F, 2F, 48F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_0_edge", CubeListBuilder.create()
            .texOffs(1017, 420).addBox(0.8F, -6F, -10F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1017, 854).addBox(0.8F, -6F, 8F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(19.2F, 2F, -32F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_1_edge", CubeListBuilder.create()
            .texOffs(1017, 1178).addBox(0.8F, -6F, -10F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(579, 1215).addBox(0.8F, -6F, 8F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(19.2F, 2F, -4F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_2_edge", CubeListBuilder.create()
            .texOffs(587, 1215).addBox(0.8F, -6F, -10F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(595, 1215).addBox(0.8F, -6F, 8F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(19.2F, 2F, 24F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_bogie_3_edge", CubeListBuilder.create()
            .texOffs(95, 1380).addBox(-2.2F, 5F, 4F, 1F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            .texOffs(603, 1215).addBox(0.8F, -6F, -10F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(611, 1215).addBox(0.8F, -6F, 8F, 1F, 12F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(19.2F, 2F, 48F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_slide_rail", CubeListBuilder.create()
            .texOffs(735, 1347).addBox(-2F, -1.6F, -48F, 2F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(641, 1260).addBox(-2F, -1.6F, -26F, 2F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST))
            .texOffs(663, 1260).addBox(-2F, -1.6F, 2F, 2F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST))
            .texOffs(463, 1320).addBox(-2F, -1.6F, 30F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST))
            , PartPose.offsetAndRotation(-20F, 5.6F, 4F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_slide_rail", CubeListBuilder.create()
            .texOffs(745, 1347).addBox(0F, -1.6F, -48F, 2F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1017, 1299).addBox(1F, -1.6F, -46F, 1F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST))
            .texOffs(695, 1178).addBox(1F, -1.6F, -28F, 1F, 4F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST))
            .texOffs(745, 1260).addBox(0F, -1.6F, -26F, 1F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP))
            .texOffs(723, 1178).addBox(1F, -1.6F, 0F, 1F, 4F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST))
            .texOffs(765, 1260).addBox(0F, -1.6F, 2F, 1F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP))
            .texOffs(785, 1260).addBox(1F, -1.6F, 28F, 1F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST))
            .texOffs(595, 1320).addBox(0F, -1.6F, 30F, 1F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP))
            , PartPose.offsetAndRotation(20F, 5.6F, 4F, 0F, 0F, 0F));
    }
    private static void add_left_ski(PartDefinition group) {
        build_left_ski_0(group);
    }
    private static void build_left_ski_0(PartDefinition group) {
        group.addOrReplaceChild("left_ski_front_curve", CubeListBuilder.create()
            .texOffs(339, 1045).addBox(-8F, -3F, -24F, 16F, 5F, 24F)
            , PartPose.offsetAndRotation(0F, 6F, -32F, -0.349066F, 0F, 0F));
        group.addOrReplaceChild("left_ski_rear_curve", CubeListBuilder.create()
            .texOffs(47, 1133).addBox(-8F, -3F, 0F, 16F, 5F, 16F)
            , PartPose.offsetAndRotation(0F, 6F, 44F, 0.261799F, 0F, 0F));
        group.addOrReplaceChild("left_ski_tip", CubeListBuilder.create()
            .texOffs(953, 1310).addBox(-6F, -5F, -28F, 12F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(953, 1274).addBox(-6F, -5F, -24F, 12F, 2F, 8F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 6F, -32F, -0.349066F, 0F, 0F));
        group.addOrReplaceChild("left_shock_body", CubeListBuilder.create()
            .texOffs(989, 1107).addBox(-4F, -20F, -4F, 8F, 12F, 8F)
            , PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0.383972F));
        group.addOrReplaceChild("left_shock_coil_0", CubeListBuilder.create()
            .texOffs(639, 1178).addBox(-5.96254F, -12.09272F, -6F, 1F, 4F, 12F)
            .texOffs(141, 1347).addBox(-4.96254F, -12.09272F, -6F, 11F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(169, 1347).addBox(-4.96254F, -12.09272F, 4F, 11F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(553, 1260).addBox(4.03746F, -12.09272F, -4F, 2F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-0.03746F, 0.09272F, 6F, 0F, 0F, 0.383972F));
        group.addOrReplaceChild("left_shock_coil_1", CubeListBuilder.create()
            .texOffs(993, 1157).addBox(-6F, -16F, -6F, 2F, 4F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(253, 1347).addBox(-4F, -16F, -6F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(279, 1347).addBox(-4F, -16F, 4F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(575, 1260).addBox(4F, -16F, -4F, 2F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST))
            , PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, 0.383972F));
        group.addOrReplaceChild("left_shock_coil_2", CubeListBuilder.create()
            .texOffs(519, 1178).addBox(-6.03746F, -19.90728F, -5.9F, 2F, 4F, 12F)
            .texOffs(305, 1347).addBox(-4.03746F, -19.90728F, -5.9F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(331, 1347).addBox(-4.03746F, -19.90728F, 4.1F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(685, 1260).addBox(4.96254F, -19.90728F, -3.9F, 1F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0.03746F, -0.09272F, 5.9F, 0F, 0F, 0.383972F));
        group.addOrReplaceChild("left_strut", CubeListBuilder.create()
            .texOffs(1005, 854).addBox(-2F, -14F, -2.1F, 1F, 28F, 4F)
            .texOffs(441, 1231).addBox(-1F, 5F, -2.1F, 3F, 9F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(151, 1287).addBox(-1F, -14F, -2.1F, 3F, 6F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -14F, 6.1F, 0F, 0F, 0.383972F));
        group.addOrReplaceChild("left_ski_edge", CubeListBuilder.create()
            .texOffs(1, 579).addBox(-10F, 0.8F, -36F, 20F, 1F, 72F)
            .texOffs(385, 500).addBox(-10F, -2.2F, -36F, 2F, 3F, 72F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(535, 500).addBox(8F, -2.2F, -36F, 2F, 3F, 72F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(373, 579).addBox(-8F, -1.2F, -35F, 16F, 2F, 71F, Set.of(Direction.DOWN, Direction.NORTH))
            .texOffs(1, 654).addBox(-8F, -2.2F, -34F, 16F, 1F, 70F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, 5.2F, 4F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_ski_main", CubeListBuilder.create()
            .texOffs(341, 420).addBox(-8F, 1F, -38F, 16F, 1F, 76F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(617, 1355).addBox(-8F, 0F, 34F, 16F, 1F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(701, 1355).addBox(-8F, -2F, 34F, 16F, 2F, 3F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 6F, 6F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_ski_mount", CubeListBuilder.create()
            .texOffs(477, 1107).addBox(-8F, -1F, -10F, 2F, 4F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(407, 1197).addBox(-8F, -4F, -10F, 16F, 3F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(553, 1330).addBox(-8F, -4F, 6F, 16F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(631, 1362).addBox(-8F, -4F, 2F, 1F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            .texOffs(827, 1107).addBox(-6F, 0F, -10F, 14F, 3F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(821, 1215).addBox(-6F, -1F, -10F, 14F, 1F, 12F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(781, 1355).addBox(-6F, -1F, 6F, 14F, 1F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(885, 1355).addBox(-3F, -1F, 2F, 11F, 1F, 4F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(111, 1347).addBox(-2F, -3F, 2F, 10F, 2F, 4F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(949, 1355).addBox(-1F, -4F, 2F, 9F, 1F, 4F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_ski_center_rib", CubeListBuilder.create()
            .texOffs(555, 1077).addBox(-2F, -2F, -33F, 4F, 3F, 23F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(863, 1007).addBox(-2F, -2F, 10F, 4F, 3F, 28F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(275, 1362).addBox(-2F, -2F, -36F, 4F, 2F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 1380).addBox(-2F, -2F, -38F, 4F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 2F, 2F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_ski_spindle", CubeListBuilder.create()
            .texOffs(881, 1178).addBox(-4F, -6F, -6F, 1F, 8F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(529, 1260).addBox(-3F, -6F, -6F, 7F, 8F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(1, 1299).addBox(-3F, -3F, -2F, 2F, 5F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(655, 1362).addBox(-3F, -6F, -2F, 1F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(449, 1320).addBox(-1F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(609, 1347).addBox(-1F, 0F, 2F, 2F, 2F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(687, 1347).addBox(0F, -2F, 2F, 1F, 2F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(881, 1330).addBox(1F, -1F, -2F, 3F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(307, 1362).addBox(1F, 1F, 2F, 3F, 1F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -6F, 2F, 0F, 0F, 0F));
        group.addOrReplaceChild("left_ski_keel", CubeListBuilder.create()
            .texOffs(349, 654).addBox(-2F, 0.4F, -34.1F, 4F, 2F, 68F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 7.6F, 6.1F, 0F, 0F, 0F));
    }
    private static void add_right_ski(PartDefinition group) {
        build_right_ski_0(group);
    }
    private static void build_right_ski_0(PartDefinition group) {
        group.addOrReplaceChild("right_ski_front_curve", CubeListBuilder.create()
            .texOffs(421, 1045).addBox(-8F, -3F, -24F, 16F, 5F, 24F)
            , PartPose.offsetAndRotation(0F, 6F, -32F, -0.349066F, 0F, 0F));
        group.addOrReplaceChild("right_ski_rear_curve", CubeListBuilder.create()
            .texOffs(113, 1133).addBox(-8F, -3F, 0F, 16F, 5F, 16F)
            , PartPose.offsetAndRotation(0F, 6F, 44F, 0.261799F, 0F, 0F));
        group.addOrReplaceChild("right_ski_tip", CubeListBuilder.create()
            .texOffs(987, 1310).addBox(-6F, -5F, -28F, 12F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(1, 1287).addBox(-6F, -5F, -24F, 12F, 2F, 8F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 6F, -32F, -0.349066F, 0F, 0F));
        group.addOrReplaceChild("right_shock_body", CubeListBuilder.create()
            .texOffs(789, 1133).addBox(-4F, -20F, -4F, 8F, 12F, 8F)
            , PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, -0.383972F));
        group.addOrReplaceChild("right_shock_coil_0", CubeListBuilder.create()
            .texOffs(549, 1178).addBox(-6.03746F, -12.09272F, -6F, 2F, 4F, 12F)
            .texOffs(357, 1347).addBox(-4.03746F, -12.09272F, -6F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(383, 1347).addBox(-4.03746F, -12.09272F, 4F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(705, 1260).addBox(4.96254F, -12.09272F, -4F, 1F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0.03746F, 0.09272F, 6F, 0F, 0F, -0.383972F));
        group.addOrReplaceChild("right_shock_coil_1", CubeListBuilder.create()
            .texOffs(579, 1178).addBox(-6F, -16F, -6F, 2F, 4F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(409, 1347).addBox(-4F, -16F, -6F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST))
            .texOffs(435, 1347).addBox(-4F, -16F, 4F, 10F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST))
            .texOffs(597, 1260).addBox(4F, -16F, -4F, 2F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST))
            , PartPose.offsetAndRotation(0F, 0F, 6F, 0F, 0F, -0.383972F));
        group.addOrReplaceChild("right_shock_coil_2", CubeListBuilder.create()
            .texOffs(667, 1178).addBox(-5.96254F, -19.90728F, -5.9F, 1F, 4F, 12F)
            .texOffs(197, 1347).addBox(-4.96254F, -19.90728F, -5.9F, 11F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(225, 1347).addBox(-4.96254F, -19.90728F, 4.1F, 11F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(619, 1260).addBox(4.03746F, -19.90728F, -3.9F, 2F, 4F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-0.03746F, -0.09272F, 5.9F, 0F, 0F, -0.383972F));
        group.addOrReplaceChild("right_strut", CubeListBuilder.create()
            .texOffs(407, 1231).addBox(-2F, 5F, -2.1F, 4F, 9F, 4F)
            .texOffs(133, 1287).addBox(-2F, -14F, -2.1F, 4F, 6F, 4F)
            .texOffs(1007, 1007).addBox(1F, -8F, -2.1F, 1F, 13F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -14F, 6.1F, 0F, 0F, -0.383972F));
        group.addOrReplaceChild("right_ski_edge", CubeListBuilder.create()
            .texOffs(187, 579).addBox(-10F, 0.8F, -36F, 20F, 1F, 72F)
            .texOffs(685, 500).addBox(-10F, -2.2F, -36F, 2F, 3F, 72F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(835, 500).addBox(8F, -2.2F, -36F, 2F, 3F, 72F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(549, 579).addBox(-8F, -1.2F, -35F, 16F, 2F, 71F, Set.of(Direction.DOWN, Direction.NORTH))
            .texOffs(175, 654).addBox(-8F, -2.2F, -34F, 16F, 1F, 70F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, 5.2F, 4F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_ski_main", CubeListBuilder.create()
            .texOffs(527, 420).addBox(-8F, 1F, -38F, 16F, 1F, 76F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(659, 1355).addBox(-8F, 0F, 34F, 16F, 1F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(741, 1355).addBox(-8F, -2F, 34F, 16F, 2F, 3F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 6F, 6F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_ski_mount", CubeListBuilder.create()
            .texOffs(37, 1077).addBox(-8F, -4F, -10F, 9F, 7F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(165, 1157).addBox(1F, -4F, -10F, 7F, 7F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(479, 1215).addBox(1F, -3F, 2F, 1F, 6F, 8F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(99, 1362).addBox(1F, -4F, 6F, 7F, 1F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(725, 1260).addBox(2F, -1F, 2F, 1F, 4F, 8F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(511, 1347).addBox(2F, -3F, 6F, 6F, 2F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(989, 1260).addBox(3F, 0F, 2F, 5F, 3F, 8F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST))
            .texOffs(165, 1362).addBox(3F, -1F, 6F, 5F, 1F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(433, 1362).addBox(6F, -1F, 2F, 2F, 1F, 4F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST))
            .texOffs(643, 1362).addBox(7F, -4F, 2F, 1F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 0F, 2F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_ski_center_rib", CubeListBuilder.create()
            .texOffs(611, 1077).addBox(-2F, -2F, -33F, 4F, 3F, 23F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(929, 1007).addBox(-2F, -2F, 10F, 4F, 3F, 28F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(291, 1362).addBox(-2F, -2F, -36F, 4F, 2F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            .texOffs(15, 1380).addBox(-2F, -2F, -38F, 4F, 1F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 2F, 2F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_ski_spindle", CubeListBuilder.create()
            .texOffs(955, 1260).addBox(-4F, -1F, -6F, 8F, 3F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(185, 1362).addBox(-4F, 1F, 2F, 5F, 1F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(447, 1362).addBox(-1F, 0F, 2F, 2F, 1F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(699, 1347).addBox(-1F, -2F, 2F, 1F, 2F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(713, 1287).addBox(-4F, -6F, -6F, 8F, 5F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(205, 1362).addBox(-1F, -2F, -2F, 5F, 1F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(323, 1362).addBox(1F, -3F, -2F, 3F, 1F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(981, 1330).addBox(3F, -6F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(667, 1362).addBox(2F, -6F, -2F, 1F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -6F, 2F, 0F, 0F, 0F));
        group.addOrReplaceChild("right_ski_keel", CubeListBuilder.create()
            .texOffs(495, 654).addBox(-2F, 0.4F, -34.1F, 4F, 2F, 68F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, 7.6F, 6.1F, 0F, 0F, 0F));
    }
    private static void add_steering(PartDefinition group) {
        build_steering_0(group);
    }
    private static void build_steering_0(PartDefinition group) {
        group.addOrReplaceChild("handlebar_post", CubeListBuilder.create()
            .texOffs(629, 1330).addBox(-4F, 3F, -2F, 8F, 1F, 6F)
            .texOffs(659, 1330).addBox(-4F, 1F, -1F, 8F, 2F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(573, 1197).addBox(-4F, -10F, 0F, 8F, 11F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            .texOffs(995, 1274).addBox(-4F, -10F, -4F, 8F, 6F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(0F, -10F, 6F, 0.20944F, 0F, 0F));
        group.addOrReplaceChild("left_grip", CubeListBuilder.create()
            .texOffs(419, 1178).addBox(-8F, -4F, -4F, 16F, 8F, 8F)
            , PartPose.offsetAndRotation(-32F, -24F, 6F, 0F, 0F, 0.139626F));
        group.addOrReplaceChild("right_grip", CubeListBuilder.create()
            .texOffs(469, 1178).addBox(-8F, -4F, -4F, 16F, 8F, 8F)
            , PartPose.offsetAndRotation(32F, -24F, 6F, 0F, 0F, -0.139626F));
        group.addOrReplaceChild("left_brake_lever", CubeListBuilder.create()
            .texOffs(35, 1320).addBox(-6F, -2F, -2F, 12F, 4F, 4F)
            , PartPose.offsetAndRotation(-30F, -22F, -2F, 0F, -0.20944F, 0F));
        group.addOrReplaceChild("left_handlebar_rise", CubeListBuilder.create()
            .texOffs(75, 1362).addBox(-1F, 1F, -1.9F, 7F, 1F, 4F)
            .texOffs(809, 1330).addBox(2F, -2F, -1.9F, 4F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST))
            , PartPose.offsetAndRotation(-26F, -20F, 5.9F, 0F, 0F, 0.226893F));
        group.addOrReplaceChild("right_brake_lever", CubeListBuilder.create()
            .texOffs(69, 1320).addBox(-6F, -2F, -2F, 12F, 4F, 4F)
            , PartPose.offsetAndRotation(30F, -22F, -2F, 0F, 0.20944F, 0F));
        group.addOrReplaceChild("right_handlebar_rise", CubeListBuilder.create()
            .texOffs(357, 1320).addBox(-6F, -2F, -1.9F, 4F, 4F, 4F)
            .texOffs(259, 1362).addBox(-2F, 1F, -1.9F, 3F, 1F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(26F, -20F, 5.9F, 0F, 0F, -0.226893F));
        group.addOrReplaceChild("handlebar_clamp", CubeListBuilder.create()
            .texOffs(829, 1178).addBox(-8F, -4F, -4F, 4F, 8F, 8F)
            .texOffs(855, 1178).addBox(4F, -4F, -4F, 4F, 8F, 8F)
            .texOffs(461, 1347).addBox(-4F, -4F, -4F, 8F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH))
            .texOffs(1, 1362).addBox(-4F, -4F, 0F, 8F, 1F, 4F, Set.of(Direction.UP, Direction.SOUTH))
            , PartPose.offsetAndRotation(0F, -18F, 4F, 0F, 0F, 0F));
        group.addOrReplaceChild("handlebar_crossbar", CubeListBuilder.create()
            .texOffs(595, 1330).addBox(-20F, -2F, -2.1F, 12F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(917, 1355).addBox(-19F, 1F, -2.1F, 11F, 1F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST))
            .texOffs(879, 1339).addBox(-8F, -2F, -2.1F, 28F, 2F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(993, 1330).addBox(8F, 0F, -2.1F, 11F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            .texOffs(751, 1362).addBox(19F, 0F, -2.1F, 1F, 1F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST))
            , PartPose.offsetAndRotation(0F, -22F, 6.1F, 0F, 0F, 0F));
    }
    // Paint and lamps are independent render passes, sharing exactly the original geometry.
    public void renderBase(PoseStack pose,VertexConsumer buffer,int light,int overlay,boolean dyed,boolean lit){
        if(dyed) for(ModelPart p:paintParts)p.visible=false;
        if(lit) for(ModelPart p:headlights)p.visible=false;
        try{renderToBuffer(pose,buffer,light,overlay,1,1,1,1);}
        finally{for(ModelPart p:paintParts)p.visible=true;for(ModelPart p:headlights)p.visible=true;}
    }
    private void renderBodyParts(ModelPart[] parts,PoseStack pose,VertexConsumer buffer,int light,int overlay,float r,float g,float b){
        pose.pushPose();pose.scale(.25f,.25f,.25f);
        root.translateAndRotate(pose);vehicle.translateAndRotate(pose);body.translateAndRotate(pose);
        for(ModelPart part:parts)part.render(pose,buffer,light,overlay,r,g,b,1f);
        pose.popPose();
    }
    public void renderPaint(PoseStack pose,VertexConsumer buffer,int light,int overlay,float r,float g,float b){
        renderBodyParts(paintParts,pose,buffer,light,overlay,r,g,b);
    }
    public void renderHeadlights(PoseStack pose,VertexConsumer buffer,int light,int overlay){
        renderBodyParts(headlights,pose,buffer,light,overlay,1,1,1);
    }
    /** Both belt runs move at ground speed in opposite directions. The end
     * portions disappear into the existing rounded belt instead of extending it. */
    public void setTrackTravel(float blocks){
        float phase=(blocks*64)%12f;
        for(int i=0;i<9;i++){
            moveTread(lowerTread[i],treadZ[i]+phase,14f,true);
            moveTread(upperTread[i],treadZ[i]-phase,-9.2f,false);
        }
    }
    private static void moveTread(ModelPart part,float z,float y,boolean bottom){
        while(z<-50)z+=108;while(z>58)z-=108;
        float bend=Math.max(0,Math.max(-44-z,z-52));
        part.z=z;part.y=y+(bottom?-1:1)*bend*.65f;
        part.xRot=(bottom?1:-1)*Math.signum(z-4)*bend*.10f;
    }
    public void setSteering(float yawRadians) {
        steering.yRot = yawRadians;
        leftSki.yRot = yawRadians;
        rightSki.yRot = yawRadians;
    }
    @Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        steering.yRot = leftSki.yRot = rightSki.yRot = 0F;
    }
    @Override public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha) {
        poseStack.pushPose();
        poseStack.scale(0.25F, 0.25F, 0.25F);
        root.render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }
}
