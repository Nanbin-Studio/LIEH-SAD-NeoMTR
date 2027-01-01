package com.Nanbin.Registry.RegBlock;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Port of upstream {@code com.Nanbin.Registry.RegBlock.BlockFacingSlabBlock}
 * (1.20.1+mtr3, Yarn names): a {@link SlabBlock} that additionally carries horizontal facing.
 *
 * <p>Yarn {@code appendProperties} → 26.3 {@code createBlockStateDefinition};
 * Yarn {@code Properties.HORIZONTAL_FACING} → 26.3
 * {@link BlockStateProperties#HORIZONTAL_FACING}; Yarn {@code getPlacementState} → 26.3
 * {@code getStateForPlacement}. The slab type / waterlogged placement logic is kept untouched
 * from {@link SlabBlock#getStateForPlacement(BlockPlaceContext)} and only the facing is applied on
 * top, exactly like upstream.</p>
 */
public class BlockFacingSlabBlock extends SlabBlock {

    public BlockFacingSlabBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }
}
