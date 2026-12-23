package com.daldon.skiing;
/** Two hex digits of pattern and one of colour per zone. Old one-digit patterns migrate losslessly. */
public final class LiveryDesign {
 public static final String[] ZONES={"Hood","Left door","Right door","Roof","Tailgate","Left side","Right side","Left fender","Right fender"};
 public static final String[] PATTERNS={"None","Mountain ridge","Snowflake","Compass","Pine forest","Rescue cross","Paw print","Antlers","Wolf crest","Chevrons","Racing stripes","Expedition shield","Alpine line","Trail peaks","Ice crystals","Horizontal stripe","Ranger forest","North star","Expedition range","Northern ridge","Mountain badge","Trail compass","Forest horizon","Summit stripe","Nordic crest","Ranger arrows","Arctic trail","Twin stripe"};
 // Dye ids are unchanged. This is intentionally a subdued expedition paint palette,
 // not Minecraft's bright text-color palette. Black is genuine near-black.
 private static final int[] COLORS={0xe0ded4,0xa84a16,0x79355f,0x376b8a,0xb18a23,0x607a26,0x9a5365,0x343b3c,0x848786,0x26686c,0x57346f,0x253d75,0x694831,0x294e31,0x8c2826,0x0b0d0e};
 private static final String[] COLOR_NAMES={"Off-white","Burnt orange","Deep magenta","Steel blue","Ochre","Olive","Dusty rose","Charcoal","Cool grey","Dark teal","Plum","Navy","Earth brown","Forest green","Deep red","Black"};
 public static final int TILE_WIDTH=128,TILE_HEIGHT=64,ATLAS_WIDTH=512,ATLAS_HEIGHT=((PATTERNS.length+3)/4)*TILE_HEIGHT;
 public static final String EMPTY="000".repeat(ZONES.length);
 private LiveryDesign(){}
 public static String valid(String s){
  if(s==null)return EMPTY;
  if(s.length()==ZONES.length*2){
   StringBuilder b=new StringBuilder(EMPTY.length());for(int n=0;n<s.length();n+=2)b.append('0').append(s,n,n+2);
   s=b.toString();
  }
  if(s.length()!=EMPTY.length())return EMPTY;
  for(int n=0;n<s.length();n+=3){
   int hi=Character.digit(s.charAt(n),16),lo=Character.digit(s.charAt(n+1),16),c=Character.digit(s.charAt(n+2),16);
   if(hi<0||lo<0||c<0||hi*16+lo>=PATTERNS.length)return EMPTY;
  }
  return s.toLowerCase(java.util.Locale.ROOT);
 }
 public static int pattern(String s,int z){return Character.digit(s.charAt(z*3),16)*16+Character.digit(s.charAt(z*3+1),16);}
 public static int tint(String s,int z){return Character.digit(s.charAt(z*3+2),16);}
 public static int rgb(int tint){return COLORS[tint&15];}
 public static String colorName(int tint){return COLOR_NAMES[tint&15];}
 public static String set(String s,int z,int p,int tint){
  p=Math.max(0,Math.min(PATTERNS.length-1,p));return s.substring(0,z*3)+Character.forDigit(p/16,16)+Character.forDigit(p%16,16)+Character.forDigit(tint&15,16)+s.substring(z*3+3);
 }
 public static String migrate(int pattern,int tint){
  if(pattern<=0)return EMPTY;
  int p=switch(pattern){case 1->1;case 2->2;case 3->12;case 4->3;case 5->11;default->4;};
  return set(set(set(EMPTY,0,p,tint),1,p,tint),2,p,tint);
 }
}
