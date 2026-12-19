package top.mcmtr.mod.blocks;

import mtr.block.behaviour.BlockItemDecorator;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockHallSeat extends BlockChangeModelBase implements BlockItemDecorator {

	public BlockHallSeat(Properties properties) {
		super(properties, 3);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		final VoxelShape shape1 = IBlock.getVoxelShapeByDirection(0, 6, 0, 16, 8, 16, IBlock.getStatePropertySafe(state, FACING));
		final VoxelShape shape2 = IBlock.getVoxelShapeByDirection(0, 8, 0, 16, 16, 5, IBlock.getStatePropertySafe(state, FACING));
		return Shapes.or(shape1, shape2);
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.hall_seat_middle");
	}

}
