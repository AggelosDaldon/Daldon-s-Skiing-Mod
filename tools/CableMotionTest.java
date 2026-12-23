package com.daldon.skiing;
public final class CableMotionTest {
    public static void main(String[] args) {
        CableMotion.State car=new CableMotion.State();
        car.dwell=20;int arrivals=0;boolean traversed=false;
        for(int tick=0;tick<6000;tick++){
            var seg=new CableMotion.Segment(240,false,true,60,0,0,180);
            var result=CableMotion.advance(car,seg,2,true,28,false,d->true);
            if(result.arrived())arrivals++;
            if(car.distance>180)traversed=true;
        }
        if(!traversed||arrivals<5)throw new AssertionError("Offscreen route failed to circulate: "+arrivals);
        car.stopped=false;double before=car.distance;
        CableMotion.advance(car,new CableMotion.Segment(240,false,true,60,0,0,180),2,true,28,false,d->false);
        if(car.distance!=before||car.speed!=0)throw new AssertionError("Obstruction must stop motion");
        car.stopped=true;car.door=0;
        for(int i=0;i<30;i++)CableMotion.advance(car,new CableMotion.Segment(240,false,true,60,0,0,180),2,false,28,false,d->true);
        if(car.distance!=before||car.door!=20)throw new AssertionError("Shutdown must remain stopped");
        System.out.println("Cable clock without entities: "+arrivals+" station arrivals; obstacle and shutdown passed.");
    }
}
