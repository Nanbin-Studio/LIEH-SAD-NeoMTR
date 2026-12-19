package top.mcmtr;

import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Constants {

	public static final String MOD_ID = "msd";
	public static final String MOD_NAME = "MTR Station Decoration Addon";
	public static final Logger LOGGER = LogManager.getLogger("Neo MTR-Station-Decoration");

	public static final int AUTOSAVE_INTERVAL = 30000;

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	public static void logException(Exception e, String message) {
		LOGGER.error(message, e);
	}
}
