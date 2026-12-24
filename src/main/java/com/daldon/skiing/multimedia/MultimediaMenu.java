package com.daldon.skiing.multimedia;
import com.daldon.skiing.Skiing;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
public final class MultimediaMenu extends AbstractContainerMenu {
 public final MultimediaState state;
 public MultimediaMenu(int id,Inventory inv,FriendlyByteBuf b){this(id,inv,MultimediaState.of(inv.player.level().getEntity(b.readVarInt())));}
 public MultimediaMenu(int id,Inventory inv,MultimediaState state){super(Skiing.MULTIMEDIA_MENU.get(),id);this.state=state;}
 @Override public boolean stillValid(Player p){return state!=null&&state.mayUse(p);}
 @Override public ItemStack quickMoveStack(Player p,int i){return ItemStack.EMPTY;}
}
