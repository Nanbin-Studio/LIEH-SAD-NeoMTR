package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import mtr.mappings.BlockDirectionalMapper;
import mtr.mappings.BlockEntityClientSerializableMapper;
import mtr.mappings.EntityBlockMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.mcmtr.core.data.OffsetPosition;

public abstract class BlockNodeBase extends BlockDirectionalMapper implements EntityBlockMapper, IBlock {

	public static final BooleanProperty IS_CONNECTED = BooleanProperty.create("is_connected");

	public BlockNodeBase(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(IS_CONNECTED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(IS_CONNECTED);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return Shapes.block();
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
		return Shapes.empty();
	}

	public static void resetCatenaryNode(net.minecraft.server.level.ServerLevel serverLevel, BlockPos blockPos) {
		final BlockState state = serverLevel.getBlockState(blockPos);
		if (state.getBlock() instanceof BlockNodeBase && state.hasProperty(IS_CONNECTED)) {
			serverLevel.setBlockAndUpdate(blockPos, state.setValue(IS_CONNECTED, false));
		}
	}

	public abstract static class BlockNodeBaseEntity extends BlockEntityClientSerializableMapper {

		private static final String KEY_OFFSET_POSITION = "msd_offset_position_";
		private final OffsetPosition offsetPosition;

		public BlockNodeBaseEntity(BlockEntityType<?> type, BlockPos blockPos, BlockState blockState) {
			super(type, blockPos, blockState);
			offsetPosition = new OffsetPosition(0, 0, 0);
		}

		public void setOffsetPosition(OffsetPosition offsetPosition) {
			this.offsetPosition.setX(offsetPosition.getX());
			this.offsetPosition.setY(offsetPosition.getY());
			this.offsetPosition.setZ(offsetPosition.getZ());
			setChanged();
			syncData();
		}

		public OffsetPosition getOffsetPosition() {
			return offsetPosition;
		}

		@Override
		public void readCompoundTag(ValueInput valueInput) {
			offsetPosition.setX(valueInput.getDoubleOr(KEY_OFFSET_POSITION + "x", 0));
			offsetPosition.setY(valueInput.getDoubleOr(KEY_OFFSET_POSITION + "y", 0));
			offsetPosition.setZ(valueInput.getDoubleOr(KEY_OFFSET_POSITION + "z", 0));
		}

		@Override
		public void writeCompoundTag(ValueOutput valueOutput) {
			valueOutput.putDouble(KEY_OFFSET_POSITION + "x", offsetPosition.getX());
			valueOutput.putDouble(KEY_OFFSET_POSITION + "y", offsetPosition.getY());
			valueOutput.putDouble(KEY_OFFSET_POSITION + "z", offsetPosition.getZ());
		}
	}
}
