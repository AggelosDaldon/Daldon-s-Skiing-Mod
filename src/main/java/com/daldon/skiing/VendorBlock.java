package com.daldon.skiing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.network.NetworkHooks;

/** Two-block, rotatable shop terminal. The bottom is the canonical menu and drop. */
public final class VendorBlock extends Block {
 public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
 public static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
 public enum Kind {
  SKI("Ski Equipment"),VEHICLE("Vehicle & Accessories"),CABLE("Cable Car Equipment");
  public final String title;Kind(String title){this.title=title;}
 }
 public final Kind kind;
 public VendorBlock(Properties p,Kind kind){
  super(p);this.kind=kind;
  registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(HALF,DoubleBlockHalf.LOWER));
 }
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,HALF);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){
  BlockPos pos=c.getClickedPos();Level l=c.getLevel();
  if(pos.getY()>=l.getMaxBuildHeight()-1||!l.getBlockState(pos.above()).canBeReplaced(c))return null;
  return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());
 }
 @Override public void setPlacedBy(Level l,BlockPos pos,BlockState s,LivingEntity entity,ItemStack stack){
  if(!l.isClientSide)l.setBlock(pos.above(),s.setValue(HALF,DoubleBlockHalf.UPPER),Block.UPDATE_ALL);
 }
 @Override public BlockState updateShape(BlockState s,Direction direction,BlockState neighbor,LevelAccessor l,BlockPos pos,BlockPos neighborPos){
  if(s.getValue(HALF)==DoubleBlockHalf.UPPER&&direction==Direction.DOWN&&(!neighbor.is(this)||neighbor.getValue(HALF)!=DoubleBlockHalf.LOWER))return Blocks.AIR.defaultBlockState();
  return super.updateShape(s,direction,neighbor,l,pos,neighborPos);
 }
 @Override public void onRemove(BlockState old,Level l,BlockPos pos,BlockState next,boolean moving){
  if(!old.is(next.getBlock())&&!l.isClientSide){
   boolean top=old.getValue(HALF)==DoubleBlockHalf.UPPER;BlockPos other=top?pos.below():pos.above();BlockState state=l.getBlockState(other);
   if(state.is(this)&&state.getValue(HALF)!=old.getValue(HALF)){
    // Removing the other half without additional drops prevents duplication.
    l.removeBlock(other,false);
   }
  }
  super.onRemove(old,l,pos,next,moving);
 }
 @Override public void playerWillDestroy(Level l,BlockPos pos,BlockState s,Player p){
  if(!l.isClientSide&&s.getValue(HALF)==DoubleBlockHalf.UPPER){
   BlockPos bottom=pos.below();BlockState lower=l.getBlockState(bottom);
   if(lower.is(this)&&lower.getValue(HALF)==DoubleBlockHalf.LOWER){
    // Only the canonical lower half has a loot table result.
    l.destroyBlock(bottom,!p.isCreative(),p);
   }
  }
  super.playerWillDestroy(l,pos,s,p);
 }
 @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos pos,CollisionContext ctx){
  return Block.box(1,0,1,15,16,15);
 }
 @Override public InteractionResult use(BlockState s,Level l,BlockPos pos,Player p,InteractionHand hand,BlockHitResult hit){
  BlockPos bottom=s.getValue(HALF)==DoubleBlockHalf.UPPER?pos.below():pos;
  BlockState lower=l.getBlockState(bottom);if(!lower.is(this)||lower.getValue(HALF)!=DoubleBlockHalf.LOWER)return InteractionResult.PASS;
  // Existing one-block 0.1.14 vendors upgrade in place when there is room.
  if(p instanceof ServerPlayer sp){
   if(lower.getBlock()==this&&bottom.getY()<l.getMaxBuildHeight()-1&&l.getBlockState(bottom.above()).isAir())
    l.setBlock(bottom.above(),lower.setValue(HALF,DoubleBlockHalf.UPPER),Block.UPDATE_ALL);
   NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->new VendorMenu(id,inv,bottom,kind),Component.literal(kind.title+" Vendor")),buf->{buf.writeBlockPos(bottom);buf.writeEnum(kind);});
  }
  return InteractionResult.sidedSuccess(l.isClientSide);
 }
 @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
 @Override public BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACING)));}
}
