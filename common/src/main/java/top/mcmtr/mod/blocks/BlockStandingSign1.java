package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockStandingSign1 extends BlockCustomTextBase {

	public BlockStandingSign1(Properties properties) {
		super(properties, 1, 2);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return IBlock.getVoxelShapeByDirection(7.6, 4.5, -1, 8.4, 10.5, 17, IBlock.getStatePropertySafe(state, FACING));
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockStandingSign1Entity(pos, state, getMaxArrivals());
	}

	public static final class BlockStandingSign1Entity extends BlockCustomTextEntity {

		public BlockStandingSign1Entity(BlockPos pos, BlockState state, int maxArrivals) {
			super(BlockEntityTypes.STANDING_SIGN_1.get(), pos, state, maxArrivals);
		}
	}
}
