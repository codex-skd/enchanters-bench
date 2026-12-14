package com.skd.enchantersbench;

import com.skd.enchantersbench.network.ModNetwork;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;

public class EnchantersBench implements ModInitializer {

    public static final String MODID = "enchanters_bench";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {

        LOGGER.info("Enchanter's Bench loading");

        // The config must be loaded before anything reads it, including the blacklist.
        EnchantersConfig.load();

        ModObjects.register();
        ModNetwork.register();

        // The blacklist only holds registry names, so it can be prepared as soon as the config is loaded.
        Blacklist.build();
    }
}
