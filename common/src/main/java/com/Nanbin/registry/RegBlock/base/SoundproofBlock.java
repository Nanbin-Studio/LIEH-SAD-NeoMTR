package com.Nanbin.Registry.RegBlock.base;

import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

public abstract class SoundproofBlock extends BlockDirectionalMapper {
    public SoundproofBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
