package com.daldon.skiing;

/** Server-side gear cue shared by both cars. Gear is latched for the entire
 * ignition cycle; idle, blocked wheels and brief speed jitter cannot re-arm it.
 * A new cue requires two consecutive ticks of actual movement in the new
 * requested direction. Braking while moving forward is not reverse. */
public final class VehicleAudioState {
 public static final int START_TICKS=48;
 private int direction,candidate,confirmation;
 public int direction(){return direction;}
 public int update(boolean ready,float speed,int controls){
  if(!ready){reset();return 0;}
  int wanted=(controls&3)==1?1:(controls&3)==2?-1:0;
  int moving=speed>.035f?1:speed<-.035f?-1:0;
  if(moving==0||wanted!=moving||direction==moving){candidate=confirmation=0;return 0;}
  if(candidate!=moving){candidate=moving;confirmation=1;return 0;}
  if(++confirmation<2)return 0;
  direction=moving;candidate=confirmation=0;return moving;
 }
 public void reset(){direction=candidate=confirmation=0;}
}
