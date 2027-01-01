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

public final class BlockYamanotePIDS extends BlockPIDSBaseHorizontal implements BlockItemDecorator {

	private static final int MAX_ARRIVALS = 3;

	private final int length;

	public BlockYamanotePIDS(Properties properties, int length) {
		super(properties);
		this.length = length;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		final VoxelShape shape1;
		final VoxelShape shape2;
		switch (length) {
			case 5:
				shape1 = IBlock.getVoxelShapeByDirection(7, 8, 0, 9, 16, 21, IBlock.getStatePropertySafe(state, FACING));
				shape2 = IBlock.getVoxelShapeByDirection(7.5, 8, 21, 8.5, 16, 22, IBlock.getStatePropertySafe(state, FACING));
				break;
			case 6:
				shape1 = IBlock.getVoxelShapeByDirection(7, 8, 0, 9, 16, 25, IBlock.getStatePropertySafe(state, FACING));
				shape2 = IBlock.getVoxelShapeByDirection(7.5, 8, 25, 8.5, 16, 26, IBlock.getStatePropertySafe(state, FACING));
				break;
			case 7:
				shape1 = IBlock.getVoxelShapeByDirection(7, 8, 0, 9, 16, 29, IBlock.getStatePropertySafe(state, FACING));
				shape2 = IBlock.getVoxelShapeByDirection(7.5, 8, 29, 8.5, 16, 30, IBlock.getStatePropertySafe(state, FACING));
				break;
			default:
				shape1 = IBlock.getVoxelShapeByDirection(7, 8, 0, 9, 16, 17, IBlock.getStatePropertySafe(state, FACING));
				shape2 = IBlock.getVoxelShapeByDirection(7.5, 8, 17, 8.5, 16, 18, IBlock.getStatePropertySafe(state, FACING));
				break;
		}
		return Shapes.or(shape1, shape2);
	}

	public int getLength() {
		return length;
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockYamanotePIDSEntity(length, pos, state);
	}

	public static class BlockYamanotePIDSEntity extends TileEntityBlockPIDSBaseHorizontal {

		public BlockYamanotePIDSEntity(int length, BlockPos pos, BlockState state) {
			super(getEntity(length), pos, state);
		}

		public static BlockEntityType<?> getEntity(int length) {
			switch (length) {
				case 5:
					return BlockEntityTypes.YAMANOTE_5_PIDS.get();
				case 6:
					return BlockEntityTypes.YAMANOTE_6_PIDS.get();
				case 7:
					return BlockEntityTypes.YAMANOTE_7_PIDS.get();
				default:
					return BlockEntityTypes.YAMANOTE_4_PIDS.get();
			}
		}

		@Override
		public int getMaxArrivals() {
			return MAX_ARRIVALS;
		}
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.yamanote_pids");
	}

}
