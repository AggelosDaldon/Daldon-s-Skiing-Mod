package com.daldon.skiing;
public final class LiveryDesignTest{
 public static void main(String[] args){
  if(LiveryDesign.valid("f1".repeat(9)).length()!=27)throw new AssertionError("format");
  String old=LiveryDesign.valid("e1".repeat(9));
  for(int z=0;z<9;z++)if(LiveryDesign.pattern(old,z)!=14||LiveryDesign.tint(old,z)!=1)throw new AssertionError("migration");
  for(int p=0;p<LiveryDesign.PATTERNS.length;p++)for(int t=0;t<16;t++){
   String d=LiveryDesign.set(LiveryDesign.EMPTY,8,p,t);
   if(!d.equals(LiveryDesign.valid(d))||LiveryDesign.pattern(d,8)!=p||LiveryDesign.tint(d,8)!=t)throw new AssertionError("encoding");
  }
  if(!LiveryDesign.valid("ff1".repeat(9)).equals(LiveryDesign.EMPTY))throw new AssertionError("invalid");
  if(LiveryDesign.rgb(15)!=0x0b0d0e)throw new AssertionError("black");
  System.out.println("Livery format migration, every pattern/tint combination, black palette passed.");
 }
}
