package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockDisplayBoardHorizontally extends BlockChangeModelBase {

	public BlockDisplayBoardHorizontally(Properties properties) {
		super(properties, 6);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		final VoxelShape shape1 = IBlock.getVoxelShapeByDirection(3, 0, 4, 13, 8, 12, IBlock.getStatePropertySafe(state, FACING));
		final VoxelShape shape2 = IBlock.getVoxelShapeByDirection(3, 8, 4, 13, 16, 10, IBlock.getStatePropertySafe(state, FACING));
		return Shapes.or(shape1, shape2);
	}
}
