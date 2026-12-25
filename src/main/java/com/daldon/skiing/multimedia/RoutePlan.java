package com.daldon.skiing.multimedia;

import java.util.*;
import net.minecraft.nbt.*;
/** Immutable, dimension-local hand-drawn route. Progress is separate from the saved plan. */
public record RoutePlan(String name,String dimension,List<Point> points) {
 public static final int MAX_POINTS=256,MAX_ROUTES=12;public static final double REACH=4.5,OFF_ROUTE=7;
 public record Point(double x,double z){public double distance(Point b){return Math.hypot(x-b.x,z-b.z);}public boolean valid(){return Double.isFinite(x)&&Double.isFinite(z)&&Math.abs(x)<=29999984&&Math.abs(z)<=29999984;}}
 public record Projection(Point point,int segment,double fraction,double distance){}
 public RoutePlan {name=name==null?"Route":name.strip();if(name.length()>40)name=name.substring(0,40);points=List.copyOf(points);}
 public boolean valid(){return !name.isBlank()&&dimension!=null&&dimension.length()<=128&&net.minecraft.resources.ResourceLocation.tryParse(dimension)!=null&&points.size()>=2&&points.size()<=MAX_POINTS&&points.stream().allMatch(Point::valid);}
 public CompoundTag save(){CompoundTag t=new CompoundTag();t.putString("Name",name);t.putString("Dimension",dimension);ListTag list=new ListTag();for(Point p:points){CompoundTag q=new CompoundTag();q.putDouble("X",p.x);q.putDouble("Z",p.z);list.add(q);}t.put("Points",list);return t;}
 public static RoutePlan read(CompoundTag t){ListTag list=t.getList("Points",10);if(list.size()>MAX_POINTS)return null;ArrayList<Point> p=new ArrayList<>();for(int i=0;i<list.size();i++){CompoundTag q=list.getCompound(i);if(!q.contains("X",99)||!q.contains("Z",99))return null;p.add(new Point(q.getDouble("X"),q.getDouble("Z")));}RoutePlan r=new RoutePlan(t.getString("Name"),t.getString("Dimension"),p);return r.valid()?r:null;}
 public Projection nearest(Point current,int start){Projection best=null;for(int i=Math.min(Math.max(0,start),points.size()-2);i<points.size()-1;i++){Point a=points.get(i),b=points.get(i+1);double dx=b.x-a.x,dz=b.z-a.z,l=dx*dx+dz*dz;double f=l<.0001?1:Math.max(0,Math.min(1,((current.x-a.x)*dx+(current.z-a.z)*dz)/l));Point q=new Point(a.x+dx*f,a.z+dz*f);double d=q.distance(current);if(best==null||d<best.distance)best=new Projection(q,i,f,d);}return best;}
 public static Point interpolate(Point a,Point b,double f){return new Point(a.x+(b.x-a.x)*f,a.z+(b.z-a.z)*f);}
 public double progress(Point current,int reached,double previous){
  int last=points.size()-1;if(reached>=points.size())return last;
  double value=Math.max(previous,Math.max(0,reached-1));if(reached<=0)return Math.min(last,value);
  int i=Math.min(last-1,reached-1);Point a=points.get(i),b=points.get(i+1);double dx=b.x-a.x,dz=b.z-a.z,l=dx*dx+dz*dz;
  double f=l<.0001?1:Math.max(0,Math.min(1,((current.x-a.x)*dx+(current.z-a.z)*dz)/l));
  if(interpolate(a,b,f).distance(current)<=OFF_ROUTE)value=Math.max(value,i+f);
  return Math.min(last,value);
 }
 /** Only consume in order; an intersection cannot delete later route sections. */
 public int advance(Point current,int reached){int i=Math.max(0,Math.min(reached,points.size()));while(i<points.size()&&current.distance(points.get(i))<=REACH)i++;if(i>0&&i<points.size()){Point a=points.get(i-1),b=points.get(i);double dx=b.x-a.x,dz=b.z-a.z,l=dx*dx+dz*dz;if(l>0){double f=((current.x-a.x)*dx+(current.z-a.z)*dz)/l;if(f>=1&&Math.abs((current.x-a.x)*dz-(current.z-a.z)*dx)/Math.sqrt(l)<REACH&&current.distance(b)<REACH*3)i++;}}return i;}
 public double remaining(Point current,int reached){if(reached>=points.size())return 0;Projection q=nearest(current,Math.max(0,reached-1));if(q==null)return 0;double sum=q.distance+q.point.distance(points.get(q.segment+1));for(int i=q.segment+2;i<points.size();i++)sum+=points.get(i).distance(points.get(i-1));return sum;}
}
