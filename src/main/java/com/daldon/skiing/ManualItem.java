package com.daldon.skiing;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
public final class ManualItem extends Item {
 public ManualItem(){super(new Properties().stacksTo(1));}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
  if(level.isClientSide)DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.daldon.skiing.client.ManualScreen.open());
  return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
 }
}
