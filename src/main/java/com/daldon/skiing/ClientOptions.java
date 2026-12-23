package com.daldon.skiing;
import net.minecraftforge.common.ForgeConfigSpec;
public final class ClientOptions {
 public enum Steering { HOLD_CTRL, ALWAYS, DISABLED }
 public static final ForgeConfigSpec SPEC;
 public static final ForgeConfigSpec.EnumValue<Steering> CAMERA;
 public static final ForgeConfigSpec.BooleanValue PICKUP_FOLLOW_CAMERA;
 static {ForgeConfigSpec.Builder b=new ForgeConfigSpec.Builder();CAMERA=b.comment("HOLD_CTRL: camera steering when Ctrl held; ALWAYS: steer by camera; DISABLED: A/D only.").defineEnum("cameraSteering",Steering.HOLD_CTRL);PICKUP_FOLLOW_CAMERA=b.comment("Rotate the view with vehicles, skis and snowboard while keeping free mouse look. Suspended during camera steering.").define("pickupFollowCamera",true);SPEC=b.build();}
}
