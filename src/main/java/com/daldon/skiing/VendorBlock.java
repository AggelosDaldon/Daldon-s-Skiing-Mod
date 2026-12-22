package com.daldon.skiing;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
public final class VendorBlock extends Block {
 public VendorBlock(Properties p){super(p);}
 @Override public InteractionResult use(BlockState s,Level l,BlockPos pos,Player p,InteractionHand hand,BlockHitResult hit){
  if(p instanceof ServerPlayer sp)NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->new VendorMenu(id,inv,pos),Component.literal("Ski Resort Vendor")),buf->buf.writeBlockPos(pos));
  return InteractionResult.sidedSuccess(l.isClientSide);
 }
}
