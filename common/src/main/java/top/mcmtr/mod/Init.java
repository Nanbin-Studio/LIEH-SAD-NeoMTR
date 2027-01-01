package top.mcmtr.mod;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import top.mcmtr.Constants;
import top.mcmtr.core.MSDMain;
import top.mcmtr.core.serializer.SerializedDataBase;
import top.mcmtr.core.servlet.QueueObject;
import top.mcmtr.loader.MSDRegistry;
import top.mcmtr.mod.config.Config;
import top.mcmtr.mod.packet.MSDNetworking;
import top.mcmtr.mod.packet.MSDPackets;

import java.nio.file.Path;
import java.util.function.Consumer;

public class Init {

	private static MSDMain main;
	private static long lastSavedMillis;
	private static final ObjectArrayList<String> WORLD_ID_LIST = new ObjectArrayList<>();

	public static void init() {
		MSDRegistry.registerDataComponentType("selected_pos", DataComponentTypes.SELECTED_POS);
		MSDRegistry.registerDataComponentType("hold_num", DataComponentTypes.HOLD_NUM);

		Blocks.register();
		Items.register();
		BlockEntityTypes.register();
		CreativeModeTabs.init();

		MSDPackets.register();
		MSDNetworking.setupPacketServer();

		MSDRegistry.registerServerStartingEvent(server -> Config.setGameDirectory(server.getServerDirectory()));
		MSDRegistry.registerTickEvent(Init::tick);
		MSDRegistry.registerPlayerQuitEvent(serverPlayer -> {
			if (main != null) {
				main.save();
			}
		});
		MSDRegistry.registerServerStoppingEvent(server -> {
			if (main != null) {
				main.stop();
				main = null;
			}
		});
	}

	private static void tick(MinecraftServer minecraftServer) {
		if (main == null) {
			final Path savePath = minecraftServer.getWorldPath(LevelResource.ROOT).resolve("msd");
			WORLD_ID_LIST.clear();
			for (final ServerLevel serverLevel : minecraftServer.getAllLevels()) {
				WORLD_ID_LIST.add(getWorldId(serverLevel));
			}
			lastSavedMillis = System.currentTimeMillis();
			main = new MSDMain(savePath, Config.getUseThreadedSimulation(), WORLD_ID_LIST.toArray(new String[0]));
		}

		if (!Config.getUseThreadedSimulation()) {
			main.manualTick();
		}

		final long currentMillis = System.currentTimeMillis();
		if (currentMillis - lastSavedMillis > Constants.AUTOSAVE_INTERVAL) {
			main.save();
			lastSavedMillis = currentMillis;
		}
	}

	public static <T extends SerializedDataBase> void sendMessageC2S(String key, @Nullable MinecraftServer minecraftServer, @Nullable ServerLevel serverLevel, SerializedDataBase data, @Nullable Consumer<T> consumer, @Nullable Class<T> responseDataClass) {
		if (main != null) {
			main.sendMessageC2S(serverLevel == null ? null : WORLD_ID_LIST.indexOf(getWorldId(serverLevel)), new QueueObject(key, data, consumer == null || minecraftServer == null ? null : responseData -> minecraftServer.execute(() -> consumer.accept(responseData)), responseDataClass));
		}
	}

	private static String getWorldId(ServerLevel serverLevel) {
		return serverLevel.dimension().identifier().getNamespace() + "/" + serverLevel.dimension().identifier().getPath();
	}
}
