package com.skd.enchantersbench;

import java.util.ArrayList;
import java.util.List;

import com.skd.enchantersbench.api.event.AvailableEnchantmentsEvent;
import com.skd.enchantersbench.api.event.EnchantmentCostEvent;
import com.skd.enchantersbench.block.EnchantPowerProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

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
    public static int calculateNewEnchCost(Holder<Enchantment> enchantment, int level) {

        // Base cost is equal to roughly 2.5 levels of EXP.
        double cost = EnchantersConfig.baseCost();

        // Cost is multiplied based on the rarity of the enchant. Rarer enchantments have a lower weight, so a lower
        // weight results in a higher cost.
        cost *= Math.max(11 - enchantment.value().getWeight(), 1);

        // Linear cost increase based on level.
        cost *= level;

        // The cost factor is applied. Default is 1.5.
        cost *= EnchantersConfig.costFactor();

        // Curses cost even more to apply.
        if (enchantment.is(EnchantmentTags.CURSE)) {

            cost *= EnchantersConfig.curseFactor();
        }

        // Treasures cost more to apply.
        else if (enchantment.is(EnchantmentTags.TREASURE)) {

            cost *= EnchantersConfig.treasureFactor();
        }

        final EnchantmentCostEvent event = new EnchantmentCostEvent((int) cost, enchantment, level);
        EnchantmentCostEvent.EVENT.invoker().onEnchantmentCost(event);
        return event.getCost();
    }

    /**
     * Gets every enchantment which is valid for the given stack at the given position.
     */
    public static List<Holder<Enchantment>> getValidEnchantments(ItemStack stack, Level world, BlockPos pos) {

        final List<Holder<Enchantment>> enchList = new ArrayList<>();

        if (!stack.isEmpty() && canEnchant(stack)) {

            for (Holder<Enchantment> enchantment : world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().toList()) {

                if (Blacklist.isEnchantmentBlacklisted(enchantmentKey(enchantment)) || !supportsEnchantment(stack, enchantment)) {

                    continue;
                }

                if (!enchantment.is(EnchantmentTags.TREASURE) || isCurse(world, enchantment, pos) || isTreasuresAvailable(world, pos, pos.below())) {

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
    public static Identifier enchantmentKey(Holder<Enchantment> enchantment) {

        return enchantment.unwrapKey().map(key -> key.identifier()).orElse(null);
    }

    /**
     * Checks if the stack can be enchanted at all. Books and enchanted books always count.
     */
    private static boolean canEnchant(ItemStack stack) {

        return stack.isEnchantable() || stack.isEnchanted() || stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK);
    }

    /**
     * Checks if the given enchantment can be applied to the stack. Books accept every enchantment, just like the
     * vanilla enchanting table.
     */
    private static boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {

        return stack.is(Items.BOOK) || stack.is(Items.ENCHANTED_BOOK) || enchantment.value().canEnchant(stack);
    }

    /**
     * Curses can only be applied during a wiked night, a night with a full moon around midnight.
     */
    public static boolean isCurse(Level world, Holder<Enchantment> enchantment, BlockPos pos) {

        return enchantment.is(EnchantmentTags.CURSE) && isWikedNight(world, pos);
    }

    /**
     * Treasure enchantments require a floor made of precious materials and daylight.
     */
    public static boolean isTreasuresAvailable(Level world, BlockPos pos, BlockPos down) {

        if (!isDay(world, pos)) {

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

        return isWikedNight(world, BlockPos.ZERO);
    }

    public static boolean isWikedNight(Level world, BlockPos pos) {

        final float skyAngle = getSkyAngle(world, pos);
        final boolean isNightRange = skyAngle > 0.40 && skyAngle < 0.60;
        final MoonPhase moonPhase = world.environmentAttributes().getValue(EnvironmentAttributes.MOON_PHASE, Vec3.atCenterOf(pos));

        return moonPhase == MoonPhase.FULL_MOON && isNightRange;
    }

    /**
     * Checks if it is currently daytime at the given position. This replaces the old Level#isDay check, which no longer
     * exists in this version of the game.
     */
    private static boolean isDay(Level world, BlockPos pos) {

        final float skyAngle = getSkyAngle(world, pos);

        return skyAngle < 0.25F || skyAngle >= 0.75F;
    }

    /**
     * Gets the angle of the sky as a value between 0 and 1, where 0 is noon and 0.5 is midnight. This matches the value
     * returned by Level#getTimeOfDay in older versions of the game.
     */
    private static float getSkyAngle(Level world, BlockPos pos) {

        return world.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, Vec3.atCenterOf(pos)) / 360F;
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
     * the vanilla enchanting table.
     */
    public static float getEnchantingPower(Level level, BlockPos pos) {

        float power = 0;

        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {

            final BlockPos shelfPos = pos.offset(offset);
            final BlockState shelfState = level.getBlockState(shelfPos);

            final float bonus;

            if (shelfState.getBlock() instanceof EnchantPowerProvider provider) {

                bonus = provider.getEnchantPowerBonus(shelfState, level, shelfPos);
            }

            else if (shelfState.is(BlockTags.ENCHANTMENT_POWER_PROVIDER)) {

                bonus = 1.0F;
            }

            else {

                continue;
            }

            if (bonus > 0 && level.isEmptyBlock(shelfPos.above())) {

                power += bonus;
            }
        }

        return power;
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

        return !stack.isEmpty() && EnchantmentHelper.has(stack, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
    }
}
