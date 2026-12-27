package com.daldon.skiing;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
public final class SnowmobileNetwork {
    private static final String VERSION="24";
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(Skiing.ID,"snowmobile"),()->VERSION,VERSION::equals,VERSION::equals);
    public record Input(int keys){}
    public record PickupAction(int entity,int part){}
    public record PartAction(int entity,int part){}
    public record VintageAction(int entity,int part){}
    public record TowAction(){}
    public record PetSeatSync(int vehicle,int dog,java.util.UUID uuid){}
    public record LiverySelection(int entity,String design,int seat){}
    public record ModuleAction(int entity,int part){}
    public record MultimediaCommand(int entity,int revision,int operation,int value,net.minecraft.nbt.CompoundTag route){}
    public record CablePlacement(int menu,int point,int fraction){}
    public record FrostlineAction(int entity,int part){}
    public static void init(){
        CHANNEL.registerMessage(12,FrostlineAction.class,(p,b)->{b.writeVarInt(p.entity());b.writeByte(p.part());},b->new FrostlineAction(b.readVarInt(),b.readUnsignedByte()),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user==null)return;var hit=FrostlinePicking.select(user);if(hit!=null&&hit.entity().getId()==p.entity()&&hit.part()==p.part())hit.entity().interactPart(user,p.part());});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(11,CablePlacement.class,(p,b)->{b.writeVarInt(p.menu());b.writeVarInt(p.point());b.writeVarInt(p.fraction());},b->new CablePlacement(b.readVarInt(),b.readVarInt(),b.readVarInt()),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user!=null&&user.containerMenu instanceof CableControlMenu m&&m.containerId==p.menu())m.placeOnCable(user,p.point(),p.fraction());});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(10,ModuleAction.class,(p,b)->{b.writeVarInt(p.entity());b.writeByte(p.part());},b->new ModuleAction(b.readVarInt(),b.readUnsignedByte()),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user==null)return;var selected=com.daldon.skiing.multimedia.ModulePicking.select(user);if(selected!=null&&selected.car().getId()==p.entity()&&selected.part()==p.part())com.daldon.skiing.multimedia.ModulePicking.interact(user,selected);});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(9,MultimediaCommand.class,(p,b)->{b.writeVarInt(p.entity());b.writeVarInt(p.revision());b.writeByte(p.operation());b.writeVarInt(p.value());b.writeNbt(p.route());},b->new MultimediaCommand(b.readVarInt(),b.readVarInt(),b.readUnsignedByte(),b.readVarInt(),b.readNbt()),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user==null)return;var state=com.daldon.skiing.multimedia.MultimediaState.of(user.level().getEntity(p.entity()));if(state!=null){if(p.operation()==7)state.updateMapView(user,p.route());else if(!state.command(user,p.revision(),p.operation(),p.value(),p.route()==null?null:com.daldon.skiing.multimedia.RoutePlan.read(p.route())))user.displayClientMessage(net.minecraft.network.chat.Component.literal("Multimedia: update rejected; check the current settings or route list."),true);}});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(8,PetSeatSync.class,(p,b)->{b.writeVarInt(p.vehicle());b.writeVarInt(p.dog());b.writeUUID(p.uuid());},
          b->new PetSeatSync(b.readVarInt(),b.readVarInt(),b.readUUID()),(p,s)->{var c=s.get();c.enqueueWork(()->net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,()->()->com.daldon.skiing.client.ClientDogSeat.sync(p)));c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(7,LiverySelection.class,(p,b)->{b.writeVarInt(p.entity());b.writeUtf(p.design(),LiveryDesign.EMPTY.length());b.writeByte(p.seat());},
          b->new LiverySelection(b.readVarInt(),b.readUtf(LiveryDesign.EMPTY.length()),b.readByte()),(p,s)->{
           var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user==null||!user.getMainHandItem().is(Skiing.LIVERY_TOOL.get())||user.isSpectator()||!LiveryDesign.valid(p.design()).equals(p.design())||p.seat()<-1||p.seat()>15)return;
            var target=user.level().getEntity(p.entity());if(target==null)return;
            boolean ok=target instanceof PickupEntity truck?truck.applyLivery(user,p.design(),p.seat()):target instanceof VintageEntity rover&&rover.applyLivery(user,p.design(),p.seat());
            if(ok){LiveryTool.applied(user);}
            else user.displayClientMessage(net.minecraft.network.chat.Component.literal("Stop the vehicle, stand nearby and hold the Livery Tool."),true);
           });c.setPacketHandled(true);
          },Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(6,TowAction.class,(p,b)->{},b->new TowAction(),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user!=null&&user.getVehicle() instanceof SnowmobileEntity v&&v.driver()==user){long now=v.level().getGameTime();if(now-user.getPersistentData().getLong("SkiTowClick")>=5){user.getPersistentData().putLong("SkiTowClick",now);v.towing.toggle(user);}}});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));

        CHANNEL.registerMessage(5,VintageAction.class,(p,b)->{b.writeVarInt(p.entity());b.writeByte(p.part());},b->new VintageAction(b.readVarInt(),b.readUnsignedByte()),(p,s)->{
            var c=s.get();c.enqueueWork(()->{var player=c.getSender();if(player==null)return;var hit=VintagePicking.select(player);
             if(hit!=null&&hit.entity().getId()==p.entity()&&hit.part()==p.part())hit.entity().interactPart(player,p.part());});c.setPacketHandled(true);
        },Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(4,PickupAction.class,(p,b)->{b.writeVarInt(p.entity());b.writeByte(p.part());},b->new PickupAction(b.readVarInt(),b.readUnsignedByte()),(p,s)->{
            var c=s.get();c.enqueueWork(()->{var player=c.getSender();if(player==null)return;var hit=PickupPicking.select(player);
             if(hit!=null&&hit.entity().getId()==p.entity()&&hit.part()==p.part())hit.entity().interactPart(player,p.part());});c.setPacketHandled(true);
        },Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3,PartAction.class,(p,b)->{b.writeVarInt(p.entity());b.writeByte(p.part());},
          b->new PartAction(b.readVarInt(),b.readUnsignedByte()),(p,s)->{
            var c=s.get();c.enqueueWork(()->{
                var player=c.getSender();if(player==null)return;
                var hit=SnowmobilePicking.select(player);
                if(hit==null||hit.entity().getId()!=p.entity()||hit.part()!=p.part())return;
                var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
                if(hit.entity() instanceof SnowmobileEntity sled)sled.interactPart(player,p.part(),hand);
                else if(hit.entity() instanceof SnowTrailer trailer&&p.part()==SnowmobilePicking.TRAILER)trailer.interact(player,hand);
            });c.setPacketHandled(true);
          },Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2,CableVisualData.CarSnapshot.class,(p,b)->{
          b.writeUtf(p.dimension());b.writeVarInt(p.cars().size());
          for(var car:p.cars()){b.writeVarInt(car.entityId());b.writeUUID(car.uuid());b.writeDouble(car.pos().x);b.writeDouble(car.pos().y);b.writeDouble(car.pos().z);b.writeFloat(car.yaw());b.writeVarInt(car.number());b.writeByte(car.side());b.writeFloat(car.door());b.writeBoolean(car.chair());b.writeFloat(car.hang());}
        },b->{String dim=b.readUtf(256);int count=b.readVarInt();if(count<0||count>128)throw new IllegalArgumentException("Invalid car snapshot");var list=new java.util.ArrayList<CableVisualData.CarVisual>();for(int i=0;i<count;i++)list.add(new CableVisualData.CarVisual(b.readVarInt(),b.readUUID(),new net.minecraft.world.phys.Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat(),b.readVarInt(),b.readUnsignedByte(),b.readFloat(),b.readBoolean(),b.readFloat()));return new CableVisualData.CarSnapshot(dim,list);
        },(p,s)->{var c=s.get();c.enqueueWork(()->CableVisualData.carSnapshot=p);c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));

        CHANNEL.registerMessage(1,CableVisualData.Snapshot.class,(p,b)->{
            b.writeUtf(p.dimension());b.writeVarInt(p.spans().size());
            for(var s:p.spans()){b.writeDouble(s.a().x);b.writeDouble(s.a().y);b.writeDouble(s.a().z);b.writeDouble(s.b().x);b.writeDouble(s.b().y);b.writeDouble(s.b().z);b.writeByte(s.kind());}
        },b->{String dim=b.readUtf(256);int count=b.readVarInt();if(count<0||count>4096)throw new IllegalArgumentException("Invalid cable snapshot");var spans=new java.util.ArrayList<CableVisualData.Span>();
            for(int i=0;i<count;i++)spans.add(new CableVisualData.Span(new net.minecraft.world.phys.Vec3(b.readDouble(),b.readDouble(),b.readDouble()),new net.minecraft.world.phys.Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readUnsignedByte()));
            return new CableVisualData.Snapshot(dim,spans);
        },(p,s)->{var c=s.get();c.enqueueWork(()->CableVisualData.snapshot=p);c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(0,Input.class,(p,b)->b.writeByte(p.keys()),b->new Input(b.readUnsignedByte()),(p,s)->{
            NetworkEvent.Context c=s.get();
            c.enqueueWork(()->{var sender=c.getSender();if(sender!=null){if(sender.getVehicle() instanceof SnowmobileEntity e)e.input(sender,p.keys());else if(sender.getVehicle() instanceof AlpineEntity e)e.input(sender,p.keys());else if(sender.getVehicle() instanceof FrostlineEntity e)e.input(sender,p.keys());else if(sender.getVehicle() instanceof PickupEntity e)e.input(sender,p.keys());else if(sender.getVehicle() instanceof VintageEntity e)e.input(sender,p.keys());else if(sender.getVehicle() instanceof com.daldon.skiing.multimedia.ShelterPassenger a)a.input(sender,p.keys());}});
            c.setPacketHandled(true);
        },Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}

