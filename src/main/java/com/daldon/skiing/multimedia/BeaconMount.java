package com.daldon.skiing.multimedia;

import com.daldon.skiing.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One lamp (same size, lens and rotor), mounted on the existing vehicle-specific supports. */
public final class BeaconMount {
 public static Vec3 position(Entity e){
  if(e instanceof SnowmobileEntity)return new Vec3(.375,1.671875,-1.25);
  if(e instanceof VintageEntity)return new Vec3(-.725,44.45/16,-23.8/16);
  var state=MultimediaState.of(e);
  if(state.installed(MultimediaState.Feature.CAMPER))return new Vec3(-15.15/16,65.2/16,-39.2/16);
  if(state.installed(MultimediaState.Feature.ROOF_TENT))return new Vec3(15.10/16,44.9/16,-29.4/16);
  return new Vec3(0,40.5/16,-7.75/16);
 }
 /** Local source-model grid, with the same coordinate flip used by the mesh renderer. */
 public static AABB sourceBox(Entity e){
  Vec3 v=position(e);double x=-16*v.x,y=16*v.y,z=-16*v.z;
  return new AABB(x-2,y-1,z-2,x+2,y+3.75,z+2);
 }
 private BeaconMount(){}
}
