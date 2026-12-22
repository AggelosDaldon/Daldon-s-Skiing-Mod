package com.daldon.skiing;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
public final class CableControllerEntity extends BlockEntity {
 public UUID route,owner;
 public CableControllerEntity(BlockPos p,BlockState s){super(Skiing.CONTROLLER_ENTITY.get(),p,s);}
 public boolean allowed(Player p){return owner==null||owner.equals(p.getUUID())||p.hasPermissions(2);}
 public void bind(UUID id,UUID who){if(owner==null||owner.equals(who)){route=id;owner=who;setChanged();}}
 @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);if(route!=null)t.putUUID("Route",route);if(owner!=null)t.putUUID("Owner",owner);}
 @Override public void load(CompoundTag t){super.load(t);route=t.hasUUID("Route")?t.getUUID("Route"):null;owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;}
}
