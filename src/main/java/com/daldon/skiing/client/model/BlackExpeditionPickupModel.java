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

/** Original expedition pickup V2. Forge 1.20.1, official Mojang mappings. */
public final class BlackExpeditionPickupModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("daldonsskiing", "black_expedition_pickup"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation("daldonsskiing", "textures/entity/black_expedition_pickup.png");
    public static final ResourceLocation DYE = new ResourceLocation("daldonsskiing", "textures/entity/expedition_pickup_dye.png");
    // Coordinate markers in model-space blocks, front -Z. Existing renderer flips model Z.
    public static final Vec3 DRIVER_SEAT = new Vec3(-7.25 / 16.0, 17.0 / 16.0, 1.625 / 16.0);
    public static final Vec3 PASSENGER_SEAT = new Vec3(7.25 / 16.0, 17.0 / 16.0, 1.625 / 16.0);
    // Rider feet offsets for the current PickupEntity ride pose; preserve its pitch/roll/height transform.
    public static final Vec3 DRIVER_RIDER = new Vec3(-7.25 / 16.0, .34, -1.625 / 16.0);
    public static final Vec3 PASSENGER_RIDER = new Vec3(7.25 / 16.0, .34, -1.625 / 16.0);
    private final ModelPart root, truck;
    public final ModelPart chassis, interior, fixed_glass, left_door, right_door, left_door_glass, right_door_glass, tailgate, headlights, taillights, reverse_lights, cargo_1, cargo_2, cargo_3, front_left_wheel, front_right_wheel, rear_left_wheel, rear_right_wheel, driver_seat, passenger_seat, steering_wheel, windshield_glass, roof_switch_1, roof_switch_2, roof_switch_3, roof_switch_4, bed_sports_bar, roof_spot_mount, roof_spot_lights, beacon_mount, beacon_lens, beacon_rotor, plow_mount, plow_blade, plow_ram, ignition_key;
    private record PaintPart(ModelPart parent, ModelPart part) {}
    private final PaintPart[] paintParts;
    private boolean frontOn, rearOn, reverseOn, beaconOn, spotsOn;
    private boolean bars=true, beacon=false, spots=false, plow=false;
    private int cargoStage=0;
    public BlackExpeditionPickupModel(ModelPart root) {
        this.root=root; truck=root.getChild("truck");
        chassis = truck.getChild("chassis");
        interior = truck.getChild("interior");
        fixed_glass = truck.getChild("fixed_glass");
        left_door = truck.getChild("left_door");
        right_door = truck.getChild("right_door");
        left_door_glass = truck.getChild("left_door_glass");
        right_door_glass = truck.getChild("right_door_glass");
        tailgate = truck.getChild("tailgate");
        headlights = truck.getChild("headlights");
        taillights = truck.getChild("taillights");
        reverse_lights = truck.getChild("reverse_lights");
        cargo_1 = truck.getChild("cargo_1");
        cargo_2 = truck.getChild("cargo_2");
        cargo_3 = truck.getChild("cargo_3");
        front_left_wheel = truck.getChild("front_left_wheel");
        front_right_wheel = truck.getChild("front_right_wheel");
        rear_left_wheel = truck.getChild("rear_left_wheel");
        rear_right_wheel = truck.getChild("rear_right_wheel");
        driver_seat = truck.getChild("driver_seat");
        passenger_seat = truck.getChild("passenger_seat");
        steering_wheel = truck.getChild("steering_wheel");
        windshield_glass = truck.getChild("windshield_glass");
        // Bridge both 1-unit seams with a 1-unit overlap, preserving the original UV atlas.
        windshield_glass.xScale=114F/110F;
        roof_switch_1 = truck.getChild("roof_switch_1");
        roof_switch_2 = truck.getChild("roof_switch_2");
        roof_switch_3 = truck.getChild("roof_switch_3");
        roof_switch_4 = truck.getChild("roof_switch_4");
        bed_sports_bar = truck.getChild("bed_sports_bar");
        roof_spot_mount = truck.getChild("roof_spot_mount");
        roof_spot_lights = truck.getChild("roof_spot_lights");
        beacon_mount = truck.getChild("beacon_mount");
        beacon_lens = truck.getChild("beacon_lens");
        beacon_rotor = truck.getChild("beacon_rotor");
        plow_mount = truck.getChild("plow_mount");
        plow_blade = truck.getChild("plow_blade");
        plow_ram = truck.getChild("plow_ram");
        ignition_key = truck.getChild("ignition_key");
        paintParts = new PaintPart[] {
            new PaintPart(chassis, chassis.getChild("hood_main")),
            new PaintPart(chassis, chassis.getChild("hood_raised_center")),
            new PaintPart(chassis, chassis.getChild("left_front_fender__surface_00")),
            new PaintPart(chassis, chassis.getChild("left_front_fender__surface_01")),
            new PaintPart(chassis, chassis.getChild("left_front_fender__surface_02")),
            new PaintPart(chassis, chassis.getChild("left_front_fender__surface_03")),
            new PaintPart(chassis, chassis.getChild("left_front_fender__surface_04")),
            new PaintPart(chassis, chassis.getChild("right_front_fender__surface_00")),
            new PaintPart(chassis, chassis.getChild("right_front_fender__surface_02")),
            new PaintPart(chassis, chassis.getChild("right_front_fender__surface_03")),
            new PaintPart(chassis, chassis.getChild("right_front_fender__surface_04")),
            new PaintPart(chassis, chassis.getChild("right_front_fender__surface_05")),
            new PaintPart(chassis, chassis.getChild("left_front_fender_cap__surface_00")),
            new PaintPart(chassis, chassis.getChild("left_front_fender_cap__surface_01")),
            new PaintPart(chassis, chassis.getChild("left_front_fender_cap__surface_02")),
            new PaintPart(chassis, chassis.getChild("right_front_fender_cap__surface_00")),
            new PaintPart(chassis, chassis.getChild("right_front_fender_cap__surface_01")),
            new PaintPart(chassis, chassis.getChild("right_front_fender_cap__surface_02")),
            new PaintPart(chassis, chassis.getChild("nose_body")),
            new PaintPart(chassis, chassis.getChild("nose_brow")),
            new PaintPart(chassis, chassis.getChild("front_firewall")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_00")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_01")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_02")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_03")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_04")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_05")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_06")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_07")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_08")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_09")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_10")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_11")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_12")),
            new PaintPart(chassis, chassis.getChild("left_windshield_pillar__surface_14")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_00")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_01")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_02")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_03")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_04")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_06")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_08")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_09")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_10")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_11")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_12")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_13")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_14")),
            new PaintPart(chassis, chassis.getChild("right_windshield_pillar__surface_15")),
            new PaintPart(chassis, chassis.getChild("windshield_upper_frame")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_00")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_01")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_02")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_03")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_04")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_05")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_06")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_07")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_08")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_09")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_10")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_11")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_12")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_13")),
            new PaintPart(chassis, chassis.getChild("cab_rear_lower__surface_14")),
            new PaintPart(chassis, chassis.getChild("left_rear_cab_pillar")),
            new PaintPart(chassis, chassis.getChild("right_rear_cab_pillar")),
            new PaintPart(chassis, chassis.getChild("rear_window_header")),
            new PaintPart(chassis, chassis.getChild("roof_main")),
            new PaintPart(chassis, chassis.getChild("roof_inset")),
            new PaintPart(left_door, left_door.getChild("left_door_skin")),
            new PaintPart(left_door, left_door.getChild("left_door_front_frame__surface_00")),
            new PaintPart(left_door, left_door.getChild("left_door_front_frame__surface_01")),
            new PaintPart(left_door, left_door.getChild("left_door_front_frame__surface_02")),
            new PaintPart(left_door, left_door.getChild("left_door_front_frame__surface_03")),
            new PaintPart(left_door, left_door.getChild("left_door_front_frame__surface_04")),
            new PaintPart(left_door, left_door.getChild("left_door_front_frame__surface_05")),
            new PaintPart(left_door, left_door.getChild("left_door_back_frame")),
            new PaintPart(right_door, right_door.getChild("right_door_skin")),
            new PaintPart(right_door, right_door.getChild("right_door_front_frame__surface_00")),
            new PaintPart(right_door, right_door.getChild("right_door_front_frame__surface_01")),
            new PaintPart(right_door, right_door.getChild("right_door_front_frame__surface_02")),
            new PaintPart(right_door, right_door.getChild("right_door_front_frame__surface_03")),
            new PaintPart(right_door, right_door.getChild("right_door_front_frame__surface_04")),
            new PaintPart(right_door, right_door.getChild("right_door_front_frame__surface_05")),
            new PaintPart(right_door, right_door.getChild("right_door_back_frame")),
            new PaintPart(chassis, chassis.getChild("rear_end_lower")),
            new PaintPart(chassis, chassis.getChild("left_rear_body_forward_corner")),
            new PaintPart(chassis, chassis.getChild("right_rear_body_forward_corner")),
            new PaintPart(chassis, chassis.getChild("left_bed_side_panel")),
            new PaintPart(chassis, chassis.getChild("right_bed_side_panel")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_00")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_01")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_02")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_03")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_05")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_06")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_07")),
            new PaintPart(chassis, chassis.getChild("left_rear_bed_pillar__surface_08")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_00")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_01")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_02")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_03")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_05")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_06")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_07")),
            new PaintPart(chassis, chassis.getChild("right_rear_bed_pillar__surface_08")),
            new PaintPart(tailgate, tailgate.getChild("tailgate_main")),
        };
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh=new MeshDefinition();
        PartDefinition truck=mesh.getRoot().addOrReplaceChild("truck", CubeListBuilder.create(), PartPose.offset(0F,96F,0F));
        PartDefinition chassis=truck.addOrReplaceChild("chassis", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_chassis_0(chassis);
        add_chassis_1(chassis);
        add_chassis_2(chassis);
        add_chassis_3(chassis);
        PartDefinition interior=truck.addOrReplaceChild("interior", CubeListBuilder.create(), PartPose.offset(0F, -48F, 0F));
        add_interior_0(interior);
        PartDefinition fixed_glass=truck.addOrReplaceChild("fixed_glass", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_fixed_glass_0(fixed_glass);
        PartDefinition left_door=truck.addOrReplaceChild("left_door", CubeListBuilder.create(), PartPose.offset(-64F, -55F, -47F));
        add_left_door_0(left_door);
        PartDefinition right_door=truck.addOrReplaceChild("right_door", CubeListBuilder.create(), PartPose.offset(64F, -55F, -47F));
        add_right_door_0(right_door);
        PartDefinition left_door_glass=truck.addOrReplaceChild("left_door_glass", CubeListBuilder.create(), PartPose.offset(-64F, -55F, -47F));
        add_left_door_glass_0(left_door_glass);
        PartDefinition right_door_glass=truck.addOrReplaceChild("right_door_glass", CubeListBuilder.create(), PartPose.offset(64F, -55F, -47F));
        add_right_door_glass_0(right_door_glass);
        PartDefinition tailgate=truck.addOrReplaceChild("tailgate", CubeListBuilder.create(), PartPose.offset(0F, -65F, 134F));
        add_tailgate_0(tailgate);
        PartDefinition headlights=truck.addOrReplaceChild("headlights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_headlights_0(headlights);
        PartDefinition taillights=truck.addOrReplaceChild("taillights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_taillights_0(taillights);
        PartDefinition reverse_lights=truck.addOrReplaceChild("reverse_lights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_reverse_lights_0(reverse_lights);
        PartDefinition cargo_1=truck.addOrReplaceChild("cargo_1", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_cargo_1_0(cargo_1);
        PartDefinition cargo_2=truck.addOrReplaceChild("cargo_2", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_cargo_2_0(cargo_2);
        PartDefinition cargo_3=truck.addOrReplaceChild("cargo_3", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_cargo_3_0(cargo_3);
        PartDefinition front_left_wheel=truck.addOrReplaceChild("front_left_wheel", CubeListBuilder.create(), PartPose.offset(-64F, -30F, -86F));
        add_front_left_wheel_0(front_left_wheel);
        PartDefinition front_right_wheel=truck.addOrReplaceChild("front_right_wheel", CubeListBuilder.create(), PartPose.offset(64F, -30F, -86F));
        add_front_right_wheel_0(front_right_wheel);
        PartDefinition rear_left_wheel=truck.addOrReplaceChild("rear_left_wheel", CubeListBuilder.create(), PartPose.offset(-64F, -30F, 84F));
        add_rear_left_wheel_0(rear_left_wheel);
        PartDefinition rear_right_wheel=truck.addOrReplaceChild("rear_right_wheel", CubeListBuilder.create(), PartPose.offset(64F, -30F, 84F));
        add_rear_right_wheel_0(rear_right_wheel);
        PartDefinition driver_seat=truck.addOrReplaceChild("driver_seat", CubeListBuilder.create(), PartPose.offset(-29F, -68F, 6.5F));
        add_driver_seat_0(driver_seat);
        PartDefinition passenger_seat=truck.addOrReplaceChild("passenger_seat", CubeListBuilder.create(), PartPose.offset(29F, -68F, 6.5F));
        add_passenger_seat_0(passenger_seat);
        PartDefinition steering_wheel=truck.addOrReplaceChild("steering_wheel", CubeListBuilder.create(), PartPose.offset(-29F, -86F, -27.5F));
        add_steering_wheel_0(steering_wheel);
        PartDefinition windshield_glass=truck.addOrReplaceChild("windshield_glass", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_windshield_glass_0(windshield_glass);
        PartDefinition roof_switch_1=truck.addOrReplaceChild("roof_switch_1", CubeListBuilder.create(), PartPose.offset(-18F, -145F, -33F));
        add_roof_switch_1_0(roof_switch_1);
        PartDefinition roof_switch_2=truck.addOrReplaceChild("roof_switch_2", CubeListBuilder.create(), PartPose.offset(-6F, -145F, -33F));
        add_roof_switch_2_0(roof_switch_2);
        PartDefinition roof_switch_3=truck.addOrReplaceChild("roof_switch_3", CubeListBuilder.create(), PartPose.offset(6F, -145F, -33F));
        add_roof_switch_3_0(roof_switch_3);
        PartDefinition roof_switch_4=truck.addOrReplaceChild("roof_switch_4", CubeListBuilder.create(), PartPose.offset(18F, -145F, -33F));
        add_roof_switch_4_0(roof_switch_4);
        PartDefinition bed_sports_bar=truck.addOrReplaceChild("bed_sports_bar", CubeListBuilder.create(), PartPose.offset(0F, -91F, 49F));
        add_bed_sports_bar_0(bed_sports_bar);
        PartDefinition roof_spot_mount=truck.addOrReplaceChild("roof_spot_mount", CubeListBuilder.create(), PartPose.offset(0F, -158F, -42F));
        add_roof_spot_mount_0(roof_spot_mount);
        PartDefinition roof_spot_lights=truck.addOrReplaceChild("roof_spot_lights", CubeListBuilder.create(), PartPose.offset(0F, -158F, -42F));
        add_roof_spot_lights_0(roof_spot_lights);
        PartDefinition beacon_mount=truck.addOrReplaceChild("beacon_mount", CubeListBuilder.create(), PartPose.offset(0F, -162F, 31F));
        add_beacon_mount_0(beacon_mount);
        PartDefinition beacon_lens=truck.addOrReplaceChild("beacon_lens", CubeListBuilder.create(), PartPose.offset(0F, -162F, 31F));
        add_beacon_lens_0(beacon_lens);
        PartDefinition beacon_rotor=truck.addOrReplaceChild("beacon_rotor", CubeListBuilder.create(), PartPose.offset(0F, -162F, 31F));
        add_beacon_rotor_0(beacon_rotor);
        PartDefinition plow_mount=truck.addOrReplaceChild("plow_mount", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_plow_mount_0(plow_mount);
        PartDefinition plow_blade=truck.addOrReplaceChild("plow_blade", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        add_plow_blade_0(plow_blade);
        PartDefinition plow_ram=truck.addOrReplaceChild("plow_ram", CubeListBuilder.create(), PartPose.offset(0F, -44F, -158.5F));
        add_plow_ram_0(plow_ram);
        PartDefinition ignition_key=truck.addOrReplaceChild("ignition_key", CubeListBuilder.create(), PartPose.offset(-13F, -79F, -31F));
        add_ignition_key_0(ignition_key);
        return LayerDefinition.create(mesh,2048,2048);
    }
    private static void add_chassis_0(PartDefinition g) {
        g.addOrReplaceChild("left_ladder_frame", CubeListBuilder.create().texOffs(1,1).addBox(-4F, -4.5F, -123F, 8F, 9F, 246F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-33F, -37.5F, 3F));
        g.addOrReplaceChild("right_ladder_frame", CubeListBuilder.create().texOffs(511,1).addBox(-4F, -4.5F, -123F, 8F, 9F, 246F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(33F, -37.5F, 3F));
        g.addOrReplaceChild("crossmember_0", CubeListBuilder.create().texOffs(905,1125).addBox(-29F, -3F, -3F, 58F, 6F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -38F, -109F));
        g.addOrReplaceChild("crossmember_1", CubeListBuilder.create().texOffs(1035,1125).addBox(-29F, -3F, -3F, 58F, 6F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -38F, -45F));
        g.addOrReplaceChild("crossmember_2", CubeListBuilder.create().texOffs(1165,1125).addBox(-29F, -3F, -3F, 58F, 6F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -38F, 35F));
        g.addOrReplaceChild("crossmember_3", CubeListBuilder.create().texOffs(1295,1125).addBox(-29F, -3F, -3F, 58F, 6F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -38F, 119F));
        g.addOrReplaceChild("axle_0", CubeListBuilder.create().texOffs(703,1125).addBox(-47F, -3F, -3F, 94F, 6F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -30F, -86F));
        g.addOrReplaceChild("diff_0__surface_00", CubeListBuilder.create().texOffs(1587,1176).addBox(-8F, -2F, -6F, 16F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, -86F));
        g.addOrReplaceChild("diff_0__surface_01", CubeListBuilder.create().texOffs(933,1152).addBox(-8F, -2F, -3F, 16F, 4F, 6F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, -86F));
        g.addOrReplaceChild("diff_0__surface_02", CubeListBuilder.create().texOffs(1627,1176).addBox(-8F, -2F, 3F, 16F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, -86F));
        g.addOrReplaceChild("axle_1", CubeListBuilder.create().texOffs(485,1125).addBox(-51F, -3F, -3F, 102F, 6F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -30F, 84F));
        g.addOrReplaceChild("diff_1__surface_00", CubeListBuilder.create().texOffs(1667,1176).addBox(-8F, -2F, -6F, 16F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, 84F));
        g.addOrReplaceChild("diff_1__surface_01", CubeListBuilder.create().texOffs(979,1152).addBox(-8F, -2F, -3F, 16F, 4F, 6F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, 84F));
        g.addOrReplaceChild("diff_1__surface_02", CubeListBuilder.create().texOffs(1707,1176).addBox(-8F, -2F, 3F, 16F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -25F, 84F));
        g.addOrReplaceChild("driveshaft", CubeListBuilder.create().texOffs(1021,1).addBox(-3F, -2F, -82F, 6F, 4F, 164F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -31F, -1F));
        g.addOrReplaceChild("cab_floor", CubeListBuilder.create().texOffs(409,258).addBox(-61F, -3F, -47F, 122F, 6F, 94F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -45F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_00", CubeListBuilder.create().texOffs(1297,1152).addBox(-3.5F, -3F, -47F, 1F, 6F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_01", CubeListBuilder.create().texOffs(1049,465).addBox(-3.5F, -3F, -43F, 1F, 6F, 83F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_02", CubeListBuilder.create().texOffs(1965,1106).addBox(-3.5F, -3F, 40F, 1F, 6F, 7F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_03", CubeListBuilder.create().texOffs(1233,1152).addBox(-2.5F, -3F, -47F, 3F, 6F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_04", CubeListBuilder.create().texOffs(353,465).addBox(-2.5F, -3F, -43F, 3F, 6F, 83F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_05", CubeListBuilder.create().texOffs(1877,1106).addBox(-2.5F, -3F, 40F, 3F, 6F, 7F, Set.of(Direction.UP)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_06", CubeListBuilder.create().texOffs(1249,1152).addBox(0.5F, -3F, -47F, 3F, 6F, 4F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_07", CubeListBuilder.create().texOffs(527,465).addBox(0.5F, -3F, -43F, 3F, 6F, 83F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("left_rocker_sill__surface_08", CubeListBuilder.create().texOffs(1899,1106).addBox(0.5F, -3F, 40F, 3F, 6F, 7F, Set.of(Direction.EAST)), PartPose.offset(-61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_00", CubeListBuilder.create().texOffs(1265,1152).addBox(-3.5F, -3F, -47F, 3F, 6F, 4F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_01", CubeListBuilder.create().texOffs(701,465).addBox(-3.5F, -3F, -43F, 3F, 6F, 83F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_02", CubeListBuilder.create().texOffs(1921,1106).addBox(-3.5F, -3F, 40F, 3F, 6F, 7F, Set.of(Direction.WEST)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_03", CubeListBuilder.create().texOffs(1281,1152).addBox(-0.5F, -3F, -47F, 3F, 6F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_04", CubeListBuilder.create().texOffs(875,465).addBox(-0.5F, -3F, -43F, 3F, 6F, 83F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_05", CubeListBuilder.create().texOffs(1943,1106).addBox(-0.5F, -3F, 40F, 3F, 6F, 7F, Set.of(Direction.UP)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_06", CubeListBuilder.create().texOffs(1309,1152).addBox(2.5F, -3F, -47F, 1F, 6F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_07", CubeListBuilder.create().texOffs(1219,465).addBox(2.5F, -3F, -43F, 1F, 6F, 83F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("right_rocker_sill__surface_08", CubeListBuilder.create().texOffs(1983,1106).addBox(2.5F, -3F, 40F, 1F, 6F, 7F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(61.5F, -51F, -7F));
        g.addOrReplaceChild("left_running_board__surface_00", CubeListBuilder.create().texOffs(831,1165).addBox(-5F, -2.5F, -45F, 10F, 5F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-70F, -43.5F, -6F));
        g.addOrReplaceChild("left_running_board__surface_01", CubeListBuilder.create().texOffs(1389,465).addBox(-5F, -2.5F, -41F, 10F, 5F, 82F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-70F, -43.5F, -6F));
        g.addOrReplaceChild("left_running_board__surface_02", CubeListBuilder.create().texOffs(861,1165).addBox(-5F, -2.5F, 41F, 10F, 5F, 4F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-70F, -43.5F, -6F));
        g.addOrReplaceChild("right_running_board__surface_00", CubeListBuilder.create().texOffs(891,1165).addBox(-5F, -2.5F, -45F, 10F, 5F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(70F, -43.5F, -6F));
        g.addOrReplaceChild("right_running_board__surface_01", CubeListBuilder.create().texOffs(1575,465).addBox(-5F, -2.5F, -41F, 10F, 5F, 82F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(70F, -43.5F, -6F));
        g.addOrReplaceChild("right_running_board__surface_02", CubeListBuilder.create().texOffs(921,1165).addBox(-5F, -2.5F, 41F, 10F, 5F, 4F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(70F, -43.5F, -6F));
        g.addOrReplaceChild("left_side_step_endcap_front", CubeListBuilder.create().texOffs(2017,1186).addBox(-5F, -1F, -2F, 10F, 2F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-70F, -47F, -49F));
        g.addOrReplaceChild("right_side_step_endcap_front", CubeListBuilder.create().texOffs(237,1195).addBox(-5F, -1F, -2F, 10F, 2F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(70F, -47F, -49F));
        g.addOrReplaceChild("left_side_step_endcap_rear", CubeListBuilder.create().texOffs(267,1195).addBox(-5F, -1F, -2F, 10F, 2F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-70F, -47F, 37F));
        g.addOrReplaceChild("right_side_step_endcap_rear", CubeListBuilder.create().texOffs(297,1195).addBox(-5F, -1F, -2F, 10F, 2F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(70F, -47F, 37F));
        g.addOrReplaceChild("engine_undertray__surface_00", CubeListBuilder.create().texOffs(297,717).addBox(-41F, 6F, -32.5F, 4F, 4F, 65F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -52F, -86.5F));
        g.addOrReplaceChild("engine_undertray__surface_01", CubeListBuilder.create().texOffs(549,556).addBox(-41F, -10F, -32.5F, 4F, 16F, 65F, Set.of(Direction.WEST)), PartPose.offset(0F, -52F, -86.5F));
        g.addOrReplaceChild("engine_undertray__surface_02", CubeListBuilder.create().texOffs(1,717).addBox(-37F, 6F, -32.5F, 8F, 4F, 65F, Set.of(Direction.NORTH)), PartPose.offset(0F, -52F, -86.5F));
        g.addOrReplaceChild("engine_undertray__surface_04", CubeListBuilder.create().texOffs(1781,644).addBox(-29F, 6F, -32.5F, 58F, 4F, 65F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, -52F, -86.5F));
        g.addOrReplaceChild("engine_undertray__surface_06", CubeListBuilder.create().texOffs(149,717).addBox(29F, 6F, -32.5F, 8F, 4F, 65F, Set.of(Direction.NORTH)), PartPose.offset(0F, -52F, -86.5F));
        g.addOrReplaceChild("engine_undertray__surface_08", CubeListBuilder.create().texOffs(437,717).addBox(37F, 6F, -32.5F, 4F, 4F, 65F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -52F, -86.5F));
        g.addOrReplaceChild("engine_undertray__surface_09", CubeListBuilder.create().texOffs(689,556).addBox(37F, -10F, -32.5F, 4F, 16F, 65F, Set.of(Direction.EAST)), PartPose.offset(0F, -52F, -86.5F));
        g.addOrReplaceChild("engine_upper__surface_00", CubeListBuilder.create().texOffs(1761,465).addBox(-50F, -8.5F, -32.5F, 9F, 17F, 65F, Set.of(Direction.UP)), PartPose.offset(0F, -70.5F, -86.5F));
        g.addOrReplaceChild("engine_upper__surface_02", CubeListBuilder.create().texOffs(399,556).addBox(41F, -8.5F, -32.5F, 9F, 17F, 65F, Set.of(Direction.UP)), PartPose.offset(0F, -70.5F, -86.5F));
        g.addOrReplaceChild("hood_main", CubeListBuilder.create().texOffs(1449,644).addBox(-50F, -2.5F, -32.5F, 100F, 5F, 65F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -81.5F, -86.5F));
        g.addOrReplaceChild("hood_raised_center", CubeListBuilder.create().texOffs(1593,788).addBox(-35F, -1.5F, -27.5F, 70F, 3F, 55F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -85.5F, -87.5F));
        g.addOrReplaceChild("left_front_fender__surface_00", CubeListBuilder.create().texOffs(1181,644).addBox(-8.5F, 3F, -32.5F, 1F, 6F, 65F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(-58.5F, -71F, -86.5F));
        g.addOrReplaceChild("left_front_fender__surface_01", CubeListBuilder.create().texOffs(1913,258).addBox(-8.5F, -9F, -32.5F, 1F, 12F, 65F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-58.5F, -71F, -86.5F));
        g.addOrReplaceChild("left_front_fender__surface_02", CubeListBuilder.create().texOffs(301,644).addBox(-7.5F, 3F, -32.5F, 8F, 6F, 65F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(-58.5F, -71F, -86.5F));
        g.addOrReplaceChild("left_front_fender__surface_03", CubeListBuilder.create().texOffs(1449,556).addBox(-7.5F, -9F, -32.5F, 8F, 12F, 65F, Set.of(Direction.SOUTH)), PartPose.offset(-58.5F, -71F, -86.5F));
        g.addOrReplaceChild("left_front_fender__surface_04", CubeListBuilder.create().texOffs(449,644).addBox(0.5F, 3F, -32.5F, 8F, 6F, 65F, Set.of(Direction.UP)), PartPose.offset(-58.5F, -71F, -86.5F));
        g.addOrReplaceChild("right_front_fender__surface_00", CubeListBuilder.create().texOffs(597,644).addBox(-8.5F, 3F, -32.5F, 8F, 6F, 65F, Set.of(Direction.UP)), PartPose.offset(58.5F, -71F, -86.5F));
        g.addOrReplaceChild("right_front_fender__surface_02", CubeListBuilder.create().texOffs(745,644).addBox(-0.5F, 3F, -32.5F, 8F, 6F, 65F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(58.5F, -71F, -86.5F));
        g.addOrReplaceChild("right_front_fender__surface_03", CubeListBuilder.create().texOffs(1597,556).addBox(-0.5F, -9F, -32.5F, 8F, 12F, 65F, Set.of(Direction.SOUTH)), PartPose.offset(58.5F, -71F, -86.5F));
        g.addOrReplaceChild("right_front_fender__surface_04", CubeListBuilder.create().texOffs(1315,644).addBox(7.5F, 3F, -32.5F, 1F, 6F, 65F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(58.5F, -71F, -86.5F));
        g.addOrReplaceChild("right_front_fender__surface_05", CubeListBuilder.create().texOffs(1911,465).addBox(7.5F, -9F, -32.5F, 1F, 12F, 65F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(58.5F, -71F, -86.5F));
        g.addOrReplaceChild("left_front_fender_cap__surface_00", CubeListBuilder.create().texOffs(1817,717).addBox(-8.5F, -1.5F, -32.5F, 1F, 3F, 65F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-58.5F, -81.5F, -86.5F));
        g.addOrReplaceChild("left_front_fender_cap__surface_01", CubeListBuilder.create().texOffs(1225,717).addBox(-7.5F, -1.5F, -32.5F, 8F, 3F, 65F, Set.of(Direction.DOWN, Direction.SOUTH)), PartPose.offset(-58.5F, -81.5F, -86.5F));
        g.addOrReplaceChild("left_front_fender_cap__surface_02", CubeListBuilder.create().texOffs(1373,717).addBox(0.5F, -1.5F, -32.5F, 8F, 3F, 65F, Set.of(Direction.DOWN)), PartPose.offset(-58.5F, -81.5F, -86.5F));
        g.addOrReplaceChild("right_front_fender_cap__surface_00", CubeListBuilder.create().texOffs(1521,717).addBox(-8.5F, -1.5F, -32.5F, 8F, 3F, 65F, Set.of(Direction.DOWN)), PartPose.offset(58.5F, -81.5F, -86.5F));
        g.addOrReplaceChild("right_front_fender_cap__surface_01", CubeListBuilder.create().texOffs(1669,717).addBox(-0.5F, -1.5F, -32.5F, 8F, 3F, 65F, Set.of(Direction.DOWN, Direction.SOUTH)), PartPose.offset(58.5F, -81.5F, -86.5F));
    }
    private static void add_chassis_1(PartDefinition g) {
        g.addOrReplaceChild("right_front_fender_cap__surface_02", CubeListBuilder.create().texOffs(1,788).addBox(7.5F, -1.5F, -32.5F, 1F, 3F, 65F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(58.5F, -81.5F, -86.5F));
        g.addOrReplaceChild("left_front_fender_flare", CubeListBuilder.create().texOffs(893,644).addBox(-3F, -3F, -32.5F, 6F, 6F, 65F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-70F, -65F, -86.5F));
        g.addOrReplaceChild("right_front_fender_flare", CubeListBuilder.create().texOffs(1037,644).addBox(-3F, -3F, -32.5F, 6F, 6F, 65F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(70F, -65F, -86.5F));
        g.addOrReplaceChild("nose_body", CubeListBuilder.create().texOffs(425,918).addBox(-66F, -17F, -6F, 132F, 34F, 12F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -63F, -125F));
        g.addOrReplaceChild("nose_brow", CubeListBuilder.create().texOffs(1085,1106).addBox(-66F, -1.5F, -6F, 132F, 3F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -81.5F, -125F));
        g.addOrReplaceChild("front_bumper_main", CubeListBuilder.create().texOffs(249,1017).addBox(-70F, -5.5F, -9F, 140F, 11F, 18F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -40.5F, -129F));
        g.addOrReplaceChild("front_bumper_skid", CubeListBuilder.create().texOffs(1403,1106).addBox(-40F, -2F, -5F, 80F, 4F, 10F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -33F, -129F));
        g.addOrReplaceChild("front_grille", CubeListBuilder.create().texOffs(1055,1081).addBox(-42F, -8.5F, -1F, 84F, 17F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -70.5F, -132F));
        g.addOrReplaceChild("front_lower_intake__surface_00", CubeListBuilder.create().texOffs(1063,1195).addBox(-30F, 1F, -1F, 18F, 3F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -53F, -132F));
        g.addOrReplaceChild("front_lower_intake__surface_01", CubeListBuilder.create().texOffs(1503,1176).addBox(-30F, -4F, -1F, 18F, 5F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -53F, -132F));
        g.addOrReplaceChild("front_lower_intake__surface_02", CubeListBuilder.create().texOffs(921,1195).addBox(-12F, 1F, -1F, 24F, 3F, 2F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, -53F, -132F));
        g.addOrReplaceChild("front_lower_intake__surface_03", CubeListBuilder.create().texOffs(1309,1176).addBox(-12F, -4F, -1F, 24F, 5F, 2F, Set.of(Direction.DOWN)), PartPose.offset(0F, -53F, -132F));
        g.addOrReplaceChild("front_lower_intake__surface_04", CubeListBuilder.create().texOffs(1105,1195).addBox(12F, 1F, -1F, 18F, 3F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -53F, -132F));
        g.addOrReplaceChild("front_lower_intake__surface_05", CubeListBuilder.create().texOffs(1545,1176).addBox(12F, -4F, -1F, 18F, 5F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -53F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_00", CubeListBuilder.create().texOffs(1231,1203).addBox(-10.5F, 4F, -1F, 2F, 2F, 2F, Set.of(Direction.NORTH, Direction.WEST)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_01", CubeListBuilder.create().texOffs(1345,1152).addBox(-10.5F, -4F, -1F, 2F, 8F, 2F, Set.of(Direction.NORTH, Direction.WEST)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_02", CubeListBuilder.create().texOffs(1241,1203).addBox(-10.5F, -6F, -1F, 2F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_03", CubeListBuilder.create().texOffs(1159,1203).addBox(-8.5F, 4F, -1F, 3F, 2F, 2F, Set.of(Direction.NORTH)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_05", CubeListBuilder.create().texOffs(1171,1203).addBox(-8.5F, -6F, -1F, 3F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_06", CubeListBuilder.create().texOffs(1927,1195).addBox(-5.5F, 4F, -1F, 14F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_08", CubeListBuilder.create().texOffs(1961,1195).addBox(-5.5F, -6F, -1F, 14F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_09", CubeListBuilder.create().texOffs(1251,1203).addBox(8.5F, 4F, -1F, 2F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_10", CubeListBuilder.create().texOffs(1355,1152).addBox(8.5F, -4F, -1F, 2F, 8F, 2F, Set.of(Direction.NORTH, Direction.EAST)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("left_headlamp_bezel__surface_11", CubeListBuilder.create().texOffs(1261,1203).addBox(8.5F, -6F, -1F, 2F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(-54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_00", CubeListBuilder.create().texOffs(1271,1203).addBox(-10.5F, 4F, -1F, 2F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_01", CubeListBuilder.create().texOffs(1365,1152).addBox(-10.5F, -4F, -1F, 2F, 8F, 2F, Set.of(Direction.NORTH, Direction.WEST)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_02", CubeListBuilder.create().texOffs(1281,1203).addBox(-10.5F, -6F, -1F, 2F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_03", CubeListBuilder.create().texOffs(1995,1195).addBox(-8.5F, 4F, -1F, 14F, 2F, 2F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_05", CubeListBuilder.create().texOffs(953,1203).addBox(-8.5F, -6F, -1F, 14F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_06", CubeListBuilder.create().texOffs(1183,1203).addBox(5.5F, 4F, -1F, 3F, 2F, 2F, Set.of(Direction.NORTH)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_08", CubeListBuilder.create().texOffs(1195,1203).addBox(5.5F, -6F, -1F, 3F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_09", CubeListBuilder.create().texOffs(1291,1203).addBox(8.5F, 4F, -1F, 2F, 2F, 2F, Set.of(Direction.NORTH, Direction.EAST)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_10", CubeListBuilder.create().texOffs(1375,1152).addBox(8.5F, -4F, -1F, 2F, 8F, 2F, Set.of(Direction.NORTH, Direction.EAST)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("right_headlamp_bezel__surface_11", CubeListBuilder.create().texOffs(1301,1203).addBox(8.5F, -6F, -1F, 2F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(54.5F, -73F, -132F));
        g.addOrReplaceChild("left_tow_eye", CubeListBuilder.create().texOffs(755,1186).addBox(-4F, -2.5F, -1F, 8F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-34F, -39.5F, -139F));
        g.addOrReplaceChild("right_tow_eye", CubeListBuilder.create().texOffs(777,1186).addBox(-4F, -2.5F, -1F, 8F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(34F, -39.5F, -139F));
        g.addOrReplaceChild("front_number_plate__surface_00", CubeListBuilder.create().texOffs(1965,1186).addBox(-12F, -2F, -0.5F, 24F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -55F, -133.5F));
        g.addOrReplaceChild("front_number_plate__surface_01", CubeListBuilder.create().texOffs(153,1209).addBox(-12F, -3F, -0.5F, 24F, 1F, 1F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -55F, -133.5F));
        g.addOrReplaceChild("front_firewall", CubeListBuilder.create().texOffs(1,973).addBox(-58F, -19F, -2F, 116F, 38F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -67F, -52F));
        g.addOrReplaceChild("left_windshield_pillar__surface_00", CubeListBuilder.create().texOffs(379,1195).addBox(-4.5F, 30F, -2.5F, 7F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_01", CubeListBuilder.create().texOffs(1899,1203).addBox(-4.5F, 30F, 1.5F, 7F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_02", CubeListBuilder.create().texOffs(2009,717).addBox(-4.5F, -28F, -2.5F, 7F, 58F, 4F, Set.of(Direction.NORTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_03", CubeListBuilder.create().texOffs(1963,370).addBox(-4.5F, -28F, 1.5F, 7F, 58F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_04", CubeListBuilder.create().texOffs(707,1186).addBox(-4.5F, -31F, -2.5F, 7F, 3F, 4F, Set.of(Direction.NORTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_05", CubeListBuilder.create().texOffs(2029,1195).addBox(-4.5F, -31F, 1.5F, 7F, 3F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_06", CubeListBuilder.create().texOffs(1249,1195).addBox(-4.5F, -32F, -2.5F, 7F, 1F, 4F, Set.of(Direction.NORTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_07", CubeListBuilder.create().texOffs(205,1209).addBox(-4.5F, -32F, 1.5F, 7F, 1F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_08", CubeListBuilder.create().texOffs(535,1195).addBox(2.5F, 30F, -2.5F, 2F, 2F, 4F, Set.of(Direction.NORTH)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_09", CubeListBuilder.create().texOffs(2001,1203).addBox(2.5F, 30F, 1.5F, 2F, 2F, 1F, Set.of(Direction.UP)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_10", CubeListBuilder.create().texOffs(2033,717).addBox(2.5F, -28F, -2.5F, 2F, 58F, 4F, Set.of(Direction.NORTH, Direction.EAST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_11", CubeListBuilder.create().texOffs(2041,556).addBox(2.5F, -28F, 1.5F, 2F, 58F, 1F, Set.of(Direction.EAST)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_12", CubeListBuilder.create().texOffs(1519,1186).addBox(2.5F, -31F, -2.5F, 2F, 3F, 4F, Set.of(Direction.NORTH)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("left_windshield_pillar__surface_14", CubeListBuilder.create().texOffs(1569,1195).addBox(2.5F, -32F, -2.5F, 2F, 1F, 4F, Set.of(Direction.NORTH)), PartPose.offset(-60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_00", CubeListBuilder.create().texOffs(549,1195).addBox(-4.5F, 30F, -2.5F, 2F, 2F, 4F, Set.of(Direction.NORTH)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_01", CubeListBuilder.create().texOffs(2009,1203).addBox(-4.5F, 30F, 1.5F, 2F, 2F, 1F, Set.of(Direction.UP)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_02", CubeListBuilder.create().texOffs(1949,370).addBox(-4.5F, -28F, -2.5F, 2F, 58F, 4F, Set.of(Direction.NORTH, Direction.WEST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_03", CubeListBuilder.create().texOffs(1999,370).addBox(-4.5F, -28F, 1.5F, 2F, 58F, 1F, Set.of(Direction.WEST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_04", CubeListBuilder.create().texOffs(1533,1186).addBox(-4.5F, -31F, -2.5F, 2F, 3F, 4F, Set.of(Direction.NORTH)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_06", CubeListBuilder.create().texOffs(1583,1195).addBox(-4.5F, -32F, -2.5F, 2F, 1F, 4F, Set.of(Direction.NORTH)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_08", CubeListBuilder.create().texOffs(403,1195).addBox(-2.5F, 30F, -2.5F, 7F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_09", CubeListBuilder.create().texOffs(1917,1203).addBox(-2.5F, 30F, 1.5F, 7F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_10", CubeListBuilder.create().texOffs(1925,370).addBox(-2.5F, -28F, -2.5F, 7F, 58F, 4F, Set.of(Direction.NORTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_11", CubeListBuilder.create().texOffs(1981,370).addBox(-2.5F, -28F, 1.5F, 7F, 58F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_12", CubeListBuilder.create().texOffs(731,1186).addBox(-2.5F, -31F, -2.5F, 7F, 3F, 4F, Set.of(Direction.NORTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_13", CubeListBuilder.create().texOffs(987,1203).addBox(-2.5F, -31F, 1.5F, 7F, 3F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_14", CubeListBuilder.create().texOffs(1273,1195).addBox(-2.5F, -32F, -2.5F, 7F, 1F, 4F, Set.of(Direction.NORTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("right_windshield_pillar__surface_15", CubeListBuilder.create().texOffs(223,1209).addBox(-2.5F, -32F, 1.5F, 7F, 1F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(60.5F, -118F, -51.5F));
        g.addOrReplaceChild("windshield_lower_frame__surface_00", CubeListBuilder.create().texOffs(1731,1186).addBox(-56F, -1F, -2.5F, 112F, 2F, 4F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -87F, -51.5F));
        g.addOrReplaceChild("windshield_lower_frame__surface_01", CubeListBuilder.create().texOffs(1463,1203).addBox(-56F, -1F, 1.5F, 112F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -87F, -51.5F));
        g.addOrReplaceChild("windshield_upper_frame", CubeListBuilder.create().texOffs(1,1165).addBox(-56F, -2F, -2.5F, 112F, 4F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -148F, -51.5F));
    }
    private static void add_chassis_2(PartDefinition g) {
        g.addOrReplaceChild("cab_rear_lower__surface_00", CubeListBuilder.create().texOffs(1025,1152).addBox(-56F, 15F, -3F, 15F, 4F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_01", CubeListBuilder.create().texOffs(1763,1106).addBox(-56F, 8F, -3F, 15F, 7F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_02", CubeListBuilder.create().texOffs(1415,1176).addBox(-56F, 7F, -3F, 15F, 1F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_03", CubeListBuilder.create().texOffs(1947,1152).addBox(-56F, 4F, -3F, 15F, 3F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_04", CubeListBuilder.create().texOffs(1029,1017).addBox(-56F, -19F, -3F, 15F, 23F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_05", CubeListBuilder.create().texOffs(563,1152).addBox(-41F, 15F, -3F, 82F, 4F, 6F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_06", CubeListBuilder.create().texOffs(1585,1106).addBox(-41F, 8F, -3F, 82F, 7F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_07", CubeListBuilder.create().texOffs(951,1176).addBox(-41F, 7F, -3F, 82F, 1F, 6F, Set.of(Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_08", CubeListBuilder.create().texOffs(653,1165).addBox(-41F, 4F, -3F, 82F, 3F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_09", CubeListBuilder.create().texOffs(851,1017).addBox(-41F, -19F, -3F, 82F, 23F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_10", CubeListBuilder.create().texOffs(1069,1152).addBox(41F, 15F, -3F, 15F, 4F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_11", CubeListBuilder.create().texOffs(1807,1106).addBox(41F, 8F, -3F, 15F, 7F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_12", CubeListBuilder.create().texOffs(1459,1176).addBox(41F, 7F, -3F, 15F, 1F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_13", CubeListBuilder.create().texOffs(1991,1152).addBox(41F, 4F, -3F, 15F, 3F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("cab_rear_lower__surface_14", CubeListBuilder.create().texOffs(1073,1017).addBox(41F, -19F, -3F, 15F, 23F, 6F, Set.of(Direction.NORTH)), PartPose.offset(0F, -69F, 37F));
        g.addOrReplaceChild("left_rear_cab_pillar", CubeListBuilder.create().texOffs(341,258).addBox(-4.5F, -48F, -3.5F, 9F, 96F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-60.5F, -102F, 36.5F));
        g.addOrReplaceChild("right_rear_cab_pillar", CubeListBuilder.create().texOffs(375,258).addBox(-4.5F, -48F, -3.5F, 9F, 96F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(60.5F, -102F, 36.5F));
        g.addOrReplaceChild("rear_window_sill__surface_00", CubeListBuilder.create().texOffs(1235,1165).addBox(-56F, -1.5F, -3F, 1F, 3F, 6F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -89.5F, 37F));
        g.addOrReplaceChild("rear_window_sill__surface_01", CubeListBuilder.create().texOffs(237,1165).addBox(-55F, -1.5F, -3F, 110F, 3F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -89.5F, 37F));
        g.addOrReplaceChild("rear_window_sill__surface_02", CubeListBuilder.create().texOffs(1251,1165).addBox(55F, -1.5F, -3F, 1F, 3F, 6F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -89.5F, 37F));
        g.addOrReplaceChild("rear_window_header", CubeListBuilder.create().texOffs(325,1152).addBox(-56F, -2F, -3F, 112F, 4F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -148F, 37F));
        g.addOrReplaceChild("roof_main", CubeListBuilder.create().texOffs(843,258).addBox(-65F, -2.5F, -47F, 130F, 5F, 94F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -152.5F, -7F));
        g.addOrReplaceChild("roof_inset", CubeListBuilder.create().texOffs(439,370).addBox(-57F, -1.5F, -43F, 114F, 3F, 86F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -156.5F, -7F));
        g.addOrReplaceChild("left_roof_rail_mount_front", CubeListBuilder.create().texOffs(951,1165).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -159.5F, -40F));
        g.addOrReplaceChild("right_roof_rail_mount_front", CubeListBuilder.create().texOffs(977,1165).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(53F, -159.5F, -40F));
        g.addOrReplaceChild("left_roof_rail_mount_rear", CubeListBuilder.create().texOffs(1003,1165).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -159.5F, 29F));
        g.addOrReplaceChild("right_roof_rail_mount_rear", CubeListBuilder.create().texOffs(1029,1165).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(53F, -159.5F, 29F));
        g.addOrReplaceChild("left_roof_rail__surface_00", CubeListBuilder.create().texOffs(1055,1165).addBox(-3F, -1.5F, -37.5F, 6F, 3F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -162.5F, -5.5F));
        g.addOrReplaceChild("left_roof_rail__surface_01", CubeListBuilder.create().texOffs(1,1176).addBox(-3F, -1.5F, -31.5F, 6F, 3F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -162.5F, -5.5F));
        g.addOrReplaceChild("left_roof_rail__surface_02", CubeListBuilder.create().texOffs(799,1186).addBox(-3F, -1.5F, -26.5F, 6F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(-53F, -162.5F, -5.5F));
        g.addOrReplaceChild("left_roof_rail__surface_03", CubeListBuilder.create().texOffs(213,918).addBox(-3F, -1.5F, -22.5F, 6F, 3F, 46F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -162.5F, -5.5F));
        g.addOrReplaceChild("left_roof_rail__surface_04", CubeListBuilder.create().texOffs(821,1186).addBox(-3F, -1.5F, 23.5F, 6F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(-53F, -162.5F, -5.5F));
        g.addOrReplaceChild("left_roof_rail__surface_05", CubeListBuilder.create().texOffs(843,1186).addBox(-3F, -1.5F, 27.5F, 6F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -162.5F, -5.5F));
        g.addOrReplaceChild("left_roof_rail__surface_06", CubeListBuilder.create().texOffs(1081,1165).addBox(-3F, -1.5F, 31.5F, 6F, 3F, 6F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-53F, -162.5F, -5.5F));
        g.addOrReplaceChild("right_roof_rail__surface_00", CubeListBuilder.create().texOffs(1107,1165).addBox(-3F, -1.5F, -37.5F, 6F, 3F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(53F, -162.5F, -5.5F));
        g.addOrReplaceChild("right_roof_rail__surface_01", CubeListBuilder.create().texOffs(25,1176).addBox(-3F, -1.5F, -31.5F, 6F, 3F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(53F, -162.5F, -5.5F));
        g.addOrReplaceChild("right_roof_rail__surface_02", CubeListBuilder.create().texOffs(865,1186).addBox(-3F, -1.5F, -26.5F, 6F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(53F, -162.5F, -5.5F));
        g.addOrReplaceChild("right_roof_rail__surface_03", CubeListBuilder.create().texOffs(319,918).addBox(-3F, -1.5F, -22.5F, 6F, 3F, 46F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(53F, -162.5F, -5.5F));
        g.addOrReplaceChild("right_roof_rail__surface_04", CubeListBuilder.create().texOffs(887,1186).addBox(-3F, -1.5F, 23.5F, 6F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(53F, -162.5F, -5.5F));
        g.addOrReplaceChild("right_roof_rail__surface_05", CubeListBuilder.create().texOffs(909,1186).addBox(-3F, -1.5F, 27.5F, 6F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(53F, -162.5F, -5.5F));
        g.addOrReplaceChild("right_roof_rail__surface_06", CubeListBuilder.create().texOffs(1133,1165).addBox(-3F, -1.5F, 31.5F, 6F, 3F, 6F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(53F, -162.5F, -5.5F));
        g.addOrReplaceChild("roof_rack_crossbar_0", CubeListBuilder.create().texOffs(531,1176).addBox(-50F, -1.5F, -2F, 100F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -162.5F, -30F));
        g.addOrReplaceChild("roof_rack_crossbar_1", CubeListBuilder.create().texOffs(741,1176).addBox(-50F, -1.5F, -2F, 100F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -162.5F, 20F));
        g.addOrReplaceChild("rear_undertray", CubeListBuilder.create().texOffs(1313,258).addBox(-41F, -9.5F, -38.5F, 82F, 19F, 77F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -51.5F, 78.5F));
        g.addOrReplaceChild("bed_floor", CubeListBuilder.create().texOffs(1,370).addBox(-64F, -1.5F, -45F, 128F, 3F, 90F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -63.5F, 85F));
        g.addOrReplaceChild("rear_end_lower", CubeListBuilder.create().texOffs(567,1017).addBox(-64F, -8F, -6.5F, 128F, 16F, 13F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -54F, 123.5F));
        g.addOrReplaceChild("left_rear_body_forward_corner", CubeListBuilder.create().texOffs(1341,1051).addBox(-11.5F, -8F, -5.5F, 23F, 16F, 11F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-52.5F, -54F, 45.5F));
        g.addOrReplaceChild("right_rear_body_forward_corner", CubeListBuilder.create().texOffs(1411,1051).addBox(-11.5F, -8F, -5.5F, 23F, 16F, 11F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(52.5F, -54F, 45.5F));
        g.addOrReplaceChild("left_bed_side_panel", CubeListBuilder.create().texOffs(1651,1).addBox(-4F, -11.5F, -45F, 8F, 23F, 90F, Set.of(Direction.EAST, Direction.WEST)), PartPose.offset(-60F, -76.5F, 85F));
        g.addOrReplaceChild("right_bed_side_panel", CubeListBuilder.create().texOffs(1849,1).addBox(-4F, -11.5F, -45F, 8F, 23F, 90F, Set.of(Direction.EAST, Direction.WEST)), PartPose.offset(60F, -76.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_00", CubeListBuilder.create().texOffs(1587,1186).addBox(-5.5F, -1.5F, -45F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_01", CubeListBuilder.create().texOffs(1221,370).addBox(-5.5F, -1.5F, -41F, 1F, 3F, 86F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_02", CubeListBuilder.create().texOffs(1599,1186).addBox(-4.5F, -1.5F, -45F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_03", CubeListBuilder.create().texOffs(1397,370).addBox(-4.5F, -1.5F, -41F, 1F, 3F, 86F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_04", CubeListBuilder.create().texOffs(1,1186).addBox(-3.5F, -1.5F, -45F, 8F, 3F, 4F, Set.of(Direction.DOWN)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_05", CubeListBuilder.create().texOffs(841,370).addBox(-3.5F, -1.5F, -41F, 8F, 3F, 86F, Set.of(Direction.DOWN)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_06", CubeListBuilder.create().texOffs(1611,1186).addBox(4.5F, -1.5F, -45F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_bed_top_rail__surface_07", CubeListBuilder.create().texOffs(1573,370).addBox(4.5F, -1.5F, -41F, 1F, 3F, 86F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(-60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_00", CubeListBuilder.create().texOffs(1623,1186).addBox(-5.5F, -1.5F, -45F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_01", CubeListBuilder.create().texOffs(1749,370).addBox(-5.5F, -1.5F, -41F, 1F, 3F, 86F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_02", CubeListBuilder.create().texOffs(27,1186).addBox(-4.5F, -1.5F, -45F, 8F, 3F, 4F, Set.of(Direction.DOWN)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_03", CubeListBuilder.create().texOffs(1031,370).addBox(-4.5F, -1.5F, -41F, 8F, 3F, 86F, Set.of(Direction.DOWN)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_04", CubeListBuilder.create().texOffs(1635,1186).addBox(3.5F, -1.5F, -45F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_05", CubeListBuilder.create().texOffs(1,465).addBox(3.5F, -1.5F, -41F, 1F, 3F, 86F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_06", CubeListBuilder.create().texOffs(1647,1186).addBox(4.5F, -1.5F, -45F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("right_bed_top_rail__surface_07", CubeListBuilder.create().texOffs(177,465).addBox(4.5F, -1.5F, -41F, 1F, 3F, 86F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(60.5F, -89.5F, 85F));
        g.addOrReplaceChild("left_rear_fender_flare", CubeListBuilder.create().texOffs(1745,556).addBox(-3.5F, -3.5F, -33F, 7F, 7F, 66F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-67.5F, -65.5F, 84F));
        g.addOrReplaceChild("right_rear_fender_flare", CubeListBuilder.create().texOffs(1893,556).addBox(-3.5F, -3.5F, -33F, 7F, 7F, 66F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(67.5F, -65.5F, 84F));
        g.addOrReplaceChild("left_bed_wheel_well", CubeListBuilder.create().texOffs(1845,788).addBox(-4.5F, -5F, -24F, 9F, 10F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(-51.5F, -70F, 84F));
        g.addOrReplaceChild("right_bed_wheel_well", CubeListBuilder.create().texOffs(1,858).addBox(-4.5F, -5F, -24F, 9F, 10F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(51.5F, -70F, 84F));
    }
    private static void add_chassis_3(PartDefinition g) {
        g.addOrReplaceChild("bed_front_bulkhead__surface_00", CubeListBuilder.create().texOffs(1481,1051).addBox(-56F, -11.5F, -2F, 1F, 23F, 4F, Set.of(Direction.SOUTH)), PartPose.offset(0F, -76.5F, 42F));
        g.addOrReplaceChild("bed_front_bulkhead__surface_01", CubeListBuilder.create().texOffs(521,1051).addBox(-55F, -11.5F, -2F, 110F, 23F, 4F, Set.of(Direction.DOWN, Direction.SOUTH)), PartPose.offset(0F, -76.5F, 42F));
        g.addOrReplaceChild("bed_front_bulkhead__surface_02", CubeListBuilder.create().texOffs(1493,1051).addBox(55F, -11.5F, -2F, 1F, 23F, 4F, Set.of(Direction.SOUTH)), PartPose.offset(0F, -76.5F, 42F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_00", CubeListBuilder.create().texOffs(633,1195).addBox(-5F, 11F, -2F, 1F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_01", CubeListBuilder.create().texOffs(1947,1051).addBox(-5F, -10F, -2F, 1F, 21F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_02", CubeListBuilder.create().texOffs(1659,1186).addBox(-5F, -13F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_03", CubeListBuilder.create().texOffs(327,1195).addBox(-4F, 11F, -2F, 8F, 2F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_05", CubeListBuilder.create().texOffs(53,1186).addBox(-4F, -13F, -2F, 8F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_06", CubeListBuilder.create().texOffs(645,1195).addBox(4F, 11F, -2F, 1F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_07", CubeListBuilder.create().texOffs(1959,1051).addBox(4F, -10F, -2F, 1F, 21F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("left_rear_bed_pillar__surface_08", CubeListBuilder.create().texOffs(1671,1186).addBox(4F, -13F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_00", CubeListBuilder.create().texOffs(657,1195).addBox(-5F, 11F, -2F, 1F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_01", CubeListBuilder.create().texOffs(1971,1051).addBox(-5F, -10F, -2F, 1F, 21F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_02", CubeListBuilder.create().texOffs(1683,1186).addBox(-5F, -13F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_03", CubeListBuilder.create().texOffs(353,1195).addBox(-4F, 11F, -2F, 8F, 2F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_05", CubeListBuilder.create().texOffs(79,1186).addBox(-4F, -13F, -2F, 8F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_06", CubeListBuilder.create().texOffs(669,1195).addBox(4F, 11F, -2F, 1F, 2F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_07", CubeListBuilder.create().texOffs(1983,1051).addBox(4F, -10F, -2F, 1F, 21F, 4F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("right_rear_bed_pillar__surface_08", CubeListBuilder.create().texOffs(1695,1186).addBox(4F, -13F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -78F, 132F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_00", CubeListBuilder.create().texOffs(33,1209).addBox(-4F, 8.5F, -0.5F, 1F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_01", CubeListBuilder.create().texOffs(1707,1186).addBox(-4F, 2.5F, -0.5F, 1F, 6F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_02", CubeListBuilder.create().texOffs(305,1209).addBox(-4F, 1.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_03", CubeListBuilder.create().texOffs(2043,644).addBox(-4F, -9.5F, -0.5F, 1F, 11F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_04", CubeListBuilder.create().texOffs(311,1209).addBox(-4F, -10.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_05", CubeListBuilder.create().texOffs(1935,1203).addBox(-3F, 8.5F, -0.5F, 6F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_07", CubeListBuilder.create().texOffs(241,1209).addBox(-3F, 1.5F, -0.5F, 6F, 1F, 1F, Set.of(Direction.SOUTH)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_09", CubeListBuilder.create().texOffs(257,1209).addBox(-3F, -10.5F, -0.5F, 6F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_10", CubeListBuilder.create().texOffs(39,1209).addBox(3F, 8.5F, -0.5F, 1F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_11", CubeListBuilder.create().texOffs(1713,1186).addBox(3F, 2.5F, -0.5F, 1F, 6F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_12", CubeListBuilder.create().texOffs(317,1209).addBox(3F, 1.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_13", CubeListBuilder.create().texOffs(2041,918).addBox(3F, -9.5F, -0.5F, 1F, 11F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("left_tail_light_bezel__surface_14", CubeListBuilder.create().texOffs(323,1209).addBox(3F, -10.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_00", CubeListBuilder.create().texOffs(45,1209).addBox(-4F, 8.5F, -0.5F, 1F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_01", CubeListBuilder.create().texOffs(1719,1186).addBox(-4F, 2.5F, -0.5F, 1F, 6F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_02", CubeListBuilder.create().texOffs(329,1209).addBox(-4F, 1.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_03", CubeListBuilder.create().texOffs(2041,1017).addBox(-4F, -9.5F, -0.5F, 1F, 11F, 1F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_04", CubeListBuilder.create().texOffs(335,1209).addBox(-4F, -10.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_05", CubeListBuilder.create().texOffs(1951,1203).addBox(-3F, 8.5F, -0.5F, 6F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_07", CubeListBuilder.create().texOffs(273,1209).addBox(-3F, 1.5F, -0.5F, 6F, 1F, 1F, Set.of(Direction.SOUTH)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_09", CubeListBuilder.create().texOffs(289,1209).addBox(-3F, -10.5F, -0.5F, 6F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_10", CubeListBuilder.create().texOffs(51,1209).addBox(3F, 8.5F, -0.5F, 1F, 2F, 1F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_11", CubeListBuilder.create().texOffs(1725,1186).addBox(3F, 2.5F, -0.5F, 1F, 6F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_12", CubeListBuilder.create().texOffs(341,1209).addBox(3F, 1.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_13", CubeListBuilder.create().texOffs(2037,1051).addBox(3F, -9.5F, -0.5F, 1F, 11F, 1F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("right_tail_light_bezel__surface_14", CubeListBuilder.create().texOffs(347,1209).addBox(3F, -10.5F, -0.5F, 1F, 1F, 1F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -77.5F, 134.5F));
        g.addOrReplaceChild("rear_bumper", CubeListBuilder.create().texOffs(351,1081).addBox(-68F, -4.5F, -6.5F, 136F, 9F, 13F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -41.5F, 132.5F));
        g.addOrReplaceChild("rear_bumper_top_tread", CubeListBuilder.create().texOffs(1699,1139).addBox(-44F, -1F, -4.5F, 88F, 2F, 9F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -47F, 134.5F));
        g.addOrReplaceChild("hitch_receiver__surface_00", CubeListBuilder.create().texOffs(1533,1125).addBox(-5F, -2.5F, -4.5F, 10F, 5F, 7F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -34.5F, 136.5F));
        g.addOrReplaceChild("hitch_receiver__surface_01", CubeListBuilder.create().texOffs(105,1186).addBox(-5F, -2.5F, 2.5F, 10F, 5F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -34.5F, 136.5F));
        g.addOrReplaceChild("left_front_door_seal__surface_00", CubeListBuilder.create().texOffs(2027,918).addBox(-1F, 15.5F, -2F, 2F, 32F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-57F, -101.5F, -47F));
        g.addOrReplaceChild("left_front_door_seal__surface_01", CubeListBuilder.create().texOffs(2029,644).addBox(-1F, -47.5F, -2F, 2F, 63F, 4F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-57F, -101.5F, -47F));
        g.addOrReplaceChild("left_rear_door_seal", CubeListBuilder.create().texOffs(1293,258).addBox(-1F, -47.5F, -1F, 2F, 95F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-57F, -101.5F, 32F));
        g.addOrReplaceChild("left_upper_door_seal__surface_00", CubeListBuilder.create().texOffs(1597,1195).addBox(-1F, -0.5F, -41F, 2F, 1F, 4F, Set.of(Direction.EAST, Direction.WEST)), PartPose.offset(-57F, -149.5F, -8F));
        g.addOrReplaceChild("left_upper_door_seal__surface_01", CubeListBuilder.create().texOffs(1133,556).addBox(-1F, -0.5F, -37F, 2F, 1F, 76F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-57F, -149.5F, -8F));
        g.addOrReplaceChild("left_upper_door_seal__surface_02", CubeListBuilder.create().texOffs(1981,1203).addBox(-1F, -0.5F, 39F, 2F, 1F, 2F, Set.of(Direction.EAST, Direction.WEST)), PartPose.offset(-57F, -149.5F, -8F));
        g.addOrReplaceChild("right_front_door_seal__surface_00", CubeListBuilder.create().texOffs(877,973).addBox(-1F, 15.5F, -2F, 2F, 32F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(57F, -101.5F, -47F));
        g.addOrReplaceChild("right_front_door_seal__surface_01", CubeListBuilder.create().texOffs(1951,717).addBox(-1F, -47.5F, -2F, 2F, 63F, 4F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(57F, -101.5F, -47F));
        g.addOrReplaceChild("right_rear_door_seal", CubeListBuilder.create().texOffs(1303,258).addBox(-1F, -47.5F, -1F, 2F, 95F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(57F, -101.5F, 32F));
        g.addOrReplaceChild("right_upper_door_seal__surface_00", CubeListBuilder.create().texOffs(1611,1195).addBox(-1F, -0.5F, -41F, 2F, 1F, 4F, Set.of(Direction.EAST, Direction.WEST)), PartPose.offset(57F, -149.5F, -8F));
        g.addOrReplaceChild("right_upper_door_seal__surface_01", CubeListBuilder.create().texOffs(1291,556).addBox(-1F, -0.5F, -37F, 2F, 1F, 76F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(57F, -149.5F, -8F));
        g.addOrReplaceChild("right_upper_door_seal__surface_02", CubeListBuilder.create().texOffs(1991,1203).addBox(-1F, -0.5F, 39F, 2F, 1F, 2F, Set.of(Direction.EAST, Direction.WEST)), PartPose.offset(57F, -149.5F, -8F));
    }
    private static void add_interior_0(PartDefinition g) {
        g.addOrReplaceChild("floor_carpet", CubeListBuilder.create().texOffs(1,556).addBox(-57F, -1F, -42F, 114F, 2F, 84F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -1F, -8F));
        g.addOrReplaceChild("dashboard_main", CubeListBuilder.create().texOffs(267,1051).addBox(-55F, -5.5F, -8F, 110F, 11F, 16F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -30.5F, -42F));
        g.addOrReplaceChild("dashboard_top__surface_00", CubeListBuilder.create().texOffs(1461,1081).addBox(-55F, -1F, -7.5F, 47F, 2F, 15F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -37F, -41.5F));
        g.addOrReplaceChild("dashboard_top__surface_01", CubeListBuilder.create().texOffs(599,1106).addBox(-8F, -1F, -7.5F, 16F, 2F, 15F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -37F, -41.5F));
        g.addOrReplaceChild("dashboard_top__surface_02", CubeListBuilder.create().texOffs(713,1106).addBox(8F, -1F, -7.5F, 4F, 2F, 15F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -37F, -41.5F));
        g.addOrReplaceChild("dashboard_top__surface_03", CubeListBuilder.create().texOffs(1713,1081).addBox(12F, -1F, -7.5F, 34F, 2F, 15F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -37F, -41.5F));
        g.addOrReplaceChild("dashboard_top__surface_04", CubeListBuilder.create().texOffs(663,1106).addBox(46F, -1F, -7.5F, 9F, 2F, 15F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -37F, -41.5F));
        g.addOrReplaceChild("driver_cluster__surface_00", CubeListBuilder.create().texOffs(1855,1195).addBox(-17F, 1.5F, -1F, 15F, 2F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_01", CubeListBuilder.create().texOffs(1691,1203).addBox(-17F, 0.5F, -1F, 15F, 1F, 2F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_02", CubeListBuilder.create().texOffs(165,1195).addBox(-17F, -3.5F, -1F, 15F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_03", CubeListBuilder.create().texOffs(1145,1203).addBox(-2F, 1.5F, -1F, 4F, 2F, 2F, Set.of(Direction.UP)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_04", CubeListBuilder.create().texOffs(1967,1203).addBox(-2F, 0.5F, -1F, 4F, 1F, 2F, Set.of(Direction.NORTH)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_05", CubeListBuilder.create().texOffs(563,1195).addBox(-2F, -3.5F, -1F, 4F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_06", CubeListBuilder.create().texOffs(1891,1195).addBox(2F, 1.5F, -1F, 15F, 2F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_07", CubeListBuilder.create().texOffs(1727,1203).addBox(2F, 0.5F, -1F, 15F, 1F, 2F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("driver_cluster__surface_08", CubeListBuilder.create().texOffs(201,1195).addBox(2F, -3.5F, -1F, 15F, 4F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(-29F, -39.5F, -33F));
        g.addOrReplaceChild("central_infotainment__surface_00", CubeListBuilder.create().texOffs(1747,1176).addBox(-8F, -0.5F, -1F, 16F, 5F, 2F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -35.5F, -33F));
        g.addOrReplaceChild("central_infotainment__surface_01", CubeListBuilder.create().texOffs(1779,1195).addBox(-8F, -2.5F, -1F, 16F, 2F, 2F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -35.5F, -33F));
        g.addOrReplaceChild("central_infotainment__surface_02", CubeListBuilder.create().texOffs(1817,1195).addBox(-8F, -4.5F, -1F, 16F, 2F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -35.5F, -33F));
        g.addOrReplaceChild("passenger_glovebox", CubeListBuilder.create().texOffs(1879,1152).addBox(-16F, -4F, -0.5F, 32F, 8F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(31F, -30F, -33.5F));
        g.addOrReplaceChild("center_console__surface_00", CubeListBuilder.create().texOffs(1,1051).addBox(-5F, -8F, -27F, 4F, 16F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_01", CubeListBuilder.create().texOffs(1433,1081).addBox(-5F, -8F, -15F, 4F, 16F, 2F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_02", CubeListBuilder.create().texOffs(1069,973).addBox(-5F, -8F, -13F, 4F, 16F, 18F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_03", CubeListBuilder.create().texOffs(405,973).addBox(-5F, -8F, 5F, 4F, 16F, 22F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_04", CubeListBuilder.create().texOffs(189,1051).addBox(-1F, -8F, -27F, 2F, 16F, 12F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_06", CubeListBuilder.create().texOffs(1161,973).addBox(-1F, -8F, -13F, 2F, 16F, 18F, Set.of(Direction.DOWN)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_07", CubeListBuilder.create().texOffs(513,973).addBox(-1F, -8F, 5F, 2F, 16F, 22F, Set.of(Direction.SOUTH)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_08", CubeListBuilder.create().texOffs(35,1051).addBox(1F, -8F, -27F, 4F, 16F, 12F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_09", CubeListBuilder.create().texOffs(1447,1081).addBox(1F, -8F, -15F, 4F, 16F, 2F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_10", CubeListBuilder.create().texOffs(1115,973).addBox(1F, -8F, -13F, 4F, 16F, 18F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("center_console__surface_11", CubeListBuilder.create().texOffs(459,973).addBox(1F, -8F, 5F, 4F, 16F, 22F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -10F, 0F));
        g.addOrReplaceChild("console_padded_armrest", CubeListBuilder.create().texOffs(1797,1051).addBox(-5F, -1.5F, -11F, 10F, 3F, 22F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -19.5F, 16F));
        g.addOrReplaceChild("gear_lever", CubeListBuilder.create().texOffs(2035,1152).addBox(-1F, -3.5F, -1F, 2F, 7F, 2F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -21.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_00", CubeListBuilder.create().texOffs(1625,1195).addBox(-3F, -1.5F, -3F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_01", CubeListBuilder.create().texOffs(1635,1195).addBox(-3F, -1.5F, -1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_02", CubeListBuilder.create().texOffs(1645,1195).addBox(-3F, -1.5F, 1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_03", CubeListBuilder.create().texOffs(1655,1195).addBox(-1F, -1.5F, -3F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_04", CubeListBuilder.create().texOffs(1665,1195).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, Set.of(Direction.DOWN)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_05", CubeListBuilder.create().texOffs(1675,1195).addBox(-1F, -1.5F, 1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_06", CubeListBuilder.create().texOffs(1685,1195).addBox(1F, -1.5F, -3F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_07", CubeListBuilder.create().texOffs(1695,1195).addBox(1F, -1.5F, -1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("gear_knob__surface_08", CubeListBuilder.create().texOffs(1705,1195).addBox(1F, -1.5F, 1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -26.5F, -14F));
        g.addOrReplaceChild("steering_column__surface_00", CubeListBuilder.create().texOffs(1005,1203).addBox(-2F, 1F, -1.5F, 4F, 1F, 3F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-29F, -37F, -30.5F));
        g.addOrReplaceChild("steering_column__surface_01", CubeListBuilder.create().texOffs(503,1195).addBox(-2F, -2F, -1.5F, 4F, 3F, 3F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-29F, -37F, -30.5F));
        g.addOrReplaceChild("pedal_0", CubeListBuilder.create().texOffs(1341,1195).addBox(-3F, -1.5F, -1F, 6F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-34F, -10.5F, -43F));
        g.addOrReplaceChild("pedal_1", CubeListBuilder.create().texOffs(1359,1195).addBox(-3F, -1.5F, -1F, 6F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-21F, -10.5F, -43F));
        g.addOrReplaceChild("ceiling_switch_console", CubeListBuilder.create().texOffs(1587,1081).addBox(-24F, -1.5F, -7F, 48F, 3F, 14F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -100.5F, -34F));
        g.addOrReplaceChild("switch_1_socket", CubeListBuilder.create().texOffs(1907,1165).addBox(-3F, -1F, -3F, 6F, 2F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-18F, -98F, -33F));
        g.addOrReplaceChild("switch_2_socket", CubeListBuilder.create().texOffs(1933,1165).addBox(-3F, -1F, -3F, 6F, 2F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-6F, -98F, -33F));
        g.addOrReplaceChild("switch_3_socket", CubeListBuilder.create().texOffs(1959,1165).addBox(-3F, -1F, -3F, 6F, 2F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6F, -98F, -33F));
        g.addOrReplaceChild("switch_4_socket", CubeListBuilder.create().texOffs(1985,1165).addBox(-3F, -1F, -3F, 6F, 2F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(18F, -98F, -33F));
        g.addOrReplaceChild("ignition_socket", CubeListBuilder.create().texOffs(100,1250).addBox(-3F, -3F, -1F, 6F, 6F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-13F, -31F, -34F));
        g.addOrReplaceChild("ignition_bezel", CubeListBuilder.create().texOffs(132,1250).addBox(-2F, -2F, -1.5F, 4F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-13F, -31F, -32.5F));
    }
    private static void add_fixed_glass_0(PartDefinition g) {
        g.addOrReplaceChild("rear_window_glass", CubeListBuilder.create().texOffs(117,858).addBox(-55F, -27.5F, -1F, 110F, 55F, 2F, Set.of(Direction.NORTH)), PartPose.offset(0F, -118.5F, 37F));
    }
    private static void add_left_door_0(PartDefinition g) {
        g.addOrReplaceChild("left_door_skin", CubeListBuilder.create().texOffs(1,258).addBox(-2.5F, -15.5F, -39.5F, 5F, 31F, 79F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -15.5F, 39.5F));
        g.addOrReplaceChild("left_door_inner_card", CubeListBuilder.create().texOffs(1633,258).addBox(-1F, -11.5F, -33.5F, 2F, 23F, 67F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(6F, -16.5F, 41.5F));
        g.addOrReplaceChild("left_door_lower_moulding", CubeListBuilder.create().texOffs(829,556).addBox(-1F, -2.5F, -36.5F, 2F, 5F, 73F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-1F, -3.5F, 39.5F));
        g.addOrReplaceChild("left_door_front_frame__surface_00", CubeListBuilder.create().texOffs(1547,1186).addBox(-2.5F, 24.5F, -2.5F, 5F, 6F, 1F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("left_door_front_frame__surface_01", CubeListBuilder.create().texOffs(1193,1152).addBox(-2.5F, 24.5F, -1.5F, 5F, 6F, 4F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("left_door_front_frame__surface_02", CubeListBuilder.create().texOffs(1117,1203).addBox(-2.5F, 21.5F, -2.5F, 5F, 3F, 1F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("left_door_front_frame__surface_03", CubeListBuilder.create().texOffs(1019,1186).addBox(-2.5F, 21.5F, -1.5F, 5F, 3F, 4F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("left_door_front_frame__surface_04", CubeListBuilder.create().texOffs(2031,788).addBox(-2.5F, -30.5F, -2.5F, 5F, 52F, 1F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("left_door_front_frame__surface_05", CubeListBuilder.create().texOffs(2007,370).addBox(-2.5F, -30.5F, -1.5F, 5F, 52F, 4F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("left_door_back_frame", CubeListBuilder.create().texOffs(1965,717).addBox(-2.5F, -30.5F, -2.5F, 5F, 61F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -61.5F, 76.5F));
        g.addOrReplaceChild("left_door_top_frame__surface_00", CubeListBuilder.create().texOffs(931,1186).addBox(-2.5F, -1F, -39.5F, 5F, 2F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -93F, 39.5F));
        g.addOrReplaceChild("left_door_top_frame__surface_01", CubeListBuilder.create().texOffs(1,644).addBox(-2.5F, -1F, -34.5F, 5F, 2F, 69F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -93F, 39.5F));
        g.addOrReplaceChild("left_door_top_frame__surface_02", CubeListBuilder.create().texOffs(953,1186).addBox(-2.5F, -1F, 34.5F, 5F, 2F, 5F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(2.5F, -93F, 39.5F));
        g.addOrReplaceChild("left_outside_handle", CubeListBuilder.create().texOffs(1633,1125).addBox(-1F, -1.5F, -4.5F, 2F, 3F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-1F, -25.5F, 69.5F));
        g.addOrReplaceChild("left_inside_handle", CubeListBuilder.create().texOffs(2027,1139).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(8F, -25.5F, 67F));
        g.addOrReplaceChild("left_inside_armrest", CubeListBuilder.create().texOffs(1723,918).addBox(-1F, -1.5F, -20F, 2F, 3F, 40F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(8F, -15.5F, 41F));
        g.addOrReplaceChild("left_mirror_arm", CubeListBuilder.create().texOffs(1819,1176).addBox(-5.5F, -1.5F, -2F, 11F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(-5.5F, -38.5F, 3F));
        g.addOrReplaceChild("left_mirror_housing", CubeListBuilder.create().texOffs(867,1081).addBox(-4F, -4.5F, -6F, 8F, 9F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-15F, -39.5F, 6F));
        g.addOrReplaceChild("left_mirror_glass", CubeListBuilder.create().texOffs(471,1195).addBox(-3F, -2.5F, -0.5F, 6F, 5F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-15F, -39.5F, 12.5F));
    }
    private static void add_right_door_0(PartDefinition g) {
        g.addOrReplaceChild("right_door_skin", CubeListBuilder.create().texOffs(171,258).addBox(-2.5F, -15.5F, -39.5F, 5F, 31F, 79F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -15.5F, 39.5F));
        g.addOrReplaceChild("right_door_inner_card", CubeListBuilder.create().texOffs(1773,258).addBox(-1F, -11.5F, -33.5F, 2F, 23F, 67F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-6F, -16.5F, 41.5F));
        g.addOrReplaceChild("right_door_lower_moulding", CubeListBuilder.create().texOffs(981,556).addBox(-1F, -2.5F, -36.5F, 2F, 5F, 73F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(1F, -3.5F, 39.5F));
        g.addOrReplaceChild("right_door_front_frame__surface_00", CubeListBuilder.create().texOffs(1561,1186).addBox(-2.5F, 24.5F, -2.5F, 5F, 6F, 1F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("right_door_front_frame__surface_01", CubeListBuilder.create().texOffs(1213,1152).addBox(-2.5F, 24.5F, -1.5F, 5F, 6F, 4F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("right_door_front_frame__surface_02", CubeListBuilder.create().texOffs(1131,1203).addBox(-2.5F, 21.5F, -2.5F, 5F, 3F, 1F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("right_door_front_frame__surface_03", CubeListBuilder.create().texOffs(1039,1186).addBox(-2.5F, 21.5F, -1.5F, 5F, 3F, 4F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(-2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("right_door_front_frame__surface_04", CubeListBuilder.create().texOffs(53,918).addBox(-2.5F, -30.5F, -2.5F, 5F, 52F, 1F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("right_door_front_frame__surface_05", CubeListBuilder.create().texOffs(2027,370).addBox(-2.5F, -30.5F, -1.5F, 5F, 52F, 4F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -61.5F, 2.5F));
        g.addOrReplaceChild("right_door_back_frame", CubeListBuilder.create().texOffs(1987,717).addBox(-2.5F, -30.5F, -2.5F, 5F, 61F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -61.5F, 76.5F));
        g.addOrReplaceChild("right_door_top_frame__surface_00", CubeListBuilder.create().texOffs(975,1186).addBox(-2.5F, -1F, -39.5F, 5F, 2F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -93F, 39.5F));
        g.addOrReplaceChild("right_door_top_frame__surface_01", CubeListBuilder.create().texOffs(151,644).addBox(-2.5F, -1F, -34.5F, 5F, 2F, 69F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -93F, 39.5F));
        g.addOrReplaceChild("right_door_top_frame__surface_02", CubeListBuilder.create().texOffs(997,1186).addBox(-2.5F, -1F, 34.5F, 5F, 2F, 5F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-2.5F, -93F, 39.5F));
        g.addOrReplaceChild("right_outside_handle", CubeListBuilder.create().texOffs(1657,1125).addBox(-1F, -1.5F, -4.5F, 2F, 3F, 9F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(1F, -25.5F, 69.5F));
        g.addOrReplaceChild("right_inside_handle", CubeListBuilder.create().texOffs(159,1152).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-8F, -25.5F, 67F));
        g.addOrReplaceChild("right_inside_armrest", CubeListBuilder.create().texOffs(1809,918).addBox(-1F, -1.5F, -20F, 2F, 3F, 40F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-8F, -15.5F, 41F));
        g.addOrReplaceChild("right_mirror_arm", CubeListBuilder.create().texOffs(1851,1176).addBox(-5.5F, -1.5F, -2F, 11F, 3F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(5.5F, -38.5F, 3F));
        g.addOrReplaceChild("right_mirror_housing", CubeListBuilder.create().texOffs(909,1081).addBox(-4F, -4.5F, -6F, 8F, 9F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(15F, -39.5F, 6F));
        g.addOrReplaceChild("right_mirror_glass", CubeListBuilder.create().texOffs(487,1195).addBox(-3F, -2.5F, -0.5F, 6F, 5F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(15F, -39.5F, 12.5F));
    }
    private static void add_left_door_glass_0(PartDefinition g) {
        g.addOrReplaceChild("left_window", CubeListBuilder.create().texOffs(1363,1).addBox(-1F, -30.5F, -34.5F, 2F, 61F, 69F, Set.of(Direction.WEST)), PartPose.offset(3F, -61.5F, 39.5F));
    }
    private static void add_right_door_glass_0(PartDefinition g) {
        g.addOrReplaceChild("right_window", CubeListBuilder.create().texOffs(1507,1).addBox(-1F, -30.5F, -34.5F, 2F, 61F, 69F, Set.of(Direction.EAST)), PartPose.offset(-3F, -61.5F, 39.5F));
    }
    private static void add_tailgate_0(PartDefinition g) {
        g.addOrReplaceChild("tailgate_main", CubeListBuilder.create().texOffs(751,1051).addBox(-54F, -11.5F, -2F, 108F, 23F, 4F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -11.5F, -2F));
        g.addOrReplaceChild("tailgate_top_cap", CubeListBuilder.create().texOffs(305,1176).addBox(-54F, -1.5F, -2F, 108F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24.5F, -2F));
        g.addOrReplaceChild("tailgate_handle", CubeListBuilder.create().texOffs(1147,1195).addBox(-8F, -1.5F, -1F, 16F, 3F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -15.5F, 1F));
        g.addOrReplaceChild("tailgate_number_plate", CubeListBuilder.create().texOffs(1363,1176).addBox(-12F, -3F, -0.5F, 24F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7F, 0.5F));
    }
    private static void add_headlights_0(PartDefinition g) {
        g.addOrReplaceChild("left_headlamp_lens", CubeListBuilder.create().texOffs(1113,1152).addBox(-8.5F, -4F, -1F, 17F, 8F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-54.5F, -73F, -134F));
        g.addOrReplaceChild("right_headlamp_lens", CubeListBuilder.create().texOffs(1153,1152).addBox(-8.5F, -4F, -1F, 17F, 8F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(54.5F, -73F, -134F));
        g.addOrReplaceChild("left_front_amber_marker", CubeListBuilder.create().texOffs(1377,1195).addBox(-2.5F, -1.5F, -1F, 5F, 3F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-62.5F, -65.5F, -132F));
        g.addOrReplaceChild("right_front_amber_marker", CubeListBuilder.create().texOffs(1393,1195).addBox(-2.5F, -1.5F, -1F, 5F, 3F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(62.5F, -65.5F, -132F));
    }
    private static void add_taillights_0(PartDefinition g) {
        g.addOrReplaceChild("left_tail_light_red", CubeListBuilder.create().texOffs(1809,1125).addBox(-3F, -5.5F, -0.5F, 6F, 11F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-60F, -81.5F, 135.5F));
        g.addOrReplaceChild("right_tail_light_red", CubeListBuilder.create().texOffs(1825,1125).addBox(-3F, -5.5F, -0.5F, 6F, 11F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(60F, -81.5F, 135.5F));
    }
    private static void add_reverse_lights_0(PartDefinition g) {
        g.addOrReplaceChild("left_tail_light_reverse", CubeListBuilder.create().texOffs(1119,1186).addBox(-3F, -3F, -0.5F, 6F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-60F, -72F, 135.5F));
        g.addOrReplaceChild("right_tail_light_reverse", CubeListBuilder.create().texOffs(1135,1186).addBox(-3F, -3F, -0.5F, 6F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(60F, -72F, 135.5F));
    }
    private static void add_cargo_1_0(PartDefinition g) {
        g.addOrReplaceChild("olive_kit_body", CubeListBuilder.create().texOffs(67,918).addBox(-20F, -9F, -16F, 40F, 18F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -74F, 63F));
        g.addOrReplaceChild("olive_kit_lid", CubeListBuilder.create().texOffs(723,973).addBox(-21F, -1.5F, -17F, 42F, 3F, 34F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -84.5F, 63F));
        g.addOrReplaceChild("olive_kit_latch_0", CubeListBuilder.create().texOffs(681,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-39.5F, -80.5F, 46.5F));
        g.addOrReplaceChild("olive_kit_latch_1", CubeListBuilder.create().texOffs(691,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-10.5F, -80.5F, 46.5F));
        g.addOrReplaceChild("olive_kit_handle", CubeListBuilder.create().texOffs(1763,1203).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -76F, 79.5F));
        g.addOrReplaceChild("charcoal_case_body", CubeListBuilder.create().texOffs(1843,858).addBox(-21.5F, -10.5F, -16F, 43F, 21F, 32F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21.5F, -75.5F, 63F));
        g.addOrReplaceChild("charcoal_case_lid", CubeListBuilder.create().texOffs(563,973).addBox(-22.5F, -1.5F, -17F, 45F, 3F, 34F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21.5F, -87.5F, 63F));
        g.addOrReplaceChild("charcoal_case_latch_0", CubeListBuilder.create().texOffs(701,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(5.5F, -83.5F, 46.5F));
        g.addOrReplaceChild("charcoal_case_latch_1", CubeListBuilder.create().texOffs(711,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(37.5F, -83.5F, 46.5F));
        g.addOrReplaceChild("charcoal_case_handle", CubeListBuilder.create().texOffs(1787,1203).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21F, -79F, 79.5F));
    }
    private static void add_cargo_2_0(PartDefinition g) {
        g.addOrReplaceChild("gray_supplies_body", CubeListBuilder.create().texOffs(343,858).addBox(-20F, -10F, -18F, 40F, 20F, 36F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -75F, 102F));
        g.addOrReplaceChild("gray_supplies_lid", CubeListBuilder.create().texOffs(243,973).addBox(-21F, -1.5F, -19F, 42F, 3F, 38F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -86.5F, 102F));
        g.addOrReplaceChild("gray_supplies_latch_0", CubeListBuilder.create().texOffs(721,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-39.5F, -82.5F, 83.5F));
        g.addOrReplaceChild("gray_supplies_latch_1", CubeListBuilder.create().texOffs(731,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-10.5F, -82.5F, 83.5F));
        g.addOrReplaceChild("gray_supplies_handle", CubeListBuilder.create().texOffs(1811,1203).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -78F, 120.5F));
        g.addOrReplaceChild("tan_supply_case_body", CubeListBuilder.create().texOffs(1895,918).addBox(-21.5F, -8.5F, -11F, 43F, 17F, 22F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21.5F, -73.5F, 95F));
        g.addOrReplaceChild("tan_supply_case_lid", CubeListBuilder.create().texOffs(977,1051).addBox(-22.5F, -1.5F, -12F, 45F, 3F, 24F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21.5F, -83.5F, 95F));
        g.addOrReplaceChild("tan_supply_case_latch_0", CubeListBuilder.create().texOffs(741,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(5.5F, -79.5F, 83.5F));
        g.addOrReplaceChild("tan_supply_case_latch_1", CubeListBuilder.create().texOffs(751,1195).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(37.5F, -79.5F, 83.5F));
        g.addOrReplaceChild("tan_supply_case_handle", CubeListBuilder.create().texOffs(1835,1203).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21F, -75F, 106.5F));
    }
    private static void add_cargo_3_0(PartDefinition g) {
        g.addOrReplaceChild("upper_duffel__surface_00", CubeListBuilder.create().texOffs(1229,1081).addBox(-18F, -7F, -13F, 36F, 14F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -93F, 63F));
        g.addOrReplaceChild("upper_duffel__surface_01", CubeListBuilder.create().texOffs(1813,1081).addBox(-18F, -7F, -9F, 36F, 14F, 3F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -93F, 63F));
        g.addOrReplaceChild("upper_duffel__surface_02", CubeListBuilder.create().texOffs(1241,1051).addBox(-18F, -7F, -6F, 36F, 14F, 13F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -93F, 63F));
        g.addOrReplaceChild("upper_duffel__surface_03", CubeListBuilder.create().texOffs(1893,1081).addBox(-18F, -7F, 7F, 36F, 14F, 3F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -93F, 63F));
        g.addOrReplaceChild("upper_duffel__surface_04", CubeListBuilder.create().texOffs(1,1106).addBox(-18F, -7F, 10F, 36F, 14F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -93F, 63F));
        g.addOrReplaceChild("duffel_strap_0", CubeListBuilder.create().texOffs(761,1195).addBox(-18F, -1F, -1.5F, 36F, 2F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -101F, 55.5F));
        g.addOrReplaceChild("duffel_strap_1", CubeListBuilder.create().texOffs(841,1195).addBox(-18F, -1F, -1.5F, 36F, 2F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-25F, -101F, 71.5F));
        g.addOrReplaceChild("stack_toolbox", CubeListBuilder.create().texOffs(891,973).addBox(-17F, -6F, -11.5F, 34F, 12F, 23F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21F, -95F, 63.5F));
        g.addOrReplaceChild("stack_toolbox_lid", CubeListBuilder.create().texOffs(1117,1051).addBox(-18F, -1F, -12.5F, 36F, 2F, 25F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21F, -102F, 63.5F));
        g.addOrReplaceChild("stack_toolbox_handle", CubeListBuilder.create().texOffs(1883,1176).addBox(-5F, -1F, -2.5F, 10F, 2F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21F, -104F, 62.5F));
        g.addOrReplaceChild("red_supply_can", CubeListBuilder.create().texOffs(1007,973).addBox(-8.5F, -11F, -6.5F, 17F, 22F, 13F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(12.5F, -76F, 116.5F));
        g.addOrReplaceChild("can_handle_left", CubeListBuilder.create().texOffs(273,1176).addBox(-1F, -1.5F, -2.5F, 2F, 3F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6F, -88.5F, 116.5F));
        g.addOrReplaceChild("can_handle_right", CubeListBuilder.create().texOffs(289,1176).addBox(-1F, -1.5F, -2.5F, 2F, 3F, 5F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(19F, -88.5F, 116.5F));
        g.addOrReplaceChild("can_handle_top__surface_00", CubeListBuilder.create().texOffs(1151,1186).addBox(-7.5F, -1F, -2.5F, 2F, 2F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(12.5F, -91F, 116.5F));
        g.addOrReplaceChild("can_handle_top__surface_01", CubeListBuilder.create().texOffs(1785,1176).addBox(-5.5F, -1F, -2.5F, 11F, 2F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(12.5F, -91F, 116.5F));
        g.addOrReplaceChild("can_handle_top__surface_02", CubeListBuilder.create().texOffs(1167,1186).addBox(5.5F, -1F, -2.5F, 2F, 2F, 5F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12.5F, -91F, 116.5F));
        g.addOrReplaceChild("can_cap", CubeListBuilder.create().texOffs(519,1195).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(19F, -88.5F, 111.5F));
    }
    private static void add_front_left_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("front_left_wheel_tire_band_0", CubeListBuilder.create().texOffs(1973,1081).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 27.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_1", CubeListBuilder.create().texOffs(1203,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_2", CubeListBuilder.create().texOffs(715,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 19.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_3", CubeListBuilder.create().texOffs(497,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_4", CubeListBuilder.create().texOffs(361,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_5", CubeListBuilder.create().texOffs(577,717).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_6", CubeListBuilder.create().texOffs(515,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -8F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_7", CubeListBuilder.create().texOffs(639,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_8", CubeListBuilder.create().texOffs(841,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -19.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_9", CubeListBuilder.create().texOffs(1305,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("front_left_wheel_tire_band_10", CubeListBuilder.create().texOffs(81,1106).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -27.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_nose0", CubeListBuilder.create().texOffs(1183,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, -29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_back0", CubeListBuilder.create().texOffs(1197,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, 29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_bottom0", CubeListBuilder.create().texOffs(131,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_top0", CubeListBuilder.create().texOffs(155,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, -29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_nose1", CubeListBuilder.create().texOffs(1211,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, -29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_back1", CubeListBuilder.create().texOffs(1225,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, 29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_bottom1", CubeListBuilder.create().texOffs(179,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_top1", CubeListBuilder.create().texOffs(203,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, -29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_nose2", CubeListBuilder.create().texOffs(1239,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, -29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_back2", CubeListBuilder.create().texOffs(1253,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, 29.5F));
        g.addOrReplaceChild("front_left_wheel_lug_bottom2", CubeListBuilder.create().texOffs(227,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_lug_top2", CubeListBuilder.create().texOffs(251,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, -29.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_band_0", CubeListBuilder.create().texOffs(1995,1051).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 13.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_band_1", CubeListBuilder.create().texOffs(1961,788).addBox(-1F, -11F, -16F, 2F, 22F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 0F, 0F));
        g.addOrReplaceChild("front_left_wheel_rim_band_2", CubeListBuilder.create().texOffs(1,1081).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -13.5F, 0F));
        g.addOrReplaceChild("front_left_wheel_hub", CubeListBuilder.create().texOffs(951,1081).addBox(-1F, -5F, -5F, 2F, 10F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-14F, 0F, 0F));
    }
    private static void add_front_right_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("front_right_wheel_tire_band_0", CubeListBuilder.create().texOffs(155,1106).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 27.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_1", CubeListBuilder.create().texOffs(1407,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_2", CubeListBuilder.create().texOffs(967,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 19.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_3", CubeListBuilder.create().texOffs(781,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_4", CubeListBuilder.create().texOffs(669,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_5", CubeListBuilder.create().texOffs(739,717).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_6", CubeListBuilder.create().texOffs(823,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -8F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_7", CubeListBuilder.create().texOffs(923,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_8", CubeListBuilder.create().texOffs(1093,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -19.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_9", CubeListBuilder.create().texOffs(1509,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("front_right_wheel_tire_band_10", CubeListBuilder.create().texOffs(229,1106).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -27.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_nose0", CubeListBuilder.create().texOffs(1267,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, -29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_back0", CubeListBuilder.create().texOffs(1281,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, 29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_bottom0", CubeListBuilder.create().texOffs(275,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_top0", CubeListBuilder.create().texOffs(299,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, -29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_nose1", CubeListBuilder.create().texOffs(1295,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, -29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_back1", CubeListBuilder.create().texOffs(1309,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, 29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_bottom1", CubeListBuilder.create().texOffs(323,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_top1", CubeListBuilder.create().texOffs(347,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, -29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_nose2", CubeListBuilder.create().texOffs(1323,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, -29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_back2", CubeListBuilder.create().texOffs(1337,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, 29.5F));
        g.addOrReplaceChild("front_right_wheel_lug_bottom2", CubeListBuilder.create().texOffs(371,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_lug_top2", CubeListBuilder.create().texOffs(395,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, -29.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_band_0", CubeListBuilder.create().texOffs(43,1081).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 13.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_band_1", CubeListBuilder.create().texOffs(1633,858).addBox(-1F, -11F, -16F, 2F, 22F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 0F, 0F));
        g.addOrReplaceChild("front_right_wheel_rim_band_2", CubeListBuilder.create().texOffs(85,1081).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -13.5F, 0F));
        g.addOrReplaceChild("front_right_wheel_hub", CubeListBuilder.create().texOffs(977,1081).addBox(-1F, -5F, -5F, 2F, 10F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(14F, 0F, 0F));
    }
    private static void add_rear_left_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("rear_left_wheel_tire_band_0", CubeListBuilder.create().texOffs(303,1106).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 27.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_1", CubeListBuilder.create().texOffs(1611,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_2", CubeListBuilder.create().texOffs(1219,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 19.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_3", CubeListBuilder.create().texOffs(1065,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_4", CubeListBuilder.create().texOffs(977,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_5", CubeListBuilder.create().texOffs(901,717).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_6", CubeListBuilder.create().texOffs(1131,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -8F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_7", CubeListBuilder.create().texOffs(1207,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_8", CubeListBuilder.create().texOffs(1345,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -19.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_9", CubeListBuilder.create().texOffs(1713,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("rear_left_wheel_tire_band_10", CubeListBuilder.create().texOffs(377,1106).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -27.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_nose0", CubeListBuilder.create().texOffs(1351,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, -29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_back0", CubeListBuilder.create().texOffs(1365,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, 29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_bottom0", CubeListBuilder.create().texOffs(419,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_top0", CubeListBuilder.create().texOffs(443,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, -29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_nose1", CubeListBuilder.create().texOffs(1379,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, -29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_back1", CubeListBuilder.create().texOffs(1393,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, 29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_bottom1", CubeListBuilder.create().texOffs(467,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_top1", CubeListBuilder.create().texOffs(491,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, -29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_nose2", CubeListBuilder.create().texOffs(1407,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, -29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_back2", CubeListBuilder.create().texOffs(1421,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, 29.5F));
        g.addOrReplaceChild("rear_left_wheel_lug_bottom2", CubeListBuilder.create().texOffs(515,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_lug_top2", CubeListBuilder.create().texOffs(539,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, -29.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_band_0", CubeListBuilder.create().texOffs(127,1081).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 13.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_band_1", CubeListBuilder.create().texOffs(1703,858).addBox(-1F, -11F, -16F, 2F, 22F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, 0F, 0F));
        g.addOrReplaceChild("rear_left_wheel_rim_band_2", CubeListBuilder.create().texOffs(169,1081).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-12F, -13.5F, 0F));
        g.addOrReplaceChild("rear_left_wheel_hub", CubeListBuilder.create().texOffs(1003,1081).addBox(-1F, -5F, -5F, 2F, 10F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(-14F, 0F, 0F));
    }
    private static void add_rear_right_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("rear_right_wheel_tire_band_0", CubeListBuilder.create().texOffs(451,1106).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 27.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_1", CubeListBuilder.create().texOffs(1815,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 24F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_2", CubeListBuilder.create().texOffs(1471,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 19.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_3", CubeListBuilder.create().texOffs(1349,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 14F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_4", CubeListBuilder.create().texOffs(1285,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_5", CubeListBuilder.create().texOffs(1063,717).addBox(-11F, -5F, -29F, 22F, 10F, 58F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_6", CubeListBuilder.create().texOffs(1439,788).addBox(-11F, -3F, -27F, 22F, 6F, 54F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -8F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_7", CubeListBuilder.create().texOffs(1491,858).addBox(-11F, -3F, -24F, 22F, 6F, 48F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_8", CubeListBuilder.create().texOffs(1597,918).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -19.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_9", CubeListBuilder.create().texOffs(1917,973).addBox(-11F, -2F, -14F, 22F, 4F, 28F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -24F, 0F));
        g.addOrReplaceChild("rear_right_wheel_tire_band_10", CubeListBuilder.create().texOffs(525,1106).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -27.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_nose0", CubeListBuilder.create().texOffs(1435,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, -29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_back0", CubeListBuilder.create().texOffs(1449,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 0F, 29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_bottom0", CubeListBuilder.create().texOffs(563,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, 29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_top0", CubeListBuilder.create().texOffs(587,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-7.5F, -29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_nose1", CubeListBuilder.create().texOffs(1463,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, -29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_back1", CubeListBuilder.create().texOffs(1477,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 0F, 29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_bottom1", CubeListBuilder.create().texOffs(611,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, 29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_top1", CubeListBuilder.create().texOffs(635,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-0.5F, -29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_nose2", CubeListBuilder.create().texOffs(1491,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, -29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_back2", CubeListBuilder.create().texOffs(1505,1186).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 0F, 29.5F));
        g.addOrReplaceChild("rear_right_wheel_lug_bottom2", CubeListBuilder.create().texOffs(659,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, 29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_lug_top2", CubeListBuilder.create().texOffs(683,1186).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(7.5F, -29.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_band_0", CubeListBuilder.create().texOffs(211,1081).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 13.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_band_1", CubeListBuilder.create().texOffs(1773,858).addBox(-1F, -11F, -16F, 2F, 22F, 32F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, 0F, 0F));
        g.addOrReplaceChild("rear_right_wheel_rim_band_2", CubeListBuilder.create().texOffs(253,1081).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(12F, -13.5F, 0F));
        g.addOrReplaceChild("rear_right_wheel_hub", CubeListBuilder.create().texOffs(1029,1081).addBox(-1F, -5F, -5F, 2F, 10F, 10F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(14F, 0F, 0F));
    }
    private static void add_driver_seat_0(PartDefinition g) {
        g.addOrReplaceChild("driver_seat_rail_0", CubeListBuilder.create().texOffs(1,1017).addBox(-3F, -4F, -12F, 6F, 8F, 24F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-13F, 14F, -1.5F));
        g.addOrReplaceChild("driver_seat_rail_1", CubeListBuilder.create().texOffs(63,1017).addBox(-3F, -4F, -12F, 6F, 8F, 24F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(13F, 14F, -1.5F));
        g.addOrReplaceChild("driver_seat_base__surface_00", CubeListBuilder.create().texOffs(1409,1195).addBox(-22F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_01", CubeListBuilder.create().texOffs(1725,1017).addBox(-22F, -2F, -13.5F, 6F, 4F, 24F, Set.of(Direction.UP, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_02", CubeListBuilder.create().texOffs(97,1176).addBox(-22F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_03", CubeListBuilder.create().texOffs(1425,1195).addBox(-16F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_05", CubeListBuilder.create().texOffs(119,1176).addBox(-16F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_06", CubeListBuilder.create().texOffs(975,1195).addBox(-10F, -2F, -14.5F, 20F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_07", CubeListBuilder.create().texOffs(1545,1017).addBox(-10F, -2F, -13.5F, 20F, 4F, 24F, Set.of(Direction.UP)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_08", CubeListBuilder.create().texOffs(1807,1165).addBox(-10F, -2F, 10.5F, 20F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_09", CubeListBuilder.create().texOffs(1441,1195).addBox(10F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_11", CubeListBuilder.create().texOffs(141,1176).addBox(10F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_12", CubeListBuilder.create().texOffs(1457,1195).addBox(16F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_13", CubeListBuilder.create().texOffs(1787,1017).addBox(16F, -2F, -13.5F, 6F, 4F, 24F, Set.of(Direction.UP, Direction.EAST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_base__surface_14", CubeListBuilder.create().texOffs(163,1176).addBox(16F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_00", CubeListBuilder.create().texOffs(1545,1051).addBox(-22F, -3F, -14.5F, 43F, 6F, 19F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_01", CubeListBuilder.create().texOffs(741,1152).addBox(-22F, -3F, 4.5F, 43F, 6F, 4F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_02", CubeListBuilder.create().texOffs(1129,1176).addBox(-22F, -3F, 8.5F, 43F, 6F, 1F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_03", CubeListBuilder.create().texOffs(1895,1139).addBox(-22F, -3F, 9.5F, 43F, 6F, 5F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_04", CubeListBuilder.create().texOffs(1863,1051).addBox(21F, -3F, -14.5F, 1F, 6F, 19F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_05", CubeListBuilder.create().texOffs(1321,1152).addBox(21F, -3F, 4.5F, 1F, 6F, 4F, Set.of(Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_06", CubeListBuilder.create().texOffs(2043,1051).addBox(21F, -3F, 8.5F, 1F, 6F, 1F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_cushion__surface_07", CubeListBuilder.create().texOffs(181,1152).addBox(21F, -3F, 9.5F, 1F, 6F, 5F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("driver_seat_back__surface_00", CubeListBuilder.create().texOffs(69,1051).addBox(-22F, -13F, -4F, 12F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_01", CubeListBuilder.create().texOffs(1261,1017).addBox(-22F, -13F, -2F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_02", CubeListBuilder.create().texOffs(1293,1017).addBox(-22F, -13F, 1F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_03", CubeListBuilder.create().texOffs(219,1051).addBox(-10F, -13F, -4F, 3F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_05", CubeListBuilder.create().texOffs(2019,973).addBox(-10F, -13F, 1F, 3F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_06", CubeListBuilder.create().texOffs(1973,1017).addBox(-7F, -13F, -4F, 14F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_07", CubeListBuilder.create().texOffs(1117,1017).addBox(-7F, -13F, -2F, 14F, 26F, 3F, Set.of(Direction.DOWN)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_08", CubeListBuilder.create().texOffs(1153,1017).addBox(-7F, -13F, 1F, 14F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_09", CubeListBuilder.create().texOffs(231,1051).addBox(7F, -13F, -4F, 3F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_11", CubeListBuilder.create().texOffs(2033,973).addBox(7F, -13F, 1F, 3F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_12", CubeListBuilder.create().texOffs(99,1051).addBox(10F, -13F, -4F, 12F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_13", CubeListBuilder.create().texOffs(1325,1017).addBox(10F, -13F, -2F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_seat_back__surface_14", CubeListBuilder.create().texOffs(1357,1017).addBox(10F, -13F, 1F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("driver_headrest_post_0", CubeListBuilder.create().texOffs(577,1195).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-8.5F, -27.5F, 13F));
        g.addOrReplaceChild("driver_headrest_post_1", CubeListBuilder.create().texOffs(591,1195).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(8.5F, -27.5F, 13F));
        g.addOrReplaceChild("driver_headrest__surface_00", CubeListBuilder.create().texOffs(195,1152).addBox(-14F, -4.5F, -4F, 4F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_01", CubeListBuilder.create().texOffs(1681,1125).addBox(-14F, -4.5F, -2F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_02", CubeListBuilder.create().texOffs(1697,1125).addBox(-14F, -4.5F, 1F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_03", CubeListBuilder.create().texOffs(2037,1106).addBox(-10F, -4.5F, -4F, 3F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_04", CubeListBuilder.create().texOffs(1841,1125).addBox(-10F, -4.5F, -2F, 3F, 9F, 3F, Set.of(Direction.DOWN)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_05", CubeListBuilder.create().texOffs(1855,1125).addBox(-10F, -4.5F, 1F, 3F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_06", CubeListBuilder.create().texOffs(1993,1139).addBox(-7F, -4.5F, -4F, 14F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_07", CubeListBuilder.create().texOffs(2001,1106).addBox(-7F, -4.5F, -2F, 14F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_08", CubeListBuilder.create().texOffs(1425,1125).addBox(-7F, -4.5F, 1F, 14F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_09", CubeListBuilder.create().texOffs(265,1152).addBox(7F, -4.5F, -4F, 3F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_10", CubeListBuilder.create().texOffs(1869,1125).addBox(7F, -4.5F, -2F, 3F, 9F, 3F, Set.of(Direction.DOWN)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_11", CubeListBuilder.create().texOffs(1883,1125).addBox(7F, -4.5F, 1F, 3F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_12", CubeListBuilder.create().texOffs(209,1152).addBox(10F, -4.5F, -4F, 4F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_13", CubeListBuilder.create().texOffs(1713,1125).addBox(10F, -4.5F, -2F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_headrest__surface_14", CubeListBuilder.create().texOffs(1729,1125).addBox(10F, -4.5F, 1F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("driver_belt_buckle", CubeListBuilder.create().texOffs(2037,1165).addBox(-0.5F, -1.5F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(21.5F, -1.5F, 6.5F));
    }
    private static void add_passenger_seat_0(PartDefinition g) {
        g.addOrReplaceChild("passenger_seat_rail_0", CubeListBuilder.create().texOffs(125,1017).addBox(-3F, -4F, -12F, 6F, 8F, 24F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-13F, 14F, -1.5F));
        g.addOrReplaceChild("passenger_seat_rail_1", CubeListBuilder.create().texOffs(187,1017).addBox(-3F, -4F, -12F, 6F, 8F, 24F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(13F, 14F, -1.5F));
        g.addOrReplaceChild("passenger_seat_base__surface_00", CubeListBuilder.create().texOffs(1473,1195).addBox(-22F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_01", CubeListBuilder.create().texOffs(1849,1017).addBox(-22F, -2F, -13.5F, 6F, 4F, 24F, Set.of(Direction.UP, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_02", CubeListBuilder.create().texOffs(185,1176).addBox(-22F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_03", CubeListBuilder.create().texOffs(1489,1195).addBox(-16F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_05", CubeListBuilder.create().texOffs(207,1176).addBox(-16F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_06", CubeListBuilder.create().texOffs(1019,1195).addBox(-10F, -2F, -14.5F, 20F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_07", CubeListBuilder.create().texOffs(1635,1017).addBox(-10F, -2F, -13.5F, 20F, 4F, 24F, Set.of(Direction.UP)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_08", CubeListBuilder.create().texOffs(1857,1165).addBox(-10F, -2F, 10.5F, 20F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_09", CubeListBuilder.create().texOffs(1505,1195).addBox(10F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_11", CubeListBuilder.create().texOffs(229,1176).addBox(10F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_12", CubeListBuilder.create().texOffs(1521,1195).addBox(16F, -2F, -14.5F, 6F, 4F, 1F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_13", CubeListBuilder.create().texOffs(1911,1017).addBox(16F, -2F, -13.5F, 6F, 4F, 24F, Set.of(Direction.UP, Direction.EAST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_base__surface_14", CubeListBuilder.create().texOffs(251,1176).addBox(16F, -2F, 10.5F, 6F, 4F, 4F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 8F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_00", CubeListBuilder.create().texOffs(1905,1051).addBox(-22F, -3F, -14.5F, 1F, 6F, 19F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_01", CubeListBuilder.create().texOffs(1333,1152).addBox(-22F, -3F, 4.5F, 1F, 6F, 4F, Set.of(Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_02", CubeListBuilder.create().texOffs(2043,1176).addBox(-22F, -3F, 8.5F, 1F, 6F, 1F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_03", CubeListBuilder.create().texOffs(223,1152).addBox(-22F, -3F, 9.5F, 1F, 6F, 5F, Set.of(Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_04", CubeListBuilder.create().texOffs(1671,1051).addBox(-21F, -3F, -14.5F, 43F, 6F, 19F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_05", CubeListBuilder.create().texOffs(837,1152).addBox(-21F, -3F, 4.5F, 43F, 6F, 4F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_06", CubeListBuilder.create().texOffs(1219,1176).addBox(-21F, -3F, 8.5F, 43F, 6F, 1F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_cushion__surface_07", CubeListBuilder.create().texOffs(1,1152).addBox(-21F, -3F, 9.5F, 43F, 6F, 5F, Set.of(Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 3F, 0F));
        g.addOrReplaceChild("passenger_seat_back__surface_00", CubeListBuilder.create().texOffs(129,1051).addBox(-22F, -13F, -4F, 12F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_01", CubeListBuilder.create().texOffs(1389,1017).addBox(-22F, -13F, -2F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_02", CubeListBuilder.create().texOffs(1421,1017).addBox(-22F, -13F, 1F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_03", CubeListBuilder.create().texOffs(243,1051).addBox(-10F, -13F, -4F, 3F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_05", CubeListBuilder.create().texOffs(1517,1017).addBox(-10F, -13F, 1F, 3F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_06", CubeListBuilder.create().texOffs(2007,1017).addBox(-7F, -13F, -4F, 14F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_07", CubeListBuilder.create().texOffs(1189,1017).addBox(-7F, -13F, -2F, 14F, 26F, 3F, Set.of(Direction.DOWN)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_08", CubeListBuilder.create().texOffs(1225,1017).addBox(-7F, -13F, 1F, 14F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_09", CubeListBuilder.create().texOffs(255,1051).addBox(7F, -13F, -4F, 3F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_11", CubeListBuilder.create().texOffs(1531,1017).addBox(7F, -13F, 1F, 3F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_12", CubeListBuilder.create().texOffs(159,1051).addBox(10F, -13F, -4F, 12F, 26F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_13", CubeListBuilder.create().texOffs(1453,1017).addBox(10F, -13F, -2F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_seat_back__surface_14", CubeListBuilder.create().texOffs(1485,1017).addBox(10F, -13F, 1F, 12F, 26F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -13F, 13.5F));
        g.addOrReplaceChild("passenger_headrest_post_0", CubeListBuilder.create().texOffs(605,1195).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-8.5F, -27.5F, 13F));
        g.addOrReplaceChild("passenger_headrest_post_1", CubeListBuilder.create().texOffs(619,1195).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(8.5F, -27.5F, 13F));
        g.addOrReplaceChild("passenger_headrest__surface_00", CubeListBuilder.create().texOffs(237,1152).addBox(-14F, -4.5F, -4F, 4F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_01", CubeListBuilder.create().texOffs(1745,1125).addBox(-14F, -4.5F, -2F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_02", CubeListBuilder.create().texOffs(1761,1125).addBox(-14F, -4.5F, 1F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_03", CubeListBuilder.create().texOffs(277,1152).addBox(-10F, -4.5F, -4F, 3F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_04", CubeListBuilder.create().texOffs(1897,1125).addBox(-10F, -4.5F, -2F, 3F, 9F, 3F, Set.of(Direction.DOWN)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_05", CubeListBuilder.create().texOffs(1911,1125).addBox(-10F, -4.5F, 1F, 3F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_06", CubeListBuilder.create().texOffs(1953,1125).addBox(-7F, -4.5F, -4F, 14F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_07", CubeListBuilder.create().texOffs(1461,1125).addBox(-7F, -4.5F, -2F, 14F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_08", CubeListBuilder.create().texOffs(1497,1125).addBox(-7F, -4.5F, 1F, 14F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_09", CubeListBuilder.create().texOffs(289,1152).addBox(7F, -4.5F, -4F, 3F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_10", CubeListBuilder.create().texOffs(1925,1125).addBox(7F, -4.5F, -2F, 3F, 9F, 3F, Set.of(Direction.DOWN)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_11", CubeListBuilder.create().texOffs(1939,1125).addBox(7F, -4.5F, 1F, 3F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_12", CubeListBuilder.create().texOffs(251,1152).addBox(10F, -4.5F, -4F, 4F, 9F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_13", CubeListBuilder.create().texOffs(1777,1125).addBox(10F, -4.5F, -2F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_headrest__surface_14", CubeListBuilder.create().texOffs(1793,1125).addBox(10F, -4.5F, 1F, 4F, 9F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -33.5F, 13.5F));
        g.addOrReplaceChild("passenger_belt_buckle", CubeListBuilder.create().texOffs(1575,1186).addBox(-0.5F, -1.5F, -2F, 1F, 3F, 4F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-21.5F, -1.5F, 6.5F));
    }
    private static void add_steering_wheel_0(PartDefinition g) {
        g.addOrReplaceChild("steering_hub", CubeListBuilder.create().texOffs(1211,1165).addBox(-4F, -3F, -1.5F, 8F, 6F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 0F));
        g.addOrReplaceChild("steering_top", CubeListBuilder.create().texOffs(85,1195).addBox(-8F, -1.5F, -1.5F, 16F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7.5F, 0F));
        g.addOrReplaceChild("steering_bottom", CubeListBuilder.create().texOffs(125,1195).addBox(-8F, -1.5F, -1.5F, 16F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 7.5F, 0F));
        g.addOrReplaceChild("steering_side_0", CubeListBuilder.create().texOffs(1375,1106).addBox(-1.5F, -6F, -1.5F, 3F, 12F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-9.5F, 0F, 0F));
        g.addOrReplaceChild("steering_side_1", CubeListBuilder.create().texOffs(1389,1106).addBox(-1.5F, -6F, -1.5F, 3F, 12F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(9.5F, 0F, 0F));
        g.addOrReplaceChild("steering_spoke_0", CubeListBuilder.create().texOffs(1537,1195).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(-6F, 1F, 0F));
        g.addOrReplaceChild("steering_spoke_1", CubeListBuilder.create().texOffs(1553,1195).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(6F, 1F, 0F));
    }
    private static void add_windshield_glass_0(PartDefinition g) {
        g.addOrReplaceChild("windscreen_glass", CubeListBuilder.create().texOffs(135,788).addBox(-55F, -29F, -1F, 110F, 58F, 2F, Set.of(Direction.NORTH)), PartPose.offset(0F, -117F, -51F));
    }
    private static void add_roof_switch_1_0(PartDefinition g) {
        g.addOrReplaceChild("switch_1_lever", CubeListBuilder.create().texOffs(1715,1195).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_00", CubeListBuilder.create().texOffs(57,1209).addBox(-2F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_01", CubeListBuilder.create().texOffs(1351,1203).addBox(-2F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_02", CubeListBuilder.create().texOffs(63,1209).addBox(-2F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_03", CubeListBuilder.create().texOffs(2017,1203).addBox(-1F, -1F, -2F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_04", CubeListBuilder.create().texOffs(1311,1203).addBox(-1F, -1F, -1F, 2F, 2F, 2F, Set.of(Direction.UP)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_05", CubeListBuilder.create().texOffs(2025,1203).addBox(-1F, -1F, 1F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_06", CubeListBuilder.create().texOffs(69,1209).addBox(1F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_07", CubeListBuilder.create().texOffs(1359,1203).addBox(1F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_1_tip__surface_08", CubeListBuilder.create().texOffs(75,1209).addBox(1F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_roof_switch_2_0(PartDefinition g) {
        g.addOrReplaceChild("switch_2_lever", CubeListBuilder.create().texOffs(1725,1195).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_00", CubeListBuilder.create().texOffs(81,1209).addBox(-2F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_01", CubeListBuilder.create().texOffs(1367,1203).addBox(-2F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_02", CubeListBuilder.create().texOffs(87,1209).addBox(-2F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_03", CubeListBuilder.create().texOffs(2033,1203).addBox(-1F, -1F, -2F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_04", CubeListBuilder.create().texOffs(1321,1203).addBox(-1F, -1F, -1F, 2F, 2F, 2F, Set.of(Direction.UP)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_05", CubeListBuilder.create().texOffs(2041,1203).addBox(-1F, -1F, 1F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_06", CubeListBuilder.create().texOffs(93,1209).addBox(1F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_07", CubeListBuilder.create().texOffs(1375,1203).addBox(1F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_2_tip__surface_08", CubeListBuilder.create().texOffs(99,1209).addBox(1F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_roof_switch_3_0(PartDefinition g) {
        g.addOrReplaceChild("switch_3_lever", CubeListBuilder.create().texOffs(1735,1195).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_00", CubeListBuilder.create().texOffs(105,1209).addBox(-2F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_01", CubeListBuilder.create().texOffs(1383,1203).addBox(-2F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_02", CubeListBuilder.create().texOffs(111,1209).addBox(-2F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_03", CubeListBuilder.create().texOffs(1,1209).addBox(-1F, -1F, -2F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_04", CubeListBuilder.create().texOffs(1331,1203).addBox(-1F, -1F, -1F, 2F, 2F, 2F, Set.of(Direction.UP)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_05", CubeListBuilder.create().texOffs(9,1209).addBox(-1F, -1F, 1F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_06", CubeListBuilder.create().texOffs(117,1209).addBox(1F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_07", CubeListBuilder.create().texOffs(1391,1203).addBox(1F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_3_tip__surface_08", CubeListBuilder.create().texOffs(123,1209).addBox(1F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_roof_switch_4_0(PartDefinition g) {
        g.addOrReplaceChild("switch_4_lever", CubeListBuilder.create().texOffs(1745,1195).addBox(-1F, -1.5F, -1F, 2F, 3F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 2.5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_00", CubeListBuilder.create().texOffs(129,1209).addBox(-2F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_01", CubeListBuilder.create().texOffs(1399,1203).addBox(-2F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_02", CubeListBuilder.create().texOffs(135,1209).addBox(-2F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_03", CubeListBuilder.create().texOffs(17,1209).addBox(-1F, -1F, -2F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_04", CubeListBuilder.create().texOffs(1341,1203).addBox(-1F, -1F, -1F, 2F, 2F, 2F, Set.of(Direction.UP)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_05", CubeListBuilder.create().texOffs(25,1209).addBox(-1F, -1F, 1F, 2F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_06", CubeListBuilder.create().texOffs(141,1209).addBox(1F, -1F, -2F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_07", CubeListBuilder.create().texOffs(1407,1203).addBox(1F, -1F, -1F, 1F, 2F, 2F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
        g.addOrReplaceChild("switch_4_tip__surface_08", CubeListBuilder.create().texOffs(147,1209).addBox(1F, -1F, 1F, 1F, 2F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 5F, 0F));
    }
    private static void add_bed_sports_bar_0(PartDefinition g) {
        g.addOrReplaceChild("left_bar_front_mount__surface_00", CubeListBuilder.create().texOffs(1415,1203).addBox(-4F, -1.5F, -4F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_01", CubeListBuilder.create().texOffs(1267,1165).addBox(-4F, -1.5F, -3F, 1F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_02", CubeListBuilder.create().texOffs(1421,1203).addBox(-4F, -1.5F, 3F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_03", CubeListBuilder.create().texOffs(1021,1203).addBox(-3F, -1.5F, -4F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_04", CubeListBuilder.create().texOffs(1159,1165).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.UP)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_05", CubeListBuilder.create().texOffs(1037,1203).addBox(-3F, -1.5F, 3F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_06", CubeListBuilder.create().texOffs(1427,1203).addBox(3F, -1.5F, -4F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_07", CubeListBuilder.create().texOffs(1283,1165).addBox(3F, -1.5F, -3F, 1F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_front_mount__surface_08", CubeListBuilder.create().texOffs(1433,1203).addBox(3F, -1.5F, 3F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(-60F, -1.5F, 0F));
        g.addOrReplaceChild("left_bar_upright", CubeListBuilder.create().texOffs(1995,858).addBox(-3F, -23.5F, -3F, 6F, 47F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-60F, -26.5F, 0F));
        g.addOrReplaceChild("left_bar_back_mount", CubeListBuilder.create().texOffs(1987,1125).addBox(-4F, -1.5F, -4F, 8F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-60F, -1.5F, 33F));
        g.addOrReplaceChild("left_bar_diagonal", CubeListBuilder.create().texOffs(16,1250).addBox(-2F, -28F, -2F, 4F, 56F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(-60F, -24F, 17F, 0.637045F, 0F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_00", CubeListBuilder.create().texOffs(1439,1203).addBox(-4F, -1.5F, -4F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_01", CubeListBuilder.create().texOffs(1299,1165).addBox(-4F, -1.5F, -3F, 1F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_02", CubeListBuilder.create().texOffs(1445,1203).addBox(-4F, -1.5F, 3F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_03", CubeListBuilder.create().texOffs(1053,1203).addBox(-3F, -1.5F, -4F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_04", CubeListBuilder.create().texOffs(1185,1165).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F, Set.of(Direction.UP)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_05", CubeListBuilder.create().texOffs(1069,1203).addBox(-3F, -1.5F, 3F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_06", CubeListBuilder.create().texOffs(1451,1203).addBox(3F, -1.5F, -4F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_07", CubeListBuilder.create().texOffs(1315,1165).addBox(3F, -1.5F, -3F, 1F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_front_mount__surface_08", CubeListBuilder.create().texOffs(1457,1203).addBox(3F, -1.5F, 3F, 1F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(60F, -1.5F, 0F));
        g.addOrReplaceChild("right_bar_upright", CubeListBuilder.create().texOffs(1,918).addBox(-3F, -23.5F, -3F, 6F, 47F, 6F, Set.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(60F, -26.5F, 0F));
        g.addOrReplaceChild("right_bar_back_mount", CubeListBuilder.create().texOffs(99,1152).addBox(-4F, -1.5F, -4F, 8F, 3F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(60F, -1.5F, 33F));
        g.addOrReplaceChild("right_bar_diagonal", CubeListBuilder.create().texOffs(48,1250).addBox(-2F, -28F, -2F, 4F, 56F, 4F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offsetAndRotation(60F, -24F, 17F, 0.637045F, 0F, 0F));
        g.addOrReplaceChild("bar_upper_crossbeam__surface_00", CubeListBuilder.create().texOffs(2021,1125).addBox(-63F, -2.5F, -3F, 6F, 5F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -52.5F, 0F));
        g.addOrReplaceChild("bar_upper_crossbeam__surface_01", CubeListBuilder.create().texOffs(1457,1139).addBox(-57F, -2.5F, -3F, 114F, 5F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -52.5F, 0F));
        g.addOrReplaceChild("bar_upper_crossbeam__surface_02", CubeListBuilder.create().texOffs(133,1152).addBox(57F, -2.5F, -3F, 6F, 5F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -52.5F, 0F));
    }
    private static void add_roof_spot_mount_0(PartDefinition g) {
        g.addOrReplaceChild("left_roof_spot_foot__surface_00", CubeListBuilder.create().texOffs(49,1176).addBox(-3F, -1.5F, -3F, 6F, 3F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-31F, -1.5F, 1F));
        g.addOrReplaceChild("left_roof_spot_foot__surface_01", CubeListBuilder.create().texOffs(1085,1203).addBox(-3F, -1.5F, 2F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-31F, -1.5F, 1F));
        g.addOrReplaceChild("right_roof_spot_foot__surface_00", CubeListBuilder.create().texOffs(73,1176).addBox(-3F, -1.5F, -3F, 6F, 3F, 5F, Set.of(Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(31F, -1.5F, 1F));
        g.addOrReplaceChild("right_roof_spot_foot__surface_01", CubeListBuilder.create().texOffs(1101,1203).addBox(-3F, -1.5F, 2F, 6F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(31F, -1.5F, 1F));
        g.addOrReplaceChild("roof_spot_crossbar", CubeListBuilder.create().texOffs(471,1165).addBox(-42F, -1.5F, -3F, 84F, 3F, 6F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -4.5F, 0F));
        g.addOrReplaceChild("roof_spot_1_housing", CubeListBuilder.create().texOffs(869,1106).addBox(-8F, -4F, -4F, 16F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-31F, -10F, -1F));
        g.addOrReplaceChild("roof_spot_2_housing", CubeListBuilder.create().texOffs(919,1106).addBox(-8F, -4F, -4F, 16F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-10F, -10F, -1F));
        g.addOrReplaceChild("roof_spot_3_housing", CubeListBuilder.create().texOffs(969,1106).addBox(-8F, -4F, -4F, 16F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(10F, -10F, -1F));
        g.addOrReplaceChild("roof_spot_4_housing", CubeListBuilder.create().texOffs(1019,1106).addBox(-8F, -4F, -4F, 16F, 8F, 8F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(31F, -10F, -1F));
    }
    private static void add_roof_spot_lights_0(PartDefinition g) {
        g.addOrReplaceChild("roof_spot_1_lens", CubeListBuilder.create().texOffs(1915,1176).addBox(-7F, -3F, -0.5F, 14F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-31F, -10F, -5.5F));
        g.addOrReplaceChild("roof_spot_2_lens", CubeListBuilder.create().texOffs(1947,1176).addBox(-7F, -3F, -0.5F, 14F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-10F, -10F, -5.5F));
        g.addOrReplaceChild("roof_spot_3_lens", CubeListBuilder.create().texOffs(1979,1176).addBox(-7F, -3F, -0.5F, 14F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(10F, -10F, -5.5F));
        g.addOrReplaceChild("roof_spot_4_lens", CubeListBuilder.create().texOffs(2011,1176).addBox(-7F, -3F, -0.5F, 14F, 6F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(31F, -10F, -5.5F));
    }
    private static void add_beacon_mount_0(PartDefinition g) {
        g.addOrReplaceChild("beacon_mount_base__surface_00", CubeListBuilder.create().texOffs(1755,1195).addBox(-8F, -2F, -8F, 1F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.WEST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_01", CubeListBuilder.create().texOffs(1369,1081).addBox(-8F, -2F, -7F, 1F, 4F, 14F, Set.of(Direction.DOWN, Direction.UP, Direction.WEST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_02", CubeListBuilder.create().texOffs(1761,1195).addBox(-8F, -2F, 7F, 1F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_03", CubeListBuilder.create().texOffs(1185,1195).addBox(-7F, -2F, -8F, 14F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_04", CubeListBuilder.create().texOffs(1311,1081).addBox(-7F, -2F, -7F, 14F, 4F, 14F, Set.of(Direction.UP)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_05", CubeListBuilder.create().texOffs(1217,1195).addBox(-7F, -2F, 7F, 14F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_06", CubeListBuilder.create().texOffs(1767,1195).addBox(7F, -2F, -8F, 1F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_07", CubeListBuilder.create().texOffs(1401,1081).addBox(7F, -2F, -7F, 1F, 4F, 14F, Set.of(Direction.DOWN, Direction.UP, Direction.EAST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_base__surface_08", CubeListBuilder.create().texOffs(1773,1195).addBox(7F, -2F, 7F, 1F, 4F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, 2F, 0F));
        g.addOrReplaceChild("beacon_mount_cap", CubeListBuilder.create().texOffs(753,1106).addBox(-7F, -1F, -7F, 14F, 2F, 14F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -1F, 0F));
    }
    private static void add_beacon_lens_0(PartDefinition g) {
        g.addOrReplaceChild("beacon_lens_front", CubeListBuilder.create().texOffs(1569,1125).addBox(-7F, -5.5F, -0.5F, 14F, 11F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7.5F, -6.5F));
        g.addOrReplaceChild("beacon_lens_back", CubeListBuilder.create().texOffs(1601,1125).addBox(-7F, -5.5F, -0.5F, 14F, 11F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7.5F, 6.5F));
        g.addOrReplaceChild("beacon_lens_left", CubeListBuilder.create().texOffs(295,1081).addBox(-0.5F, -5.5F, -6F, 1F, 11F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-6.5F, -7.5F, 0F));
        g.addOrReplaceChild("beacon_lens_right", CubeListBuilder.create().texOffs(323,1081).addBox(-0.5F, -5.5F, -6F, 1F, 11F, 12F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(6.5F, -7.5F, 0F));
        g.addOrReplaceChild("beacon_lens_top", CubeListBuilder.create().texOffs(811,1106).addBox(-7F, -1F, -7F, 14F, 2F, 14F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -14F, 0F));
    }
    private static void add_beacon_rotor_0(PartDefinition g) {
        g.addOrReplaceChild("beacon_rotor_hub", CubeListBuilder.create().texOffs(2011,1165).addBox(-3F, -1F, -3F, 6F, 2F, 6F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -3F, 0F));
        g.addOrReplaceChild("beacon_rotor_reflector", CubeListBuilder.create().texOffs(1851,1106).addBox(-3F, -3.5F, -3F, 6F, 7F, 6F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -7.5F, 0F));
    }
    private static void add_plow_mount_0(PartDefinition g) {
        g.addOrReplaceChild("left_plow_pusharm__surface_00", CubeListBuilder.create().texOffs(1297,1195).addBox(-3.5F, 0.5F, -11F, 7F, 2F, 3F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(-23.5F, -40.5F, -149F));
        g.addOrReplaceChild("left_plow_pusharm__surface_01", CubeListBuilder.create().texOffs(759,1081).addBox(-3.5F, 0.5F, -8F, 7F, 2F, 19F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23.5F, -40.5F, -149F));
        g.addOrReplaceChild("left_plow_pusharm__surface_02", CubeListBuilder.create().texOffs(427,1195).addBox(-3.5F, -2.5F, -11F, 7F, 3F, 3F, Set.of(Direction.DOWN, Direction.WEST)), PartPose.offset(-23.5F, -40.5F, -149F));
        g.addOrReplaceChild("left_plow_pusharm__surface_03", CubeListBuilder.create().texOffs(651,1081).addBox(-3.5F, -2.5F, -8F, 7F, 3F, 19F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23.5F, -40.5F, -149F));
        g.addOrReplaceChild("left_plow_slideguide__surface_00", CubeListBuilder.create().texOffs(1505,1051).addBox(-3.5F, -9F, -1F, 7F, 24F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23.5F, -29F, -161F));
        g.addOrReplaceChild("left_plow_slideguide__surface_01", CubeListBuilder.create().texOffs(1059,1186).addBox(-3.5F, -14F, -1F, 7F, 5F, 2F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23.5F, -29F, -161F));
        g.addOrReplaceChild("left_plow_slideguide__surface_02", CubeListBuilder.create().texOffs(1859,1203).addBox(-3.5F, -15F, -1F, 7F, 1F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(-23.5F, -29F, -161F));
        g.addOrReplaceChild("right_plow_pusharm__surface_00", CubeListBuilder.create().texOffs(1319,1195).addBox(-3.5F, 0.5F, -11F, 7F, 2F, 3F, Set.of(Direction.UP, Direction.EAST, Direction.WEST)), PartPose.offset(23.5F, -40.5F, -149F));
        g.addOrReplaceChild("right_plow_pusharm__surface_01", CubeListBuilder.create().texOffs(813,1081).addBox(-3.5F, 0.5F, -8F, 7F, 2F, 19F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(23.5F, -40.5F, -149F));
        g.addOrReplaceChild("right_plow_pusharm__surface_02", CubeListBuilder.create().texOffs(449,1195).addBox(-3.5F, -2.5F, -11F, 7F, 3F, 3F, Set.of(Direction.DOWN, Direction.EAST)), PartPose.offset(23.5F, -40.5F, -149F));
        g.addOrReplaceChild("right_plow_pusharm__surface_03", CubeListBuilder.create().texOffs(705,1081).addBox(-3.5F, -2.5F, -8F, 7F, 3F, 19F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(23.5F, -40.5F, -149F));
        g.addOrReplaceChild("right_plow_slideguide__surface_00", CubeListBuilder.create().texOffs(1525,1051).addBox(-3.5F, -9F, -1F, 7F, 24F, 2F, Set.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(23.5F, -29F, -161F));
        g.addOrReplaceChild("right_plow_slideguide__surface_01", CubeListBuilder.create().texOffs(1079,1186).addBox(-3.5F, -14F, -1F, 7F, 5F, 2F, Set.of(Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(23.5F, -29F, -161F));
        g.addOrReplaceChild("right_plow_slideguide__surface_02", CubeListBuilder.create().texOffs(1879,1203).addBox(-3.5F, -15F, -1F, 7F, 1F, 2F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(23.5F, -29F, -161F));
        g.addOrReplaceChild("plow_crossbrace_left", CubeListBuilder.create().texOffs(1,1195).addBox(-8.5F, -1.5F, -1.5F, 17F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(-11.5F, -41.5F, -158.5F));
        g.addOrReplaceChild("plow_crossbrace_right", CubeListBuilder.create().texOffs(43,1195).addBox(-8.5F, -1.5F, -1.5F, 17F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(11.5F, -41.5F, -158.5F));
        g.addOrReplaceChild("plow_ram_support", CubeListBuilder.create().texOffs(1099,1186).addBox(-3F, -2F, -1.5F, 6F, 4F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -46F, -158.5F));
    }
    private static void add_plow_blade_0(PartDefinition g) {
        g.addOrReplaceChild("plow_cutting_edge__surface_00", CubeListBuilder.create().texOffs(1,1203).addBox(-120F, -1.5F, -3.5F, 240F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -2.5F, -165.5F));
        g.addOrReplaceChild("plow_cutting_edge__surface_01", CubeListBuilder.create().texOffs(1385,1152).addBox(-120F, -1.5F, -2.5F, 240F, 3F, 6F, Set.of(Direction.UP, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -2.5F, -165.5F));
        g.addOrReplaceChild("plow_mouldboard_low__surface_00", CubeListBuilder.create().texOffs(1,1139).addBox(-120F, -4F, -3F, 240F, 8F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -8F, -165F));
        g.addOrReplaceChild("plow_mouldboard_low__surface_01", CubeListBuilder.create().texOffs(489,1139).addBox(-120F, -4F, 0F, 240F, 8F, 3F, Set.of(Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -8F, -165F));
        g.addOrReplaceChild("plow_mouldboard_mid__surface_00", CubeListBuilder.create().texOffs(301,1152).addBox(-120F, -4F, -1.5F, 2F, 8F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST)), PartPose.offset(0F, -16F, -163.5F));
        g.addOrReplaceChild("plow_mouldboard_mid__surface_01", CubeListBuilder.create().texOffs(977,1139).addBox(-118F, -4F, -1.5F, 236F, 8F, 3F, Set.of(Direction.NORTH, Direction.SOUTH)), PartPose.offset(0F, -16F, -163.5F));
        g.addOrReplaceChild("plow_mouldboard_mid__surface_02", CubeListBuilder.create().texOffs(313,1152).addBox(118F, -4F, -1.5F, 2F, 8F, 3F, Set.of(Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST)), PartPose.offset(0F, -16F, -163.5F));
        g.addOrReplaceChild("plow_mouldboard_upper", CubeListBuilder.create().texOffs(1,1125).addBox(-118F, -3.5F, -2.5F, 236F, 7F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -23.5F, -164.5F));
        g.addOrReplaceChild("plow_top_lip__surface_00", CubeListBuilder.create().texOffs(485,1203).addBox(-116F, -1.5F, -3F, 232F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -28.5F, -165F));
        g.addOrReplaceChild("plow_top_lip__surface_01", CubeListBuilder.create().texOffs(1331,1165).addBox(-116F, -1.5F, -2F, 232F, 3F, 5F, Set.of(Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, -28.5F, -165F));
        g.addOrReplaceChild("left_plow_marker", CubeListBuilder.create().texOffs(1207,1203).addBox(-2F, -1.5F, -0.5F, 4F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(-114F, -23.5F, -167.5F));
        g.addOrReplaceChild("right_plow_marker", CubeListBuilder.create().texOffs(1219,1203).addBox(-2F, -1.5F, -0.5F, 4F, 3F, 1F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.WEST)), PartPose.offset(114F, -23.5F, -167.5F));
    }
    private static void add_plow_ram_0(PartDefinition g) {
        g.addOrReplaceChild("plow_ram", CubeListBuilder.create().texOffs(1069,1106).addBox(-2F, -6.5F, -1.5F, 4F, 13F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 6.5F, 0F));
    }
    private static void add_ignition_key_0(PartDefinition g) {
        g.addOrReplaceChild("ignition_key_shaft", CubeListBuilder.create().texOffs(164,1250).addBox(-1F, -0.5F, -2.5F, 2F, 1F, 5F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 1.5F));
        g.addOrReplaceChild("ignition_key_bow", CubeListBuilder.create().texOffs(196,1250).addBox(-2.5F, -1.5F, -1.5F, 5F, 3F, 3F, Set.of(Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)), PartPose.offset(0F, 0F, 4.5F));
    }

    private static float unit(float p) {return Math.max(0F,Math.min(1F,p));}
    public void setDoors(float left,float right) {
        left_door.yRot=left_door_glass.yRot=-(float)Math.toRadians(65)*unit(left);
        right_door.yRot=right_door_glass.yRot=(float)Math.toRadians(65)*unit(right);
    }
    public void setTailgate(float progress) {tailgate.xRot=-(float)Math.toRadians(90)*unit(progress);}
    public void setLights(boolean headlightsOn,boolean taillightsOn,boolean reversing) {frontOn=headlightsOn;rearOn=taillightsOn;reverseOn=reversing;}
    public void setLights(boolean on) {setLights(on,on,false);}
    public void setCargoStage(int stage) {cargoStage=Math.max(0,Math.min(3,stage));}
    public void setWheels(float rollRadians,float steeringRadians) {
        float max=(float)Math.toRadians(22);
        float steer=Math.max(-max,Math.min(max,steeringRadians));
        front_left_wheel.xRot=front_right_wheel.xRot=rear_left_wheel.xRot=rear_right_wheel.xRot=-rollRadians;
        front_left_wheel.yRot=front_right_wheel.yRot=steer;
    }
    public void setSteeringWheel(float radians) {steering_wheel.zRot=radians;}
    /** Turn independent inserted key 0..65 degrees. Reset each entity render. */
    public void setIgnitionKey(float progress) {setIgnitionKeyRadians((float)Math.toRadians(65)*unit(progress));}
    public void setIgnitionKeyRadians(float radians) {ignition_key.zRot=radians;}
    // Set on EVERY render, because one renderer model is shared by many entities.
    public void setAttachments(boolean bedBars,boolean yellowBeacon,boolean roofSpots,boolean frontPlow) {
        bars=bedBars;beacon=yellowBeacon;spots=roofSpots;plow=frontPlow;
    }
    public void setRoofSwitch(int number,boolean on) {
        ModelPart sw=switch(number){case 1->roof_switch_1;case 2->roof_switch_2;case 3->roof_switch_3;case 4->roof_switch_4;default->throw new IllegalArgumentException("Switch number 1..4");};
        sw.xRot=(float)Math.toRadians(on?-25:25);
    }
    public void setBeaconAngle(float radians,boolean enabled) {beaconRotorAngle(radians);beaconOn=enabled;}
    private void beaconRotorAngle(float radians) {beacon_rotor.yRot=radians;}
    public void setRoofSpotsLit(boolean enabled) {spotsOn=enabled;}
    // Three model-pixel vertical stroke; piston compresses from the fixed upper mount.
    public void setPlowLift(float progress) {
        float h=unit(progress)*3F;
        plow_blade.y=-h*4F;
        plow_ram.yScale=(3.25F-h)/3.25F;
    }
    @Override public void setupAnim(T entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch) {}
    private void begin(PoseStack pose) {pose.pushPose();pose.scale(.25F,.25F,.25F);root.translateAndRotate(pose);truck.translateAndRotate(pose);}
    private static void lamp(ModelPart part,boolean enabled,PoseStack pose,VertexConsumer consumer,int light,int overlay,float alpha) {
        float c=enabled?1F:.36F;part.render(pose,consumer,enabled?LightTexture.FULL_BRIGHT:light,overlay,c,c,c,alpha);
    }
    private void setPaintVisible(boolean visible){for(PaintPart p:paintParts)p.part.visible=visible;}
    private void opaque(PoseStack pose,VertexConsumer consumer,int light,int overlay,float r,float g,float b,float alpha, boolean dyed) {
        begin(pose);setPaintVisible(!dyed);
        try {

            chassis.render(pose,consumer,light,overlay,r,g,b,alpha);
            interior.render(pose,consumer,light,overlay,r,g,b,alpha);
            driver_seat.render(pose,consumer,light,overlay,r,g,b,alpha);
            passenger_seat.render(pose,consumer,light,overlay,r,g,b,alpha);
            steering_wheel.render(pose,consumer,light,overlay,r,g,b,alpha);
            ignition_key.render(pose,consumer,light,overlay,r,g,b,alpha);
            left_door.render(pose,consumer,light,overlay,r,g,b,alpha);
            right_door.render(pose,consumer,light,overlay,r,g,b,alpha);
            tailgate.render(pose,consumer,light,overlay,r,g,b,alpha);
            front_left_wheel.render(pose,consumer,light,overlay,r,g,b,alpha);
            front_right_wheel.render(pose,consumer,light,overlay,r,g,b,alpha);
            rear_left_wheel.render(pose,consumer,light,overlay,r,g,b,alpha);
            rear_right_wheel.render(pose,consumer,light,overlay,r,g,b,alpha);
            roof_switch_1.render(pose,consumer,light,overlay,r,g,b,alpha);
            roof_switch_2.render(pose,consumer,light,overlay,r,g,b,alpha);
            roof_switch_3.render(pose,consumer,light,overlay,r,g,b,alpha);
            roof_switch_4.render(pose,consumer,light,overlay,r,g,b,alpha);
            if(cargoStage>=1) cargo_1.render(pose,consumer,light,overlay,r,g,b,alpha);
            if(cargoStage>=2) cargo_2.render(pose,consumer,light,overlay,r,g,b,alpha);
            if(cargoStage>=3) cargo_3.render(pose,consumer,light,overlay,r,g,b,alpha);

            bed_sports_bar.render(pose,consumer,light,overlay,r,g,b,alpha);
            if(beacon) {beacon_mount.render(pose,consumer,light,overlay,r,g,b,alpha);lamp(beacon_rotor,beaconOn,pose,consumer,light,overlay,alpha);}
            if(spots) {roof_spot_mount.render(pose,consumer,light,overlay,r,g,b,alpha);lamp(roof_spot_lights,spotsOn,pose,consumer,light,overlay,alpha);}
            if(plow) {plow_mount.render(pose,consumer,light,overlay,r,g,b,alpha);plow_ram.render(pose,consumer,light,overlay,r,g,b,alpha);plow_blade.render(pose,consumer,light,overlay,r,g,b,alpha);}
            lamp(headlights,frontOn,pose,consumer,light,overlay,alpha);
            lamp(taillights,rearOn,pose,consumer,light,overlay,alpha);
            lamp(reverse_lights,reverseOn,pose,consumer,light,overlay,alpha);
        } finally {setPaintVisible(true);pose.popPose();}
    }
    @Override public void renderToBuffer(PoseStack pose,VertexConsumer consumer,int light,int overlay,float r,float g,float b,float alpha) {opaque(pose,consumer,light,overlay,r,g,b,alpha,false);}
    // Compatible with the 0.1.13 PickupRenderer: paint faces are excluded from the base pass when dyed.
    public void renderBase(PoseStack pose,VertexConsumer consumer,int light,int overlay,boolean dyed) {opaque(pose,consumer,light,overlay,1F,1F,1F,1F,dyed);}
    public void renderPaint(PoseStack pose,VertexConsumer consumer,int light,int overlay,float r,float g,float b) {
        begin(pose);
        for(PaintPart p:paintParts) {
            pose.pushPose();p.parent.translateAndRotate(pose);
            p.part.render(pose,consumer,light,overlay,r,g,b,1F);pose.popPose();
        }
        pose.popPose();
    }
    public void renderGlass(PoseStack pose,VertexConsumer consumer,int light,int overlay) {
        begin(pose);
        windshield_glass.render(pose,consumer,light,overlay);
        fixed_glass.render(pose,consumer,light,overlay);
        left_door_glass.render(pose,consumer,light,overlay);
        right_door_glass.render(pose,consumer,light,overlay);
        pose.popPose();
    }
    public void renderBeaconLens(PoseStack pose,VertexConsumer consumer,int light,int overlay,boolean enabled,float pulse){
        if(!beacon)return;
        begin(pose);
        if(enabled)beacon_lens.render(pose,consumer,light,overlay,.55f+.45f*pulse,.48f+.52f*pulse,.42f+.58f*pulse,.54f+.44f*pulse);
        else beacon_lens.render(pose,consumer,light,overlay);
        pose.popPose();
    }
}
