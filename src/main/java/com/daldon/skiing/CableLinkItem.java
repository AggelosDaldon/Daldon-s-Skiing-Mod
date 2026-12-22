package com.daldon.skiing;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class CableLinkItem extends Item {
    public CableLinkItem(){super(new Properties().stacksTo(1));}
    static void msg(Player p,String s){p.displayClientMessage(Component.literal(s),true);}
    @Override public InteractionResult useOn(UseOnContext c){
        if(c.getLevel().getBlockEntity(c.getClickedPos()) instanceof CableControllerEntity controller){
            if(c.getLevel() instanceof ServerLevel l&&c.getPlayer()!=null){
                CompoundTag tag=c.getItemInHand().getOrCreateTag();
                if(!controller.allowed(c.getPlayer())){msg(c.getPlayer(),"Only the controller owner or an operator can bind it.");return InteractionResult.SUCCESS;}
                if(tag.hasUUID("BindRoute")&&l.dimension().location().toString().equals(tag.getString("BindDimension"))&&CableRoute.get(l).find(tag.getUUID("BindRoute"))!=null){
                    controller.bind(tag.getUUID("BindRoute"),controller.owner==null?c.getPlayer().getUUID():controller.owner);msg(c.getPlayer(),"Controller linked. Right-click console with empty hand.");
                }else msg(c.getPlayer(),"Right-click a linked anchor first.");
            }return InteractionResult.SUCCESS;
        }
        if(!(c.getLevel().getBlockState(c.getClickedPos()).getBlock() instanceof CableAnchorBlock b))return InteractionResult.PASS;
        if(!(c.getLevel() instanceof ServerLevel l)||c.getPlayer()==null)return InteractionResult.SUCCESS;
        Player p=c.getPlayer();ItemStack item=c.getItemInHand();CompoundTag t=item.getOrCreateTag();BlockPos pos=c.getClickedPos();
        if(!(l.getBlockEntity(pos) instanceof CableAnchorEntity a))return InteractionResult.FAIL;
        if(a.route!=null){
            if(p.isShiftKeyDown()&&p.hasPermissions(2)){CableService.remove(l,a.route);msg(p,"Route removed.");}
            else {t.putUUID("BindRoute",a.route);t.putString("BindDimension",l.dimension().location().toString());msg(p,"Route selected. Right-click a controller to bind.");}
            return InteractionResult.SUCCESS;
        }
        String dim=l.dimension().location().toString();
        List<CableRoute.Node> nodes=new ArrayList<>(dim.equals(t.getString("Dimension"))?CableRoute.decode(t.getList("Nodes",10)):List.of());
        if(nodes.isEmpty()&&!b.station){msg(p,"Start at a Cable Car Station.");return InteractionResult.SUCCESS;}
        if(nodes.size()>=CableRoute.MAX_NODES||nodes.stream().anyMatch(n->n.pos().equals(pos))){msg(p,"Too many or duplicate anchors.");return InteractionResult.SUCCESS;}
        if(!nodes.isEmpty()){BlockPos prev=nodes.get(nodes.size()-1).pos();double dist=Vec3.atCenterOf(prev).distanceTo(Vec3.atCenterOf(pos));if(dist<8||dist>CableRoute.MAX_SPAN){msg(p,"Anchor spacing must be 8–256 blocks.");return InteractionResult.SUCCESS;}}
        if(p.isShiftKeyDown()&&!b.station){msg(p,"Finish at a station, not a support.");return InteractionResult.SUCCESS;}
        nodes.add(new CableRoute.Node(pos,b.station));
        if(p.isShiftKeyDown()&&nodes.size()>=2){
            String error=CableService.create(l,nodes);
            if(error==null){if(l.getBlockEntity(pos) instanceof CableAnchorEntity linked&&linked.route!=null){t.putUUID("BindRoute",linked.route);t.putString("BindDimension",dim);}item.removeTagKey("Nodes");item.removeTagKey("Dimension");msg(p,"Cable route built! Bind a controller and start the line.");}
            else msg(p,error);
        }else{t.put("Nodes",CableRoute.encode(nodes));t.putString("Dimension",dim);msg(p,"Anchor "+nodes.size()+" added. Shift-right-click final station to finish.");}
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
        ItemStack s=p.getItemInHand(hand);
        if(p.isShiftKeyDown()){if(!l.isClientSide){s.removeTagKey("Nodes");s.removeTagKey("Dimension");msg(p,"Selection cleared.");}return InteractionResultHolder.sidedSuccess(s,l.isClientSide);}
        return InteractionResultHolder.pass(s);
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){
        lines.add(Component.literal("Right-click stations/supports in order."));
        lines.add(Component.literal("Shift-right-click final station to build."));
        lines.add(Component.literal("Shift-right-click air to reset."));
    }
}
