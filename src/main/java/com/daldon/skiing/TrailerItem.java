package com.daldon.skiing;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
public final class TrailerItem extends Item {
 private final boolean car;
 public TrailerItem(boolean car){super(new Properties().stacksTo(1));this.car=car;}
 @Override public void appendHoverText(net.minecraft.world.item.ItemStack s,net.minecraft.world.level.Level l,java.util.List<net.minecraft.network.chat.Component> tips,net.minecraft.world.item.TooltipFlag flag){
  tips.add(net.minecraft.network.chat.Component.literal("Right-click a vehicle to install the matching trailer."));
  tips.add(net.minecraft.network.chat.Component.literal("Ground: right-click for car trailer, sneak-right-click for sled."));
 }
 public static boolean matches(net.minecraft.world.item.ItemStack s){return s.is(Skiing.TRAILER_ITEM.get())||s.is(Skiing.VINTAGE_TRAILER.get());}
 @Override public InteractionResult useOn(UseOnContext c){
  if(c.getPlayer()==null||!c.getPlayer().mayBuild()||c.getClickedFace()!=Direction.UP)return InteractionResult.PASS;
  if(c.getLevel().isClientSide)return InteractionResult.SUCCESS;
  SnowTrailer t=Skiing.TRAILER.get().create(c.getLevel());if(t==null)return InteractionResult.FAIL;
  t.setCar(car||!c.getPlayer().isShiftKeyDown());t.setPos(c.getClickedPos().getX()+.5,c.getClickLocation().y+.015,c.getClickedPos().getZ()+.5);t.setYRot(c.getPlayer().getYRot());
  if(!c.getLevel().noCollision(t)||!c.getLevel().addFreshEntity(t))return InteractionResult.FAIL;
  if(!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);return InteractionResult.CONSUME;
 }
}
