package top.mcmtr.mod.blocks.old;

import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockOldCatenaryNodeStyle2 extends BlockOldNodeBase {

	public BlockOldCatenaryNodeStyle2(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockOldCatenaryNodeStyle2Entity(pos, state);
	}

	public static class BlockOldCatenaryNodeStyle2Entity extends BlockNodeBaseEntity {

		public BlockOldCatenaryNodeStyle2Entity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.CATENARY_NODE_STYLE_2.get(), pos, state);
		}
	}
}
