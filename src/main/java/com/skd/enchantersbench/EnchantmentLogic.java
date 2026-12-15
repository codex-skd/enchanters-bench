package com.skd.enchantersbench;

import java.util.ArrayList;
import java.util.List;

import com.skd.enchantersbench.api.event.AvailableEnchantmentsEvent;
import com.skd.enchantersbench.api.event.EnchantmentCostEvent;
import com.skd.enchantersbench.block.EnchantPowerProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/**
 * Contains the shared logic used by the advanced enchanting table. This is the port of the original EnchLogic class.
 */
public final class EnchantmentLogic {

    /**
     * Checks if a stack can be put into the advanced table.
     */
    public static final Predicate<ItemStack> TEST_ENCHANTABILITY = stack -> !Blacklist.isItemBlacklisted(stack) && canEnchant(stack);

    private EnchantmentLogic() {
    }

    /**
     * Calculates the cost of applying an enchantment at a specific level.
     */
    public static int calculateNewEnchCost(Enchantment enchantment, int level) {

        // Base cost is equal to roughly 2.5 levels of EXP.
        double cost = EnchantersConfig.baseCost();

        // Cost is multiplied based on the rarity of the enchant. Rarer enchantments have a lower weight, so a lower
        // weight results in a higher cost.
        cost *= Math.max(11 - enchantment.getRarity().getWeight(), 1);

        // Linear cost increase based on level.
        cost *= level;

        // The cost factor is applied. Default is 1.5.
        cost *= EnchantersConfig.costFactor();

        // Curses cost even more to apply.
        if (enchantment.isCurse()) {

            cost *= EnchantersConfig.curseFactor();
        }

        // Treasures cost more to apply.
        else if (enchantment.isTreasureOnly()) {

            cost *= EnchantersConfig.treasureFactor();
        }

        final EnchantmentCostEvent event = new EnchantmentCostEvent((int) cost, enchantment, level);
        EnchantmentCostEvent.EVENT.invoker().onEnchantmentCost(event);
        return event.getCost();
    }

    /**
     * Gets every enchantment which is valid for the given stack at the given position.
     */
    public static List<Enchantment> getValidEnchantments(ItemStack stack, Level world, BlockPos pos) {

        final List<Enchantment> enchList = new ArrayList<>();

        if (!stack.isEmpty() && canEnchant(stack)) {

            // Books can hold any enchantment, which is how the vanilla enchanting table treats them.
            final boolean isBook = stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK);

            for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT.stream().toList()) {

                if (Blacklist.isEnchantmentBlacklisted(enchantmentKey(enchantment)) || (!isBook && !enchantment.canEnchant(stack))) {

                    continue;
                }

                if (!enchantment.isTreasureOnly() || isCurse(world, enchantment) || isTreasuresAvailable(world, pos, pos.below())) {

                    enchList.add(enchantment);
                }
            }
        }

        final AvailableEnchantmentsEvent event = new AvailableEnchantmentsEvent(stack, enchList);
        AvailableEnchantmentsEvent.EVENT.invoker().onAvailableEnchantments(event);
        return event.getEnchantments();
    }

    /**
     * Gets the registry name of an enchantment. Vanilla and modded enchantments always have a key.
     */
    public static ResourceLocation enchantmentKey(Enchantment enchantment) {

        return BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
    }

    /**
     * Checks if the stack can be enchanted at all. Books and enchanted books always count.
     */
    private static boolean canEnchant(ItemStack stack) {

        return stack.isEnchantable() || stack.isEnchanted() || stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK);
    }

    /**
     * Curses can only be applied during a wiked night, a night with a full moon around midnight.
     */
    public static boolean isCurse(Level world, Enchantment enchantment) {

        return enchantment.isCurse() && isWikedNight(world);
    }

    /**
     * Treasure enchantments require a floor made of precious materials and daylight.
     */
    public static boolean isTreasuresAvailable(Level world, BlockPos pos, BlockPos down) {

        if (!world.isDay()) {

            return false;
        }

        for (int x = -1; x <= 1; x++) {

            for (int z = -1; z <= 1; z++) {

                final BlockPos currentPos = down.offset(x, 0, z);

                if (!world.getBlockState(currentPos).is(BlockTags.BEACON_BASE_BLOCKS)) {

                    return false;
                }
            }
        }

        return true;
    }

    /**
     * A wiked night is a night with a full moon close to midnight.
     */
    public static boolean isWikedNight(Level world) {

        final float skyAngle = world.getTimeOfDay(1f);
        final boolean isNightRange = skyAngle > 0.40 && skyAngle < 0.60;

        return world.getMoonPhase() == 0 && isNightRange;
    }

    // The following code was adapted from OpenModsLib https://github.com/OpenMods/OpenModsLib
    public static int getExperience(Player player) {

        return (int) (getExperienceForLevels(player.experienceLevel) + player.experienceProgress * player.getXpNeededForNextLevel());
    }

    public static void removeExperience(Player player, int amount) {

        addExperience(player, -amount);
    }

    public static void addExperience(Player player, int amount) {

        player.giveExperiencePoints(amount);
    }

    public static int getExperienceForLevels(int level) {

        if (level == 0) {

            return 0;
        }

        if (level > 0 && level < 17) {

            return level * level + 6 * level;
        }

        else if (level > 16 && level < 32) {

            return (int) (2.5 * level * level - 40.5 * level + 360);
        }

        return (int) (4.5 * level * level - 162.5 * level + 2220);
    }

    public static int getLevelForExperience(int experience) {

        int level = 0;

        while (getExperienceForLevels(level) <= experience) {

            level++;
        }

        return level - 1;
    }

    /**
     * Calculates the enchanting power given by the bookshelves around the given position. This uses the same rules as
     * the vanilla enchanting table, with the addition that blocks implementing {@link EnchantPowerProvider} can
     * provide their own amount of power.
     */
    public static float getEnchantingPower(Level level, BlockPos pos) {

        float power = 0;

        for (BlockPos offset : EnchantmentTableBlock.BOOKSHELF_OFFSETS) {

            final BlockPos shelfPos = pos.offset(offset);
            final BlockState shelfState = level.getBlockState(shelfPos);
            final float bonus = getEnchantPowerBonus(level, shelfPos, shelfState);

            if (bonus == 0) {

                continue;
            }

            final BlockPos transmitterPos = pos.offset(offset.getX() / 2, offset.getY(), offset.getZ() / 2);

            if (level.getBlockState(transmitterPos).is(BlockTags.ENCHANTMENT_POWER_TRANSMITTER)) {

                power += bonus;
            }
        }

        return power;
    }

    /**
     * Gets the enchanting power a single block provides. Blocks which implement {@link EnchantPowerProvider} can use
     * a custom amount, while anything in the vanilla power provider tag gives one point. This mirrors the Forge
     * hook that the original mod was built against.
     */
    private static float getEnchantPowerBonus(Level level, BlockPos pos, BlockState state) {

        if (state.getBlock() instanceof EnchantPowerProvider provider) {

            return provider.getEnchantPowerBonus(state, level, pos);
        }

        return state.is(BlockTags.ENCHANTMENT_POWER_PROVIDER) ? 1.0F : 0.0F;
    }

    /**
     * Helper used to verify that the world is a server level.
     */
    public static boolean isServer(Level level) {

        return level instanceof ServerLevel;
    }

    /**
     * Checks if the stack prevents the armor it is on from being taken off, like the binding curse does.
     */
    public static boolean preventsArmorChange(ItemStack stack) {

        return !stack.isEmpty() && EnchantmentHelper.hasBindingCurse(stack);
    }
}
