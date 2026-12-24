package com.daldon.skiing.client;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.fml.ModList;
import java.lang.reflect.Field;

/** Optional client-side compatibility with Daldon's Winter Season 0.3.42.
 * No hard dependency, no weather particles required, no polling of the server. */
final class VehicleSnowWeather {
 private static Field weather;
 private static boolean checked;
 private static String customWeather(){
  if(!checked){
   checked=true;
   if(ModList.get().isLoaded("daldonweather")){
    try{weather=Class.forName("com.daldon.winterphenomena.ClientWeatherState").getField("weather");}
    catch(ReflectiveOperationException|LinkageError|SecurityException ignored){}
   }
  }
  if(weather!=null)try{
   Object value=weather.get(null);
   if(value instanceof Enum<?> kind)return kind.name();
  }catch(ReflectiveOperationException|LinkageError|SecurityException ignored){weather=null;}
  return "";
 }
 static boolean snowing(Entity truck){
  var level=truck.level();
  BlockPos roof=truck.blockPosition().above(3);
  if(!level.canSeeSky(roof))return false;
  String kind=customWeather();
  if(switch(kind){case "SNOW","LIGHT_SNOW","EARLY_SNOW","BLIZZARD","HEAVY_BLIZZARD","LETHAL_BLIZZARD"->true;default->false;})return true;
  return level.isRaining()&&level.getBiome(roof).value().getPrecipitationAt(roof)==Biome.Precipitation.SNOW;
 }
}
