package top.mcmtr.core.tool;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.unimi.dsi.fastutil.objects.ObjectLongImmutablePair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.mcmtr.core.data.Position;
import top.mcmtr.core.serializer.JsonWriter;
import top.mcmtr.core.serializer.SerializedDataBase;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public interface Utilities {

	Logger LOGGER = LogManager.getLogger("MSD-Utilities");

	int MILLIS_PER_SECOND = 1000;

	static boolean isBetween(double value, double value1, double value2) {
		return isBetween(value, value1, value2, 0);
	}

	static boolean isBetween(double value, double value1, double value2, double padding) {
		return value >= Math.min(value1, value2) - padding && value <= Math.max(value1, value2) + padding;
	}

	static boolean isBetween(Position position, Position position1, Position position2, double padding) {
		return isBetween(position, position1.getX(), position1.getY(), position1.getZ(), position2.getX(), position2.getY(), position2.getZ(), padding);
	}

	static boolean isBetween(Position position, Vector position1, Vector position2, double padding) {
		return isBetween(position, position1.x, position1.y, position1.z, position2.x, position2.y, position2.z, padding);
	}

	static boolean isBetween(Position position, double x1, double y1, double z1, double x2, double y2, double z2, double padding) {
		return isBetween(position.getX(), x1, x2, padding) && isBetween(position.getY(), y1, y2, padding) && isBetween(position.getZ(), z1, z2, padding);
	}

	static double clamp(double value, double min, double max) {
		return Math.min(max, Math.max(min, value));
	}

	static int clamp(int value, int min, int max) {
		return Math.min(max, Math.max(min, value));
	}

	static double round(double value, int decimalPlaces) {
		int factor = 1;
		for (int i = 0; i < decimalPlaces; i++) {
			factor *= 10;
		}
		return (double) Math.round(value * factor) / factor;
	}

	static double getAverage(double a, double b) {
		return (a + b) / 2;
	}

	static String numberToPaddedHexString(long value) {
		return numberToPaddedHexString(value, 16);
	}

	static String numberToPaddedHexString(long value, int length) {
		return String.format("%" + length + "s", Long.toHexString(value)).replace(' ', '0').toUpperCase(Locale.ENGLISH);
	}

	static JsonObject parseJson(String data) {
		try {
			return JsonParser.parseString(data).getAsJsonObject();
		} catch (Exception ignored) {
			return new JsonObject();
		}
	}

	static String prettyPrint(JsonElement jsonElement) {
		return new GsonBuilder().setPrettyPrinting().create().toJson(jsonElement);
	}

	static <T extends SerializedDataBase> JsonObject getJsonObjectFromData(T data) {
		final JsonObject jsonObject = new JsonObject();
		data.serializeData(new JsonWriter(jsonObject));
		return jsonObject;
	}

	static <T> boolean sameItems(Collection<T> collection1, Collection<T> collection2) {
		return collection1.containsAll(collection2) && collection2.containsAll(collection1);
	}

	static long measureDuration(Runnable action) {
		final long startMillis = System.currentTimeMillis();
		action.run();
		return System.currentTimeMillis() - startMillis;
	}

	static <T> ObjectLongImmutablePair<T> measureDuration(Supplier<T> action) {
		final long startMillis = System.currentTimeMillis();
		return new ObjectLongImmutablePair<>(action.get(), System.currentTimeMillis() - startMillis);
	}

	static <T> T getElement(List<T> collection, int index) {
		return collection == null || index >= collection.size() || index < -collection.size() ? null : collection.get((index < 0 ? collection.size() : 0) + index);
	}

	static void awaitTermination(ExecutorService executorService) {
		try {
			while (!executorService.awaitTermination(5, TimeUnit.MINUTES)) {
				LOGGER.warn("Termination failed, retrying...");
			}
		} catch (Exception e) {
			LOGGER.error("", e);
		}
	}
}
