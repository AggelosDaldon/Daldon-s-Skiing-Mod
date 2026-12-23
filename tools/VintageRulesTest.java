package com.daldon.skiing;
public final class VintageRulesTest {
 public static void main(String[] args){
  check(VintageRules.BOOT==81&&VintageRules.ROOF==27&&VintageRules.TRAILER==216,"capacities");
  for(int n:new int[]{27,81,216}){check(VintageRules.stage(0,n)==0,"empty");check(VintageRules.stage(1,n)==1,"first crate");check(VintageRules.stage(n/3,n)==1,"first stage limit");check(VintageRules.stage(n/3+1,n)==2,"second stage");check(VintageRules.stage(n*2/3,n)==2,"second stage limit");check(VintageRules.stage(n*2/3+1,n)==3,"full stage");}
  check(VintageRules.seatX(0)>0&&VintageRules.seatX(1)<0&&VintageRules.seatX(2)>0&&VintageRules.seatX(3)<0,"driver left and four seats");
  check(VintageRules.seatZ(0)==VintageRules.seatZ(1)&&VintageRules.seatZ(2)==VintageRules.seatZ(3)&&VintageRules.seatZ(0)>VintageRules.seatZ(2),"seat rows");
  check(VintageRules.articulation(70,false)==35&&VintageRules.articulation(-70,false)==-35&&VintageRules.articulation(10,true)==0,"hitch limits");
  System.out.println("Vintage cargo, seats and hitch tests passed");
 }
 private static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}
