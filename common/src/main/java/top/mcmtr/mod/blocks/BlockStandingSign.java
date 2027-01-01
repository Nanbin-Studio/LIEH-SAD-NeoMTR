package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockStandingSign extends BlockCustomTextBase {

	public BlockStandingSign(Properties properties) {
		super(properties, 3, 2);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return IBlock.getVoxelShapeByDirection(6.9, 1, 0, 9.1, 16, 11, IBlock.getStatePropertySafe(state, FACING));
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockStandingSignEntity(pos, state, getMaxArrivals());
	}

	public static final class BlockStandingSignEntity extends BlockCustomTextEntity {

		public BlockStandingSignEntity(BlockPos pos, BlockState state, int maxArrivals) {
			super(BlockEntityTypes.STANDING_SIGN.get(), pos, state, maxArrivals);
		}
	}
}
