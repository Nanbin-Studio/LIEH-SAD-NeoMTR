package top.mcmtr.mod.blocks.old;

import mtr.block.behaviour.BlockItemDecorator;

import mtr.mappings.BlockEntityClientSerializableMapper;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import top.mcmtr.mod.BlockEntityTypes;
import top.mcmtr.mod.Blocks;
import top.mcmtr.mod.blocks.BlockCatenaryNode;

public final class BlockOldTransCatenaryNode extends BlockOldNodeBase implements BlockItemDecorator {

	public BlockOldTransCatenaryNode(Properties properties) {
		super(properties);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return state.getValue(IS_CONNECTED) ? RenderShape.INVISIBLE : super.getRenderShape(state);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult blockHitResult) {
		if (!world.isClientSide() && player.isHolding(mtr.Items.BRUSH.get())) {
			final boolean isConnected = state.getValue(IS_CONNECTED);
			world.removeBlock(pos, false);
			world.setBlockAndUpdate(pos, Blocks.NEW_CATENARY_NODE.get().defaultBlockState().setValue(BlockCatenaryNode.IS_CONNECTED, isConnected));
			return InteractionResult.SUCCESS_SERVER;
		}
		return InteractionResult.FAIL;
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockOldTransCatenaryNodeEntity(pos, state);
	}

	public static class BlockOldTransCatenaryNodeEntity extends BlockEntityClientSerializableMapper {

		public BlockOldTransCatenaryNodeEntity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.TRANS_CATENARY_NODE.get(), pos, state);
		}
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.catenary_node");
	}

}
