package top.mcmtr.mod;

import mtr.client.ClientData;
import mtr.data.RailwayData;
import mtr.data.Station;
import mtr.data.PIDSType;
import mtr.render.RenderPIDS;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import top.mcmtr.loader.MSDRegistryClient;
import top.mcmtr.core.operation.MSDDataRequest;
import top.mcmtr.mod.blocks.BlockCatenaryWithModel;
import top.mcmtr.mod.client.MSDMinecraftClientData;
import top.mcmtr.mod.config.Config;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPacketRequestData;
import top.mcmtr.mod.render.RenderCatenaryModel;
import top.mcmtr.mod.render.RenderCustomText;
import top.mcmtr.mod.render.RenderYamanoteRailwaySign;

public class InitClient {

	private static long lastMillis = 0;
	private static long gameMillis = 0;
	private static long lastUpdatePacketMillis = 0;
	private static net.minecraft.client.multiplayer.ClientLevel lastLevel = null;

	public static void init() {
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_2_EVEN, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_2_ODD, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_3_EVEN, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_3_ODD, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_4_EVEN, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_4_ODD, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_5_EVEN, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_5_ODD, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_6_EVEN, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_6_ODD, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_7_EVEN, RenderYamanoteRailwaySign::new);
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_RAILWAY_SIGN_ENTITY_7_ODD, RenderYamanoteRailwaySign::new);

		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.STANDING_SIGN, dispatcher -> new RenderCustomText<>(dispatcher, 3, 8F, 14.5F, 7.01F, 15F, 11F, true, 2F, 3.1F, 6.2F, 0.004F, 0xFFFFFF, 0x000000, 0x000000));
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.STANDING_SIGN_1, dispatcher -> new RenderCustomText<>(dispatcher, 1, 2.5F, 9.25F, 7.65F, 4F, 11F, true, 1.6F, 1.6F, 3.2F, 0.0625F, 0xFFFFFF));

		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YUUNI_PIDS, dispatcher -> new RenderPIDS<>(dispatcher, 2, 1, 2.5F, 7.5F, 6F, 6.5F, 27, true, true, PIDSType.PIDS, 0xFFFF9900, 0xFFFF9900, 1.25F, false));
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YUUNI_2_PIDS, dispatcher -> new RenderPIDS<>(dispatcher, 1, 1, 4F, 7.5F, 5.9F, 2.5F, 24, true, true, PIDSType.PIDS, 0xFFFF9900, 0xFF00FF00, 1F, false));
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_4_PIDS, dispatcher -> new RenderPIDS<>(dispatcher, 3, 1, 0F, 15F, 7F, 6F, 32, true, true, PIDSType.PIDS, 0xFFFF9900, 0xFFFF9900, 1F, false));
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_5_PIDS, dispatcher -> new RenderPIDS<>(dispatcher, 3, 1, -4F, 15F, 7F, 6F, 40, true, true, PIDSType.PIDS, 0xFFFF9900, 0xFFFF9900, 1F, false));
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_6_PIDS, dispatcher -> new RenderPIDS<>(dispatcher, 3, 1, -8F, 15F, 7F, 6F, 48, true, true, PIDSType.PIDS, 0xFFFF9900, 0xFFFF9900, 1F, false));
		MSDRegistryClient.registerTileEntityRenderer(BlockEntityTypes.YAMANOTE_7_PIDS, dispatcher -> new RenderPIDS<>(dispatcher, 3, 1, -12F, 15F, 7F, 6F, 56, true, true, PIDSType.PIDS, 0xFFFF9900, 0xFFFF9900, 1F, false));

		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_LONG, BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG);
		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_LONG_TOP, BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_TOP);
		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_SHORT, BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT);
		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_SHORT_TOP, BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_TOP);
		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_LONG_COUNTERWEIGHT, BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_COUNTERWEIGHT);
		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_LONG_COUNTERWEIGHT_MIRROR, BlockCatenaryWithModel.CatenaryModel.CATENARY_LONG_COUNTERWEIGHT_MIRROR);
		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_SHORT_COUNTERWEIGHT, BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_COUNTERWEIGHT);
		registerCatenaryModelRenderer(BlockEntityTypes.CATENARY_WITH_SHORT_COUNTERWEIGHT_MIRROR, BlockCatenaryWithModel.CatenaryModel.CATENARY_SHORT_COUNTERWEIGHT_MIRROR);

		MSDRegistryClient.registerTickEvent(InitClient::tick);
		Config.refreshProperties();
	}

	private static void registerCatenaryModelRenderer(mtr.RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<BlockCatenaryWithModel.BlockCatenaryWithModelEntity>> blockEntityType, BlockCatenaryWithModel.CatenaryModel model) {
		MSDRegistryClient.registerTileEntityRenderer(blockEntityType, dispatcher -> new RenderCatenaryModel<>(dispatcher, model));
	}

	private static void tick(Minecraft minecraft) {
		incrementGameMillis();

		if (minecraft.level != lastLevel) {
			lastLevel = minecraft.level;
			MSDMinecraftClientData.reset();
			lastUpdatePacketMillis = 0;
		}

		final LocalPlayer player = minecraft.player;
		if (player != null && lastUpdatePacketMillis >= 0 && gameMillis - lastUpdatePacketMillis > 500) {
			final MSDDataRequest dataRequest = new MSDDataRequest(player.getStringUUID(), new top.mcmtr.core.data.Position(player.getBlockX(), player.getBlockY(), player.getBlockZ()), minecraft.options.renderDistance().get() * 16L);
			dataRequest.writeExistingIds(MSDMinecraftClientData.getInstance());
			MSDNetworking.sendPacketToServer(new MSDPacketRequestData(dataRequest));
			lastUpdatePacketMillis = -1;
		}
	}

	public static long getGameMillis() {
		return gameMillis;
	}

	public static void incrementGameMillis() {
		final long currentMillis = System.currentTimeMillis();
		final long millisElapsed = currentMillis - lastMillis;
		lastMillis = currentMillis;
		gameMillis += millisElapsed;
	}

	public static Station findStation(BlockPos blockPos) {
		return RailwayData.getStation(ClientData.STATIONS, ClientData.DATA_CACHE, blockPos);
	}
}
