package com.daldon.skiing;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Protect equipment riders from landing impacts and players from ordinary damage in transit. */
@Mod.EventBusSubscriber(modid=Skiing.ID,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class WinterSafety {
 public static boolean isFall(DamageSource source){return source.is(DamageTypeTags.IS_FALL);}
 private static boolean protectedVehicle(Entity v){
  return v instanceof SnowmobileEntity||v instanceof AlpineEntity||v instanceof PickupEntity||
         v instanceof VintageEntity||v instanceof CableCabin||v instanceof SnowTrailer;
 }
 private static boolean protectedRider(LivingEntity e){
  if(e.isPassenger()&&protectedVehicle(e.getRootVehicle()))return true;
  if(e.isPassenger())return false;
  // Gondolas are walkable entities, not mounted seats. Check actual cabin interior
  // only during a fall event, never grant immunity to people standing nearby.
  return !e.level().getEntitiesOfClass(CableCabin.class,e.getBoundingBox().inflate(2,3,2),
         c->!c.chair()&&!c.isRemoved()&&c.inside(e.position())).isEmpty();
 }
 @SubscribeEvent public static void onFall(LivingFallEvent e){
  if(protectedRider(e.getEntity())){e.getEntity().fallDistance=0;e.setCanceled(true);}
 }
 private static boolean protectedDamage(LivingEntity entity,DamageSource source){
  // Keep the void and administrative kill functional; never protect a player on foot.
  if(source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
  if(entity instanceof Player p){
   String id=source.typeHolder().unwrapKey().map(k->k.location().toString()).orElse("");
   boolean hail=id.contains("hail")||id.equals("minecraft:freeze")||id.startsWith("daldonweather:")||source.getDirectEntity()!=null&&source.getDirectEntity().getClass().getName().toLowerCase(java.util.Locale.ROOT).contains("hail");
   if(hail&&!p.level().getEntities(p,p.getBoundingBox().inflate(6),v->com.daldon.skiing.multimedia.ModuleCollision.sheltered(v,p.position())||com.daldon.skiing.multimedia.ModuleCollision.sheltered(v,p.getEyePosition())).isEmpty())return true;
  }
  return (isFall(source)||entity instanceof Player)&&protectedRider(entity);
 }
 @SubscribeEvent public static void onDamage(LivingAttackEvent e){
  if(protectedDamage(e.getEntity(),e.getSource())){e.getEntity().fallDistance=0;e.setCanceled(true);}
 }
 @SubscribeEvent public static void onHurt(LivingHurtEvent e){
  if(protectedDamage(e.getEntity(),e.getSource())){e.getEntity().fallDistance=0;e.setCanceled(true);}
 }
}
