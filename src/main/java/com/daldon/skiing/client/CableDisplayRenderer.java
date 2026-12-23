package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.LightTexture;
public final class CableDisplayRenderer implements BlockEntityRenderer<CableControllerEntity>{
 private final Font font;
 public CableDisplayRenderer(BlockEntityRendererProvider.Context c){font=c.getFont();}
 @Override public void render(CableControllerEntity c,float partial,PoseStack p,MultiBufferSource b,int light,int overlay){
  if(!c.getBlockState().is(Skiing.DISPLAY.get()))return;
  var facing=c.getBlockState().getValue(CableControllerBlock.FACING);
  p.pushPose();p.translate(.5,.5,.5);p.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));p.translate(0,0,.432);p.scale(.0066f,-.0066f,.0066f);
  text(c.status,p,b,-23,c.status.equals("OBSTRUCTED")?0xffff6554:0xff9ee4b5);
  String[] cars=c.locations.split(" [|] ");
  int panel=0;
  if(c.getLevel()!=null&&c.route!=null){
    var left=facing.getCounterClockWise();
    for(int i=1;i<=8;i++){var neighbor=c.getLevel().getBlockEntity(c.getBlockPos().relative(left,i));if(!(neighbor instanceof CableControllerEntity d)||!d.getBlockState().is(Skiing.DISPLAY.get())||!c.route.equals(d.route)||d.getBlockState().getValue(CableControllerBlock.FACING)!=facing)break;panel++;}
  }
  int start=panel*3;
  for(int i=start;i<Math.min(start+3,cars.length);i++)text(cars[i],p,b,-9+12*(i-start),0xffd5e6da);
  if(panel==0&&cars.length>3)text("+ panels for cabins",p,b,27,0xffb7c8ba);
  p.popPose();
 }
 void text(String s,PoseStack p,MultiBufferSource b,int y,int color){s=font.plainSubstrByWidth(s,90);font.drawInBatch(s,-font.width(s)/2f,y,color,false,p.last().pose(),b,Font.DisplayMode.NORMAL,0,LightTexture.FULL_BRIGHT);}
}
