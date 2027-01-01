package top.mcmtr.mod.blocks.old;

import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockOldShortCatenaryNodeStyle2 extends BlockOldNodeBase {

	public BlockOldShortCatenaryNodeStyle2(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockOldShortCatenaryNodeStyle2Entity(pos, state);
	}

	public static class BlockOldShortCatenaryNodeStyle2Entity extends BlockNodeBaseEntity {

		public BlockOldShortCatenaryNodeStyle2Entity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.SHORT_CATENARY_NODE_STYLE_2.get(), pos, state);
		}
	}
}
