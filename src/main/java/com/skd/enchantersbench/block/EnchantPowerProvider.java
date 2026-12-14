package com.skd.enchantersbench.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Implemented by blocks which provide a custom amount of enchanting power to the advanced enchanting table.
 */
public interface EnchantPowerProvider {

    /**
     * Gets the amount of enchanting power this block provides.
     */
    float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos);
}
