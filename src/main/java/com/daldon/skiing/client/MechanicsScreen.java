package com.daldon.skiing.client;

import com.daldon.skiing.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class MechanicsScreen extends AbstractContainerScreen<MechanicsMenu> {
 public MechanicsScreen(MechanicsMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=176;imageHeight=174;inventoryLabelY=79;}
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
  int x=leftPos,y=topPos;g.fill(x,y,x+176,y+174,0xff293238);g.fill(x+2,y+2,x+174,y+172,0xffc7cdce);g.fill(x+5,y+5,x+171,y+20,0xff435057);
  g.drawCenteredString(font,Component.translatable("gui.daldonsskiing.upgrades"),x+88,y+28,0xff34434a);
  for(var s:menu.slots){g.fill(x+s.x-1,y+s.y-1,x+s.x+17,y+s.y+17,0xff555a5d);g.fill(x+s.x,y+s.y,x+s.x+16,y+s.y+16,0xff92999b);}
  g.drawCenteredString(font,Component.translatable("gui.daldonsskiing.upgrade_hint"),x+88,y+64,0xff34434a);
 }
 @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,title,8,9,0xffedf2f2,false);g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xff404040,false);}
 @Override public void render(GuiGraphics g,int x,int y,float partial){renderBackground(g);super.render(g,x,y,partial);renderTooltip(g,x,y);}
}
