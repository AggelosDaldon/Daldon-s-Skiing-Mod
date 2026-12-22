package com.daldon.skiing;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
public final class SkiPoleItem extends Item{
 public SkiPoleItem(){super(new Item.Properties().stacksTo(1).durability(384));}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
  ItemStack s=p.getItemInHand(hand);
  if(!(p.getVehicle() instanceof AlpineEntity a)||a.board())return InteractionResultHolder.pass(s);
  if(!l.isClientSide&&a.polePush(p)){s.hurtAndBreak(1,p,q->q.broadcastBreakEvent(hand));p.getCooldowns().addCooldown(this,12);}
  return InteractionResultHolder.sidedSuccess(s,l.isClientSide);
 }
}
