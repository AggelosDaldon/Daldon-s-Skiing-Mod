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
 private static int mix(int a,int b,float f){return 0xff000000|((int)((a>>16&255)*(1-f)+(b>>16&255)*f)<<16)|((int)((a>>8&255)*(1-f)+(b>>8&255)*f)<<8)|(int)((a&255)*(1-f)+(b&255)*f);}
 public static void render(GuiGraphics g,MultimediaState state,Viewport map,List<RoutePlan.Point> draft,boolean editing){var f=Minecraft.getInstance().font;var page=state.displayedPage();int theme=state.theme(),base=mix(theme,0xff080d12,.42f),accent=mix(theme,0xffa4cbc4,.55f);g.fillGradient(0,0,WIDTH,HEIGHT,mix(theme,0xff527e83,.20f),base);
  // Layered topographic-style lines stay subordinate to the screen content.
  for(int x=0;x<360;x+=12){int level=152+(int)(12*Math.sin(x*.041)+6*Math.cos(x*.079));g.fill(x,level,x+12,level+1,mix(theme,0xffb3c5cd,.18f));g.fill(x,level+10,x+12,level+11,mix(theme,0xffb3c5cd,.10f));}
  g.fillGradient(0,0,WIDTH,25,0xff1a252c,0xff10191f);g.fill(0,24,360,25,accent);g.fill(10,8,13,17,accent);g.drawString(f,"EXPEDITION",19,9,WHITE,false);g.drawString(f,page==MultimediaState.Page.HOME?"MULTIMEDIA":page.name(),118,9,MUTED,false);String speed=Math.round(Math.abs(com.daldon.skiing.VehicleWorkshop.speed(state.vehicle()))*72)+" km/h";g.drawString(f,speed,347-f.width(speed),9,WHITE,false);
  switch(page){
   case HOME->{tile(g,10,34,112,101,"CD PLAYER","Now playing",0xff476e79,0);tile(g,124,34,236,101,"NAVIGATION","GPS routes",0xff52735b,1);tile(g,238,34,350,101,"CAMERA",state.installed(MultimediaState.Feature.REAR_CAMERA)?"Rear view":"Not fitted",0xff555d79,2);tile(g,10,112,112,179,"SETTINGS","Display",0xff75637c,3);if(state.installed(MultimediaState.Feature.ANTENNA))tile(g,124,112,236,179,"WEATHER","Forecast",0xff417d92,4);else tile(g,124,112,236,179,"WEATHER","Antenna needed",0xff3a4b51,4);g.fillGradient(238,112,350,179,mix(theme,0xff354b58,.65f),base);g.renderOutline(238,112,112,67,mix(accent,base,.55f));g.drawString(f,"STATUS",246,120,MUTED,false);g.fill(246,136,250,140,MapSources.ready()?0xff7dd9a5:0xffe6a76c);g.drawString(f,MapSources.ready()?"GPS ready":"GPS offline",256,134,WHITE,false);g.fill(246,151,250,155,state.installed(MultimediaState.Feature.ANTENNA)?0xff7dd9a5:0xffe6a76c);g.drawString(f,state.installed(MultimediaState.Feature.ANTENNA)?"Antenna fitted":"No antenna",256,149,WHITE,false);}
   case CD->{var disc=VehicleCabin.of(state.vehicle()).disc();g.fill(12,38,100,126,0xff10191a);for(int i=0;i<4;i++){int a=19+i*8;g.renderOutline(a,45+i*8,74-i*16,74-i*16,0xff3f5b5b);}g.fill(48,74,63,89,0xff9f6848);g.drawString(f,"NOW PLAYING",116,48,MUTED,false);String name=disc.isEmpty()?"No disc inserted":disc.getHoverName().getString();g.drawString(f,f.plainSubstrByWidth(name,225),116,68,WHITE,false);String playing=com.daldon.skiing.client.VehicleRadioSounds.title(state.vehicle());if(!playing.isEmpty())g.drawString(f,f.plainSubstrByWidth(playing,225),116,87,GOLD,false);var cabin=VehicleCabin.of(state.vehicle());g.drawString(f,"Disc "+(cabin.discCount()==0?0:cabin.discIndex()+1)+" / "+cabin.discCount()+"   •   8 slots",116,113,MUTED,false);
   String[] buttons={"Previous","Play","Stop","Next","Eject"};for(int i=0;i<buttons.length;i++){int x=8+i*70;boolean active=i==1&&cabin.radioPowered()||i==2&&!cabin.wantsPlayback();g.fillGradient(x,137,x+64,158,active?0xff739b86:accent,active?0xff385447:mix(accent,base,.45f));g.renderOutline(x,137,64,21,0xffa0b7b2);g.drawCenteredString(f,buttons[i],x+32,144,WHITE);}String status=cabin.discCount()==0?"CD slot empty":!com.daldon.skiing.VehicleWorkshop.engine(state.vehicle())?"Ignition off":cabin.wantsPlayback()?"Playing":"Stopped";g.drawString(f,status,12,174,MUTED,false);}
   case GPS->gps(g,state,map,draft,editing);
   case WEATHER->{g.fill(0,25,WIDTH,190,base);if(!state.installed(MultimediaState.Feature.ANTENNA))g.drawCenteredString(f,"NO ANTENNA",180,90,WHITE);else WeatherPanel.draw(g,state.vehicle(),4,28,WIDTH-8,157,theme);}
   case CAMERA->{g.fill(8,28,352,184,0xff0a0e10);ResourceLocation tex=state.installed(MultimediaState.Feature.REAR_CAMERA)?ReverseCameraFeed.texture(state.vehicle()):null;if(tex==null)g.drawCenteredString(f,state.installed(MultimediaState.Feature.REAR_CAMERA)?"REAR CAMERA • FEED UNAVAILABLE":"REAR CAMERA NOT INSTALLED",180,103,WHITE);else {g.blit(tex,42,28,276,156,0,0,ReverseCameraFeed.WIDTH,ReverseCameraFeed.HEIGHT,ReverseCameraFeed.WIDTH,ReverseCameraFeed.HEIGHT);g.fill(115,156,245,158,0xffd5a74f);g.fill(95,174,265,176,0xffcf5a48);g.fill(135,138,225,140,0xff82c687);}}
   case SETTINGS->{g.drawString(f,"Display colour",12,40,WHITE,false);for(int i=0;i<MultimediaState.THEMES.length;i++){int a=12+i*48;g.fill(a,56,a+38,83,MultimediaState.THEMES[i]);g.renderOutline(a,56,38,27,state.theme()==MultimediaState.THEMES[i]?GOLD:0xff70817b);}g.drawString(f,"Automatically show rear camera in reverse",12,105,WHITE,false);g.drawString(f,state.autoReverse()?"ON":"OFF",310,105,GOLD,false);if(state.installed(MultimediaState.Feature.CAMPER)){g.drawString(f,"Camper livery",12,139,WHITE,false);String[] ds={"None","Alpine","Compass","Pine","Polar","Ridge","Snow"};for(int i=0;i<ds.length;i++){int a=8+i*50;g.fill(a,153,a+48,177,state.camperDecal()==i?0xff79633d:0xff354b46);g.drawCenteredString(f,ds[i],a+24,161,WHITE);}}}
  }g.fillGradient(0,190,360,216,0xff17242b,0xff0d151a);g.fill(0,190,360,191,mix(accent,base,.5f));int[] edges={0,64,112,166,225,285,360};String[] labels={"HOME","CD","GPS","CAM","WX","SETUP"};MultimediaState.Page[] pages=MultimediaState.Page.values();for(int k=0;k<6;k++){if(k==4&&!state.installed(MultimediaState.Feature.ANTENNA))continue;int l=edges[k]+2,r=edges[k+1]-2;if(page==pages[k]){g.fillGradient(l,192,r,214,mix(theme,accent,.35f),mix(theme,base,.3f));g.fill(l+3,212,r-3,214,accent);}g.drawCenteredString(f,labels[k],(l+r)/2,199,page==pages[k]?WHITE:MUTED);}
 }
 private static void tile(GuiGraphics g,int x,int y,int r,int b,String title,String sub,int fill,int icon){var f=Minecraft.getInstance().font;g.fill(x,y+2,r,b+2,0xff10171a);g.fillGradient(x,y,r,b,fill,mix(fill,0xff13202b,.72f));g.renderOutline(x,y,r-x,b-y,mix(fill,0xffc7e2e4,.28f));g.fill(x+1,y+1,r-1,y+3,mix(fill,0xffd5eeee,.35f));int ox=(x+r)/2-11,oy=y+9,c=0xffe5f6f2;g.fill(ox-6,oy-3,ox+28,oy+28,mix(fill,0xff111c24,.35f));
  switch(icon){case 0->{g.renderOutline(ox+2,oy+2,19,19,c);g.renderOutline(ox+5,oy+5,13,13,c);g.fill(ox+9,oy+9,ox+14,oy+14,c);}case 1->{g.fill(ox+10,oy+1,ox+14,oy+21,c);g.fill(ox+3,oy+8,ox+20,oy+12,c);g.fill(ox+2,oy+2,ox+6,oy+6,c);g.fill(ox+17,oy+2,ox+21,oy+6,c);g.renderOutline(ox+1,oy+1,22,22,c);}case 2->{g.renderOutline(ox+1,oy+6,22,15,c);g.fill(ox+5,oy+2,ox+13,oy+6,c);g.renderOutline(ox+8,oy+8,9,9,c);}case 3->{g.renderOutline(ox+5,oy+5,15,15,c);g.fill(ox+10,oy+1,ox+15,oy+5,c);g.fill(ox+10,oy+20,ox+15,oy+24,c);g.fill(ox+1,oy+10,ox+5,oy+15,c);g.fill(ox+20,oy+10,ox+24,oy+15,c);g.fill(ox+10,oy+10,ox+15,oy+15,c);}case 4->{g.fill(ox+4,oy+7,ox+21,oy+15,c);g.fill(ox+8,oy+3,ox+17,oy+7,c);g.fill(ox+3,oy+17,ox+6,oy+20,c);g.fill(ox+11,oy+17,ox+14,oy+20,c);g.fill(ox+19,oy+17,ox+22,oy+20,c);}}
  g.drawCenteredString(f,f.plainSubstrByWidth(title,r-x-8),(x+r)/2,y+41,WHITE);g.drawCenteredString(f,f.plainSubstrByWidth(sub,r-x-8),(x+r)/2,y+54,MUTED);}
 private static void gps(GuiGraphics g,MultimediaState s,Viewport v,List<RoutePlan.Point> draft,boolean editing){var f=Minecraft.getInstance().font;g.fill(8,28,352,184,0xff29332d);if(v==null)v=new Viewport(s.vehicle().getX(),s.vehicle().getZ(),.60);DashboardTexture.clip(g,8,28,352,184);try{
   int minX=(int)Math.floor(v.world(8,28).x()),maxX=(int)Math.ceil(v.world(352,184).x()),minZ=(int)Math.floor(v.world(8,28).z()),maxZ=(int)Math.ceil(v.world(352,184).z());boolean received=false;
   List<int[]> coords=new ArrayList<>();for(int z=Math.floorDiv(minZ,MapSources.SIZE)*MapSources.SIZE;z<=maxZ;z+=MapSources.SIZE)for(int x=Math.floorDiv(minX,MapSources.SIZE)*MapSources.SIZE;x<=maxX;x+=MapSources.SIZE)coords.add(new int[]{x,z});final Viewport centered=v;coords.sort(Comparator.comparingDouble(a->Math.hypot(a[0]+128-centered.x(),a[1]+128-centered.z())));for(int[] a:coords){int x=a[0],z=a[1];var tile=MapSources.tile(x,z);if(tile!=null){received=true;int size=Math.max(1,(int)Math.ceil(MapSources.SIZE*v.scale));g.blit(tile,v.sx(x),v.sy(z),size,size,0,0,256,256,256,256);}}
   RoutePlan r=s.active();var here=s.position();
   if(r!=null){
    double progress=s.routeProgress();for(int i=0;i<r.points().size()-1;i++){var a=r.points().get(i);var b=r.points().get(i+1);double fraction=Math.max(0,Math.min(1,progress-i));var middle=RoutePlan.interpolate(a,b,fraction);line(g,v,a,b,0xffe6d9aa,5,false);if(fraction>0)line(g,v,a,middle,0xff141917,3,false);if(fraction<1)line(g,v,middle,b,GOLD,3,false);}
    if(s.reached()<r.points().size()){var q=r.nearest(here,Math.max(0,s.reached()-1));if(q!=null&&q.distance()>RoutePlan.OFF_ROUTE)line(g,v,here,q.point(),GOLD,2,true);}
    endpoints(g,v,r.points());
   }
   for(int i=1;i<draft.size();i++){line(g,v,draft.get(i-1),draft.get(i),0xff17312e,4,false);line(g,v,draft.get(i-1),draft.get(i),0xff8ad4c4,2,false);}
   if(!draft.isEmpty())endpoints(g,v,draft);
   int cx=v.sx(here.x()),cy=v.sy(here.z());heading(g,cx,cy,s.vehicle().getYRot());if(!received)g.drawCenteredString(f,MapSources.loading()?"Loading map...":MapSources.status(),180,36,WHITE);
  }finally{DashboardTexture.unclip(g);}g.fill(8,169,352,184,0xff111e1e);g.drawString(f,editing?"DRAW • drag to trace route":"GPS  •  "+MapSources.status()+(MapSources.loading()?" …":""),13,173,WHITE,false);RoutePlan r=s.active();if(r!=null){String distance=s.reached()>=r.points().size()?"ARRIVED":Math.round(r.remaining(s.position(),s.reached()))+" m";g.drawString(f,distance,346-f.width(distance),173,GOLD,false);}
 }
 private static void endpoints(GuiGraphics g,Viewport v,List<RoutePlan.Point> points){
  var f=Minecraft.getInstance().font;for(int i=0;i<2;i++){if(i==1&&points.size()<2)break;var p=points.get(i==0?0:points.size()-1);int x=v.sx(p.x()),y=v.sy(p.z());int c=i==0?0xff53c991:0xffe9675f;String label=i==0?"START":"DESTINATION";
   g.fill(x-4,y-4,x+5,y+5,0xff10191a);g.fill(x-3,y-3,x+4,y+4,c);int tx=Math.max(9,Math.min(351-f.width(label),x+6)),ty=Math.max(29,Math.min(158,y+(i==0?-12:5)));g.fill(tx-1,ty-1,tx+f.width(label)+1,ty+9,0xc0000000);g.drawString(f,label,tx,ty,c,false);
  }
 }
 private static void heading(GuiGraphics g,int x,int y,float yaw){
  var pose=g.pose();pose.pushPose();pose.translate(x,y,0);pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(yaw));
  for(int j=-7;j<=7;j++){int w=Math.max(1,(7-j)/2);g.fill(-w-1,j,w+2,j+1,0xff10191a);}
  for(int j=-5;j<=5;j++){int w=Math.max(0,(6-j)/2);g.fill(-w,j,w+1,j+1,0xfff0f7f5);}
  g.fill(-1,-5,2,-1,0xff5daea9);pose.popPose();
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
