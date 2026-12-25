package com.daldon.skiing.multimedia;
import com.daldon.skiing.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.function.Predicate;
/** Ray targets rebuilt from actual V3 cuboids instead of the obsolete V1 boxes. */
public final class ModulePicking {
 public static final int TENT_DOOR=70,TENT_ENTER=71,TENT_CRAFT=72,TENT_PANEL=73,CAMPER_DOOR=74,CAMPER_ENTER=75,CAMPER_TERMINAL=76,CAMPER_CRAFT=77,CAMPER_LEFT=78,CAMPER_RIGHT=79,CAMPER_ROOF=80,CAMPER_STORAGE=81,CAMPER_STEPS=82,CAMPER_LADDER=83,CAMPER_INTERIOR_LIGHT=84,CAMPER_EXTERIOR_LIGHT=85,CAMPER_HEATER=86,TENT_HEATER=87,TENT_LIGHT=88,TENT_BED=89,CAMPER_BED=90,CAMPER_SEAT=91,TENT_STORAGE=92,CAMPER_SKI_RACK=93;
 public record Selection(Entity car,int part,double distance){}
 private static Selection pick(Selection old,Entity e,int part,Vec3 a,Vec3 b,double max,List<ModuleGeometry.Part> list,String... groups){for(String g:groups){for(var box:list){if(!box.group().equals(g))continue;AABB bb=box.box().inflate(.07);double d=(bb.contains(a)?0:bb.clip(a,b).map(a::distanceTo).orElse(Double.POSITIVE_INFINITY))/16;if(d<=max&&(old==null||old.distance()>d))old=new Selection(e,part,d);}}return old;}
 public static boolean sheltered(Player p,Entity car,boolean tent){ShelterPassenger a=ShelterPassenger.of(p);return a!=null&&a.belongs(car)&&a.tent()==tent||!p.isPassenger()&&ModuleCollision.inside(car,p,tent);}
 public static Selection select(Player p){if(p.isSpectator())return null;ShelterPassenger anchor=ShelterPassenger.of(p);if(p.isPassenger()&&anchor==null)return null;
  double reach=p.isCreative()?5:4.5;Vec3 eye=p.getEyePosition(),end=eye.add(p.getViewVector(1).scale(reach));var hit=p.level().clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));double max=hit.getType()==HitResult.Type.MISS?reach:eye.distanceTo(hit.getLocation());Selection best=null;
  for(Entity e:p.level().getEntities(p,new AABB(eye,end).inflate(7),q->q instanceof PickupEntity||q instanceof VintageEntity)){if(anchor!=null&&!anchor.belongs(e))continue;var s=MultimediaState.of(e);Vec3 a=ModuleCollision.pickLocal(e,eye),b=ModuleCollision.pickLocal(e,end);boolean pickup=e instanceof PickupEntity,tent=sheltered(p,e,true),camper=sheltered(p,e,false);
   if(anchor==null&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get())&&s.installed(MultimediaState.Feature.DISPLAY)&&VehicleCabin.of(e).anyDoor()){
    double d=DisplayGeometry.distance(!pickup,a,b);if(d<=max&&(best==null||d<best.distance()))best=new Selection(e,MultimediaParts.DISPLAY,d);
   }
   var electronics=pickup?ModuleGeometry.PICKUP_ELECTRONICS_PICK:ModuleGeometry.JEEP_ELECTRONICS_PICK;
   if(anchor==null&&p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get())){
    if(s.installed(MultimediaState.Feature.ROOF_TENT)&&!s.tentDeployed())best=pick(best,e,MultimediaParts.ROOF_TENT,a,b,max,pickup?ModuleGeometry.PICKUP_TRAVEL_PICK:ModuleGeometry.JEEP_TRAVEL_PICK,"tent_closed_cover","tent_base");
    if(s.installed(MultimediaState.Feature.CAMPER))best=pick(best,e,MultimediaParts.CAMPER,a,b,max,ModuleGeometry.CAMPER_PICK,"camper_shell","camper_frame","camper_roof");
    if(s.installed(MultimediaState.Feature.ANTENNA))best=pick(best,e,MultimediaParts.ANTENNA,a,b,max,electronics,"radio_antenna_mount","radio_antenna_whip");
    if(s.installed(MultimediaState.Feature.REAR_CAMERA))best=pick(best,e,MultimediaParts.REAR_CAMERA,a,b,max,s.installed(MultimediaState.Feature.CAMPER)?ModuleGeometry.CAMPER_PICK:electronics,s.installed(MultimediaState.Feature.CAMPER)?"camper_reverse_camera":"reverse_camera");
    if(best!=null&&best.car()==e)continue;
   }
   if(s.installed(MultimediaState.Feature.ROOF_TENT)&&s.tentDeployed()&&(anchor==null||anchor.tent())){var g=pickup?(s.flag(MultimediaState.TENT_DOOR)?ModuleGeometry.PICKUP_TENT_OPEN_PICK:ModuleGeometry.PICKUP_TENT_PICK):(s.flag(MultimediaState.TENT_DOOR)?ModuleGeometry.JEEP_TENT_OPEN_PICK:ModuleGeometry.JEEP_TENT_PICK);
    if(!tent)best=pick(best,e,TENT_ENTER,a,b,max,g,"tent_ladder");
    best=pick(best,e,TENT_DOOR,a,b,max,g,"tent_entry_door","tent_entry_trim","tent_entry_rolled");
    if(tent){var entry=TentAccess.of(pickup);var handle=new ModuleGeometry.Part("handle",new AABB(entry.edge()-1.6,entry.floor()+25,entry.minZ()-1.5,entry.edge()+.6,entry.floor()+31.5,entry.maxZ()+1.5));best=pick(best,e,TENT_DOOR,a,b,max,List.of(handle),"handle");}
    if(tent){best=pick(best,e,TENT_CRAFT,a,b,max,g,"tent_crafting_station");best=pick(best,e,TENT_BED,a,b,max,g,"tent_bedding");best=pick(best,e,TENT_HEATER,a,b,max,g,"tent_heater_housing");best=pick(best,e,TENT_LIGHT,a,b,max,g,"tent_light_lens","tent_light_housing","camp_button_1");best=pick(best,e,TENT_HEATER,a,b,max,g,"camp_button_2");best=pick(best,e,TENT_PANEL,a,b,max,g,"camp_button_0","tent_control_panel");}
   }
   if(s.installed(MultimediaState.Feature.CAMPER)&&(anchor==null||!anchor.tent())){var g=ModuleGeometry.CAMPER_PICK;
    Vec3 pivot=new Vec3(19,24,27.5);float angle=(float)Math.toRadians(s.flag(MultimediaState.CAMPER_DOOR)?90:0);best=pick(best,e,CAMPER_DOOR,a.subtract(pivot).yRot(-angle).add(pivot),b.subtract(pivot).yRot(-angle).add(pivot),max,g,"camper_entry_door");best=pick(best,e,CAMPER_DOOR,a,b,max,g,"camper_entry_seal");
    best=pick(best,e,CAMPER_STEPS,a,b,max,g,s.flag(MultimediaState.CAMPER_STEPS)?"camper_side_steps_deployed":"camper_side_steps_stowed");
    if(!camper){
     best=pick(best,e,CAMPER_LADDER,a,b,max,g,"camper_roof_ladder_upper",s.flag(MultimediaState.CAMPER_LADDER)?"camper_roof_ladder_deployed":"camper_roof_ladder_stowed");
     best=pick(best,e,CAMPER_LEFT,a,b,max,g,"camper_L_side_rack","camper_L_compartment_stage_1","camper_L_compartment_stage_2","camper_L_compartment_stage_3");best=pick(best,e,CAMPER_RIGHT,a,b,max,g,"camper_R_side_rack","camper_R_compartment_stage_1","camper_R_compartment_stage_2","camper_R_compartment_stage_3");
     best=pick(best,e,CAMPER_ROOF,a,b,max,g,"camper_roof_rack");best=pick(best,e,CAMPER_SKI_RACK,a,b,max,g,"camper_ski_rack");
    }else{best=pick(best,e,CAMPER_TERMINAL,a,b,max,g,"camper_terminal_screen","camper_terminal_mount");best=pick(best,e,CAMPER_CRAFT,a,b,max,g,"camper_crafting_station");best=pick(best,e,CAMPER_BED,a,b,max,g,"camper_bed");best=pick(best,e,CAMPER_SEAT,a,b,max,g,"lounge_seat_cushion");best=pick(best,e,CAMPER_STORAGE,a,b,max,g,"lounge_storage_lid","rear_storage_cupboard","rear_storage_counter","rear_cupboard_door_0","rear_cupboard_door_1");best=pick(best,e,CAMPER_INTERIOR_LIGHT,a,b,max,g,"camper_switch_interior","camper_interior_light_lens");best=pick(best,e,CAMPER_EXTERIOR_LIGHT,a,b,max,g,"camper_switch_exterior");best=pick(best,e,CAMPER_HEATER,a,b,max,g,"camper_heater_housing");}
   }
  }return best;}
 private static boolean nearby(ServerPlayer p,Entity e){return p.level()==e.level()&&!p.isSpectator()&&!p.isPassenger()&&p.distanceToSqr(e)<64&&Math.abs(VehicleWorkshop.speed(e))<.035;}
 public static void interact(ServerPlayer p,Selection selected){Entity e=selected.car();var s=MultimediaState.of(e);if(s==null)return;boolean outside=nearby(p,e),tent=sheltered(p,e,true),camper=sheltered(p,e,false);Predicate<ServerPlayer> inTent=q->s.tentDeployed()&&sheltered(q,e,true),inCamper=q->s.installed(MultimediaState.Feature.CAMPER)&&sheltered(q,e,false),outsideGuard=q->nearby(q,e);
  switch(selected.part()){
   case MultimediaParts.DISPLAY,MultimediaParts.ROOF_TENT,MultimediaParts.CAMPER,MultimediaParts.ANTENNA,MultimediaParts.REAR_CAMERA->{if(outside){MultimediaState.Feature feature=switch(selected.part()){case MultimediaParts.DISPLAY->MultimediaState.Feature.DISPLAY;case MultimediaParts.ROOF_TENT->MultimediaState.Feature.ROOF_TENT;case MultimediaParts.CAMPER->MultimediaState.Feature.CAMPER;case MultimediaParts.ANTENNA->MultimediaState.Feature.ANTENNA;default->MultimediaState.Feature.REAR_CAMERA;};if(!ExpeditionAttachment.remove(p,e,feature))p.displayClientMessage(Component.literal("Empty, close and detach the module before removing it."),true);}}
   case TENT_DOOR,TENT_ENTER->{if((outside||tent)&&s.tentDeployed()){if(selected.part()==TENT_ENTER&&s.flag(MultimediaState.TENT_DOOR))return;s.toggleFlag(MultimediaState.TENT_DOOR);}}
   case TENT_CRAFT->{if(tent)s.modules.crafting(p,MultimediaState.Feature.ROOF_TENT,inTent);}
   case TENT_PANEL->{if(tent){if(p.isShiftKeyDown())s.modules.open(p,ModuleInventory.Compartment.TENT_STORAGE,inTent);else s.terminals.interact(p,VehicleTerminals.Slot.ROOF_TENT,inTent);}}
   case TENT_LIGHT->{if(tent)s.toggleFlag(MultimediaState.INTERIOR_LIGHT);}
   case TENT_HEATER->{if(tent)s.toggleFlag(MultimediaState.HEATER);}
   case TENT_BED,CAMPER_BED->{if((tent||camper)&&Math.abs(VehicleWorkshop.speed(e))<.035)ModuleSleep.sleep(p,e,tent);}
   case CAMPER_SEAT->{if(camper){if(p.isShiftKeyDown())s.modules.open(p,ModuleInventory.Compartment.CAMPER_INTERIOR,inCamper);else ShelterPassenger.sit(p,e);}}
   case CAMPER_DOOR->{if((outside||camper)&&Math.abs(VehicleWorkshop.speed(e))<.035)s.toggleFlag(MultimediaState.CAMPER_DOOR);}
   case CAMPER_STEPS->{if((outside||camper)&&Math.abs(VehicleWorkshop.speed(e))<.035)s.toggleFlag(MultimediaState.CAMPER_STEPS);}
   case CAMPER_ENTER->{if(outside){if(p.isShiftKeyDown())s.toggleFlag(MultimediaState.CAMPER_STEPS);else if(!s.flag(MultimediaState.CAMPER_DOOR))s.toggleFlag(MultimediaState.CAMPER_DOOR);}}
   case CAMPER_LADDER->{if(outside)s.toggleFlag(MultimediaState.CAMPER_LADDER);}
   case CAMPER_LEFT,CAMPER_RIGHT->{if(outside)s.modules.open(p,selected.part()==CAMPER_LEFT?ModuleInventory.Compartment.CAMPER_LEFT:ModuleInventory.Compartment.CAMPER_RIGHT,outsideGuard);}
   case CAMPER_SKI_RACK->{if(outside)s.modules.open(p,ModuleInventory.Compartment.SKI_RACK,outsideGuard);}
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
