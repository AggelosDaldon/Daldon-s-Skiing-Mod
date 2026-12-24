package com.daldon.skiing.client.multimedia;
import com.daldon.skiing.VehicleCabin;
import com.daldon.skiing.multimedia.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.RecordItem;
import java.util.*;
/** Single logical canvas, shared by GUI and future dashboard framebuffer, at 360x216. */
public final class MultimediaView {
 public static final int WIDTH=360,HEIGHT=216;private static final int WHITE=0xffe6ece7,MUTED=0xffa0b7b2,GOLD=0xffffbf56;
 public record Viewport(double x,double z,double scale){public int sx(double world){return (int)Math.round(180+(world-x)*scale);}public int sy(double world){return (int)Math.round(117+(world-z)*scale);}public RoutePlan.Point world(double sx,double sy){return new RoutePlan.Point(x+(sx-180)/scale,z+(sy-117)/scale);}}
 public static void render(GuiGraphics g,MultimediaState state,Viewport map,List<RoutePlan.Point> draft,boolean editing){var f=Minecraft.getInstance().font;var page=state.displayedPage();g.fill(0,0,WIDTH,HEIGHT,state.theme());g.fill(0,0,WIDTH,23,0xff101a1c);g.drawString(f,"EXPEDITION",10,8,WHITE,false);g.drawString(f,page.name(),110,8,MUTED,false);g.drawString(f,Math.round(Math.abs(com.daldon.skiing.VehicleWorkshop.speed(state.vehicle()))*72)+" km/h",292,8,WHITE,false);
  switch(page){
   case HOME->{tile(g,10,34,112,72,"CD PLAYER","Now playing",0xff426264);tile(g,124,34,236,72,"NAVIGATION","GPS routes",0xff58634e);tile(g,238,34,350,72,"CAMERA",state.installed(MultimediaState.Feature.REAR_CAMERA)?"Rear view":"Not fitted",0xff4b5459);tile(g,10,80,112,118,"SETTINGS","Display",0xff454b61);if(state.installed(MultimediaState.Feature.ANTENNA))tile(g,124,80,236,118,"WEATHER","Forecast",0xff3d6374);}
   case CD->{var disc=VehicleCabin.of(state.vehicle()).disc();g.fill(12,38,100,126,0xff10191a);for(int i=0;i<4;i++){int a=19+i*8;g.renderOutline(a,45+i*8,74-i*16,74-i*16,0xff3f5b5b);}g.fill(48,74,63,89,0xff9f6848);g.drawString(f,"NOW PLAYING",116,48,MUTED,false);String name=disc.isEmpty()?"No disc inserted":disc.getHoverName().getString();g.drawString(f,f.plainSubstrByWidth(name,225),116,68,WHITE,false);if(disc.getItem() instanceof RecordItem record)g.drawString(f,f.plainSubstrByWidth(record.getDisplayName().getString(),225),116,87,GOLD,false);g.drawString(f,"Use the dashboard CD slot to insert or eject.",116,113,MUTED,false);}
   case GPS->gps(g,state,map,draft,editing);
   case WEATHER->{if(!state.installed(MultimediaState.Feature.ANTENNA))g.drawCenteredString(f,"NO ANTENNA",180,105,WHITE);else WeatherPanel.draw(g,state.vehicle(),8,28,344,155);}
   case CAMERA->{g.fill(8,28,352,184,0xff0a0e10);ResourceLocation tex=state.installed(MultimediaState.Feature.REAR_CAMERA)?ReverseCameraFeed.texture(state.vehicle()):null;if(tex==null)g.drawCenteredString(f,state.installed(MultimediaState.Feature.REAR_CAMERA)?"REAR CAMERA • FEED UNAVAILABLE":"REAR CAMERA NOT INSTALLED",180,103,WHITE);else g.blit(tex,8,28,344,156,0,0,320,180,320,180);}
   case SETTINGS->{g.drawString(f,"Display colour",12,40,WHITE,false);for(int i=0;i<MultimediaState.THEMES.length;i++){int a=12+i*48;g.fill(a,56,a+38,83,MultimediaState.THEMES[i]);g.renderOutline(a,56,38,27,state.theme()==MultimediaState.THEMES[i]?GOLD:0xff70817b);}g.drawString(f,"Automatically show rear camera in reverse",12,105,WHITE,false);g.drawString(f,state.autoReverse()?"ON":"OFF",310,105,GOLD,false);if(state.installed(MultimediaState.Feature.CAMPER)){g.drawString(f,"Camper livery",12,139,WHITE,false);String[] ds={"None","Alpine","Compass","Pine","Polar","Ridge","Snow"};for(int i=0;i<ds.length;i++){int a=8+i*50;g.fill(a,153,a+48,177,state.camperDecal()==i?0xff79633d:0xff354b46);g.drawCenteredString(f,ds[i],a+24,161,WHITE);}}}
  }g.fill(0,190,360,216,0xff10191a);g.drawString(f,"HOME",10,199,WHITE,false);g.drawString(f,"CD",75,199,WHITE,false);g.drawString(f,"GPS",122,199,WHITE,false);g.drawString(f,"CAM",177,199,WHITE,false);if(state.installed(MultimediaState.Feature.ANTENNA))g.drawString(f,"WX",238,199,WHITE,false);g.drawString(f,"SETUP",300,199,WHITE,false);
 }
 private static void tile(GuiGraphics g,int x,int y,int r,int b,String title,String sub,int fill){var f=Minecraft.getInstance().font;g.fill(x,y,r,b,fill);g.drawString(f,title,x+6,y+6,WHITE,false);g.drawString(f,sub,x+6,y+23,MUTED,false);}
 private static void gps(GuiGraphics g,MultimediaState s,Viewport v,List<RoutePlan.Point> draft,boolean editing){var f=Minecraft.getInstance().font;g.fill(8,28,352,184,0xff29332d);if(v==null)v=new Viewport(s.vehicle().getX(),s.vehicle().getZ(),.60);g.enableScissor(8,28,352,184);try{
   int minX=(int)Math.floor(v.world(8,28).x()),maxX=(int)Math.ceil(v.world(352,184).x()),minZ=(int)Math.floor(v.world(8,28).z()),maxZ=(int)Math.ceil(v.world(352,184).z());boolean received=false;
   for(int z=Math.floorDiv(minZ,MapSources.SIZE)*MapSources.SIZE;z<=maxZ;z+=MapSources.SIZE)for(int x=Math.floorDiv(minX,MapSources.SIZE)*MapSources.SIZE;x<=maxX;x+=MapSources.SIZE){var tile=MapSources.tile(x,z);if(tile!=null){received=true;int size=Math.max(1,(int)Math.ceil(MapSources.SIZE*v.scale));g.blit(tile,v.sx(x),v.sy(z),size,size,0,0,256,256,256,256);}}
   RoutePlan r=s.active();var here=s.position();if(r!=null&&s.reached()<r.points().size()){int first=Math.max(0,s.reached()-1);var q=r.nearest(here,first);for(int i=first;i<r.points().size()-1;i++){var a=r.points().get(i);var b=r.points().get(i+1);if(i==first&&q!=null&&q.segment()==first&&q.distance()<=RoutePlan.OFF_ROUTE)a=q.point();line(g,v,a,b,0xff28221b,5,false);line(g,v,a,b,GOLD,2,false);}if(q!=null&&q.distance()>RoutePlan.OFF_ROUTE)line(g,v,here,q.point(),GOLD,2,true);}
   for(int i=1;i<draft.size();i++)line(g,v,draft.get(i-1),draft.get(i),0xff8ad4c4,2,false);
   int cx=v.sx(here.x()),cy=v.sy(here.z());g.fill(cx-3,cy-3,cx+4,cy+4,0xfff3f5ef);g.fill(cx-1,cy-1,cx+2,cy+2,0xff354b46);if(!received)g.drawCenteredString(f,MapSources.status(),180,36,WHITE);
  }finally{g.disableScissor();}g.fill(8,169,352,184,0xff111e1e);g.drawString(f,editing?"DRAW • drag to trace route":"GPS  •  "+MapSources.status(),13,173,WHITE,false);RoutePlan r=s.active();if(r!=null)g.drawString(f,Math.round(r.remaining(s.position(),s.reached()))+" m",290,173,GOLD,false);
 }
 private static void line(GuiGraphics g,Viewport v,RoutePlan.Point a,RoutePlan.Point b,int color,int weight,boolean dashed){
  double x=v.sx(a.x()),y=v.sy(a.z()),xx=v.sx(b.x()),yy=v.sy(b.z()),dx=xx-x,dy=yy-y;double[] range={0,1};
  if(!clip(-dx,x-5,range)||!clip(dx,355-x,range)||!clip(-dy,y-25,range)||!clip(dy,185-y,range))return;
  double sx=x+dx*range[0],sy=y+dy*range[0],ex=x+dx*range[1],ey=y+dy*range[1],len=Math.hypot(ex-sx,ey-sy);if(len<.1)return;
  var pose=g.pose();pose.pushPose();pose.translate(sx,sy,0);pose.mulPose(com.mojang.math.Axis.ZP.rotation((float)Math.atan2(ey-sy,ex-sx)));int n=(int)Math.ceil(len);if(dashed){for(int i=0;i<n;i+=12)g.fill(i,-weight/2,Math.min(n,i+7),(weight+1)/2,color);}else g.fill(0,-weight/2,n,(weight+1)/2,color);pose.popPose();
 }
 private static boolean clip(double p,double q,double[] r){if(Math.abs(p)<.00001)return q>=0;double t=q/p;if(p<0){if(t>r[1])return false;r[0]=Math.max(r[0],t);}else{if(t<r[0])return false;r[1]=Math.min(r[1],t);}return true;}
 private MultimediaView(){}
}
