package com.daldon.skiing;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

public final class CableRoute extends SavedData {
 public static final int MAX_NODES=48,MAX_SPAN=256,MAX_CABINS=12;
 public static final double LANE=1.85, HANG=3.375, MIN_CABIN_GAP=3.25;
 public record Node(BlockPos pos,boolean station){public Vec3 anchor(){return Vec3.atCenterOf(pos);}}
 public record Point(Vec3 anchor,int node,boolean stop){public Vec3 floor(){return anchor.add(0,-HANG,0);}}
 public static Vec3 tangent(BlockPos prev,BlockPos pos,BlockPos next){
  Vec3 v=Vec3.atCenterOf(next==null?pos:next).subtract(Vec3.atCenterOf(prev==null?pos:prev));v=new Vec3(v.x,0,v.z);
  return v.lengthSqr()<.001?new Vec3(0,0,1):v.normalize();
 }
 public static Vec3 lane(BlockPos prev,BlockPos pos,BlockPos next,int side){Vec3 v=tangent(prev,pos,next);return Vec3.atCenterOf(pos).add(-v.z*LANE*side,0,v.x*LANE*side);}
 public static List<Vec3> turn(BlockPos prev,BlockPos pos,BlockPos next,boolean end){
  Vec3 t=tangent(prev,pos,next),c=Vec3.atCenterOf(pos),s=new Vec3(-t.z,0,t.x);List<Vec3> list=new ArrayList<>();
  for(int j=0;j<=12;j++){double a=Math.PI*j/12;list.add(c.add(s.scale(LANE*Math.cos(a)*(end?1:-1))).add(t.scale(LANE*Math.sin(a)*(end?1:-1))));}
  return list;
 }
 public static List<Point> path(List<Node> ns){
  List<Point> p=new ArrayList<>();int n=ns.size();
  for(int i=0;i<n;i++)p.add(new Point(lane(i==0?null:ns.get(i-1).pos,ns.get(i).pos,i==n-1?null:ns.get(i+1).pos,1),i,i<n-1));
  var end=turn(ns.get(n-2).pos,ns.get(n-1).pos,null,true);for(int i=1;i<end.size()-1;i++)p.add(new Point(end.get(i),n-1,false));
  for(int i=n-1;i>=0;i--)p.add(new Point(lane(i==0?null:ns.get(i-1).pos,ns.get(i).pos,i==n-1?null:ns.get(i+1).pos,-1),i,i>0));
  var start=turn(null,ns.get(0).pos,ns.get(1).pos,false);for(int i=1;i<start.size()-1;i++)p.add(new Point(start.get(i),0,false));
  return p;
 }
 /** Shared geometry for block-entity rendering and the distant snapshot. */
 public static List<CableVisualData.Span> anchorSpans(BlockPos prev,BlockPos pos,BlockPos next,BlockPos after){
  var out=new ArrayList<CableVisualData.Span>();
  if(next!=null){
   out.add(new CableVisualData.Span(lane(prev,pos,next,1),lane(pos,next,after,1)));
   out.add(new CableVisualData.Span(lane(pos,next,after,-1),lane(prev,pos,next,-1)));
  }
  if(prev==null||next==null){
   boolean end=next==null;var points=turn(prev,pos,next,end);
   points.set(0,lane(prev,pos,next,end?1:-1));points.set(points.size()-1,lane(prev,pos,next,end?-1:1));
   for(int i=1;i<points.size();i++)out.add(new CableVisualData.Span(points.get(i-1),points.get(i)));
  }
  Vec3 center=Vec3.atCenterOf(pos);
  for(int side:new int[]{-1,1}){Vec3 end=lane(prev,pos,next,side);
   out.add(new CableVisualData.Span(center.add(0,.35,0),end.add(0,.35,0),1));
   out.add(new CableVisualData.Span(end.add(0,.35,0),end,2));
  }
  return out;
 }
 public record Placement(int point,double fraction){}
 public static final class Car {
  public UUID id;public BlockPos last,entityLast;public final Set<Long> forced=new HashSet<>();
  public int point,location,progress;public boolean moving,error,inTransit;public BlockPos obstacle;
  public final CableMotion.State motion=new CableMotion.State();
  public boolean canonical,entityExpected=true,parked;
  Car(UUID id,BlockPos last,int point){this.id=id;this.last=last;this.entityLast=last;this.point=point;}
  CompoundTag save(){
   CompoundTag t=new CompoundTag();t.putUUID("Id",id);t.putLong("Last",last.asLong());t.putInt("Point",point);t.putInt("Location",location);t.putInt("Progress",progress);t.putBoolean("InTransit",inTransit);t.putLongArray("Forced",forced.stream().mapToLong(Long::longValue).toArray());
   t.putBoolean("Parked",parked);t.putBoolean("Canonical",canonical);t.putBoolean("EntityExpected",entityExpected);if(entityLast!=null)t.putLong("EntityLast",entityLast.asLong());
   if(canonical){t.putDouble("Distance",motion.distance);t.putDouble("MotionSpeed",motion.speed);t.putBoolean("MotionStopped",motion.stopped);t.putInt("MotionDwell",motion.dwell);t.putInt("MotionDoor",motion.door);t.putInt("MotionSide",motion.side);t.putFloat("MotionYaw",motion.yaw);}
   return t;
  }
 }
 public static final class Line {
  public final UUID id;public final List<Node> nodes;public final List<Point> path;private final double[] distances;public final List<Car> cars=new ArrayList<>();
  public final boolean[] stops;public final int[] wait,door;public boolean running=false,blocked=false,chair=false;public int speed=28;
  public Line(UUID id,List<Node> n){this.id=id;nodes=List.copyOf(n);path=CableRoute.path(nodes);distances=new double[path.size()+1];for(int i=0;i<path.size();i++)distances[i+1]=distances[i]+length(i);stops=new boolean[n.size()];wait=new int[n.size()];door=new int[n.size()];for(int i=0;i<n.size();i++){stops[i]=n.get(i).station;wait[i]=8;}}
  // Progress stays in cable-space, so existing saved routes keep their node indices and distances.
  public Vec3 anchorAt(int point,double fraction){return path.get(point).anchor().lerp(path.get((point+1)%path.size()).anchor(),Math.max(0,Math.min(1,fraction)));}
  public double extraHang(int point,double fraction){
   if(chair)return 0;
   Vec3 center=anchorAt(point,fraction);double lowest=center.y;
   for(int i=0;i<path.size();i++){
    Vec3 a=path.get(i).anchor(),b=path.get((i+1)%path.size()).anchor();
    lowest=Math.min(lowest,CabinClearance.lowestHeight(center.x,center.z,a.x,a.y,a.z,b.x,b.y,b.z));
   }
   return CabinClearance.extraHang(center.y,lowest,HANG);
  }
  public Vec3 floorAt(int point,double fraction){return anchorAt(point,fraction).add(0,-HANG-extraHang(point,fraction),0);}
  public double length(int i){return path.get(i).floor().distanceTo(path.get((i+1)%path.size()).floor());}
  public float yaw(int i){Vec3 d=path.get((i+1)%path.size()).anchor().subtract(path.get(i).anchor());return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
  public double fraction(Car c){return c.canonical?Math.max(0,Math.min(1,c.motion.distance/Math.max(.000001,length(c.motion.point)))):Math.max(0,Math.min(1,c.progress/1000d));}
  public double loopLength(){return distances[path.size()];}
  public double offset(int point,double fraction){return distances[point]+length(point)*Math.max(0,Math.min(1,fraction));}
  public double offset(Car c){return offset(c.canonical?c.motion.point:c.point,fraction(c));}
  public Placement placement(double distance){
   double d=((distance%loopLength())+loopLength())%loopLength();
   int point=Arrays.binarySearch(distances,d);if(point<0)point=-point-2;
   point=Math.max(0,Math.min(path.size()-1,point));
   return new Placement(point,Math.max(0,Math.min(1,(d-distances[point])/Math.max(1e-8,length(point)))));
  }
  public boolean canPlace(int point,double f){
   if(point<0||point>=path.size()||!Double.isFinite(f)||f<0||f>1||cars.size()>=MAX_CABINS)return false;
   double d=offset(point,f);Vec3 pos=floorAt(point,f);
   for(Car c:cars){double difference=Math.abs(d-offset(c));if(Math.min(difference,loopLength()-difference)<MIN_CABIN_GAP||pos.distanceToSqr(position(c))<3.05*3.05)return false;}
   return true;
  }
  /** Midpoint of the largest gap, with alternate gaps if the 3-D clearance rejects it. */
  public Placement spacedPlacement(){return spacedPlacement(p->true);}
  public Placement spacedPlacement(java.util.function.Predicate<Placement> available){
   if(cars.size()>=MAX_CABINS)return null;
   if(cars.isEmpty()){var p=new Placement(0,0);return available.test(p)?p:null;}
   var offsets=cars.stream().mapToDouble(this::offset).sorted().toArray();
   var gaps=new ArrayList<double[]>();for(int i=0;i<offsets.length;i++){double end=i+1<offsets.length?offsets[i+1]:offsets[0]+loopLength();gaps.add(new double[]{offsets[i],end-offsets[i]});}
   gaps.sort((a,b)->Double.compare(b[1],a[1]));
   for(var g:gaps){if(g[1]<2*MIN_CABIN_GAP)continue;for(double part:new double[]{.5,.4,.6,.3,.7}){var p=placement(g[0]+g[1]*part);if(canPlace(p.point,p.fraction)&&available.test(p))return p;}}
   return null;
  }
  public Vec3 position(Car c){return floorAt(c.canonical?c.motion.point:c.point,fraction(c));}
  public Car car(UUID id){for(Car c:cars)if(c.id.equals(id))return c;return null;}
  public boolean stopAt(int p){Point point=path.get(p);return point.stop&&stops[point.node];}
  CompoundTag save(){CompoundTag t=new CompoundTag();t.putUUID("Id",id);t.put("Nodes",encode(nodes));t.putBoolean("Running",running);t.putBoolean("Chair",chair);t.putInt("Speed",speed);int[] s=new int[stops.length];for(int i=0;i<s.length;i++)s[i]=stops[i]?1:0;t.putIntArray("Stops",s);t.putIntArray("Wait",wait);t.putIntArray("Door",door);ListTag cs=new ListTag();for(Car c:cars)cs.add(c.save());t.put("Cars",cs);return t;}
 }
 final Map<UUID,Line> lines=new HashMap<>();
 public static CableRoute get(ServerLevel l){return l.getDataStorage().computeIfAbsent(CableRoute::load,CableRoute::new,"daldons_skiing_cable_routes");}
 public static ListTag encode(List<Node> nodes){ListTag list=new ListTag();for(Node n:nodes){CompoundTag p=new CompoundTag();p.putLong("P",n.pos.asLong());p.putBoolean("Station",n.station);list.add(p);}return list;}
 public static List<Node> decode(ListTag list){List<Node> n=new ArrayList<>();for(int i=0;i<Math.min(MAX_NODES,list.size());i++){CompoundTag p=list.getCompound(i);n.add(new Node(BlockPos.of(p.getLong("P")),p.getBoolean("Station")));}return n;}
 static CableRoute load(CompoundTag t){CableRoute d=new CableRoute();ListTag ls=t.getList("Lines",10);for(int i=0;i<ls.size();i++){
  CompoundTag q=ls.getCompound(i);List<Node> n=decode(q.getList("Nodes",10));if(n.size()<2||!q.hasUUID("Id"))continue;
  Line l=new Line(q.getUUID("Id"),n);l.running=q.getBoolean("Running");l.speed=Math.max(5,Math.min(60,q.getInt("Speed")));
  int[] s=q.getIntArray("Stops"),w=q.getIntArray("Wait"),ds=q.getIntArray("Door");for(int j=0;j<n.size();j++){if(j<s.length)l.stops[j]=s[j]!=0;if(j<w.length)l.wait[j]=Math.max(3,Math.min(120,w[j]));if(j<ds.length)l.door[j]=Math.floorMod(ds[j],4);}l.chair=q.getBoolean("Chair");l.stops[0]=l.stops[n.size()-1]=true;
  ListTag cs=q.getList("Cars",10);for(int j=0;j<Math.min(MAX_CABINS,cs.size());j++){CompoundTag x=cs.getCompound(j);if(!x.hasUUID("Id"))continue;Car car=new Car(x.getUUID("Id"),BlockPos.of(x.getLong("Last")),Math.max(0,Math.min(l.path.size()-1,x.getInt("Point"))));car.location=x.getInt("Location");car.progress=x.getInt("Progress");car.inTransit=x.contains("InTransit")?x.getBoolean("InTransit"):car.progress>0;
  car.parked=x.getBoolean("Parked");car.entityExpected=!x.contains("EntityExpected")||x.getBoolean("EntityExpected");car.entityLast=x.contains("EntityLast")?BlockPos.of(x.getLong("EntityLast")):car.last;
  car.canonical=x.getBoolean("Canonical");if(car.canonical){car.motion.point=car.point;car.motion.distance=Math.max(0,Math.min(l.length(car.point),x.getDouble("Distance")));car.motion.speed=Math.max(0,x.getDouble("MotionSpeed"));car.motion.stopped=x.getBoolean("MotionStopped");car.motion.dwell=Math.max(0,x.getInt("MotionDwell"));car.motion.door=Math.max(0,Math.min(20,x.getInt("MotionDoor")));car.motion.side=Math.floorMod(x.getInt("MotionSide"),4);car.motion.yaw=x.getFloat("MotionYaw");}
  for(long chunk:x.getLongArray("Forced"))car.forced.add(chunk);l.cars.add(car);}d.lines.put(l.id,l);
 }return d;}
 @Override public CompoundTag save(CompoundTag t){ListTag list=new ListTag();for(Line l:lines.values())list.add(l.save());t.put("Lines",list);return t;}
 public Line find(UUID id){return lines.get(id);}
 public void add(Line line){lines.put(line.id,line);setDirty();}
 public void remove(UUID id){lines.remove(id);setDirty();}
}
