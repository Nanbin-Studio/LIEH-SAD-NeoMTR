package top.mcmtr.mod.blocks;

import mtr.block.BlockPIDSBaseHorizontal;
import mtr.block.BlockPoleCheckBase;
import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockYuuniPIDSPole extends BlockPoleCheckBase {

	public BlockYuuniPIDSPole(Properties properties) {
		super(properties);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return IBlock.getVoxelShapeByDirection(7.75, 0, 10.5, 8.25, 16, 11, IBlock.getStatePropertySafe(state, FACING));
	}

	@Override
	protected boolean isBlock(Block block) {
		return block instanceof BlockPIDSBaseHorizontal || block instanceof BlockYuuniPIDSPole;
	}

	@Override
	protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	protected Component getTooltipBlockText() {
		return mtr.mappings.Text.translatable("block.msd.yamanote_pids");
	}
}
