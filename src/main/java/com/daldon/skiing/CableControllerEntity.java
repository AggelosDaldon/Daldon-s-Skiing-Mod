package com.daldon.skiing;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
public final class CableControllerEntity extends BlockEntity {
 public UUID route,owner;
 public String status="UNLINKED",locations="";
 public static void tick(net.minecraft.world.level.Level level,BlockPos pos,BlockState state,CableControllerEntity c){
  if(!(level instanceof net.minecraft.server.level.ServerLevel l)||l.getGameTime()%10!=0)return;
  var line=c.route==null?null:CableRoute.get(l).find(c.route);
  String status=line==null?"UNLINKED":line.blocked?"OBSTRUCTED":line.running?"RUNNING":"STOPPED";
  StringBuilder locations=new StringBuilder();if(line!=null)for(int i=0;i<line.cars.size();i++){var car=line.cars.get(i);if(i>0)locations.append(" | ");locations.append("C").append(i+1).append(": ").append(car.error?"BLOCK ":car.parked?"PARK A":car.moving?"A":"Station ").append(car.location+1);if(car.error&&car.obstacle!=null)locations.append(" @").append(car.obstacle.getX()).append(",").append(car.obstacle.getY()).append(",").append(car.obstacle.getZ());if((car.moving||car.parked)&&!car.error)locations.append(" ").append(car.progress/10).append("%");}
  if(!status.equals(c.status)||!locations.toString().equals(c.locations)){c.status=status;c.locations=locations.toString();l.sendBlockUpdated(pos,state,state,3);}
 }
 @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
 @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket(){return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);}
 public CableControllerEntity(BlockPos p,BlockState s){super(Skiing.CONTROLLER_ENTITY.get(),p,s);}
 public boolean allowed(Player p){return owner==null||owner.equals(p.getUUID())||p.hasPermissions(2);}
 public void bind(UUID id,UUID who){if(owner==null||owner.equals(who)){route=id;owner=who;setChanged();}}
 @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);if(route!=null)t.putUUID("Route",route);if(owner!=null)t.putUUID("Owner",owner);t.putString("Status",status);t.putString("Locations",locations);}
 @Override public void load(CompoundTag t){super.load(t);route=t.hasUUID("Route")?t.getUUID("Route"):null;owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;status=t.getString("Status");locations=t.getString("Locations");}
}
