package com.daldon.skiing.multimedia;

import com.daldon.skiing.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import java.util.function.Predicate;

/** Server-revalidated ray picks from the supplied model-space dimensions (16 units/block). */
public final class ModulePicking {
 public static final int TENT_DOOR=70,TENT_ENTER=71,TENT_CRAFT=72,TENT_PANEL=73,CAMPER_DOOR=74,CAMPER_ENTER=75,CAMPER_TERMINAL=76,CAMPER_CRAFT=77,CAMPER_LEFT=78,CAMPER_RIGHT=79,CAMPER_ROOF=80,CAMPER_STORAGE=81,CAMPER_STEPS=82,CAMPER_LADDER=83,CAMPER_INTERIOR_LIGHT=84,CAMPER_EXTERIOR_LIGHT=85,CAMPER_HEATER=86,TENT_HEATER=87;
 public record Selection(Entity car,int part,double distance){}
 private static Vec3 local(Entity e,Vec3 p){
  float height=e instanceof PickupEntity a?a.height(1):((VintageEntity)e).height(1);
  float pitch=e instanceof PickupEntity a?a.pitch(1):((VintageEntity)e).pitch(1),roll=e instanceof PickupEntity a?a.roll(1):((VintageEntity)e).roll(1);
  Vec3 v=p.subtract(e.position().add(0,height,0)).yRot((float)Math.toRadians(e.getYRot())).xRot((float)-Math.toRadians(pitch)).zRot((float)-Math.toRadians(roll));return new Vec3(-v.x*16,v.y*16,-v.z*16);
 }
 private static Selection box(Selection old,Entity e,int part,Vec3 a,Vec3 b,double max,double x,double y,double z,double X,double Y,double Z){
  AABB bb=new AABB(x,y,z,X,Y,Z);double d=(bb.contains(a)?0:bb.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY))/16;
  return d<=max&&(old==null||old.distance()>d)?new Selection(e,part,d):old;
 }
 public static Selection select(Player p){
  if(p.isSpectator())return null;ShelterPassenger inside=ShelterPassenger.of(p);if(p.isPassenger()&&inside==null)return null;
  double reach=p.isCreative()?5:4.5;Vec3 eye=p.getEyePosition(),end=eye.add(p.getViewVector(1).scale(reach));var hit=p.level().clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));double max=hit.getType()==HitResult.Type.MISS?reach:eye.distanceTo(hit.getLocation());
  Selection best=null;for(Entity e:p.level().getEntities(p,new AABB(eye,end).inflate(7),q->q instanceof PickupEntity||q instanceof VintageEntity)){
   if(inside!=null&&!inside.belongs(e))continue;var s=MultimediaState.of(e);Vec3 a=local(e,eye),b=local(e,end);boolean pickup=e instanceof PickupEntity;
   if(inside==null&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get())){
    if(s.installed(MultimediaState.Feature.ROOF_TENT)&&!s.tentDeployed())best=pickup?box(best,e,MultimediaParts.ROOF_TENT,a,b,max,-15,40,-10,15,46,6):box(best,e,MultimediaParts.ROOF_TENT,a,b,max,-14,44,-10,14,51,6);
    if(s.installed(MultimediaState.Feature.CAMPER))best=box(best,e,MultimediaParts.CAMPER,a,b,max,-20,23,4,20,60,55);
    if(s.installed(MultimediaState.Feature.ANTENNA))best=pickup?box(best,e,MultimediaParts.ANTENNA,a,b,max,14.7,20.5,-18.1,16,26.5,-16.8):box(best,e,MultimediaParts.ANTENNA,a,b,max,13.4,20.5,-16.4,14.9,26.5,-15);
    if(s.installed(MultimediaState.Feature.REAR_CAMERA)&&!s.installed(MultimediaState.Feature.CAMPER))best=pickup?box(best,e,MultimediaParts.REAR_CAMERA,a,b,max,-.85,20.4,33.3,.85,21.6,34.8):box(best,e,MultimediaParts.REAR_CAMERA,a,b,max,7.5,23.9,26.8,9.3,25.1,28.3);
    if(best!=null&&best.car()==e)continue;
   }
   if(s.installed(MultimediaState.Feature.ROOF_TENT)&&s.tentDeployed()&&(inside==null||inside.tent())){
    double dx=pickup?0:-8.5,dy=pickup?0:4.25,dz=pickup?0:-.45;
    if(inside==null)best=box(best,e,TENT_ENTER,a,b,max,47.7+dx,0,2.7+dz,59.2+dx,42.4+dy,11.3+dz);
    best=box(best,e,TENT_DOOR,a,b,max,47.6+dx,42+dy,1+dz,48.9+dx,72+dy,13+dz);
    if(inside!=null){
     if(pickup){best=box(best,e,TENT_CRAFT,a,b,max,-13.3,42.3,-8.3,-4.8,51,1);best=box(best,e,TENT_HEATER,a,b,max,.1,42.3,1.4,4.9,47.5,4.4);}
     else{best=box(best,e,TENT_CRAFT,a,b,max,29.7,46.5,-7.9,38.2,55.3,1);best=box(best,e,TENT_HEATER,a,b,max,28.7,46.5,18.2,33.5,51.8,21.2);}
     best=pickup?box(best,e,TENT_PANEL,a,b,max,42.4,59.7,12.5,47,63,13.7):box(best,e,TENT_PANEL,a,b,max,33.9,64,20.5,38.5,67.3,21.8);
    }
   }
   if(s.installed(MultimediaState.Feature.CAMPER)&&(inside==null||!inside.tent())){
    best=box(best,e,CAMPER_DOOR,a,b,max,17.4,24,36.4,19.7,55.1,48.5);
    if(inside==null){
     best=s.flag(MultimediaState.CAMPER_STEPS)?box(best,e,CAMPER_ENTER,a,b,max,19.5,0,38.2,26,24,46.7):box(best,e,CAMPER_STEPS,a,b,max,18.8,19.4,38.4,20.5,23,46.4);
     best=box(best,e,CAMPER_LADDER,a,b,max,-17.2,s.flag(MultimediaState.CAMPER_LADDER)?0:22.8,50.7,-9.8,60.5,58.4);
     best=box(best,e,CAMPER_LEFT,a,b,max,-20,17.5,12.6,-18.9,22.5,31.9);
     best=box(best,e,CAMPER_RIGHT,a,b,max,18.9,17.5,12.6,20,22.5,31.9);
     best=box(best,e,CAMPER_ROOF,a,b,max,-18.2,58,3.8,18.2,67,49.8);
    }else{
     best=box(best,e,CAMPER_TERMINAL,a,b,max,17.1,35.6,14.2,17.7,39,20.4);
     best=box(best,e,CAMPER_CRAFT,a,b,max,9.3,24.1,10.8,18.2,34.9,28.1);
     best=box(best,e,CAMPER_STORAGE,a,b,max,-17.7,49.7,10.6,18.4,57.1,29.3);
     best=box(best,e,CAMPER_INTERIOR_LIGHT,a,b,max,16.9,41.6,31.4,17.5,42.8,32.7);
     best=box(best,e,CAMPER_EXTERIOR_LIGHT,a,b,max,16.9,41.6,33.4,17.5,42.8,34.7);
     best=box(best,e,CAMPER_HEATER,a,b,max,13.8,24.1,29.1,18.1,30.2,34.5);
    }
   }
  }return best;
 }
 private static boolean sheltered(ServerPlayer p,Entity car,boolean tent){ShelterPassenger a=ShelterPassenger.of(p);return a!=null&&a.belongs(car)&&a.tent()==tent;}
 private static boolean nearby(ServerPlayer p,Entity e){return p.level()==e.level()&&!p.isSpectator()&&!p.isPassenger()&&p.distanceToSqr(e)<64&&Math.abs(VehicleWorkshop.speed(e))<.035;}
 public static void interact(ServerPlayer p,Selection selected){
  Entity e=selected.car();var s=MultimediaState.of(e);if(s==null)return;
  boolean outside=nearby(p,e),tent=sheltered(p,e,true),camper=sheltered(p,e,false);Predicate<ServerPlayer> inTent=q->s.tentDeployed()&&sheltered(q,e,true),inCamper=q->s.installed(MultimediaState.Feature.CAMPER)&&sheltered(q,e,false),outsideGuard=q->nearby(q,e);
  switch(selected.part()){
   case MultimediaParts.ROOF_TENT,MultimediaParts.CAMPER,MultimediaParts.ANTENNA,MultimediaParts.REAR_CAMERA->{if(outside){MultimediaState.Feature feature=switch(selected.part()){case MultimediaParts.ROOF_TENT->MultimediaState.Feature.ROOF_TENT;case MultimediaParts.CAMPER->MultimediaState.Feature.CAMPER;case MultimediaParts.ANTENNA->MultimediaState.Feature.ANTENNA;default->MultimediaState.Feature.REAR_CAMERA;};if(!ExpeditionAttachment.remove(p,e,feature))p.displayClientMessage(Component.literal("Empty, close and detach the module before removing it."),true);}}

   case TENT_DOOR->{if((outside||tent)&&s.tentDeployed())s.toggleFlag(MultimediaState.TENT_DOOR);}
   case TENT_ENTER->{if(outside&&s.tentDeployed()){if(!s.flag(MultimediaState.TENT_DOOR))s.toggleFlag(MultimediaState.TENT_DOOR);else ShelterPassenger.enter(p,e,true);}}
   case TENT_CRAFT->{if(tent)s.modules.crafting(p,MultimediaState.Feature.ROOF_TENT,inTent);}
   case TENT_PANEL->{if(tent){if(p.isShiftKeyDown())s.modules.open(p,ModuleInventory.Compartment.TENT_STORAGE,inTent);else s.terminals.interact(p,VehicleTerminals.Slot.ROOF_TENT,inTent);}}
   case TENT_HEATER->{if(tent)s.toggleFlag(MultimediaState.HEATER);}
   case CAMPER_DOOR->{if((outside||camper)&&Math.abs(VehicleWorkshop.speed(e))<.035)s.toggleFlag(MultimediaState.CAMPER_DOOR);}
   case CAMPER_STEPS->{if(outside)s.toggleFlag(MultimediaState.CAMPER_STEPS);}
   case CAMPER_ENTER->{if(outside){if(!s.flag(MultimediaState.CAMPER_DOOR))s.toggleFlag(MultimediaState.CAMPER_DOOR);else if(p.isShiftKeyDown())s.toggleFlag(MultimediaState.CAMPER_STEPS);else ShelterPassenger.enter(p,e,false);}}
   case CAMPER_LADDER->{if(outside)s.toggleFlag(MultimediaState.CAMPER_LADDER);}
   case CAMPER_LEFT,CAMPER_RIGHT->{if(outside){boolean left=selected.part()==CAMPER_LEFT;int flag=left?MultimediaState.LEFT_HATCH:MultimediaState.RIGHT_HATCH;if(!s.flag(flag)||p.isShiftKeyDown())s.toggleFlag(flag);else s.modules.open(p,left?ModuleInventory.Compartment.CAMPER_LEFT:ModuleInventory.Compartment.CAMPER_RIGHT,q->outsideGuard.test(q)&&s.flag(flag));}}
   case CAMPER_ROOF->{if(outside)s.modules.open(p,ModuleInventory.Compartment.CAMPER_ROOF,outsideGuard);}
   case CAMPER_TERMINAL->{if(camper)s.terminals.interact(p,VehicleTerminals.Slot.CAMPER,inCamper);}
   case CAMPER_CRAFT->{if(camper)s.modules.crafting(p,MultimediaState.Feature.CAMPER,inCamper);}
   case CAMPER_STORAGE->{if(camper)s.modules.open(p,ModuleInventory.Compartment.CAMPER_INTERIOR,inCamper);}
   case CAMPER_INTERIOR_LIGHT->{if(camper)s.toggleFlag(MultimediaState.INTERIOR_LIGHT);}
   case CAMPER_EXTERIOR_LIGHT->{if(camper)s.toggleFlag(MultimediaState.EXTERIOR_LIGHT);}
   case CAMPER_HEATER->{if(camper)s.toggleFlag(MultimediaState.HEATER);}
  }
 }
}
