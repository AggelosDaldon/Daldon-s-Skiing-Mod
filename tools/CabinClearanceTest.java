package com.daldon.skiing;
public final class CabinClearanceTest {
 public static void main(String[] args){
  double normal=3.375;
  double level=CabinClearance.lowestHeight(0,0,-10,10,0,10,10,0);
  near(CabinClearance.extraHang(10,level,normal),0);
  double uphill=CabinClearance.lowestHeight(0,0,-10,0,0,10,20,0);
  double downhill=CabinClearance.lowestHeight(0,0,10,20,0,-10,0,0);
  near(uphill,8.2);near(downhill,uphill);
  double extra=CabinClearance.extraHang(10,uphill,normal);
  near(extra,1.41);near(10-normal-extra+CabinClearance.ROOF_HEIGHT+CabinClearance.CABLE_MARGIN,uphill);
  if(Double.isFinite(CabinClearance.lowestHeight(0,0,-10,0,3.7,10,20,3.7)))throw new AssertionError("Parallel lane");
  near(CabinClearance.lowestHeight(0,0,0,5,0,0,10,0),5);
  System.out.println("Cabin clearance checks passed (level, incline, reverse, parallel lane, vertical).");
 }
 private static void near(double a,double b){if(Math.abs(a-b)>1e-6)throw new AssertionError(a+" != "+b);}
}
