package com.daldon.skiing.multimedia;

import com.daldon.skiing.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import java.util.List;
/** New attachment items. Actual visual mounts/hitboxes are calibrated when model exports arrive. */
public final class ExpeditionAttachment extends Item {
 public final MultimediaState.Feature feature; public final int color;
 public ExpeditionAttachment(MultimediaState.Feature feature){this(feature,-1);}
 public ExpeditionAttachment(MultimediaState.Feature feature,int color){super(new Properties().stacksTo(1));this.feature=feature;this.color=color;}
 public static String title(MultimediaState.Feature f){return switch(f){case DISPLAY->"Multimedia screen";case ANTENNA->"Weather antenna";case REAR_CAMERA->"Rear view camera";case ROOF_TENT->"Expedition roof tent";case CAMPER->"Expedition camper";};}
 public static String description(MultimediaState.Feature f){return switch(f){case DISPLAY->"CD, GPS, weather and camera console";case ANTENNA->"Enables received weather and forecasts";case REAR_CAMERA->"Enables the reverse camera feed";case ROOF_TENT->"Deployable winter shelter; remove roof rack first";case CAMPER->"Living module; empty pickup bed first";};}
 @Override public void appendHoverText(ItemStack s,Level l,List<Component> tips,TooltipFlag flag){tips.add(Component.literal(feature==MultimediaState.Feature.CAMPER?"Expedition Pickup":"Expedition Pickup / Nordic Rover"));tips.add(Component.literal(description(feature)));}
 public static InteractionResult install(Player p,Entity car){if(!(p.getMainHandItem().getItem() instanceof ExpeditionAttachment item))return InteractionResult.PASS;MultimediaState state=MultimediaState.of(car);if(state==null)return InteractionResult.PASS;if(car.level().isClientSide)return InteractionResult.SUCCESS;if(!MultimediaState.available(item.feature)){message(p,"This shelter is temporarily disabled.");return InteractionResult.CONSUME;}if(p.isPassenger()||!p.mayBuild()||Math.abs(VehicleWorkshop.speed(car))>.05)return InteractionResult.CONSUME;
  if(state.installed(item.feature)){message(p,"Already installed.");return InteractionResult.CONSUME;}
  if(item.feature==MultimediaState.Feature.CAMPER&&(state.installed(MultimediaState.Feature.ROOF_TENT)||!(car instanceof PickupEntity truck)||!truck.canInstallCamper())){message(p,"Only an empty Expedition Pickup bed can accept the camper.");return InteractionResult.CONSUME;}
  if(item.feature==MultimediaState.Feature.ROOF_TENT&&state.installed(MultimediaState.Feature.CAMPER)){message(p,"The camper and roof tent cannot be fitted together.");return InteractionResult.CONSUME;}
  if(item.feature==MultimediaState.Feature.ROOF_TENT&&(car instanceof PickupEntity a&&a.hasEquipment(PickupEquipment.RACK)||car instanceof VintageEntity b&&b.hasEquipment(VintageEquipment.RACK))){message(p,"Remove roof racks/bars first.");return InteractionResult.CONSUME;}
  if(state.setInstalled(item.feature,true)){state.setAttachmentColor(item.feature,item.color);if(item.feature==MultimediaState.Feature.CAMPER&&car instanceof PickupEntity truck)truck.closeCamperBed();if(!p.isCreative())p.getMainHandItem().shrink(1);car.level().playSound(null,car.blockPosition(),Skiing.PICKUP_SWITCH.get(),net.minecraft.sounds.SoundSource.BLOCKS,.85f,.85f);message(p,title(item.feature)+" installed.");}return InteractionResult.CONSUME;
 }
 public static boolean remove(Player p,Entity car,MultimediaState.Feature feature){MultimediaState s=MultimediaState.of(car);if(s==null||!s.installed(feature)||p.isPassenger()||!p.mayBuild()||Math.abs(VehicleWorkshop.speed(car))>.05||!p.getMainHandItem().is(Skiing.ATTACHMENT_TOOL.get()))return false;
  // Final model-specific terminal/storage/occupant checks are deliberately mandatory before removal of living modules.
  if(feature==MultimediaState.Feature.CAMPER||feature==MultimediaState.Feature.ROOF_TENT){if(!s.modules.empty(feature)||s.tentDeployed()||ModuleCollision.anyInside(car,feature==MultimediaState.Feature.ROOF_TENT)||ModuleSleep.occupied(car)||car.isVehicle()||car instanceof PickupEntity truck&&truck.towing.linked())return false;}
  if(feature==MultimediaState.Feature.DISPLAY&&VehicleCabin.of(car).discCount()>1){message(p,"Eject extra CDs before removing the screen.");return false;}
  ItemStack result=s.attachmentItem(feature);if(!p.addItem(result)){message(p,"Make room in your inventory first.");return false;}boolean removed=s.setInstalled(feature,false);if(removed&&(feature==MultimediaState.Feature.CAMPER||feature==MultimediaState.Feature.ROOF_TENT))s.terminals.unlink(feature==MultimediaState.Feature.CAMPER?VehicleTerminals.Slot.CAMPER:VehicleTerminals.Slot.ROOF_TENT);if(removed)car.level().playSound(null,car.blockPosition(),Skiing.PICKUP_SWITCH.get(),net.minecraft.sounds.SoundSource.BLOCKS,.8f,.75f);return removed;
 }
 private static void message(Player p,String message){p.displayClientMessage(Component.literal(message),true);}
}
