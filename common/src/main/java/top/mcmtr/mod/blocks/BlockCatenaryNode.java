package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import top.mcmtr.core.data.Position;
import top.mcmtr.mod.BlockEntityTypes;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketDeleteData;
import top.mcmtr.mod.packet.MSDPacketOpenCatenaryScreen;

public final class BlockCatenaryNode extends BlockNodeBase {

	public BlockCatenaryNode(Properties properties) {
		super(properties);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return state.getValue(IS_CONNECTED) ? RenderShape.INVISIBLE : super.getRenderShape(state);
	}

	@Override
	public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
		if (world instanceof ServerLevel) {
			MSDPacketDeleteData.sendDirectlyToServerCatenaryNodePosition((ServerLevel) world, new Position(pos.getX(), pos.getY(), pos.getZ()));
		}
		return super.playerWillDestroy(world, pos, state, player);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult blockHitResult) {
		return IBlock.checkHoldingBrush(world, player, () -> {
			final BlockEntity blockEntity = world.getBlockEntity(pos);
			if (blockEntity instanceof BlockCatenaryNodeEntity && player instanceof ServerPlayer) {
				MSDNetworking.sendPacketToClient((ServerPlayer) player, new MSDPacketOpenCatenaryScreen(pos, state.getValue(IS_CONNECTED)));
			}
		});
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockCatenaryNodeEntity(pos, state);
	}

	public static class BlockCatenaryNodeEntity extends BlockNodeBaseEntity {

		public BlockCatenaryNodeEntity(BlockPos pos, BlockState state) {
			super(BlockEntityTypes.NEW_CATENARY_NODE.get(), pos, state);
		}
	}
}
