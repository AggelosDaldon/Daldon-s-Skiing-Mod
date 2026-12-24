package com.daldon.skiing.multimedia;
import net.minecraft.world.phys.Vec3;
/** NORDCREST transport trailer, axle-relative coordinates, 16 model units/block. */
public record CarrierGeometry(double deckY,double rearRamp,double loadLine,double halfWidth,double deckCenterZ,double drawbar) {
 private static final CarrierGeometry MODEL=new CarrierGeometry(9.5/16.,(57.3-102.569)/16.,0,25.5/32.,(57.3-54.5)/16.,57.3/16.);
 public static boolean ready(){return true;}
 public static CarrierGeometry get(){return MODEL;}
 public double hinge(){return (57.3-85.7)/16.;}
 public double front(){return (57.3-21.15)/16.;}
 public double surface(Vec3 local){if(Math.abs(local.x)>halfWidth-.12||local.z<rearRamp||local.z>front())return Double.NaN;return local.z<hinge()?deckY*(local.z-rearRamp)/(hinge()-rearRamp):deckY;}
 public boolean crossed(Vec3 before,Vec3 after){return before.z<loadLine&&before.z>=rearRamp-.6&&after.z>=loadLine&&after.z<loadLine+.8&&Math.abs(after.x)<halfWidth-.52&&Math.abs(after.y-deckY)<.3;}
}
