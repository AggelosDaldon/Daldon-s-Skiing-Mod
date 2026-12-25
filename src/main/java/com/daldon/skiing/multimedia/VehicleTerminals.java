package com.daldon.skiing.multimedia;

import java.lang.reflect.*;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.ModList;

/** Server-private endpoints, linked with the original Storage connector; no copying inventories or bypassing PINs. */
public final class VehicleTerminals {
 public enum Slot { ROOF_TENT,CAMPER }
 private final Entity car;private CompoundTag links=new CompoundTag();private static boolean checked;private static Method capture,open,connector;
 public VehicleTerminals(Entity car){this.car=car;}
 private static void init(){if(checked)return;checked=true;if(!ModList.get().isLoaded("daldon_storage"))return;try{Class<?> api=Class.forName("gr.daldon.storage.VehicleTerminalAPI");capture=api.getMethod("capture",ServerPlayer.class,ItemStack.class);open=api.getMethod("open",ServerPlayer.class,CompoundTag.class,Predicate.class);connector=api.getMethod("isConnector",ItemStack.class);}catch(ReflectiveOperationException|LinkageError e){capture=open=connector=null;}}
 public void interact(ServerPlayer player,Slot slot,Predicate<ServerPlayer> access){
  if(car.level().isClientSide||car.isRemoved()||!access.test(player)||player.isSpectator())return;init();if(capture==null||open==null||connector==null){message(player,"Storage terminal requires Daldon Storage 0.7.1 or later with VehicleTerminalAPI.");return;}
  String key=slot.name();CompoundTag stored=links.getCompound(key);try{
   ItemStack held=Boolean.TRUE.equals(connector.invoke(null,player.getMainHandItem()))?player.getMainHandItem():player.getOffhandItem();if(Boolean.TRUE.equals(connector.invoke(null,held))){if(!player.mayBuild()||stored.hasUUID("Owner")&&!stored.getUUID("Owner").equals(player.getUUID())){message(player,"Only the terminal owner can reconnect it.");return;}Object signal=capture.invoke(null,player,held);if(!(signal instanceof CompoundTag tag)){message(player,"First capture the storage vault signal with your own connector, then click this terminal.");return;}CompoundTag next=new CompoundTag();next.putUUID("Owner",player.getUUID());next.put("Signal",tag.copy());links.put(key,next);message(player,"Storage terminal connected.");return;}
   if(!stored.contains("Signal",10)){message(player,"Link a Storage connector first.");return;}
   CompoundTag original=stored.copy();Predicate<ServerPlayer> guard=p->!car.isRemoved()&&p.level()==car.level()&&links.getCompound(key).equals(original)&&access.test(p);
   if(!Boolean.TRUE.equals(open.invoke(null,player,stored.getCompound("Signal").copy(),guard)))message(player,"No storage signal.");
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){message(player,"Storage bridge unavailable.");}
 }
 private static void message(ServerPlayer p,String s){p.displayClientMessage(Component.literal(s),true);}
 public void unlink(Slot slot){if(!car.level().isClientSide)links.remove(slot.name());}
 public void save(CompoundTag t){t.put("VehicleTerminals",links.copy());}
 public void load(CompoundTag t){links=t.getCompound("VehicleTerminals").copy();}
}
