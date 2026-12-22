package com.daldon.skiing;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;
public final class GearRackBlock extends BaseEntityBlock{
 public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
 public final int kind;
 public GearRackBlock(Properties p,int kind){super(p);this.kind=kind;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s,net.minecraft.world.level.BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){if(kind==1)return Block.box(0,0,0,16,14,16);return switch(s.getValue(FACING)){case NORTH->Block.box(0,0,7,16,16,16);case SOUTH->Block.box(0,0,0,16,16,9);case EAST->Block.box(0,0,0,9,16,16);default->Block.box(7,0,0,16,16,16);};}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new GearRackEntity(p,s);}
 @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult h){
  if(player instanceof ServerPlayer sp&&l.getBlockEntity(p) instanceof GearRackEntity rack)NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->new GearRackMenu(id,inv,rack),net.minecraft.network.chat.Component.translatable(getDescriptionId())),buf->buf.writeBlockPos(p));
  return InteractionResult.sidedSuccess(l.isClientSide);
 }
 @Override public void onRemove(BlockState old,Level l,BlockPos p,BlockState next,boolean moving){if(!old.is(next.getBlock())&&l.getBlockEntity(p) instanceof GearRackEntity r)Containers.dropContents(l,p,r);super.onRemove(old,l,p,next,moving);}
}
