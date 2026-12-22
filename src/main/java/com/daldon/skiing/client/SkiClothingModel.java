package com.daldon.skiing.client;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
public final class SkiClothingModel implements IClientItemExtensions {
 private HumanoidModel<LivingEntity> model;
 @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity e,ItemStack stack,EquipmentSlot slot,HumanoidModel<?> original){
  if(model==null)model=new HumanoidModel<>(LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(.24f),0),64,32).bakeRoot());
  model.head.copyFrom(original.head);model.hat.copyFrom(original.hat);model.body.copyFrom(original.body);model.rightArm.copyFrom(original.rightArm);model.leftArm.copyFrom(original.leftArm);model.rightLeg.copyFrom(original.rightLeg);model.leftLeg.copyFrom(original.leftLeg);
  model.setAllVisible(false);switch(slot){case HEAD->model.head.visible=true;case CHEST->{model.body.visible=true;model.rightArm.visible=true;model.leftArm.visible=true;}case LEGS->{model.body.visible=true;model.leftLeg.visible=true;model.rightLeg.visible=true;}case FEET->{model.leftLeg.visible=true;model.rightLeg.visible=true;}default->{}}
  return model;
 }
}
