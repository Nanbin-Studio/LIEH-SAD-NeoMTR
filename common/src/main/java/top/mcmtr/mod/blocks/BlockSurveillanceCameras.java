package top.mcmtr.mod.blocks;

import mtr.block.behaviour.BlockItemDecorator;

import mtr.block.IBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockSurveillanceCameras extends BlockChangeModelBase implements BlockItemDecorator {

	public BlockSurveillanceCameras(Properties properties) {
		super(properties, 2);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return IBlock.getVoxelShapeByDirection(6.5, 6.5, 0, 9.5, 16, 13, IBlock.getStatePropertySafe(state, FACING));
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.surveillance_cameras");
	}

}
