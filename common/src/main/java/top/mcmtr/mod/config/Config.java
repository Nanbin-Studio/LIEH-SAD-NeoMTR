package top.mcmtr.mod.config;

import com.google.gson.JsonObject;
import top.mcmtr.Constants;
import top.mcmtr.core.tool.Utilities;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

public class Config {

	private static int rigidCatenarySegmentLength = 1;
	private static int yuuniPIDSMaxViewDistance = 128;
	private static int yamanoteRailwaySignMaxViewDistance = 128;
	private static int customTextSignMaxViewDistance = 128;
	private static int electricCurvatureScale = 100;
	private static boolean useThreadedSimulation = false;

	private static final String SEGMENT_LENGTH = "rigid_catenary_segment_length";
	private static final String PIDS_MAX_VIEW_DISTANCE = "yuuni_pids_max_view_distance";
	private static final String RAILWAY_SIGN_MAX_VIEW_DISTANCE = "railway_sign_max_view_distance";
	private static final String TEXT_SIGN_MAX_VIEW_DISTANCE = "custom_text_sign_max_view_distance";
	private static final String ELECTRIC_CURVATURE_SCALE = "electric_curvature_scale";
	private static final String USE_THREADED_SIMULATION = "use_threaded_simulation";

	public static final int MAX_VIEW_DISTANCE = 256;
	public static final int MAX_ELECTRIC_CURVATURE_SCALE = 800;

	private static Path gameDirectory = null;

	public static void setGameDirectory(Path path) {
		gameDirectory = path;
	}

	private static Path configPath() {
		return (gameDirectory == null ? top.mcmtr.loader.MSDRegistry.getGameDirectory() : gameDirectory).resolve("config").resolve("msd.json");
	}

	public static void setRigidCatenarySegmentLength(int rigidCatenarySegmentLength) {
		Config.rigidCatenarySegmentLength = rigidCatenarySegmentLength;
		writeToFile();
	}

	public static void setYuuniPIDSMaxViewDistance(int yuuniPIDSMaxViewDistance) {
		Config.yuuniPIDSMaxViewDistance = yuuniPIDSMaxViewDistance;
		writeToFile();
	}

	public static void setYamanoteRailwaySignMaxViewDistance(int yamanoteRailwaySignMaxViewDistance) {
		Config.yamanoteRailwaySignMaxViewDistance = yamanoteRailwaySignMaxViewDistance;
		writeToFile();
	}

	public static void setCustomTextSignMaxViewDistance(int customTextSignMaxViewDistance) {
		Config.customTextSignMaxViewDistance = customTextSignMaxViewDistance;
		writeToFile();
	}

	public static void setElectricCurvatureScale(int electricCurvatureScale) {
		Config.electricCurvatureScale = electricCurvatureScale;
		writeToFile();
	}

	public static int getRigidCatenarySegmentLength() {
		return rigidCatenarySegmentLength;
	}

	public static int getYuuniPIDSMaxViewDistance() {
		return yuuniPIDSMaxViewDistance;
	}

	public static int getYamanoteRailwaySignMaxViewDistance() {
		return yamanoteRailwaySignMaxViewDistance;
	}

	public static int getCustomTextSignMaxViewDistance() {
		return customTextSignMaxViewDistance;
	}

	public static int getElectricCurvatureScale() {
		return electricCurvatureScale;
	}

	public static boolean getUseThreadedSimulation() {
		return useThreadedSimulation;
	}

	public static void setUseThreadedSimulation(boolean useThreadedSimulation) {
		Config.useThreadedSimulation = useThreadedSimulation;
	}

	public static void refreshProperties() {
		Constants.LOGGER.info("Refreshed MSD config");
		final Path configPath = configPath();
		try {
			final JsonObject jsonConfig = Utilities.parseJson(new String(Files.readAllBytes(configPath), StandardCharsets.UTF_8));
			try {
				rigidCatenarySegmentLength = jsonConfig.get(SEGMENT_LENGTH).getAsInt();
				if (rigidCatenarySegmentLength < 1 || rigidCatenarySegmentLength > 4) {
					Constants.LOGGER.error("error! Rigid Catenary Segment Length must be >= 1 & <= 4");
					rigidCatenarySegmentLength = 1;
				}
			} catch (Exception ignored) {
			}
			try {
				yuuniPIDSMaxViewDistance = jsonConfig.get(PIDS_MAX_VIEW_DISTANCE).getAsInt();
			} catch (Exception ignored) {
			}
			try {
				yamanoteRailwaySignMaxViewDistance = jsonConfig.get(RAILWAY_SIGN_MAX_VIEW_DISTANCE).getAsInt();
			} catch (Exception ignored) {
			}
			try {
				customTextSignMaxViewDistance = jsonConfig.get(TEXT_SIGN_MAX_VIEW_DISTANCE).getAsInt();
			} catch (Exception ignored) {
			}
			try {
				electricCurvatureScale = jsonConfig.get(ELECTRIC_CURVATURE_SCALE).getAsInt();
			} catch (Exception ignored) {
			}
			try {
				useThreadedSimulation = jsonConfig.get(USE_THREADED_SIMULATION).getAsBoolean();
			} catch (Exception ignored) {
			}
		} catch (Exception e) {
			writeToFile();
		}
	}

	private static void writeToFile() {
		final Path configPath = configPath();
		final JsonObject jsonConfig = new JsonObject();
		jsonConfig.addProperty(SEGMENT_LENGTH, rigidCatenarySegmentLength);
		jsonConfig.addProperty(PIDS_MAX_VIEW_DISTANCE, yuuniPIDSMaxViewDistance);
		jsonConfig.addProperty(RAILWAY_SIGN_MAX_VIEW_DISTANCE, yamanoteRailwaySignMaxViewDistance);
		jsonConfig.addProperty(TEXT_SIGN_MAX_VIEW_DISTANCE, customTextSignMaxViewDistance);
		jsonConfig.addProperty(ELECTRIC_CURVATURE_SCALE, electricCurvatureScale);
		jsonConfig.addProperty(USE_THREADED_SIMULATION, useThreadedSimulation);
		try {
			if (!Files.exists(configPath.getParent())) {
				Files.createDirectories(configPath.getParent());
			}
			Files.write(configPath, Collections.singleton(Utilities.prettyPrint(jsonConfig)), StandardCharsets.UTF_8);
			Constants.LOGGER.info("Wrote MSD config to file");
		} catch (IOException e) {
			Constants.logException(e, "Configuration file write exception");
		}
	}
}
