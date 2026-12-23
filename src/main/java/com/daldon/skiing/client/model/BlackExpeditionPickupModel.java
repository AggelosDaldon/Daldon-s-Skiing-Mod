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
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Original two-seat black expedition pickup, Forge 1.20.1 / Mojang mappings. Geometry and render state only. */
public final class BlackExpeditionPickupModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("daldonsskiing", "black_expedition_pickup"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation("daldonsskiing", "textures/entity/black_expedition_pickup.png");
    // Cushion surface, measured from ground in model-space blocks. Negative Z is forward.
    public static final Vec3 DRIVER_SEAT = new Vec3(-7.25 / 16.0, 17.0 / 16.0, 1.625 / 16.0);
    public static final Vec3 PASSENGER_SEAT = new Vec3(7.25 / 16.0, 17.0 / 16.0, 1.625 / 16.0);
    private final ModelPart root, truck;
    public final ModelPart chassis, interior, fixed_glass, left_door, right_door, left_door_glass, right_door_glass, tailgate, headlights, taillights, reverse_lights, cargo_1, cargo_2, cargo_3, front_left_wheel, front_right_wheel, rear_left_wheel, rear_right_wheel;
    private final ModelPart[][] paint;
    private final ModelPart[] wheelParts;
    private final float[] wheelX,wheelY;
    private boolean frontOn = false, rearOn = false, reverseOn = false;
    private int cargoStage = 0;
    public BlackExpeditionPickupModel(ModelPart root) {
        this.root = root;
        truck = root.getChild("truck");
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
        paint=new ModelPart[][]{
          parts(chassis,"hood_main","hood_raised_center","left_front_fender","right_front_fender","left_front_fender_cap","right_front_fender_cap","nose_body","nose_brow","cab_rear_lower","roof_main","roof_inset","left_bed_side_panel","right_bed_side_panel","left_rear_body_forward_corner","right_rear_body_forward_corner","left_rear_bed_pillar","right_rear_bed_pillar"),
          parts(left_door,"left_door_skin"),parts(right_door,"right_door_skin"),parts(tailgate,"tailgate_main")};
        wheelParts=parts(interior,"steering_hub","steering_top","steering_bottom","steering_side_0","steering_side_1","steering_spoke_0","steering_spoke_1");
        wheelX=new float[wheelParts.length];wheelY=new float[wheelParts.length];
        for(int i=0;i<wheelParts.length;i++){wheelX[i]=wheelParts[i].x;wheelY[i]=wheelParts[i].y;}

    }
    private static ModelPart[] parts(ModelPart parent,String... names){
        ModelPart[] p=new ModelPart[names.length];for(int i=0;i<names.length;i++)p[i]=parent.getChild(names[i]);return p;
    }
    public void setSteeringWheel(float radians){
        float c=(float)Math.cos(radians),s=(float)Math.sin(radians);
        for(int i=0;i<wheelParts.length;i++){float x=wheelX[i]+29,y=wheelY[i]+38;
           wheelParts[i].x=-29+x*c-y*s;wheelParts[i].y=-38+x*s+y*c;wheelParts[i].zRot=radians;}
    }
    public void renderBase(PoseStack pose,VertexConsumer v,int light,int overlay,boolean dyed){
        if(dyed)for(var group:paint)for(var part:group)part.visible=false;
        try{renderToBuffer(pose,v,light,overlay,1,1,1,1);}
        finally{for(var group:paint)for(var part:group)part.visible=true;}
    }
    public void renderPaint(PoseStack pose,VertexConsumer v,int light,int overlay,float r,float g,float b){
        begin(pose);ModelPart[] parents={chassis,left_door,right_door,tailgate};
        for(int i=0;i<paint.length;i++){pose.pushPose();parents[i].translateAndRotate(pose);
          for(var part:paint[i])part.render(pose,v,light,overlay,r,g,b,1);pose.popPose();}
        pose.popPose();
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // 4x fine grid allows quarter-pixel model geometry. Ground y=24 after the internal scale.
        PartDefinition truck = root.addOrReplaceChild("truck", CubeListBuilder.create(), PartPose.offset(0F, 96F, 0F));
        PartDefinition chassis = truck.addOrReplaceChild("chassis", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        chassis.addOrReplaceChild("left_ladder_frame", CubeListBuilder.create().texOffs(1, 1).addBox(-4F, -4.5F, -123F, 8F, 9F, 246F), PartPose.offset(-33F, -37.5F, 3F));
        chassis.addOrReplaceChild("right_ladder_frame", CubeListBuilder.create().texOffs(511, 1).addBox(-4F, -4.5F, -123F, 8F, 9F, 246F), PartPose.offset(33F, -37.5F, 3F));
        chassis.addOrReplaceChild("crossmember_0", CubeListBuilder.create().texOffs(1811, 915).addBox(-29F, -3F, -3F, 58F, 6F, 6F), PartPose.offset(0F, -38F, -109F));
        chassis.addOrReplaceChild("crossmember_1", CubeListBuilder.create().texOffs(1, 934).addBox(-29F, -3F, -3F, 58F, 6F, 6F), PartPose.offset(0F, -38F, -45F));
        chassis.addOrReplaceChild("crossmember_2", CubeListBuilder.create().texOffs(131, 934).addBox(-29F, -3F, -3F, 58F, 6F, 6F), PartPose.offset(0F, -38F, 35F));
        chassis.addOrReplaceChild("crossmember_3", CubeListBuilder.create().texOffs(261, 934).addBox(-29F, -3F, -3F, 58F, 6F, 6F), PartPose.offset(0F, -38F, 119F));
        chassis.addOrReplaceChild("axle_0", CubeListBuilder.create().texOffs(1609, 915).addBox(-47F, -3F, -3F, 94F, 6F, 6F), PartPose.offset(0F, -30F, -86F));
        chassis.addOrReplaceChild("diff_0", CubeListBuilder.create().texOffs(667, 915).addBox(-8F, -2F, -6F, 16F, 4F, 12F), PartPose.offset(0F, -25F, -86F));
        chassis.addOrReplaceChild("axle_1", CubeListBuilder.create().texOffs(1391, 915).addBox(-51F, -3F, -3F, 102F, 6F, 6F), PartPose.offset(0F, -30F, 84F));
        chassis.addOrReplaceChild("diff_1", CubeListBuilder.create().texOffs(725, 915).addBox(-8F, -2F, -6F, 16F, 4F, 12F), PartPose.offset(0F, -25F, 84F));
        chassis.addOrReplaceChild("driveshaft", CubeListBuilder.create().texOffs(1021, 1).addBox(-3F, -2F, -82F, 6F, 4F, 164F), PartPose.offset(0F, -31F, -1F));
        chassis.addOrReplaceChild("cab_floor", CubeListBuilder.create().texOffs(333, 258).addBox(-61F, -3F, -47F, 122F, 6F, 94F), PartPose.offset(0F, -45F, -7F));
        chassis.addOrReplaceChild("left_rocker_sill", CubeListBuilder.create().texOffs(767, 258).addBox(-3.5F, -3F, -47F, 7F, 6F, 94F), PartPose.offset(-61.5F, -51F, -7F));
        chassis.addOrReplaceChild("right_rocker_sill", CubeListBuilder.create().texOffs(971, 258).addBox(-3.5F, -3F, -47F, 7F, 6F, 94F), PartPose.offset(61.5F, -51F, -7F));
        chassis.addOrReplaceChild("left_running_board", CubeListBuilder.create().texOffs(1, 368).addBox(-5F, -2.5F, -45F, 10F, 5F, 90F), PartPose.offset(-70F, -43.5F, -6F));
        chassis.addOrReplaceChild("right_running_board", CubeListBuilder.create().texOffs(203, 368).addBox(-5F, -2.5F, -45F, 10F, 5F, 90F), PartPose.offset(70F, -43.5F, -6F));
        chassis.addOrReplaceChild("left_side_step_endcap_front", CubeListBuilder.create().texOffs(2011, 948).addBox(-5F, -1F, -2F, 10F, 2F, 4F), PartPose.offset(-70F, -47F, -49F));
        chassis.addOrReplaceChild("right_side_step_endcap_front", CubeListBuilder.create().texOffs(41, 958).addBox(-5F, -1F, -2F, 10F, 2F, 4F), PartPose.offset(70F, -47F, -49F));
        chassis.addOrReplaceChild("left_side_step_endcap_rear", CubeListBuilder.create().texOffs(71, 958).addBox(-5F, -1F, -2F, 10F, 2F, 4F), PartPose.offset(-70F, -47F, 37F));
        chassis.addOrReplaceChild("right_side_step_endcap_rear", CubeListBuilder.create().texOffs(101, 958).addBox(-5F, -1F, -2F, 10F, 2F, 4F), PartPose.offset(70F, -47F, 37F));
        chassis.addOrReplaceChild("engine_undertray", CubeListBuilder.create().texOffs(399, 465).addBox(-41F, -10F, -32.5F, 82F, 20F, 65F), PartPose.offset(0F, -52F, -86.5F));
        chassis.addOrReplaceChild("engine_upper", CubeListBuilder.create().texOffs(1027, 465).addBox(-50F, -8.5F, -32.5F, 100F, 17F, 65F), PartPose.offset(0F, -70.5F, -86.5F));
        chassis.addOrReplaceChild("hood_main", CubeListBuilder.create().texOffs(889, 553).addBox(-50F, -2.5F, -32.5F, 100F, 5F, 65F), PartPose.offset(0F, -81.5F, -86.5F));
        chassis.addOrReplaceChild("hood_raised_center", CubeListBuilder.create().texOffs(1557, 633).addBox(-35F, -1.5F, -27.5F, 70F, 3F, 55F), PartPose.offset(0F, -85.5F, -87.5F));
        chassis.addOrReplaceChild("left_front_fender", CubeListBuilder.create().texOffs(695, 465).addBox(-8.5F, -9F, -32.5F, 17F, 18F, 65F), PartPose.offset(-58.5F, -71F, -86.5F));
        chassis.addOrReplaceChild("right_front_fender", CubeListBuilder.create().texOffs(861, 465).addBox(-8.5F, -9F, -32.5F, 17F, 18F, 65F), PartPose.offset(58.5F, -71F, -86.5F));
        chassis.addOrReplaceChild("left_front_fender_cap", CubeListBuilder.create().texOffs(1351, 553).addBox(-8.5F, -1.5F, -32.5F, 17F, 3F, 65F), PartPose.offset(-58.5F, -81.5F, -86.5F));
        chassis.addOrReplaceChild("right_front_fender_cap", CubeListBuilder.create().texOffs(1517, 553).addBox(-8.5F, -1.5F, -32.5F, 17F, 3F, 65F), PartPose.offset(58.5F, -81.5F, -86.5F));
        chassis.addOrReplaceChild("left_front_fender_flare", CubeListBuilder.create().texOffs(601, 553).addBox(-3F, -3F, -32.5F, 6F, 6F, 65F), PartPose.offset(-70F, -65F, -86.5F));
        chassis.addOrReplaceChild("right_front_fender_flare", CubeListBuilder.create().texOffs(745, 553).addBox(-3F, -3F, -32.5F, 6F, 6F, 65F), PartPose.offset(70F, -65F, -86.5F));
        chassis.addOrReplaceChild("nose_body", CubeListBuilder.create().texOffs(1, 761).addBox(-66F, -17F, -6F, 132F, 34F, 12F), PartPose.offset(0F, -63F, -125F));
        chassis.addOrReplaceChild("nose_brow", CubeListBuilder.create().texOffs(783, 915).addBox(-66F, -1.5F, -6F, 132F, 3F, 12F), PartPose.offset(0F, -81.5F, -125F));
        chassis.addOrReplaceChild("front_bumper_main", CubeListBuilder.create().texOffs(961, 852).addBox(-70F, -5.5F, -9F, 140F, 11F, 18F), PartPose.offset(0F, -40.5F, -129F));
        chassis.addOrReplaceChild("front_bumper_skid", CubeListBuilder.create().texOffs(1073, 915).addBox(-40F, -2F, -5F, 80F, 4F, 10F), PartPose.offset(0F, -33F, -129F));
        chassis.addOrReplaceChild("front_grille", CubeListBuilder.create().texOffs(1521, 886).addBox(-42F, -8.5F, -1F, 84F, 17F, 2F), PartPose.offset(0F, -70.5F, -132F));
        chassis.addOrReplaceChild("front_lower_intake", CubeListBuilder.create().texOffs(885, 934).addBox(-30F, -4F, -1F, 60F, 8F, 2F), PartPose.offset(0F, -53F, -132F));
        chassis.addOrReplaceChild("left_headlamp_bezel", CubeListBuilder.create().texOffs(1255, 915).addBox(-10.5F, -6F, -1F, 21F, 12F, 2F), PartPose.offset(-54.5F, -73F, -132F));
        chassis.addOrReplaceChild("right_headlamp_bezel", CubeListBuilder.create().texOffs(1303, 915).addBox(-10.5F, -6F, -1F, 21F, 12F, 2F), PartPose.offset(54.5F, -73F, -132F));
        chassis.addOrReplaceChild("left_tow_eye", CubeListBuilder.create().texOffs(1533, 948).addBox(-4F, -2.5F, -1F, 8F, 5F, 2F), PartPose.offset(-34F, -39.5F, -139F));
        chassis.addOrReplaceChild("right_tow_eye", CubeListBuilder.create().texOffs(1555, 948).addBox(-4F, -2.5F, -1F, 8F, 5F, 2F), PartPose.offset(34F, -39.5F, -139F));
        chassis.addOrReplaceChild("front_number_plate", CubeListBuilder.create().texOffs(1945, 934).addBox(-12F, -3F, -0.5F, 24F, 6F, 1F), PartPose.offset(0F, -55F, -133.5F));
        chassis.addOrReplaceChild("front_firewall", CubeListBuilder.create().texOffs(1497, 761).addBox(-58F, -19F, -2F, 116F, 38F, 4F), PartPose.offset(0F, -67F, -52F));
        chassis.addOrReplaceChild("left_windshield_pillar", CubeListBuilder.create().texOffs(2019, 465).addBox(-4.5F, -23F, -2.5F, 9F, 46F, 5F), PartPose.offset(-60.5F, -109F, -51.5F));
        chassis.addOrReplaceChild("right_windshield_pillar", CubeListBuilder.create().texOffs(2013, 258).addBox(-4.5F, -23F, -2.5F, 9F, 46F, 5F), PartPose.offset(60.5F, -109F, -51.5F));
        chassis.addOrReplaceChild("windshield_lower_frame", CubeListBuilder.create().texOffs(1, 948).addBox(-56F, -1.5F, -2.5F, 112F, 3F, 5F), PartPose.offset(0F, -87.5F, -51.5F));
        chassis.addOrReplaceChild("windshield_upper_frame", CubeListBuilder.create().texOffs(1329, 934).addBox(-56F, -2F, -2.5F, 112F, 4F, 5F), PartPose.offset(0F, -130F, -51.5F));
        chassis.addOrReplaceChild("cab_rear_lower", CubeListBuilder.create().texOffs(1173, 761).addBox(-56F, -19F, -3F, 112F, 38F, 6F), PartPose.offset(0F, -69F, 37F));
        chassis.addOrReplaceChild("left_rear_cab_pillar", CubeListBuilder.create().texOffs(1945, 258).addBox(-4.5F, -39F, -3.5F, 9F, 78F, 7F), PartPose.offset(-60.5F, -93F, 36.5F));
        chassis.addOrReplaceChild("right_rear_cab_pillar", CubeListBuilder.create().texOffs(1979, 258).addBox(-4.5F, -39F, -3.5F, 9F, 78F, 7F), PartPose.offset(60.5F, -93F, 36.5F));
        chassis.addOrReplaceChild("rear_window_sill", CubeListBuilder.create().texOffs(1091, 934).addBox(-56F, -1.5F, -3F, 112F, 3F, 6F), PartPose.offset(0F, -89.5F, 37F));
        chassis.addOrReplaceChild("rear_window_header", CubeListBuilder.create().texOffs(647, 934).addBox(-56F, -2F, -3F, 112F, 4F, 6F), PartPose.offset(0F, -130F, 37F));
        chassis.addOrReplaceChild("roof_main", CubeListBuilder.create().texOffs(1175, 258).addBox(-65F, -2.5F, -47F, 130F, 5F, 94F), PartPose.offset(0F, -134.5F, -7F));
        chassis.addOrReplaceChild("roof_inset", CubeListBuilder.create().texOffs(1531, 368).addBox(-57F, -1.5F, -43F, 114F, 3F, 86F), PartPose.offset(0F, -138.5F, -7F));
        chassis.addOrReplaceChild("left_roof_rail_mount_front", CubeListBuilder.create().texOffs(1707, 934).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F), PartPose.offset(-53F, -141.5F, -40F));
        chassis.addOrReplaceChild("right_roof_rail_mount_front", CubeListBuilder.create().texOffs(1733, 934).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F), PartPose.offset(53F, -141.5F, -40F));
        chassis.addOrReplaceChild("left_roof_rail_mount_rear", CubeListBuilder.create().texOffs(1759, 934).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F), PartPose.offset(-53F, -141.5F, 29F));
        chassis.addOrReplaceChild("right_roof_rail_mount_rear", CubeListBuilder.create().texOffs(1785, 934).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F), PartPose.offset(53F, -141.5F, 29F));
        chassis.addOrReplaceChild("left_roof_rail", CubeListBuilder.create().texOffs(1691, 465).addBox(-3F, -1.5F, -37.5F, 6F, 3F, 75F), PartPose.offset(-53F, -144.5F, -5.5F));
        chassis.addOrReplaceChild("right_roof_rail", CubeListBuilder.create().texOffs(1855, 465).addBox(-3F, -1.5F, -37.5F, 6F, 3F, 75F), PartPose.offset(53F, -144.5F, -5.5F));
        chassis.addOrReplaceChild("roof_rack_crossbar_0", CubeListBuilder.create().texOffs(463, 948).addBox(-50F, -1.5F, -2F, 100F, 3F, 4F), PartPose.offset(0F, -144.5F, -30F));
        chassis.addOrReplaceChild("roof_rack_crossbar_1", CubeListBuilder.create().texOffs(673, 948).addBox(-50F, -1.5F, -2F, 100F, 3F, 4F), PartPose.offset(0F, -144.5F, 20F));
        chassis.addOrReplaceChild("rear_undertray", CubeListBuilder.create().texOffs(1625, 258).addBox(-41F, -9.5F, -38.5F, 82F, 19F, 77F), PartPose.offset(0F, -51.5F, 78.5F));
        chassis.addOrReplaceChild("bed_floor", CubeListBuilder.create().texOffs(405, 368).addBox(-64F, -1.5F, -45F, 128F, 3F, 90F), PartPose.offset(0F, -63.5F, 85F));
        chassis.addOrReplaceChild("rear_end_lower", CubeListBuilder.create().texOffs(1279, 852).addBox(-64F, -8F, -6.5F, 128F, 16F, 13F), PartPose.offset(0F, -54F, 123.5F));
        chassis.addOrReplaceChild("left_rear_body_forward_corner", CubeListBuilder.create().texOffs(499, 886).addBox(-11.5F, -8F, -5.5F, 23F, 16F, 11F), PartPose.offset(-52.5F, -54F, 45.5F));
        chassis.addOrReplaceChild("right_rear_body_forward_corner", CubeListBuilder.create().texOffs(569, 886).addBox(-11.5F, -8F, -5.5F, 23F, 16F, 11F), PartPose.offset(52.5F, -54F, 45.5F));
        chassis.addOrReplaceChild("left_bed_side_panel", CubeListBuilder.create().texOffs(1363, 1).addBox(-4F, -11.5F, -45F, 8F, 23F, 90F), PartPose.offset(-60F, -76.5F, 85F));
        chassis.addOrReplaceChild("right_bed_side_panel", CubeListBuilder.create().texOffs(1561, 1).addBox(-4F, -11.5F, -45F, 8F, 23F, 90F), PartPose.offset(60F, -76.5F, 85F));
        chassis.addOrReplaceChild("left_bed_top_rail", CubeListBuilder.create().texOffs(843, 368).addBox(-5.5F, -1.5F, -45F, 11F, 3F, 90F), PartPose.offset(-60.5F, -89.5F, 85F));
        chassis.addOrReplaceChild("right_bed_top_rail", CubeListBuilder.create().texOffs(1047, 368).addBox(-5.5F, -1.5F, -45F, 11F, 3F, 90F), PartPose.offset(60.5F, -89.5F, 85F));
        chassis.addOrReplaceChild("left_rear_fender_flare", CubeListBuilder.create().texOffs(305, 553).addBox(-3.5F, -3.5F, -33F, 7F, 7F, 66F), PartPose.offset(-67.5F, -65.5F, 84F));
        chassis.addOrReplaceChild("right_rear_fender_flare", CubeListBuilder.create().texOffs(453, 553).addBox(-3.5F, -3.5F, -33F, 7F, 7F, 66F), PartPose.offset(67.5F, -65.5F, 84F));
        chassis.addOrReplaceChild("left_bed_wheel_well", CubeListBuilder.create().texOffs(1933, 368).addBox(-4.5F, -5F, -24F, 9F, 10F, 48F), PartPose.offset(-51.5F, -70F, 84F));
        chassis.addOrReplaceChild("right_bed_wheel_well", CubeListBuilder.create().texOffs(1809, 633).addBox(-4.5F, -5F, -24F, 9F, 10F, 48F), PartPose.offset(51.5F, -70F, 84F));
        chassis.addOrReplaceChild("bed_front_bulkhead", CubeListBuilder.create().texOffs(1, 886).addBox(-56F, -11.5F, -2F, 112F, 23F, 4F), PartPose.offset(0F, -76.5F, 42F));
        chassis.addOrReplaceChild("left_rear_bed_pillar", CubeListBuilder.create().texOffs(901, 852).addBox(-5F, -13F, -2F, 10F, 26F, 4F), PartPose.offset(-60F, -78F, 132F));
        chassis.addOrReplaceChild("right_rear_bed_pillar", CubeListBuilder.create().texOffs(931, 852).addBox(-5F, -13F, -2F, 10F, 26F, 4F), PartPose.offset(60F, -78F, 132F));
        chassis.addOrReplaceChild("left_tail_light_bezel", CubeListBuilder.create().texOffs(2029, 553).addBox(-4F, -10.5F, -0.5F, 8F, 21F, 1F), PartPose.offset(-60F, -77.5F, 134.5F));
        chassis.addOrReplaceChild("right_tail_light_bezel", CubeListBuilder.create().texOffs(2027, 761).addBox(-4F, -10.5F, -0.5F, 8F, 21F, 1F), PartPose.offset(60F, -77.5F, 134.5F));
        chassis.addOrReplaceChild("rear_bumper", CubeListBuilder.create().texOffs(1041, 886).addBox(-68F, -4.5F, -6.5F, 136F, 9F, 13F), PartPose.offset(0F, -41.5F, 132.5F));
        chassis.addOrReplaceChild("rear_bumper_top_tread", CubeListBuilder.create().texOffs(391, 934).addBox(-44F, -1F, -4.5F, 88F, 2F, 9F), PartPose.offset(0F, -47F, 134.5F));
        chassis.addOrReplaceChild("hitch_receiver", CubeListBuilder.create().texOffs(1351, 915).addBox(-5F, -2.5F, -4.5F, 10F, 5F, 9F), PartPose.offset(0F, -34.5F, 136.5F));
        PartDefinition interior = truck.addOrReplaceChild("interior", CubeListBuilder.create(), PartPose.offset(0F, -48F, 0F));
        interior.addOrReplaceChild("floor_carpet", CubeListBuilder.create().texOffs(1, 465).addBox(-57F, -1F, -42F, 114F, 2F, 84F), PartPose.offset(0F, -1F, -8F));
        interior.addOrReplaceChild("dashboard_main", CubeListBuilder.create().texOffs(1563, 852).addBox(-55F, -6.5F, -8F, 110F, 13F, 16F), PartPose.offset(0F, -31.5F, -42F));
        interior.addOrReplaceChild("dashboard_top", CubeListBuilder.create().texOffs(1695, 886).addBox(-55F, -1F, -7.5F, 110F, 2F, 15F), PartPose.offset(0F, -39F, -41.5F));
        interior.addOrReplaceChild("driver_cluster", CubeListBuilder.create().texOffs(1565, 934).addBox(-17F, -3.5F, -1F, 34F, 7F, 2F), PartPose.offset(-29F, -39.5F, -33F));
        interior.addOrReplaceChild("central_infotainment", CubeListBuilder.create().texOffs(587, 934).addBox(-8F, -4.5F, -1F, 16F, 9F, 2F), PartPose.offset(0F, -35.5F, -33F));
        interior.addOrReplaceChild("passenger_glovebox", CubeListBuilder.create().texOffs(1639, 934).addBox(-16F, -4F, -0.5F, 32F, 8F, 1F), PartPose.offset(31F, -30F, -33.5F));
        interior.addOrReplaceChild("left_seat_rail_0", CubeListBuilder.create().texOffs(1983, 809).addBox(-3F, -4F, -12F, 6F, 8F, 24F), PartPose.offset(-42F, -6F, 5F));
        interior.addOrReplaceChild("left_seat_rail_1", CubeListBuilder.create().texOffs(715, 852).addBox(-3F, -4F, -12F, 6F, 8F, 24F), PartPose.offset(-16F, -6F, 5F));
        interior.addOrReplaceChild("left_seat_base", CubeListBuilder.create().texOffs(1585, 809).addBox(-22F, -2F, -14.5F, 44F, 4F, 29F), PartPose.offset(-29F, -12F, 6.5F));
        interior.addOrReplaceChild("left_seat_cushion", CubeListBuilder.create().texOffs(961, 809).addBox(-22F, -3F, -14.5F, 44F, 6F, 29F), PartPose.offset(-29F, -17F, 6.5F));
        interior.addOrReplaceChild("left_seat_back", CubeListBuilder.create().texOffs(1373, 809).addBox(-22F, -13F, -4F, 44F, 26F, 8F), PartPose.offset(-29F, -33F, 20F));
        interior.addOrReplaceChild("left_headrest_post_0", CubeListBuilder.create().texOffs(175, 958).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offset(-37.5F, -47.5F, 19.5F));
        interior.addOrReplaceChild("left_headrest_post_1", CubeListBuilder.create().texOffs(189, 958).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offset(-20.5F, -47.5F, 19.5F));
        interior.addOrReplaceChild("left_headrest", CubeListBuilder.create().texOffs(519, 915).addBox(-14F, -4.5F, -4F, 28F, 9F, 8F), PartPose.offset(-29F, -53.5F, 20F));
        interior.addOrReplaceChild("left_belt_buckle", CubeListBuilder.create().texOffs(1947, 948).addBox(-0.5F, -1.5F, -2F, 1F, 3F, 4F), PartPose.offset(-7.5F, -21.5F, 13F));
        interior.addOrReplaceChild("right_seat_rail_0", CubeListBuilder.create().texOffs(777, 852).addBox(-3F, -4F, -12F, 6F, 8F, 24F), PartPose.offset(16F, -6F, 5F));
        interior.addOrReplaceChild("right_seat_rail_1", CubeListBuilder.create().texOffs(839, 852).addBox(-3F, -4F, -12F, 6F, 8F, 24F), PartPose.offset(42F, -6F, 5F));
        interior.addOrReplaceChild("right_seat_base", CubeListBuilder.create().texOffs(1733, 809).addBox(-22F, -2F, -14.5F, 44F, 4F, 29F), PartPose.offset(29F, -12F, 6.5F));
        interior.addOrReplaceChild("right_seat_cushion", CubeListBuilder.create().texOffs(1109, 809).addBox(-22F, -3F, -14.5F, 44F, 6F, 29F), PartPose.offset(29F, -17F, 6.5F));
        interior.addOrReplaceChild("right_seat_back", CubeListBuilder.create().texOffs(1479, 809).addBox(-22F, -13F, -4F, 44F, 26F, 8F), PartPose.offset(29F, -33F, 20F));
        interior.addOrReplaceChild("right_headrest_post_0", CubeListBuilder.create().texOffs(203, 958).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offset(20.5F, -47.5F, 19.5F));
        interior.addOrReplaceChild("right_headrest_post_1", CubeListBuilder.create().texOffs(217, 958).addBox(-1.5F, -1.5F, -1.5F, 3F, 3F, 3F), PartPose.offset(37.5F, -47.5F, 19.5F));
        interior.addOrReplaceChild("right_headrest", CubeListBuilder.create().texOffs(593, 915).addBox(-14F, -4.5F, -4F, 28F, 9F, 8F), PartPose.offset(29F, -53.5F, 20F));
        interior.addOrReplaceChild("right_belt_buckle", CubeListBuilder.create().texOffs(1959, 948).addBox(-0.5F, -1.5F, -2F, 1F, 3F, 4F), PartPose.offset(7.5F, -21.5F, 13F));
        interior.addOrReplaceChild("center_console", CubeListBuilder.create().texOffs(1221, 553).addBox(-5F, -8F, -27F, 10F, 16F, 54F), PartPose.offset(0F, -10F, 0F));
        interior.addOrReplaceChild("console_padded_armrest", CubeListBuilder.create().texOffs(639, 886).addBox(-5F, -1.5F, -11F, 10F, 3F, 22F), PartPose.offset(0F, -19.5F, 16F));
        interior.addOrReplaceChild("gear_lever", CubeListBuilder.create().texOffs(2039, 1).addBox(-1F, -3.5F, -1F, 2F, 7F, 2F), PartPose.offset(0F, -21.5F, -14F));
        interior.addOrReplaceChild("gear_knob", CubeListBuilder.create().texOffs(1863, 934).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F), PartPose.offset(0F, -26.5F, -14F));
        interior.addOrReplaceChild("steering_column", CubeListBuilder.create().texOffs(1577, 948).addBox(-2F, -2F, -1.5F, 4F, 4F, 3F), PartPose.offset(-29F, -37F, -30.5F));
        interior.addOrReplaceChild("steering_hub", CubeListBuilder.create().texOffs(1889, 934).addBox(-4F, -3F, -1.5F, 8F, 6F, 3F), PartPose.offset(-29F, -38F, -27.5F));
        interior.addOrReplaceChild("steering_top", CubeListBuilder.create().texOffs(1971, 948).addBox(-8F, -1.5F, -1.5F, 16F, 3F, 3F), PartPose.offset(-29F, -45.5F, -27.5F));
        interior.addOrReplaceChild("steering_bottom", CubeListBuilder.create().texOffs(1, 958).addBox(-8F, -1.5F, -1.5F, 16F, 3F, 3F), PartPose.offset(-29F, -30.5F, -27.5F));
        interior.addOrReplaceChild("steering_side_0", CubeListBuilder.create().texOffs(2033, 703).addBox(-1.5F, -6F, -1.5F, 3F, 12F, 3F), PartPose.offset(-38.5F, -38F, -27.5F));
        interior.addOrReplaceChild("steering_side_1", CubeListBuilder.create().texOffs(2021, 886).addBox(-1.5F, -6F, -1.5F, 3F, 12F, 3F), PartPose.offset(-19.5F, -38F, -27.5F));
        interior.addOrReplaceChild("steering_spoke_0", CubeListBuilder.create().texOffs(567, 958).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F), PartPose.offset(-35F, -37F, -27.5F));
        interior.addOrReplaceChild("steering_spoke_1", CubeListBuilder.create().texOffs(583, 958).addBox(-2F, -1F, -1.5F, 4F, 2F, 3F), PartPose.offset(-23F, -37F, -27.5F));
        interior.addOrReplaceChild("pedal_0", CubeListBuilder.create().texOffs(499, 958).addBox(-3F, -1.5F, -1F, 6F, 3F, 2F), PartPose.offset(-34F, -10.5F, -43F));
        interior.addOrReplaceChild("pedal_1", CubeListBuilder.create().texOffs(517, 958).addBox(-3F, -1.5F, -1F, 6F, 3F, 2F), PartPose.offset(-21F, -10.5F, -43F));
        PartDefinition fixed_glass = truck.addOrReplaceChild("fixed_glass", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        fixed_glass.addOrReplaceChild("windscreen_glass", CubeListBuilder.create().texOffs(1739, 761).addBox(-55F, -19.5F, -1F, 110F, 39F, 2F), PartPose.offset(0F, -108.5F, -51F));
        fixed_glass.addOrReplaceChild("rear_window_glass", CubeListBuilder.create().texOffs(289, 809).addBox(-55F, -18.5F, -1F, 110F, 37F, 2F), PartPose.offset(0F, -109.5F, 37F));
        PartDefinition left_door = truck.addOrReplaceChild("left_door", CubeListBuilder.create(), PartPose.offset(-64F, -55F, -46F));
        left_door.addOrReplaceChild("left_door_skin", CubeListBuilder.create().texOffs(1, 258).addBox(-2.5F, -15.5F, -38.5F, 5F, 31F, 77F), PartPose.offset(2.5F, -15.5F, 38.5F));
        left_door.addOrReplaceChild("left_door_inner_card", CubeListBuilder.create().texOffs(1251, 368).addBox(-1F, -11.5F, -33.5F, 2F, 23F, 67F), PartPose.offset(6F, -16.5F, 40.5F));
        left_door.addOrReplaceChild("left_door_lower_moulding", CubeListBuilder.create().texOffs(1, 553).addBox(-1F, -2.5F, -36.5F, 2F, 5F, 73F), PartPose.offset(-1F, -3.5F, 38.5F));
        left_door.addOrReplaceChild("left_door_front_frame", CubeListBuilder.create().texOffs(2007, 553).addBox(-2.5F, -21.5F, -2.5F, 5F, 43F, 5F), PartPose.offset(2.5F, -52.5F, 2.5F));
        left_door.addOrReplaceChild("left_door_back_frame", CubeListBuilder.create().texOffs(1995, 633).addBox(-2.5F, -21.5F, -2.5F, 5F, 43F, 5F), PartPose.offset(2.5F, -52.5F, 74.5F));
        left_door.addOrReplaceChild("left_door_top_frame", CubeListBuilder.create().texOffs(1359, 465).addBox(-2.5F, -1F, -38.5F, 5F, 2F, 77F), PartPose.offset(2.5F, -75F, 38.5F));
        left_door.addOrReplaceChild("left_outside_handle", CubeListBuilder.create().texOffs(1941, 915).addBox(-1F, -1.5F, -4.5F, 2F, 3F, 9F), PartPose.offset(-1F, -25.5F, 68.5F));
        left_door.addOrReplaceChild("left_inside_handle", CubeListBuilder.create().texOffs(2021, 915).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F), PartPose.offset(8F, -25.5F, 66F));
        left_door.addOrReplaceChild("left_inside_armrest", CubeListBuilder.create().texOffs(1947, 703).addBox(-1F, -1.5F, -20F, 2F, 3F, 40F), PartPose.offset(8F, -15.5F, 40F));
        left_door.addOrReplaceChild("left_mirror_arm", CubeListBuilder.create().texOffs(1811, 934).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F), PartPose.offset(-3F, -38.5F, 10F));
        left_door.addOrReplaceChild("left_mirror_housing", CubeListBuilder.create().texOffs(1341, 886).addBox(-3.5F, -4.5F, -5.5F, 7F, 9F, 11F), PartPose.offset(-9.5F, -39.5F, 10.5F));
        left_door.addOrReplaceChild("left_mirror_glass", CubeListBuilder.create().texOffs(147, 958).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F), PartPose.offset(-9.5F, -39.5F, 16.5F));
        PartDefinition right_door = truck.addOrReplaceChild("right_door", CubeListBuilder.create(), PartPose.offset(64F, -55F, -46F));
        right_door.addOrReplaceChild("right_door_skin", CubeListBuilder.create().texOffs(167, 258).addBox(-2.5F, -15.5F, -38.5F, 5F, 31F, 77F), PartPose.offset(-2.5F, -15.5F, 38.5F));
        right_door.addOrReplaceChild("right_door_inner_card", CubeListBuilder.create().texOffs(1391, 368).addBox(-1F, -11.5F, -33.5F, 2F, 23F, 67F), PartPose.offset(-6F, -16.5F, 40.5F));
        right_door.addOrReplaceChild("right_door_lower_moulding", CubeListBuilder.create().texOffs(153, 553).addBox(-1F, -2.5F, -36.5F, 2F, 5F, 73F), PartPose.offset(1F, -3.5F, 38.5F));
        right_door.addOrReplaceChild("right_door_front_frame", CubeListBuilder.create().texOffs(2017, 633).addBox(-2.5F, -21.5F, -2.5F, 5F, 43F, 5F), PartPose.offset(-2.5F, -52.5F, 2.5F));
        right_door.addOrReplaceChild("right_door_back_frame", CubeListBuilder.create().texOffs(1799, 703).addBox(-2.5F, -21.5F, -2.5F, 5F, 43F, 5F), PartPose.offset(-2.5F, -52.5F, 74.5F));
        right_door.addOrReplaceChild("right_door_top_frame", CubeListBuilder.create().texOffs(1525, 465).addBox(-2.5F, -1F, -38.5F, 5F, 2F, 77F), PartPose.offset(-2.5F, -75F, 38.5F));
        right_door.addOrReplaceChild("right_outside_handle", CubeListBuilder.create().texOffs(1965, 915).addBox(-1F, -1.5F, -4.5F, 2F, 3F, 9F), PartPose.offset(1F, -25.5F, 68.5F));
        right_door.addOrReplaceChild("right_inside_handle", CubeListBuilder.create().texOffs(625, 934).addBox(-1F, -1.5F, -4F, 2F, 3F, 8F), PartPose.offset(-8F, -25.5F, 66F));
        right_door.addOrReplaceChild("right_inside_armrest", CubeListBuilder.create().texOffs(1411, 761).addBox(-1F, -1.5F, -20F, 2F, 3F, 40F), PartPose.offset(-8F, -15.5F, 40F));
        right_door.addOrReplaceChild("right_mirror_arm", CubeListBuilder.create().texOffs(1837, 934).addBox(-3F, -1.5F, -3F, 6F, 3F, 6F), PartPose.offset(3F, -38.5F, 10F));
        right_door.addOrReplaceChild("right_mirror_housing", CubeListBuilder.create().texOffs(1379, 886).addBox(-3.5F, -4.5F, -5.5F, 7F, 9F, 11F), PartPose.offset(9.5F, -39.5F, 10.5F));
        right_door.addOrReplaceChild("right_mirror_glass", CubeListBuilder.create().texOffs(161, 958).addBox(-2.5F, -2.5F, -0.5F, 5F, 5F, 1F), PartPose.offset(9.5F, -39.5F, 16.5F));
        PartDefinition left_door_glass = truck.addOrReplaceChild("left_door_glass", CubeListBuilder.create(), PartPose.offset(-64F, -55F, -46F));
        left_door_glass.addOrReplaceChild("left_window", CubeListBuilder.create().texOffs(1759, 1).addBox(-1F, -21.5F, -33.5F, 2F, 43F, 67F), PartPose.offset(3F, -52.5F, 38.5F));
        PartDefinition right_door_glass = truck.addOrReplaceChild("right_door_glass", CubeListBuilder.create(), PartPose.offset(64F, -55F, -46F));
        right_door_glass.addOrReplaceChild("right_window", CubeListBuilder.create().texOffs(1899, 1).addBox(-1F, -21.5F, -33.5F, 2F, 43F, 67F), PartPose.offset(-3F, -52.5F, 38.5F));
        PartDefinition tailgate = truck.addOrReplaceChild("tailgate", CubeListBuilder.create(), PartPose.offset(0F, -65F, 134F));
        tailgate.addOrReplaceChild("tailgate_main", CubeListBuilder.create().texOffs(1817, 852).addBox(-54F, -11.5F, -2F, 108F, 23F, 4F), PartPose.offset(0F, -11.5F, -2F));
        tailgate.addOrReplaceChild("tailgate_top_cap", CubeListBuilder.create().texOffs(237, 948).addBox(-54F, -1.5F, -2F, 108F, 3F, 4F), PartPose.offset(0F, -24.5F, -2F));
        tailgate.addOrReplaceChild("tailgate_handle", CubeListBuilder.create().texOffs(461, 958).addBox(-8F, -1.5F, -1F, 16F, 3F, 2F), PartPose.offset(0F, -15.5F, 1F));
        tailgate.addOrReplaceChild("tailgate_number_plate", CubeListBuilder.create().texOffs(1997, 934).addBox(-12F, -3F, -0.5F, 24F, 6F, 1F), PartPose.offset(0F, -7F, 0.5F));
        PartDefinition headlights = truck.addOrReplaceChild("headlights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        headlights.addOrReplaceChild("left_headlamp_lens", CubeListBuilder.create().texOffs(1011, 934).addBox(-8.5F, -4F, -1F, 17F, 8F, 2F), PartPose.offset(-54.5F, -73F, -134F));
        headlights.addOrReplaceChild("right_headlamp_lens", CubeListBuilder.create().texOffs(1051, 934).addBox(-8.5F, -4F, -1F, 17F, 8F, 2F), PartPose.offset(54.5F, -73F, -134F));
        headlights.addOrReplaceChild("left_front_amber_marker", CubeListBuilder.create().texOffs(535, 958).addBox(-2.5F, -1.5F, -1F, 5F, 3F, 2F), PartPose.offset(-62.5F, -65.5F, -132F));
        headlights.addOrReplaceChild("right_front_amber_marker", CubeListBuilder.create().texOffs(551, 958).addBox(-2.5F, -1.5F, -1F, 5F, 3F, 2F), PartPose.offset(62.5F, -65.5F, -132F));
        PartDefinition taillights = truck.addOrReplaceChild("taillights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        taillights.addOrReplaceChild("left_tail_light_red", CubeListBuilder.create().texOffs(1989, 915).addBox(-3F, -5.5F, -0.5F, 6F, 11F, 1F), PartPose.offset(-60F, -81.5F, 135.5F));
        taillights.addOrReplaceChild("right_tail_light_red", CubeListBuilder.create().texOffs(2005, 915).addBox(-3F, -5.5F, -0.5F, 6F, 11F, 1F), PartPose.offset(60F, -81.5F, 135.5F));
        PartDefinition reverse_lights = truck.addOrReplaceChild("reverse_lights", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        reverse_lights.addOrReplaceChild("left_tail_light_reverse", CubeListBuilder.create().texOffs(1593, 948).addBox(-3F, -3F, -0.5F, 6F, 6F, 1F), PartPose.offset(-60F, -72F, 135.5F));
        reverse_lights.addOrReplaceChild("right_tail_light_reverse", CubeListBuilder.create().texOffs(1609, 948).addBox(-3F, -3F, -0.5F, 6F, 6F, 1F), PartPose.offset(60F, -72F, 135.5F));
        PartDefinition cargo_1 = truck.addOrReplaceChild("cargo_1", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        cargo_1.addOrReplaceChild("olive_kit_body", CubeListBuilder.create().texOffs(1653, 703).addBox(-20F, -9F, -16F, 40F, 18F, 32F), PartPose.offset(-25F, -74F, 63F));
        cargo_1.addOrReplaceChild("olive_kit_lid", CubeListBuilder.create().texOffs(807, 809).addBox(-21F, -1.5F, -17F, 42F, 3F, 34F), PartPose.offset(-25F, -84.5F, 63F));
        cargo_1.addOrReplaceChild("olive_kit_latch_0", CubeListBuilder.create().texOffs(2039, 633).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(-39.5F, -80.5F, 46.5F));
        cargo_1.addOrReplaceChild("olive_kit_latch_1", CubeListBuilder.create().texOffs(231, 958).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(-10.5F, -80.5F, 46.5F));
        cargo_1.addOrReplaceChild("olive_kit_handle", CubeListBuilder.create().texOffs(599, 958).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F), PartPose.offset(-25F, -76F, 79.5F));
        cargo_1.addOrReplaceChild("charcoal_case_body", CubeListBuilder.create().texOffs(1501, 703).addBox(-21.5F, -10.5F, -16F, 43F, 21F, 32F), PartPose.offset(21.5F, -75.5F, 63F));
        cargo_1.addOrReplaceChild("charcoal_case_lid", CubeListBuilder.create().texOffs(647, 809).addBox(-22.5F, -1.5F, -17F, 45F, 3F, 34F), PartPose.offset(21.5F, -87.5F, 63F));
        cargo_1.addOrReplaceChild("charcoal_case_latch_0", CubeListBuilder.create().texOffs(241, 958).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(5.5F, -83.5F, 46.5F));
        cargo_1.addOrReplaceChild("charcoal_case_latch_1", CubeListBuilder.create().texOffs(251, 958).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(37.5F, -83.5F, 46.5F));
        cargo_1.addOrReplaceChild("charcoal_case_handle", CubeListBuilder.create().texOffs(623, 958).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F), PartPose.offset(21F, -79F, 79.5F));
        PartDefinition cargo_2 = truck.addOrReplaceChild("cargo_2", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        cargo_2.addOrReplaceChild("gray_supplies_body", CubeListBuilder.create().texOffs(1, 703).addBox(-20F, -10F, -18F, 40F, 20F, 36F), PartPose.offset(-25F, -75F, 102F));
        cargo_2.addOrReplaceChild("gray_supplies_lid", CubeListBuilder.create().texOffs(1, 809).addBox(-21F, -1.5F, -19F, 42F, 3F, 38F), PartPose.offset(-25F, -86.5F, 102F));
        cargo_2.addOrReplaceChild("gray_supplies_latch_0", CubeListBuilder.create().texOffs(261, 958).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(-39.5F, -82.5F, 83.5F));
        cargo_2.addOrReplaceChild("gray_supplies_latch_1", CubeListBuilder.create().texOffs(271, 958).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(-10.5F, -82.5F, 83.5F));
        cargo_2.addOrReplaceChild("gray_supplies_handle", CubeListBuilder.create().texOffs(647, 958).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F), PartPose.offset(-25F, -78F, 120.5F));
        cargo_2.addOrReplaceChild("tan_supply_case_body", CubeListBuilder.create().texOffs(515, 809).addBox(-21.5F, -8.5F, -11F, 43F, 17F, 22F), PartPose.offset(21.5F, -73.5F, 95F));
        cargo_2.addOrReplaceChild("tan_supply_case_lid", CubeListBuilder.create().texOffs(235, 886).addBox(-22.5F, -1.5F, -12F, 45F, 3F, 24F), PartPose.offset(21.5F, -83.5F, 95F));
        cargo_2.addOrReplaceChild("tan_supply_case_latch_0", CubeListBuilder.create().texOffs(281, 958).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(5.5F, -79.5F, 83.5F));
        cargo_2.addOrReplaceChild("tan_supply_case_latch_1", CubeListBuilder.create().texOffs(291, 958).addBox(-1.5F, -2.5F, -0.5F, 3F, 5F, 1F), PartPose.offset(37.5F, -79.5F, 83.5F));
        cargo_2.addOrReplaceChild("tan_supply_case_handle", CubeListBuilder.create().texOffs(671, 958).addBox(-5F, -1F, -0.5F, 10F, 2F, 1F), PartPose.offset(21F, -75F, 106.5F));
        PartDefinition cargo_3 = truck.addOrReplaceChild("cargo_3", CubeListBuilder.create(), PartPose.offset(0F, 0F, 0F));
        cargo_3.addOrReplaceChild("upper_duffel", CubeListBuilder.create().texOffs(163, 809).addBox(-18F, -7F, -13F, 36F, 14F, 26F), PartPose.offset(-25F, -93F, 63F));
        cargo_3.addOrReplaceChild("duffel_strap_0", CubeListBuilder.create().texOffs(301, 958).addBox(-18F, -1F, -1.5F, 36F, 2F, 3F), PartPose.offset(-25F, -101F, 55.5F));
        cargo_3.addOrReplaceChild("duffel_strap_1", CubeListBuilder.create().texOffs(381, 958).addBox(-18F, -1F, -1.5F, 36F, 2F, 3F), PartPose.offset(-25F, -101F, 71.5F));
        cargo_3.addOrReplaceChild("stack_toolbox", CubeListBuilder.create().texOffs(1257, 809).addBox(-17F, -6F, -11.5F, 34F, 12F, 23F), PartPose.offset(21F, -95F, 63.5F));
        cargo_3.addOrReplaceChild("stack_toolbox_lid", CubeListBuilder.create().texOffs(375, 886).addBox(-18F, -1F, -12.5F, 36F, 2F, 25F), PartPose.offset(21F, -102F, 63.5F));
        cargo_3.addOrReplaceChild("stack_toolbox_handle", CubeListBuilder.create().texOffs(925, 948).addBox(-5F, -1F, -2.5F, 10F, 2F, 5F), PartPose.offset(21F, -104F, 62.5F));
        cargo_3.addOrReplaceChild("red_supply_can", CubeListBuilder.create().texOffs(1965, 761).addBox(-8.5F, -11F, -6.5F, 17F, 22F, 13F), PartPose.offset(12.5F, -76F, 116.5F));
        cargo_3.addOrReplaceChild("can_handle_left", CubeListBuilder.create().texOffs(1913, 934).addBox(-1F, -1.5F, -2.5F, 2F, 3F, 5F), PartPose.offset(6F, -88.5F, 116.5F));
        cargo_3.addOrReplaceChild("can_handle_right", CubeListBuilder.create().texOffs(1929, 934).addBox(-1F, -1.5F, -2.5F, 2F, 3F, 5F), PartPose.offset(19F, -88.5F, 116.5F));
        cargo_3.addOrReplaceChild("can_handle_top", CubeListBuilder.create().texOffs(883, 948).addBox(-7.5F, -1F, -2.5F, 15F, 2F, 5F), PartPose.offset(12.5F, -91F, 116.5F));
        cargo_3.addOrReplaceChild("can_cap", CubeListBuilder.create().texOffs(131, 958).addBox(-2F, -1.5F, -1.5F, 4F, 3F, 3F), PartPose.offset(19F, -88.5F, 111.5F));
        PartDefinition front_left_wheel = truck.addOrReplaceChild("front_left_wheel", CubeListBuilder.create(), PartPose.offset(-64F, -30F, -86F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_0", CubeListBuilder.create().texOffs(1947, 886).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, 27.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_1", CubeListBuilder.create().texOffs(1881, 809).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, 24F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_2", CubeListBuilder.create().texOffs(1821, 703).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, 19.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_3", CubeListBuilder.create().texOffs(155, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, 14F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_4", CubeListBuilder.create().texOffs(325, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, 8F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_5", CubeListBuilder.create().texOffs(1683, 553).addBox(-11F, -5F, -29F, 22F, 10F, 58F), PartPose.offset(0F, 0F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_6", CubeListBuilder.create().texOffs(479, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, -8F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_7", CubeListBuilder.create().texOffs(297, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, -14F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_8", CubeListBuilder.create().texOffs(291, 761).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, -19.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_9", CubeListBuilder.create().texOffs(1, 852).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, -24F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_tire_band_10", CubeListBuilder.create().texOffs(1, 915).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, -27.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_nose0", CubeListBuilder.create().texOffs(2035, 886).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, -29.5F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_back0", CubeListBuilder.create().texOffs(1625, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, 29.5F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_bottom0", CubeListBuilder.create().texOffs(957, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, 29.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_top0", CubeListBuilder.create().texOffs(981, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, -29.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_nose1", CubeListBuilder.create().texOffs(1639, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, -29.5F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_back1", CubeListBuilder.create().texOffs(1653, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, 29.5F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_bottom1", CubeListBuilder.create().texOffs(1005, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, 29.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_top1", CubeListBuilder.create().texOffs(1029, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, -29.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_nose2", CubeListBuilder.create().texOffs(1667, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, -29.5F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_back2", CubeListBuilder.create().texOffs(1681, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, 29.5F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_bottom2", CubeListBuilder.create().texOffs(1053, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, 29.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_lug_top2", CubeListBuilder.create().texOffs(1077, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, -29.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_rim_band_0", CubeListBuilder.create().texOffs(705, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(-12F, 13.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_rim_band_1", CubeListBuilder.create().texOffs(1925, 633).addBox(-1F, -11F, -16F, 2F, 22F, 32F), PartPose.offset(-12F, 0F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_rim_band_2", CubeListBuilder.create().texOffs(747, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(-12F, -13.5F, 0F));
        front_left_wheel.addOrReplaceChild("front_left_wheel_hub", CubeListBuilder.create().texOffs(1417, 886).addBox(-1F, -5F, -5F, 2F, 10F, 10F), PartPose.offset(-14F, 0F, 0F));
        PartDefinition front_right_wheel = truck.addOrReplaceChild("front_right_wheel", CubeListBuilder.create(), PartPose.offset(64F, -30F, -86F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_0", CubeListBuilder.create().texOffs(75, 915).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, 27.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_1", CubeListBuilder.create().texOffs(103, 852).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, 24F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_2", CubeListBuilder.create().texOffs(417, 761).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, 19.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_3", CubeListBuilder.create().texOffs(439, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, 14F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_4", CubeListBuilder.create().texOffs(633, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, 8F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_5", CubeListBuilder.create().texOffs(1845, 553).addBox(-11F, -5F, -29F, 22F, 10F, 58F), PartPose.offset(0F, 0F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_6", CubeListBuilder.create().texOffs(787, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, -8F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_7", CubeListBuilder.create().texOffs(581, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, -14F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_8", CubeListBuilder.create().texOffs(543, 761).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, -19.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_9", CubeListBuilder.create().texOffs(205, 852).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, -24F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_tire_band_10", CubeListBuilder.create().texOffs(149, 915).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, -27.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_nose0", CubeListBuilder.create().texOffs(1695, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, -29.5F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_back0", CubeListBuilder.create().texOffs(1709, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, 29.5F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_bottom0", CubeListBuilder.create().texOffs(1101, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, 29.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_top0", CubeListBuilder.create().texOffs(1125, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, -29.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_nose1", CubeListBuilder.create().texOffs(1723, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, -29.5F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_back1", CubeListBuilder.create().texOffs(1737, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, 29.5F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_bottom1", CubeListBuilder.create().texOffs(1149, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, 29.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_top1", CubeListBuilder.create().texOffs(1173, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, -29.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_nose2", CubeListBuilder.create().texOffs(1751, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, -29.5F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_back2", CubeListBuilder.create().texOffs(1765, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, 29.5F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_bottom2", CubeListBuilder.create().texOffs(1197, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, 29.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_lug_top2", CubeListBuilder.create().texOffs(1221, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, -29.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_rim_band_0", CubeListBuilder.create().texOffs(789, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(12F, 13.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_rim_band_1", CubeListBuilder.create().texOffs(1291, 703).addBox(-1F, -11F, -16F, 2F, 22F, 32F), PartPose.offset(12F, 0F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_rim_band_2", CubeListBuilder.create().texOffs(831, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(12F, -13.5F, 0F));
        front_right_wheel.addOrReplaceChild("front_right_wheel_hub", CubeListBuilder.create().texOffs(1443, 886).addBox(-1F, -5F, -5F, 2F, 10F, 10F), PartPose.offset(14F, 0F, 0F));
        PartDefinition rear_left_wheel = truck.addOrReplaceChild("rear_left_wheel", CubeListBuilder.create(), PartPose.offset(-64F, -30F, 84F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_0", CubeListBuilder.create().texOffs(223, 915).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, 27.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_1", CubeListBuilder.create().texOffs(307, 852).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, 24F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_2", CubeListBuilder.create().texOffs(669, 761).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, 19.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_3", CubeListBuilder.create().texOffs(723, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, 14F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_4", CubeListBuilder.create().texOffs(941, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, 8F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_5", CubeListBuilder.create().texOffs(1, 633).addBox(-11F, -5F, -29F, 22F, 10F, 58F), PartPose.offset(0F, 0F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_6", CubeListBuilder.create().texOffs(1095, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, -8F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_7", CubeListBuilder.create().texOffs(865, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, -14F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_8", CubeListBuilder.create().texOffs(795, 761).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, -19.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_9", CubeListBuilder.create().texOffs(409, 852).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, -24F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_tire_band_10", CubeListBuilder.create().texOffs(297, 915).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, -27.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_nose0", CubeListBuilder.create().texOffs(1779, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, -29.5F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_back0", CubeListBuilder.create().texOffs(1793, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, 29.5F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_bottom0", CubeListBuilder.create().texOffs(1245, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, 29.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_top0", CubeListBuilder.create().texOffs(1269, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, -29.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_nose1", CubeListBuilder.create().texOffs(1807, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, -29.5F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_back1", CubeListBuilder.create().texOffs(1821, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, 29.5F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_bottom1", CubeListBuilder.create().texOffs(1293, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, 29.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_top1", CubeListBuilder.create().texOffs(1317, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, -29.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_nose2", CubeListBuilder.create().texOffs(1835, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, -29.5F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_back2", CubeListBuilder.create().texOffs(1849, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, 29.5F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_bottom2", CubeListBuilder.create().texOffs(1341, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, 29.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_lug_top2", CubeListBuilder.create().texOffs(1365, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, -29.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_rim_band_0", CubeListBuilder.create().texOffs(873, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(-12F, 13.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_rim_band_1", CubeListBuilder.create().texOffs(1361, 703).addBox(-1F, -11F, -16F, 2F, 22F, 32F), PartPose.offset(-12F, 0F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_rim_band_2", CubeListBuilder.create().texOffs(915, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(-12F, -13.5F, 0F));
        rear_left_wheel.addOrReplaceChild("rear_left_wheel_hub", CubeListBuilder.create().texOffs(1469, 886).addBox(-1F, -5F, -5F, 2F, 10F, 10F), PartPose.offset(-14F, 0F, 0F));
        PartDefinition rear_right_wheel = truck.addOrReplaceChild("rear_right_wheel", CubeListBuilder.create(), PartPose.offset(64F, -30F, 84F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_0", CubeListBuilder.create().texOffs(371, 915).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, 27.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_1", CubeListBuilder.create().texOffs(511, 852).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, 24F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_2", CubeListBuilder.create().texOffs(921, 761).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, 19.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_3", CubeListBuilder.create().texOffs(1007, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, 14F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_4", CubeListBuilder.create().texOffs(1249, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, 8F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_5", CubeListBuilder.create().texOffs(163, 633).addBox(-11F, -5F, -29F, 22F, 10F, 58F), PartPose.offset(0F, 0F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_6", CubeListBuilder.create().texOffs(1403, 633).addBox(-11F, -3F, -27F, 22F, 6F, 54F), PartPose.offset(0F, -8F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_7", CubeListBuilder.create().texOffs(1149, 703).addBox(-11F, -3F, -24F, 22F, 6F, 48F), PartPose.offset(0F, -14F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_8", CubeListBuilder.create().texOffs(1047, 761).addBox(-11F, -2.5F, -20F, 22F, 5F, 40F), PartPose.offset(0F, -19.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_9", CubeListBuilder.create().texOffs(613, 852).addBox(-11F, -2F, -14F, 22F, 4F, 28F), PartPose.offset(0F, -24F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_tire_band_10", CubeListBuilder.create().texOffs(445, 915).addBox(-11F, -1.5F, -7F, 22F, 3F, 14F), PartPose.offset(0F, -27.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_nose0", CubeListBuilder.create().texOffs(1863, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, -29.5F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_back0", CubeListBuilder.create().texOffs(1877, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-7.5F, 0F, 29.5F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_bottom0", CubeListBuilder.create().texOffs(1389, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, 29.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_top0", CubeListBuilder.create().texOffs(1413, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-7.5F, -29.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_nose1", CubeListBuilder.create().texOffs(1891, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, -29.5F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_back1", CubeListBuilder.create().texOffs(1905, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(-0.5F, 0F, 29.5F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_bottom1", CubeListBuilder.create().texOffs(1437, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, 29.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_top1", CubeListBuilder.create().texOffs(1461, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(-0.5F, -29.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_nose2", CubeListBuilder.create().texOffs(1919, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, -29.5F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_back2", CubeListBuilder.create().texOffs(1933, 948).addBox(-2.5F, -3F, -0.5F, 5F, 6F, 1F), PartPose.offset(7.5F, 0F, 29.5F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_bottom2", CubeListBuilder.create().texOffs(1485, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, 29.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_lug_top2", CubeListBuilder.create().texOffs(1509, 948).addBox(-2.5F, -0.5F, -3F, 5F, 1F, 6F), PartPose.offset(7.5F, -29.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_rim_band_0", CubeListBuilder.create().texOffs(957, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(12F, 13.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_rim_band_1", CubeListBuilder.create().texOffs(1431, 703).addBox(-1F, -11F, -16F, 2F, 22F, 32F), PartPose.offset(12F, 0F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_rim_band_2", CubeListBuilder.create().texOffs(999, 886).addBox(-1F, -2.5F, -9F, 2F, 5F, 18F), PartPose.offset(12F, -13.5F, 0F));
        rear_right_wheel.addOrReplaceChild("rear_right_wheel_hub", CubeListBuilder.create().texOffs(1495, 886).addBox(-1F, -5F, -5F, 2F, 10F, 10F), PartPose.offset(14F, 0F, 0F));
        return LayerDefinition.create(mesh, 2048, 1024);
    }
    private static float unit(float value) { return Math.max(0F, Math.min(1F, value)); }
    /** Independent door progress (0 closed, 1 open). Glass follows each door. */
    public void setDoors(float left, float right) {
        left_door.yRot = left_door_glass.yRot = -(float)Math.toRadians(65.0) * unit(left);
        right_door.yRot = right_door_glass.yRot = (float)Math.toRadians(65.0) * unit(right);
    }
    /** Tailgate hinges downward at the rear edge: 0 closed, 1 horizontal. */
    public void setTailgate(float progress) { tailgate.xRot = -(float)Math.toRadians(90.0) * unit(progress); }
    /** Headlights and rear running lights, plus independent reverse lights. */
    public void setLights(boolean headlightsOn, boolean taillightsOn, boolean reversing) {
        frontOn = headlightsOn; rearOn = taillightsOn; reverseOn = reversing;
    }
    public void setLights(boolean on) { setLights(on, on, false); }
    /** Display cumulative load: 0 empty, 1 cases, 2 extra supplies, 3 fully loaded. */
    public void setCargoStage(int stage) { cargoStage = Math.max(0, Math.min(3, stage)); }
    /** Optional mapping from a synchronized 0..1 inventory fill ratio. */
    public void setCargoFillRatio(float ratio) { setCargoStage((int)Math.ceil(unit(ratio) * 3F)); }
    /** Convert travelled distance into a wheel angle in radians in the entity renderer; steer ±22 degrees. */
    public void setWheels(float rollRadians, float steeringRadians) {
        float max = (float)Math.toRadians(22.0);
        float steer = Math.max(-max, Math.min(max, steeringRadians));
        front_left_wheel.xRot = front_right_wheel.xRot = rear_left_wheel.xRot = rear_right_wheel.xRot = -rollRadians;
        front_left_wheel.yRot = front_right_wheel.yRot = steer;
    }
    @Override public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) { }
    private void begin(PoseStack pose) { pose.pushPose(); pose.scale(.25F,.25F,.25F); root.translateAndRotate(pose); truck.translateAndRotate(pose); }
    private static void lamp(ModelPart part, boolean enabled, PoseStack pose, VertexConsumer consumer, int light, int overlay, float alpha) {
        int l = enabled ? LightTexture.FULL_BRIGHT : light;
        float r = enabled ? 1F : .36F, g = enabled ? 1F : .38F, b = enabled ? 1F : .4F;
        part.render(pose, consumer, l, overlay, r, g, b, alpha);
    }
    /** Opaque/cutout pass. The glass must be rendered afterwards using renderGlass and a translucent buffer. */
    @Override public void renderToBuffer(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float alpha) {
        begin(pose);
        chassis.render(pose, consumer, light, overlay, r, g, b, alpha);
        interior.render(pose, consumer, light, overlay, r, g, b, alpha);
        left_door.render(pose, consumer, light, overlay, r, g, b, alpha);
        right_door.render(pose, consumer, light, overlay, r, g, b, alpha);
        tailgate.render(pose, consumer, light, overlay, r, g, b, alpha);
        front_left_wheel.render(pose, consumer, light, overlay, r, g, b, alpha);
        front_right_wheel.render(pose, consumer, light, overlay, r, g, b, alpha);
        rear_left_wheel.render(pose, consumer, light, overlay, r, g, b, alpha);
        rear_right_wheel.render(pose, consumer, light, overlay, r, g, b, alpha);
        if (cargoStage >= 1) cargo_1.render(pose, consumer, light, overlay, r, g, b, alpha);
        if (cargoStage >= 2) cargo_2.render(pose, consumer, light, overlay, r, g, b, alpha);
        if (cargoStage >= 3) cargo_3.render(pose, consumer, light, overlay, r, g, b, alpha);
        lamp(headlights, frontOn, pose, consumer, light, overlay, alpha);
        lamp(taillights, rearOn, pose, consumer, light, overlay, alpha);
        lamp(reverse_lights, reverseOn, pose, consumer, light, overlay, alpha);
        pose.popPose();
    }
    /** Use RenderType.entityTranslucent(TEXTURE) for the actual alpha-glazed windows. */
    public void renderGlass(PoseStack pose, VertexConsumer consumer, int light, int overlay) {
        begin(pose);
        fixed_glass.render(pose, consumer, light, overlay);
        left_door_glass.render(pose, consumer, light, overlay);
        right_door_glass.render(pose, consumer, light, overlay);
        pose.popPose();
    }
}
