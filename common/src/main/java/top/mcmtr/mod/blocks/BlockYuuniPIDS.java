package top.mcmtr.mod.blocks;

import mtr.block.behaviour.BlockItemDecorator;

import mtr.block.BlockPIDSBaseHorizontal;
import mtr.block.IBlock;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockYuuniPIDS extends BlockPIDSBaseHorizontal implements BlockItemDecorator {

	private final int maxArrivals;

	public BlockYuuniPIDS(Properties properties, int maxArrivals) {
		super(properties);
		this.maxArrivals = maxArrivals;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		final VoxelShape shape1;
		final VoxelShape shape2;
		if (maxArrivals == 1) {
			shape1 = IBlock.getVoxelShapeByDirection(5.75, 4.95, 0, 10.25, 9.6, 13.7, IBlock.getStatePropertySafe(state, FACING));
			shape2 = IBlock.getVoxelShapeByDirection(7.75, 9.6, 8.5, 8.25, 13, 9, IBlock.getStatePropertySafe(state, FACING));
			return Shapes.or(shape1, shape2);
		}
		shape1 = IBlock.getVoxelShapeByDirection(5.75, 0.3, 0, 10.25, 11.6, 15.7, IBlock.getStatePropertySafe(state, FACING));
		shape2 = IBlock.getVoxelShapeByDirection(7.75, 11.6, 10.5, 8.25, 16, 11, IBlock.getStatePropertySafe(state, FACING));
		return Shapes.or(shape1, shape2);
	}

	public int getMaxArrivals() {
		return maxArrivals;
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockYuuniPIDSEntity(maxArrivals, pos, state);
	}

	public static class BlockYuuniPIDSEntity extends TileEntityBlockPIDSBaseHorizontal {

		private final int maxArrivals;

		public BlockYuuniPIDSEntity(int maxArrivals, BlockPos pos, BlockState state) {
			super(getEntity(maxArrivals), pos, state);
			this.maxArrivals = maxArrivals;
		}

		public static BlockEntityType<?> getEntity(int maxArrivals) {
			return maxArrivals == 2 ? BlockEntityTypes.YUUNI_PIDS.get() : BlockEntityTypes.YUUNI_2_PIDS.get();
		}

		@Override
		public int getMaxArrivals() {
			// the superclass message array is created while this class is still being constructed,
			// so the arrival count has to come from the block instead of the instance field
			return getBlockState().getBlock() instanceof BlockYuuniPIDS ? ((BlockYuuniPIDS) getBlockState().getBlock()).getMaxArrivals() : maxArrivals;
		}
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.yuuni_pids");
	}

}
