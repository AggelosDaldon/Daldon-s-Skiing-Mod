package com.daldon.skiing;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
public final class CableControlMenu extends AbstractContainerMenu {
 public static final int CAR_FIELDS=4;
 public final List<CableRoute.Node> nodes;
 public final boolean writable;
 private final BlockPos pos;
 private final CableControllerEntity controller;
 private final CableRoute.Line line;
 private final ContainerData data;
 private int selected=0;
 public CableControlMenu(int id,Inventory inv,FriendlyByteBuf buf){this(id,inv,buf.readBlockPos(),readNodes(buf),buf.readBoolean(),null,null);}
 public CableControlMenu(int id,Inventory inv,CableControllerEntity c,CableRoute.Line l){this(id,inv,c.getBlockPos(),l.nodes,!c.getBlockState().is(Skiing.DISPLAY.get())&&c.allowed(inv.player),c,l);}
 private static List<CableRoute.Node> readNodes(FriendlyByteBuf b){int n=b.readVarInt();if(n<2||n>CableRoute.MAX_NODES)throw new IllegalArgumentException("Invalid route size");List<CableRoute.Node> out=new ArrayList<>();for(int i=0;i<n;i++)out.add(new CableRoute.Node(b.readBlockPos(),b.readBoolean()));return out;}
 private CableControlMenu(int id,Inventory inv,BlockPos p,List<CableRoute.Node> n,boolean write,CableControllerEntity c,CableRoute.Line l){
  super(Skiing.CONTROL_MENU.get(),id);pos=p;nodes=n;writable=write;controller=c;line=l;int size=4+n.size()*3+CableRoute.MAX_CABINS*CAR_FIELDS;
  data=l==null?new SimpleContainerData(size):new ContainerData(){
   public int getCount(){return size;}
   public void set(int i,int v){}
   public int get(int i){if(i==size-1)return l.chair?1:0;if(i==0)return (l.blocked?2:0)+(l.running?1:0);if(i==1)return l.speed;if(i==2)return l.cars.size();i-=3;if(i<n.size()*3)return switch(i%3){case 0->l.stops[i/3]?1:0;case 1->l.wait[i/3];default->l.door[i/3];};i-=n.size()*3;int index=i/CAR_FIELDS;if(index>=l.cars.size())return 0;var car=l.cars.get(index);return switch(i%CAR_FIELDS){case 0->car.location;case 1->car.point;case 2->car.progress;default->car.moving?1:0;};}
  };addDataSlots(data);
 }
 public boolean chair(){return data.get(data.getCount()-1)!=0;} public boolean running(){return (data.get(0)&1)!=0;}public boolean blocked(){return (data.get(0)&2)!=0;}public int speed(){return data.get(1);}public int count(){return Math.min(CableRoute.MAX_CABINS,data.get(2));}
 public boolean stop(int n){return data.get(3+n*3)!=0;}public int waitAt(int n){return data.get(4+n*3);}
 public int door(int n){return data.get(5+n*3);}
 public int car(int index,int field){return data.get(3+nodes.size()*3+index*CAR_FIELDS+field);}
 @Override public boolean stillValid(Player p){return p.distanceToSqr(pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5)<64&&(p.level().getBlockState(pos).is(Skiing.CONTROLLER.get())||p.level().getBlockState(pos).is(Skiing.DISPLAY.get()));}
 @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
 public boolean placeOnCable(Player p,int point,int fraction){
  if(!(p.level() instanceof ServerLevel l)||line==null||controller==null||!writable||!controller.allowed(p)||!stillValid(p)||CableRoute.get(l).find(line.id)!=line||fraction<0||fraction>1000)return false;
  if(!CableService.spawnAt(l,line,point,fraction/1000d)){CableLinkItem.msg(p,"No free cabin space at that point.");return false;}
  return true;
 }
 @Override public boolean clickMenuButton(Player p,int button){
  if(!(p.level() instanceof ServerLevel l)||line==null||controller==null||!writable||!controller.allowed(p)||!stillValid(p)||CableRoute.get(l).find(line.id)!=line)return false;
  if(button>=10&&button<10+nodes.size()){selected=button-10;return true;}
  if(button==0){if(line.running)line.running=false;else CableService.start(l,line);}
  else if(button==1)line.speed=Math.max(5,line.speed-2);
  else if(button==2)line.speed=Math.min(60,line.speed+2);
  else if(button==3){if(selected>0&&selected<nodes.size()-1)line.stops[selected]=!line.stops[selected];}
  else if(button==4)line.wait[selected]=Math.max(3,line.wait[selected]-1);
  else if(button==5)line.wait[selected]=Math.min(120,line.wait[selected]+1);
  else if(button==8){if(!line.running&&line.cars.stream().noneMatch(c->l.getEntity(c.id) instanceof CableCabin cabin&&cabin.isVehicle()))line.chair=!line.chair;}
  else if(button==7)line.door[selected]=(line.door[selected]+1)%4;
  else if(button==6){if(!CableService.spawn(l,line,selected))CableLinkItem.msg(p,"No free cabin space at this anchor.");}
  else if(button==9){if(!CableService.spawnSpaced(l,line))CableLinkItem.msg(p,"No safe gap available, or cabin limit reached.");}
  else return false;
  CableRoute.get(l).setDirty();return true;
 }
}
