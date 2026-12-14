package com.skd.enchantersbench.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import com.skd.enchantersbench.EnchantersBench;
import com.skd.enchantersbench.block.entity.BookAnimationBlockEntity;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The base renderer for the floating books. It is a port of the vanilla enchanting table book renderer.
 */
public abstract class BookRenderer<T extends BookAnimationBlockEntity> implements BlockEntityRenderer<T, BookRenderState> {

    protected final BookModel model;

    private final SpriteGetter sprites;

    private final SpriteId texture;

    protected BookRenderer(BlockEntityRendererProvider.Context context, String textureName) {

        this.model = new BookModel(context.bakeLayer(ModelLayers.BOOK));
        this.sprites = context.sprites();
        this.texture = Sheets.BLOCK_ENTITIES_MAPPER.apply(Identifier.fromNamespaceAndPath(EnchantersBench.MODID, textureName));
    }

    @Override
    public BookRenderState createRenderState() {

        return new BookRenderState();
    }

    /**
     * Gets the texture of the book. Subclasses can change it based on the state of the block entity.
     */
    protected SpriteId getTexture(T blockEntity) {

        return this.texture;
    }

    @Override
    public void extractRenderState(T blockEntity, BookRenderState state, float partialTick, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress) {

        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);

        final float ticks = blockEntity.tickCount + partialTick;

        float rotation = blockEntity.bookRotation - blockEntity.bookRotationPrev;

        while (rotation >= (float) Math.PI) {

            rotation -= (float) (Math.PI * 2);
        }

        while (rotation < -(float) Math.PI) {

            rotation += (float) (Math.PI * 2);
        }

        state.time = ticks;
        state.yRot = blockEntity.bookRotationPrev + rotation * partialTick;

        final float flipA = blockEntity.pageFlipPrev + (blockEntity.pageFlip - blockEntity.pageFlipPrev) * partialTick + 0.25F;
        final float flipB = blockEntity.pageFlipPrev + (blockEntity.pageFlip - blockEntity.pageFlipPrev) * partialTick + 0.75F;

        state.flip1 = Mth.clamp(Mth.frac(flipA) * 1.6F - 0.3F, 0.0F, 1.0F);
        state.flip2 = Mth.clamp(Mth.frac(flipB) * 1.6F - 0.3F, 0.0F, 1.0F);
        state.open = blockEntity.bookSpreadPrev + (blockEntity.bookSpread - blockEntity.bookSpreadPrev) * partialTick;
        state.height = this.getHeightOffset(blockEntity);
        state.color = this.getColor(blockEntity);
        state.sprite = this.getTexture(blockEntity);
    }

    @Override
    public void submit(BookRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {

        poseStack.pushPose();

        poseStack.translate(0.5F, state.height, 0.5F);
        poseStack.translate(0.0F, 0.1F + Mth.sin(state.time * 0.1F) * 0.01F, 0.0F);

        poseStack.mulPose(Axis.YP.rotation(-state.yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(80.0F));

        final BookModel.State bookState = BookModel.State.forAnimation(state.time, state.flip1, state.flip2, state.open);

        submitNodeCollector.submitModel(this.model, bookState, poseStack, state.lightCoords, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                state.color, state.sprite, this.sprites, 0, state.breakProgress);

        poseStack.popPose();
    }

    /**
     * Gets the height of the book above the block.
     */
    protected abstract float getHeightOffset(T blockEntity);

    /**
     * Gets the color used to tint the book. White means no tint.
     */
    protected int getColor(T blockEntity) {

        return -1;
    }
}
