package com.Nanbin.Registry.RegBlock;

import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Port of upstream {@code com.Nanbin.Registry.RegBlock.BlockStationColorCeiling} (1.20.1+mtr3).
 *
 * <p>Same geometry and facing behaviour as {@link BlockCeiling}. Upstream's
 * {@code appendTooltip} (key {@code tooltip.mtr.station_color}) cannot live on the block in
 * 26.3; it is provided by {@link ItemStationEnchantedBlock} instead. The station-colour tint
 * itself is registered client-side in {@link StationClient#init()}.</p>
 */
public class BlockStationColorCeiling extends BlockDirectionalMapper {

    public BlockStationColorCeiling(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 5, 16, state.getValue(FACING));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}
