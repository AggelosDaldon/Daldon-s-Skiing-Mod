package com.daldon.skiing;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
public final class GearRackEntity extends BlockEntity implements Container{
 private final NonNullList<ItemStack> items;
 public GearRackEntity(BlockPos p,BlockState s){super(Skiing.RACK_ENTITY.get(),p,s);items=NonNullList.withSize(kind()==0?5:kind()==1?3:1,ItemStack.EMPTY);}
 public int kind(){return ((GearRackBlock)getBlockState().getBlock()).kind;}
 public boolean accepts(ItemStack s){if(s.isEmpty())return false;return switch(kind()){case 0->s.is(Skiing.SKI_POLE.get());case 1->s.is(Skiing.SKIS.get())||Skiing.SKI_COLORS.values().stream().anyMatch(x->s.is(x.get()));default->s.is(Skiing.SNOWBOARD.get())||Skiing.BOARD_COLORS.values().stream().anyMatch(x->s.is(x.get()));};}
 @Override public int getContainerSize(){return items.size();}
 @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
 @Override public ItemStack getItem(int i){return items.get(i);}
 @Override public ItemStack removeItem(int i,int n){ItemStack r=ContainerHelper.removeItem(items,i,n);if(!r.isEmpty())setChanged();return r;}
 @Override public ItemStack removeItemNoUpdate(int i){return ContainerHelper.takeItem(items,i);}
 @Override public void setItem(int i,ItemStack s){if(!s.isEmpty()&&!accepts(s))return;items.set(i,s);if(s.getCount()>1)s.setCount(1);setChanged();}
 @Override public boolean canPlaceItem(int i,ItemStack s){return accepts(s);}
 @Override public int getMaxStackSize(){return 1;}
 @Override public boolean stillValid(Player p){return level!=null&&level.getBlockEntity(worldPosition)==this&&p.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64;}
 @Override public void clearContent(){items.clear();setChanged();}
 @Override public void setChanged(){super.setChanged();if(level!=null&&!level.isClientSide)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
 @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);ContainerHelper.saveAllItems(t,items);}
 @Override public void load(CompoundTag t){super.load(t);ContainerHelper.loadAllItems(t,items);}
 @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
 @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(){return new net.minecraft.world.phys.AABB(worldPosition).inflate(1.1);}
}
