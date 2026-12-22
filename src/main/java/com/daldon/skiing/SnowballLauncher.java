package com.daldon.skiing;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.*;
import java.util.List;
public final class SnowballLauncher extends Item {
 public SnowballLauncher(){super(new Properties().stacksTo(1));}
 static int ammo(ItemStack s){return Math.max(0,Math.min(1000,s.getOrCreateTag().getInt("Snowballs")));}
 static void reload(Player p,ItemStack s){int n=ammo(s);for(int i=0;i<p.getInventory().getContainerSize()&&n<1000;i++){var a=p.getInventory().getItem(i);if(!a.is(Items.SNOWBALL))continue;int take=Math.min(a.getCount(),1000-n);a.shrink(take);n+=take;}s.getOrCreateTag().putInt("Snowballs",n);p.getInventory().setChanged();}
 @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){ItemStack s=p.getItemInHand(h);if(p.isShiftKeyDown()||ammo(s)==0){if(!l.isClientSide)reload(p,s);if(p.isShiftKeyDown())return InteractionResultHolder.sidedSuccess(s,l.isClientSide);}p.startUsingItem(h);return InteractionResultHolder.consume(s);}
 @Override public int getUseDuration(ItemStack s){return 72000;}
 @Override public UseAnim getUseAnimation(ItemStack s){return UseAnim.BOW;}
 @Override public void onUseTick(Level l,LivingEntity entity,ItemStack s,int left){if(l.isClientSide||!(entity instanceof Player p)||left%2!=0)return;if(ammo(s)==0){reload(p,s);if(ammo(s)==0){p.stopUsingItem();return;}}Snowball ball=new Snowball(l,p);ball.setItem(new ItemStack(Items.SNOWBALL));ball.shootFromRotation(p,p.getXRot(),p.getYRot(),0,1.8f,.55f);l.addFreshEntity(ball);l.playSound(null,p.blockPosition(),SoundEvents.SNOWBALL_THROW,SoundSource.PLAYERS,.45f,1.2f);s.getOrCreateTag().putInt("Snowballs",ammo(s)-1);}
 @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){lines.add(Component.literal("Snowballs: "+ammo(s)+" / 1000"));lines.add(Component.literal("Sneak + right-click: reload"));lines.add(Component.literal("Hold right-click: continuous snowballs"));}
}
