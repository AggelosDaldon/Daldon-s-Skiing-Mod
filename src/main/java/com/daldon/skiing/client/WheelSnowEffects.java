package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
/** Snow is sampled at each real wheel contact; no particles on asphalt or ice. Client-only and distance-limited. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT)
public final class WheelSnowEffects {
 private static final net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> SEASONAL=TagKey.create(Registries.BLOCK,new ResourceLocation(Skiing.ID,"snowmobile_snow"));
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;var level=mc.level;if((level.getGameTime()&1)==0)return;
  for(Entity e:level.getEntities(mc.player,mc.player.getBoundingBox().inflate(30),v->v instanceof FrostlineEntity||v instanceof PickupEntity||v instanceof VintageEntity||v instanceof SnowTrailer t&&t.car())){
   Vec3 delta=e.position().subtract(e.getPosition(0));double speed=delta.horizontalDistance();if(speed<.035||speed>2.65)continue;Vec3 trail=new Vec3(delta.x,0,delta.z).normalize().scale(-Math.min(.24,speed*.3));
   double width=e instanceof FrostlineEntity?FrostlineGeometry.WHEEL_X:e instanceof SnowTrailer t?t.carrier()?.956:.90:e instanceof PickupEntity?.9:.85;double[] axles=e instanceof FrostlineEntity?FrostlineGeometry.WHEEL_Z:e instanceof SnowTrailer t?t.carrier()?new double[]{-.52,.52}:new double[]{0}:e instanceof PickupEntity?new double[]{-1.04,1.08}:new double[]{-1.03,1.0};
   for(double z:axles)for(int side:new int[]{-1,1}){Vec3 pos=e.position().add(new Vec3(width*side,.11,z).yRot((float)-Math.toRadians(e.getYRot())));BlockPos foot=BlockPos.containing(pos.x,pos.y-.18,pos.z);var state=level.getBlockState(foot);if(!snow(state)){state=level.getBlockState(BlockPos.containing(pos));if(!snow(state))continue;}
    int count=speed>.30?2:1;for(int j=0;j<count;j++){double x=pos.x+(level.random.nextDouble()-.5)*.24,zz=pos.z+(level.random.nextDouble()-.5)*.24;level.addParticle(ParticleTypes.SNOWFLAKE,x,pos.y,zz,trail.x,.04+speed*.16,trail.z);if(speed>.28&&j==0)level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.SNOW_BLOCK.defaultBlockState()),x,pos.y,zz,trail.x*.65,.05,trail.z*.65);}}
  }
 }
 private static boolean snow(net.minecraft.world.level.block.state.BlockState s){return s.getBlock() instanceof SnowLayerBlock||s.is(Blocks.SNOW_BLOCK)||s.is(Blocks.POWDER_SNOW)||s.is(SEASONAL);}
 private WheelSnowEffects(){}
}
