package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.*;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class WinterMenus {
 @SubscribeEvent public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){e.enqueueWork(()->{net.minecraft.client.gui.screens.MenuScreens.register(Skiing.VINTAGE_MENU.get(),VintageCargoScreen::new);net.minecraft.client.gui.screens.MenuScreens.register(Skiing.PICKUP_MENU.get(),PickupScreen::new);net.minecraft.client.gui.screens.MenuScreens.register(Skiing.CARGO_MENU.get(),CargoScreen::new);net.minecraft.client.gui.screens.MenuScreens.register(Skiing.VENDOR_MENU.get(),Vendor::new);net.minecraft.client.gui.screens.MenuScreens.register(Skiing.RESPRAY_MENU.get(),ResprayScreen::new);net.minecraft.client.gui.screens.MenuScreens.register(Skiing.GLOVE_MENU.get(),GloveScreen::new);net.minecraft.client.gui.screens.MenuScreens.register(Skiing.MULTIMEDIA_MENU.get(),com.daldon.skiing.client.multimedia.MultimediaScreen::new);});}
 static final class Vendor extends AbstractContainerScreen<VendorMenu>{
  private EditBox search;int page=0,category=0;List<Integer> filtered=new ArrayList<>();final List<Button> buys=new ArrayList<>();
  Vendor(VendorMenu m,Inventory i,Component c){super(m,i,c);imageWidth=260;imageHeight=240;}
  @Override protected void init(){super.init();search=new EditBox(font,leftPos+8,topPos+23,146,18,Component.literal("Search equipment"));search.setHint(Component.literal("Search equipment..."));addRenderableWidget(search);addRenderableWidget(Button.builder(Component.literal("All"),b->{category=(category+1)%4;b.setMessage(Component.literal(switch(category){case 1->menu.kind==VendorBlock.Kind.VEHICLE?"Vehicles":"Equipment";case 2->"Accessories";case 3->"Tools & guide";default->"All";}));page=0;refresh();}).bounds(leftPos+158,topPos+23,94,18).build());search.setResponder(v->{page=0;refresh();});buys.clear();for(int i=0;i<7;i++){final int row=i;buys.add(addRenderableWidget(Button.builder(Component.literal("Buy"),b->{int ix=page*7+row;if(ix<filtered.size()&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,filtered.get(ix));}).bounds(leftPos+206,topPos+47+i*24,46,19).build()));}addRenderableWidget(Button.builder(Component.literal("<"),b->{page=Math.max(0,page-1);refresh();}).bounds(leftPos+8,topPos+218,24,16).build());addRenderableWidget(Button.builder(Component.literal(">"),b->{page=Math.min(Math.max(0,(filtered.size()-1)/7),page+1);refresh();}).bounds(leftPos+228,topPos+218,24,16).build());refresh();}
  void refresh(){filtered.clear();String q=search.getValue().toLowerCase(Locale.ROOT);for(int j=0;j<menu.offers.size();j++)if((category==0||VendorMenu.filterCategory(menu.offers.get(j).item())==category)&&(new ItemStack(menu.offers.get(j).item()).getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)||net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(menu.offers.get(j).item()).getPath().replace('_',' ').contains(q)))filtered.add(j);page=Math.min(page,Math.max(0,(filtered.size()-1)/7));for(int j=0;j<buys.size();j++)buys.get(j).visible=page*7+j<filtered.size();}
  @Override protected void renderBg(GuiGraphics g,float p,int mx,int my){int x=leftPos,y=topPos;g.fill(x,y,x+260,y+240,0xff293238);g.fill(x+2,y+2,x+258,y+238,0xffbec5c7);int accent=switch(menu.kind){case SKI->0xff276482;case VEHICLE->0xff875226;case CABLE->0xff326e60;};g.fill(x+5,y+5,x+255,y+20,accent);
  for(int j=0;j<7&&page*7+j<filtered.size();j++){var o=menu.offers.get(filtered.get(page*7+j));int yy=y+46+j*24;g.fill(x+5,yy,x+255,yy+22,j%2==0?0xffd5dadd:0xffaeb9bd);g.renderItem(new ItemStack(o.item()),x+9,yy+3);String n=new ItemStack(o.item()).getHoverName().getString();g.drawString(font,font.plainSubstrByWidth(n,124),x+29,yy+7,0xff283137,false);if(o.price()==0)g.drawString(font,"FREE",x+158,yy+7,0xff28564b,false);else{g.renderItem(new ItemStack(o.currency()),x+158,yy+3);g.drawString(font,String.valueOf(o.price()),x+177,yy+7,0xff283137,false); }}
  String n=(page+1)+" / "+Math.max(1,(filtered.size()+6)/7);g.drawCenteredString(font,n,x+130,y+222,0xff263238);}
  @Override protected void renderLabels(GuiGraphics g,int x,int y){g.drawString(font,title,8,7,0xffe6eceb,false);}
  @Override public boolean keyPressed(int key,int scan,int mods){if(search.isFocused()&&key!=256)return search.keyPressed(key,scan,mods)||search.canConsumeInput();return super.keyPressed(key,scan,mods);}
  @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);super.render(g,mx,my,p);renderTooltip(g,mx,my);if(mx>=leftPos+5&&mx<leftPos+204&&my>=topPos+46&&my<topPos+214){int row=(my-topPos-46)/24,idx=page*7+row;if(idx<filtered.size())g.renderTooltip(font,new ItemStack(menu.offers.get(filtered.get(idx)).item()),mx,my);}}
 }
}
