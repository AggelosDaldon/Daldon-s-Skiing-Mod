package com.daldon.skiing;
import net.minecraft.core.Direction;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.network.chat.Component;
import java.util.List;
public final class FrostlineItem extends Item {
 // Keep the old registry entries loadable; all versions now place the orange truck.
 public FrostlineItem(int legacyColor){super(new Properties().stacksTo(1));}
 @Override public String getDescriptionId(){return "item.daldonsskiing.frostline_6x6";}
 @Override public InteractionResult useOn(UseOnContext c){
  if(c.getPlayer()==null||!c.getPlayer().mayBuild()||c.getClickedFace()!=Direction.UP)return InteractionResult.PASS;
  Level l=c.getLevel();if(l.isClientSide)return InteractionResult.SUCCESS;
  FrostlineEntity e=Skiing.FROSTLINE_ENTITY.get().create(l);if(e==null)return InteractionResult.FAIL;
  e.setPos(c.getClickedPos().getX()+.5,c.getClickLocation().y+.015,c.getClickedPos().getZ()+.5);
  e.setYRot(c.getPlayer().getYRot());e.setColor(-1);
  if(!l.noCollision(e)||!l.addFreshEntity(e))return InteractionResult.FAIL;
  if(!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);
  l.gameEvent(c.getPlayer(),GameEvent.ENTITY_PLACE,e.position());return InteractionResult.CONSUME;
 }
 @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){lines.add(Component.literal("Compact 6x6 snowplow. Open a door and click a seat. Turn the ignition key; W/S select forward/reverse. Dashboard: headlights, beacons, roof lights, blade lift. Wheel hub: horn. Right-click the hopper lid to open it.").withStyle(net.minecraft.ChatFormatting.GRAY));}
}
