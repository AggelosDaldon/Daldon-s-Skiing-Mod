package com.daldon.skiing;
public class SkiTest {
 public static void main(String[] args) {
  var p=new SnowmobilePhysics();var s=new SnowmobilePhysics.Surface(1.1f,.84f,.009f);
  for(int i=0;i<30;i++){p.gravity(.055f,1.1f);p.tick(s,0,true,true,false,0);}
  if(p.engineSpeed()<.8f)throw new AssertionError("downhill must accelerate");
  p.tick(s,0,true,true,false,16|4);if(!p.drifting())throw new AssertionError("drift starts");
  for(int i=0;i<40;i++){p.gravity(.04f,1.1f);p.tick(s,0,true,true,false,16|4);}
  if(p.driftCharge()<70)throw new AssertionError("drift charges");
  p.tick(s,0,true,true,false,4);if(!p.boosting())throw new AssertionError("release boosts");
  p.stop();for(int i=0;i<20;i++){p.gravity(-.055f,1.1f);p.tick(s,0,true,true,false,0);}if(p.engineSpeed()!=0)throw new AssertionError("uphill no free acceleration");
  System.out.println("PASS downhill acceleration, drift charge, release boost, uphill deceleration");
 }
}
