package com.Nanbin.Registry.RegBlock;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * Port of upstream {@code com.Nanbin.Registry.RegBlock.BlockFacingBlock}
 * (1.20.1+mtr3, Yarn names).
 *
 * <p>Upstream extended Yarn {@code HorizontalFacingBlock} and overrode
 * {@code appendProperties} to add {@code FACING}, and {@code getPlacementState} to face the player.
 * In 26.3 {@link HorizontalDirectionalBlock} only carries {@code rotate}/{@code mirror} for
 * {@link #FACING}; it no longer adds the property or a placement state itself, so both overrides
 * live here. {@code ctx.getHorizontalPlayerFacing().getOpposite()} maps to
 * {@code context.getHorizontalDirection().getOpposite()}.</p>
 *
 * <p>Upstream's {@code getPistonBehavior -> PistonBehavior.PUSH_ONLY} has no per-block override
 * hook on 26.3's {@code BlockBehaviour}; the equivalent {@code PushReaction.PUSH} is passed through
 * {@code BlockBehaviour.Properties#pushReaction} in {@link Blocks}.</p>
 */
public class BlockFacingBlock extends HorizontalDirectionalBlock {

    public BlockFacingBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
}
