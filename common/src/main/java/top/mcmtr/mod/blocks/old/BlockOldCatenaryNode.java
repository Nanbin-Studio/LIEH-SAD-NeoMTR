package top.mcmtr.mod.blocks.old;

import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockOldCatenaryNode extends BlockOldNodeBase {

	public BlockOldCatenaryNode(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockOldCatenaryNodeEntity(pos, state);
	}

	public static class BlockOldCatenaryNodeEntity extends BlockNodeBaseEntity {

		public BlockOldCatenaryNodeEntity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.CATENARY_NODE.get(), pos, state);
		}
	}
}
