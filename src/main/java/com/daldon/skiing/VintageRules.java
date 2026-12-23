package com.daldon.skiing;
public final class VintageRules {
 private VintageRules(){}
 public static final int BOOT=81,ROOF=27,TRAILER=216,SEATS=4;
 public static final double HITCH=31.625/16, DRAWBAR=35.75/16, SEAT_Y=.40;
 public static int stage(int filled,int size){return filled<=0?0:filled<=size/3?1:filled<=size*2/3?2:3;}
 public static double seatX(int i){return (i%2==0?1:-1)*6.5/16;}
 public static double seatZ(int i){return i<2?-2/16d:-11.75/16d;}
 public static float articulation(float a,boolean hatch){return hatch?0:Math.max(-35,Math.min(35,a));}
}
