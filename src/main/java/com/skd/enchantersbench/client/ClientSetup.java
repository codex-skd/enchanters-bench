package com.skd.enchantersbench.client;

import com.skd.enchantersbench.ModObjects;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client only setup for the mod.
 */
@Mod.EventBusSubscriber(modid = com.skd.enchantersbench.EnchantersBench.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {

        event.enqueueWork(() -> {

            MenuScreens.register(ModObjects.ADVANCED_TABLE_MENU.get(), com.skd.enchantersbench.client.gui.AdvancedTableScreen::new);

            BlockEntityRenderers.register(ModObjects.ADVANCED_TABLE_BLOCK_ENTITY.get(), com.skd.enchantersbench.client.render.AdvancedTableRenderer::new);
            BlockEntityRenderers.register(ModObjects.DECORATIVE_BOOK_BLOCK_ENTITY.get(), com.skd.enchantersbench.client.render.DecorativeBookRenderer::new);
        });
    }
}
