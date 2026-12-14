package com.skd.enchantersbench.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * The block entity of a decorative floating book.
 */
public class DecorativeBookBlockEntity extends BookAnimationBlockEntity {

    private static final float MIN_HEIGHT = -0.35F;
    private static final float MAX_HEIGHT = 0.35F;
    private static final float STEP = 0.05F;

    private float height = 0F;
    private int color = 0xFFFFFFFF;

    public DecorativeBookBlockEntity(BlockPos pos, BlockState state) {

        super(com.skd.enchantersbench.ModObjects.DECORATIVE_BOOK_BLOCK_ENTITY.get(), pos, state);
    }

    public float getHeight() {

        return this.height;
    }

    public int getColor() {

        return this.color;
    }

    public void increaseHeight() {

        this.height = Math.min(this.height + STEP, MAX_HEIGHT);
        this.setChanged();
    }

    public void decreaseHeight() {

        this.height = Math.max(this.height - STEP, MIN_HEIGHT);
        this.setChanged();
    }

    @Override
    protected void saveAdditional(ValueOutput output) {

        super.saveAdditional(output);

        output.putFloat("Height", this.height);
        output.putInt("Color", this.color);
    }

    @Override
    protected void loadAdditional(ValueInput input) {

        super.loadAdditional(input);

        this.height = input.getFloatOr("Height", 0F);
        this.color = input.getIntOr("Color", 0xFFFFFFFF);
    }
}
