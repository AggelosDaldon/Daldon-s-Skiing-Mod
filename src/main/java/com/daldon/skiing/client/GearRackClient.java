package com.daldon.skiing.client;
import com.daldon.skiing.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class GearRackClient {
 @SubscribeEvent public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){e.enqueueWork(()->net.minecraft.client.gui.screens.MenuScreens.register(Skiing.RACK_MENU.get(),Screen::new));}
 @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerBlockEntityRenderer(Skiing.RACK_ENTITY.get(),Renderer::new);}
 static final class Screen extends AbstractContainerScreen<GearRackMenu>{
  Screen(GearRackMenu m,Inventory i,Component c){super(m,i,c);imageWidth=176;imageHeight=144;inventoryLabelY=51;}
  @Override protected void renderBg(GuiGraphics g,float p,int mx,int my){int x=leftPos,y=topPos;g.fill(x,y,x+176,y+144,0xff33393b);g.fill(x+2,y+2,x+174,y+142,0xffc7c7c7);for(var s:menu.slots){g.fill(x+s.x-1,y+s.y-1,x+s.x+17,y+s.y+17,0xff555555);g.fill(x+s.x,y+s.y,x+s.x+16,y+s.y+16,0xff929292);g.fill(x+s.x+16,y+s.y+1,x+s.x+17,y+s.y+17,0xffeeeeee);g.fill(x+s.x+1,y+s.y+16,x+s.x+17,y+s.y+17,0xffeeeeee);}}
  @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);super.render(g,mx,my,p);renderTooltip(g,mx,my);}
 }
 static final class Renderer implements BlockEntityRenderer<GearRackEntity>{
  final AlpineRenderer.GearModel gear=new AlpineRenderer.GearModel();
  Renderer(BlockEntityRendererProvider.Context c){}
  @Override public void render(GearRackEntity rack,float partial,PoseStack pose,MultiBufferSource b,int light,int overlay){
   var f=rack.getBlockState().getValue(GearRackBlock.FACING);
   pose.pushPose();pose.translate(.5,0,.5);pose.mulPose(Axis.YP.rotationDegrees(rack.kind()==0?180-f.toYRot():-f.toYRot()));
   for(int i=0;i<rack.getContainerSize();i++){var stack=rack.getItem(i);if(stack.isEmpty())continue;
    pose.pushPose();int n=rack.getContainerSize();if(rack.kind()==0)pose.translate((i-2)*.18,.50,0);
    else if(rack.kind()==1)pose.translate(0,1.10,(i-1)*.27);
    else pose.translate(0,.64,-.10);
    if(rack.kind()==0){
     // Both poles occupy one fork slot, separated in depth. The shaft centers
     // match the five exact fork apertures; baskets do not overlap neighboring slots.
     for(int pole=0;pole<2;pole++){
      pose.pushPose();pose.translate(0,pole*.025,(9.8+pole*2.50)/16-.5);
      Minecraft.getInstance().getItemRenderer().renderStatic(stack,ItemDisplayContext.FIXED,light,overlay,pose,b,rack.getLevel(),i);
      pose.popPose();
     }
    }else{
     boolean board=rack.kind()==2;int color=-1;
     for(var entry:(board?Skiing.BOARD_COLORS:Skiing.SKI_COLORS).entrySet())if(stack.is(entry.getValue().get()))color=entry.getKey().getId();
     float scale=1f;pose.scale(scale,scale,scale);
     if(board)pose.mulPose(Axis.ZP.rotationDegrees(90));
     pose.mulPose(Axis.XP.rotationDegrees(90));pose.scale(-1,-1,1);
     gear.draw(board,color,pose,b,light);
    }
    pose.popPose();
   }
   pose.popPose();
  }
 }
}
