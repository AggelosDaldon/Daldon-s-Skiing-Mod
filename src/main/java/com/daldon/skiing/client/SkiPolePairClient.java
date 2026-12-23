package com.daldon.skiing.client;
import com.daldon.skiing.Skiing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** One inventory item is a pair; render the second pole in the otherwise empty hand. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class SkiPolePairClient {
 static ItemStack pair(AbstractClientPlayer p){
  if(p.getMainHandItem().is(Skiing.SKI_POLE.get())&&p.getOffhandItem().isEmpty())return p.getMainHandItem();
  if(p.getOffhandItem().is(Skiing.SKI_POLE.get())&&p.getMainHandItem().isEmpty())return p.getOffhandItem();
  return ItemStack.EMPTY;
 }
 static HumanoidArm spare(AbstractClientPlayer p){return p.getMainHandItem().isEmpty()?p.getMainArm():p.getMainArm().getOpposite();}
 @Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
 public static final class Layers{
  @SubscribeEvent public static void add(EntityRenderersEvent.AddLayers event){
   for(String skin:event.getSkins()){
    LivingEntityRenderer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> r=event.getSkin(skin);
    if(r!=null)r.addLayer(new SecondPole(r));
   }
  }
 }
 static final class SecondPole extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>>{
  SecondPole(LivingEntityRenderer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> r){super(r);}
  @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer p,float limb,float amount,float partial,float age,float yaw,float pitch){
   ItemStack stack=pair(p);if(stack.isEmpty()||p.isSpectator())return;
   HumanoidArm arm=spare(p);boolean left=arm==HumanoidArm.LEFT;
   pose.pushPose();getParentModel().translateToHand(arm,pose);pose.mulPose(Axis.XP.rotationDegrees(-90));pose.mulPose(Axis.YP.rotationDegrees(180));
   pose.translate((left?-1:1)/16.0,.125,-.625);
   Minecraft.getInstance().gameRenderer.itemInHandRenderer.renderItem(p,stack,left?ItemDisplayContext.THIRD_PERSON_LEFT_HAND:ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,left,pose,buffers,light);
   pose.popPose();
  }
 }
 @SubscribeEvent public static void firstPerson(RenderHandEvent e){
  var mc=Minecraft.getInstance();var p=mc.player;if(p==null||p.isSpectator())return;
  ItemStack stack=pair(p);if(stack.isEmpty()||!e.getItemStack().is(Skiing.SKI_POLE.get()))return;
  HumanoidArm arm=spare(p);boolean left=arm==HumanoidArm.LEFT;int side=left?-1:1;
  PoseStack pose=e.getPoseStack();pose.pushPose();
  pose.translate(side*.56,-.52-e.getEquipProgress()*.6,-.72);
  mc.gameRenderer.itemInHandRenderer.renderItem(p,stack,left?ItemDisplayContext.FIRST_PERSON_LEFT_HAND:ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,left,pose,e.getMultiBufferSource(),e.getPackedLight());
  pose.popPose();
 }
}
