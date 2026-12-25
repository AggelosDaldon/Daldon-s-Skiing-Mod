package com.daldon.skiing.client.multimedia;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.fml.ModList;
import java.lang.reflect.*;
/** Reuse the installed Winter Season's own forecast layout and synchronized values, no invented forecast. */
final class WeatherPanel {
 private static boolean checked;private static Class<?> canvas,state,temperature,season,kind;private static Method render,localTemp,baseTemp;
 private static void init(){if(checked)return;checked=true;if(!ModList.get().isLoaded("daldonweather"))return;try{
  String base="com.daldon.winterphenomena.";canvas=Class.forName(base+"ForecastLayout$Canvas");state=Class.forName(base+"ClientWeatherState");temperature=Class.forName(base+"WeatherTemperature");season=Class.forName(base+"Season");kind=Class.forName(base+"WeatherKind");
  render=Class.forName(base+"ForecastLayout").getMethod("render",canvas,int.class,long.class,long.class,boolean.class,boolean.class,boolean.class,int.class,int.class);
  baseTemp=temperature.getMethod("celsius",season,kind);localTemp=temperature.getMethod("localCelsius",net.minecraft.world.level.Level.class,net.minecraft.core.BlockPos.class,season,kind);
 }catch(ReflectiveOperationException|LinkageError e){render=null;}}
 private static int recolor(int c,int theme){int r=c>>16&255,g=c>>8&255,b=c&255;if(r>g*1.35&&r>b*1.35)return c;float f=(r+g+b)/765f;return 0xff000000|((int)((theme>>16&255)*(1-f)+236*f)<<16)|((int)((theme>>8&255)*(1-f)+242*f)<<8)|(int)((theme&255)*(1-f)+240*f);}
 static void draw(GuiGraphics g,Entity car,int x,int y,int w,int h,int theme){var mc=Minecraft.getInstance();var f=mc.font;init();if(render!=null){try{
   Object s=state.getField("season").get(null),k=state.getField("weather").get(null);int temp=(int)localTemp.invoke(null,car.level(),car.blockPosition(),s,k);
   // The native forecast canvas is pixel-based. Fit it to our shared screen region.
   java.util.List<Object[]> commands=new java.util.ArrayList<>();int[] bounds={1,1}; Object surface=Proxy.newProxyInstance(canvas.getClassLoader(),new Class<?>[]{canvas},(p,m,a)->{switch(m.getName()){case "rect"->{commands.add(a.clone());bounds[0]=Math.max(bounds[0],(int)a[2]);bounds[1]=Math.max(bounds[1],(int)a[3]);}case "text"->{commands.add(a.clone());bounds[0]=Math.max(bounds[0],(int)a[1]+f.width((String)a[0]));bounds[1]=Math.max(bounds[1],(int)a[2]+f.lineHeight);}case "width"->{return f.width((String)a[0]);}default->{}}return null;});
   int offset=temp-(int)baseTemp.invoke(null,s,k);render.invoke(null,surface,0,car.level().getDayTime(),car.level().getGameTime(),true,false,true,temp,offset);float scale=Math.min(w/(float)bounds[0],h/(float)bounds[1]);
   DashboardTexture.clip(g,x,y,x+w,y+h);g.pose().pushPose();try{g.pose().translate(x+(w-bounds[0]*scale)/2,y+(h-bounds[1]*scale)/2,0);g.pose().scale(scale,scale,1);for(Object[] a:commands){if(a.length==5)g.fill((int)a[0],(int)a[1],(int)a[2],(int)a[3],recolor((int)a[4],theme));else if(a.length==4)g.drawString(f,(String)a[0],(int)a[1],(int)a[2],recolor((int)a[3],theme),false);}}finally{g.pose().popPose();DashboardTexture.unclip(g);}return;
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){render=null;}}
  boolean rain=car.level().isRaining(),thunder=car.level().isThundering();boolean snow=rain&&car.level().getBiome(car.blockPosition()).value().getPrecipitationAt(car.blockPosition())==net.minecraft.world.level.biome.Biome.Precipitation.SNOW;
  g.drawString(f,"CURRENT CONDITIONS",x+10,y+12,0xffa4b9b6,false);g.drawString(f,thunder?"Thunderstorm":snow?"Snow":rain?"Rain":"Clear",x+10,y+35,0xffffffff,false);g.fill(x+8,y+58,x+w-8,y+59,0xff536763);
  g.drawString(f,"FORECAST",x+10,y+72,0xffa4b9b6,false);g.drawString(f,"Unavailable without Winter Season data",x+10,y+89,0xffd5e0dc,false);
 }
}
