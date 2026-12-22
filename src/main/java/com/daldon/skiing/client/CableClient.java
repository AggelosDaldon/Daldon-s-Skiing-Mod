package com.daldon.skiing.client;
import com.daldon.skiing.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Skiing.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class CableClient {
    @SubscribeEvent public static void setup(net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e){e.enqueueWork(()->net.minecraft.client.gui.screens.MenuScreens.register(Skiing.CONTROL_MENU.get(),CableControlScreen::new));}
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
        e.registerEntityRenderer(Skiing.CABLE_CABIN.get(),CableCabinRenderer::new);
        e.registerBlockEntityRenderer(Skiing.CABLE_ANCHOR_ENTITY.get(),CableAnchorRenderer::new);
        e.registerBlockEntityRenderer(Skiing.CONTROLLER_ENTITY.get(),CableDisplayRenderer::new);
    }
}
