package com.daldon.skiing.multimedia;

import com.daldon.skiing.*;
import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkHooks;
/** Per-car server authority, persists selected page/preferences/routes, synchronizes to all occupants. */
public final class MultimediaState {
 public enum Page { HOME,CD,GPS,CAMERA,WEATHER,SETTINGS }
 public enum Feature { DISPLAY,ANTENNA,REAR_CAMERA,ROOF_TENT,CAMPER }
 public static final int[] THEMES={0xff18262a,0xff29384c,0xff442f2b,0xff283a31,0xff332d45,0xff242424};
 private final Entity car;private final EntityDataAccessor<CompoundTag> key;public final VehicleTerminals terminals;public final ModuleInventory modules;
 public MultimediaState(Entity car,EntityDataAccessor<CompoundTag> key){this.car=car;this.key=key;this.terminals=new VehicleTerminals(car);this.modules=new ModuleInventory(car,this);}
 public static MultimediaState of(Entity car){return car instanceof PickupEntity p?p.multimedia:car instanceof VintageEntity v?v.multimedia:null;}
 public Entity vehicle(){return car;} public CompoundTag data(){return car.getEntityData().get(key);}
 private void replace(CompoundTag value){car.getEntityData().set(key,value.copy());}
 public boolean installed(Feature feature){return (data().getInt("Features")&(1<<feature.ordinal()))!=0;}
 public boolean setInstalled(Feature f,boolean present){if(car.level().isClientSide)return false;CompoundTag t=data().copy();int mask=t.getInt("Features");t.putInt("Features",present?mask|(1<<f.ordinal()):mask&~(1<<f.ordinal()));replace(t);return true;}
 public Page page(){return Page.values()[Math.max(0,Math.min(Page.values().length-1,data().getInt("Page")))];}
 public Page displayedPage(){return autoReverse()&&installed(Feature.REAR_CAMERA)&&VehicleWorkshop.speed(car)<-.025f?Page.CAMERA:page();}
 public int theme(){return THEMES[Math.max(0,Math.min(THEMES.length-1,data().getInt("Theme")))];}
 public boolean autoReverse(){return !data().contains("AutoReverse")||data().getBoolean("AutoReverse");}
 public int revision(){return data().getInt("Revision");}
 public String dimension(){return car.level().dimension().location().toString();}
 public List<RoutePlan> routes(){ArrayList<RoutePlan> r=new ArrayList<>();ListTag t=data().getList("Routes",10);for(int i=0;i<Math.min(t.size(),RoutePlan.MAX_ROUTES);i++){RoutePlan q=RoutePlan.read(t.getCompound(i));if(q!=null)r.add(q);}return r;}
 public int activeIndex(){return data().contains("Active")?data().getInt("Active"):-1;}
 public RoutePlan active(){List<RoutePlan> plans=routes();int i=activeIndex();return i>=0&&i<plans.size()&&dimension().equals(plans.get(i).dimension())?plans.get(i):null;}
 public int reached(){return data().getInt("Reached");}
 public RoutePlan.Point position(){return new RoutePlan.Point(car.getX(),car.getZ());}
 public static final int TENT_DOOR=1,CAMPER_DOOR=2,CAMPER_STEPS=4,CAMPER_LADDER=8,LEFT_HATCH=16,RIGHT_HATCH=32,INTERIOR_LIGHT=64,EXTERIOR_LIGHT=128,HEATER=256;
 public boolean flag(int flag){return (data().getInt("ModuleFlags")&flag)!=0;}
 public boolean toggleFlag(int flag){if(car.level().isClientSide)return false;CompoundTag t=data().copy();t.putInt("ModuleFlags",t.getInt("ModuleFlags")^flag);replace(t);return true;}
 public int camperDecal(){return Math.max(0,Math.min(6,data().getInt("CamperDecal")));}
 public void setStage(ModuleInventory.Compartment c,int stage){if(car.level().isClientSide||data().getInt("Stage"+c.ordinal())==stage)return;CompoundTag t=data().copy();t.putInt("Stage"+c.ordinal(),stage);replace(t);}
 public int stage(ModuleInventory.Compartment c){return data().getInt("Stage"+c.ordinal());}
 public boolean tentDeployed(){return data().getBoolean("TentDeployed");}
 public boolean toggleTent(ServerPlayer p){if(p==null||p.isSpectator()||p.level()!=car.level()||p.distanceToSqr(car)>32||!installed(Feature.ROOF_TENT)||Math.abs(VehicleWorkshop.speed(car))>.035)return false;if(tentDeployed()&&car.getPassengers().stream().anyMatch(e->e instanceof ShelterPassenger a&&a.tent()))return false;CompoundTag t=data().copy();t.putBoolean("TentDeployed",!tentDeployed());replace(t);return true;}
 public boolean mayUse(Player p){return p!=null&&!car.isRemoved()&&p.level()==car.level()&&!p.isSpectator()&&p.getVehicle()==car&&installed(Feature.DISPLAY);}
 public void open(ServerPlayer p){if(mayUse(p))NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,user)->new MultimediaMenu(id,inv,this),Component.literal("Expedition Multimedia")),b->b.writeVarInt(car.getId()));}
 /** Commands, never accept client feature flags or arbitrary NBT replacing server state. */
 public boolean command(ServerPlayer p,int rev,int op,int value,RoutePlan plan){
  if(!mayUse(p)||!(p.containerMenu instanceof MultimediaMenu menu)||menu.state!=this||rev!=revision())return false;
  CompoundTag t=data().copy();List<RoutePlan> r=new ArrayList<>(routes());switch(op){
   case 0->{if(value<0||value>=Page.values().length)return false;Page wanted=Page.values()[value];if(wanted==Page.WEATHER&&!installed(Feature.ANTENNA))return false;t.putInt("Page",value);}
   case 1->{if(value<0||value>=THEMES.length)return false;t.putInt("Theme",value);}
   case 2->t.putBoolean("AutoReverse",value!=0);
   case 3->{if(plan==null||!plan.valid()||!dimension().equals(plan.dimension())||r.size()>=RoutePlan.MAX_ROUTES)return false;r.add(plan);writeRoutes(t,r);t.putInt("Active",r.size()-1);t.putInt("Reached",0);}
   case 4->{if(value<-1||value>=r.size()||value>=0&&!dimension().equals(r.get(value).dimension()))return false;t.putInt("Active",value);t.putInt("Reached",0);}
   case 6->{if(value<0||value>6||!installed(Feature.CAMPER))return false;t.putInt("CamperDecal",value);}
   case 5->{if(value<0||value>=r.size())return false;r.remove(value);int active=activeIndex();if(active==value){active=-1;t.putInt("Reached",0);}else if(active>value)active--;t.putInt("Active",active);writeRoutes(t,r);}
   default->{return false;}
  }t.putInt("Revision",revision()+1);replace(t);return true;
 }
 private static void writeRoutes(CompoundTag t,List<RoutePlan> routes){ListTag list=new ListTag();for(RoutePlan r:routes)list.add(r.save());t.put("Routes",list);}
 public void tick(){if(car.level().isClientSide){animate();return;}if(Math.abs(VehicleWorkshop.speed(car))>.05){int flags=data().getInt("ModuleFlags"),closed=flags&~(CAMPER_DOOR|CAMPER_STEPS|CAMPER_LADDER|LEFT_HATCH|RIGHT_HATCH);if(closed!=flags){CompoundTag t=data().copy();t.putInt("ModuleFlags",closed);replace(t);}}if(car.tickCount%5!=0)return;RoutePlan p=active();if(p==null)return;int n=p.advance(position(),reached());if(n!=reached()){CompoundTag t=data().copy();t.putInt("Reached",n);replace(t);}}
 private final float[] animation=new float[9],previous=new float[9];
 private void animate(){for(int i=0;i<animation.length;i++){previous[i]=animation[i];animation[i]=net.minecraft.util.Mth.approach(animation[i],flag(1<<i)?1:0,.14f);}}
 public float opening(int flag,float part){int i=Integer.numberOfTrailingZeros(flag);return net.minecraft.util.Mth.lerp(part,previous[i],animation[i]);}
 public void save(CompoundTag t){t.put("Multimedia",data().copy());terminals.save(t);modules.save(t);}
 public void load(CompoundTag t){if(t.contains("Multimedia",10))replace(t.getCompound("Multimedia"));terminals.load(t);modules.load(t);}
}
