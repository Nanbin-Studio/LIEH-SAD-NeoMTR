package top.mcmtr.mod.packet;

import it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import top.mcmtr.mod.blocks.BlockYamanoteRailwaySign;

public final class MSDPacketUpdateYamanoteRailwaySignConfig extends PacketHandler {

	private final BlockPos blockPos;
	private final LongAVLTreeSet selectedIds;
	private final String[] signIds;

	public MSDPacketUpdateYamanoteRailwaySignConfig(FriendlyByteBuf packetBufferReceiver) {
		blockPos = BlockPos.of(packetBufferReceiver.readLong());
		final int selectedIdsLength = packetBufferReceiver.readInt();
		selectedIds = new LongAVLTreeSet();
		for (int i = 0; i < selectedIdsLength; i++) {
			selectedIds.add(packetBufferReceiver.readLong());
		}
		final int signLength = packetBufferReceiver.readInt();
		signIds = new String[signLength];
		for (int i = 0; i < signLength; i++) {
			final String signId = packetBufferReceiver.readUtf();
			signIds[i] = signId.isEmpty() ? null : signId;
		}
	}

	public MSDPacketUpdateYamanoteRailwaySignConfig(BlockPos blockPos, LongAVLTreeSet selectedIds, String[] signIds) {
		this.blockPos = blockPos;
		this.selectedIds = selectedIds;
		this.signIds = signIds;
	}

	@Override
	public void write(FriendlyByteBuf packetBufferSender) {
		packetBufferSender.writeLong(blockPos.asLong());
		packetBufferSender.writeInt(selectedIds.size());
		selectedIds.forEach(packetBufferSender::writeLong);
		packetBufferSender.writeInt(signIds.length);
		for (final String signId : signIds) {
			packetBufferSender.writeUtf(signId == null ? "" : signId);
		}
	}

	@Override
	public void runServer(MinecraftServer minecraftServer, ServerPlayer serverPlayer) {
		// both end blocks of a sign hold their own block entity, so keep the sign content in sync on both faces
		BlockYamanoteRailwaySign.setDataOnBothEnds(serverPlayer.level(), blockPos, selectedIds, signIds);
	}
}
