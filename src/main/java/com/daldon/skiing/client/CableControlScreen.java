package com.daldon.skiing.client;
import com.daldon.skiing.*;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.Vec3;
public final class CableControlScreen extends AbstractContainerScreen<CableControlMenu>{
 int selected=0,scroll=0;boolean expanded=false;Button power,stop,spawn,spaced,minus,plus,slow,fast,door,lift;
 int mapPoint=-1,mapFraction=0;
 public CableControlScreen(CableControlMenu m,Inventory inv,Component t){super(m,inv,t);imageWidth=316;imageHeight=254;expanded=!m.writable;}
 Button button(int x,int y,int w,String s,Runnable run){return addRenderableWidget(Button.builder(Component.literal(s),b->run.run()).bounds(leftPos+x,topPos+y,w,18).build());}
 void send(int n){if(menu.writable&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,n);}
 @Override protected void init(){
  imageWidth=expanded?Math.min(width-20,500):316;imageHeight=expanded?Math.min(height-20,310):254;super.init();clearWidgets();
  button(imageWidth-78,7,70,expanded?"Collapse":"Expand map",()->{expanded=!expanded;init();});
  if(expanded){
   if(menu.writable){spawn=button(imageWidth-224,imageHeight-22,106,"Add cabin here",this::addHere);spaced=button(imageWidth-114,imageHeight-22,106,"Add spaced",()->send(9));}
   return;
  }
  power=button(9,224,75,"START",()->send(0));
  slow=button(93,224,20,"-",()->send(1));fast=button(164,224,20,"+",()->send(2));
  stop=button(9,153,95,"Toggle stop",()->send(3));minus=button(9,176,22,"-",()->send(4));plus=button(83,176,22,"+",()->send(5));
  spawn=button(192,224,56,"Add here",this::addHere);
  spaced=button(250,224,56,"+ Spaced",()->send(9));
  lift=button(136,198,170,"Lift type",()->send(8));
  door=button(9,198,120,"Door: Rear",()->send(7));
  button(109,28,20,"^",()->scroll=Math.max(0,scroll-1));button(109,119,20,"v",()->scroll=Math.min(Math.max(0,menu.nodes.size()-5),scroll+1));
 }
 void addHere(){if(!menu.writable)return;if(mapPoint<0)send(6);else SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.CablePlacement(menu.containerId,mapPoint,mapFraction));}
 @Override protected void containerTick(){super.containerTick();if(spawn!=null&&spaced!=null){spawn.active=spaced.active=menu.writable&&menu.count()<CableRoute.MAX_CABINS;}if(power!=null&&!expanded){lift.setMessage(Component.literal(menu.chair()?"Lift: Chairlift":"Lift: Gondola"));lift.active=menu.writable&&!menu.running();power.setMessage(Component.literal(menu.running()?"SHUT DOWN":"START"));power.active=menu.writable;stop.active=menu.writable&&selected>0&&selected<menu.nodes.size()-1;minus.active=plus.active=slow.active=fast.active=menu.writable;door.active=menu.writable&&menu.nodes.get(selected).station();door.setMessage(Component.literal("Door: "+new String[]{"Rear","Left","Front","Right"}[menu.door(selected)%4]));}}
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
  int x=leftPos,y=topPos;g.fill(x,y,x+imageWidth,y+imageHeight,0xff2a3035);g.fill(x+3,y+3,x+imageWidth-3,y+imageHeight-3,0xff293a42);g.fill(x+5,y+5,x+imageWidth-5,y+27,0xff173039);
  g.drawString(font,"CABLE CONTROL",x+10,y+11,0xfff3f4ec,false);
  if(expanded){map(g,x+10,y+34,imageWidth-20,imageHeight-59);if(menu.writable)g.drawString(font,font.plainSubstrByWidth(targetLabel(),Math.max(0,imageWidth-242)),x+10,y+imageHeight-17,0xffd5e8e5,false);return;}
  g.fill(x+9,y+29,x+107,y+139,0xff232c30);
  for(int j=0;j<5;j++){int i=scroll+j;if(i>=menu.nodes.size())break;int yy=y+32+j*21;if(i==selected)g.fill(x+11,yy,x+105,yy+19,0xff436f70);var n=menu.nodes.get(i);g.drawString(font,(menu.stop(i)?"■ ":"· ")+(i+1)+"  "+(n.station()?"Station":"Support"),x+14,yy+5,menu.stop(i)?0xffc8dea8:0xffe6d9c0,false);}
  g.drawString(font,font.plainSubstrByWidth(targetLabel(),122),x+10,y+143,0xffd5e8e5,false);g.drawString(font,menu.waitAt(selected)+" s",x+40,y+181,0xffd5e8e5,false);
  map(g,x+136,y+32,170,162);g.drawString(font,menu.speed()+" km/h",x+117,y+229,0xffd5e8e5,false);
 }
 void line(GuiGraphics g,int x,int y,int a,int b,int color){int steps=Math.max(Math.abs(a-x),Math.abs(b-y));for(int i=0;i<=steps;i++){float t=i/(float)Math.max(1,steps);int px=Math.round(x+(a-x)*t),py=Math.round(y+(b-y)*t);g.fill(px,py,px+2,py+2,color);}}
 void map(GuiGraphics g,int x,int y,int w,int h){
  g.fill(x,y,x+w,y+h,0xff1a252c);
  for(int i=12;i<w;i+=16)g.fill(x+i,y,x+i+1,y+h,0xff283a43);for(int i=12;i<h;i+=16)g.fill(x,y+i,x+w,y+i+1,0xff283a43);
  var path=CableRoute.path(menu.nodes);
  var layout=layout(x,y,w,h);int[] px=layout.x(),py=layout.y();
  for(int i=0;i<path.size();i++){int j=(i+1)%path.size();line(g,px[i],py[i],px[j],py[j],0xffa4bcc4);}
  for(int i=0;i<menu.nodes.size();i++){int c=menu.stop(i)?0xffe6bd77:0xff78918a;g.fill(px[i]-3,py[i]-3,px[i]+4,py[i]+4,c);if(expanded)g.drawString(font,""+(i+1),px[i]+4,py[i]-8,0xffecd99f,false);}
  for(int i=0;i<menu.count();i++){int p=Math.max(0,Math.min(path.size()-1,menu.car(i,1))),q=(p+1)%path.size();float f=menu.car(i,2)/1000f;int a=Math.round(px[p]+(px[q]-px[p])*f),b=Math.round(py[p]+(py[q]-py[p])*f);g.fill(a-3,b-3,a+4,b+4,0xffed9b66);if(expanded)g.drawString(font,"C"+(i+1),a+5,b+3,0xfff6b49b,false);}
  if(menu.writable){int i=mapPoint<0?selected==menu.nodes.size()-1?menu.nodes.size()+11:selected:mapPoint,j=(i+1)%path.size();double f=mapPoint<0?0:mapFraction/1000d;int a=(int)Math.round(px[i]+(px[j]-px[i])*f),b=(int)Math.round(py[i]+(py[j]-py[i])*f);g.renderOutline(a-5,b-5,11,11,0xff8ce6cb);g.fill(a-1,b-1,a+2,b+2,0xff8ce6cb);}
  g.drawString(font,menu.count()+" cabins | "+(menu.blocked()?"OBSTRUCTED":menu.running()?"RUN":"STOP"),x+5,y+h-12,menu.blocked()?0xffff8c77:0xffd0e4e6,false);
 }
 private record MapLayout(int[] x,int[] y){}
 private MapLayout layout(int x,int y,int w,int h){
  var path=CableRoute.path(menu.nodes);double minX=1e9,maxX=-1e9,minZ=1e9,maxZ=-1e9;for(var p:path){Vec3 v=p.anchor();minX=Math.min(minX,v.x);maxX=Math.max(maxX,v.x);minZ=Math.min(minZ,v.z);maxZ=Math.max(maxZ,v.z);}
  double scale=Math.min((w-26)/Math.max(1,maxX-minX),(h-38)/Math.max(1,maxZ-minZ));int[] px=new int[path.size()],py=new int[path.size()];
  for(int i=0;i<path.size();i++){Vec3 v=path.get(i).anchor();px[i]=x+w/2+(int)((v.x-(maxX+minX)/2)*scale);py[i]=y+(h-18)/2+(int)((v.z-(maxZ+minZ)/2)*scale);}
  return new MapLayout(px,py);
 }
 private String targetLabel(){
  if(mapPoint<0)return "Anchor "+(selected+1);
  var path=CableRoute.path(menu.nodes);var p=path.get(mapPoint);var q=path.get((mapPoint+1)%path.size());
  return p.node()==q.node()?"Turn "+(p.node()+1)+" • "+mapFraction/10+"%":"Cable "+(p.node()+1)+" → "+(q.node()+1)+" • "+mapFraction/10+"%";
 }
 private boolean selectMap(double x,double y){
  if(!menu.writable)return false;
  int mx=leftPos+(expanded?10:136),my=topPos+(expanded?34:32),w=expanded?imageWidth-20:170,h=expanded?imageHeight-59:162;
  if(x<mx||x>=mx+w||y<my||y>=my+h-14)return false;
  var layout=layout(mx,my,w,h);int[] px=layout.x(),py=layout.y();double best=12*12;int chosen=-1;double fraction=0;
  for(int i=0;i<px.length;i++){int j=(i+1)%px.length;double dx=px[j]-px[i],dy=py[j]-py[i],d=dx*dx+dy*dy;if(d<.1)continue;
   double t=Math.max(0,Math.min(1,((x-px[i])*dx+(y-py[i])*dy)/d));double ex=x-px[i]-t*dx,ey=y-py[i]-t*dy,ds=ex*ex+ey*ey;
   if(ds<best){best=ds;chosen=i;fraction=t;}
  }
  if(chosen>=0){mapPoint=chosen;mapFraction=(int)Math.round(fraction*1000);return true;}return false;
 }
 @Override protected void renderLabels(GuiGraphics g,int x,int y){}
 @Override public boolean mouseClicked(double x,double y,int button){if(!expanded&&x>=leftPos+9&&x<leftPos+107&&y>=topPos+32&&y<topPos+137){int index=scroll+(int)(y-topPos-32)/21;if(index<menu.nodes.size()){selected=index;mapPoint=-1;send(10+selected);return true;}}if(button==0&&selectMap(x,y))return true;return super.mouseClicked(x,y,button);}
 @Override public boolean mouseScrolled(double x,double y,double delta){if(!expanded){scroll=Math.max(0,Math.min(Math.max(0,menu.nodes.size()-5),scroll-(int)Math.signum(delta)));return true;}return super.mouseScrolled(x,y,delta);}
 @Override public void render(GuiGraphics g,int x,int y,float p){renderBackground(g);super.render(g,x,y,p);renderTooltip(g,x,y);}
}
