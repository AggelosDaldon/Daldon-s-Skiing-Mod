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
 public static final boolean SHELTERS_ENABLED=false;
 public static boolean available(Feature feature){return SHELTERS_ENABLED||(feature!=Feature.ROOF_TENT&&feature!=Feature.CAMPER);}
 public boolean stored(Feature feature){return (data().getInt("Features")&(1<<feature.ordinal()))!=0;}
 public boolean installed(Feature feature){return available(feature)&&stored(feature);}
 public boolean setInstalled(Feature f,boolean present){if(car.level().isClientSide)return false;CompoundTag t=data().copy();int mask=t.getInt("Features");t.putInt("Features",present?mask|(1<<f.ordinal()):mask&~(1<<f.ordinal()));replace(t);return true;}
 /** Cabin power follows actual direct human occupants, not engine state,
  * pets, camper seats or a saved flag. The passenger list is synchronized by vanilla. */
 public int attachmentColor(Feature f){return data().contains("Dye"+f.ordinal())?data().getInt("Dye"+f.ordinal()):-1;}
 public int renderColor(Feature f,int vehicleColor){int c=attachmentColor(f);return c>=0&&c<16?c:vehicleColor;}
 public void setAttachmentColor(Feature f,int color){if(car.level().isClientSide||!Skiing.SHELTER_COLORS.containsKey(f))return;CompoundTag t=data().copy();t.putInt("Dye"+f.ordinal(),color>=0&&color<16?color:-1);replace(t);}
 public net.minecraft.world.item.ItemStack attachmentItem(Feature f){int c=attachmentColor(f);var map=Skiing.SHELTER_COLORS.get(f);return new net.minecraft.world.item.ItemStack(map!=null&&c>=0&&c<16?map.get(net.minecraft.world.item.DyeColor.byId(c)).get():Skiing.EXPEDITION_ATTACHMENTS.get(f).get());}
 public boolean displayPowered(){return !car.isRemoved()&&installed(Feature.DISPLAY)&&car.getPassengers().stream().anyMatch(e->e instanceof Player p&&p.isAlive()&&!p.isSpectator());}
 public Page page(){return Page.values()[Math.max(0,Math.min(Page.values().length-1,data().getInt("Page")))];}
 public Page displayedPage(){return autoReverse()&&installed(Feature.REAR_CAMERA)&&VehicleWorkshop.speed(car)<-.025f?Page.CAMERA:page();}
 public int theme(){return THEMES[Math.max(0,Math.min(THEMES.length-1,data().getInt("Theme")))];}
 public boolean autoReverse(){return !data().contains("AutoReverse")||data().getBoolean("AutoReverse");}
 public record MapView(double x,double z,double scale,boolean follow){}
 public MapView mapView(){CompoundTag t=data().getCompound("MapView");double scale=t.contains("Scale")?net.minecraft.util.Mth.clamp(t.getDouble("Scale"),.12,3):.65;boolean follow=!t.contains("Follow")||t.getBoolean("Follow")||!dimension().equals(t.getString("Dimension"));return new MapView(follow?car.getX():t.getDouble("X"),follow?car.getZ():t.getDouble("Z"),scale,follow);}
 private int lastMapUpdate=-100;
 public boolean updateMapView(ServerPlayer p,CompoundTag input){if(!mayUse(p)||!(p.containerMenu instanceof MultimediaMenu m)||m.state!=this||input==null||car.tickCount-lastMapUpdate<3)return false;double x=input.getDouble("X"),z=input.getDouble("Z"),scale=input.getDouble("Scale");if(!Double.isFinite(scale)||scale<.12||scale>3||!new RoutePlan.Point(x,z).valid())return false;lastMapUpdate=car.tickCount;CompoundTag t=data().copy(),view=new CompoundTag();view.putDouble("X",x);view.putDouble("Z",z);view.putDouble("Scale",scale);view.putBoolean("Follow",input.getBoolean("Follow"));view.putString("Dimension",dimension());t.put("MapView",view);replace(t);return true;}
 public int revision(){return data().getInt("Revision");}
 public String dimension(){return car.level().dimension().location().toString();}
 private ListTag cachedRouteTag;private List<RoutePlan> cachedRoutes=List.of();
 public List<RoutePlan> routes(){ListTag current=data().getList("Routes",10);if(current.equals(cachedRouteTag))return cachedRoutes;ArrayList<RoutePlan> r=new ArrayList<>();ListTag t=data().getList("Routes",10);for(int i=0;i<Math.min(t.size(),RoutePlan.MAX_ROUTES);i++){RoutePlan q=RoutePlan.read(t.getCompound(i));if(q!=null)r.add(q);}cachedRouteTag=current.copy();cachedRoutes=List.copyOf(r);return cachedRoutes;}
 public int activeIndex(){return data().contains("Active")?data().getInt("Active"):-1;}
 public RoutePlan active(){List<RoutePlan> plans=routes();int i=activeIndex();return i>=0&&i<plans.size()&&dimension().equals(plans.get(i).dimension())?plans.get(i):null;}
 public int reached(){return data().getInt("Reached");}
 public double routeProgress(){return data().contains("RouteProgress")?data().getDouble("RouteProgress"):Math.max(0,reached()-1);}
 public RoutePlan.Point position(){return new RoutePlan.Point(car.getX(),car.getZ());}
 public static final int TENT_DOOR=1,CAMPER_DOOR=2,CAMPER_STEPS=4,CAMPER_LADDER=8,LEFT_HATCH=16,RIGHT_HATCH=32,INTERIOR_LIGHT=64,EXTERIOR_LIGHT=128,HEATER=256;
 public boolean flag(int flag){return (data().getInt("ModuleFlags")&flag)!=0;}
 public boolean toggleFlag(int flag){if(car.level().isClientSide)return false;CompoundTag t=data().copy();boolean open=!flag(flag);t.putInt("ModuleFlags",t.getInt("ModuleFlags")^flag);replace(t);var sound=flag==CAMPER_DOOR?(open?net.minecraft.sounds.SoundEvents.IRON_DOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE):flag==TENT_DOOR?net.minecraft.sounds.SoundEvents.WOOL_PLACE:flag==CAMPER_STEPS||flag==CAMPER_LADDER?(open?net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE):net.minecraft.sounds.SoundEvents.LEVER_CLICK;sound(sound,.65f,open?1.12f:.88f);return true;}
 private void sound(net.minecraft.sounds.SoundEvent sound,float volume,float pitch){car.level().playSound(null,car.getX(),car.getY()+1.5,car.getZ(),sound,net.minecraft.sounds.SoundSource.BLOCKS,volume,pitch);}
 public net.minecraft.world.item.ItemStack rackItem(){return net.minecraft.world.item.ItemStack.of(data().getCompound("RackItem"));}
 public void setRackItem(net.minecraft.world.item.ItemStack stack){if(car.level().isClientSide)return;CompoundTag t=data().copy();t.put("RackItem",stack.save(new CompoundTag()));replace(t);}
 public boolean radioPlaying(){return !data().contains("RadioPlaying")||data().getBoolean("RadioPlaying");}
 public void setRadioPlaying(boolean playing){if(car.level().isClientSide)return;CompoundTag t=data().copy();t.putBoolean("RadioPlaying",playing);replace(t);}
 public void setRadioCount(int size,int index){if(car.level().isClientSide)return;CompoundTag t=data().copy();t.putInt("RadioCount",size);t.putInt("RadioIndex",index);replace(t);}
 public int camperDecal(){return Math.max(0,Math.min(6,data().getInt("CamperDecal")));}
 public void setStage(ModuleInventory.Compartment c,int stage){if(car.level().isClientSide||data().getInt("Stage"+c.ordinal())==stage)return;CompoundTag t=data().copy();t.putInt("Stage"+c.ordinal(),stage);replace(t);}
 public int stage(ModuleInventory.Compartment c){return data().getInt("Stage"+c.ordinal());}
 public boolean tentDeployed(){return installed(Feature.ROOF_TENT)&&data().getBoolean("TentDeployed");}
 public boolean toggleTent(ServerPlayer p){if(p==null||p.isSpectator()||p.level()!=car.level()||p.distanceToSqr(car)>32||!installed(Feature.ROOF_TENT)||Math.abs(VehicleWorkshop.speed(car))>.035)return false;if(tentDeployed()&&ModuleCollision.anyInside(car,true))return false;CompoundTag t=data().copy();t.putBoolean("TentDeployed",!tentDeployed());t.putInt("TentPress",data().getInt("TentPress")+1);replace(t);sound(Skiing.PICKUP_SWITCH.get(),.7f,1);sound(net.minecraft.sounds.SoundEvents.WOOL_PLACE,.9f,.65f);sound(tentDeployed()?net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_OPEN:net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,.55f,.83f);return true;}
 public boolean mayUse(Player p){return p!=null&&!car.isRemoved()&&p.level()==car.level()&&!p.isSpectator()&&p.getVehicle()==car&&installed(Feature.DISPLAY);}
 public void open(ServerPlayer p){if(mayUse(p)){sound(Skiing.PICKUP_SWITCH.get(),.4f,1.3f);NetworkHooks.openScreen(p,new SimpleMenuProvider((id,inv,user)->new MultimediaMenu(id,inv,this),Component.literal("Expedition Multimedia")),b->b.writeVarInt(car.getId()));}}
 /** Commands, never accept client feature flags or arbitrary NBT replacing server state. */
 public boolean command(ServerPlayer p,int rev,int op,int value,RoutePlan plan){
  if(!mayUse(p)||!(p.containerMenu instanceof MultimediaMenu menu)||menu.state!=this||((op==4||op==5||op==8)&&rev!=revision()))return false;
  CompoundTag t=data().copy();List<RoutePlan> r=new ArrayList<>(routes());switch(op){
   case 0->{if(value<0||value>=Page.values().length)return false;Page wanted=Page.values()[value];if(wanted==Page.WEATHER&&!installed(Feature.ANTENNA))return false;t.putInt("Page",value);}
   case 1->{if(value<0||value>=THEMES.length)return false;t.putInt("Theme",value);}
   case 2->t.putBoolean("AutoReverse",value!=0);
   case 3->{if(plan==null||!plan.valid()||!dimension().equals(plan.dimension())||r.size()>=RoutePlan.MAX_ROUTES)return false;if(r.contains(plan))return true;r.add(plan);writeRoutes(t,r);t.putInt("Active",r.size()-1);t.putInt("Reached",0);t.putDouble("RouteProgress",0);}
   case 4->{if(value<-1||value>=r.size()||value>=0&&!dimension().equals(r.get(value).dimension()))return false;t.putInt("Active",value);t.putInt("Reached",0);t.putDouble("RouteProgress",0);}
   case 9->{return VehicleCabin.of(car).changeDisc(value<0?-1:1);}
   case 10->{return VehicleCabin.of(car).playback(value!=0);}
   case 11->{return VehicleCabin.of(car).ejectDisc(p);}
   case 8->{if(value<0||value>=r.size()||plan==null||!plan.valid())return false;RoutePlan old=r.get(value);r.set(value,new RoutePlan(plan.name(),old.dimension(),old.points()));writeRoutes(t,r);}
   case 6->{if(value<0||value>6||!installed(Feature.CAMPER))return false;t.putInt("CamperDecal",value);}
   case 5->{if(value<0||value>=r.size())return false;r.remove(value);int active=activeIndex();if(active==value){active=-1;t.putInt("Reached",0);t.putDouble("RouteProgress",0);}else if(active>value)active--;t.putInt("Active",active);writeRoutes(t,r);}
   default->{return false;}
  }t.putInt("Revision",revision()+1);replace(t);sound(Skiing.PICKUP_SWITCH.get(),.28f,1.5f);return true;
 }
 private static void writeRoutes(CompoundTag t,List<RoutePlan> routes){ListTag list=new ListTag();for(RoutePlan r:routes)list.add(r.save());t.put("Routes",list);}
 public java.util.Map<Player,net.minecraft.world.phys.Vec3> collectWalking(){java.util.Map<Player,net.minecraft.world.phys.Vec3> walk=new java.util.HashMap<>();if(!installed(Feature.CAMPER))return walk;
  for(Player p:car.level().getEntitiesOfClass(Player.class,car.getBoundingBox().inflate(4),q->!q.isPassenger()&&!q.isSpectator()&&!q.getAbilities().flying&&!q.isSleeping())){if(car.level().isClientSide&&!p.isLocalPlayer())continue;if(ModuleCollision.inside(car,p,false))walk.put(p,ModuleCollision.local(car,p.position()));}return walk;}
 public void carryWalking(java.util.Map<Player,net.minecraft.world.phys.Vec3> walk){for(var entry:walk.entrySet()){Player p=entry.getKey();var at=ModuleCollision.world(car,entry.getValue());var delta=at.subtract(p.position());if(delta.lengthSqr()>1e-9&&delta.lengthSqr()<16&&!car.level().getBlockCollisions(p,p.getBoundingBox().move(delta)).iterator().hasNext()){p.setPos(at.x,at.y,at.z);if(p instanceof ServerPlayer server&&server.connection!=null)server.connection.resetPosition();}p.fallDistance=0;}}
 private int lastWarn=-100,warnTicks,lastWarnSerial;public void warnDrive(){if(car.level().isClientSide||car.tickCount-lastWarn<18)return;lastWarn=car.tickCount;CompoundTag t=data().copy();t.putInt("WarningSerial",data().getInt("WarningSerial")+1);replace(t);sound(Skiing.TENT_WARNING.get(),.65f,1f);}
 public boolean warningFlash(){return warnTicks>0&&(warnTicks/3)%2==0;}
 public void tick(){if(car.level().isClientSide){animate();return;}if(Math.abs(VehicleWorkshop.speed(car))>.05){int flags=data().getInt("ModuleFlags"),closed=flags&~(CAMPER_DOOR|CAMPER_STEPS|CAMPER_LADDER|LEFT_HATCH|RIGHT_HATCH);if(closed!=flags){CompoundTag t=data().copy();t.putInt("ModuleFlags",closed);replace(t);}}if(car.tickCount%5!=0)return;RoutePlan p=active();if(p==null)return;int n=p.advance(position(),reached());double progress=p.progress(position(),n,routeProgress());if(n!=reached()||Math.abs(progress-routeProgress())>.003){CompoundTag t=data().copy();t.putInt("Reached",n);t.putDouble("RouteProgress",progress);replace(t);}}
 private final float[] animation=new float[9],previous=new float[9];private float tentVisual,prevTent,press,prevPress;private int lastPress;private boolean visualInit;
 private void animate(){if(lastWarnSerial!=data().getInt("WarningSerial")){lastWarnSerial=data().getInt("WarningSerial");warnTicks=20;}else if(warnTicks>0)warnTicks--;if(!visualInit){tentVisual=prevTent=tentDeployed()?1:0;lastPress=data().getInt("TentPress");visualInit=true;}prevTent=tentVisual;tentVisual=net.minecraft.util.Mth.approach(tentVisual,tentDeployed()?1:0,.055f);prevPress=press;if(lastPress!=data().getInt("TentPress")){lastPress=data().getInt("TentPress");press=1;}else press=net.minecraft.util.Mth.approach(press,0,.24f);for(int i=0;i<animation.length;i++){previous[i]=animation[i];animation[i]=net.minecraft.util.Mth.approach(animation[i],flag(1<<i)?1:0,.14f);}}
 public float tentVisual(float part){return visualInit?net.minecraft.util.Mth.lerp(part,prevTent,tentVisual):tentDeployed()?1:0;}
 public float buttonPress(float part){return net.minecraft.util.Mth.lerp(part,prevPress,press);}
 public float opening(int flag,float part){int i=Integer.numberOfTrailingZeros(flag);return net.minecraft.util.Mth.lerp(part,previous[i],animation[i]);}
 public void save(CompoundTag t){t.put("Multimedia",data().copy());terminals.save(t);modules.save(t);}
 public void load(CompoundTag t){if(t.contains("Multimedia",10))replace(t.getCompound("Multimedia"));terminals.load(t);modules.load(t);}
}
