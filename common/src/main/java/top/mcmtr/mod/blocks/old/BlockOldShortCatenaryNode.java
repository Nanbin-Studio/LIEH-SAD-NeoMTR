package top.mcmtr.mod.blocks.old;

import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockOldShortCatenaryNode extends BlockOldNodeBase {

	public BlockOldShortCatenaryNode(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockOldShortCatenaryNodeEntity(pos, state);
	}

	public static class BlockOldShortCatenaryNodeEntity extends BlockNodeBaseEntity {

		public BlockOldShortCatenaryNodeEntity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.SHORT_CATENARY_NODE.get(), pos, state);
		}
	}
}
