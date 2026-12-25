package com.daldon.skiing.multimedia;
import com.daldon.skiing.CargoMenu;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.Predicate;
/** Persist separate storage for future camper and roof-tent doors. Capacities are provisional pending models. */
public final class ModuleInventory {
 public enum Compartment { CAMPER_LEFT(9),CAMPER_RIGHT(9),CAMPER_INTERIOR(54),CAMPER_ROOF(27),TENT_STORAGE(9),SKI_RACK(1);public final int slots;Compartment(int slots){this.slots=slots;}}
 private final Entity car;private final MultimediaState state;private final EnumMap<Compartment,SimpleContainer> storage=new EnumMap<>(Compartment.class);
 public ModuleInventory(Entity car,MultimediaState state){this.car=car;this.state=state;for(var c:Compartment.values()){SimpleContainer box=c==Compartment.SKI_RACK?new SimpleContainer(1){@Override public boolean canPlaceItem(int slot,net.minecraft.world.item.ItemStack stack){return isSkiGear(stack);}}:new SimpleContainer(c.slots);storage.put(c,box);box.addListener(v->{state.setStage(c,stage(c));if(c==Compartment.SKI_RACK)state.setRackItem(box.getItem(0));});}}
 public static boolean isSkiGear(net.minecraft.world.item.ItemStack stack){var id=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());return id!=null&&id.getNamespace().equals(com.daldon.skiing.Skiing.ID)&&(id.getPath().endsWith("skis")||id.getPath().endsWith("snowboard"));}
 public SimpleContainer get(Compartment c){return storage.get(c);}
 public boolean empty(MultimediaState.Feature feature){for(var c:Compartment.values())if((c==Compartment.TENT_STORAGE)==(feature==MultimediaState.Feature.ROOF_TENT)&&!get(c).isEmpty())return false;return true;}
 private boolean installed(Compartment c){return state.installed(c==Compartment.TENT_STORAGE?MultimediaState.Feature.ROOF_TENT:MultimediaState.Feature.CAMPER);}
 public void open(ServerPlayer p,Compartment c,Predicate<ServerPlayer> access){if(installed(c)&&access.test(p)&&!car.isRemoved())CargoMenu.open(p,get(c),c.slots,()->!car.isRemoved()&&installed(c)&&access.test(p),c.name().replace('_',' '));}
 public int stage(Compartment c){SimpleContainer container=get(c);int count=0;for(int i=0;i<container.getContainerSize();i++)if(!container.getItem(i).isEmpty())count++;return count==0?0:Math.min(3,(count*3+container.getContainerSize()-1)/container.getContainerSize());}
 public void crafting(ServerPlayer p,MultimediaState.Feature feature,Predicate<ServerPlayer> access){if(!state.installed(feature)||!access.test(p))return;p.openMenu(new SimpleMenuProvider((id,inv,user)->new CraftingMenu(id,inv,ContainerLevelAccess.create(car.level(),car.blockPosition())){@Override public boolean stillValid(net.minecraft.world.entity.player.Player user){return user==p&&!car.isRemoved()&&state.installed(feature)&&access.test(p);}},Component.translatable("container.crafting")));}
 public void save(CompoundTag t){CompoundTag out=new CompoundTag();for(var c:Compartment.values())out.put(c.name(),CargoMenu.save(get(c)));t.put("ModuleInventories",out);}
 public void load(CompoundTag t){CompoundTag src=t.getCompound("ModuleInventories");for(var c:Compartment.values())CargoMenu.load(get(c),src.getList(c.name(),10));}
 public void drop(){for(var c:Compartment.values())Containers.dropContents(car.level(),car,get(c));}
}
