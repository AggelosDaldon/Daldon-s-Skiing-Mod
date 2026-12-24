package com.daldon.skiing;

/** Server-side gear cue state shared by the pickup and rover.
 * A cue is emitted on actual motion, not repeated each tick a key is held.
 * A brief low-speed deadband prevents braking jitter from retriggering it. */
public final class VehicleAudioState {
 public static final int START_TICKS=48;
 private int direction,stationaryTicks;
 public int direction(){return direction;}
 public int update(boolean ready,float speed,int controls){
  if(!ready){reset();return 0;}
  if(Math.abs(speed)<.018f){
   if(++stationaryTicks>=3)direction=0;
   return 0;
  }
  stationaryTicks=0;
  int wanted=(controls&2)!=0?-1:(controls&1)!=0?1:0;
  int moving=speed>.035f?1:speed<-.035f?-1:0;
  if(moving==0||wanted!=moving||direction==moving)return 0;
  direction=moving;
  return moving;
 }
 public void reset(){direction=stationaryTicks=0;}
}
