package com.daldon.skiing;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Model-space selection volumes, deliberately separate from movement collision. */
public final class SnowmobilePicking {
    private SnowmobilePicking(){}
    public static final int BODY=0,PLOW=1,BEACON=4,TRAILER=16;
    public record Selection(Entity entity,int part,double distance){}
    public static boolean supportedHand(Player p){
        var held=p.getMainHandItem();
        return held.isEmpty()||held.is(net.minecraft.world.item.Items.LEAD)||held.is(Skiing.ATTACHMENT_TOOL.get())||held.getItem() instanceof VehicleAttachmentItem||held.getItem() instanceof TrailerItem;
    }
    private static Vec3 local(SnowmobileEntity e,Vec3 p){
        return p.subtract(e.position().add(0,e.terrainHeight(1),0))
            .yRot((float)Math.toRadians(e.getYRot()))
            .xRot((float)Math.toRadians(-e.terrainPitch(1)))
            .zRot((float)Math.toRadians(-e.terrainRoll(1)));
    }
    private static Selection volume(Selection old,Entity e,int part,Vec3 from,Vec3 to,AABB box,double max){
        double d=box.contains(from)?0:box.clip(from,to).map(from::distanceTo).orElse(Double.POSITIVE_INFINITY);
        if(d>max||old!=null&&d>=old.distance())return old;
        return new Selection(e,part,d);
    }
    public static Selection select(Player p){
        if(p.isSpectator()||p.isPassenger()||!supportedHand(p))return null;
        double reach=p.isCreative()?5.0:4.5;
        Vec3 start=p.getEyePosition(),end=start.add(p.getViewVector(1).scale(reach));
        var level=p.level();
        var block=level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        double max=block.getType()==HitResult.Type.MISS?reach:start.distanceTo(block.getLocation());
        AABB search=new AABB(start,end).inflate(4);
        // Other entities still occlude the ray; never activate an attachment through a mob.
        for(Entity e:level.getEntities(p,search,q->q.isPickable()&&!q.isSpectator()&&!(q instanceof SnowmobileEntity)&&!(q instanceof SnowTrailer))){
            var hit=e.getBoundingBox().clip(start,end);if(hit.isPresent())max=Math.min(max,start.distanceTo(hit.get()));
        }
        Selection best=null;
        for(var e:level.getEntitiesOfClass(SnowmobileEntity.class,search,q->!q.isRemoved())){
            Vec3 a=local(e,start),b=local(e,end);
            if(e.attachment(4)){
                best=volume(best,e,BEACON,a,b,new AABB(.25,1.609375,-1.375,.5,1.90625,-1.125),max);
                best=volume(best,e,BEACON,a,b,new AABB(.335,.53,-1.29,.415,1.70,-1.21),max);
            }
            if(e.attachment(1)){
                double h=e.attachment(2)?0:10d/64d;
                best=volume(best,e,PLOW,a,b,new AABB(-1.10,-.01+h,2.14,1.10,.36+h,2.29),max);
                best=volume(best,e,PLOW,a,b,new AABB(-.23,.20,1.68,.23,.58,2.20),max);
            }
            best=volume(best,e,BODY,a,b,new AABB(-.55,.03,-1.65,.55,.68,1.64),max);
            best=volume(best,e,BODY,a,b,new AABB(-.46,.57,-.15,.46,1.12,1.46),max);
            best=volume(best,e,BODY,a,b,new AABB(-.29,.62,-1.18,.29,1.06,.18),max);
            best=volume(best,e,BODY,a,b,new AABB(-.69,.02,.43,-.37,.28,1.78),max);
            best=volume(best,e,BODY,a,b,new AABB(.37,.02,.43,.69,.28,1.78),max);
        }
        for(var e:level.getEntitiesOfClass(SnowTrailer.class,search,q->!q.isRemoved())){
            Vec3 a=start.subtract(e.position()).yRot((float)Math.toRadians(e.getYRot()));
            Vec3 b=end.subtract(e.position()).yRot((float)Math.toRadians(e.getYRot()));
            if(e.carrier()){best=volume(best,e,TRAILER,a,b,new AABB(-.87,.05,-1.8,.87,.61,2.4),max);best=volume(best,e,TRAILER,a,b,e.rampOpen()?new AABB(-.85,-.04,-2.83,.85,.61,-1.8):new AABB(-.85,.56,-1.95,.85,1.66,-1.66),max);continue;}
            best=volume(best,e,TRAILER,a,b,e.car()?new AABB(-1.1,-.04,-1.3,1.1,2.1,1.5):new AABB(-.60,-.04,-.88,.60,.96,.89),max);
        }
        return best;
    }
}
