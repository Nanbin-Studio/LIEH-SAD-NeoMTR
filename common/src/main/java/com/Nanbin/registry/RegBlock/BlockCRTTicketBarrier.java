package com.Nanbin.Registry.RegBlock;

import com.Nanbin.Init;
import mtr.Items;
import mtr.block.IBlock;
import mtr.data.TicketSystem;
import mtr.data.TicketSystem.EnumTicketBarrierOpen;
import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.Nanbin.Registry.RegBlock.TicketFault;

/**
 * CRT / NRT ticket gate (barrier).
 *
 * <p>Ported from the four upstream classes {@code BlockCRTTicketBarrier1/2/3} and
 * {@code BlockNRTTicketBarrier1}, which were identical apart from their outline/collision shapes.
 * The 26.x port folds them into one class selected by {@link Style}; every state carries
 * {@code facing}, {@code open} (MTR 26.x {@link TicketSystem.EnumTicketBarrierOpen}) and
 * {@code fault} ({@link TicketFault#FAULT}).</p>
 *
 * <p>Gameplay is delegated to the 26.x MTR ticket logic
 * {@link TicketSystem#passThrough(Level, BlockPos, Player, boolean, boolean, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundEvent, boolean)}
 * with the Nanbin sound event {@link Init#TICKET} for entry, exit, concessionary and (as upstream)
 * no separate failure sound. Uses the workspace's {@code mtr.Items.BRUSH} to toggle the fault state.</p>
 */
public class BlockCRTTicketBarrier extends BlockDirectionalMapper {

	/** Which upstream barrier model family this block uses (outline / collision shapes). */
	public enum Style {
		/** {@code crt_barrier_entrance_1/exit_1}: CRT gate, Bishan Station. */
		CRT_1,
		/** {@code crt_barrier_entrance_2/exit_2}: CRT gate, Dali Hall Station. */
		CRT_2,
		/** {@code crt_barrier_entrance_3/exit_3}: CRT gate, Huanghuayuan Station. */
		CRT_3,
		/** {@code nrt_barrier_entrance_1/exit_1}: NRT gate (same shapes as {@link #CRT_1}). */
		NRT_1
	}

	public static final EnumProperty<EnumTicketBarrierOpen> OPEN = EnumProperty.create("open", EnumTicketBarrierOpen.class);

	private final Style style;
	private final boolean isEntrance;

	public BlockCRTTicketBarrier(BlockBehaviour.Properties properties, Style style, boolean isEntrance) {
		super(properties);
		this.style = style;
		this.isEntrance = isEntrance;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (player.isHolding(Items.BRUSH.get())) {
			return IBlock.checkHoldingBrush(world, player, () -> toggleFault(world, pos, state, player));
		}
		return InteractionResult.PASS;
	}

	private static void toggleFault(Level world, BlockPos pos, BlockState state, Player player) {
		final boolean fault = !TicketFault.isFault(state);
		world.setBlockAndUpdate(pos, state.setValue(TicketFault.FAULT, fault).setValue(OPEN, EnumTicketBarrierOpen.CLOSED));
		TicketFault.notifyToggle(player, fault);
	}

	@Override
	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier, boolean isPrecise) {
		if (!world.isClientSide() && entity instanceof Player player) {
			final Direction facing = IBlock.getStatePropertySafe(state, FACING);
			final Vec3 playerPosRotated = entity.position().subtract(pos.getX() + 0.5, 0, pos.getZ() + 0.5).yRot((float) Math.toRadians(facing.toYRot()));
			final EnumTicketBarrierOpen open = IBlock.getStatePropertySafe(state, OPEN);

			if (open.isOpen() && playerPosRotated.z > 0) {
				world.setBlockAndUpdate(pos, state.setValue(OPEN, EnumTicketBarrierOpen.CLOSED));
			} else if (!open.isOpen() && playerPosRotated.z < 0) {
				if (TicketFault.isFault(state)) {
					TicketFault.notifyInUse(world, player);
				} else {
					final EnumTicketBarrierOpen newOpen = TicketSystem.passThrough(world, pos, player, isEntrance, !isEntrance, Init.TICKET, Init.TICKET, Init.TICKET, Init.TICKET, null, false);
					world.setBlockAndUpdate(pos, state.setValue(OPEN, newOpen));
					if (newOpen != EnumTicketBarrierOpen.CLOSED && !world.getBlockTicks().hasScheduledTick(pos, this)) {
						world.scheduleTick(pos, this, 40);
					}
				}
			}
		}
	}

	/** Called by {@link BlockDirectionalMapper} for MTR's forwarded scheduled tick. */
	@Override
	public void tick(BlockState state, ServerLevel world, BlockPos pos) {
		world.setBlockAndUpdate(pos, state.setValue(OPEN, EnumTicketBarrierOpen.CLOSED));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()).setValue(OPEN, EnumTicketBarrierOpen.CLOSED);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		final Direction facing = IBlock.getStatePropertySafe(state, FACING);
		return switch (style) {
			case CRT_2 -> Shapes.or(
					IBlock.getVoxelShapeByDirection(13, 0, -2, 16, 16, 18, facing),
					IBlock.getVoxelShapeByDirection(-3, 0, -2, 0, 16, 18, facing));
			case CRT_3 -> Shapes.or(
					IBlock.getVoxelShapeByDirection(12, 0, -7, 16, 19, 23, facing),
					IBlock.getVoxelShapeByDirection(-4, 0, -7, 0, 19, 23, facing));
			default -> Shapes.or(
					IBlock.getVoxelShapeByDirection(12, 0, -7, 16, 16, 23, facing),
					IBlock.getVoxelShapeByDirection(-4, 0, -7, 0, 16, 23, facing));
		};
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		final Direction facing = IBlock.getStatePropertySafe(state, FACING);
		final EnumTicketBarrierOpen open = IBlock.getStatePropertySafe(state, OPEN);
		final VoxelShape base = IBlock.getVoxelShapeByDirection(15, 0, 0, 16, 24, 16, facing);
		if (open.isOpen()) {
			return base;
		}
		if (style == Style.CRT_2) {
			return Shapes.or(
					IBlock.getVoxelShapeByDirection(13, 0, -2, 16, 24, 18, facing),
					IBlock.getVoxelShapeByDirection(-3, 0, -2, 0, 24, 18, facing),
					IBlock.getVoxelShapeByDirection(0, 0, 11, 13, 24, 13, facing));
		}
		return Shapes.or(
				IBlock.getVoxelShapeByDirection(-4, 0, -7, 0, 24, 23, facing),
				IBlock.getVoxelShapeByDirection(12, 0, -7, 16, 24, 23, facing),
				IBlock.getVoxelShapeByDirection(0, 0, 6, 12, 24, 8, facing));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, OPEN, TicketFault.FAULT);
	}
}
