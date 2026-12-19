package top.mcmtr.mod.packet;

import mtr.util.UtilitiesClient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import top.mcmtr.mod.blocks.BlockCatenaryNode;
import top.mcmtr.mod.blocks.BlockCatenaryWithModel;
import top.mcmtr.mod.blocks.BlockCustomTextBase;
import top.mcmtr.mod.blocks.BlockYamanoteRailwaySign;
import top.mcmtr.mod.screen.CatenaryScreen;
import top.mcmtr.mod.screen.CatenaryWithModelScreen;
import top.mcmtr.mod.screen.CustomTextScreen;
import top.mcmtr.mod.screen.RigidCatenaryShapeModifierScreen;
import top.mcmtr.mod.screen.YamanoteRailwaySignScreen;

public final class MSDClientPacketHelper {

	public static void openMSDBlockEntityScreen(BlockPos blockPos) {
		getBlockEntity(blockPos, blockEntity -> {
			if (blockEntity instanceof BlockYamanoteRailwaySign.BlockYamanoteRailwaySignEntity) {
				openScreen(new YamanoteRailwaySignScreen(blockPos));
			}
		});
	}

	public static void openCatenaryScreen(boolean isConnected, BlockPos blockPos) {
		getBlockEntity(blockPos, blockEntity -> {
			if (blockEntity instanceof BlockCatenaryNode.BlockCatenaryNodeEntity) {
				openScreen(new CatenaryScreen(isConnected, blockPos));
			}
		});
	}

	public static void openCustomTextScreen(BlockPos blockPos, int maxArrivals) {
		getBlockEntity(blockPos, blockEntity -> {
			if (blockEntity instanceof BlockCustomTextBase.BlockCustomTextEntity) {
				openScreen(new CustomTextScreen(blockPos, maxArrivals));
			}
		});
	}

	public static void openRigidCatenaryShapeModifierScreen(String rigidCatenaryId) {
		openScreen(new RigidCatenaryShapeModifierScreen(rigidCatenaryId));
	}

	public static void openCatenaryWithModelScreen(BlockPos blockPos, boolean isConnected) {
		getBlockEntity(blockPos, blockEntity -> {
			if (blockEntity instanceof BlockCatenaryWithModel.BlockCatenaryWithModelEntity) {
				openScreen(new CatenaryWithModelScreen(blockPos, isConnected));
			}
		});
	}

	private static void openScreen(net.minecraft.client.gui.screens.Screen screen) {
		final Minecraft minecraft = Minecraft.getInstance();
		final net.minecraft.client.gui.screens.Screen currentScreen = UtilitiesClient.getScreen(minecraft);
		if (currentScreen == null || currentScreen.getClass() != screen.getClass()) {
			minecraft.setScreenAndShow(screen);
		}
	}

	private static void getBlockEntity(BlockPos blockPos, java.util.function.Consumer<BlockEntity> consumer) {
		final ClientLevel clientLevel = Minecraft.getInstance().level;
		if (clientLevel != null) {
			final BlockEntity blockEntity = clientLevel.getBlockEntity(blockPos);
			if (blockEntity != null) {
				consumer.accept(blockEntity);
			}
		}
	}
}
