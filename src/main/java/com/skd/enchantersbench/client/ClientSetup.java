package com.skd.enchantersbench.client;

import com.skd.enchantersbench.ModObjects;
import com.skd.enchantersbench.client.gui.AdvancedTableScreen;
import com.skd.enchantersbench.client.render.AdvancedTableRenderer;
import com.skd.enchantersbench.client.render.DecorativeBookRenderer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/**
 * Client only setup for the mod.
 */
@Environment(EnvType.CLIENT)
public final class ClientSetup {

    private ClientSetup() {
    }

    public static void initialize() {

        MenuScreens.register(ModObjects.ADVANCED_TABLE_MENU, AdvancedTableScreen::new);

        BlockEntityRenderers.register(ModObjects.ADVANCED_TABLE_BLOCK_ENTITY, AdvancedTableRenderer::new);
        BlockEntityRenderers.register(ModObjects.DECORATIVE_BOOK_BLOCK_ENTITY, DecorativeBookRenderer::new);
    }
}
