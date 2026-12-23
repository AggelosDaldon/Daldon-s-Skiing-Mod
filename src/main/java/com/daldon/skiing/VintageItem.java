package com.daldon.skiing;
import net.minecraft.core.Direction;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class VintageItem extends Item {

 private final int color;
 public VintageItem(int color){super(new Properties().stacksTo(1));this.color=color;}
 @Override public InteractionResult useOn(UseOnContext c){
  if(c.getPlayer()==null||!c.getPlayer().mayBuild()||c.getClickedFace()!=Direction.UP)return InteractionResult.PASS;
  Level l=c.getLevel();if(l.isClientSide)return InteractionResult.SUCCESS;
  VintageEntity e=Skiing.VINTAGE_ENTITY.get().create(l);if(e==null)return InteractionResult.FAIL;
  e.setPos(c.getClickedPos().getX()+.5,c.getClickLocation().y+.015,c.getClickedPos().getZ()+.5);
  e.setYRot(c.getPlayer().getYRot());e.setColor(color);
  if(!l.noCollision(e)||!l.addFreshEntity(e))return InteractionResult.FAIL;
  if(!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);
  l.gameEvent(c.getPlayer(),GameEvent.ENTITY_PLACE,e.position());return InteractionResult.CONSUME;
 }
 @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){lines.add(Component.literal("Four seats. Install optional roof equipment. Use the center console button to hitch a parked trailer. Open the rear hatch for boot storage.").withStyle(net.minecraft.ChatFormatting.GRAY));}
}
