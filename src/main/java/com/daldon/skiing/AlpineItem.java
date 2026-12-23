package com.daldon.skiing;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
public final class AlpineItem extends Item {
 final boolean board;final int color;
 public AlpineItem(boolean board,int color){super(new Properties().stacksTo(1));this.board=board;this.color=color;}
 @Override public InteractionResult useOn(UseOnContext c){
  if(c.getPlayer()==null||!c.getPlayer().mayBuild()||c.getClickedFace()!=Direction.UP)return InteractionResult.PASS;
  Level l=c.getLevel();if(l.isClientSide)return InteractionResult.SUCCESS;
  AlpineEntity e=Skiing.ALPINE.get().create(l);if(e==null)return InteractionResult.FAIL;
  e.setup(board,color);e.setPos(c.getClickedPos().getX()+.5,c.getClickLocation().y+.025,c.getClickedPos().getZ()+.5);e.setYRot(c.getPlayer().getYRot());
  if(c.getItemInHand().hasCustomHoverName())e.setCustomName(c.getItemInHand().getHoverName());
  if(!l.noCollision(e)||!l.addFreshEntity(e))return InteractionResult.FAIL;
  if(!c.getPlayer().isCreative())c.getItemInHand().shrink(1);return InteractionResult.CONSUME;
 }
 @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){lines.add(Component.literal("W: push | S: brake | A/D: steer | Left Alt + turn: drift | Space: charge jump"));lines.add(Component.literal("Dye the equipment to customize its color."));}
}
