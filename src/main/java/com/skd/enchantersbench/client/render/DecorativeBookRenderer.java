package com.skd.enchantersbench.client.render;

import com.skd.enchantersbench.EnchantersBench;
import com.skd.enchantersbench.block.DecorativeBookBlock;
import com.skd.enchantersbench.block.DecorativeBookVariant;
import com.skd.enchantersbench.block.entity.DecorativeBookBlockEntity;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;

/**
 * The renderer of the decorative books. The texture depends on the variant of the block.
 */
public class DecorativeBookRenderer extends BookRenderer<DecorativeBookBlockEntity> {

    public DecorativeBookRenderer(BlockEntityRendererProvider.Context context) {

        super(context, "bench_book");
    }

    @Override
    protected SpriteId getTexture(DecorativeBookBlockEntity blockEntity) {

        final DecorativeBookVariant variant = blockEntity.getBlockState().getValue(DecorativeBookBlock.VARIANT);

        if (variant == DecorativeBookVariant.VANILLA) {

            // The vanilla variant reuses the game's own book texture.
            return EnchantTableRenderer.BOOK_TEXTURE;
        }

        return Sheets.BLOCK_ENTITIES_MAPPER.apply(Identifier.fromNamespaceAndPath(EnchantersBench.MODID, variant.getSerializedName() + "_book"));
    }

    @Override
    protected float getHeightOffset(DecorativeBookBlockEntity blockEntity) {

        return 0.75F + blockEntity.getHeight();
    }

    @Override
    protected int getColor(DecorativeBookBlockEntity blockEntity) {

        return blockEntity.getColor();
    }
}
