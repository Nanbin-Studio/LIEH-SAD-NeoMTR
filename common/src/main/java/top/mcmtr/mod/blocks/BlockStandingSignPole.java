package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockStandingSignPole extends BlockChangeModelBase {

	public BlockStandingSignPole(Properties properties) {
		super(properties, 2);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return IBlock.getVoxelShapeByDirection(7.375, 0, 7.375, 8.625, 16, 8.625, IBlock.getStatePropertySafe(state, FACING));
	}
}
