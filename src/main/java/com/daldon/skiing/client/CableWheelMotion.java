package com.daldon.skiing.client;

import com.daldon.skiing.CableRoute;
import com.daldon.skiing.CableVisualData;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Render-only rolling distance, shared between nearby entities and distant snapshots.
 *  No route, entity, ticket, network, station or passenger state is modified. */
final class CableWheelMotion {
    private static final double MAX_FRAME_TRAVEL=5.0;
    private static final class Track {
        Vec3 anchor;
        double distance;
        long lastSeen;
        Track(Vec3 p,long tick){anchor=p;lastSeen=tick;}
    }
    private final Map<UUID,Track> tracks=new HashMap<>();
    private ClientLevel world;

    double distance(ClientLevel level,UUID id,Vec3 floor,float hang,float yaw){
        if(level!=world){tracks.clear();world=level;}
        long tick=level==null?0:level.getGameTime();
        Vec3 anchor=floor.add(0,CableRoute.HANG+hang,0);
        Track t=tracks.computeIfAbsent(id,k->new Track(anchor,tick));
        Vec3 d=anchor.subtract(t.anchor);
        double length=d.length();
        // Ignore an unloaded/render-distance transition or a server teleport.
        if(tick-t.lastSeen<=20&&length>1e-5&&length<=MAX_FRAME_TRAVEL){
            double angle=Math.toRadians(yaw);
            double forward=-Math.sin(angle)*d.x+Math.cos(angle)*d.z;
            // Purely vertical motion has no horizontal reverse direction.
            double signed=forward< -1e-5?-length:length;
            t.distance+=signed;
        }
        t.anchor=anchor;t.lastSeen=tick;
        if(tracks.size()>128)tracks.entrySet().removeIf(e->tick-e.getValue().lastSeen>400);
        return t.distance;
    }

    /** Cable touches the TOP of these suspended rollers. For motion in +Z
     * the contact point must move toward -Z, hence a negative X-axis angle.
     * Negative traversal naturally reverses it. */
    static float upperContactAngle(double distance,double radius){
        return (float)Math.IEEEremainder(-distance/radius,2*Math.PI);
    }

    /** Find the local inclination from the actual cable, only for the chair's
     * articulated head. The seat itself remains upright. */
    static float cablePitch(Vec3 anchor,float yaw){
        Vec3 best=null;double score=.45;
        double a=Math.toRadians(yaw),fx=-Math.sin(a),fz=Math.cos(a);
        for(var span:CableVisualData.snapshot.spans()){
            if(span.kind()!=0)continue;
            double dist=CableVisualData.distanceSquared(anchor,span);
            if(dist>score)continue;
            Vec3 d=span.b().subtract(span.a());
            if(d.lengthSqr()<1e-7)continue;
            double forward=d.x*fx+d.z*fz;
            if(forward<0)d=d.scale(-1);
            // Prefer a segment in the actual direction of travel at a junction.
            double horizontal=Math.hypot(d.x,d.z);
            double alignment=horizontal<1e-5?1:Math.abs(forward)/horizontal;
            double candidate=dist+.025*(1-alignment);
            if(candidate<score){score=candidate;best=d;}
        }
        if(best==null)return 0;
        return (float)Math.max(-65,Math.min(65,Math.toDegrees(Math.atan2(best.y,Math.hypot(best.x,best.z)))));
    }
}
