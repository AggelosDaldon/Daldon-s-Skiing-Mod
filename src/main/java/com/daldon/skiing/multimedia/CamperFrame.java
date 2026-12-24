package com.daldon.skiing.multimedia;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
/** Model-independent moving room transform: yaw + translation only, no pitch/roll or world gravity.
 * Final floor/wall/door volumes and passenger anchors are supplied by the camper mesh calibration. */
public record CamperFrame(Vec3 origin,double halfWidth,double length,double floorY,double headroom) {
 public CamperFrame {if(halfWidth<=0||length<=0||headroom<1.8)throw new IllegalArgumentException("Invalid camper interior");}
 public Vec3 world(Entity pickup,Vec3 local){return pickup.position().add(origin.add(local).yRot((float)-Math.toRadians(pickup.getYRot())));}
 public Vec3 local(Entity pickup,Vec3 world){return world.subtract(pickup.position()).yRot((float)Math.toRadians(pickup.getYRot())).subtract(origin);}
 public Vec3 move(Vec3 old,double dx,double dz){double length=Math.hypot(dx,dz);if(length>.23){dx*=.23/length;dz*=.23/length;}return new Vec3(Math.max(-halfWidth+.3,Math.min(halfWidth-.3,old.x+dx)),floorY,Math.max(.3,Math.min(this.length-.3,old.z+dz)));}
}
