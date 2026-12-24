package com.daldon.skiing;
import net.minecraft.world.item.*;
import net.minecraftforge.fml.ModList;
import java.lang.reflect.Method;

/** Disc support through vanilla's record type and Etched's optional public API.
 * No music files or downloader are included in Skiing. */
public final class VehicleRadio {
 private static Method etchedPlayable,etchedMusic;
 private static boolean checked;
 private static void init(){
  if(checked)return;checked=true;if(!ModList.get().isLoaded("etched"))return;
  try{var type=Class.forName("gg.moonflower.etched.api.record.PlayableRecord");etchedPlayable=type.getMethod("isPlayableRecord",ItemStack.class);etchedMusic=type.getMethod("getStackMusic",ItemStack.class);}
  catch(ReflectiveOperationException|LinkageError|SecurityException ignored){}
 }
 public static boolean etched(ItemStack stack){
  init();if(etchedPlayable==null||stack.isEmpty())return false;
  try{return Boolean.TRUE.equals(etchedPlayable.invoke(null,stack));}
  catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){return false;}
 }
 public record LocalTrack(net.minecraft.resources.ResourceLocation sound,String title){}
 public static java.util.List<LocalTrack> localTracks(ItemStack stack){if(!etched(stack)||etchedMusic==null)return java.util.List.of();java.util.List<LocalTrack> result=new java.util.ArrayList<>();try{Object music=etchedMusic.invoke(null,stack);if(music instanceof java.util.Optional<?> opt&&opt.isPresent()&&opt.get() instanceof Object[] tracks)for(Object track:tracks){if(result.size()>=32)break;Class<?> type=track.getClass();String url=String.valueOf(type.getMethod("url").invoke(track));if(!Boolean.TRUE.equals(type.getMethod("isLocalSound",String.class).invoke(null,url)))continue;var id=net.minecraft.resources.ResourceLocation.tryParse(url);if(id==null)continue;Object display=type.getMethod("getDisplayName").invoke(track);result.add(new LocalTrack(id,display instanceof net.minecraft.network.chat.Component c?c.getString():String.valueOf(display)));}}catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){}return java.util.List.copyOf(result);}
 public static boolean isDisc(ItemStack stack){return !stack.isEmpty()&&(stack.getItem() instanceof RecordItem||etched(stack));}
}
