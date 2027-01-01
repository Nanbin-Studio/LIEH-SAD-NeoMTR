package top.mcmtr.mod.blocks;

import mtr.block.behaviour.BlockItemDecorator;

import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import mtr.mappings.BlockEntityClientSerializableMapper;
import mtr.mappings.EntityBlockMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import top.mcmtr.mod.BlockEntityTypes;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketOpenBlockEntityScreen;


public final class BlockYamanoteRailwaySign extends BlockDirectionalMapper implements BlockItemDecorator, MSDTooltipProvider, IBlock, EntityBlockMapper {

	public final int length;
	public final boolean isOdd;
	public static final float SMALL_SIGN_PERCENTAGE = 0.75F;

	public BlockYamanoteRailwaySign(Properties properties, int length, boolean isOdd) {
		super(properties);
		this.length = length;
		this.isOdd = isOdd;
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult blockHitResult) {
		return IBlock.checkHoldingBrush(world, player, () -> {
			final Direction facing = IBlock.getStatePropertySafe(state, FACING);
			final Direction hitSide = blockHitResult.getDirection();
			if (hitSide == facing || hitSide == facing.getOpposite()) {
				final BlockPos checkPos = findEndWithDirection(world, pos, hitSide.getOpposite(), false);
				if (checkPos != null && player instanceof ServerPlayer) {
					MSDNetworking.sendPacketToClient((ServerPlayer) player, new MSDPacketOpenBlockEntityScreen(checkPos));
				}
			}
		});
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos posFrom, BlockState neighborState, RandomSource random) {
		final Direction facing = IBlock.getStatePropertySafe(state, FACING);
		final boolean isMiddle = state.getBlock() instanceof BlockYamanoteRailwaySign && ((BlockYamanoteRailwaySign) state.getBlock()).length <= 0;
		final boolean isNext = direction == facing.getClockWise() || isMiddle && direction == facing.getCounterClockWise();
		if (isNext && !(neighborState.getBlock() instanceof BlockYamanoteRailwaySign)) {
			return Blocks.AIR.defaultBlockState();
		} else {
			return state;
		}
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		final Direction facing = ctx.getHorizontalDirection();
		return IBlock.isReplaceable(ctx, facing.getClockWise(), getMiddleLength() + 2) ? defaultBlockState().setValue(FACING, facing) : null;
	}

