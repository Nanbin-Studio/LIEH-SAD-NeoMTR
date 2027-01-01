package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockDecorationCeilingLight extends BlockChangeModelBase {

	public BlockDecorationCeilingLight(Properties properties) {
		super(properties, 1);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return IBlock.getVoxelShapeByDirection(0.0, 7.0, 0.0, 16.0, 10.0, 16.0, IBlock.getStatePropertySafe(state, FACING));
	}
}
