package com.daldon.skiing.client;

import com.daldon.skiing.*;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.DyeColor;
import net.minecraft.util.Mth;

public final class ResprayScreen extends AbstractContainerScreen<ResprayMenu> {
 private int choice;private float angle=145,elevation=28;private boolean rotating;
 private Button apply;
 public ResprayScreen(ResprayMenu m,Inventory inv,Component title){super(m,inv,title);imageWidth=316;imageHeight=192;choice=VehicleWorkshop.color(m.vehicle);}
 @Override protected void init(){
  super.init();
  addRenderableWidget(Button.builder(Component.translatable("gui.cancel"),b->onClose()).bounds(leftPos+211,topPos+165,48,18).build());
  apply=addRenderableWidget(Button.builder(Component.translatable("gui.daldonsskiing.apply"),b->{if(minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,choice+1);}).bounds(leftPos+262,topPos+165,47,18).build());
 }
 private int paletteX(){return leftPos+216;}private int paletteY(){return topPos+39;}
 private boolean inPreview(double x,double y){return x>=leftPos+8&&x<leftPos+206&&y>=topPos+25&&y<topPos+155;}
 private void select(int c){choice=c;}
 @Override public boolean mouseClicked(double x,double y,int button){
  if(button==0){
   int px=paletteX(),py=paletteY();
   for(int i=0;i<16;i++){int xx=px+i%4*22,yy=py+i/4*23;if(x>=xx&&x<xx+20&&y>=yy&&y<yy+21){select(i);return true;}}
   if(x>=px&&x<px+86&&y>=py+94&&y<py+112){select(-1);return true;}
   if(inPreview(x,y)){rotating=true;setDragging(true);return true;}
  }return super.mouseClicked(x,y,button);
 }
 @Override public boolean mouseDragged(double x,double y,int b,double dx,double dy){
  if(b==0&&rotating){angle=Mth.wrapDegrees(angle+(float)dx*1.35f);elevation=Mth.clamp(elevation+(float)dy*.85f,-15,75);return true;}return super.mouseDragged(x,y,b,dx,dy);
 }
 @Override public boolean mouseReleased(double x,double y,int b){if(rotating){rotating=false;setDragging(false);return true;}return super.mouseReleased(x,y,b);}
 private String name(){return choice<0?"Original":DyeColor.byId(choice).getName().replace('_',' ');}
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
  int x=leftPos,y=topPos;g.fill(x,y,x+imageWidth,y+imageHeight,0xff293238);g.fill(x+2,y+2,x+imageWidth-2,y+imageHeight-2,0xffc7cdce);g.fill(x+5,y+5,x+imageWidth-5,y+21,0xff435057);
  g.fill(x+8,y+25,x+206,y+155,0xff8e9ba1);
  g.drawCenteredString(font,Component.translatable("gui.daldonsskiing.body_color"),x+260,y+27,0xff34434a);
  int px=paletteX(),py=paletteY();for(int i=0;i<16;i++){int xx=px+i%4*22,yy=py+i/4*23;int rgb=DyeColor.byId(i).getFireworkColor();
   g.fill(xx,yy,xx+20,yy+21,i==choice?0xffffdc6a:0xff48555b);g.fill(xx+2,yy+2,xx+18,yy+19,0xff000000|rgb);}
  g.fill(px,py+94,px+86,py+112,choice<0?0xffffdc6a:0xff48555b);g.fill(px+2,py+96,px+84,py+110,0xff394148);g.drawCenteredString(font,"Original",px+43,py+99,0xffeeeeee);
  g.drawCenteredString(font,name(),x+107,y+160,0xff34434a);
  if(apply!=null)apply.active=menu.vehicle!=null&&choice!=VehicleWorkshop.color(menu.vehicle);
  var e=menu.vehicle;if(e!=null&&!e.isRemoved()){
   String design=e instanceof PickupEntity p?p.decals():e instanceof VintageEntity v?v.decals():LiveryDesign.EMPTY;
   int seat=e instanceof PickupEntity p?p.seatTint():e instanceof VintageEntity v?v.seatTint():-1;
   g.flush();g.enableScissor(x+8,y+25,x+206,y+155);var pose=g.pose();pose.pushPose();
   float scale=27;pose.translate(x+107,y+90,100);pose.mulPose(Axis.ZP.rotationDegrees(180));pose.scale(scale,scale,-scale);
   pose.mulPose(Axis.XP.rotationDegrees(-elevation));pose.translate(0,-1.30,0);
   var buffers=minecraft.renderBuffers().bufferSource();Lighting.setupForEntityInInventory();
   try{ExpeditionVisual.previewPaint(e,angle,pose,buffers,design,seat,choice);buffers.endBatch();}
   finally{pose.popPose();Lighting.setupFor3DItems();g.disableScissor();}
  }
 }
 @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,title,9,9,0xffedf2f2,false);}
 @Override public void render(GuiGraphics g,int x,int y,float partial){renderBackground(g);super.render(g,x,y,partial);}
}
