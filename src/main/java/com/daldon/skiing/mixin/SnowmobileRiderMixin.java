package com.daldon.skiing.mixin;
import com.daldon.skiing.SnowmobileEntity;
import com.daldon.skiing.AlpineEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HumanoidModel.class)
public abstract class SnowmobileRiderMixin {
    @Inject(method="setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
    private void gadgets$snowmobileArms(LivingEntity entity,float swing,float amount,float age,float yaw,float pitch,CallbackInfo ci){
        if(!(entity instanceof Player))return;
        if(entity.getVehicle() instanceof AlpineEntity gear){
            HumanoidModel<?> m=(HumanoidModel<?>)(Object)this;
            m.body.xRot=.12f;m.body.zRot=0;m.body.yRot=0;
            m.rightLeg.xRot=-.08f;m.leftLeg.xRot=-.08f;m.rightLeg.yRot=0;m.leftLeg.yRot=0;
            m.rightLeg.zRot=gear.board()?.25f:.06f;m.leftLeg.zRot=gear.board()?-.25f:-.06f;
            m.rightArm.xRot=-.35f;m.leftArm.xRot=-.35f;m.rightArm.zRot=.28f;m.leftArm.zRot=-.28f;
            return;
        }
        if(entity.getVehicle() instanceof com.daldon.skiing.FrostlineEntity truck){
            HumanoidModel<?> m=(HumanoidModel<?>)(Object)this;m.body.xRot=0;m.body.yRot=0;m.body.zRot=0;m.rightLeg.xRot=-1.38f;m.leftLeg.xRot=-1.38f;m.rightLeg.yRot=.07f;m.leftLeg.yRot=-.07f;m.rightLeg.zRot=.06f;m.leftLeg.zRot=-.06f;
            if(truck.driver()==entity){float angle=truck.steer()*.55f;gadgets$frostlineAim(m.rightArm,-1,angle);gadgets$frostlineAim(m.leftArm,1,angle);}else{m.rightArm.xRot=-.3f;m.leftArm.xRot=-.3f;m.rightArm.zRot=.09f;m.leftArm.zRot=-.09f;m.rightArm.yRot=0;m.leftArm.yRot=0;}return;
        }
        if(entity.getVehicle() instanceof com.daldon.skiing.VintageEntity truck){
            HumanoidModel<?> m=(HumanoidModel<?>)(Object)this;
            m.body.xRot=0;m.body.yRot=0;m.body.zRot=0;
            m.rightLeg.xRot=-1.38f;m.leftLeg.xRot=-1.38f;m.rightLeg.yRot=.07f;m.leftLeg.yRot=-.07f;m.rightLeg.zRot=.06f;m.leftLeg.zRot=-.06f;
            if(truck.driver()==entity){float angle=truck.steer(1)*.55f;gadgets$vintageAim(m.rightArm,-1,angle);gadgets$vintageAim(m.leftArm,1,angle);}
            else{m.rightArm.xRot=-.30f;m.leftArm.xRot=-.30f;m.rightArm.zRot=.09f;m.leftArm.zRot=-.09f;m.rightArm.yRot=0;m.leftArm.yRot=0;}
            return;
        }
        if(entity.getVehicle() instanceof com.daldon.skiing.PickupEntity truck){
            HumanoidModel<?> m=(HumanoidModel<?>)(Object)this;
            m.body.xRot=0;m.body.yRot=0;m.body.zRot=0;
            m.rightLeg.xRot=-1.38f;m.leftLeg.xRot=-1.38f;m.rightLeg.yRot=.07f;m.leftLeg.yRot=-.07f;m.rightLeg.zRot=.06f;m.leftLeg.zRot=-.06f;
            if(truck.driver()==entity){float angle=truck.steer(1)*.55f;gadgets$pickupAim(m.rightArm,-1,angle);gadgets$pickupAim(m.leftArm,1,angle);}
            else{m.rightArm.xRot=-.30f;m.leftArm.xRot=-.30f;m.rightArm.zRot=.09f;m.leftArm.zRot=-.09f;m.rightArm.yRot=0;m.leftArm.yRot=0;}
            return;
        }
        if(!(entity.getVehicle() instanceof SnowmobileEntity sled))return;
        HumanoidModel<?> model=(HumanoidModel<?>)(Object)this;
        model.body.xRot=0;model.body.yRot=0;model.body.zRot=0;
        model.rightArm.xRot=-1.18F;model.leftArm.xRot=-1.18F;
        if(sled.getFirstPassenger()!=entity){model.rightArm.xRot=-.35f;model.leftArm.xRot=-.35f;model.rightLeg.xRot=-.38f;model.leftLeg.xRot=-.38f;model.rightLeg.yRot=0;model.leftLeg.yRot=0;model.rightLeg.zRot=.78f;model.leftLeg.zRot=-.78f;return;}
        float turn=sled.steer()*.314F;
        gadgets$aim(model.rightArm,-1,turn);
        gadgets$aim(model.leftArm,1,turn);
        model.rightLeg.xRot=-.38F;model.leftLeg.xRot=-.38F;
        model.rightLeg.yRot=0;model.leftLeg.yRot=0;
        model.rightLeg.zRot=.78F;model.leftLeg.zRot=-.78F;
    }
    @Unique private static void gadgets$frostlineAim(net.minecraft.client.model.geom.ModelPart arm,int side,float angle){
        double scale=16/.9375;
        double gripX=side*(2.73/16)*Math.cos(angle),gripY=33.968/16+side*(2.73/16)*Math.sin(angle),gripZ=28.424/16;
        double x=gripX*scale-arm.x,y=(com.daldon.skiing.FrostlineGeometry.SEAT_Y+1.50-gripY)*scale-arm.y;
        double z=-(gripZ-com.daldon.skiing.FrostlineGeometry.SEAT_Z)*scale-arm.z;
        arm.xRot=(float)Math.atan2(z,Math.hypot(x,y));arm.yRot=0;arm.zRot=(float)-Math.atan2(x,y);
    }
    @Unique private static void gadgets$vintageAim(net.minecraft.client.model.geom.ModelPart arm,int side,float angle){
        double scale=16/.9375;
        double gripX=side*(.125)*Math.cos(angle),gripY=1.28125+side*(.125)*Math.sin(angle),gripZ=.40625;
        double x=gripX*scale-arm.x,y=(com.daldon.skiing.VintageEntity.SEAT_Y+1.50-gripY)*scale-arm.y;
        double z=-(gripZ-com.daldon.skiing.VintageEntity.SEAT_Z)*scale-arm.z;
        arm.xRot=(float)Math.atan2(z,Math.hypot(x,y));arm.yRot=0;arm.zRot=(float)-Math.atan2(x,y);
    }
    @Unique private static void gadgets$pickupAim(net.minecraft.client.model.geom.ModelPart arm,int side,float angle){
        double scale=16/.9375;
        double gripX=side*(9.5/64d)*Math.cos(angle),gripY=86/64d+side*(9.5/64d)*Math.sin(angle),gripZ=27.5/64d;
        double x=gripX*scale-arm.x,y=(com.daldon.skiing.PickupEntity.SEAT_Y+1.50-gripY)*scale-arm.y;
        double z=-(gripZ-com.daldon.skiing.PickupEntity.SEAT_Z)*scale-arm.z;
        arm.xRot=(float)Math.atan2(z,Math.hypot(x,y));arm.yRot=0;arm.zRot=(float)-Math.atan2(x,y);
    }
    @Unique private static void gadgets$aim(net.minecraft.client.model.geom.ModelPart arm,int side,float turn){
        // Grip centers relative to the steering pivot, transformed to player pixels.
        double gripX=side*.50*Math.cos(turn)-.09375*Math.sin(turn);
        double gripZ=side*.50*Math.sin(turn)-.09375*Math.cos(turn)+.1875;
        double scale=16/.9375;
        double x=gripX*scale-arm.x;
        double y=(SnowmobileEntity.SEAT_Y+1.50-1.3125)*scale-arm.y;
        double z=-(gripZ+SnowmobileEntity.SEAT_Z)*scale-arm.z;
        arm.xRot=(float)Math.atan2(z,Math.hypot(x,y));
        arm.yRot=0;
        arm.zRot=(float)-Math.atan2(x,y);
    }
}


