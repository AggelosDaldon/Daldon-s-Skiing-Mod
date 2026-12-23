package com.daldon.skiing;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
public final class CableControllerBlock extends BaseEntityBlock {
 public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
 public final boolean display;
 public CableControllerBlock(Properties p){this(p,false);}
 public CableControllerBlock(Properties p,boolean display){super(p);this.display=display;registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
 @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
 @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
 @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s,net.minecraft.world.level.BlockGetter l,BlockPos p,net.minecraft.world.phys.shapes.CollisionContext c){if(!display)return Block.box(.6,0,.8,15.4,18.3,15.2);
  return switch(s.getValue(FACING)){
   case NORTH->Block.box(1.2,3.3,1.16,14.8,12.7,7.4);
   case SOUTH->Block.box(1.2,3.3,8.6,14.8,12.7,14.84);
   case EAST->Block.box(8.6,3.3,1.2,14.84,12.7,14.8);
   case WEST->Block.box(1.16,3.3,1.2,7.4,12.7,14.8);
   default->Block.box(1.2,3.3,1.16,14.8,12.7,7.4);
  };}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
 @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new CableControllerEntity(p,s);}
 @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l,BlockState s,net.minecraft.world.level.block.entity.BlockEntityType<T> t){
  return l.isClientSide?null:createTickerHelper(t,Skiing.CONTROLLER_ENTITY.get(),CableControllerEntity::tick);
 }
 @Override public InteractionResult use(BlockState s,Level level,BlockPos pos,Player p,InteractionHand hand,BlockHitResult hit){
  if(p.getItemInHand(hand).getItem() instanceof CableLinkItem)return InteractionResult.PASS;
  if(level instanceof ServerLevel l&&p instanceof ServerPlayer player&&l.getBlockEntity(pos) instanceof CableControllerEntity c){
   var line=c.route==null?null:CableRoute.get(l).find(c.route);
   if(line==null){CableLinkItem.msg(p,"Link a route with the Cable Linker.");return InteractionResult.SUCCESS;}
   NetworkHooks.openScreen(player,new SimpleMenuProvider((id,inv,user)->new CableControlMenu(id,inv,c,line),Component.literal("Cable control")),buf->{buf.writeBlockPos(pos);buf.writeVarInt(line.nodes.size());for(var n:line.nodes){buf.writeBlockPos(n.pos());buf.writeBoolean(n.station());}buf.writeBoolean(!display&&c.allowed(p));});
  }
  return InteractionResult.sidedSuccess(level.isClientSide);
 }
}
