package top.mcmtr.core.simulation;

import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.ints.IntIntImmutablePair;
import it.unimi.dsi.fastutil.objects.Object2IntAVLTreeMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.mcmtr.core.serializer.JsonReader;
import top.mcmtr.core.serializer.JsonWriter;
import top.mcmtr.core.serializer.SerializedDataBaseWithId;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;

/**
 * Stores each {@link SerializedDataBaseWithId} as a single JSON file so that saving only touches changed entries.
 * Files are laid out as {@code <rootPath>/<key>/<last 2 hex chars of id>/<id>.json}.
 */
public class FileLoader<T extends SerializedDataBaseWithId> {

	private static final Logger LOGGER = LogManager.getLogger("MSD-FileLoader");

	public final String key;
	private final ObjectSet<T> dataSet;
	private final Path path;
	private final Object2IntAVLTreeMap<String> fileHashes = new Object2IntAVLTreeMap<>();

	public FileLoader(ObjectSet<T> dataSet, Function<JsonReader, T> getData, Path rootPath, String key) {
		this.key = key;
		this.dataSet = dataSet;
		path = rootPath.resolve(key);
		createDirectory(path);
		readJsonFromFile(getData);
	}

	public IntIntImmutablePair save(boolean useReducedHash) {
		final ObjectArrayList<T> dirtyData = new ObjectArrayList<>(dataSet);
		final ObjectArrayList<String> checkFilesToDelete = new ObjectArrayList<>(fileHashes.keySet());
		int filesWritten = 0;

		for (final T data : dirtyData) {
			if (data == null || !data.isValid()) {
				continue;
			}
			final String fileName = data.getHexId();
			final String parentFolderName = getParent(fileName);
			final String parentAndFileName = combineAsPath(parentFolderName, fileName);
			final int hash = dataToJson(data).toString().hashCode();
			if (!fileHashes.containsKey(parentAndFileName) || hash != fileHashes.getInt(parentAndFileName)) {
				createDirectory(path.resolve(parentFolderName));
				try {
					Files.write(path.resolve(parentAndFileName), dataToJson(data).toString().getBytes(StandardCharsets.UTF_8));
					filesWritten++;
				} catch (Exception e) {
					LOGGER.error("", e);
				}
				fileHashes.put(parentAndFileName, hash);
			}
			checkFilesToDelete.remove(parentAndFileName);
		}

		int filesDeleted = 0;
		for (final String fileName : checkFilesToDelete) {
			try {
				if (Files.deleteIfExists(path.resolve(fileName))) {
					filesDeleted++;
				}
			} catch (Exception e) {
				LOGGER.error("", e);
			}
			fileHashes.removeInt(fileName);
		}
		return new IntIntImmutablePair(filesWritten, filesDeleted);
	}

	private void readJsonFromFile(Function<JsonReader, T> getData) {
		try (final java.util.stream.Stream<Path> pathStream = Files.list(path)) {
			pathStream.forEach(idFolder -> {
				try (final java.util.stream.Stream<Path> folderStream = Files.list(idFolder)) {
					folderStream.forEach(idFile -> processFile(getData, idFile));
				} catch (Exception e) {
					LOGGER.error("", e);
				}
				try {
					Files.deleteIfExists(idFolder);
				} catch (Exception ignored) {
				}
			});
		} catch (Exception e) {
			LOGGER.error("", e);
		}
	}

	private void processFile(Function<JsonReader, T> getData, Path idFile) {
		try {
			final JsonObject jsonObject = top.mcmtr.core.tool.Utilities.parseJson(new String(Files.readAllBytes(idFile), StandardCharsets.UTF_8));
			if (jsonObject.size() == 0) {
				return;
			}
			final T data = getData.apply(new JsonReader(jsonObject));
			if (data != null) {
				if (data.isValid()) {
					dataSet.add(data);
					fileHashes.put(combineAsPath(idFile.getParent().getFileName().toString(), idFile.getFileName().toString()), jsonObject.toString().hashCode());
				} else {
					LOGGER.warn("Skipping invalid data: {}", data);
				}
			}
		} catch (Exception e) {
			LOGGER.error("", e);
		}
	}

	private static JsonObject dataToJson(SerializedDataBaseWithId data) {
		final JsonObject jsonObject = new JsonObject();
		data.serializeData(new JsonWriter(jsonObject));
		return jsonObject;
	}

	private static String getParent(String fileName) {
		return fileName.substring(Math.max(0, fileName.length() - 2));
	}

	private static String combineAsPath(String parentFolderName, String fileName) {
		return String.format("%s/%s", parentFolderName, fileName);
	}

	private static void createDirectory(Path path) {
		if (!Files.exists(path)) {
			try {
				Files.createDirectories(path);
			} catch (Exception e) {
				LOGGER.error("", e);
			}
		}
	}
}
