package com.daldon.skiing;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Skiing.ID)
public final class CableService {
 static final TicketType<UUID> TICKET=TicketType.create("daldon_skiing_cable",Comparator.<UUID>naturalOrder(),40);
 static void ticket(ServerLevel l,BlockPos p,UUID id){l.getChunkSource().addRegionTicket(TICKET,new ChunkPos(p),2,id);}
 public static AABB box(Vec3 p){return new AABB(p.x-1.42,p.y+.02,p.z-1.42,p.x+1.42,p.y+2.52,p.z+1.42);}
 public static boolean clear(Level l,Vec3 p){return !l.getBlockCollisions(null,box(p)).iterator().hasNext();}
 public static boolean segmentClear(Level l,Vec3 a,Vec3 b,boolean requireLoaded){
  int steps=Math.max(1,(int)Math.ceil(a.distanceTo(b)*1.5));
  for(int j=0;j<=steps;j++){Vec3 v=a.lerp(b,(double)j/steps);BlockPos p=BlockPos.containing(v);
   if(requireLoaded&&!l.hasChunkAt(p))return false;
   if(!clear(l,v))return false;}return true;
 }
 static String create(ServerLevel l,List<CableRoute.Node> nodes){
  if(nodes.size()<2||!nodes.get(0).station()||!nodes.get(nodes.size()-1).station())return "Both ends must be stations.";
  for(var n:nodes){if(!(l.getBlockEntity(n.pos()) instanceof CableAnchorEntity a)||a.route!=null||!(l.getBlockState(n.pos()).getBlock() instanceof CableAnchorBlock b)||b.station!=n.station())return "An anchor is missing or already linked.";}
  var path=CableRoute.path(nodes);
  for(int i=0;i<path.size();i++)if(!segmentClear(l,path.get(i).floor(),path.get((i+1)%path.size()).floor(),false))return "Cabin corridor obstructed near anchor "+(path.get(i).node()+1)+".";
  CableRoute data=CableRoute.get(l);UUID id=UUID.randomUUID();var line=new CableRoute.Line(id,nodes);
  data.add(line);
  if(!spawn(l,line,0)){data.remove(id);return "Cannot spawn first cabin.";}
  for(int i=0;i<nodes.size();i++){var a=(CableAnchorEntity)l.getBlockEntity(nodes.get(i).pos());a.link(id,i,i>0?nodes.get(i-1).pos():null,i+1<nodes.size()?nodes.get(i+1).pos():null,i+2<nodes.size()?nodes.get(i+2).pos():null);}
  return null;
 }
 static boolean spawn(ServerLevel l,CableRoute.Line line,int station){
  if(line.cars.size()>=CableRoute.MAX_CABINS||station<0||station>=line.nodes.size()||!line.stops[station])return false;
  int point=station;Vec3 p=line.path.get(point).floor();
  for(var c:line.cars)if(Vec3.atCenterOf(c.last).distanceTo(p)<5)return false;
  if(!clear(l,p))return false;
  CableCabin cabin=Skiing.CABLE_CABIN.get().create(l);if(cabin==null)return false;
  cabin.configure(line,point);if(!l.addFreshEntity(cabin))return false;
  var car=new CableRoute.Car(cabin.getUUID(),cabin.blockPosition(),point);car.location=station;line.cars.add(car);CableRoute.get(l).setDirty();return true;
 }
 static void call(ServerLevel l,CableAnchorEntity a,Player p){
  var line=a.route==null?null:CableRoute.get(l).find(a.route);
  if(line==null){a.link(null,-1,null,null,null);CableLinkItem.msg(p,"Unlinked station.");return;}
  if(!line.stops[a.index]){CableLinkItem.msg(p,"This anchor is configured as a pass-through.");return;}
  CableLinkItem.msg(p,line.running?"Cabins circulate automatically. Wait at either lane.":"Line is shut down. Use its control console.");
 }
 static void remove(ServerLevel l,UUID id){
  CableRoute d=CableRoute.get(l);var line=d.find(id);if(line==null)return;
  for(var car:line.cars)if(l.getEntity(car.id) instanceof CableCabin c)c.evacuate();
  for(var n:line.nodes)if(l.getBlockEntity(n.pos()) instanceof CableAnchorEntity a&&id.equals(a.route))a.link(null,-1,null,null,null);d.remove(id);
 }
 @SubscribeEvent public static void tick(TickEvent.LevelTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!(e.level instanceof ServerLevel l))return;
  if(l.getGameTime()%15!=0)return;
  for(var line:CableRoute.get(l).lines.values())if(line.running)for(var car:line.cars)ticket(l,car.last,car.id);
 }
 @SubscribeEvent public static void dismount(EntityMountEvent e){
  if(e.isDismounting()&&e.getEntityBeingMounted() instanceof CableCabin c&&e.getEntityMounting() instanceof Player p&&p.isAlive()&&!c.canExit())e.setCanceled(true);
 }
}