	@Override
	public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
		final Direction facing = IBlock.getStatePropertySafe(state, FACING);
		final BlockPos checkPos = findEndWithDirection(world, pos, facing, true);
		if (checkPos != null) {
			IBlock.onBreakCreative(world, player, checkPos);
		}
		return super.playerWillDestroy(world, pos, state, player);
	}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		if (!world.isClientSide()) {
			final Direction facing = IBlock.getStatePropertySafe(state, FACING);
			for (int i = 1; i <= getMiddleLength(); i++) {
				world.setBlock(pos.relative(facing.getClockWise(), i), top.mcmtr.mod.Blocks.YAMANOTE_RAILWAY_SIGN_MIDDLE.get().defaultBlockState().setValue(FACING, facing), 3);
			}
			world.setBlock(pos.relative(facing.getClockWise(), getMiddleLength() + 1), defaultBlockState().setValue(FACING, facing.getOpposite()), 3);
			world.updateNeighborsAt(pos, Blocks.AIR);
			state.updateNeighbourShapes(world, pos, 3);
		}
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		final Direction facing = IBlock.getStatePropertySafe(state, FACING);
		if (length <= 0) {
			return IBlock.getVoxelShapeByDirection(0, 0, 7, 16, 12, 9, facing);
		} else {
			final int xStart = getXStart();
			final VoxelShape main = IBlock.getVoxelShapeByDirection(xStart - 0.75, 0, 7, 16, 12, 9, facing);
			final VoxelShape pole = IBlock.getVoxelShapeByDirection(xStart - 2, 0, 7, xStart - 0.75, 16, 9, facing);
			return Shapes.or(main, pole);
		}
	}

	@Override
	public BlockEntityClientSerializableMapper createBlockEntity(BlockPos pos, BlockState state) {
		return length <= 0 ? null : new BlockYamanoteRailwaySignEntity(length, isOdd, pos, state);
	}

	@Override
	public java.util.List<net.minecraft.network.chat.Component> getTooltips() {
		final java.util.List<net.minecraft.network.chat.Component> tooltips = new java.util.ArrayList<>();
		tooltips.add(MSDTooltipProvider.gray("tooltip.mtr.railway_sign_length", length));
		tooltips.add(MSDTooltipProvider.gray(isOdd ? "tooltip.mtr.railway_sign_odd" : "tooltip.mtr.railway_sign_even"));
		return tooltips;
	}

	public int getXStart() {
		switch (length % 4) {
			case 1:
				return isOdd ? 4 : 12;
			case 2:
				return isOdd ? 16 : 8;
			case 3:
				return isOdd ? 12 : 4;
			default:
				return isOdd ? 8 : 16;
		}
	}

	private int getMiddleLength() {
		return (length - (4 - getXStart() / 4)) / 2;
	}

	public static void setDataOnBothEnds(Level world, BlockPos pos, LongAVLTreeSet selectedIds, String[] signIds) {
		setData(world, pos, selectedIds, signIds);
		final BlockState state = world.getBlockState(pos);
		if (state.getBlock() instanceof BlockYamanoteRailwaySign) {
			final BlockPos otherEnd = ((BlockYamanoteRailwaySign) state.getBlock()).findEndWithDirection(world, pos, IBlock.getStatePropertySafe(state, FACING), true);
			if (otherEnd != null) {
				setData(world, otherEnd, selectedIds, signIds);
			}
		}
	}

	private static void setData(Level world, BlockPos pos, LongAVLTreeSet selectedIds, String[] signIds) {
		final net.minecraft.world.level.block.entity.BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof BlockYamanoteRailwaySignEntity) {
			((BlockYamanoteRailwaySignEntity) blockEntity).setData(selectedIds, signIds);
		}
	}

	public BlockPos findEndWithDirection(Level world, BlockPos startPos, Direction direction, boolean allowOpposite) {
		int i = 0;
		while (true) {
			final BlockPos checkPos = startPos.relative(direction.getCounterClockWise(), i);
			final BlockState checkState = world.getBlockState(checkPos);
			if (checkState.getBlock() instanceof BlockYamanoteRailwaySign) {
				final Direction facing = IBlock.getStatePropertySafe(checkState, FACING);
				if (((BlockYamanoteRailwaySign) checkState.getBlock()).length > 0 && (facing == direction || allowOpposite && facing == direction.getOpposite())) {
					return checkPos;
				}
			} else {
				return null;
			}
			i++;
		}
	}

	public static class BlockYamanoteRailwaySignEntity extends BlockEntityClientSerializableMapper {

		private static final String KEY_SELECTED_IDS = "yamanote_selected_ids";
		private static final String KEY_SIGN_LENGTH = "yamanote_sign_length";
		private final LongAVLTreeSet selectedIds;
		private final String[] signIds;

		public BlockYamanoteRailwaySignEntity(int length, boolean isOdd, BlockPos pos, BlockState state) {
			super(getType(length, isOdd), pos, state);
			signIds = new String[length];
			selectedIds = new LongAVLTreeSet();
		}

		public void setData(LongAVLTreeSet selectedIds, String[] signTypes) {
			this.selectedIds.clear();
			this.selectedIds.addAll(selectedIds);
			if (signIds.length == signTypes.length) {
				System.arraycopy(signTypes, 0, signIds, 0, signTypes.length);
			}
			setChanged();
			syncData();
		}

		public LongAVLTreeSet getSelectedIds() {
			return selectedIds;
		}

		public String[] getSignIds() {
			return signIds;
		}

		@Override
		public void readCompoundTag(ValueInput valueInput) {
			selectedIds.clear();
			valueInput.listOrEmpty(KEY_SELECTED_IDS, com.mojang.serialization.Codec.LONG).forEach(selectedIds::add);
			for (int i = 0; i < signIds.length; i++) {
				final String signId = valueInput.getStringOr(KEY_SIGN_LENGTH + i, "");
				signIds[i] = signId.isEmpty() ? null : signId;
			}
		}

		@Override
		public void writeCompoundTag(ValueOutput valueOutput) {
			final ValueOutput.TypedOutputList<Long> selectedIdOutputList = valueOutput.list(KEY_SELECTED_IDS, com.mojang.serialization.Codec.LONG);
			selectedIds.forEach(selectedIdOutputList::add);
			for (int i = 0; i < signIds.length; i++) {
				valueOutput.putString(KEY_SIGN_LENGTH + i, signIds[i] == null ? "" : signIds[i]);
			}
		}

		private static BlockEntityType<?> getType(int length, boolean isOdd) {
			switch (length) {
				case 2:
					return isOdd ? BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_2_ODD.get() : BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_2_EVEN.get();
				case 3:
					return isOdd ? BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_3_ODD.get() : BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_3_EVEN.get();
				case 4:
					return isOdd ? BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_4_ODD.get() : BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_4_EVEN.get();
				case 5:
					return isOdd ? BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_5_ODD.get() : BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_5_EVEN.get();
				case 6:
					return isOdd ? BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_6_ODD.get() : BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_6_EVEN.get();
				case 7:
					return isOdd ? BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_7_ODD.get() : BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_7_EVEN.get();
				default:
					return BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_2_EVEN.get();
			}
		}
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.yamanote_railway_sign");
	}

}
