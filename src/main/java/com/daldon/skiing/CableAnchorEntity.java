package com.daldon.skiing;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
public final class CableAnchorEntity extends BlockEntity {
 public UUID route;public int index=-1;public BlockPos prev,next,after;
 public CableAnchorEntity(BlockPos p,BlockState s){super(Skiing.CABLE_ANCHOR_ENTITY.get(),p,s);}
 public void link(UUID id,int i,BlockPos p,BlockPos n,BlockPos a){route=id;index=i;prev=p;next=n;after=a;setChanged();if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
 @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);if(route!=null)t.putUUID("Route",route);t.putInt("Index",index);if(prev!=null)t.putLong("Prev",prev.asLong());if(next!=null)t.putLong("Next",next.asLong());if(after!=null)t.putLong("After",after.asLong());}
 @Override public void load(CompoundTag t){super.load(t);route=t.hasUUID("Route")?t.getUUID("Route"):null;index=t.getInt("Index");prev=t.contains("Prev")?BlockPos.of(t.getLong("Prev")):null;next=t.contains("Next")?BlockPos.of(t.getLong("Next")):null;after=t.contains("After")?BlockPos.of(t.getLong("After")):null;}
 @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
 @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
 @Override public AABB getRenderBoundingBox(){return (next==null?new AABB(worldPosition):new AABB(worldPosition,next)).inflate(4);}
}
