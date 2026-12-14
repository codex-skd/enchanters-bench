package com.skd.enchantersbench.client;

import com.skd.enchantersbench.client.gui.GuideBookScreen;

import net.minecraft.client.Minecraft;

/**
 * Client only helper which opens the guide book screen. It is only referenced from the client branch of the item, so
 * the screen class is never loaded on a dedicated server.
 */
public final class GuideBookOpener {

    private GuideBookOpener() {
    }

    public static void open() {

        Minecraft.getInstance().setScreenAndShow(new GuideBookScreen());
    }
}
