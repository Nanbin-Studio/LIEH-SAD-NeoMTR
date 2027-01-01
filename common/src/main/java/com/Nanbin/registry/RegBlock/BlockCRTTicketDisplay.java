package com.Nanbin.Registry.RegBlock;

import mtr.block.IBlock;
import mtr.data.TicketSystem.EnumTicketBarrierOpen;
import mtr.mappings.BlockDirectionalMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.Nanbin.Registry.RegBlock.TicketFault;

/**
 * CRT ticket gate status display: mounted above ticketing devices, it scans downwards for the
 * nearest Nanbin ticket gate and mirrors its state (closed / open / fault) as model + facing.
 * No block entity is involved; all data lives in the block state.
 *
 * <p>Ported from upstream {@code BlockCRTTicketDisplay1}. The scheduled tick and neighbor update
 * are forwarded through 26.x's {@code scheduleTick(pos, this, 4)} and
 * {@code neighborChanged(..., Orientation, boolean)}.</p>
 */
public class BlockCRTTicketDisplay extends BlockDirectionalMapper {

	private static final int MAX_SCAN_DISTANCE = 6;
	private static final int REFRESH_INTERVAL = 4;

	public static final EnumProperty<EnumDisplayState> DISPLAY = EnumProperty.create("display", EnumDisplayState.class);

	public BlockCRTTicketDisplay(Properties properties) {
		super(properties);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		final BarrierInfo barrier = findBarrier(ctx.getLevel(), ctx.getClickedPos());
		final Direction facing = barrier == null ? ctx.getHorizontalDirection() : barrier.facing;
		final EnumDisplayState display = barrier == null ? EnumDisplayState.CLOSED : barrier.display;
		return defaultBlockState().setValue(FACING, facing).setValue(DISPLAY, display);
	}

	@Override
	protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, world, pos, oldState, movedByPiston);
		if (!world.isClientSide()) {
			scheduleRefresh(world, pos);
		}
	}

	/** Called by {@link BlockDirectionalMapper} for vanilla's scheduled tick. */
	@Override
	public void tick(BlockState state, ServerLevel world, BlockPos pos) {
		refresh(world, pos, state);
		scheduleRefresh(world, pos);
	}

	@Override
	protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock, Orientation orientation, boolean movedByPiston) {
		if (!world.isClientSide()) {
			refresh(world, pos, state);
			scheduleRefresh(world, pos);
		}
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return getDisplayShape(state);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return getDisplayShape(state);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, DISPLAY);
	}

	private static VoxelShape getDisplayShape(BlockState state) {
		return IBlock.getVoxelShapeByDirection(0, 4, 6, 16, 16, 10, IBlock.getStatePropertySafe(state, FACING));
	}

	private static void refresh(Level world, BlockPos pos, BlockState state) {
		final BarrierInfo barrier = findBarrier(world, pos);
		final BlockState newState = barrier == null
				? state.setValue(DISPLAY, EnumDisplayState.CLOSED)
				: state.setValue(FACING, barrier.facing).setValue(DISPLAY, barrier.display);
		if (!newState.equals(state)) {
			world.setBlockAndUpdate(pos, newState);
		}
	}

	private void scheduleRefresh(Level world, BlockPos pos) {
		world.scheduleTick(pos, this, REFRESH_INTERVAL);
	}

	private static BarrierInfo findBarrier(Level world, BlockPos pos) {
		for (int distance = 1; distance <= MAX_SCAN_DISTANCE; distance++) {
			final BlockState barrierState = world.getBlockState(pos.below(distance));
			final Block block = barrierState.getBlock();
			if (block instanceof BlockCRTTicketBarrier) {
				final Direction facing = IBlock.getStatePropertySafe(barrierState, FACING);
				final EnumDisplayState display;
				if (TicketFault.isFault(barrierState)) {
					display = EnumDisplayState.FAULT;
				} else {
					final EnumTicketBarrierOpen open = IBlock.getStatePropertySafe(barrierState, BlockCRTTicketBarrier.OPEN);
					display = open == EnumTicketBarrierOpen.OPEN || open == EnumTicketBarrierOpen.OPEN_CONCESSIONARY
							? EnumDisplayState.OPEN
							: EnumDisplayState.CLOSED;
				}
				return new BarrierInfo(facing, display);
			}
		}
		return null;
	}

	private record BarrierInfo(Direction facing, EnumDisplayState display) {
	}

	public enum EnumDisplayState implements StringRepresentable {
		CLOSED("closed"),
		OPEN("open"),
		FAULT("fault");

		private final String name;

		EnumDisplayState(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return name;
		}
	}
}
