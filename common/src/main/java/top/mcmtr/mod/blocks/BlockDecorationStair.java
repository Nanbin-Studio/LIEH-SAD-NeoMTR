package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockDecorationStair extends BlockChangeModelBase {

	public BlockDecorationStair(Properties properties) {
		super(properties, 2);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		if (IBlock.getStatePropertySafe(state, TYPE) == 0) {
			final VoxelShape shape1 = IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 4, 16, IBlock.getStatePropertySafe(state, FACING));
			final VoxelShape shape2 = IBlock.getVoxelShapeByDirection(0, 4, 0, 16, 8, 12, IBlock.getStatePropertySafe(state, FACING));
			final VoxelShape shape3 = IBlock.getVoxelShapeByDirection(0, 8, 0, 16, 12, 8, IBlock.getStatePropertySafe(state, FACING));
			final VoxelShape shape4 = IBlock.getVoxelShapeByDirection(0, 12, 0, 16, 16, 4, IBlock.getStatePropertySafe(state, FACING));
			return Shapes.or(Shapes.or(shape1, shape2), Shapes.or(shape3, shape4));
		} else {
			final VoxelShape shape1 = IBlock.getVoxelShapeByDirection(0, 8, 0, 16, 16, 16, IBlock.getStatePropertySafe(state, FACING));
			final VoxelShape shape2 = IBlock.getVoxelShapeByDirection(0, 0, 0, 16, 8, 8, IBlock.getStatePropertySafe(state, FACING));
			return Shapes.or(shape1, shape2);
		}
	}
}
