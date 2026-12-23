package com.daldon.skiing;

import java.util.function.DoublePredicate;

/** The route clock has no dependency on an entity, a player, or a ticking chunk. */
public final class CableMotion {
    private CableMotion() {}
    public static final class State {
        public int point, dwell=160, door=20, side;
        public double distance, speed;
        public float yaw;
        public boolean stopped=true;
    }
    public record Segment(double length,boolean slow,boolean stopAtNext,int waitTicks,int nextSide,float yaw,float nextYaw) {}
    public record Result(boolean moved,boolean departed,boolean arrived) {}
    public static Result advance(State s,Segment segment,int pointCount,boolean running,int speedKmh,
                                 boolean hold,DoublePredicate permitDistance) {
        boolean departed=false;
        if(s.stopped){
            if(!running){s.door=Math.min(20,s.door+1);return new Result(false,false,false);}
            if(s.dwell>0)s.dwell--;
            if(s.dwell>20){s.door=Math.min(20,s.door+1);return new Result(false,false,false);}
            if(s.door>0){s.door--;return new Result(false,false,false);}
            s.stopped=false;departed=true;
        }
        if(hold){s.speed=0;return new Result(false,departed,false);}
        double length=Math.max(.000001,segment.length());
        double cap=speedKmh/72d;
        if(segment.slow())cap=Math.min(cap,.13);
        double remaining=Math.max(0,length-s.distance);
        double max=segment.stopAtNext()?Math.min(cap,Math.sqrt(Math.max(.001,2*.02*remaining))):cap;
        s.speed=Math.max(.025,Math.min(max,s.speed+.014));
        double next=Math.min(length,s.distance+s.speed);
        if(!permitDistance.test(next)){s.speed=0;return new Result(false,departed,false);}
        s.distance=next;s.yaw=approachDegrees(s.yaw,segment.yaw(),12f);
        boolean arrived=false;
        if(s.distance>=length-1e-5){
            s.point=(s.point+1)%pointCount;s.distance=0;
            if(segment.stopAtNext()){
                s.yaw=segment.nextYaw();s.side=segment.nextSide();s.stopped=true;s.speed=0;
                s.dwell=segment.waitTicks();arrived=true;
            }
        }
        return new Result(true,departed,arrived);
    }
    static float approachDegrees(float current,float target,float step){
        float d=((target-current+180)%360+360)%360-180;
        return current+Math.max(-step,Math.min(step,d));
    }
}
