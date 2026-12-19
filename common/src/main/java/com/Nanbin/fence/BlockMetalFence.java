package com.Nanbin.fence;

import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockMetalFence extends TallFenceBlockBase {

    public BlockMetalFence(BlockBehaviour.Properties properties) {
        super(properties, TallFenceFamily.METAL);
    }
}
