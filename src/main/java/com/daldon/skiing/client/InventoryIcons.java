package com.daldon.skiing.client;

import com.daldon.skiing.Skiing;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Model-derived GUI sprites only: in hand, placed blocks and the 3D ski pole remain unchanged. */
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class InventoryIcons {
 private static final String[] ITEMS={"ski_rack","pole_rack","snowboard_rack","cable_station","cable_support","cable_controller","cable_display","ski_pole","ski_vendor","vehicle_vendor","cable_vendor"};
 private static ResourceLocation icon(String id){return new ResourceLocation(Skiing.ID,"item/icons/"+id);}
 @SubscribeEvent public static void register(ModelEvent.RegisterAdditional event){for(String id:ITEMS)event.register(icon(id));}
 @SubscribeEvent public static void bake(ModelEvent.ModifyBakingResult event){
  var models=event.getModels();
  for(String id:ITEMS){
   var key=new ModelResourceLocation(new ResourceLocation(Skiing.ID,id),"inventory");
   var original=models.get(key);var sprite=models.get(icon(id));
   if(original==null||sprite==null)continue;
   models.put(key,new BakedModelWrapper<BakedModel>(original){
    @Override public BakedModel applyTransform(ItemDisplayContext context,PoseStack pose,boolean leftHand){
     return (context==ItemDisplayContext.GUI?sprite:original).applyTransform(context,pose,leftHand);
    }
   });
  }
 }
}
