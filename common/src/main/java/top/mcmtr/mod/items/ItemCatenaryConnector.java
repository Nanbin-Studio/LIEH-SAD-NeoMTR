package top.mcmtr.mod.items;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import top.mcmtr.core.data.Catenary;
import top.mcmtr.core.data.CatenaryType;
import top.mcmtr.core.data.OffsetPosition;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.data.TwoPositionsBase;
import top.mcmtr.mod.blocks.BlockNodeBase;
import top.mcmtr.mod.packet.MSDPacketDeleteData;
import top.mcmtr.mod.packet.MSDPacketUpdateData;

public final class ItemCatenaryConnector extends ItemBlockClickingBase {

	public ItemCatenaryConnector(Properties properties, boolean isConnector, CatenaryType catenaryType) {
		super(properties, isConnector, catenaryType);
	}

	@Override
	protected void onConnect(Level world, ItemStack stack, BlockState stateStart, BlockState stateEnd, BlockPos posStart, BlockPos posEnd, @Nullable ServerPlayer player) {
		if (catenaryType == null || !(world instanceof ServerLevel)) {
			return;
		}

		final BlockNodeBase.BlockNodeBaseEntity startBlockEntity = world.getBlockEntity(posStart) instanceof BlockNodeBase.BlockNodeBaseEntity ? (BlockNodeBase.BlockNodeBaseEntity) world.getBlockEntity(posStart) : null;
		final BlockNodeBase.BlockNodeBaseEntity endBlockEntity = world.getBlockEntity(posEnd) instanceof BlockNodeBase.BlockNodeBaseEntity ? (BlockNodeBase.BlockNodeBaseEntity) world.getBlockEntity(posEnd) : null;
		if (startBlockEntity == null || endBlockEntity == null) {
			return;
		}

		final OffsetPosition offsetPositionStart = startBlockEntity.getOffsetPosition();
		final OffsetPosition offsetPositionEnd = endBlockEntity.getOffsetPosition();
		final Position positionStart = new Position(posStart.getX(), posStart.getY(), posStart.getZ());
		final Position positionEnd = new Position(posEnd.getX(), posEnd.getY(), posEnd.getZ());
		if (Catenary.verifyPosition(positionStart, positionEnd, offsetPositionStart, offsetPositionEnd)) {
			final Catenary catenary = new Catenary(positionStart, positionEnd, offsetPositionStart, offsetPositionEnd, catenaryType);
			world.setBlockAndUpdate(posStart, stateStart.setValue(BlockNodeBase.IS_CONNECTED, true));
			world.setBlockAndUpdate(posEnd, stateEnd.setValue(BlockNodeBase.IS_CONNECTED, true));
			MSDPacketUpdateData.sendDirectlyToServerCatenary((ServerLevel) world, catenary);
		}
	}

	@Override
	protected void onRemove(Level world, BlockPos posStart, BlockPos posEnd, @Nullable ServerPlayer player) {
		if (world instanceof ServerLevel) {
			MSDPacketDeleteData.sendDirectlyToServerCatenaryId((ServerLevel) world, TwoPositionsBase.getHexId(new Position(posStart.getX(), posStart.getY(), posStart.getZ()), new Position(posEnd.getX(), posEnd.getY(), posEnd.getZ())));
		}
	}
}
