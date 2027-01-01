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
 * Port of upstream {@code com.Nanbin.Registry.RegBlock.SoundproofNet.BlockSoundproofNetTop}.
 */
public class BlockSoundproofNetTop extends SoundproofBlock {

    public BlockSoundproofNetTop(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
        final Direction facing = state.getValue(FACING);
        final VoxelShape shape1 = IBlock.getVoxelShapeByDirection(0, 12, 0, 16, 14, 16, facing);
        final VoxelShape shape2 = IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 14, 2, facing);
        return Shapes.or(shape1, shape2);
    }
}
