package com.daldon.skiing.client.multimedia;
import com.daldon.skiing.SnowmobileNetwork;
import com.daldon.skiing.multimedia.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import java.util.*;
/** Mouse-driven route editor. Left drag traces; right drag pans; scroll zooms. */
public final class MultimediaScreen extends AbstractContainerScreen<MultimediaMenu> {
 private MultimediaView.Viewport viewport;private final ArrayList<RoutePlan.Point> draft=new ArrayList<>();private boolean editing=false,drawDrag,panDrag,library,preview,renaming;private int selected=0;private EditBox name;private RoutePlan pendingSave;private long savedAt,lastView;private boolean follow=true,viewDirty;
 private MultimediaState s(){return menu.state;}
 public MultimediaScreen(MultimediaMenu m,Inventory i,Component title){super(m,i,title);imageWidth=360;imageHeight=242;if(m.state!=null)adoptView();}
 @Override protected void init(){super.init();name=new EditBox(font,leftPos+8,topPos+220,130,17,Component.literal("Route name"));name.setMaxLength(40);name.setValue("Route "+(s()==null?1:s().routes().size()+1));name.setVisible(false);addRenderableWidget(name);}
 private void command(int op,int value,RoutePlan p){if(s()!=null)SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.MultimediaCommand(s().vehicle().getId(),s().revision(),op,value,p==null?null:p.save()));}
 private void adoptView(){var v=s().mapView();viewport=new MultimediaView.Viewport(v.x(),v.z(),v.scale());follow=v.follow();}
 private void sendView(){if(s()==null||viewport==null)return;var t=new net.minecraft.nbt.CompoundTag();t.putDouble("X",viewport.x());t.putDouble("Z",viewport.z());t.putDouble("Scale",viewport.scale());t.putBoolean("Follow",follow);SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.MultimediaCommand(s().vehicle().getId(),s().revision(),7,0,t));lastView=System.currentTimeMillis();viewDirty=false;}
 @Override protected void containerTick(){super.containerTick();if(s()==null)return;long now=System.currentTimeMillis();if(viewDirty&&now-lastView>=200)sendView();else if(!preview&&!viewDirty&&!panDrag&&!drawDrag&&now-lastView>500)adoptView();if(pendingSave!=null){if(s().routes().contains(pendingSave)){pendingSave=null;editing=false;draft.clear();}else if(now-savedAt>5000){pendingSave=null;}}}
 private void click(){net.minecraft.client.Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK,1.25f));}
 private void page(MultimediaState.Page p){if(p==MultimediaState.Page.WEATHER&&!s().installed(MultimediaState.Feature.ANTENNA))return;if(p!=MultimediaState.Page.GPS){editing=false;library=false;preview=false;renaming=false;draft.clear();}command(0,p.ordinal(),null);}
 private boolean gps(){return s()!=null&&s().displayedPage()==MultimediaState.Page.GPS;}
 public boolean displays(net.minecraft.world.entity.Entity car){return s()!=null&&s().vehicle()==car;}
 /** Render the same logical display, including the driver's current map viewport and route draft. */
 public void renderDashboard(GuiGraphics g){if(s()==null||!s().displayPowered()){g.fill(0,0,MultimediaView.WIDTH,MultimediaView.HEIGHT,0xff080808);return;}MultimediaView.render(g,s(),viewport,preview&&selected<s().routes().size()?s().routes().get(selected).points():draft,editing);if(gps()){
   if(library&&!preview){var routes=s().routes();g.fill(14,32,346,164,0xff122121);g.renderOutline(14,32,332,132,0xff77958b);g.drawString(font,"SAVED ROUTES",22,39,0xffecf2e8,false);for(int i=0;i<Math.min(routes.size(),6);i++){int first=Math.max(0,Math.min(selected-5,routes.size()-6));var r=routes.get(first+i);g.fill(20,54+i*16,338,69+i*16,first+i==selected?0xff49625b:0xff243733);g.drawString(font,font.plainSubstrByWidth(r.name(),175),25,58+i*16,0xffedf1ea,false);g.drawString(font,first+i==s().activeIndex()?"ACTIVE":"",273,58+i*16,0xffffbf56,false);}}
  }}
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){if(s()==null)return;g.pose().pushPose();g.pose().translate(leftPos,topPos,0);renderDashboard(g);g.fill(0,216,360,242,0xff10191a);
  if(gps()){
   if(library){String[] labels=renaming?new String[]{"","Save name","Cancel"}:preview?new String[]{"Back","Activate","Rename","Delete"}:new String[]{"Close","Preview","Rename","Activate","Delete"};int n=labels.length;int start=renaming?140:8;int bw=(352-start)/n;for(int i=0;i<n;i++){if(labels[i].isEmpty())continue;int xx=start+i*bw;g.fill(xx,220,xx+bw-2,237,0xff3c5355);g.drawCenteredString(font,labels[i],xx+bw/2,225,0xffdce7df);}g.pose().popPose();name.setVisible(renaming);return;}
   String[] toolbar=editing?new String[]{"","Undo",pendingSave!=null?"Saving":"Save","Cancel"}:new String[]{"New route","Saved routes","Center","Stop"};int[] xs=editing?new int[]{8,145,218,292}:new int[]{8,108,231,294};int[] widths=editing?new int[]{129,63,63,63}:new int[]{94,117,57,58};for(int i=0;i<4;i++){if(toolbar[i].isEmpty())continue;g.fillGradient(xs[i],220,xs[i]+widths[i],237,0xff3c5355,0xff243538);g.renderOutline(xs[i],220,widths[i],17,0xff57706d);g.drawCenteredString(font,toolbar[i],xs[i]+widths[i]/2,225,i==0&&!editing&&!MapSources.ready()?0xff71817a:0xffdce7df);}
  }g.pose().popPose();name.setVisible(gps()&&editing&&!library);
 }
 @Override protected void renderLabels(GuiGraphics g,int mx,int my){}
 @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);super.render(g,mx,my,p);}
 @Override public boolean isPauseScreen(){return false;}
 @Override public boolean mouseClicked(double mx,double my,int button){if(s()==null)return false;double x=mx-leftPos,y=my-topPos;if(button==0&&y>=190&&y<216&&x>=0&&x<360){page(x<64?MultimediaState.Page.HOME:x<112?MultimediaState.Page.CD:x<166?MultimediaState.Page.GPS:x<225?MultimediaState.Page.CAMERA:x<285?MultimediaState.Page.WEATHER:MultimediaState.Page.SETTINGS);return true;}
  if(button==0&&s().displayedPage()==MultimediaState.Page.HOME){if(y>=34&&y<=101&&x>=10&&x<=350)page(x<119?MultimediaState.Page.CD:x<237?MultimediaState.Page.GPS:MultimediaState.Page.CAMERA);else if(y>=112&&y<=179&&x>=10&&x<=236)page(x<119?MultimediaState.Page.SETTINGS:MultimediaState.Page.WEATHER);return true;}
  if(button==0&&s().displayedPage()==MultimediaState.Page.CD&&y>=137&&y<158&&x>=8&&x<352){int i=(int)(x-8)/70;if((x-8)%70<64&&i<5){click();switch(i){case 0->command(9,-1,null);case 1->command(10,1,null);case 2->command(10,0,null);case 3->command(9,1,null);case 4->command(11,0,null);}}return true;}
  if(button==0&&s().displayedPage()==MultimediaState.Page.SETTINGS){if(y>=56&&y<=83&&x>=12&&x<300){command(1,(int)(x-12)/48,null);return true;}if(y>=98&&y<=122){command(2,s().autoReverse()?0:1,null);return true;}if(y>=153&&y<=177&&x>=8&&x<358&&s().installed(MultimediaState.Feature.CAMPER)){command(6,(int)(x-8)/50,null);return true;}}
  if(gps()){
   if(button==0&&y>=220&&y<239&&x>=0&&x<=360){click();if(library){
    if(renaming){if(x<140)return super.mouseClicked(mx,my,button);if(x>=210&&x<281&&selected<s().routes().size()){var r=s().routes().get(selected);var updated=new RoutePlan(name.getValue(),r.dimension(),r.points());if(updated.valid())command(8,selected,updated);}renaming=false;return true;}
    int n=preview?4:5,idx=Math.max(0,Math.min(n-1,(int)(x-8)/(344/n)));if(idx==0){if(preview){preview=false;adoptView();}else library=false;return true;}if(selected>=s().routes().size())return true;var route=s().routes().get(selected);
    if(idx==1&&!preview){preview=true;double minX=route.points().stream().mapToDouble(RoutePlan.Point::x).min().orElse(0),maxX=route.points().stream().mapToDouble(RoutePlan.Point::x).max().orElse(0),minZ=route.points().stream().mapToDouble(RoutePlan.Point::z).min().orElse(0),maxZ=route.points().stream().mapToDouble(RoutePlan.Point::z).max().orElse(0);viewport=new MultimediaView.Viewport((minX+maxX)/2,(minZ+maxZ)/2,Math.max(.12,Math.min(3,Math.min(310/Math.max(1,maxX-minX),125/Math.max(1,maxZ-minZ)))));}
    else if(idx==2){renaming=true;name.setValue(route.name());name.setVisible(true);setFocused(name);}
    else if(idx==(preview?1:3)){command(4,selected,null);library=preview=false;adoptView();}
    else if(idx==n-1){command(5,selected,null);preview=false;selected=Math.max(0,selected-1);}return true;}
    if(editing){if(x<140)return super.mouseClicked(mx,my,button);if(x<211){if(!draft.isEmpty())draft.remove(draft.size()-1);}else if(x<285){if(draft.size()>=2){var r=new RoutePlan(name.getValue(),s().dimension(),draft);if(r.valid()&&pendingSave==null){pendingSave=r;savedAt=System.currentTimeMillis();command(3,0,r);}}}else{editing=false;draft.clear();}return true;}
    if(x>=8&&x<102){if(!MapSources.ready()){return true;}editing=true;draft.clear();name.setValue("Route "+(s().routes().size()+1));}else if(x>=108&&x<225){library=true;selected=Math.max(0,s().activeIndex());}else if(x>=231&&x<288){follow=true;viewport=new MultimediaView.Viewport(s().vehicle().getX(),s().vehicle().getZ(),viewport.scale());viewDirty=true;}else if(x>=294&&x<352)command(4,-1,null);return true;
   }
   if(library&&!preview&&!renaming&&button==0&&y>=54&&y<150){click();int first=Math.max(0,Math.min(selected-5,s().routes().size()-6));selected=Math.min(Math.max(0,s().routes().size()-1),first+(int)(y-54)/16);return true;}
   if(!library&&x>=8&&x<352&&y>=28&&y<169){if(button==0&&editing){drawDrag=true;addPoint(x,y);return true;}if(button==1||button==0&&!editing){panDrag=true;return true;}}
  }return super.mouseClicked(mx,my,button);}
 private void addPoint(double x,double y){if(x<8||x>=352||y<28||y>=169||draft.size()>=RoutePlan.MAX_POINTS)return;var p=viewport.world(x,y);if(draft.isEmpty()||draft.get(draft.size()-1).distance(p)>=Math.max(1.0,4/viewport.scale()))draft.add(p);}
 @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){if(drawDrag){addPoint(x-leftPos,y-topPos);return true;}if(panDrag){follow=false;viewDirty=true;viewport=new MultimediaView.Viewport(viewport.x()-dx/viewport.scale(),viewport.z()-dy/viewport.scale(),viewport.scale());return true;}return super.mouseDragged(x,y,b,dx,dy);}
 @Override public boolean mouseReleased(double x,double y,int b){if(drawDrag||panDrag){drawDrag=panDrag=false;return true;}return super.mouseReleased(x,y,b);}
 @Override public boolean mouseScrolled(double x,double y,double delta){if(gps()){if(library){selected=Math.max(0,Math.min(s().routes().size()-1,selected+(delta>0?-1:1)));return true;}var at=viewport.world(x-leftPos,y-topPos);double scale=Math.max(.12,Math.min(3,viewport.scale()*Math.pow(1.25,delta)));follow=false;viewDirty=true;viewport=new MultimediaView.Viewport(at.x()-(x-leftPos-180)/scale,at.z()-(y-topPos-117)/scale,scale);return true;}return super.mouseScrolled(x,y,delta);}
}
