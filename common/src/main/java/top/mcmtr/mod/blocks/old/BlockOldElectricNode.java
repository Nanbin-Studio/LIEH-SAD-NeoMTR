package top.mcmtr.mod.blocks.old;

import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import top.mcmtr.mod.BlockEntityTypes;

public final class BlockOldElectricNode extends BlockOldNodeBase {

	public BlockOldElectricNode(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockOldElectricNodeEntity(pos, state);
	}

	public static class BlockOldElectricNodeEntity extends BlockNodeBaseEntity {

		public BlockOldElectricNodeEntity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.ELECTRIC_NODE.get(), pos, state);
		}
	}
}
