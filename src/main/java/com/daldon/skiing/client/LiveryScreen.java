package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
public final class LiveryScreen extends Screen {
 private int pattern,tint,seat,left,top;
 public LiveryScreen(ItemStack s){super(Component.literal("Expedition liveries"));pattern=LiveryTool.pattern(s);tint=LiveryTool.tint(s);seat=LiveryTool.seat(s);}
 public static void open(ItemStack s){Minecraft.getInstance().setScreen(new LiveryScreen(s));}
 @Override public boolean isPauseScreen(){return false;}
 private String label(int i){String s=LiveryTool.PATTERNS[i].replace('_',' ');return Character.toUpperCase(s.charAt(0))+s.substring(1);}
 @Override protected void init(){
  left=(width-240)/2;top=(height-178)/2;
  addRenderableWidget(Button.builder(Component.literal(label(pattern)),b->{pattern=(pattern+1)%LiveryTool.PATTERNS.length;b.setMessage(Component.literal(label(pattern)));}).bounds(left+12,top+45,216,20).build());
  addRenderableWidget(Button.builder(Component.literal("Decal: "+DyeColor.byId(tint).getName()),b->{tint=(tint+1)%16;b.setMessage(Component.literal("Decal: "+DyeColor.byId(tint).getName()));}).bounds(left+12,top+74,216,20).build());
  addRenderableWidget(Button.builder(Component.literal(seat<0?"Seats: original":"Seats: "+DyeColor.byId(seat).getName()),b->{seat=(seat+2)%17-1;b.setMessage(Component.literal(seat<0?"Seats: original":"Seats: "+DyeColor.byId(seat).getName()));}).bounds(left+12,top+103,216,20).build());
  addRenderableWidget(Button.builder(Component.literal("Save selection"),b->{SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.LiverySelection(pattern,tint,seat));onClose();}).bounds(left+12,top+141,216,23).build());
 }
 @Override public void render(GuiGraphics g,int mx,int my,float partial){renderBackground(g);g.fill(left,top,left+240,top+178,0xff293238);g.fill(left+3,top+3,left+237,top+175,0xffc7cdce);g.fill(left+8,top+7,left+232,top+29,0xff435057);g.drawString(font,title,left+13,top+14,0xffedf2f2,false);g.drawString(font,"Select design and colors",left+12,top+33,0xff34434a,false);g.drawString(font,"Main paint remains unchanged.",left+12,top+129,0xff34434a,false);super.render(g,mx,my,partial);}
}
