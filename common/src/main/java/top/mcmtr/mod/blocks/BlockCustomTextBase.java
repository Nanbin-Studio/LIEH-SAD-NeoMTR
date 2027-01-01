package top.mcmtr.mod.blocks;

import mtr.block.IBlock;
import mtr.mappings.BlockEntityClientSerializableMapper;
import mtr.mappings.EntityBlockMapper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketOpenCustomScreen;

public abstract class BlockCustomTextBase extends BlockChangeModelBase implements EntityBlockMapper {

	private final int maxArrivals;

	public BlockCustomTextBase(Properties properties, int maxArrivals, int maxModelNum) {
		super(properties, maxModelNum);
		this.maxArrivals = maxArrivals;
	}

	public int getMaxArrivals() {
		return maxArrivals;
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult blockHitResult) {
		return IBlock.checkHoldingBrush(world, player, () -> {
			final BlockEntity blockEntity = world.getBlockEntity(pos);
			if (blockEntity instanceof BlockCustomTextEntity && player instanceof ServerPlayer) {
				MSDNetworking.sendPacketToClient((ServerPlayer) player, new MSDPacketOpenCustomScreen(pos, maxArrivals));
			}
		});
	}

	public abstract static class BlockCustomTextEntity extends BlockEntityClientSerializableMapper {

		private static final String KEY_MESSAGE = "msd_custom_message";
		private final int maxArrivals;
		private final String[] messages;

		public BlockCustomTextEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int maxArrivals) {
			super(type, pos, state);
			this.maxArrivals = maxArrivals;
			messages = new String[maxArrivals];
		}

		public void setMessages(String[] messages) {
			System.arraycopy(messages, 0, this.messages, 0, Math.min(messages.length, maxArrivals));
			setChanged();
			syncData();
		}

		public String getMessage(int index) {
			if (index >= 0 && index < maxArrivals && messages[index] != null) {
				return messages[index];
			}
			return "";
		}

		@Override
		public void readCompoundTag(ValueInput valueInput) {
			for (int i = 0; i < maxArrivals; i++) {
				messages[i] = valueInput.getStringOr(KEY_MESSAGE + i, "");
			}
		}

		@Override
		public void writeCompoundTag(ValueOutput valueOutput) {
			for (int i = 0; i < maxArrivals; i++) {
				valueOutput.putString(KEY_MESSAGE + i, messages[i] == null ? "" : messages[i]);
			}
		}
	}
}
