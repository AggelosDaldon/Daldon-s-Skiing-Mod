package com.daldon.skiing;
/** One immutable two-hex-digit pattern/dye pair per body zone. */
public final class LiveryDesign {
 public static final String[] ZONES={"Hood","Left door","Right door","Roof","Tailgate","Left side","Right side","Left fender","Right fender"};
 public static final String[] PATTERNS={"None","Mountain ridge","Snowflake","Compass","Pine forest","Rescue cross","Paw print","Antlers","Wolf crest","Chevrons","Racing stripes","Expedition shield","Alpine line","Trail peaks","Ice crystals"};
 public static final String EMPTY="00".repeat(ZONES.length);
 private LiveryDesign(){}
 public static String valid(String s){
  if(s==null||s.length()!=EMPTY.length())return EMPTY;
  for(int n=0;n<s.length();n+=2){int p=Character.digit(s.charAt(n),16),c=Character.digit(s.charAt(n+1),16);if(p<0||p>=PATTERNS.length||c<0)return EMPTY;}
  return s.toLowerCase(java.util.Locale.ROOT);
 }
 public static int pattern(String s,int zone){return Character.digit(s.charAt(zone*2),16);}
 public static int tint(String s,int zone){return Character.digit(s.charAt(zone*2+1),16);}
 public static String set(String s,int zone,int pattern,int tint){return s.substring(0,zone*2)+Character.forDigit(Math.max(0,Math.min(PATTERNS.length-1,pattern)),16)+Character.forDigit(tint&15,16)+s.substring(zone*2+2);}
 public static String migrate(int pattern,int tint){
  if(pattern<=0)return EMPTY;
  int p=switch(pattern){case 1->1;case 2->2;case 3->12;case 4->3;case 5->11;default->4;};
  return set(set(set(EMPTY,0,p,tint),1,p,tint),2,p,tint);
 }
}
