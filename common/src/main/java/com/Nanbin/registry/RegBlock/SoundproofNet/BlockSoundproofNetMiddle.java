package com.Nanbin.Registry.RegBlock.SoundproofNet;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.Nanbin.Registry.RegBlock.base.SoundproofBlock;

/**
 * Port of upstream {@code com.Nanbin.Registry.RegBlock.SoundproofNet.BlockSoundproofNetMiddle}
 * ({@code soundproofnet_up}).
 */
public class BlockSoundproofNetMiddle extends SoundproofBlock {

    public BlockSoundproofNetMiddle(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
        final Direction facing = state.getValue(FACING);
        final VoxelShape shape1 = IBlock.getVoxelShapeByDirection(1, 13, 0, 15, 14, 16, facing);
        final VoxelShape shape2 = IBlock.getVoxelShapeByDirection(0, 13, 0, 1, 14, 16, facing);
        final VoxelShape shape3 = IBlock.getVoxelShapeByDirection(15, 13, 0, 16, 14, 16, facing);
        return Shapes.or(shape1, shape2, shape3);
    }
}
