package top.mcmtr.mod.blocks;

import mtr.block.behaviour.BlockItemDecorator;

import mtr.block.IBlock;
import mtr.mappings.BlockEntityMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import top.mcmtr.core.data.OffsetPosition;
import top.mcmtr.core.data.Position;
import top.mcmtr.mod.BlockEntityTypes;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketDeleteData;
import top.mcmtr.mod.packet.MSDPacketOpenCatenaryWithModelScreen;

public final class BlockCatenaryWithModel extends BlockNodeBase implements BlockItemDecorator, MSDTooltipProvider {

	private final CatenaryModel catenaryModel;

	public BlockCatenaryWithModel(Properties properties, CatenaryModel catenaryModel) {
		super(properties);
		this.catenaryModel = catenaryModel;
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(IS_CONNECTED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
		builder.add(IS_CONNECTED);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection()).setValue(IS_CONNECTED, false);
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
			if (blockEntity instanceof BlockCatenaryWithModelEntity && player instanceof ServerPlayer) {
				MSDNetworking.sendPacketToClient((ServerPlayer) player, new MSDPacketOpenCatenaryWithModelScreen(pos, state.getValue(IS_CONNECTED)));
			}
		});
	}

	@Override
	public java.util.List<net.minecraft.network.chat.Component> getTooltips() {
		final java.util.List<net.minecraft.network.chat.Component> tooltips = new java.util.ArrayList<>();
		tooltips.add(MSDTooltipProvider.gold(catenaryModel.isLong() ? "tooltip.msd.catenary_reverse" : "tooltip.msd.catenary_positive"));
		if (catenaryModel.isTop()) {
			tooltips.add(MSDTooltipProvider.gray("tooltip.msd.catenary_top"));
		}
		if (catenaryModel.isHasCounterweight()) {
			tooltips.add(MSDTooltipProvider.gray("tooltip.msd.catenary_counterweight"));
		}
		if (catenaryModel.isMirror()) {
			tooltips.add(MSDTooltipProvider.gray("tooltip.msd.mirror"));
		}
		return tooltips;
	}

	@Override
	public BlockEntityMapper createBlockEntity(BlockPos pos, BlockState state) {
		return new BlockCatenaryWithModelEntity(catenaryModel, pos, state);
	}

	public static final class BlockCatenaryWithModelEntity extends BlockNodeBaseEntity {

		private static final String KEY_OFFSET_POSITION = "msd_offset_position_";
		private static final String KEY_ROTATE_POSITION = "msd_rotate_position_";
		private static final String KEY_MODEL_ID = "msd_model_id";
		private final OffsetPosition offsetPosition;
		private final OffsetPosition rotation;
		/** Eye-candy / resource pack object id, or null to use the model of the block itself. */
		private String modelId;

		public BlockCatenaryWithModelEntity(CatenaryModel catenaryModel, BlockPos pos, BlockState state) {
			super(getType(catenaryModel), pos, state);
			offsetPosition = new OffsetPosition(0, 0, 0);
			rotation = new OffsetPosition(0, 0, 0);
		}

		public void setOffsetPosition(OffsetPosition offsetPosition, OffsetPosition rotation) {
			this.offsetPosition.setX(offsetPosition.getX());
			this.offsetPosition.setY(offsetPosition.getY());
			this.offsetPosition.setZ(offsetPosition.getZ());
			this.rotation.setX(rotation.getX());
			this.rotation.setY(rotation.getY());
			this.rotation.setZ(rotation.getZ());
			setChanged();
			syncData();
		}

		public OffsetPosition getOffsetPosition() {
			return offsetPosition;
		}

		public OffsetPosition getRotation() {
			return rotation;
		}

		public String getModelId() {
			return modelId == null || modelId.isEmpty() ? null : modelId;
		}

		public void setModelId(String modelId) {
			this.modelId = modelId == null || modelId.isEmpty() ? null : modelId;
			setChanged();
			syncData();
		}

		@Override
		public void readCompoundTag(ValueInput valueInput) {
			offsetPosition.setX(valueInput.getDoubleOr(KEY_OFFSET_POSITION + "x", 0));
			offsetPosition.setY(valueInput.getDoubleOr(KEY_OFFSET_POSITION + "y", 0));
			offsetPosition.setZ(valueInput.getDoubleOr(KEY_OFFSET_POSITION + "z", 0));
			rotation.setX(valueInput.getDoubleOr(KEY_ROTATE_POSITION + "x", 0));
			rotation.setY(valueInput.getDoubleOr(KEY_ROTATE_POSITION + "y", 0));
			rotation.setZ(valueInput.getDoubleOr(KEY_ROTATE_POSITION + "z", 0));
			final String storedModelId = valueInput.getStringOr(KEY_MODEL_ID, "");
			modelId = storedModelId.isEmpty() ? null : storedModelId;
		}

		@Override
		public void writeCompoundTag(ValueOutput valueOutput) {
			valueOutput.putDouble(KEY_OFFSET_POSITION + "x", offsetPosition.getX());
			valueOutput.putDouble(KEY_OFFSET_POSITION + "y", offsetPosition.getY());
			valueOutput.putDouble(KEY_OFFSET_POSITION + "z", offsetPosition.getZ());
			valueOutput.putDouble(KEY_ROTATE_POSITION + "x", rotation.getX());
			valueOutput.putDouble(KEY_ROTATE_POSITION + "y", rotation.getY());
			valueOutput.putDouble(KEY_ROTATE_POSITION + "z", rotation.getZ());
			valueOutput.putString(KEY_MODEL_ID, modelId == null ? "" : modelId);
		}

		private static BlockEntityType<?> getType(CatenaryModel catenaryModel) {
			switch (catenaryModel) {
				case CATENARY_SHORT:
					return BlockEntityTypes.CATENARY_WITH_SHORT.get();
				case CATENARY_LONG_TOP:
					return BlockEntityTypes.CATENARY_WITH_LONG_TOP.get();
				case CATENARY_SHORT_TOP:
					return BlockEntityTypes.CATENARY_WITH_SHORT_TOP.get();
				case CATENARY_LONG_COUNTERWEIGHT:
					return BlockEntityTypes.CATENARY_WITH_LONG_COUNTERWEIGHT.get();
				case CATENARY_SHORT_COUNTERWEIGHT:
					return BlockEntityTypes.CATENARY_WITH_SHORT_COUNTERWEIGHT.get();
				case CATENARY_LONG_COUNTERWEIGHT_MIRROR:
					return BlockEntityTypes.CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR.get();
				case CATENARY_SHORT_COUNTERWEIGHT_MIRROR:
					return BlockEntityTypes.CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR.get();
				default:
					return BlockEntityTypes.CATENARY_WITH_LONG.get();
			}
		}
	}

	public enum CatenaryModel {
		CATENARY_LONG("catenary_long", true, false, false, false),
		CATENARY_LONG_TOP("catenary_long_top", true, true, false, false),
		CATENARY_LONG_COUNTERWEIGHT("catenary_long_counterweight", true, false, true, false),
		CATENARY_LONG_COUNTERWEIGHT_MIRROR("catenary_long_counterweight_mirror", true, false, true, true),
		CATENARY_SHORT("catenary_short", false, false, false, false),
		CATENARY_SHORT_TOP("catenary_short_top", false, true, false, false),
		CATENARY_SHORT_COUNTERWEIGHT("catenary_short_counterweight", false, false, true, false),
		CATENARY_SHORT_COUNTERWEIGHT_MIRROR("catenary_short_counterweight_mirror", false, false, true, true);

		private final String modelId;
		private final boolean isLong;
		private final boolean isTop;
		private final boolean hasCounterweight;
		private final boolean isMirror;

		CatenaryModel(String modelId, boolean isLong, boolean isTop, boolean hasCounterweight, boolean isMirror) {
			this.modelId = modelId;
			this.isLong = isLong;
			this.isTop = isTop;
			this.hasCounterweight = hasCounterweight;
			this.isMirror = isMirror;
		}

		public String getModelId() {
			return modelId;
		}

		public boolean isLong() {
			return isLong;
		}

		public boolean isTop() {
			return isTop;
		}

		public boolean isHasCounterweight() {
			return hasCounterweight;
		}

		public boolean isMirror() {
			return isMirror;
		}
	}
	@Override
	public void decorateBlockItem(net.minecraft.world.item.Item.Properties properties) {
		properties.overrideDescription("block.msd.blockCatenaryWithModel");
	}

}
