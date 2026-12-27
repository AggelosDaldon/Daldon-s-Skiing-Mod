package com.daldon.skiing.client;

import com.daldon.skiing.*;
import com.daldon.skiing.client.model.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class SnowmobileClient {
    public static final net.minecraft.client.KeyMapping ALPINE_DRIFT=new net.minecraft.client.KeyMapping("key.daldonsskiing.drift",org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT,"key.categories.daldonsskiing");
    public static final net.minecraft.client.KeyMapping TOW=new net.minecraft.client.KeyMapping("key.daldonsskiing.tow",org.lwjgl.glfw.GLFW.GLFW_KEY_R,"key.categories.daldonsskiing");
    private static int previous=-1, lastVehicle=-1, ticks;
    private static boolean cockpitHeld;
    private static Entity cameraTruck;private static float cameraTruckYaw;
    private static ClientLevel lastLevel;
    private static final Map<Integer,EngineSound> SOUNDS=new HashMap<>(), REVS=new HashMap<>();
    private static final Map<Integer,Vec3> TRAIL_POS=new HashMap<>();
    @Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration{
        @SubscribeEvent public static void keys(net.minecraftforge.client.event.RegisterKeyMappingsEvent e){e.register(ALPINE_DRIFT);e.register(TOW);}
        @SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e){
            e.registerLayerDefinition(BlackSnowmobileModel.LAYER,BlackSnowmobileModel::createBodyLayer);
            e.registerLayerDefinition(WideSnowplowAttachmentModel.LAYER,WideSnowplowAttachmentModel::createBodyLayer);
            e.registerLayerDefinition(WarningBeaconAttachmentModel.LAYER,WarningBeaconAttachmentModel::createBodyLayer);
            e.registerLayerDefinition(CargoSledAttachmentModel.LAYER,CargoSledAttachmentModel::createBodyLayer);
        }
        @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
            e.registerEntityRenderer(Skiing.FROSTLINE_ENTITY.get(),FrostlineRenderer::new);
            e.registerEntityRenderer(Skiing.VINTAGE_ENTITY.get(),VintageRenderer::new);
            e.registerEntityRenderer(Skiing.PICKUP_ENTITY.get(),PickupRenderer::new);
            e.registerEntityRenderer(Skiing.SNOWMOBILE_ENTITY.get(),SnowmobileRenderer::new);
            e.registerEntityRenderer(Skiing.ALPINE.get(),AlpineRenderer::new);
            e.registerEntityRenderer(Skiing.TRAILER.get(),TrailerRenderer::new);e.registerEntityRenderer(Skiing.SHELTER_PASSENGER.get(),ShelterPassengerRenderer::new);
        }
    }
    @SubscribeEvent public static void attachmentClick(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event){
        if(!event.isUseItem()||event.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND)return;
        var mc=Minecraft.getInstance();if(mc.player==null||mc.screen!=null)return;
        var hit=SnowmobilePicking.select(mc.player);var pickup=PickupPicking.select(mc.player);var vintage=VintagePicking.select(mc.player);
        if(mc.player.getMainHandItem().is(Skiing.LIVERY_TOOL.get())&&!mc.player.isPassenger()){
         Entity target=null;
        if(vintage!=null&&(pickup==null||vintage.distance()<pickup.distance()))target=vintage.entity();
         else if(pickup!=null)target=pickup.entity();
         else if(mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult result&&(result.getEntity() instanceof PickupEntity||result.getEntity() instanceof VintageEntity))target=result.getEntity();
         if(target!=null){event.setCanceled(true);event.setSwingHand(false);if(!cockpitHeld){cockpitHeld=true;LiveryScreen.open(target);}return;}
        }
         var module=com.daldon.skiing.multimedia.ModulePicking.select(mc.player);
         var frost=FrostlinePicking.select(mc.player);
         if(frost!=null&&(mc.player.getVehicle()==frost.entity()||(hit==null||frost.distance()<hit.distance())&&(pickup==null||frost.distance()<pickup.distance())&&(vintage==null||frost.distance()<vintage.distance())&&(module==null||frost.distance()<module.distance()))){event.setCanceled(true);event.setSwingHand(true);if(!cockpitHeld){cockpitHeld=true;SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.FrostlineAction(frost.entity().getId(),frost.part()));}return;}
         if(mc.player.getVehicle() instanceof FrostlineEntity)return;
        if(module!=null&&(com.daldon.skiing.multimedia.ModulePicking.sheltered(mc.player,module.car(),true)||com.daldon.skiing.multimedia.ModulePicking.sheltered(mc.player,module.car(),false)||(hit==null||module.distance()<hit.distance())&&(pickup==null||module.distance()<=pickup.distance()+.15)&&(vintage==null||module.distance()<=vintage.distance()+.15))){
         event.setCanceled(true);event.setSwingHand(true);if(!cockpitHeld){cockpitHeld=true;SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.ModuleAction(module.car().getId(),module.part()));}return;
        }
        if(vintage!=null&&(mc.player.getVehicle()==vintage.entity()||(hit==null||vintage.distance()<hit.distance())&&(pickup==null||vintage.distance()<pickup.distance()))){
         event.setCanceled(true);event.setSwingHand(true);if(cockpitHeld)return;cockpitHeld=true;
         SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.VintageAction(vintage.entity().getId(),vintage.part()));return;
        }
        if(mc.player.getVehicle() instanceof VintageEntity)return;
        if(pickup!=null&&(mc.player.getVehicle()==pickup.entity()||hit==null||pickup.distance()<hit.distance())){
         event.setCanceled(true);event.setSwingHand(true);
         if(cockpitHeld)return;cockpitHeld=true;
         SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.PickupAction(pickup.entity().getId(),pickup.part()));return;
        }
        if(hit==null)return;
        event.setCanceled(true);event.setSwingHand(true);
        SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.PartAction(hit.entity().getId(),hit.part()));
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        if(!mc.options.keyUse.isDown()||mc.player==null)cockpitHeld=false;
        if(mc.level!=lastLevel){
            for(var s:SOUNDS.values())mc.getSoundManager().stop(s);
            for(var s:REVS.values())mc.getSoundManager().stop(s);
            SOUNDS.clear();REVS.clear();TRAIL_POS.clear();lastLevel=mc.level;previous=-1;lastVehicle=-1;
        }
        if(mc.player==null||mc.level==null){cameraTruck=null;return;}
        if(mc.player.getVehicle() instanceof FrostlineEntity||mc.player.getVehicle() instanceof PickupEntity||mc.player.getVehicle() instanceof VintageEntity||mc.player.getVehicle() instanceof SnowmobileEntity||mc.player.getVehicle() instanceof AlpineEntity){
           Entity truck=mc.player.getVehicle();
           float yaw=truck.getYRot();
           if(cameraTruck==truck&&ClientOptions.PICKUP_FOLLOW_CAMERA.get()){
             var mode=ClientOptions.CAMERA.get();
             boolean cameraSteering=(truck instanceof FrostlineEntity fe?fe.driver()==mc.player:truck instanceof PickupEntity pe?pe.driver()==mc.player:truck instanceof VintageEntity ve?ve.driver()==mc.player:truck instanceof SnowmobileEntity sm?sm.driver()==mc.player:truck.getFirstPassenger()==mc.player)&&(mode==ClientOptions.Steering.ALWAYS||mode==ClientOptions.Steering.HOLD_CTRL&&net.minecraft.client.gui.screens.Screen.hasControlDown());
             if(!cameraSteering){
               float delta=PickupRules.cameraYawDelta(cameraTruckYaw,yaw);
               if(Math.abs(delta)<45f){mc.player.setYRot(mc.player.getYRot()+delta);mc.player.setYHeadRot(mc.player.getYHeadRot()+delta);}
             }
           }
           cameraTruck=truck;cameraTruckYaw=yaw;
        }else cameraTruck=null;
        while(TOW.consumeClick()){if(mc.screen==null&&mc.player.getVehicle() instanceof SnowmobileEntity sled&&sled.driver()==mc.player)SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.TowAction());}
        if(mc.player.getVehicle() instanceof SnowmobileEntity || mc.player.getVehicle() instanceof AlpineEntity || mc.player.getVehicle() instanceof FrostlineEntity || mc.player.getVehicle() instanceof PickupEntity || mc.player.getVehicle() instanceof VintageEntity || mc.player.getVehicle() instanceof com.daldon.skiing.multimedia.ShelterPassenger){
            Entity e=mc.player.getVehicle();
            int keys=0;
            if(mc.screen==null){
                if(mc.options.keyUp.isDown())keys|=1;
                if(mc.options.keyDown.isDown())keys|=2;
                if(mc.options.keyLeft.isDown())keys|=4;
                if(mc.options.keyRight.isDown())keys|=8;
                var mode=ClientOptions.CAMERA.get();
                boolean ctrl=net.minecraft.client.gui.screens.Screen.hasControlDown();
                if(!(e instanceof com.daldon.skiing.multimedia.ShelterPassenger)&&(mode==ClientOptions.Steering.ALWAYS||mode==ClientOptions.Steering.HOLD_CTRL&&ctrl)){
                    keys&=~12;float delta=net.minecraft.util.Mth.wrapDegrees(mc.player.getYRot()-e.getYRot());
                    if(delta>3.5f)keys|=8;else if(delta<-3.5f)keys|=4;
                }
                if(e instanceof AlpineEntity){if(mc.options.keyJump.isDown())keys|=32;if(ALPINE_DRIFT.isDown())keys|=16;}else if(mc.options.keyJump.isDown())keys|=16;if(e instanceof com.daldon.skiing.multimedia.ShelterPassenger&&mc.options.keySprint.isDown())keys|=32;
            }
            if(keys!=previous||lastVehicle!=e.getId()||++ticks%5==0){
                SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.Input(keys));
                previous=keys;lastVehicle=e.getId();
            }
        }else{previous=-1;lastVehicle=-1;}
        SOUNDS.entrySet().removeIf(x->x.getValue().isStopped());
        REVS.entrySet().removeIf(x->x.getValue().isStopped());
        Set<Integer> seen=new HashSet<>();
        for(Entity entity:mc.level.entitiesForRendering()){
            if(entity instanceof SnowmobileEntity e){
                seen.add(e.getId());
                if(e.engine()&&!SOUNDS.containsKey(e.getId())){
                    EngineSound sound=new EngineSound(e,false);SOUNDS.put(e.getId(),sound);mc.getSoundManager().play(sound);
                }
                if(e.engine()&&!REVS.containsKey(e.getId())){
                    EngineSound sound=new EngineSound(e,true);REVS.put(e.getId(),sound);mc.getSoundManager().play(sound);
                }
                Vec3 now=e.position(),old=TRAIL_POS.put(e.getId(),now);
                if(mc.player.distanceToSqr(e)<48*48) snowTrail(mc.level,e,old==null?now:old,now);
            }
        }
        TRAIL_POS.keySet().retainAll(seen);
    }
    private static void snowTrail(ClientLevel level,SnowmobileEntity e,Vec3 previous,Vec3 now){
        float speed=Math.abs(e.speed());
        if(speed<0.035F||e.isInWater())return;
        if(previous.distanceToSqr(now)>4)previous=now;
        double yaw=Math.toRadians(e.getYRot());
        double rearX=Math.sin(yaw),rearZ=-Math.cos(yaw);
        double sideX=Math.cos(yaw),sideZ=Math.sin(yaw);
        int count=Math.min(14,3+(int)(speed*11)+(e.drifting()?4:0));
        var random=level.random;
        for(int i=0;i<count;i++){
            Vec3 pos=previous.lerp(now,(i+random.nextDouble())/count);
            double spread=(random.nextDouble()-0.5)*1.17;
            double rear=1.18+random.nextDouble()*0.28;
            double x=pos.x+rearX*rear+sideX*spread;
            double z=pos.z+rearZ*rear+sideZ*spread;
            if(!e.snowAt(x,pos.y,z)&&!e.snowAt(pos.x,pos.y,pos.z))continue;
            double scatter=(random.nextDouble()-0.5)*(e.drifting()?0.30:0.15);
            double push=0.035+speed*0.22+random.nextDouble()*0.045;
            double vx=rearX*push+sideX*scatter;
            double vz=rearZ*push+sideZ*scatter;
            double vy=0.035+random.nextDouble()*(0.07+speed*0.17);
            level.addParticle(ParticleTypes.SNOWFLAKE,x,pos.y+0.12,z,vx,vy,vz);
            if(i%3==0)level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.SNOW_BLOCK.defaultBlockState()),x,pos.y+0.06,z,vx*0.55,vy*0.65,vz*0.55);
            if(i%4==0&&e.drifting()&&e.driftCharge()>=35){
                org.joml.Vector3f color=e.driftCharge()>=115?new org.joml.Vector3f(0.82F,0.30F,0.97F):
                    e.driftCharge()>=70?new org.joml.Vector3f(1F,0.60F,0.17F):new org.joml.Vector3f(0.35F,0.82F,1F);
                level.addParticle(new net.minecraft.core.particles.DustParticleOptions(color,0.65F),x,pos.y+0.18,z,0,0,0);
            }
            if(i%4==0&&e.boosting())level.addParticle(ParticleTypes.CLOUD,x,pos.y+0.15,z,vx*0.8,vy*0.4,vz*0.8);
        }
    }
    private static final class EngineSound extends AbstractTickableSoundInstance{
        private final SnowmobileEntity vehicle;
        private final boolean rev;
        private float rpm, previousSpeed;
        EngineSound(SnowmobileEntity e,boolean rev){
            super((rev?Skiing.SNOWMOBILE_ENGINE_REV:Skiing.SNOWMOBILE_ENGINE).get(),SoundSource.NEUTRAL,RandomSource.create());
            vehicle=e;this.rev=rev;looping=true;delay=0;volume=rev?0.015F:0.38F;pitch=rev?0.75F:0.92F;
            x=e.getX();y=e.getY();z=e.getZ();
        }
        @Override public void tick(){
            if(vehicle.isRemoved()||!vehicle.engine()){stop();return;}
            x=vehicle.getX();y=vehicle.getY();z=vehicle.getZ();
            float speed=Math.abs(vehicle.speed());
            float load=Math.max(0,Math.min(1,(speed-previousSpeed)*8F));previousSpeed=speed;
            float target=Math.min(1,speed/1.45F+load*0.28F+(vehicle.boosting()?0.12F:0));
            rpm+=(target-rpm)*0.23F;
            float mix=Math.max(0,Math.min(1,(rpm-0.12F)/0.70F));
            pitch=rev?0.76F+rpm*0.42F:0.90F+rpm*0.80F;
            volume=rev?0.015F+mix*0.68F:0.43F*(1F-mix)+0.04F;
        }
    }
}


