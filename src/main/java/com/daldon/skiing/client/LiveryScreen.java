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

public final class LiveryScreen extends Screen {
 private final Entity car;
 private int pattern,tint,seat,left,top,w,h,previewWidth;
 private float angle=35;
 private Button design,dye,upholstery;
 public LiveryScreen(Entity car){
  super(Component.literal("Expedition workshop"));this.car=car;
  if(car instanceof PickupEntity p){pattern=p.livery();tint=p.liveryTint();seat=p.seatTint();}
  else if(car instanceof VintageEntity v){pattern=v.livery();tint=v.liveryTint();seat=v.seatTint();}
 }
 public static void open(Entity target){
  var mc=Minecraft.getInstance();if(mc.player==null)return;
  float speed=target instanceof PickupEntity p?p.speed():target instanceof VintageEntity v?v.speed():1;
  if(Math.abs(speed)>.05){mc.player.displayClientMessage(Component.literal("Park the vehicle first."),true);return;}
  mc.setScreen(new LiveryScreen(target));
 }
 @Override public boolean isPauseScreen(){return false;}
 private String label(int i){String s=LiveryTool.PATTERNS[i].replace('_',' ');return Character.toUpperCase(s.charAt(0))+s.substring(1);}
 private void refresh(){design.setMessage(Component.literal(label(pattern)));dye.setMessage(Component.literal(DyeColor.byId(tint).getName()));upholstery.setMessage(Component.literal(seat<0?"Original":DyeColor.byId(seat).getName()));}
 @Override protected void init(){
  w=Math.min(392,width-12);h=Math.min(220,height-12);left=(width-w)/2;top=(height-h)/2;previewWidth=w-142;
  int x=left+previewWidth+9,rw=w-previewWidth-18;
  design=addRenderableWidget(Button.builder(Component.empty(),b->{pattern=(pattern+1)%LiveryTool.PATTERNS.length;refresh();}).bounds(x,top+44,rw,20).build());
  dye=addRenderableWidget(Button.builder(Component.empty(),b->{tint=(tint+1)%16;refresh();}).bounds(x,top+82,rw,20).build());
  upholstery=addRenderableWidget(Button.builder(Component.empty(),b->{seat=(seat+2)%17-1;refresh();}).bounds(x,top+120,rw,20).build());
  addRenderableWidget(Button.builder(Component.literal("<"),b->angle-=45).bounds(left+10,top+h-28,27,19).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->angle+=45).bounds(left+previewWidth-35,top+h-28,27,19).build());
  addRenderableWidget(Button.builder(Component.literal("Cancel"),b->onClose()).bounds(x,top+h-28,(rw-5)/2,19).build());
  addRenderableWidget(Button.builder(Component.literal("Apply"),b->{SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.LiverySelection(car.getId(),pattern,tint,seat));onClose();}).bounds(x+(rw-5)/2+5,top+h-28,rw-(rw-5)/2-5,19).build());
  refresh();
 }
 @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){
  if(button==0&&x>left&&x<left+previewWidth&&y>top+27&&y<top+h-31){angle+=(float)dx*.8f;return true;}return super.mouseDragged(x,y,button,dx,dy);
 }
 @Override public void render(GuiGraphics g,int mx,int my,float partial){
  renderBackground(g);g.fill(left,top,left+w,top+h,0xff293238);g.fill(left+2,top+2,left+w-2,top+h-2,0xffc7cdce);
  g.fill(left+6,top+6,left+w-6,top+25,0xff435057);g.drawString(font,title,left+11,top+11,0xffedf2f2,false);
  g.fill(left+8,top+29,left+previewWidth-7,top+h-32,0xff8e9ba1);
  int x=left+previewWidth+9;g.drawString(font,"Design",x,top+34,0xff34434a,false);g.drawString(font,"Decal color",x,top+72,0xff34434a,false);g.drawString(font,"Seat color",x,top+110,0xff34434a,false);
  if(h>=205){g.drawString(font,"Paint stays unchanged",x,top+153,0xff34434a,false);}
  g.drawCenteredString(font,"Drag to rotate",left+previewWidth/2,top+h-23,0xff34434a);
  if(!car.isRemoved()){
   g.flush();var pose=g.pose();pose.pushPose();
   float scale=Math.min((previewWidth-18)/6.7f,(h-70)/4.3f);
   pose.translate(left+previewWidth*.5f,top+29+(h-62)*.72f,100);
   pose.mulPose(Axis.ZP.rotationDegrees(180));pose.scale(scale,scale,-scale);
   pose.mulPose(Axis.XP.rotationDegrees(17));
   var buffers=Minecraft.getInstance().renderBuffers().bufferSource();Lighting.setupForEntityInInventory();
   try{ExpeditionVisual.preview(car,angle,pose,buffers,pattern,tint,seat);buffers.endBatch();}
   finally{pose.popPose();Lighting.setupFor3DItems();}
  }
  super.render(g,mx,my,partial);
 }
}
