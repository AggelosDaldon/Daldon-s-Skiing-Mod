package com.daldon.skiing.client;
import com.daldon.skiing.GloveMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class GloveScreen extends AbstractContainerScreen<GloveMenu>{
 public GloveScreen(GloveMenu m,Inventory i,Component c){super(m,i,c);imageWidth=176;imageHeight=179;inventoryLabelY=85;}
 @Override protected void renderBg(GuiGraphics g,float p,int mx,int my){
  int x=leftPos,y=topPos;g.fill(x,y,x+176,y+179,0xff293238);g.fill(x+2,y+2,x+174,y+177,0xffc7cdce);g.fill(x+5,y+5,x+171,y+18,0xff435057);
  for(var s:menu.slots){g.fill(x+s.x-1,y+s.y-1,x+s.x+17,y+s.y+17,0xff555a5d);g.fill(x+s.x,y+s.y,x+s.x+16,y+s.y+16,0xff92999b);}
 }
 @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,title,8,7,0xffe6eceb,false);g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xff404040,false);}
 @Override public void render(GuiGraphics g,int x,int y,float p){renderBackground(g);super.render(g,x,y,p);renderTooltip(g,x,y);}
}
