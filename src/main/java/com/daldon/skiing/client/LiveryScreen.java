package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.util.Mth;

public final class LiveryScreen extends Screen {
 private final Entity car;
 private String design;
 private int zone,seat,left,top,w,h,previewWidth,viewY,viewBottom;
 private float angle=145,elevation=34;
 private boolean dragPreview;
 private Button pattern,dye,upholstery;
 private final Button[] zones=new Button[LiveryDesign.ZONES.length];
 public LiveryScreen(Entity car){
  super(Component.literal("Expedition workshop"));this.car=car;
  if(car instanceof PickupEntity p){design=p.decals();seat=p.seatTint();}
  else if(car instanceof VintageEntity v){design=v.decals();seat=v.seatTint();}
  else {design=LiveryDesign.EMPTY;seat=-1;}
  design=LiveryDesign.valid(design);
 }
 public static void open(Entity target){
  var mc=Minecraft.getInstance();if(mc.player==null)return;
  float speed=target instanceof PickupEntity p?p.speed():target instanceof VintageEntity v?v.speed():1;
  if(Math.abs(speed)>.05){mc.player.displayClientMessage(Component.literal("Park the vehicle first."),true);return;}
  mc.setScreen(new LiveryScreen(target));
 }
 @Override public boolean isPauseScreen(){return false;}
 private int pattern(){return LiveryDesign.pattern(design,zone);}
 private int tint(){return LiveryDesign.tint(design,zone);}
 private void select(int z){
  zone=z;angle=switch(z){case 1,5,7->-90;case 2,6,8->90;case 4->0;default->155;};
  elevation=z==0?48:z==3?77:14;refresh();
 }
 private void changePattern(int delta){design=LiveryDesign.set(design,zone,(pattern()+delta+LiveryDesign.PATTERNS.length)%LiveryDesign.PATTERNS.length,tint());refresh();}
 private void changeTint(int delta){design=LiveryDesign.set(design,zone,pattern(),(tint()+delta+16)%16);refresh();}
 private void refresh(){
  pattern.setMessage(Component.literal(LiveryDesign.PATTERNS[pattern()]));
  dye.setMessage(Component.literal(LiveryDesign.colorName(tint())));
  upholstery.setMessage(Component.literal(seat<0?"Original":DyeColor.byId(seat).getName()));
  for(int z=0;z<zones.length;z++)if(zones[z]!=null){zones[z].active=z!=zone;zones[z].setMessage(Component.literal(LiveryDesign.ZONES[z]+(LiveryDesign.pattern(design,z)>0?" *":"")));}
 }
 @Override protected void init(){
  w=Math.min(424,width-8);h=Math.min(242,height-8);left=(width-w)/2;top=(height-h)/2;previewWidth=w-142;viewY=top+72;viewBottom=top+h-30;
  int rowW=(w-14)/5;
  for(int z=0;z<zones.length;z++){final int id=z;zones[z]=addRenderableWidget(Button.builder(Component.literal(LiveryDesign.ZONES[z]),b->select(id)).bounds(left+7+(z%5)*rowW,top+29+(z/5)*20,rowW-2,18).build());}
  int x=left+previewWidth+8,rw=w-previewWidth-16;
  int pY=viewY+10,cY=viewY+42,sY=viewY+74;
  addRenderableWidget(Button.builder(Component.literal("<"),b->changePattern(-1)).bounds(x,pY,18,18).build());
  pattern=addRenderableWidget(Button.builder(Component.empty(),b->changePattern(1)).bounds(x+19,pY,rw-38,18).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->changePattern(1)).bounds(x+rw-18,pY,18,18).build());
  addRenderableWidget(Button.builder(Component.literal("<"),b->changeTint(-1)).bounds(x,cY,18,18).build());
  dye=addRenderableWidget(Button.builder(Component.empty(),b->changeTint(1)).bounds(x+19,cY,rw-38,18).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->changeTint(1)).bounds(x+rw-18,cY,18,18).build());
  upholstery=addRenderableWidget(Button.builder(Component.empty(),b->{seat=(seat+2)%17-1;refresh();}).bounds(x,sY,rw,18).build());
  addRenderableWidget(Button.builder(Component.literal("<"),b->angle-=45).bounds(left+9,top+h-26,24,18).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->angle+=45).bounds(left+previewWidth-32,top+h-26,24,18).build());
  addRenderableWidget(Button.builder(Component.literal("Cancel"),b->onClose()).bounds(x,top+h-26,(rw-5)/2,18).build());
  addRenderableWidget(Button.builder(Component.literal("Apply"),b->{SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.LiverySelection(car.getId(),design,seat));onClose();}).bounds(x+(rw-5)/2+5,top+h-26,rw-(rw-5)/2-5,18).build());
  refresh();
 }
 private boolean inPreview(double x,double y){return x>left+8&&x<left+previewWidth-7&&y>viewY&&y<viewBottom;}
 @Override public boolean mouseClicked(double x,double y,int button){
  if(button==0&&inPreview(x,y)){dragPreview=true;setDragging(true);return true;}
  return super.mouseClicked(x,y,button);
 }
 @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
  if(button==0&&dragPreview){angle=Mth.wrapDegrees(angle+(float)dx*1.35f);elevation=Mth.clamp(elevation+(float)dy*.85f,-15,85);return true;}
  return super.mouseDragged(x,y,button,dx,dy);
 }
 @Override public boolean mouseReleased(double x,double y,int button){if(dragPreview){dragPreview=false;setDragging(false);return true;}return super.mouseReleased(x,y,button);}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){
  renderBackground(g);g.fill(left,top,left+w,top+h,0xff293238);g.fill(left+2,top+2,left+w-2,top+h-2,0xffc7cdce);
  g.fill(left+6,top+6,left+w-6,top+25,0xff435057);g.drawString(font,title,left+11,top+11,0xffedf2f2,false);
  g.fill(left+8,viewY,left+previewWidth-7,viewBottom,0xff8e9ba1);
  int x=left+previewWidth+8, rw=w-previewWidth-16;
  g.drawString(font,"Symbol",x,viewY,0xff34434a,false);g.drawString(font,"Decal color",x,viewY+32,0xff34434a,false);g.drawString(font,"Seat color",x,viewY+64,0xff34434a,false);
  if(viewBottom>viewY+110&&pattern()>0){
   int id=pattern(),rgb=LiveryDesign.rgb(tint());
   int xx=x+(rw-56)/2,yy=viewY+96;g.fill(xx-2,yy-2,xx+58,yy+30,0xff48555b);
   com.mojang.blaze3d.systems.RenderSystem.setShaderColor((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,1);
   // blit a 128x64 symbol tile at 56x28 screen pixels
   g.blit(LiveryTextures.SYMBOLS,xx,yy,56,28,id%4*128,id/4*64,128,64,LiveryDesign.ATLAS_WIDTH,LiveryDesign.ATLAS_HEIGHT);
   com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);
  }
  g.drawCenteredString(font,"Drag to rotate",left+previewWidth/2,top+h-21,0xff34434a);
  if(!car.isRemoved()){
   g.flush();g.enableScissor(left+8,viewY,left+previewWidth-7,viewBottom);var pose=g.pose();pose.pushPose();
   float scale=Math.min((previewWidth-20)/5.7f,(viewBottom-viewY-8)/4.3f);
   // Rotate about the car's center, not the ground plane. This keeps it inside the preview.
   pose.translate(left+previewWidth*.5f,(viewY+viewBottom)*.5f,100);
   pose.mulPose(Axis.ZP.rotationDegrees(180));pose.scale(scale,scale,-scale);
   pose.mulPose(Axis.XP.rotationDegrees(-elevation));pose.translate(0,-1.30,0);
   var buffers=Minecraft.getInstance().renderBuffers().bufferSource();Lighting.setupForEntityInInventory();
   try{ExpeditionVisual.preview(car,angle,pose,buffers,design,seat);buffers.endBatch();}
   finally{pose.popPose();Lighting.setupFor3DItems();g.disableScissor();}
  }
  super.render(g,mx,my,partial);
 }
}
