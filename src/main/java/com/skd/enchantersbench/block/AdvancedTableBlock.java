package com.skd.enchantersbench.block;

import org.jetbrains.annotations.Nullable;

import com.skd.enchantersbench.EnchantersBench;
import com.skd.enchantersbench.ModObjects;
import com.skd.enchantersbench.block.entity.AdvancedTableBlockEntity;
import com.skd.enchantersbench.inventory.AdvancedTableMenu;

import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.FabricScreenHandlerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The advanced enchanting table. This block holds the enchanting GUI.
 */
public class AdvancedTableBlock extends BaseEntityBlock {

    protected static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 12.0D, 16.0D);

    public AdvancedTableBlock(BlockBehaviour.Properties properties) {

        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {

        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {

        return SHAPE;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {

        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {

        return new AdvancedTableBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {

        return level.isClientSide ? createTickerHelper(type, ModObjects.ADVANCED_TABLE_BLOCK_ENTITY, AdvancedTableBlockEntity::bookAnimationTick) : null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

        if (!level.isClientSide) {

            player.openMenu(state.getMenuProvider(level, pos));
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {

        return new TableMenuProvider(pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {

        if (!state.is(newState.getBlock())) {

            dropContents(level, pos);
        }

        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    /**
     * Drops the contents of every player inventory held by the table.
     */
    public static void dropContents(Level level, BlockPos pos) {

        final BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof AdvancedTableBlockEntity table) {

            table.dropInventories();
        }
    }

    /**
     * The menu factory of the table. It sends the position of the block to the client along with the menu.
     */
    private static final class TableMenuProvider implements ExtendedScreenHandlerFactory, FabricScreenHandlerFactory {

        private final BlockPos pos;

        private TableMenuProvider(BlockPos pos) {

            this.pos = pos;
        }

        @Override
        public Component getDisplayName() {

            return Component.translatable("container." + EnchantersBench.MODID + ".advanced_table");
        }

        @Override
        public AdvancedTableMenu createMenu(int containerId, Inventory playerInventory, Player player) {

            return new AdvancedTableMenu(containerId, playerInventory, this.pos);
        }

        @Override
        public void writeScreenOpeningData(ServerPlayer player, FriendlyByteBuf buffer) {

            buffer.writeBlockPos(this.pos);
        }

        @Override
        public boolean shouldCloseCurrentScreen() {

            return false;
        }
    }
}
