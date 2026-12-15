package com.skd.enchantersbench;

import com.skd.enchantersbench.client.ClientSetup;

import net.fabricmc.api.ClientModInitializer;

/**
 * Client entrypoint of the mod. All client only classes are loaded from here so the dedicated server never touches
 * them.
 */
public class EnchantersBenchClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        ClientSetup.initialize();
    }
}
