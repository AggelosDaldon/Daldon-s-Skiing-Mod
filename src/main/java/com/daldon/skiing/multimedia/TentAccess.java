package com.daldon.skiing.multimedia;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Geometry of the two slanted ladders and the actual narrow zipper openings. */
public final class TentAccess {
 public record Entry(double edge,double floor,double center,double minZ,double maxZ,double ladderEnd) {
  public boolean near(Vec3 p,double radius){
   if(p.y<-.3*16||p.y>floor+3||p.x<edge-2||p.x>ladderEnd+radius+2)return false;
   double rail=edge+(ladderEnd-edge)*(1-Math.max(0,Math.min(1,p.y/floor)));
   return Math.abs(p.z-center)<(maxZ-minZ)/2+radius&&p.x>=rail-radius-2&&p.x<=rail+radius+3;
  }
  /** Walk into the entrance rather than losing climb status just below the floor.
   * Assist only motion toward the ladder, never teleport or pass through a closed flap. */
  public Vec3 assist(Vec3 feet,Vec3 motion,double radius,boolean open){
   if(!near(feet,radius)||motion.x>=-.004)return motion;
   double dx=motion.x,dy=motion.y,dz=motion.z;
   // At the last rungs the doorway is only slightly wider than a standing player.
   // Center smoothly when approaching the opening, before the jamb can catch a shoulder.
   if(open&&feet.y>floor-8&&Math.abs(feet.z-center)<radius+2){
    double correction=Math.max(-.09,Math.min(.09,(center-feet.z)/16));
    dz=correction;
   }
   if(feet.y<floor+.08){
    dy=Math.max(dy,Math.min(.19,(floor+.08-feet.y)/16));
   }
   return new Vec3(dx,dy,dz);
  }
  public boolean fits(double width,double height){return maxZ-minZ>=width*16&&29.22>=height*16;}
 }
 public static Entry of(boolean pickup){return pickup?new Entry(50.4,40.62,13.45,7.825,19.075,60.665):new Entry(39.7,44.87,6.55,.925,12.175,49.965);}
 private TentAccess(){}
}
