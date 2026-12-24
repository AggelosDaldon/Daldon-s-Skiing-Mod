package com.daldon.skiing;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.ModList;
import java.lang.reflect.Method;

/** Disc support through vanilla's record type and Etched's optional public API.
 * No music files or downloader are included in Skiing. */
public final class VehicleRadio {
 private static Method etchedPlayable;
 private static boolean checked;
 private static void init(){
  if(checked)return;checked=true;if(!ModList.get().isLoaded("etched"))return;
  try{etchedPlayable=Class.forName("gg.moonflower.etched.api.record.PlayableRecord").getMethod("isPlayableRecord",ItemStack.class);}
  catch(ReflectiveOperationException|LinkageError|SecurityException ignored){}
 }
 public static boolean etched(ItemStack stack){
  init();if(etchedPlayable==null||stack.isEmpty())return false;
  try{return Boolean.TRUE.equals(etchedPlayable.invoke(null,stack));}
  catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){return false;}
 }
 public static boolean isDisc(ItemStack stack){return !stack.isEmpty()&&(stack.getItem() instanceof RecordItem||etched(stack));}
}
