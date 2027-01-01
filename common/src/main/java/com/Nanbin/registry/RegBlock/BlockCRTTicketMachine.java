package com.Nanbin.Registry.RegBlock;

import mtr.Items;
import mtr.block.BlockDirectionalDoubleBlockBase;
import mtr.block.IBlock;
import mtr.packet.PacketTrainDataGuiServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.Nanbin.Registry.RegBlock.TicketFault;

/**
 * CRT self-service ticket machine (two blocks tall).
 *
 * <p>Ported from upstream {@code BlockCRTTicketMachine1} / {@code BlockCRTTicketMachine2}, which
 * were identical in behaviour. The screen is opened through the existing 26.x MTR ticket flow
 * {@link PacketTrainDataGuiServer#openTicketMachineScreenS2C(Level, ServerPlayer)}: it creates the
 * scoreboard objectives if needed, sends the player's {@code mtr_balance} and the client opens
 * {@code com.Nanbin.client.Screen.TicketMachineScreen}; buying credit goes through
 * {@code PacketTrainDataGuiClient.addBalanceC2S} which is handled by
 * {@code PacketTrainDataGuiServer.receiveAddBalanceC2S}.</p>
 *
 * <p>A faulty machine (toggled with the MTR brush) refuses service and shows an overlay. The fault
 * flag is mirrored on both halves of the door-like block.</p>
 */
public class BlockCRTTicketMachine extends BlockDirectionalDoubleBlockBase {

	public BlockCRTTicketMachine(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (player.isHolding(Items.BRUSH.get())) {
			return IBlock.checkHoldingBrush(world, player, () -> toggleFault(world, pos, state, player));
		}
		if (TicketFault.isFault(state)) {
			if (!world.isClientSide()) {
				TicketFault.notifyInUse(world, player);
			}
			return InteractionResult.SUCCESS;
		}
		if (!world.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			PacketTrainDataGuiServer.openTicketMachineScreenS2C(world, serverPlayer);
		}
		return InteractionResult.SUCCESS;
	}

	/** Server side: toggles the fault state on both halves; a faulty machine stops serving. */
	private static void toggleFault(Level world, BlockPos pos, BlockState state, Player player) {
		final boolean fault = !TicketFault.isFault(state);
		world.setBlockAndUpdate(pos, state.setValue(TicketFault.FAULT, fault));
		final BlockPos otherPos = pos.relative(IBlock.getStatePropertySafe(state, HALF) == DoubleBlockHalf.UPPER ? Direction.DOWN : Direction.UP);
		final BlockState otherState = world.getBlockState(otherPos);
		if (otherState.is(state.getBlock())) {
			world.setBlockAndUpdate(otherPos, otherState.setValue(TicketFault.FAULT, fault));
		}
		TicketFault.notifyToggle(player, fault);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		final Direction facing = IBlock.getStatePropertySafe(state, FACING);
		return IBlock.getVoxelShapeByDirection(2, 0, 0, 14, 16, 11, facing);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF, TicketFault.FAULT);
	}
}
