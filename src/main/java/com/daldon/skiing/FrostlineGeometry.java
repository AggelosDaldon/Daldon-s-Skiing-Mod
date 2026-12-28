package com.daldon.skiing;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Compact V3's authored model coordinates. A single mapping for rendering,
 * picking, passenger placement, physics, collisions and snow contact. */
public final class FrostlineGeometry {
 private FrostlineGeometry(){}
 public static final double UNIT=16,SEAT_X=7.568/UNIT,SEAT_Y=25.344/UNIT-.75,SEAT_Z=21.384/UNIT;
 public static final double WHEEL_RADIUS=9.592/UNIT,WHEEL_X=17.688/UNIT;
 public static final double[] WHEEL_Z={22/UNIT,-12.584/UNIT,-32.472/UNIT};
 public static final float MAX_STEP_UP=1.75f;
 public static final double BODY_HALF=1.35,FRONT=39.82/UNIT,REAR=44.176/UNIT;
 public static final double BLADE_HALF=2.5,BLADE_EDGE_Z=54.4544/UNIT;
 public static final Vec3 LIFT_PIVOT=new Vec3(0,11.88/UNIT,39.6/UNIT);
 public static final Vec3 KEY=new Vec3(-4.972,30.9584,-30.096);
 public static final Vec3 WHEEL=new Vec3(-7.568,33.968,-28.424);
 public static final Vec3 HOPPER_HINGE=new Vec3(-17.996,39.072,16.896);
 public static Vec3 hinge(int side){return new Vec3(side*16.9136,22,-32.8768);}
 public static double switchX(int i){return -2.376+1.584*i;}
 public static AABB switchBox(int i){double x=switchX(i);return new AABB(x-.77,28.10,-26.60,x+.77,29.52,-24.42);}
 public static int switchFlag(int i){return switch(i){case 0->FrostlineEntity.HEAD;case 1->FrostlineEntity.BEACON;case 2->FrostlineEntity.ROOF;case 3->FrostlineEntity.PLOW;default->0;};}
 public static AABB keyBox(){return new AABB(-.76,-.60,-.39,.76,.60,1.35);}
 public static AABB hornBox(){return new AABB(WHEEL.x-1.10,WHEEL.y-1.0,WHEEL.z-.55,WHEEL.x+1.10,WHEEL.y+1.0,WHEEL.z+1.0);}
 /** Inverse conventional Z rotation, used to pick the animated key and lid. */
 public static Vec3 inverseZ(Vec3 p,double degrees){double a=Math.toRadians(degrees),c=Math.cos(a),s=Math.sin(a);return new Vec3(p.x*c+p.y*s,p.y*c-p.x*s,p.z);}
}
