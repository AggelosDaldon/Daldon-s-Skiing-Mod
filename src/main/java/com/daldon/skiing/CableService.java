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
 static void ticket(ServerLevel l,ChunkPos p,UUID id){l.getChunkSource().addRegionTicket(TICKET,p,2,id);}
 // Renew entity-ticking region tickets even if the car entity is temporarily unloaded.
 // Forge tickets keep the dimension active; short-lived region tickets also recover
 // older saves with a stale list of forced chunks. Neither depends on a control block ticking.
 static void keepCabinChunks(ServerLevel l,CableRoute.Line line,CableRoute.Car car,boolean active){
  Set<Long> desired=new HashSet<>();
  if(active){
   int i=Math.max(0,Math.min(line.path.size()-1,car.point));
   Vec3 a=line.path.get(i).floor(),b=line.path.get((i+1)%line.path.size()).floor();
   Vec3 pos=a.lerp(b,Math.max(0,Math.min(1,car.progress/1000d)));
   desired.add(new ChunkPos(car.last).toLong()); // exact persisted entity location
   // Walk ahead along the actual cable, including corners/terminals.
   double ahead=16;int segment=i;Vec3 cursor=pos;
   for(int step=0;step<line.path.size() && ahead>0;step++){
    Vec3 end=line.path.get((segment+1)%line.path.size()).floor();
    double length=cursor.distanceTo(end);
    Vec3 sample=length>ahead?cursor.lerp(end,ahead/length):end;
    desired.add(new ChunkPos(BlockPos.containing(sample)).toLong());
    ahead-=length;cursor=end;segment=(segment+1)%line.path.size();
   }
  }
  if(active&&car.entityExpected&&car.entityLast!=null)desired.add(new ChunkPos(car.entityLast).toLong());
  boolean changed=false;
  for(long chunk:desired){
   ChunkPos c=new ChunkPos(chunk);ticket(l,c,car.id);
   if(!car.forced.contains(chunk)||l.getGameTime()%20==0){
    net.minecraftforge.common.world.ForgeChunkManager.forceChunk(l,Skiing.ID,car.id,c.x,c.z,true,true);
    if(car.forced.add(chunk))changed=true;
   }
  }
  for(long chunk:new HashSet<>(car.forced))if(!desired.contains(chunk)){
   ChunkPos c=new ChunkPos(chunk);l.getChunkSource().removeRegionTicket(TICKET,c,2,car.id);
   net.minecraftforge.common.world.ForgeChunkManager.forceChunk(l,Skiing.ID,car.id,c.x,c.z,false,true);
   car.forced.remove(chunk);changed=true;
  }
  if(changed)CableRoute.get(l).setDirty();
 }
 public static AABB box(Vec3 p){return new AABB(p.x-1.28,p.y+.24,p.z-1.28,p.x+1.28,p.y+2.45,p.z+1.28);}
 public static boolean clear(Level l,Vec3 p){return obstacle(l,p,p)==null;}
 // Compare actual block collision volumes at the next position; floor and roof
 // supports outside the passenger compartment aren't corridor obstructions.
 public static BlockPos obstacle(Level l,Vec3 old,Vec3 next){
  AABB a=new AABB(old.x-1.08,old.y+.34,old.z-1.08,old.x+1.08,old.y+2.48,old.z+1.08);
  AABB b=new AABB(next.x-1.08,next.y+.34,next.z-1.08,next.x+1.08,next.y+2.48,next.z+1.08);
  for(BlockPos k:BlockPos.betweenClosed(BlockPos.containing(b.minX,b.minY,b.minZ),BlockPos.containing(b.maxX,b.maxY,b.maxZ))){
   if(!l.hasChunkAt(k))continue;
   var state=l.getBlockState(k);if(state.isAir()||state.is(Skiing.CABLE_STATION.get())||state.is(Skiing.CABLE_SUPPORT.get())||state.is(net.minecraft.world.level.block.Blocks.SNOW))continue;
   for(AABB shape:state.getCollisionShape(l,k).toAabbs()){AABB w=shape.move(k);if(!w.intersects(b))continue;
    double v=intersection(b,w),prior=intersection(a,w);
    if(v>.0001&&(old.equals(next)||v>prior+.0001))return k.immutable();
   }
  }return null;
 }
 static double intersection(AABB a,AABB b){return Math.max(0,Math.min(a.maxX,b.maxX)-Math.max(a.minX,b.minX))*Math.max(0,Math.min(a.maxY,b.maxY)-Math.max(a.minY,b.minY))*Math.max(0,Math.min(a.maxZ,b.maxZ)-Math.max(a.minZ,b.minZ));}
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

  CableRoute data=CableRoute.get(l);UUID id=UUID.randomUUID();var line=new CableRoute.Line(id,nodes);
  data.add(line);
  if(!spawn(l,line,0)){data.remove(id);return "Cannot spawn first cabin.";}
  for(int i=0;i<nodes.size();i++){var a=(CableAnchorEntity)l.getBlockEntity(nodes.get(i).pos());a.link(id,i,i>0?nodes.get(i-1).pos():null,i+1<nodes.size()?nodes.get(i+1).pos():null,i+2<nodes.size()?nodes.get(i+2).pos():null);}
  return null;
 }
 static boolean spawn(ServerLevel l,CableRoute.Line line,int node){
  if(node<0||node>=line.nodes.size())return false;
  int reverse=2*line.nodes.size()+10-node;
  int preferred=node==line.nodes.size()-1?reverse:node,other=preferred==node?reverse:node;
  return spawnAt(l,line,preferred,0)||spawnAt(l,line,other,0);
 }
 static boolean spawnSpaced(ServerLevel l,CableRoute.Line line){
  var p=line.spacedPlacement(candidate->{Vec3 pos=line.floorAt(candidate.point(),candidate.fraction());loadFootprint(l,pos);return clear(l,pos);});return p!=null&&spawnAt(l,line,p.point(),p.fraction());
 }
 static boolean spawnAt(ServerLevel l,CableRoute.Line line,int point,double fraction){
  if(!line.canPlace(point,fraction))return false;
  // Canonicalize a segment endpoint; the stop state belongs to the point reached.
  if(fraction>=.999999){point=(point+1)%line.path.size();fraction=0;}
  Vec3 p=line.floorAt(point,fraction);
  boolean atStop=fraction<.000001&&line.stopAt(point);
  // A new route still creates its first station cabin before the corridor is cleared;
  // other placements must have space for the actual cabin, not just its hanger.
  loadFootprint(l,p);
  if(!line.cars.isEmpty()&&!clear(l,p))return false;
  CableCabin cabin=Skiing.CABLE_CABIN.get().create(l);if(cabin==null)return false;
  cabin.configure(line,point);
  var car=new CableRoute.Car(cabin.getUUID(),BlockPos.containing(p),point);
  car.location=line.path.get(point).node();car.progress=(int)Math.round(fraction*1000);
  car.canonical=true;car.parked=!line.running&&!atStop;
  var m=car.motion;m.point=point;m.distance=line.length(point)*fraction;m.yaw=line.yaw(point);
  m.side=line.door[car.location];m.dwell=atStop?line.wait[car.location]*20:0;
  m.stopped=atStop||car.parked;m.door=atStop?20:0;car.inTransit=!m.stopped;
  line.cars.add(car);cabin.applyRoutePose(line,car,true);
  if(!l.addFreshEntity(cabin)){line.cars.remove(car);return false;}
  car.entityLast=cabin.blockPosition();CableRoute.get(l).setDirty();return true;
 }
 static void prepare(CableRoute.Line line,CableRoute.Car car,CableCabin cabin){
  if(car.canonical)return;
  var m=car.motion;
  if(cabin!=null)cabin.adoptLegacy(line,car);
  else {m.point=car.point;m.distance=line.length(m.point)*Math.max(0,Math.min(1,car.progress/1000d));
   m.stopped=!car.inTransit;m.dwell=line.wait[line.path.get(m.point).node()]*20;m.door=m.stopped?20:0;
   m.side=line.door[line.path.get(m.point).node()];m.yaw=line.yaw(m.point);}
  car.canonical=true;
 }
 static void start(ServerLevel l,CableRoute.Line line){
  line.running=true;
  for(var car:line.cars){prepare(line,car,l.getEntity(car.id) instanceof CableCabin c?c:null);if(car.parked){car.parked=false;car.motion.stopped=false;car.motion.door=0;car.inTransit=true;}else if(car.motion.stopped)car.motion.dwell=20;keepCabinChunks(l,line,car,true);}
 }
 static double gap(CableRoute.Line line,CableRoute.Car car,CableRoute.Car other){
  double g=line.offset(other)-line.offset(car);return g<0?g+line.loopLength():g;
 }
 // Terrain queries are independent of whether the car entity is loaded.
 static void loadFootprint(ServerLevel l,Vec3 p){
  int minX=net.minecraft.util.Mth.floor(p.x-1.1)>>4,maxX=net.minecraft.util.Mth.floor(p.x+1.1)>>4;
  int minZ=net.minecraft.util.Mth.floor(p.z-1.1)>>4,maxZ=net.minecraft.util.Mth.floor(p.z+1.1)>>4;
  for(int x=minX;x<=maxX;x++)for(int z=minZ;z<=maxZ;z++)if(!l.hasChunk(x,z))l.getChunk(x,z);
 }
 static boolean near(ServerLevel l,Vec3 p,double range){
  for(ServerPlayer player:l.players())if(player.distanceToSqr(p.x,p.y,p.z)<range*range)return true;
  return false;
 }
 static void advance(ServerLevel l,CableRoute.Line line,CableRoute.Car car){
  var m=car.motion;int i=m.point,next=(i+1)%line.path.size();var a=line.path.get(i);var b=line.path.get(next);
  boolean stop=line.stopAt(next)||!line.running&&b.stop()&&line.nodes.get(b.node()).station();
  double len=line.length(i);
  if(m.stopped)m.side=line.door[a.node()];
  Vec3 old=line.position(car);
  var step=car.parked&&!line.running?new CableMotion.Result(false,false,false):CableMotion.advance(m,new CableMotion.Segment(len,a.node()==b.node(),stop,line.wait[b.node()]*20,line.door[b.node()],line.yaw(i),line.yaw(next)),line.path.size(),line.running,line.speed,line.blocked&&!car.error,np->{
   for(var other:line.cars)if(other!=car&&gap(line,car,other)<3.05+Math.max(0,np-m.distance))return false;
   Vec3 target=line.floorAt(i,np/Math.max(.000001,len));loadFootprint(l,target);
   BlockPos hit=obstacle(l,old,target);
   car.error=hit!=null;car.obstacle=hit;line.blocked=line.cars.stream().anyMatch(c->c.error);
   return hit==null;
  });
  car.point=m.point;car.location=line.path.get(m.point).node();car.progress=(int)(1000*line.fraction(car));
  Vec3 pos=line.position(car);car.last=BlockPos.containing(pos);car.inTransit=!m.stopped;car.moving=step.moved()&&!m.stopped&&!car.error;
  CableCabin cabin=l.getEntity(car.id) instanceof CableCabin c?c:null;
  // Recover a saved physical car before rematerializing it, to avoid duplicate UUIDs.
  if(cabin==null&&car.entityExpected&&car.entityLast!=null&&(line.running||car.inTransit||near(l,pos,96))){
   l.getChunkAt(car.entityLast);
   if(l.areEntitiesLoaded(new ChunkPos(car.entityLast).toLong())){
    cabin=l.getEntity(car.id) instanceof CableCabin c?c:null;
    if(cabin==null){car.entityExpected=false;car.entityLast=null;}
   }
  }
  if(cabin!=null){
   if(!near(l,pos,96)&&!cabin.isVehicle()&&!cabin.hasWalkingOccupants()){
    cabin.discard();car.entityExpected=false;car.entityLast=null;
   }else{
    cabin.applyRoutePose(line,car,false);car.entityExpected=true;car.entityLast=cabin.blockPosition();
    if(step.departed()||step.arrived())l.playSound(null,car.last,net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(),net.minecraft.sounds.SoundSource.BLOCKS,.5f,step.arrived()?1.3f:1f);
   }
  }else if(!car.entityExpected&&near(l,pos,80)){
   loadFootprint(l,pos);
   var fresh=Skiing.CABLE_CABIN.get().create(l);
   if(fresh!=null){fresh.setUUID(car.id);fresh.configure(line,m.point);fresh.applyRoutePose(line,car,true);
    if(l.addFreshEntity(fresh)){car.entityExpected=true;car.entityLast=fresh.blockPosition();}
   }
  }
 }
 static void call(ServerLevel l,CableAnchorEntity a,Player p){
  var line=a.route==null?null:CableRoute.get(l).find(a.route);
  if(line==null){a.link(null,-1,null,null,null);CableLinkItem.msg(p,"Unlinked station.");return;}
  if(!line.stops[a.index]){CableLinkItem.msg(p,"This anchor is configured as a pass-through.");return;}
  CableLinkItem.msg(p,line.running?"Cabins circulate automatically. Wait at either lane.":"Line is shut down. Use its control console.");
 }
 static void remove(ServerLevel l,UUID id){
  CableRoute d=CableRoute.get(l);var line=d.find(id);if(line==null)return;
  for(var car:line.cars){if(l.getEntity(car.id) instanceof CableCabin c)c.evacuate();keepCabinChunks(l,line,car,false);}
  for(var n:line.nodes)if(l.getBlockEntity(n.pos()) instanceof CableAnchorEntity a&&id.equals(a.route))a.link(null,-1,null,null,null);d.remove(id);
 }
 @SubscribeEvent public static void tick(TickEvent.LevelTickEvent e){
  if(!(e.level instanceof ServerLevel l))return;
  if(e.phase==TickEvent.Phase.START){
   for(var line:CableRoute.get(l).lines.values())for(var car:line.cars){
    boolean active=line.running||car.inTransit||(l.getEntity(car.id) instanceof CableCabin cabin&&(!cabin.stopped||cabin.isVehicle()));
    keepCabinChunks(l,line,car,active);
   }
   return;
  }
  for(var line:CableRoute.get(l).lines.values()){
   for(var car:line.cars)prepare(line,car,l.getEntity(car.id) instanceof CableCabin c?c:null);
   for(var car:line.cars)advance(l,line,car);
   if(!line.cars.isEmpty())CableRoute.get(l).setDirty();
  }
  if(l.getGameTime()%20==0){
   var all=new ArrayList<CableVisualData.Span>();
   for(var line:CableRoute.get(l).lines.values()){
    for(int i=0;i<line.nodes.size();i++){
     var pos=line.nodes.get(i).pos();var prev=i==0?null:line.nodes.get(i-1).pos();var next=i+1==line.nodes.size()?null:line.nodes.get(i+1).pos();var after=i+2>=line.nodes.size()?null:line.nodes.get(i+2).pos();
     all.addAll(CableRoute.anchorSpans(prev,pos,next,after));
    }
   }
   for(ServerPlayer player:l.players()){
    var visible=all.stream().filter(s->CableVisualData.distanceSquared(player.position(),s)<1024*1024).limit(4096).toList();
    SnowmobileNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->player),new CableVisualData.Snapshot(l.dimension().location().toString(),visible));
   }
  }
  if(l.getGameTime()%4==0&&!l.players().isEmpty()){
   var cars=new ArrayList<CableVisualData.CarVisual>();
   for(var line:CableRoute.get(l).lines.values())for(var c:line.cars){
    int id=l.getEntity(c.id) instanceof CableCabin cabin?cabin.getId():-1;
    var m=c.motion;cars.add(new CableVisualData.CarVisual(id,c.id,line.position(c),m.yaw,line.cars.indexOf(c)+1,m.side,m.door/20f,line.chair,(float)line.extraHang(m.point,line.fraction(c))));
   }
   for(ServerPlayer player:l.players()){
    var visible=cars.stream().filter(c->c.pos().distanceToSqr(player.position())<1024*1024).sorted(Comparator.comparingDouble(c->c.pos().distanceToSqr(player.position()))).limit(128).toList();
    SnowmobileNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(()->player),new CableVisualData.CarSnapshot(l.dimension().location().toString(),visible));
   }
  }
 }
}
