package com.skd.enchantersbench;

import com.skd.enchantersbench.network.ModNetwork;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(EnchantersBench.MODID)
public class EnchantersBench {

    public static final String MODID = "enchanters_bench";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EnchantersBench(FMLJavaModLoadingContext context) {

        LOGGER.info("Enchanter's Bench loading");

        final BusGroup modBusGroup = context.getModBusGroup();

        ModObjects.register(modBusGroup);
        ModNetwork.register(modBusGroup);
        context.registerConfig(ModConfig.Type.COMMON, EnchantersConfig.SPEC);

        FMLCommonSetupEvent.getBus(modBusGroup).addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

        // The blacklist only holds registry names, so it can be prepared as soon as the config is loaded.
        Blacklist.build();
    }
}
