package com.daldon.skiing.client;
import com.daldon.skiing.PickupMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class PickupScreen extends AbstractContainerScreen<PickupMenu> {
 private EditBox search;
 private final Button[] pages=new Button[3];
 public PickupScreen(PickupMenu m,Inventory inv,Component title){super(m,inv,title);imageWidth=176;imageHeight=260;inventoryLabelY=165;}
 @Override protected void init(){
  super.init();search=new EditBox(font,leftPos+8,topPos+20,160,17,Component.literal("Search all cargo"));search.setHint(Component.literal("Search all cargo..."));search.setMaxLength(80);
  search.setResponder(q->{menu.search(q);if(menu.searching()&&menu.countMatches(menu.page())==0)for(int p=0;p<3;p++)if(menu.countMatches(p)>0){select(p);break;}});
  addRenderableWidget(search);
  for(int i=0;i<3;i++){final int p=i;pages[i]=addRenderableWidget(Button.builder(Component.literal("Bay "+(i+1)),b->select(p)).bounds(leftPos+8+54*i,topPos+37,51,15).build());}
 }
 private void select(int page){if(minecraft.gameMode!=null&&page!=menu.page())minecraft.gameMode.handleInventoryButtonClick(menu.containerId,page);}
 @Override protected void containerTick(){
  super.containerTick();for(int i=0;i<3;i++){pages[i].setMessage(Component.literal(menu.searching()?(i+1)+" ("+menu.countMatches(i)+")":"Bay "+(i+1)));pages[i].active=i!=menu.page();}
 }
 @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
  int x=leftPos,y=topPos;g.fill(x,y,x+176,y+260,0xff293238);g.fill(x+2,y+2,x+174,y+258,0xffc7cdce);
  g.fill(x+5,y+5,x+171,y+18,0xff435057);
  for(var s:menu.slots){if(!s.isActive())continue;g.fill(x+s.x-1,y+s.y-1,x+s.x+17,y+s.y+17,0xff555a5d);g.fill(x+s.x,y+s.y,x+s.x+16,y+s.y+16,0xff92999b);}
 }
 @Override protected void renderLabels(GuiGraphics g,int mx,int my){g.drawString(font,title,8,7,0xffedf2f2,false);g.drawString(font,playerInventoryTitle,inventoryLabelX,inventoryLabelY,0xff404040,false);}
 @Override public boolean keyPressed(int key,int scan,int mods){if(search.isFocused()&&key!=256)return search.keyPressed(key,scan,mods)||search.canConsumeInput();return super.keyPressed(key,scan,mods);}
 @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);super.render(g,mx,my,p);renderTooltip(g,mx,my);}
}
