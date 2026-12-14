package com.skd.enchantersbench.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;

/**
 * The render state of a floating book. All the values needed to render the book are extracted from the block entity
 * before the render pass starts.
 */
public class BookRenderState extends BlockEntityRenderState {

    public float time;
    public float yRot;
    public float flip1;
    public float flip2;
    public float open;
    public float height;
    public int color = -1;
    public SpriteId sprite;
}
