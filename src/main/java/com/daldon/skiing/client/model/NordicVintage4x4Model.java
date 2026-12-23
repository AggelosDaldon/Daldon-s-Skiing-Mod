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
public final class NordicVintage4x4Model<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("daldonsskiing", "nordic_vintage_4x4"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation("daldonsskiing", "textures/entity/nordic_vintage_4x4.png");
    private final ModelPart root, vehicle;
    public final ModelPart chassis, front_left_wheel, front_right_wheel, rear_left_wheel, rear_right_wheel, headlights, interior, windshield_glass, fixed_glass, left_door, left_door_glass, right_door, right_door_glass, driver_seat, front_passenger_seat, rear_left_seat, rear_right_seat, steering_wheel, ignition_key, roof_switch_1, roof_switch_2, roof_switch_3, roof_switch_4, taillights, reverse_lights, tailgate, tailgate_glass, spare_wheel, roof_rack, roof_cargo_1, roof_cargo_2, roof_cargo_3, roof_lamp_mount, roof_lamps, flood_mount, flood_head, flood_lens, plow_mount, plow_blade, plow_ram, boot_cargo_1, boot_cargo_2, boot_cargo_3;
    private boolean rack, spots, flood, plow, frontOn, rearOn, reverseOn, spotsOn, floodOn;
    private int roofStage, bootStage;
    public static final int PLOW_CLEAR_LANE_BLOCKS = 5;
    public static final Vec3 DRIVER_SEAT = new Vec3(-6.5/16.0, 17.75/16.0, -2/16.0);
    public static final Vec3 FRONT_PASSENGER_SEAT = new Vec3(6.5/16.0, 17.75/16.0, -2/16.0);
    public static final Vec3 REAR_LEFT_SEAT = new Vec3(-6.5/16.0, 17.75/16.0, 11.75/16.0);
    public static final Vec3 REAR_RIGHT_SEAT = new Vec3(6.5/16.0, 17.75/16.0, 11.75/16.0);
    public NordicVintage4x4Model(ModelPart root) {
        this.root = root;
        this.vehicle = root.getChild("vehicle");
        chassis = vehicle.getChild("chassis");
        front_left_wheel = vehicle.getChild("front_left_wheel");
        front_right_wheel = vehicle.getChild("front_right_wheel");
        rear_left_wheel = vehicle.getChild("rear_left_wheel");
        rear_right_wheel = vehicle.getChild("rear_right_wheel");
        headlights = vehicle.getChild("headlights");
        interior = vehicle.getChild("interior");
        windshield_glass = vehicle.getChild("windshield_glass");
        fixed_glass = vehicle.getChild("fixed_glass");
        left_door = vehicle.getChild("left_door");
        left_door_glass = vehicle.getChild("left_door_glass");
        right_door = vehicle.getChild("right_door");
        right_door_glass = vehicle.getChild("right_door_glass");
        driver_seat = vehicle.getChild("driver_seat");
        front_passenger_seat = vehicle.getChild("front_passenger_seat");
        rear_left_seat = vehicle.getChild("rear_left_seat");
        rear_right_seat = vehicle.getChild("rear_right_seat");
        steering_wheel = vehicle.getChild("steering_wheel");
        ignition_key = vehicle.getChild("ignition_key");
        roof_switch_1 = vehicle.getChild("roof_switch_1");
        roof_switch_2 = vehicle.getChild("roof_switch_2");
        roof_switch_3 = vehicle.getChild("roof_switch_3");
        roof_switch_4 = vehicle.getChild("roof_switch_4");
        taillights = vehicle.getChild("taillights");
        reverse_lights = vehicle.getChild("reverse_lights");
        tailgate = vehicle.getChild("tailgate");
        tailgate_glass = vehicle.getChild("tailgate_glass");
        spare_wheel = vehicle.getChild("spare_wheel");
        roof_rack = vehicle.getChild("roof_rack");
        roof_cargo_1 = vehicle.getChild("roof_cargo_1");
        roof_cargo_2 = vehicle.getChild("roof_cargo_2");
        roof_cargo_3 = vehicle.getChild("roof_cargo_3");
        roof_lamp_mount = vehicle.getChild("roof_lamp_mount");
        roof_lamps = vehicle.getChild("roof_lamps");
        flood_mount = vehicle.getChild("flood_mount");
        flood_head = vehicle.getChild("flood_head");
        flood_lens = vehicle.getChild("flood_lens");
        plow_mount = vehicle.getChild("plow_mount");
        plow_blade = vehicle.getChild("plow_blade");
        plow_ram = vehicle.getChild("plow_ram");
        boot_cargo_1 = vehicle.getChild("boot_cargo_1");
        boot_cargo_2 = vehicle.getChild("boot_cargo_2");
        boot_cargo_3 = vehicle.getChild("boot_cargo_3");
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition vehicle = mesh.getRoot().addOrReplaceChild("vehicle", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition chassis = vehicle.addOrReplaceChild("chassis", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_chassis_0(chassis);
        add_chassis_1(chassis);
        PartDefinition front_left_wheel = vehicle.addOrReplaceChild("front_left_wheel", CubeListBuilder.create(), PartPose.offset(-59F, -30F, -74F));
        add_front_left_wheel_0(front_left_wheel);
        PartDefinition front_right_wheel = vehicle.addOrReplaceChild("front_right_wheel", CubeListBuilder.create(), PartPose.offset(59F, -30F, -74F));
        add_front_right_wheel_0(front_right_wheel);
        PartDefinition rear_left_wheel = vehicle.addOrReplaceChild("rear_left_wheel", CubeListBuilder.create(), PartPose.offset(-59F, -30F, 74F));
        add_rear_left_wheel_0(rear_left_wheel);
        PartDefinition rear_right_wheel = vehicle.addOrReplaceChild("rear_right_wheel", CubeListBuilder.create(), PartPose.offset(59F, -30F, 74F));
        add_rear_right_wheel_0(rear_right_wheel);
        PartDefinition headlights = vehicle.addOrReplaceChild("headlights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_headlights_0(headlights);
        PartDefinition interior = vehicle.addOrReplaceChild("interior", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_interior_0(interior);
        PartDefinition windshield_glass = vehicle.addOrReplaceChild("windshield_glass", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_windshield_glass_0(windshield_glass);
        PartDefinition fixed_glass = vehicle.addOrReplaceChild("fixed_glass", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_fixed_glass_0(fixed_glass);
        PartDefinition left_door = vehicle.addOrReplaceChild("left_door", CubeListBuilder.create(), PartPose.offset(-61F, -62F, -41F));
        add_left_door_0(left_door);
        PartDefinition left_door_glass = vehicle.addOrReplaceChild("left_door_glass", CubeListBuilder.create(), PartPose.offset(-61F, -62F, -41F));
        add_left_door_glass_0(left_door_glass);
        PartDefinition right_door = vehicle.addOrReplaceChild("right_door", CubeListBuilder.create(), PartPose.offset(61F, -62F, -41F));
        add_right_door_0(right_door);
        PartDefinition right_door_glass = vehicle.addOrReplaceChild("right_door_glass", CubeListBuilder.create(), PartPose.offset(61F, -62F, -41F));
        add_right_door_glass_0(right_door_glass);
        PartDefinition driver_seat = vehicle.addOrReplaceChild("driver_seat", CubeListBuilder.create(), PartPose.offset(-26F, -71F, -8F));
        add_driver_seat_0(driver_seat);
        PartDefinition front_passenger_seat = vehicle.addOrReplaceChild("front_passenger_seat", CubeListBuilder.create(), PartPose.offset(26F, -71F, -8F));
        add_front_passenger_seat_0(front_passenger_seat);
        PartDefinition rear_left_seat = vehicle.addOrReplaceChild("rear_left_seat", CubeListBuilder.create(), PartPose.offset(-26F, -71F, 47F));
        add_rear_left_seat_0(rear_left_seat);
        PartDefinition rear_right_seat = vehicle.addOrReplaceChild("rear_right_seat", CubeListBuilder.create(), PartPose.offset(26F, -71F, 47F));
        add_rear_right_seat_0(rear_right_seat);
        PartDefinition steering_wheel = vehicle.addOrReplaceChild("steering_wheel", CubeListBuilder.create(), PartPose.offset(-26F, -82F, -26F));
        add_steering_wheel_0(steering_wheel);
        PartDefinition ignition_key = vehicle.addOrReplaceChild("ignition_key", CubeListBuilder.create(), PartPose.offset(-8.5F, -79.5F, -27F));
        add_ignition_key_0(ignition_key);
        PartDefinition roof_switch_1 = vehicle.addOrReplaceChild("roof_switch_1", CubeListBuilder.create(), PartPose.offset(-18F, -163F, -33F));
        add_roof_switch_1_0(roof_switch_1);
        PartDefinition roof_switch_2 = vehicle.addOrReplaceChild("roof_switch_2", CubeListBuilder.create(), PartPose.offset(-6F, -163F, -33F));
        add_roof_switch_2_0(roof_switch_2);
        PartDefinition roof_switch_3 = vehicle.addOrReplaceChild("roof_switch_3", CubeListBuilder.create(), PartPose.offset(6F, -163F, -33F));
        add_roof_switch_3_0(roof_switch_3);
        PartDefinition roof_switch_4 = vehicle.addOrReplaceChild("roof_switch_4", CubeListBuilder.create(), PartPose.offset(18F, -163F, -33F));
        add_roof_switch_4_0(roof_switch_4);
        PartDefinition taillights = vehicle.addOrReplaceChild("taillights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_taillights_0(taillights);
        PartDefinition reverse_lights = vehicle.addOrReplaceChild("reverse_lights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_reverse_lights_0(reverse_lights);
        PartDefinition tailgate = vehicle.addOrReplaceChild("tailgate", CubeListBuilder.create(), PartPose.offset(53F, -64F, 109F));
        add_tailgate_0(tailgate);
        PartDefinition tailgate_glass = vehicle.addOrReplaceChild("tailgate_glass", CubeListBuilder.create(), PartPose.offset(53F, -64F, 109F));
        add_tailgate_glass_0(tailgate_glass);
        PartDefinition spare_wheel = vehicle.addOrReplaceChild("spare_wheel", CubeListBuilder.create(), PartPose.offset(53F, -64F, 109F));
        add_spare_wheel_0(spare_wheel);
        PartDefinition roof_rack = vehicle.addOrReplaceChild("roof_rack", CubeListBuilder.create(), PartPose.offset(0F, -175F, 0F));
        add_roof_rack_0(roof_rack);
        PartDefinition roof_cargo_1 = vehicle.addOrReplaceChild("roof_cargo_1", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_roof_cargo_1_0(roof_cargo_1);
        PartDefinition roof_cargo_2 = vehicle.addOrReplaceChild("roof_cargo_2", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_roof_cargo_2_0(roof_cargo_2);
        PartDefinition roof_cargo_3 = vehicle.addOrReplaceChild("roof_cargo_3", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_roof_cargo_3_0(roof_cargo_3);
        PartDefinition roof_lamp_mount = vehicle.addOrReplaceChild("roof_lamp_mount", CubeListBuilder.create(), PartPose.offset(0F, -175F, -40F));
        add_roof_lamp_mount_0(roof_lamp_mount);
        PartDefinition roof_lamps = vehicle.addOrReplaceChild("roof_lamps", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_roof_lamps_0(roof_lamps);
        PartDefinition flood_mount = vehicle.addOrReplaceChild("flood_mount", CubeListBuilder.create(), PartPose.offset(0F, -175F, 96F));
        add_flood_mount_0(flood_mount);
        PartDefinition flood_head = vehicle.addOrReplaceChild("flood_head", CubeListBuilder.create(), PartPose.offset(0F, -183F, 96.5F));
        add_flood_head_0(flood_head);
        PartDefinition flood_lens = vehicle.addOrReplaceChild("flood_lens", CubeListBuilder.create(), PartPose.offset(0F, -183F, 96.5F));
        add_flood_lens_0(flood_lens);
        PartDefinition plow_mount = vehicle.addOrReplaceChild("plow_mount", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_plow_mount_0(plow_mount);
        PartDefinition plow_blade = vehicle.addOrReplaceChild("plow_blade", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_plow_blade_0(plow_blade);
        PartDefinition plow_ram = vehicle.addOrReplaceChild("plow_ram", CubeListBuilder.create(), PartPose.offset(0F, -45F, -146F));
        add_plow_ram_0(plow_ram);
        PartDefinition boot_cargo_1 = vehicle.addOrReplaceChild("boot_cargo_1", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_boot_cargo_1_0(boot_cargo_1);
        PartDefinition boot_cargo_2 = vehicle.addOrReplaceChild("boot_cargo_2", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_boot_cargo_2_0(boot_cargo_2);
        PartDefinition boot_cargo_3 = vehicle.addOrReplaceChild("boot_cargo_3", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_boot_cargo_3_0(boot_cargo_3);
        return LayerDefinition.create(mesh,2048,2048);
    }
    private static void add_chassis_0(PartDefinition g) {
        g.addOrReplaceChild("left_frame_rail", CubeListBuilder.create().texOffs(1,1).addBox(-3.5F, -4F, -106F, 7F, 8F, 212F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-26.5F, -38F, 0F));
        g.addOrReplaceChild("right_frame_rail", CubeListBuilder.create().texOffs(441,1).addBox(-3.5F, -4F, -106F, 7F, 8F, 212F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(26.5F, -38F, 0F));
        g.addOrReplaceChild("chassis_crossmember_0", CubeListBuilder.create().texOffs(1037,1422).addBox(-23F, -2.5F, -2.5F, 46F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -37.5F, -97.5F));
        g.addOrReplaceChild("chassis_crossmember_1", CubeListBuilder.create().texOffs(1141,1422).addBox(-23F, -2.5F, -2.5F, 46F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -37.5F, -37.5F));
        g.addOrReplaceChild("chassis_crossmember_2", CubeListBuilder.create().texOffs(1245,1422).addBox(-23F, -2.5F, -2.5F, 46F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -37.5F, 34.5F));
        g.addOrReplaceChild("chassis_crossmember_3", CubeListBuilder.create().texOffs(1349,1422).addBox(-23F, -2.5F, -2.5F, 46F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -37.5F, 98.5F));
        g.addOrReplaceChild("front_axle", CubeListBuilder.create().texOffs(1,1422).addBox(-47F, -3F, -2.5F, 94F, 6F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -30F, -74F));
        g.addOrReplaceChild("front_differential", CubeListBuilder.create().texOffs(1999,1389).addBox(-7F, -2F, -5F, 14F, 4F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, -74F));
        g.addOrReplaceChild("rear_axle", CubeListBuilder.create().texOffs(201,1422).addBox(-47F, -3F, -2.5F, 94F, 6F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -30F, 74F));
        g.addOrReplaceChild("rear_differential", CubeListBuilder.create().texOffs(1,1406).addBox(-7F, -2F, -5F, 14F, 4F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, 74F));
        g.addOrReplaceChild("driveshaft", CubeListBuilder.create().texOffs(1,223).addBox(-2F, -2F, -71.5F, 4F, 4F, 143F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -31F, 0F));
        g.addOrReplaceChild("front_undertray", CubeListBuilder.create().texOffs(1589,491).addBox(-36F, -9.5F, -30.5F, 72F, 19F, 61F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -51.5F, -77.5F));
        g.addOrReplaceChild("engine_upper", CubeListBuilder.create().texOffs(155,592).addBox(-50F, -8.5F, -30.5F, 100F, 17F, 61F, Set.of(Direction.UP)), PartPose.offset(0F, -69.5F, -77.5F));
        g.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(959,674).addBox(-53F, -2.5F, -30.5F, 106F, 5F, 61F, Set.of(Direction.DOWN)), PartPose.offset(0F, -80.5F, -77.5F));
        g.addOrReplaceChild("hood_center", CubeListBuilder.create().texOffs(393,931).addBox(-34F, -1.5F, -25F, 68F, 3F, 50F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -84.5F, -77F));
        g.addOrReplaceChild("left_front_fender", CubeListBuilder.create().texOffs(479,592).addBox(-5F, -8.5F, -30.5F, 10F, 17F, 61F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-55F, -69.5F, -77.5F));
        g.addOrReplaceChild("right_front_fender", CubeListBuilder.create().texOffs(623,592).addBox(-5F, -8.5F, -30.5F, 10F, 17F, 61F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(55F, -69.5F, -77.5F));
        g.addOrReplaceChild("left_front_fender_cap", CubeListBuilder.create().texOffs(1911,592).addBox(-3.5F, -2.5F, -30.5F, 7F, 5F, 61F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(-56.5F, -80.5F, -77.5F));
        g.addOrReplaceChild("right_front_fender_cap", CubeListBuilder.create().texOffs(1295,674).addBox(-3.5F, -2.5F, -30.5F, 7F, 5F, 61F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(56.5F, -80.5F, -77.5F));
        g.addOrReplaceChild("left_front_arch_flare", CubeListBuilder.create().texOffs(1865,674).addBox(-2.5F, -2.5F, -30F, 5F, 5F, 60F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-62.5F, -63.5F, -76F));
        g.addOrReplaceChild("right_front_arch_flare", CubeListBuilder.create().texOffs(1,744).addBox(-2.5F, -2.5F, -30F, 5F, 5F, 60F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(62.5F, -63.5F, -76F));
        g.addOrReplaceChild("front_nose", CubeListBuilder.create().texOffs(1773,1041).addBox(-60F, -16.5F, -5.5F, 120F, 33F, 11F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -61.5F, -113.5F));
        g.addOrReplaceChild("nose_brow", CubeListBuilder.create().texOffs(1221,1369).addBox(-60F, -2.5F, -5.5F, 120F, 5F, 11F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -80.5F, -113.5F));
        g.addOrReplaceChild("front_bumper", CubeListBuilder.create().texOffs(759,1289).addBox(-64F, -5.5F, -7.5F, 128F, 11F, 15F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -39.5F, -117.5F));
        g.addOrReplaceChild("front_skid", CubeListBuilder.create().texOffs(1833,1389).addBox(-36F, -2F, -5F, 72F, 4F, 10F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -32F, -118F));
        g.addOrReplaceChild("radiator_grille", CubeListBuilder.create().texOffs(1253,1345).addBox(-27F, -8.5F, -1.5F, 54F, 17F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -66.5F, -120.5F));
        g.addOrReplaceChild("grille_surround_top", CubeListBuilder.create().texOffs(419,1456).addBox(-28F, -1F, -1F, 56F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -76F, -120F));
        g.addOrReplaceChild("grille_surround_bottom", CubeListBuilder.create().texOffs(537,1456).addBox(-28F, -1F, -1F, 56F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -57F, -120F));
        g.addOrReplaceChild("l_round_bezel_0", CubeListBuilder.create().texOffs(1567,1456).addBox(-5F, -1F, -1F, 10F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -57F, -120F));
        g.addOrReplaceChild("l_round_bezel_1", CubeListBuilder.create().texOffs(1415,1456).addBox(-8F, -1F, -1F, 16F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -59F, -120F));
        g.addOrReplaceChild("l_round_bezel_2", CubeListBuilder.create().texOffs(1163,1456).addBox(-9F, -1F, -1F, 18F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -61F, -120F));
        g.addOrReplaceChild("l_round_bezel_3", CubeListBuilder.create().texOffs(979,1456).addBox(-10F, -1F, -1F, 20F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -63F, -120F));
        g.addOrReplaceChild("l_round_bezel_4", CubeListBuilder.create().texOffs(1953,1435).addBox(-11F, -3F, -1F, 22F, 6F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -67F, -120F));
        g.addOrReplaceChild("l_round_bezel_5", CubeListBuilder.create().texOffs(1025,1456).addBox(-10F, -1F, -1F, 20F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -71F, -120F));
        g.addOrReplaceChild("l_round_bezel_6", CubeListBuilder.create().texOffs(1205,1456).addBox(-9F, -1F, -1F, 18F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -73F, -120F));
        g.addOrReplaceChild("l_round_bezel_7", CubeListBuilder.create().texOffs(1453,1456).addBox(-8F, -1F, -1F, 16F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -75F, -120F));
        g.addOrReplaceChild("l_round_bezel_8", CubeListBuilder.create().texOffs(1593,1456).addBox(-5F, -1F, -1F, 10F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -77F, -120F));
        g.addOrReplaceChild("r_round_bezel_0", CubeListBuilder.create().texOffs(1619,1456).addBox(-5F, -1F, -1F, 10F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -57F, -120F));
        g.addOrReplaceChild("r_round_bezel_1", CubeListBuilder.create().texOffs(1491,1456).addBox(-8F, -1F, -1F, 16F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -59F, -120F));
        g.addOrReplaceChild("r_round_bezel_2", CubeListBuilder.create().texOffs(1247,1456).addBox(-9F, -1F, -1F, 18F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -61F, -120F));
        g.addOrReplaceChild("r_round_bezel_3", CubeListBuilder.create().texOffs(1071,1456).addBox(-10F, -1F, -1F, 20F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -63F, -120F));
        g.addOrReplaceChild("r_round_bezel_4", CubeListBuilder.create().texOffs(1,1446).addBox(-11F, -3F, -1F, 22F, 6F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -67F, -120F));
        g.addOrReplaceChild("r_round_bezel_5", CubeListBuilder.create().texOffs(1117,1456).addBox(-10F, -1F, -1F, 20F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -71F, -120F));
        g.addOrReplaceChild("r_round_bezel_6", CubeListBuilder.create().texOffs(1289,1456).addBox(-9F, -1F, -1F, 18F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -73F, -120F));
        g.addOrReplaceChild("r_round_bezel_7", CubeListBuilder.create().texOffs(1529,1456).addBox(-8F, -1F, -1F, 16F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -75F, -120F));
        g.addOrReplaceChild("r_round_bezel_8", CubeListBuilder.create().texOffs(1645,1456).addBox(-5F, -1F, -1F, 10F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -77F, -120F));
        g.addOrReplaceChild("front_plate", CubeListBuilder.create().texOffs(1899,1435).addBox(-12F, -3F, -1F, 24F, 6F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -50F, -120F));
        g.addOrReplaceChild("left_tow_hook", CubeListBuilder.create().texOffs(1301,1446).addBox(-3.5F, -2.5F, -1F, 7F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-40.5F, -39.5F, -126F));
        g.addOrReplaceChild("right_tow_hook", CubeListBuilder.create().texOffs(1321,1446).addBox(-3.5F, -2.5F, -1F, 7F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(40.5F, -39.5F, -126F));
        g.addOrReplaceChild("cabin_floor_front", CubeListBuilder.create().texOffs(417,491).addBox(-55F, -3.5F, -45F, 110F, 7F, 90F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -52.5F, -2F));
        g.addOrReplaceChild("cabin_floor_rear", CubeListBuilder.create().texOffs(649,674).addBox(-47F, -3.5F, -30F, 94F, 7F, 60F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -52.5F, 73F));
        g.addOrReplaceChild("left_rear_floor_front_corner", CubeListBuilder.create().texOffs(89,1406).addBox(-4F, -3.5F, -3.5F, 8F, 7F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-51F, -52.5F, 46.5F));
        g.addOrReplaceChild("right_rear_floor_front_corner", CubeListBuilder.create().texOffs(121,1406).addBox(-4F, -3.5F, -3.5F, 8F, 7F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(51F, -52.5F, 46.5F));
        g.addOrReplaceChild("left_rear_floor_back_corner", CubeListBuilder.create().texOffs(1453,1406).addBox(-4F, -3.5F, -2.5F, 8F, 7F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-51F, -52.5F, 100.5F));
        g.addOrReplaceChild("right_rear_floor_back_corner", CubeListBuilder.create().texOffs(1481,1406).addBox(-4F, -3.5F, -2.5F, 8F, 7F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(51F, -52.5F, 100.5F));
    }
    private static void add_chassis_1(PartDefinition g) {
        g.addOrReplaceChild("left_rocker_sill", CubeListBuilder.create().texOffs(819,491).addBox(-2.5F, -3F, -45F, 5F, 6F, 90F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-57.5F, -59F, -2F));
        g.addOrReplaceChild("right_rocker_sill", CubeListBuilder.create().texOffs(1011,491).addBox(-2.5F, -3F, -45F, 5F, 6F, 90F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(57.5F, -59F, -2F));
        g.addOrReplaceChild("left_rear_sill", CubeListBuilder.create().texOffs(857,744).addBox(-2.5F, -0.5F, -30F, 5F, 1F, 60F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-57.5F, -61.5F, 73F));
        g.addOrReplaceChild("right_rear_sill", CubeListBuilder.create().texOffs(989,744).addBox(-2.5F, -0.5F, -30F, 5F, 1F, 60F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(57.5F, -61.5F, 73F));
        g.addOrReplaceChild("left_running_board", CubeListBuilder.create().texOffs(767,592).addBox(-3.5F, -2.5F, -35F, 7F, 5F, 70F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-63.5F, -53.5F, -8F));
        g.addOrReplaceChild("right_running_board", CubeListBuilder.create().texOffs(923,592).addBox(-3.5F, -2.5F, -35F, 7F, 5F, 70F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(63.5F, -53.5F, -8F));
        g.addOrReplaceChild("firewall", CubeListBuilder.create().texOffs(1563,1091).addBox(-53F, -18F, -2F, 106F, 36F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -74F, -45F));
        g.addOrReplaceChild("left_a_pillar", CubeListBuilder.create().texOffs(2023,223).addBox(-3.5F, -53F, -2.5F, 7F, 106F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-56.5F, -115F, -44.5F));
        g.addOrReplaceChild("right_a_pillar", CubeListBuilder.create().texOffs(1937,1).addBox(-3.5F, -53F, -2.5F, 7F, 106F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(56.5F, -115F, -44.5F));
        g.addOrReplaceChild("windscreen_sill", CubeListBuilder.create().texOffs(1075,1435).addBox(-53F, -1.5F, -2.5F, 106F, 3F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -93.5F, -44.5F));
        g.addOrReplaceChild("windscreen_header", CubeListBuilder.create().texOffs(673,1389).addBox(-53F, -5F, -2.5F, 106F, 10F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -163F, -44.5F));
        g.addOrReplaceChild("wiper_base_0", CubeListBuilder.create().texOffs(93,1456).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-28F, -94.5F, -47F));
        g.addOrReplaceChild("wiper_arm_0", CubeListBuilder.create().texOffs(2041,674).addBox(-1F, -3F, -0.5F, 2F, 6F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-28F, -98F, -46.5F));
        g.addOrReplaceChild("wiper_blade_0", CubeListBuilder.create().texOffs(73,1464).addBox(-8F, -1F, -0.5F, 16F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(-19F, -100F, -46.5F));
        g.addOrReplaceChild("wiper_base_1", CubeListBuilder.create().texOffs(109,1456).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -94.5F, -47F));
        g.addOrReplaceChild("wiper_arm_1", CubeListBuilder.create().texOffs(2041,744).addBox(-1F, -3F, -0.5F, 2F, 6F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -98F, -46.5F));
        g.addOrReplaceChild("wiper_blade_1", CubeListBuilder.create().texOffs(109,1464).addBox(-8F, -1F, -0.5F, 16F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(29F, -100F, -46.5F));
        g.addOrReplaceChild("left_b_pillar", CubeListBuilder.create().texOffs(1975,223).addBox(-2.5F, -53F, -3F, 5F, 106F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-57.5F, -115F, 34F));
        g.addOrReplaceChild("left_rear_quarter_panel", CubeListBuilder.create().texOffs(685,372).addBox(-2.5F, -23F, -30.5F, 5F, 46F, 61F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST)), PartPose.offset(-57.5F, -85F, 67.5F));
        g.addOrReplaceChild("left_rear_quarter_top", CubeListBuilder.create().texOffs(1643,592).addBox(-2.5F, -5F, -30.5F, 5F, 10F, 61F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-57.5F, -163F, 67.5F));
        g.addOrReplaceChild("left_rear_c_pillar", CubeListBuilder.create().texOffs(1963,1).addBox(-2.5F, -53F, -2.5F, 5F, 106F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-57.5F, -115F, 100.5F));
        g.addOrReplaceChild("left_rear_arch_flare", CubeListBuilder.create().texOffs(605,744).addBox(-2.5F, -2.5F, -28.5F, 5F, 5F, 57F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-62.5F, -64.5F, 73.5F));
        g.addOrReplaceChild("right_b_pillar", CubeListBuilder.create().texOffs(1999,223).addBox(-2.5F, -53F, -3F, 5F, 106F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(57.5F, -115F, 34F));
        g.addOrReplaceChild("right_rear_quarter_panel", CubeListBuilder.create().texOffs(819,372).addBox(-2.5F, -23F, -30.5F, 5F, 46F, 61F, Set.of(Direction.DOWN, Direction.EAST, Direction.WEST)), PartPose.offset(57.5F, -85F, 67.5F));
        g.addOrReplaceChild("right_rear_quarter_top", CubeListBuilder.create().texOffs(1777,592).addBox(-2.5F, -5F, -30.5F, 5F, 10F, 61F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(57.5F, -163F, 67.5F));
        g.addOrReplaceChild("right_rear_c_pillar", CubeListBuilder.create().texOffs(1985,1).addBox(-2.5F, -53F, -2.5F, 5F, 106F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(57.5F, -115F, 100.5F));
        g.addOrReplaceChild("right_rear_arch_flare", CubeListBuilder.create().texOffs(731,744).addBox(-2.5F, -2.5F, -28.5F, 5F, 5F, 57F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(62.5F, -64.5F, 73.5F));
        g.addOrReplaceChild("roof_main", CubeListBuilder.create().texOffs(881,1).addBox(-60F, -2.5F, -75F, 120F, 5F, 150F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -170.5F, 28F));
        g.addOrReplaceChild("roof_cap", CubeListBuilder.create().texOffs(1423,1).addBox(-55F, -1F, -73F, 110F, 2F, 146F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -174F, 28F));
        g.addOrReplaceChild("left_rain_gutter", CubeListBuilder.create().texOffs(297,223).addBox(-1F, -1F, -72F, 2F, 2F, 144F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-61F, -168.5F, 27F));
        g.addOrReplaceChild("right_rain_gutter", CubeListBuilder.create().texOffs(591,223).addBox(-1F, -1F, -72F, 2F, 2F, 144F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(61F, -168.5F, 27F));
        g.addOrReplaceChild("left_front_seal", CubeListBuilder.create().texOffs(2033,1).addBox(-0.5F, -52F, -1.5F, 1F, 104F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-52F, -114F, -41.5F));
        g.addOrReplaceChild("left_rear_seal", CubeListBuilder.create().texOffs(953,372).addBox(-0.5F, -52F, -1.5F, 1F, 104F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-52F, -114F, 30.5F));
        g.addOrReplaceChild("left_top_seal", CubeListBuilder.create().texOffs(1359,592).addBox(-0.5F, -1F, -34.5F, 1F, 2F, 69F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-52F, -167F, -5.5F));
        g.addOrReplaceChild("right_front_seal", CubeListBuilder.create().texOffs(963,372).addBox(-0.5F, -52F, -1.5F, 1F, 104F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(52F, -114F, -41.5F));
        g.addOrReplaceChild("right_rear_seal", CubeListBuilder.create().texOffs(973,372).addBox(-0.5F, -52F, -1.5F, 1F, 104F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(52F, -114F, 30.5F));
        g.addOrReplaceChild("right_top_seal", CubeListBuilder.create().texOffs(1501,592).addBox(-0.5F, -1F, -34.5F, 1F, 2F, 69F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(52F, -167F, -5.5F));
        g.addOrReplaceChild("rear_lower_crosspiece", CubeListBuilder.create().texOffs(393,1406).addBox(-55F, -4F, -2.5F, 110F, 8F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -60F, 105.5F));
        g.addOrReplaceChild("left_tailgate_side_post", CubeListBuilder.create().texOffs(2007,1).addBox(-3.5F, -52F, -2.5F, 7F, 104F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-56.5F, -116F, 105.5F));
        g.addOrReplaceChild("right_tailgate_side_post", CubeListBuilder.create().texOffs(659,372).addBox(-3.5F, -52F, -2.5F, 7F, 104F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(56.5F, -116F, 105.5F));
        g.addOrReplaceChild("rear_header", CubeListBuilder.create().texOffs(897,1389).addBox(-53F, -5F, -2.5F, 106F, 10F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -163F, 105.5F));
        g.addOrReplaceChild("rear_bumper", CubeListBuilder.create().texOffs(1587,1289).addBox(-64F, -6.5F, -5.5F, 128F, 13F, 11F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -42.5F, 110.5F));
        g.addOrReplaceChild("rear_step", CubeListBuilder.create().texOffs(401,1422).addBox(-41F, -1F, -4.5F, 82F, 2F, 9F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -50F, 110.5F));
        g.addOrReplaceChild("left_rear_lamp_bezel", CubeListBuilder.create().texOffs(2029,1220).addBox(-3.5F, -10F, -1F, 7F, 20F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-56.5F, -78F, 109F));
        g.addOrReplaceChild("right_rear_lamp_bezel", CubeListBuilder.create().texOffs(2027,1256).addBox(-3.5F, -10F, -1F, 7F, 20F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(56.5F, -78F, 109F));
        g.addOrReplaceChild("left_tailgate_seal", CubeListBuilder.create().texOffs(401,491).addBox(-0.5F, -48F, -1F, 1F, 96F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-51.5F, -113F, 102F));
        g.addOrReplaceChild("right_tailgate_seal", CubeListBuilder.create().texOffs(409,491).addBox(-0.5F, -48F, -1F, 1F, 96F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(51.5F, -113F, 102F));
        g.addOrReplaceChild("hitch_plate", CubeListBuilder.create().texOffs(779,1435).addBox(-7F, -3F, -1.5F, 14F, 6F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -38F, 115.5F));
        g.addOrReplaceChild("hitch_receiver", CubeListBuilder.create().texOffs(51,1406).addBox(-4.5F, -2.5F, -4.5F, 9F, 5F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -38F, 121.5F));
        g.addOrReplaceChild("hitch_pin", CubeListBuilder.create().texOffs(827,1422).addBox(-1.5F, -4F, -1.5F, 3F, 8F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -38F, 126.5F));
    }
    private static void add_front_left_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("front_left_wheel_tire_0", CubeListBuilder.create().texOffs(1971,1345).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 28F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_1", CubeListBuilder.create().texOffs(1515,1256).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 26F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_2", CubeListBuilder.create().texOffs(1173,1179).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_3", CubeListBuilder.create().texOffs(1,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 22F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_4", CubeListBuilder.create().texOffs(1,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 20F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_5", CubeListBuilder.create().texOffs(1651,987).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 18F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_6", CubeListBuilder.create().texOffs(515,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 16F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_7", CubeListBuilder.create().texOffs(1059,931).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_8", CubeListBuilder.create().texOffs(813,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 12F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_9", CubeListBuilder.create().texOffs(1069,811).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 10F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_10", CubeListBuilder.create().texOffs(1121,744).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 7F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_11", CubeListBuilder.create().texOffs(1,674).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_12", CubeListBuilder.create().texOffs(1279,744).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_13", CubeListBuilder.create().texOffs(1223,811).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_14", CubeListBuilder.create().texOffs(963,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -12F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_15", CubeListBuilder.create().texOffs(1205,931).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_16", CubeListBuilder.create().texOffs(657,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -16F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_17", CubeListBuilder.create().texOffs(1789,987).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -18F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_18", CubeListBuilder.create().texOffs(131,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -20F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_19", CubeListBuilder.create().texOffs(123,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -22F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_20", CubeListBuilder.create().texOffs(1283,1179).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_21", CubeListBuilder.create().texOffs(1613,1256).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -26F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_22", CubeListBuilder.create().texOffs(1,1369).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -28F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_0", CubeListBuilder.create().texOffs(153,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 15F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_1", CubeListBuilder.create().texOffs(1427,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 13F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_2", CubeListBuilder.create().texOffs(1047,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 11F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_3", CubeListBuilder.create().texOffs(295,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 9F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_4", CubeListBuilder.create().texOffs(523,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 7F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_5", CubeListBuilder.create().texOffs(1973,1137).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 5F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_6", CubeListBuilder.create().texOffs(1977,1091).addBox(-1F, -4F, -16F, 2F, 8F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 0F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_7", CubeListBuilder.create().texOffs(1079,1220).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -5F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_8", CubeListBuilder.create().texOffs(585,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -7F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_9", CubeListBuilder.create().texOffs(353,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -9F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_10", CubeListBuilder.create().texOffs(1101,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -11F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_11", CubeListBuilder.create().texOffs(1469,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -13F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_12", CubeListBuilder.create().texOffs(183,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -15F, 0F));
        g.addOrReplaceChild("front_left_wheel_hub", CubeListBuilder.create().texOffs(1781,1369).addBox(-1F, -4F, -4F, 2F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-14F, 0F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_low0", CubeListBuilder.create().texOffs(421,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_top0", CubeListBuilder.create().texOffs(443,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, -29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_front0", CubeListBuilder.create().texOffs(2037,811).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, -29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_back0", CubeListBuilder.create().texOffs(2037,987).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, 29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_low1", CubeListBuilder.create().texOffs(465,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_top1", CubeListBuilder.create().texOffs(487,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_front1", CubeListBuilder.create().texOffs(2037,1041).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, -29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_back1", CubeListBuilder.create().texOffs(2037,1319).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_low2", CubeListBuilder.create().texOffs(509,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_top2", CubeListBuilder.create().texOffs(531,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, -29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_front2", CubeListBuilder.create().texOffs(1517,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, -29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_back2", CubeListBuilder.create().texOffs(1529,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, 29.5F));
    }
    private static void add_front_right_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("front_right_wheel_tire_0", CubeListBuilder.create().texOffs(79,1369).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 28F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_1", CubeListBuilder.create().texOffs(1711,1256).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 26F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_2", CubeListBuilder.create().texOffs(1393,1179).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_3", CubeListBuilder.create().texOffs(245,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 22F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_4", CubeListBuilder.create().texOffs(261,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 20F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_5", CubeListBuilder.create().texOffs(1,1041).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 18F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_6", CubeListBuilder.create().texOffs(799,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 16F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_7", CubeListBuilder.create().texOffs(1351,931).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_8", CubeListBuilder.create().texOffs(1113,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 12F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_9", CubeListBuilder.create().texOffs(1377,811).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 10F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_10", CubeListBuilder.create().texOffs(1437,744).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 7F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_11", CubeListBuilder.create().texOffs(163,674).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_12", CubeListBuilder.create().texOffs(1595,744).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_13", CubeListBuilder.create().texOffs(1531,811).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_14", CubeListBuilder.create().texOffs(1263,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -12F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_15", CubeListBuilder.create().texOffs(1497,931).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_16", CubeListBuilder.create().texOffs(941,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -16F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_17", CubeListBuilder.create().texOffs(139,1041).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -18F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_18", CubeListBuilder.create().texOffs(391,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -20F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_19", CubeListBuilder.create().texOffs(367,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -22F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_20", CubeListBuilder.create().texOffs(1503,1179).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_21", CubeListBuilder.create().texOffs(1809,1256).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -26F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_22", CubeListBuilder.create().texOffs(157,1369).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -28F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_0", CubeListBuilder.create().texOffs(213,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 15F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_1", CubeListBuilder.create().texOffs(1511,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 13F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_2", CubeListBuilder.create().texOffs(1155,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 11F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_3", CubeListBuilder.create().texOffs(411,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 9F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_4", CubeListBuilder.create().texOffs(647,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 7F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_5", CubeListBuilder.create().texOffs(1145,1220).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 5F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_6", CubeListBuilder.create().texOffs(1385,1137).addBox(-1F, -4F, -16F, 2F, 8F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 0F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_7", CubeListBuilder.create().texOffs(1211,1220).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -5F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_8", CubeListBuilder.create().texOffs(709,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -7F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_9", CubeListBuilder.create().texOffs(469,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -9F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_10", CubeListBuilder.create().texOffs(1209,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -11F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_11", CubeListBuilder.create().texOffs(1553,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -13F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_12", CubeListBuilder.create().texOffs(243,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -15F, 0F));
        g.addOrReplaceChild("front_right_wheel_hub", CubeListBuilder.create().texOffs(1803,1369).addBox(-1F, -4F, -4F, 2F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(14F, 0F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_low0", CubeListBuilder.create().texOffs(553,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_top0", CubeListBuilder.create().texOffs(575,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, -29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_front0", CubeListBuilder.create().texOffs(1541,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, -29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_back0", CubeListBuilder.create().texOffs(1553,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, 29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_low1", CubeListBuilder.create().texOffs(597,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_top1", CubeListBuilder.create().texOffs(619,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_front1", CubeListBuilder.create().texOffs(1565,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, -29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_back1", CubeListBuilder.create().texOffs(1577,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_low2", CubeListBuilder.create().texOffs(641,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_top2", CubeListBuilder.create().texOffs(663,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, -29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_front2", CubeListBuilder.create().texOffs(1589,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, -29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_back2", CubeListBuilder.create().texOffs(1601,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, 29.5F));
    }
    private static void add_rear_left_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("rear_left_wheel_tire_0", CubeListBuilder.create().texOffs(235,1369).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 28F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_1", CubeListBuilder.create().texOffs(1907,1256).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 26F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_2", CubeListBuilder.create().texOffs(1613,1179).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_3", CubeListBuilder.create().texOffs(489,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 22F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_4", CubeListBuilder.create().texOffs(521,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 20F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_5", CubeListBuilder.create().texOffs(277,1041).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 18F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_6", CubeListBuilder.create().texOffs(1083,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 16F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_7", CubeListBuilder.create().texOffs(1643,931).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_8", CubeListBuilder.create().texOffs(1413,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 12F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_9", CubeListBuilder.create().texOffs(1685,811).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 10F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_10", CubeListBuilder.create().texOffs(1753,744).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 7F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_11", CubeListBuilder.create().texOffs(325,674).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_12", CubeListBuilder.create().texOffs(1,811).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_13", CubeListBuilder.create().texOffs(1839,811).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_14", CubeListBuilder.create().texOffs(1563,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -12F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_15", CubeListBuilder.create().texOffs(1789,931).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_16", CubeListBuilder.create().texOffs(1225,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -16F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_17", CubeListBuilder.create().texOffs(415,1041).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -18F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_18", CubeListBuilder.create().texOffs(651,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -20F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_19", CubeListBuilder.create().texOffs(611,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -22F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_20", CubeListBuilder.create().texOffs(1723,1179).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_21", CubeListBuilder.create().texOffs(1,1289).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -26F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_22", CubeListBuilder.create().texOffs(313,1369).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -28F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_0", CubeListBuilder.create().texOffs(273,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 15F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_1", CubeListBuilder.create().texOffs(1595,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 13F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_2", CubeListBuilder.create().texOffs(1263,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 11F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_3", CubeListBuilder.create().texOffs(527,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 9F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_4", CubeListBuilder.create().texOffs(771,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 7F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_5", CubeListBuilder.create().texOffs(1277,1220).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_6", CubeListBuilder.create().texOffs(1455,1137).addBox(-1F, -4F, -16F, 2F, 8F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 0F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_7", CubeListBuilder.create().texOffs(1343,1220).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_8", CubeListBuilder.create().texOffs(833,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -7F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_9", CubeListBuilder.create().texOffs(585,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -9F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_10", CubeListBuilder.create().texOffs(1317,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -11F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_11", CubeListBuilder.create().texOffs(1637,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -13F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_12", CubeListBuilder.create().texOffs(303,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -15F, 0F));
        g.addOrReplaceChild("rear_left_wheel_hub", CubeListBuilder.create().texOffs(1825,1369).addBox(-1F, -4F, -4F, 2F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-14F, 0F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_low0", CubeListBuilder.create().texOffs(685,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_top0", CubeListBuilder.create().texOffs(707,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, -29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_front0", CubeListBuilder.create().texOffs(1613,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, -29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_back0", CubeListBuilder.create().texOffs(1625,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, 29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_low1", CubeListBuilder.create().texOffs(729,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_top1", CubeListBuilder.create().texOffs(751,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_front1", CubeListBuilder.create().texOffs(1637,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, -29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_back1", CubeListBuilder.create().texOffs(1649,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_low2", CubeListBuilder.create().texOffs(773,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_top2", CubeListBuilder.create().texOffs(795,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, -29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_front2", CubeListBuilder.create().texOffs(1661,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, -29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_back2", CubeListBuilder.create().texOffs(1673,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, 29.5F));
    }
    private static void add_rear_right_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("rear_right_wheel_tire_0", CubeListBuilder.create().texOffs(391,1369).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 28F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_1", CubeListBuilder.create().texOffs(99,1289).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 26F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_2", CubeListBuilder.create().texOffs(1833,1179).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_3", CubeListBuilder.create().texOffs(733,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 22F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_4", CubeListBuilder.create().texOffs(781,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 20F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_5", CubeListBuilder.create().texOffs(553,1041).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 18F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_6", CubeListBuilder.create().texOffs(1367,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 16F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_7", CubeListBuilder.create().texOffs(1,987).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_8", CubeListBuilder.create().texOffs(1713,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 12F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_9", CubeListBuilder.create().texOffs(1,873).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 10F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_10", CubeListBuilder.create().texOffs(159,811).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 7F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_11", CubeListBuilder.create().texOffs(487,674).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_12", CubeListBuilder.create().texOffs(317,811).addBox(-11F, -2F, -28F, 22F, 4F, 56F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_13", CubeListBuilder.create().texOffs(155,873).addBox(-11F, -1F, -27F, 22F, 2F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_14", CubeListBuilder.create().texOffs(1863,873).addBox(-11F, -1F, -26F, 22F, 2F, 52F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -12F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_15", CubeListBuilder.create().texOffs(147,987).addBox(-11F, -1F, -25F, 22F, 2F, 50F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_16", CubeListBuilder.create().texOffs(1509,987).addBox(-11F, -1F, -24F, 22F, 2F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -16F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_17", CubeListBuilder.create().texOffs(691,1041).addBox(-11F, -1F, -23F, 22F, 2F, 46F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -18F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_18", CubeListBuilder.create().texOffs(911,1091).addBox(-11F, -1F, -21F, 22F, 2F, 42F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -20F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_19", CubeListBuilder.create().texOffs(855,1137).addBox(-11F, -1F, -19F, 22F, 2F, 38F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -22F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_20", CubeListBuilder.create().texOffs(1,1220).addBox(-11F, -1F, -16F, 22F, 2F, 32F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_21", CubeListBuilder.create().texOffs(197,1289).addBox(-11F, -1F, -13F, 22F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -26F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_22", CubeListBuilder.create().texOffs(469,1369).addBox(-11F, -1F, -8F, 22F, 2F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -28F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_0", CubeListBuilder.create().texOffs(333,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 15F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_1", CubeListBuilder.create().texOffs(1679,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 13F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_2", CubeListBuilder.create().texOffs(1371,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 11F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_3", CubeListBuilder.create().texOffs(643,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 9F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_4", CubeListBuilder.create().texOffs(895,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 7F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_5", CubeListBuilder.create().texOffs(1409,1220).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_6", CubeListBuilder.create().texOffs(1525,1137).addBox(-1F, -4F, -16F, 2F, 8F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 0F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_7", CubeListBuilder.create().texOffs(1475,1220).addBox(-1F, -1F, -15F, 2F, 2F, 30F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_8", CubeListBuilder.create().texOffs(957,1256).addBox(-1F, -1F, -14F, 2F, 2F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -7F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_9", CubeListBuilder.create().texOffs(701,1289).addBox(-1F, -1F, -13F, 2F, 2F, 26F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -9F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_10", CubeListBuilder.create().texOffs(1425,1289).addBox(-1F, -1F, -12F, 2F, 2F, 24F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -11F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_11", CubeListBuilder.create().texOffs(1721,1345).addBox(-1F, -1F, -9F, 2F, 2F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -13F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_12", CubeListBuilder.create().texOffs(363,1406).addBox(-1F, -1F, -6F, 2F, 2F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -15F, 0F));
        g.addOrReplaceChild("rear_right_wheel_hub", CubeListBuilder.create().texOffs(1847,1369).addBox(-1F, -4F, -4F, 2F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(14F, 0F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_low0", CubeListBuilder.create().texOffs(817,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_top0", CubeListBuilder.create().texOffs(839,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, -29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_front0", CubeListBuilder.create().texOffs(1685,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, -29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_back0", CubeListBuilder.create().texOffs(1697,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9F, 0F, 29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_low1", CubeListBuilder.create().texOffs(861,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_top1", CubeListBuilder.create().texOffs(883,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_front1", CubeListBuilder.create().texOffs(1709,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, -29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_back1", CubeListBuilder.create().texOffs(1721,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_low2", CubeListBuilder.create().texOffs(905,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_top2", CubeListBuilder.create().texOffs(927,1446).addBox(-2F, -0.5F, -3F, 4F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, -29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_front2", CubeListBuilder.create().texOffs(1733,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, -29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_back2", CubeListBuilder.create().texOffs(1745,1446).addBox(-2F, -3F, -0.5F, 4F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9F, 0F, 29.5F));
    }
    private static void add_headlights_0(PartDefinition g) {
        g.addOrReplaceChild("l_round_lamp_0", CubeListBuilder.create().texOffs(2019,1456).addBox(-4F, -1F, -0.5F, 8F, 2F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -59F, -121.5F));
        g.addOrReplaceChild("l_round_lamp_1", CubeListBuilder.create().texOffs(145,1464).addBox(-7F, -1F, -0.5F, 14F, 2F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -61F, -121.5F));
        g.addOrReplaceChild("l_round_lamp_2", CubeListBuilder.create().texOffs(1947,1456).addBox(-8F, -1F, -0.5F, 16F, 2F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -63F, -121.5F));
        g.addOrReplaceChild("l_round_lamp_3", CubeListBuilder.create().texOffs(251,1446).addBox(-9F, -3F, -0.5F, 18F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -67F, -121.5F));
        g.addOrReplaceChild("l_round_lamp_4", CubeListBuilder.create().texOffs(1983,1456).addBox(-8F, -1F, -0.5F, 16F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -71F, -121.5F));
        g.addOrReplaceChild("l_round_lamp_5", CubeListBuilder.create().texOffs(177,1464).addBox(-7F, -1F, -0.5F, 14F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -73F, -121.5F));
        g.addOrReplaceChild("l_round_lamp_6", CubeListBuilder.create().texOffs(273,1464).addBox(-4F, -1F, -0.5F, 8F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-43F, -75F, -121.5F));
        g.addOrReplaceChild("r_round_lamp_0", CubeListBuilder.create().texOffs(293,1464).addBox(-4F, -1F, -0.5F, 8F, 2F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -59F, -121.5F));
        g.addOrReplaceChild("r_round_lamp_1", CubeListBuilder.create().texOffs(209,1464).addBox(-7F, -1F, -0.5F, 14F, 2F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -61F, -121.5F));
        g.addOrReplaceChild("r_round_lamp_2", CubeListBuilder.create().texOffs(1,1464).addBox(-8F, -1F, -0.5F, 16F, 2F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -63F, -121.5F));
        g.addOrReplaceChild("r_round_lamp_3", CubeListBuilder.create().texOffs(291,1446).addBox(-9F, -3F, -0.5F, 18F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -67F, -121.5F));
        g.addOrReplaceChild("r_round_lamp_4", CubeListBuilder.create().texOffs(37,1464).addBox(-8F, -1F, -0.5F, 16F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -71F, -121.5F));
        g.addOrReplaceChild("r_round_lamp_5", CubeListBuilder.create().texOffs(241,1464).addBox(-7F, -1F, -0.5F, 14F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -73F, -121.5F));
        g.addOrReplaceChild("r_round_lamp_6", CubeListBuilder.create().texOffs(313,1464).addBox(-4F, -1F, -0.5F, 8F, 2F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(43F, -75F, -121.5F));
        g.addOrReplaceChild("left_front_turn_signal", CubeListBuilder.create().texOffs(1981,1446).addBox(-3.5F, -2F, -1F, 7F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-52.5F, -52F, -120F));
        g.addOrReplaceChild("right_front_turn_signal", CubeListBuilder.create().texOffs(2001,1446).addBox(-3.5F, -2F, -1F, 7F, 4F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(52.5F, -52F, -120F));
    }
    private static void add_interior_0(PartDefinition g) {
        g.addOrReplaceChild("left_wheel_well_inner_wall", CubeListBuilder.create().texOffs(859,931).addBox(-0.5F, -2.5F, -24F, 1F, 5F, 48F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-46.5F, -58.5F, 74F));
        g.addOrReplaceChild("right_wheel_well_inner_wall", CubeListBuilder.create().texOffs(959,931).addBox(-0.5F, -2.5F, -24F, 1F, 5F, 48F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(46.5F, -58.5F, 74F));
        g.addOrReplaceChild("carpet_front", CubeListBuilder.create().texOffs(1203,491).addBox(-53F, -1F, -43F, 106F, 2F, 86F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -57F, 0F));
        g.addOrReplaceChild("carpet_rear", CubeListBuilder.create().texOffs(771,811).addBox(-46F, -1F, -28F, 92F, 2F, 56F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -57F, 71F));
        g.addOrReplaceChild("left_wheel_well", CubeListBuilder.create().texOffs(631,931).addBox(-4F, -2.5F, -24F, 8F, 5F, 48F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-51F, -63.5F, 74F));
        g.addOrReplaceChild("right_wheel_well", CubeListBuilder.create().texOffs(745,931).addBox(-4F, -2.5F, -24F, 8F, 5F, 48F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(51F, -63.5F, 74F));
        g.addOrReplaceChild("dashboard", CubeListBuilder.create().texOffs(1,1319).addBox(-51F, -5.5F, -6.5F, 102F, 11F, 13F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -79.5F, -35.5F));
        g.addOrReplaceChild("dashboard_top", CubeListBuilder.create().texOffs(445,1389).addBox(-50F, -1F, -6.5F, 100F, 2F, 13F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -86F, -35.5F));
        g.addOrReplaceChild("driver_cluster", CubeListBuilder.create().texOffs(713,1435).addBox(-15F, -3.5F, -1F, 30F, 7F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-26F, -85.5F, -28F));
        g.addOrReplaceChild("radio", CubeListBuilder.create().texOffs(391,1446).addBox(-6F, -2.5F, -1F, 12F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(1F, -78.5F, -28F));
        g.addOrReplaceChild("glovebox", CubeListBuilder.create().texOffs(1839,1435).addBox(-14F, -3.5F, -0.5F, 28F, 7F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(28F, -78.5F, -28.5F));
        g.addOrReplaceChild("center_console", CubeListBuilder.create().texOffs(1357,1041).addBox(-5F, -5.5F, -17.5F, 10F, 11F, 35F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -63.5F, -9.5F));
        g.addOrReplaceChild("gear_lever", CubeListBuilder.create().texOffs(2039,1137).addBox(-1F, -3.5F, -1F, 2F, 7F, 2F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -72.5F, -18F));
        g.addOrReplaceChild("gear_knob", CubeListBuilder.create().texOffs(2003,1435).addBox(-2.5F, -1.5F, -2.5F, 5F, 3F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -77.5F, -18F));
        g.addOrReplaceChild("handbrake", CubeListBuilder.create().texOffs(715,1422).addBox(-1.5F, -1.5F, -4F, 3F, 3F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -70.5F, 2F));
        g.addOrReplaceChild("steering_column", CubeListBuilder.create().texOffs(255,1456).addBox(-2F, -2F, -0.5F, 4F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-26F, -82F, -26.5F));
        g.addOrReplaceChild("pedal_0", CubeListBuilder.create().texOffs(1891,1456).addBox(-2.5F, -1F, -1F, 5F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-33.5F, -62F, -40F));
        g.addOrReplaceChild("pedal_1", CubeListBuilder.create().texOffs(1907,1456).addBox(-2.5F, -1F, -1F, 5F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23.5F, -62F, -40F));
        g.addOrReplaceChild("ignition_socket", CubeListBuilder.create().texOffs(1341,1446).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-8.5F, -79.5F, -28F));
        g.addOrReplaceChild("overhead_console", CubeListBuilder.create().texOffs(1913,1369).addBox(-24F, -1.5F, -6F, 48F, 3F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -166.5F, -32F));
        g.addOrReplaceChild("switch_1_socket", CubeListBuilder.create().texOffs(949,1446).addBox(-2.5F, -1F, -2.5F, 5F, 2F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-18F, -164F, -33F));
        g.addOrReplaceChild("switch_2_socket", CubeListBuilder.create().texOffs(971,1446).addBox(-2.5F, -1F, -2.5F, 5F, 2F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-6F, -164F, -33F));
        g.addOrReplaceChild("switch_3_socket", CubeListBuilder.create().texOffs(993,1446).addBox(-2.5F, -1F, -2.5F, 5F, 2F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6F, -164F, -33F));
        g.addOrReplaceChild("switch_4_socket", CubeListBuilder.create().texOffs(1015,1446).addBox(-2.5F, -1F, -2.5F, 5F, 2F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(18F, -164F, -33F));
    }
    private static void add_windshield_glass_0(PartDefinition g) {
        g.addOrReplaceChild("windscreen", CubeListBuilder.create().texOffs(133,744).addBox(-53F, -31.5F, -0.5F, 106F, 63F, 1F, Set.of(Direction.NORTH)), PartPose.offset(0F, -126.5F, -44.5F));
    }
    private static void add_fixed_glass_0(PartDefinition g) {
        g.addOrReplaceChild("left_rear_quarter_window", CubeListBuilder.create().texOffs(155,372).addBox(-0.5F, -25F, -30.5F, 1F, 50F, 61F, Set.of(Direction.WEST)), PartPose.offset(-56.5F, -133F, 67.5F));
        g.addOrReplaceChild("right_rear_quarter_window", CubeListBuilder.create().texOffs(281,372).addBox(-0.5F, -25F, -30.5F, 1F, 50F, 61F, Set.of(Direction.EAST)), PartPose.offset(56.5F, -133F, 67.5F));
    }
    private static void add_left_door_0(PartDefinition g) {
        g.addOrReplaceChild("left_door_skin", CubeListBuilder.create().texOffs(1821,223).addBox(-2.5F, -23F, -35.5F, 5F, 46F, 71F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(3.5F, -23F, 35.5F));
        g.addOrReplaceChild("left_door_front_frame", CubeListBuilder.create().texOffs(2011,491).addBox(-2.5F, -25F, -2.5F, 5F, 50F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(3.5F, -71F, 2.5F));
        g.addOrReplaceChild("left_door_back_frame", CubeListBuilder.create().texOffs(1997,674).addBox(-2.5F, -25F, -2.5F, 5F, 50F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(3.5F, -71F, 68.5F));
        g.addOrReplaceChild("left_door_top_frame", CubeListBuilder.create().texOffs(1857,491).addBox(-2.5F, -4.5F, -35.5F, 5F, 9F, 71F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(3.5F, -100.5F, 35.5F));
        g.addOrReplaceChild("left_hinge_0", CubeListBuilder.create().texOffs(1581,1422).addBox(-1F, -2.5F, -2.5F, 2F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -21.5F, 3.5F));
        g.addOrReplaceChild("left_hinge_1", CubeListBuilder.create().texOffs(1597,1422).addBox(-1F, -2.5F, -2.5F, 2F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -68.5F, 3.5F));
        g.addOrReplaceChild("left_door_trim", CubeListBuilder.create().texOffs(1079,592).addBox(-1F, -2.5F, -33.5F, 2F, 5F, 67F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -4.5F, 35.5F));
        g.addOrReplaceChild("left_outside_handle", CubeListBuilder.create().texOffs(739,1422).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -28.5F, 64F));
        g.addOrReplaceChild("left_door_card", CubeListBuilder.create().texOffs(983,372).addBox(-1F, -19.5F, -32.5F, 2F, 39F, 65F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(7F, -22.5F, 35.5F));
        g.addOrReplaceChild("left_inner_armrest", CubeListBuilder.create().texOffs(1895,1137).addBox(-1F, -1.5F, -18F, 2F, 3F, 36F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(9F, -18.5F, 33F));
        g.addOrReplaceChild("left_inner_handle", CubeListBuilder.create().texOffs(761,1422).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(9F, -25.5F, 62F));
        g.addOrReplaceChild("left_mirror_stalk", CubeListBuilder.create().texOffs(331,1446).addBox(-5F, -1.5F, -2F, 10F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(-4F, -49.5F, 3F));
        g.addOrReplaceChild("left_mirror_shell", CubeListBuilder.create().texOffs(699,1369).addBox(-4F, -4.5F, -4.5F, 8F, 9F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-13F, -49.5F, 3.5F));
        g.addOrReplaceChild("left_mirror_glass", CubeListBuilder.create().texOffs(2025,1435).addBox(-3F, -3.5F, -0.5F, 6F, 7F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-13F, -49.5F, 8.5F));
    }
    private static void add_left_door_glass_0(PartDefinition g) {
        g.addOrReplaceChild("left_window", CubeListBuilder.create().texOffs(407,372).addBox(-0.5F, -25F, -30.5F, 1F, 50F, 61F, Set.of(Direction.WEST)), PartPose.offset(4.5F, -71F, 35.5F));
    }
    private static void add_right_door_0(PartDefinition g) {
        g.addOrReplaceChild("right_door_skin", CubeListBuilder.create().texOffs(1,372).addBox(-2.5F, -23F, -35.5F, 5F, 46F, 71F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-3.5F, -23F, 35.5F));
        g.addOrReplaceChild("right_door_front_frame", CubeListBuilder.create().texOffs(2019,674).addBox(-2.5F, -25F, -2.5F, 5F, 50F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-3.5F, -71F, 2.5F));
        g.addOrReplaceChild("right_door_back_frame", CubeListBuilder.create().texOffs(1993,811).addBox(-2.5F, -25F, -2.5F, 5F, 50F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-3.5F, -71F, 68.5F));
        g.addOrReplaceChild("right_door_top_frame", CubeListBuilder.create().texOffs(1,592).addBox(-2.5F, -4.5F, -35.5F, 5F, 9F, 71F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-3.5F, -100.5F, 35.5F));
        g.addOrReplaceChild("right_hinge_0", CubeListBuilder.create().texOffs(1613,1422).addBox(-1F, -2.5F, -2.5F, 2F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -21.5F, 3.5F));
        g.addOrReplaceChild("right_hinge_1", CubeListBuilder.create().texOffs(1629,1422).addBox(-1F, -2.5F, -2.5F, 2F, 5F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -68.5F, 3.5F));
        g.addOrReplaceChild("right_door_trim", CubeListBuilder.create().texOffs(1219,592).addBox(-1F, -2.5F, -33.5F, 2F, 5F, 67F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -4.5F, 35.5F));
        g.addOrReplaceChild("right_outside_handle", CubeListBuilder.create().texOffs(783,1422).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -28.5F, 64F));
        g.addOrReplaceChild("right_door_card", CubeListBuilder.create().texOffs(1119,372).addBox(-1F, -19.5F, -32.5F, 2F, 39F, 65F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-7F, -22.5F, 35.5F));
        g.addOrReplaceChild("right_inner_armrest", CubeListBuilder.create().texOffs(1,1179).addBox(-1F, -1.5F, -18F, 2F, 3F, 36F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-9F, -18.5F, 33F));
        g.addOrReplaceChild("right_inner_handle", CubeListBuilder.create().texOffs(805,1422).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-9F, -25.5F, 62F));
        g.addOrReplaceChild("right_mirror_stalk", CubeListBuilder.create().texOffs(361,1446).addBox(-5F, -1.5F, -2F, 10F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(4F, -49.5F, 3F));
        g.addOrReplaceChild("right_mirror_shell", CubeListBuilder.create().texOffs(735,1369).addBox(-4F, -4.5F, -4.5F, 8F, 9F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(13F, -49.5F, 3.5F));
        g.addOrReplaceChild("right_mirror_glass", CubeListBuilder.create().texOffs(51,1446).addBox(-3F, -3.5F, -0.5F, 6F, 7F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(13F, -49.5F, 8.5F));
    }
    private static void add_right_door_glass_0(PartDefinition g) {
        g.addOrReplaceChild("right_window", CubeListBuilder.create().texOffs(533,372).addBox(-0.5F, -25F, -30.5F, 1F, 50F, 61F, Set.of(Direction.EAST)), PartPose.offset(-4.5F, -71F, 35.5F));
    }
    private static void add_driver_seat_0(PartDefinition g) {
        g.addOrReplaceChild("driver_seat_rail_0", CubeListBuilder.create().texOffs(1019,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-11F, 10.5F, 0F));
        g.addOrReplaceChild("driver_seat_rail_1", CubeListBuilder.create().texOffs(1081,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(11F, 10.5F, 0F));
        g.addOrReplaceChild("driver_seat_base", CubeListBuilder.create().texOffs(1649,1220).addBox(-20F, -1.5F, -14F, 40F, 3F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 6.5F, 0F));
        g.addOrReplaceChild("driver_seat_cushion", CubeListBuilder.create().texOffs(381,1220).addBox(-20F, -2.5F, -14F, 40F, 5F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("driver_seat_backrest", CubeListBuilder.create().texOffs(587,1179).addBox(-20F, -14F, -3.5F, 40F, 28F, 7F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 10.5F));
        g.addOrReplaceChild("driver_seat_headrest_post_0", CubeListBuilder.create().texOffs(1405,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-6.5F, -30F, 10.5F));
        g.addOrReplaceChild("driver_seat_headrest_post_1", CubeListBuilder.create().texOffs(1419,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6.5F, -30F, 10.5F));
        g.addOrReplaceChild("driver_seat_headrest", CubeListBuilder.create().texOffs(1121,1389).addBox(-13F, -4F, -3.5F, 26F, 8F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -36F, 10.5F));
        g.addOrReplaceChild("driver_seat_buckle", CubeListBuilder.create().texOffs(67,1446).addBox(-1F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -2F, 5F));
    }
    private static void add_front_passenger_seat_0(PartDefinition g) {
        g.addOrReplaceChild("front_passenger_seat_rail_0", CubeListBuilder.create().texOffs(1143,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-11F, 10.5F, 0F));
        g.addOrReplaceChild("front_passenger_seat_rail_1", CubeListBuilder.create().texOffs(1205,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(11F, 10.5F, 0F));
        g.addOrReplaceChild("front_passenger_seat_base", CubeListBuilder.create().texOffs(1787,1220).addBox(-20F, -1.5F, -14F, 40F, 3F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 6.5F, 0F));
        g.addOrReplaceChild("front_passenger_seat_cushion", CubeListBuilder.create().texOffs(519,1220).addBox(-20F, -2.5F, -14F, 40F, 5F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("front_passenger_seat_backrest", CubeListBuilder.create().texOffs(683,1179).addBox(-20F, -14F, -3.5F, 40F, 28F, 7F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 10.5F));
        g.addOrReplaceChild("front_passenger_seat_headrest_post_0", CubeListBuilder.create().texOffs(1433,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-6.5F, -30F, 10.5F));
        g.addOrReplaceChild("front_passenger_seat_headrest_post_1", CubeListBuilder.create().texOffs(1447,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6.5F, -30F, 10.5F));
        g.addOrReplaceChild("front_passenger_seat_headrest", CubeListBuilder.create().texOffs(1189,1389).addBox(-13F, -4F, -3.5F, 26F, 8F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -36F, 10.5F));
        g.addOrReplaceChild("front_passenger_seat_buckle", CubeListBuilder.create().texOffs(81,1446).addBox(-1F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-20F, -2F, 5F));
    }
    private static void add_rear_left_seat_0(PartDefinition g) {
        g.addOrReplaceChild("rear_left_seat_rail_0", CubeListBuilder.create().texOffs(1267,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-11F, 10.5F, 0F));
        g.addOrReplaceChild("rear_left_seat_rail_1", CubeListBuilder.create().texOffs(1329,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(11F, 10.5F, 0F));
        g.addOrReplaceChild("rear_left_seat_base", CubeListBuilder.create().texOffs(1,1256).addBox(-20F, -1.5F, -14F, 40F, 3F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 6.5F, 0F));
        g.addOrReplaceChild("rear_left_seat_cushion", CubeListBuilder.create().texOffs(657,1220).addBox(-20F, -2.5F, -14F, 40F, 5F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("rear_left_seat_backrest", CubeListBuilder.create().texOffs(779,1179).addBox(-20F, -14F, -3.5F, 40F, 28F, 7F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 10.5F));
        g.addOrReplaceChild("rear_left_seat_headrest_post_0", CubeListBuilder.create().texOffs(1461,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-6.5F, -30F, 10.5F));
        g.addOrReplaceChild("rear_left_seat_headrest_post_1", CubeListBuilder.create().texOffs(1475,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6.5F, -30F, 10.5F));
        g.addOrReplaceChild("rear_left_seat_headrest", CubeListBuilder.create().texOffs(1257,1389).addBox(-13F, -4F, -3.5F, 26F, 8F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -36F, 10.5F));
        g.addOrReplaceChild("rear_left_seat_buckle", CubeListBuilder.create().texOffs(95,1446).addBox(-1F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -2F, 5F));
    }
    private static void add_rear_right_seat_0(PartDefinition g) {
        g.addOrReplaceChild("rear_right_seat_rail_0", CubeListBuilder.create().texOffs(1391,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-11F, 10.5F, 0F));
        g.addOrReplaceChild("rear_right_seat_rail_1", CubeListBuilder.create().texOffs(1453,1256).addBox(-3F, -2.5F, -12F, 6F, 5F, 24F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(11F, 10.5F, 0F));
        g.addOrReplaceChild("rear_right_seat_base", CubeListBuilder.create().texOffs(139,1256).addBox(-20F, -1.5F, -14F, 40F, 3F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 6.5F, 0F));
        g.addOrReplaceChild("rear_right_seat_cushion", CubeListBuilder.create().texOffs(795,1220).addBox(-20F, -2.5F, -14F, 40F, 5F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("rear_right_seat_backrest", CubeListBuilder.create().texOffs(875,1179).addBox(-20F, -14F, -3.5F, 40F, 28F, 7F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 10.5F));
        g.addOrReplaceChild("rear_right_seat_headrest_post_0", CubeListBuilder.create().texOffs(1489,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-6.5F, -30F, 10.5F));
        g.addOrReplaceChild("rear_right_seat_headrest_post_1", CubeListBuilder.create().texOffs(1503,1446).addBox(-1.5F, -2F, -1.5F, 3F, 4F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6.5F, -30F, 10.5F));
        g.addOrReplaceChild("rear_right_seat_headrest", CubeListBuilder.create().texOffs(1325,1389).addBox(-13F, -4F, -3.5F, 26F, 8F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -36F, 10.5F));
        g.addOrReplaceChild("rear_right_seat_buckle", CubeListBuilder.create().texOffs(109,1446).addBox(-1F, -2F, -2F, 2F, 4F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-20F, -2F, 5F));
    }
    private static void add_steering_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("steering_hub", CubeListBuilder.create().texOffs(1029,1435).addBox(-4F, -3F, -1.5F, 8F, 6F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 1.5F));
        g.addOrReplaceChild("steer_top", CubeListBuilder.create().texOffs(1901,1446).addBox(-8F, -1.5F, -1.5F, 16F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -9.5F, 1.5F));
        g.addOrReplaceChild("steer_bottom", CubeListBuilder.create().texOffs(1941,1446).addBox(-8F, -1.5F, -1.5F, 16F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 9.5F, 1.5F));
        g.addOrReplaceChild("steer_left", CubeListBuilder.create().texOffs(2035,873).addBox(-1.5F, -8F, -1.5F, 3F, 16F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9.5F, 0F, 1.5F));
        g.addOrReplaceChild("steer_right", CubeListBuilder.create().texOffs(2033,491).addBox(-1.5F, -8F, -1.5F, 3F, 16F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9.5F, 0F, 1.5F));
        g.addOrReplaceChild("steer_spoke_0", CubeListBuilder.create().texOffs(223,1456).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(-6F, 0F, 1.5F));
        g.addOrReplaceChild("steer_spoke_1", CubeListBuilder.create().texOffs(239,1456).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(6F, 0F, 1.5F));
    }
    private static void add_ignition_key_0(PartDefinition g) {
        g.addOrReplaceChild("ignition_shaft", CubeListBuilder.create().texOffs(267,1456).addBox(-1F, -1F, -1.5F, 2F, 2F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 1.5F));
        g.addOrReplaceChild("ignition_key_bow", CubeListBuilder.create().texOffs(1357,1446).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 4F));
    }
    private static void add_roof_switch_1_0(PartDefinition g) {
        g.addOrReplaceChild("switch_1_lever", CubeListBuilder.create().texOffs(153,1456).addBox(-1F, -2F, -1F, 2F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("switch_1_tip", CubeListBuilder.create().texOffs(21,1456).addBox(-2F, -1F, -2F, 4F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_roof_switch_2_0(PartDefinition g) {
        g.addOrReplaceChild("switch_2_lever", CubeListBuilder.create().texOffs(163,1456).addBox(-1F, -2F, -1F, 2F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("switch_2_tip", CubeListBuilder.create().texOffs(39,1456).addBox(-2F, -1F, -2F, 4F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_roof_switch_3_0(PartDefinition g) {
        g.addOrReplaceChild("switch_3_lever", CubeListBuilder.create().texOffs(173,1456).addBox(-1F, -2F, -1F, 2F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("switch_3_tip", CubeListBuilder.create().texOffs(57,1456).addBox(-2F, -1F, -2F, 4F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_roof_switch_4_0(PartDefinition g) {
        g.addOrReplaceChild("switch_4_lever", CubeListBuilder.create().texOffs(183,1456).addBox(-1F, -2F, -1F, 2F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("switch_4_tip", CubeListBuilder.create().texOffs(75,1456).addBox(-2F, -1F, -2F, 4F, 2F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_taillights_0(PartDefinition g) {
        g.addOrReplaceChild("left_rear_red_lamp", CubeListBuilder.create().texOffs(2035,1369).addBox(-2.5F, -5F, -0.5F, 5F, 10F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-56.5F, -81F, 110.5F));
        g.addOrReplaceChild("right_rear_red_lamp", CubeListBuilder.create().texOffs(2033,1179).addBox(-2.5F, -5F, -0.5F, 5F, 10F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(56.5F, -81F, 110.5F));
    }
    private static void add_reverse_lights_0(PartDefinition g) {
        g.addOrReplaceChild("left_rear_reverse_lamp", CubeListBuilder.create().texOffs(125,1456).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-56.5F, -72.5F, 110.5F));
        g.addOrReplaceChild("right_rear_reverse_lamp", CubeListBuilder.create().texOffs(139,1456).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(56.5F, -72.5F, 110.5F));
    }
    private static void add_tailgate_0(PartDefinition g) {
        g.addOrReplaceChild("tailgate_skin", CubeListBuilder.create().texOffs(593,873).addBox(-52F, -24.5F, -2.5F, 104F, 49F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -25.5F, -3.5F));
        g.addOrReplaceChild("tailgate_left_frame", CubeListBuilder.create().texOffs(2015,811).addBox(-2.5F, -21.5F, -2.5F, 5F, 43F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-102.5F, -71.5F, -3.5F));
        g.addOrReplaceChild("tailgate_right_frame", CubeListBuilder.create().texOffs(2013,873).addBox(-2.5F, -21.5F, -2.5F, 5F, 43F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-3.5F, -71.5F, -3.5F));
        g.addOrReplaceChild("tailgate_top_frame", CubeListBuilder.create().texOffs(1645,1422).addBox(-47F, -2F, -2.5F, 94F, 4F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(-53F, -91F, -3.5F));
        g.addOrReplaceChild("tailgate_hinge_0", CubeListBuilder.create().texOffs(1373,1446).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-3.5F, -31.5F, 0F));
        g.addOrReplaceChild("tailgate_hinge_1", CubeListBuilder.create().texOffs(1389,1446).addBox(-2.5F, -2.5F, -1F, 5F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-3.5F, -72.5F, 0F));
        g.addOrReplaceChild("tailgate_pull", CubeListBuilder.create().texOffs(193,1456).addBox(-6F, -1.5F, -1F, 12F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-92F, -29.5F, 0F));
        g.addOrReplaceChild("rear_plate", CubeListBuilder.create().texOffs(123,1446).addBox(-10F, -3F, -0.5F, 20F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-89F, -9F, -0.5F));
        g.addOrReplaceChild("tailgate_inner_card", CubeListBuilder.create().texOffs(971,1179).addBox(-49F, -16F, -1F, 98F, 32F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -20F, -7F));
        g.addOrReplaceChild("spare_mount_plate", CubeListBuilder.create().texOffs(1167,1319).addBox(-10F, -10F, -1.5F, 20F, 20F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -32F, 0.5F));
        g.addOrReplaceChild("spare_mount_standoff", CubeListBuilder.create().texOffs(1747,1369).addBox(-6F, -6F, -2F, 12F, 12F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -32F, 4F));
    }
    private static void add_tailgate_glass_0(PartDefinition g) {
        g.addOrReplaceChild("tailgate_window", CubeListBuilder.create().texOffs(1785,1091).addBox(-47F, -19.5F, -0.5F, 94F, 39F, 1F, Set.of(Direction.SOUTH)), PartPose.offset(-53F, -69.5F, -3.5F));
    }
    private static void add_spare_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("spare_wheel_tire_0", CubeListBuilder.create().texOffs(857,1345).addBox(-7F, -1F, -10F, 14F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -7F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_1", CubeListBuilder.create().texOffs(677,1345).addBox(-12F, -1F, -10F, 24F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -9F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_2", CubeListBuilder.create().texOffs(473,1345).addBox(-15F, -1F, -10F, 30F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -11F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_3", CubeListBuilder.create().texOffs(245,1345).addBox(-18F, -1F, -10F, 36F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -13F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_4", CubeListBuilder.create().texOffs(1,1345).addBox(-20F, -1F, -10F, 40F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -15F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_5", CubeListBuilder.create().texOffs(1767,1319).addBox(-21F, -1F, -10F, 42F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -17F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_6", CubeListBuilder.create().texOffs(1499,1319).addBox(-23F, -1F, -10F, 46F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -19F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_7", CubeListBuilder.create().texOffs(411,1319).addBox(-24F, -2F, -10F, 48F, 4F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -22F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_8", CubeListBuilder.create().texOffs(1215,1319).addBox(-25F, -1F, -10F, 50F, 2F, 20F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -25F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_9", CubeListBuilder.create().texOffs(933,1220).addBox(-26F, -6F, -10F, 52F, 12F, 20F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -32F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_10", CubeListBuilder.create().texOffs(1357,1319).addBox(-25F, -1F, -10F, 50F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -39F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_11", CubeListBuilder.create().texOffs(549,1319).addBox(-24F, -2F, -10F, 48F, 4F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -42F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_12", CubeListBuilder.create().texOffs(1633,1319).addBox(-23F, -1F, -10F, 46F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -45F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_13", CubeListBuilder.create().texOffs(1893,1319).addBox(-21F, -1F, -10F, 42F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -47F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_14", CubeListBuilder.create().texOffs(123,1345).addBox(-20F, -1F, -10F, 40F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -49F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_15", CubeListBuilder.create().texOffs(359,1345).addBox(-18F, -1F, -10F, 36F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -51F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_16", CubeListBuilder.create().texOffs(575,1345).addBox(-15F, -1F, -10F, 30F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -53F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_17", CubeListBuilder.create().texOffs(767,1345).addBox(-12F, -1F, -10F, 24F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -55F, 16F));
        g.addOrReplaceChild("spare_wheel_tire_18", CubeListBuilder.create().texOffs(927,1345).addBox(-7F, -1F, -10F, 14F, 2F, 20F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -57F, 16F));
        g.addOrReplaceChild("spare_wheel_rim_0", CubeListBuilder.create().texOffs(1671,1456).addBox(-5F, -1F, -1F, 10F, 2F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -19F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_1", CubeListBuilder.create().texOffs(1331,1456).addBox(-9F, -1F, -1F, 18F, 2F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -21F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_2", CubeListBuilder.create().texOffs(879,1456).addBox(-11F, -1F, -1F, 22F, 2F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -23F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_3", CubeListBuilder.create().texOffs(771,1456).addBox(-12F, -1F, -1F, 24F, 2F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -25F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_4", CubeListBuilder.create().texOffs(655,1456).addBox(-13F, -1F, -1F, 26F, 2F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -27F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_5", CubeListBuilder.create().texOffs(1453,1422).addBox(-14F, -4F, -1F, 28F, 8F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -32F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_6", CubeListBuilder.create().texOffs(713,1456).addBox(-13F, -1F, -1F, 26F, 2F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -37F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_7", CubeListBuilder.create().texOffs(825,1456).addBox(-12F, -1F, -1F, 24F, 2F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -39F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_8", CubeListBuilder.create().texOffs(929,1456).addBox(-11F, -1F, -1F, 22F, 2F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -41F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_9", CubeListBuilder.create().texOffs(1373,1456).addBox(-9F, -1F, -1F, 18F, 2F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -43F, 27F));
        g.addOrReplaceChild("spare_wheel_rim_10", CubeListBuilder.create().texOffs(1697,1456).addBox(-5F, -1F, -1F, 10F, 2F, 2F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -45F, 27F));
        g.addOrReplaceChild("spare_wheel_hub", CubeListBuilder.create().texOffs(1559,1422).addBox(-4F, -4F, -1F, 8F, 8F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -32F, 29F));
    }
    private static void add_roof_rack_0(PartDefinition g) {
        g.addOrReplaceChild("left_rack_foot_0", CubeListBuilder.create().texOffs(773,1406).addBox(-4F, -1.5F, -5F, 8F, 3F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-44F, -1.5F, -28F));
        g.addOrReplaceChild("left_rack_foot_1", CubeListBuilder.create().texOffs(811,1406).addBox(-4F, -1.5F, -5F, 8F, 3F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-44F, -1.5F, 24F));
        g.addOrReplaceChild("left_rack_foot_2", CubeListBuilder.create().texOffs(849,1406).addBox(-4F, -1.5F, -5F, 8F, 3F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-44F, -1.5F, 80F));
        g.addOrReplaceChild("left_rack_rail", CubeListBuilder.create().texOffs(885,223).addBox(-3F, -1.5F, -62F, 6F, 3F, 124F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-44F, -4.5F, 28F));
        g.addOrReplaceChild("right_rack_foot_0", CubeListBuilder.create().texOffs(887,1406).addBox(-4F, -1.5F, -5F, 8F, 3F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(44F, -1.5F, -28F));
        g.addOrReplaceChild("right_rack_foot_1", CubeListBuilder.create().texOffs(925,1406).addBox(-4F, -1.5F, -5F, 8F, 3F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(44F, -1.5F, 24F));
        g.addOrReplaceChild("right_rack_foot_2", CubeListBuilder.create().texOffs(963,1406).addBox(-4F, -1.5F, -5F, 8F, 3F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(44F, -1.5F, 80F));
        g.addOrReplaceChild("right_rack_rail", CubeListBuilder.create().texOffs(1147,223).addBox(-3F, -1.5F, -62F, 6F, 3F, 124F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(44F, -4.5F, 28F));
        g.addOrReplaceChild("rack_crossbar_0", CubeListBuilder.create().texOffs(1845,1422).addBox(-41F, -1.5F, -3F, 82F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -4.5F, -21F));
        g.addOrReplaceChild("rack_crossbar_1", CubeListBuilder.create().texOffs(1,1435).addBox(-41F, -1.5F, -3F, 82F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -4.5F, 3F));
        g.addOrReplaceChild("rack_crossbar_2", CubeListBuilder.create().texOffs(179,1435).addBox(-41F, -1.5F, -3F, 82F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -4.5F, 27F));
        g.addOrReplaceChild("rack_crossbar_3", CubeListBuilder.create().texOffs(357,1435).addBox(-41F, -1.5F, -3F, 82F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -4.5F, 51F));
        g.addOrReplaceChild("rack_crossbar_4", CubeListBuilder.create().texOffs(535,1435).addBox(-41F, -1.5F, -3F, 82F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -4.5F, 75F));
    }
    private static void add_roof_cargo_1_0(PartDefinition g) {
        g.addOrReplaceChild("roof_olive_case_body", CubeListBuilder.create().texOffs(309,873).addBox(-18F, -8F, -20F, 36F, 16F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-21F, -189F, 2F));
        g.addOrReplaceChild("roof_olive_case_lid", CubeListBuilder.create().texOffs(1449,1041).addBox(-19F, -1.5F, -21F, 38F, 3F, 42F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-21F, -198.5F, 2F));
        g.addOrReplaceChild("roof_olive_case_latch_0", CubeListBuilder.create().texOffs(279,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-33.5F, -195F, -18.5F));
        g.addOrReplaceChild("roof_olive_case_latch_1", CubeListBuilder.create().texOffs(289,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-8.5F, -195F, -18.5F));
        g.addOrReplaceChild("roof_olive_case_handle", CubeListBuilder.create().texOffs(1723,1456).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-21F, -190.5F, 22.5F));
    }
    private static void add_roof_cargo_2_0(PartDefinition g) {
        g.addOrReplaceChild("roof_charcoal_case_body", CubeListBuilder.create().texOffs(617,811).addBox(-18F, -9.5F, -20F, 36F, 19F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -190.5F, 2F));
        g.addOrReplaceChild("roof_charcoal_case_lid", CubeListBuilder.create().texOffs(1611,1041).addBox(-19F, -1.5F, -21F, 38F, 3F, 42F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -201.5F, 2F));
        g.addOrReplaceChild("roof_charcoal_case_latch_0", CubeListBuilder.create().texOffs(299,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, -198F, -18.5F));
        g.addOrReplaceChild("roof_charcoal_case_latch_1", CubeListBuilder.create().texOffs(309,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(32.5F, -198F, -18.5F));
        g.addOrReplaceChild("roof_charcoal_case_handle", CubeListBuilder.create().texOffs(1747,1456).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -193.5F, 22.5F));
    }
    private static void add_roof_cargo_3_0(PartDefinition g) {
        g.addOrReplaceChild("roof_wide_case_body", CubeListBuilder.create().texOffs(1433,674).addBox(-36F, -8.5F, -24F, 72F, 17F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -189.5F, 52F));
        g.addOrReplaceChild("roof_wide_case_lid", CubeListBuilder.create().texOffs(143,931).addBox(-37F, -1.5F, -25F, 74F, 3F, 50F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -199.5F, 52F));
        g.addOrReplaceChild("roof_wide_case_latch_0", CubeListBuilder.create().texOffs(319,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-30.5F, -196F, 27.5F));
        g.addOrReplaceChild("roof_wide_case_latch_1", CubeListBuilder.create().texOffs(329,1456).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(30.5F, -196F, 27.5F));
        g.addOrReplaceChild("roof_wide_case_handle", CubeListBuilder.create().texOffs(1771,1456).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -191.5F, 76.5F));
    }
    private static void add_roof_lamp_mount_0(PartDefinition g) {
        g.addOrReplaceChild("roof_lamp_foot_-1", CubeListBuilder.create().texOffs(2023,1422).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-36F, -1.5F, 0F));
        g.addOrReplaceChild("roof_lamp_foot_1", CubeListBuilder.create().texOffs(1003,1435).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(36F, -1.5F, 0F));
        g.addOrReplaceChild("roof_lamp_crossbar", CubeListBuilder.create().texOffs(1299,1435).addBox(-44F, -1.5F, -2.5F, 88F, 3F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -4.5F, -1.5F));
        g.addOrReplaceChild("roof_spot_0_housing", CubeListBuilder.create().texOffs(1763,1345).addBox(-8F, -5F, -4.5F, 16F, 10F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-31F, -11F, -2.5F));
        g.addOrReplaceChild("roof_spot_1_housing", CubeListBuilder.create().texOffs(1815,1345).addBox(-8F, -5F, -4.5F, 16F, 10F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-10F, -11F, -2.5F));
        g.addOrReplaceChild("roof_spot_2_housing", CubeListBuilder.create().texOffs(1867,1345).addBox(-8F, -5F, -4.5F, 16F, 10F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(10F, -11F, -2.5F));
        g.addOrReplaceChild("roof_spot_3_housing", CubeListBuilder.create().texOffs(1919,1345).addBox(-8F, -5F, -4.5F, 16F, 10F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(31F, -11F, -2.5F));
    }
    private static void add_roof_lamps_0(PartDefinition g) {
        g.addOrReplaceChild("roof_spot_0_lens", CubeListBuilder.create().texOffs(815,1435).addBox(-7F, -4F, -0.5F, 14F, 8F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-31F, -186F, -47.5F));
        g.addOrReplaceChild("roof_spot_1_lens", CubeListBuilder.create().texOffs(847,1435).addBox(-7F, -4F, -0.5F, 14F, 8F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-10F, -186F, -47.5F));
        g.addOrReplaceChild("roof_spot_2_lens", CubeListBuilder.create().texOffs(879,1435).addBox(-7F, -4F, -0.5F, 14F, 8F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(10F, -186F, -47.5F));
        g.addOrReplaceChild("roof_spot_3_lens", CubeListBuilder.create().texOffs(911,1435).addBox(-7F, -4F, -0.5F, 14F, 8F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(31F, -186F, -47.5F));
    }
    private static void add_flood_mount_0(PartDefinition g) {
        g.addOrReplaceChild("flood_base", CubeListBuilder.create().texOffs(1515,1422).addBox(-7F, -1.5F, -3.5F, 14F, 3F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -1.5F, 0.5F));
        g.addOrReplaceChild("flood_pedestal", CubeListBuilder.create().texOffs(1053,1435).addBox(-3F, -2.5F, -2F, 6F, 5F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -5.5F, 0.5F));
    }
    private static void add_flood_head_0(PartDefinition g) {
        g.addOrReplaceChild("flood_housing", CubeListBuilder.create().texOffs(1369,1345).addBox(-10F, -6F, -4F, 20F, 12F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -6F, 0F));
    }
    private static void add_flood_lens_0(PartDefinition g) {
        g.addOrReplaceChild("flood_lamp", CubeListBuilder.create().texOffs(585,1422).addBox(-9F, -5F, -0.5F, 18F, 10F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -6F, 4.5F));
    }
    private static void add_plow_mount_0(PartDefinition g) {
        g.addOrReplaceChild("plow_bumper_bracket_-1", CubeListBuilder.create().texOffs(625,1422).addBox(-5F, -3.5F, -2F, 10F, 7F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-24F, -39.5F, -127F));
        g.addOrReplaceChild("plow_arm_-1", CubeListBuilder.create().texOffs(1479,1289).addBox(-3F, -2.5F, -10F, 6F, 5F, 20F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-24F, -39.5F, -139F));
        g.addOrReplaceChild("plow_slide_-1", CubeListBuilder.create().texOffs(2007,1220).addBox(-4F, -13F, -1F, 8F, 26F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-24F, -28F, -150F));
        g.addOrReplaceChild("plow_bumper_bracket_1", CubeListBuilder.create().texOffs(655,1422).addBox(-5F, -3.5F, -2F, 10F, 7F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(24F, -39.5F, -127F));
        g.addOrReplaceChild("plow_arm_1", CubeListBuilder.create().texOffs(1533,1289).addBox(-3F, -2.5F, -10F, 6F, 5F, 20F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(24F, -39.5F, -139F));
        g.addOrReplaceChild("plow_slide_1", CubeListBuilder.create().texOffs(2005,1256).addBox(-4F, -13F, -1F, 8F, 26F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(24F, -28F, -150F));
        g.addOrReplaceChild("plow_bridge_left", CubeListBuilder.create().texOffs(167,1446).addBox(-8F, -1.5F, -2F, 16F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-13F, -41.5F, -147F));
        g.addOrReplaceChild("plow_bridge_right", CubeListBuilder.create().texOffs(209,1446).addBox(-8F, -1.5F, -2F, 16F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(13F, -41.5F, -147F));
        g.addOrReplaceChild("plow_ram_top", CubeListBuilder.create().texOffs(975,1435).addBox(-3.5F, -1.5F, -3F, 7F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -45.5F, -146F));
    }
    private static void add_plow_blade_0(PartDefinition g) {
        g.addOrReplaceChild("plow_edge", CubeListBuilder.create().texOffs(1001,1406).addBox(-108F, -1.5F, -4.5F, 216F, 3F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -2.5F, -155.5F));
        g.addOrReplaceChild("plow_lower", CubeListBuilder.create().texOffs(771,1369).addBox(-108F, -4F, -4F, 216F, 8F, 8F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -8F, -155F));
        g.addOrReplaceChild("plow_middle", CubeListBuilder.create().texOffs(1,1389).addBox(-108F, -5F, -2.5F, 216F, 10F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -17F, -153.5F));
        g.addOrReplaceChild("plow_upper", CubeListBuilder.create().texOffs(1393,1389).addBox(-106F, -3.5F, -3.5F, 212F, 7F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25.5F, -154.5F));
        g.addOrReplaceChild("plow_lip", CubeListBuilder.create().texOffs(1613,1406).addBox(-104F, -1.5F, -4F, 208F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -30.5F, -155F));
        g.addOrReplaceChild("plow_piston_anchor", CubeListBuilder.create().texOffs(943,1435).addBox(-4F, -1F, -3.5F, 8F, 2F, 7F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -29F, -147.5F));
        g.addOrReplaceChild("plow_reflector_-1", CubeListBuilder.create().texOffs(1923,1456).addBox(-2F, -1.5F, -0.5F, 4F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-100F, -25.5F, -158.5F));
        g.addOrReplaceChild("plow_reflector_1", CubeListBuilder.create().texOffs(1935,1456).addBox(-2F, -1.5F, -0.5F, 4F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(100F, -25.5F, -158.5F));
    }
    private static void add_plow_ram_0(PartDefinition g) {
        g.addOrReplaceChild("plow_piston", CubeListBuilder.create().texOffs(2019,1319).addBox(-2F, -7.5F, -2F, 4F, 15F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 7.5F, 0F));
    }
    private static void add_boot_cargo_1_0(PartDefinition g) {
        g.addOrReplaceChild("boot_olive_supply_case_body", CubeListBuilder.create().texOffs(141,1471).addBox(-19F, -11.5F, -14.5F, 38F, 23F, 29F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23F, -69.5F, 81.5F));
        g.addOrReplaceChild("boot_olive_supply_case_lid", CubeListBuilder.create().texOffs(425,1471).addBox(-20F, -1.5F, -15.5F, 40F, 3F, 31F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23F, -82.5F, 81.5F));
        g.addOrReplaceChild("boot_olive_supply_case_latch_0", CubeListBuilder.create().texOffs(1047,1471).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-36.5F, -78F, 96.5F));
        g.addOrReplaceChild("boot_olive_supply_case_latch_1", CubeListBuilder.create().texOffs(1057,1471).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9.5F, -78F, 96.5F));
        g.addOrReplaceChild("boot_olive_supply_case_handle", CubeListBuilder.create().texOffs(1107,1471).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23F, -72.5F, 96.5F));
    }
    private static void add_boot_cargo_2_0(PartDefinition g) {
        g.addOrReplaceChild("boot_charcoal_case_body", CubeListBuilder.create().texOffs(1,1471).addBox(-20F, -13F, -14.5F, 40F, 26F, 29F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -71F, 81.5F));
        g.addOrReplaceChild("boot_charcoal_case_lid", CubeListBuilder.create().texOffs(277,1471).addBox(-21F, -1.5F, -15.5F, 42F, 3F, 31F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -85.5F, 81.5F));
        g.addOrReplaceChild("boot_charcoal_case_latch_0", CubeListBuilder.create().texOffs(1067,1471).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(5.5F, -81F, 96.5F));
        g.addOrReplaceChild("boot_charcoal_case_latch_1", CubeListBuilder.create().texOffs(1077,1471).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(34.5F, -81F, 96.5F));
        g.addOrReplaceChild("boot_charcoal_case_handle", CubeListBuilder.create().texOffs(1131,1471).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(20F, -75.5F, 96.5F));
    }
    private static void add_boot_cargo_3_0(PartDefinition g) {
        g.addOrReplaceChild("boot_tan_tool_case_body", CubeListBuilder.create().texOffs(569,1471).addBox(-16F, -5.5F, -11.5F, 32F, 11F, 23F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23F, -89.5F, 81.5F));
        g.addOrReplaceChild("boot_tan_tool_case_lid", CubeListBuilder.create().texOffs(763,1471).addBox(-17F, -1.5F, -12.5F, 34F, 3F, 25F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23F, -96.5F, 81.5F));
        g.addOrReplaceChild("boot_tan_tool_case_latch_0", CubeListBuilder.create().texOffs(1087,1471).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-33.5F, -92F, 93.5F));
        g.addOrReplaceChild("boot_tan_tool_case_latch_1", CubeListBuilder.create().texOffs(1097,1471).addBox(-1.5F, -2F, -0.5F, 3F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-12.5F, -92F, 93.5F));
        g.addOrReplaceChild("boot_tan_tool_case_handle", CubeListBuilder.create().texOffs(1155,1471).addBox(-5F, -1.5F, -0.5F, 10F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23F, -86.5F, 93.5F));
        g.addOrReplaceChild("boot_jerrycan_body", CubeListBuilder.create().texOffs(681,1471).addBox(-11F, -7.5F, -9F, 22F, 15F, 18F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21F, -94.5F, 82F));
        g.addOrReplaceChild("boot_jerrycan_shoulder", CubeListBuilder.create().texOffs(883,1471).addBox(-10F, -1F, -8F, 20F, 2F, 16F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21F, -103F, 82F));
        g.addOrReplaceChild("boot_jerrycan_cap", CubeListBuilder.create().texOffs(993,1471).addBox(-2.5F, -1F, -2.5F, 5F, 2F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(15.5F, -105F, 78.5F));
        g.addOrReplaceChild("boot_jerrycan_handle_front", CubeListBuilder.create().texOffs(1015,1471).addBox(-2.5F, -1.5F, -1F, 5F, 3F, 2F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(25.5F, -105.5F, 78F));
        g.addOrReplaceChild("boot_jerrycan_handle_rear", CubeListBuilder.create().texOffs(1031,1471).addBox(-2.5F, -1.5F, -1F, 5F, 3F, 2F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(25.5F, -105.5F, 86F));
        g.addOrReplaceChild("boot_jerrycan_handle_top", CubeListBuilder.create().texOffs(957,1471).addBox(-3F, -1F, -5.5F, 6F, 2F, 11F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(25.5F, -108F, 82F));
    }
    private static float unit(float p) { return Math.max(0F, Math.min(1F, p)); }
    private static float limit(float p,float degrees) { float m=(float)Math.toRadians(degrees);return Math.max(-m,Math.min(m,p)); }
    private void begin(PoseStack pose) { pose.pushPose(); pose.scale(.25F,.25F,.25F); root.translateAndRotate(pose); vehicle.translateAndRotate(pose); }
    @Override public void setupAnim(T entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch) { }

    /** Model forward -Z, negative X is left. Angles are explicitly left-positive. */
    public void setDoors(float left,float right) {
        left_door.yRot=left_door_glass.yRot=-(float)Math.toRadians(65)*unit(left);
        right_door.yRot=right_door_glass.yRot=(float)Math.toRadians(65)*unit(right);
    }
    public void setTailgate(float progress) {
        float a=(float)Math.toRadians(95)*unit(progress);
        tailgate.yRot=tailgate_glass.yRot=spare_wheel.yRot=a;
    }
    public void setWheelPose(float forwardRollRadians,float steerLeftRadians) {
        float a=limit(steerLeftRadians,22F);
        front_left_wheel.yRot=front_right_wheel.yRot=a;
        front_left_wheel.xRot=front_right_wheel.xRot=rear_left_wheel.xRot=rear_right_wheel.xRot=forwardRollRadians;
    }
    public void setSteeringWheel(float leftRadians) { steering_wheel.zRot=-leftRadians; }
    public void setIgnitionKey(float progress) { ignition_key.zRot=-(float)Math.toRadians(65)*unit(progress); }
    public void setRoofSwitch(int number,boolean on) {
        ModelPart sw=switch(number){case 1->roof_switch_1;case 2->roof_switch_2;case 3->roof_switch_3;case 4->roof_switch_4;default->throw new IllegalArgumentException("Switch 1..4");};
        sw.xRot=(float)Math.toRadians(on?-20:20);
    }
    public void setAttachments(boolean roofRack,boolean roofSpots,boolean rearFlood,boolean frontPlow) {
        rack=roofRack;spots=roofSpots;flood=rearFlood;plow=frontPlow;
    }
    public void setRoofCargoStage(int stage) { roofStage=Math.max(0,Math.min(3,stage)); }
    public void setBootCargoStage(int stage) { bootStage=Math.max(0,Math.min(3,stage)); }
    public void setLights(boolean headlightsOn,boolean taillightsOn,boolean reversing) {
        frontOn=headlightsOn;rearOn=taillightsOn;reverseOn=reversing;
    }
    public void setRoofLampsLit(boolean on) { spotsOn=on; }
    public void setFloodlight(boolean on,float yawRadians,float upwardPitchRadians) {
        floodOn=on;flood_head.yRot=flood_lens.yRot=limit(yawRadians,90F);flood_head.xRot=flood_lens.xRot=limit(upwardPitchRadians,20F);
    }
    public void setPlowLift(float progress) {
        float lift=3F*unit(progress);plow_blade.y=-lift*4F;plow_ram.yScale=(3.75F-lift)/3.75F;
    }
    private static void lamp(ModelPart p,boolean on,PoseStack pose,VertexConsumer c,int light,int overlay,float a) {
        float v=on?1F:.36F;p.render(pose,c,on?LightTexture.FULL_BRIGHT:light,overlay,v,v,v,a);
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer consumer,int light,int overlay,float r,float g,float b,float a) {
        begin(pose);
        chassis.render(pose,consumer,light,overlay,r,g,b,a);
        front_left_wheel.render(pose,consumer,light,overlay,r,g,b,a);
        front_right_wheel.render(pose,consumer,light,overlay,r,g,b,a);
        rear_left_wheel.render(pose,consumer,light,overlay,r,g,b,a);
        rear_right_wheel.render(pose,consumer,light,overlay,r,g,b,a);
        interior.render(pose,consumer,light,overlay,r,g,b,a);
        left_door.render(pose,consumer,light,overlay,r,g,b,a);
        right_door.render(pose,consumer,light,overlay,r,g,b,a);
        driver_seat.render(pose,consumer,light,overlay,r,g,b,a);
        front_passenger_seat.render(pose,consumer,light,overlay,r,g,b,a);
        rear_left_seat.render(pose,consumer,light,overlay,r,g,b,a);
        rear_right_seat.render(pose,consumer,light,overlay,r,g,b,a);
        steering_wheel.render(pose,consumer,light,overlay,r,g,b,a);
        ignition_key.render(pose,consumer,light,overlay,r,g,b,a);
        roof_switch_1.render(pose,consumer,light,overlay,r,g,b,a);
        roof_switch_2.render(pose,consumer,light,overlay,r,g,b,a);
        roof_switch_3.render(pose,consumer,light,overlay,r,g,b,a);
        roof_switch_4.render(pose,consumer,light,overlay,r,g,b,a);
        tailgate.render(pose,consumer,light,overlay,r,g,b,a);
        spare_wheel.render(pose,consumer,light,overlay,r,g,b,a);
        if(bootStage>=1) boot_cargo_1.render(pose,consumer,light,overlay,r,g,b,a);
        if(bootStage>=2) boot_cargo_2.render(pose,consumer,light,overlay,r,g,b,a);
        if(bootStage>=3) boot_cargo_3.render(pose,consumer,light,overlay,r,g,b,a);
        lamp(headlights,frontOn,pose,consumer,light,overlay,a);
        lamp(taillights,rearOn,pose,consumer,light,overlay,a);
        lamp(reverse_lights,reverseOn,pose,consumer,light,overlay,a);
        if(rack) {
            roof_rack.render(pose,consumer,light,overlay,r,g,b,a);
            if(roofStage>=1) roof_cargo_1.render(pose,consumer,light,overlay,r,g,b,a);
            if(roofStage>=2) roof_cargo_2.render(pose,consumer,light,overlay,r,g,b,a);
            if(roofStage>=3) roof_cargo_3.render(pose,consumer,light,overlay,r,g,b,a);
        }
        if(spots) {roof_lamp_mount.render(pose,consumer,light,overlay,r,g,b,a);lamp(roof_lamps,spotsOn,pose,consumer,light,overlay,a);}
        if(flood) {flood_mount.render(pose,consumer,light,overlay,r,g,b,a);flood_head.render(pose,consumer,light,overlay,r,g,b,a);lamp(flood_lens,floodOn,pose,consumer,light,overlay,a);}
        if(plow) {plow_mount.render(pose,consumer,light,overlay,r,g,b,a);plow_ram.render(pose,consumer,light,overlay,r,g,b,a);plow_blade.render(pose,consumer,light,overlay,r,g,b,a);}
        pose.popPose();
    }
    /** Use RenderType.entityTranslucent(TEXTURE) (non-culling), NOT entityTranslucentCull.
     * Call once after the main opaque pass. Only the windshield can be optionally hidden for the local first person view.
     */
    public void renderGlass(PoseStack pose,VertexConsumer consumer,int light,int overlay,boolean hideWindshieldForLocalFirstPerson) {
        begin(pose);
        if(!hideWindshieldForLocalFirstPerson) windshield_glass.render(pose,consumer,light,overlay);
        fixed_glass.render(pose,consumer,light,overlay);
        left_door_glass.render(pose,consumer,light,overlay);
        right_door_glass.render(pose,consumer,light,overlay);
        tailgate_glass.render(pose,consumer,light,overlay);
        pose.popPose();
    }
    public void renderGlass(PoseStack pose,VertexConsumer consumer,int light,int overlay) {renderGlass(pose,consumer,light,overlay,false);}
}
