package com.daldon.skiing.client;
import com.daldon.skiing.Skiing;
import com.daldon.skiing.SnowmobileEntity;
import com.daldon.skiing.AlpineEntity;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.IdentityHashMap;
import java.util.Map;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class SnowmobileRiderClient {
    private static final Map<Player,float[]> SAVED=new IdentityHashMap<>();
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void pre(RenderPlayerEvent.Pre event){
        Player p=event.getEntity();
        if(p.getVehicle() instanceof AlpineEntity gear){
            SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});
            float angle=gear.board()?90f:0f;p.yBodyRot=gear.getYRot()+angle;p.yBodyRotO=gear.yRotO+angle;
            p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-95,95);p.yHeadRotO=p.yBodyRotO+Mth.clamp(Mth.wrapDegrees(p.yRotO-p.yBodyRotO),-95,95);
            var pose=event.getPoseStack();pose.pushPose();pose.translate(0,gear.height(event.getPartialTick()),0);float yaw=Mth.rotLerp(event.getPartialTick(),gear.yRotO,gear.getYRot());pose.mulPose(Axis.YP.rotationDegrees(180-yaw));pose.mulPose(Axis.XP.rotationDegrees(gear.pitch(event.getPartialTick())));pose.mulPose(Axis.ZP.rotationDegrees(gear.lean(event.getPartialTick())));pose.mulPose(Axis.YP.rotationDegrees(yaw-180));return;
        }
        if(p.getVehicle() instanceof com.daldon.skiing.CableCabin chair&&chair.chair()){
          SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});p.yBodyRot=chair.getYRot();p.yBodyRotO=chair.yRotO;p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-85,85);p.yHeadRotO=p.yHeadRot;event.getPoseStack().pushPose();return;
        }
        if(p.getVehicle() instanceof com.daldon.skiing.FrostlineEntity truck){
            SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});p.yBodyRot=truck.getYRot();p.yBodyRotO=truck.yRotO;p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-100,100);p.yHeadRotO=p.yHeadRot;event.getPoseStack().pushPose();return;
        }
        if(p.getVehicle() instanceof com.daldon.skiing.VintageEntity truck){
            SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});p.yBodyRot=truck.getYRot();p.yBodyRotO=truck.yRotO;
            p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-100,100);p.yHeadRotO=p.yHeadRot;
            float yaw=Mth.rotLerp(event.getPartialTick(),truck.yRotO,truck.getYRot());var pose=event.getPoseStack();
            pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-yaw));pose.mulPose(Axis.XP.rotationDegrees(truck.pitch(event.getPartialTick())));pose.mulPose(Axis.ZP.rotationDegrees(truck.roll(event.getPartialTick())));pose.mulPose(Axis.YP.rotationDegrees(yaw-180));return;
        }
        if(p.getVehicle() instanceof com.daldon.skiing.PickupEntity truck){
            SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});p.yBodyRot=truck.getYRot();p.yBodyRotO=truck.yRotO;
            p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-100,100);p.yHeadRotO=p.yHeadRot;
            float yaw=Mth.rotLerp(event.getPartialTick(),truck.yRotO,truck.getYRot());var pose=event.getPoseStack();
            pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(180-yaw));pose.mulPose(Axis.XP.rotationDegrees(truck.pitch(event.getPartialTick())));pose.mulPose(Axis.ZP.rotationDegrees(truck.roll(event.getPartialTick())));pose.mulPose(Axis.YP.rotationDegrees(yaw-180));return;
        }
        if(!(p.getVehicle() instanceof SnowmobileEntity sled))return;
        SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});
        p.yBodyRot=sled.getYRot();p.yBodyRotO=sled.yRotO;
        // Apply in the sled's local frame without rotating the player's camera.
        float yaw=Mth.rotLerp(event.getPartialTick(),sled.yRotO,sled.getYRot());
        event.getPoseStack().pushPose();
        event.getPoseStack().mulPose(Axis.YP.rotationDegrees(180F-yaw));
        event.getPoseStack().mulPose(Axis.XP.rotationDegrees(sled.terrainPitch(event.getPartialTick())));
        event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(sled.terrainRoll(event.getPartialTick())));
        event.getPoseStack().mulPose(Axis.YP.rotationDegrees(yaw-180F));
        p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-100,100);
        p.yHeadRotO=p.yBodyRotO+Mth.clamp(Mth.wrapDegrees(p.yRotO-p.yBodyRotO),-100,100);
    }
    @SubscribeEvent public static void post(RenderPlayerEvent.Post event){
        Player p=event.getEntity();float[] a=SAVED.remove(p);
        if(a!=null){event.getPoseStack().popPose();p.yBodyRot=a[0];p.yBodyRotO=a[1];p.yHeadRot=a[2];p.yHeadRotO=a[3];}
    }
}


