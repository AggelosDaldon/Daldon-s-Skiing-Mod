package com.daldon.skiing;
import java.util.*;
import net.minecraft.world.phys.Vec3;
public final class CableVisualData {
 public record Span(Vec3 a,Vec3 b,int kind){public Span(Vec3 a,Vec3 b){this(a,b,0);}}
 public record Snapshot(String dimension,List<Span> spans){}
 public record CarVisual(int entityId,UUID uuid,Vec3 pos,float yaw,int number,int side,float door,boolean chair,float hang){}
 public record CarSnapshot(String dimension,List<CarVisual> cars){}
 public static volatile CarSnapshot carSnapshot=new CarSnapshot("",List.of());
 public static volatile Snapshot snapshot=new Snapshot("",List.of());
 public static double distanceSquared(Vec3 p,Span s){
  Vec3 d=s.b.subtract(s.a);double t=Math.max(0,Math.min(1,p.subtract(s.a).dot(d)/Math.max(.000001,d.lengthSqr())));
  return p.distanceToSqr(s.a.add(d.scale(t)));
 }
}
