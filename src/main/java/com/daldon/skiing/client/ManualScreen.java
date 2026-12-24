package com.daldon.skiing.client;
import com.daldon.skiing.Skiing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
public final class ManualScreen extends Screen{
 private static final ResourceLocation COVER=new ResourceLocation(Skiing.ID,"textures/gui/manual_mountain.png");
 private record Page(String title,String summary,String[] instructions,java.util.function.Supplier<ItemStack>[] pictures){}
 private final Page[] pages=new Page[]{
  page("Winter field manual","Daldon's Skiing Mod",new String[]{"A guide to mountain transport, winter vehicles and the cable network.","Written by Aggelos Daldon (Άγγελος Δαλδογιάννης).","Collect a free copy at any of the three vendors. Use the arrows to explore."},()->stack(Skiing.SKIS.get()),()->stack(Skiing.PICKUP.get()),()->stack(Skiing.CABLE_STATION_ITEM.get())),
  page("The three vendors","Buy equipment instead of crafting it.",new String[]{"Ski vendor: skis, boards, poles and storage racks.","Vehicle vendor: snowmobile, expedition pickup (25 diamonds, bed bars included) and separate accessories.","Cable vendor: stations, supports, linker, control console and display."},()->stack(Skiing.VENDOR_ITEM.get()),()->stack(Skiing.VEHICLE_VENDOR_ITEM.get()),()->stack(Skiing.CABLE_VENDOR_ITEM.get())),
  page("Skis & snowboard","Ride the slopes.",new String[]{"Right-click the ground with your gear to place it; right-click it to mount.","W: push / S: brake / A and D: steer. Hold Left Alt while turning to drift. Hold Space, then release to jump.","While skiing, right-click with a ski pole to push. Shift to dismount; sneak-click gear to pick it up."},()->stack(Skiing.SKIS.get()),()->stack(Skiing.SNOWBOARD.get()),()->stack(Skiing.SKI_POLE.get())),
  page("Snowmobile & trailer","Travel with cargo and useful equipment.",new String[]{"Place the snowmobile and right-click to ride. W/S drive, A/D steer, Space with a turn charges a drift.","Right-click the Cargo Sled on the ground or install it directly on your snowmobile. While riding, press R (remappable) to hitch or release a nearby cart.","Sled cargo: 81 slots. Right-click for searchable storage. Cargo stays in the detached cart. Leashed pets can ride behind you."},()->stack(Skiing.SNOWMOBILE.get()),()->stack(Skiing.TRAILER_ITEM.get()),()->stack(Skiing.BEACON_ITEM.get())),
  page("Safety & attachments","Buy the correct item for each vehicle.",new String[]{"Riders on skis, boards and vehicles are protected from falls. Players are protected from normal damage while riding.", "Snowmobile and car beacons and plows are separate vendor items.", "Front roof lights and Nordic Rover rear floodlights are purchased separately."},()->stack(Skiing.BEACON_ITEM.get()),()->stack(Skiing.PICKUP_BEACON.get()),()->stack(Skiing.VINTAGE_FLOOD.get())),
  page("Expedition pickup","Drive, load and explore.",new String[]{"Right-click a door to open it, then click a seat or lower step to sit. Look at the ignition key and right-click to start or stop.","W/S drive; A/D steer; Shift exits. Open the tailgate, then right-click inside the bed to access 108 cargo slots (2 double chests).","Roof rack adds 27 slots. Center-console button hitches/releases the cart. Open a door to use roof switches from outside."},()->stack(Skiing.PICKUP.get()),()->stack(Skiing.PICKUP_ROOF_LIGHTS.get()),()->stack(Skiing.PICKUP_PLOW.get())),
  page("Nordic Rover","Four seats and expedition storage.",new String[]{"Open a door and click a seat or lower step to board. Right-click the key to start. W/S drive, A/D steer, Shift exits.","Boot: 81 slots; roof rack: 27. Open the hatch then click cargo. Car trailers have 216 slots.","Five roof switches: front and rear floodlights, plow, headlights, roof beacon. Open a door to use switches from outside."},()->stack(Skiing.VINTAGE_ITEM.get()),()->stack(Skiing.PICKUP_RACK.get()),()->stack(Skiing.VINTAGE_TRAILER.get())),
  page("Liveries & trailers","Personalize your expedition vehicle.",new String[]{"Get the free Livery Tool at the vehicle vendor. Right-click a parked car with the free Livery Tool to preview 27 pixel-art symbols, individual panels, dark decal colors and seat colors.", "Rotate the 3D preview, then press Apply to save. The original body color cannot be changed by this tool.", "Cars share the Expedition Trailer. The snowmobile uses its own Cargo Sled. Use the center-console hitch button. Detach without losing cargo."},()->stack(Skiing.LIVERY_TOOL.get()),()->stack(Skiing.PICKUP_RACK.get()),()->stack(Skiing.VINTAGE_TRAILER.get())),
  page("Build a cable route","Stations first, then supports.",new String[]{"Place the first station, optional supports and a final station. Leave enough clearance under the cable.","Right-click anchors in order with the Cable Linker. Each span must be 8–256 blocks. Sneak-right-click the final station to create the line.","Right-click a linked anchor with the linker, then right-click the console (and optional displays) to bind them."},()->stack(Skiing.CABLE_STATION_ITEM.get()),()->stack(Skiing.CABLE_SUPPORT_ITEM.get()),()->stack(Skiing.CABLE_LINKER.get())),
  page("Operate the lift","Control the mountain network.",new String[]{"Open the bound control panel. Select each anchor to configure stops, waiting time and station door direction.","Choose Gondola or Chairlift while the line is stopped. Add cabins at stops, adjust speed and press Start.","Walk into a gondola through the open door. Right-click a chair to board and use Shift to get off. Click a station to call a cabin."},()->stack(Skiing.CONTROLLER_ITEM.get()),()->stack(Skiing.DISPLAY_ITEM.get()),()->stack(Skiing.CABLE_STATION_ITEM.get())),
  page("Storage & passengers","Organize the resort.",new String[]{"Use ski, snowboard and pole racks to store gear. One pair of poles uses one rack slot. Dye equipment for different colors.","Leash the pet, then click an open cabin or the snowmobile seat. Sneak-click to let it out.","Both cars and gondolas shelter you from weather. Snow and rain collect only on the windshield."},()->stack(Skiing.SKI_RACK_ITEM.get()),()->stack(Skiing.BOARD_RACK_ITEM.get()),()->stack(Skiing.POLE_RACK_ITEM.get()))
 };
 @SafeVarargs private static Page page(String title,String summary,String[] text,java.util.function.Supplier<ItemStack>... items){return new Page(title,summary,text,items);}
 private static ItemStack stack(net.minecraft.world.item.Item i){return new ItemStack(i);}
 private int current,left,top,w,h;
 public ManualScreen(){super(Component.literal("Daldon's Skiing Field Manual"));}
 public static void open(){Minecraft.getInstance().setScreen(new ManualScreen());}
 @Override protected void init(){
  w=Math.min(334,width-12);h=Math.min(236,height-12);left=(width-w)/2;top=(height-h)/2;
  addRenderableWidget(Button.builder(Component.literal("<"),b->current=Math.max(0,current-1)).bounds(left+12,top+h-27,26,19).build());
  addRenderableWidget(Button.builder(Component.literal(">"),b->current=Math.min(pages.length-1,current+1)).bounds(left+w-38,top+h-27,26,19).build());
  addRenderableWidget(Button.builder(Component.literal("Close"),b->onClose()).bounds(left+w/2-27,top+h-27,54,19).build());
 }
 @Override public boolean isPauseScreen(){return false;}
 @Override public void render(GuiGraphics g,int mx,int my,float partial){
  renderBackground(g);Page p=pages[current];int x=left,y=top;
  g.fill(x,y,x+w,y+h,0xff293a42);g.fill(x+3,y+3,x+w-3,y+h-3,0xffefe9d9);
  g.fill(x+6,y+6,x+w-6,y+37,0xff284651);g.blit(COVER,x+w-94,y+6,0,0,88,31,88,31);
  g.drawString(font,p.title(),x+13,y+12,0xfff7f5ea,false);
  g.drawString(font,"AGGELOS DALDON  |  FIELD GUIDE",x+13,y+25,0xffb0d0d5,false);
  g.drawString(font,font.plainSubstrByWidth(p.summary(),w-25),x+13,y+43,0xff365b65,false);
  int center=x+w/2;for(int i=0;i<p.pictures().length;i++){
   int xx=center+(i-1)*65;g.fill(xx-20,y+59,xx+20,y+96,0xffccdbd6);g.fill(xx-19,y+60,xx+19,y+95,0xffe6ede7);
   g.pose().pushPose();g.pose().translate(xx-16,y+61,0);g.pose().scale(2f,2f,1);g.renderItem(p.pictures()[i].get(),0,0);g.pose().popPose();
  }
  int yy=y+103;
  for(String step:p.instructions()){
   g.fill(x+13,yy+2,x+16,yy+5,0xff477682);
   for(var line:font.split(Component.literal(step),w-40)){g.drawString(font,line,x+22,yy,0xff26353a,false);yy+=10;}
   yy+=5;
  }
  g.drawCenteredString(font,(current+1)+" / "+pages.length,x+w/2,y+h-39,0xff566f74);
  super.render(g,mx,my,partial);
 }
}
