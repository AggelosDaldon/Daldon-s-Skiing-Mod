package com.daldon.skiing;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
/** A decal-only customization tool. Never writes the vehicle's registered body dye. */
public final class LiveryTool extends Item {
 public static final String[] PATTERNS={"none","alpine_ridge","glacier_route","north_pass","polar_compass","summit_unit","timberline"};
 public LiveryTool(){super(new Properties().stacksTo(1));}
 public static int pattern(ItemStack s){return Math.max(0,Math.min(PATTERNS.length-1,s.getOrCreateTag().getInt("Pattern")));}
 public static int tint(ItemStack s){return s.getOrCreateTag().getInt("Tint")&15;}
 public static int seat(ItemStack s){return s.getOrCreateTag().contains("Seat")?Math.max(-1,Math.min(15,s.getOrCreateTag().getInt("Seat"))):-1;}
 public static void configure(ItemStack s,int p,int c,int seat){s.getOrCreateTag().putInt("Pattern",Math.max(0,Math.min(PATTERNS.length-1,p)));s.getOrCreateTag().putInt("Tint",c&15);s.getOrCreateTag().putInt("Seat",Math.max(-1,Math.min(15,seat)));}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
  if(level.isClientSide&&hand==InteractionHand.MAIN_HAND)DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.daldon.skiing.client.LiveryScreen.open(player.getItemInHand(hand)));
  return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand),level.isClientSide);
 }
 @Override public void appendHoverText(ItemStack s,Level level,java.util.List<Component> list,TooltipFlag f){list.add(Component.literal("Right-click air: select decal and seat color. Right-click a parked vehicle to apply. Body color is unchanged."));}
 public static void applied(Player p){p.displayClientMessage(Component.literal("Livery applied. Original body color retained."),true);}
}
