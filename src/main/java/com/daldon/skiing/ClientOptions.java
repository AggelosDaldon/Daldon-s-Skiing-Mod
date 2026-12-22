package com.daldon.skiing;
import net.minecraftforge.common.ForgeConfigSpec;
public final class ClientOptions {
 public enum Steering { HOLD_CTRL, ALWAYS, DISABLED }
 public static final ForgeConfigSpec SPEC;
 public static final ForgeConfigSpec.EnumValue<Steering> CAMERA;
 static {ForgeConfigSpec.Builder b=new ForgeConfigSpec.Builder();CAMERA=b.comment("HOLD_CTRL: camera steering when Ctrl held; ALWAYS: steer by camera; DISABLED: A/D only.").defineEnum("cameraSteering",Steering.HOLD_CTRL);SPEC=b.build();}
}
