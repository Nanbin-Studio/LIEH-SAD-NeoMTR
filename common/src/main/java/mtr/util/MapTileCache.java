package mtr.util;

import com.mojang.blaze3d.platform.NativeImage;
import mtr.MTR;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Records the terrain the player has been through, in the same way a minimap mod does, and stores it as
 * 256 x 256 block image tiles so that it can be shown in the dashboard and on the web map.
 * <br/>
 * Instead of re-rendering whole tiles (which is how Minecraft Transit Railway 4.0 does it and which leaves
 * holes behind when the player moves faster than the tiles can be regenerated), the terrain of a chunk is
 * sampled once, at the moment the chunk is loaded by the client, and written into the tile that contains it.
 * Everything that has ever been recorded stays on the map, so the map keeps growing into a world map as the
 * player explores, exactly like a minimap.
 * <br/>
 * Terrain shading is ported from MTR 4.0's {@code MapTileResource}: pixels are shaded by comparing the
 * surface height with the height of the row above, grass and foliage use the biome colours, and water is
 * blended with the colour of the blocks below it.
 * <br/>
 * All methods must be called from the render thread.
 */
public final class MapTileCache {

	/** The size (in blocks) of a single tile. */
	public static final int TILE_SIZE = MapTilePaths.TILE_SIZE;
	/** The size (in blocks) of a single chunk. */
	private static final int CHUNK_SIZE = 16;
	/** How many blocks below a water surface are checked when blending water colours. */
	private static final int WATER_DEPTH_CHECK = 16;

	/** How many chunks are recorded per client tick. */
	private static final int CHUNKS_PER_TICK = 16;
	/** How often a changed tile is written to disk. */
	private static final int SAVE_INTERVAL = 500;
	/** How long to wait between two sweeps of the chunks around the player. */
	private static final int SWEEP_INTERVAL = 3000;
	/** The radius of the sweep around the player, in chunks. */
	private static final int SWEEP_RADIUS = 16;
	/** How long a tile that is being recorded stays in memory after it was last recorded. */
	private static final int RECORDED_LIFESPAN = 15000;
	/** How long a tile that is currently displayed stays in memory after it was last drawn. */
	private static final int DISPLAYED_LIFESPAN = 3000;

	/** Elevation shading values, matching MTR 4.0. */
	private static final float SHADOW_HIGHER = 1F;
	private static final float SHADOW_LOWER = 0.8F;
	private static final float SHADOW_FLAT = 0.9F;

	private static final Random RANDOM = new Random();

	// See https://github.com/jpenilla/squaremap/blob/master/common/src/main/java/xyz/jpenilla/squaremap/common/data/BiomeColors.java
	private static final Set<Block> GRASS_COLOR_BLOCKS = Set.of(
			Blocks.GRASS_BLOCK,
			Blocks.SHORT_GRASS,
			Blocks.TALL_GRASS,
			Blocks.FERN,
			Blocks.LARGE_FERN,
			Blocks.POTTED_FERN,
			Blocks.SUGAR_CANE
	);
	private static final Set<Block> FOLIAGE_COLOR_BLOCKS = Set.of(
			Blocks.VINE,
			Blocks.OAK_LEAVES,
			Blocks.JUNGLE_LEAVES,
			Blocks.ACACIA_LEAVES,
			Blocks.DARK_OAK_LEAVES,
			Blocks.MANGROVE_LEAVES
	);

	private static final Map<Long, Tile> TILES = new HashMap<>();
	/** Chunks that should be recorded, packed with {@link ChunkPos#pack(int, int)}. */
	private static final Set<Long> PENDING_CHUNKS = ConcurrentHashMap.newKeySet();

	private static long nextSaveTime;
	private static long nextSweepTime;
	private static int sweepIndex = -1;
	private static MapType mapType = MapType.SATELLITE;

	@Nullable
	private static Level cachedWorld;

	/**
	 * Queues the given client chunk for recording. Empty chunks are skipped, because the client does not
	 * know their contents yet; they are recorded once the full chunk data arrives.
	 * <br/>
	 * This is called from the chunk load event and is therefore thread safe.
	 *
	 * @param chunk the chunk that was loaded
	 */
	public static void recordChunk(LevelChunk chunk) {
		if (chunk.isEmpty()) {
			return;
		}
		final ChunkPos chunkPos = chunk.getPos();
		PENDING_CHUNKS.add(ChunkPos.pack(chunkPos.x(), chunkPos.z()));
	}

	/**
	 * Records the queued chunks and keeps the map of the area around the player up to date.
	 * Should be called once per client tick.
	 */
	public static void tick() {
		final Minecraft minecraft = Minecraft.getInstance();
		final Level world = minecraft.level;
		if (world == null) {
			PENDING_CHUNKS.clear();
			sweepIndex = -1;
			return;
		}
		checkWorld(world);

		final long currentTime = System.currentTimeMillis();

		// Record the chunks that have just been loaded
		for (int i = 0; i < CHUNKS_PER_TICK && !PENDING_CHUNKS.isEmpty(); i++) {
			final Iterator<Long> iterator = PENDING_CHUNKS.iterator();
			final long packedChunkPos = iterator.next();
			iterator.remove();
			recordChunkNow(world, ChunkPos.getX(packedChunkPos), ChunkPos.getZ(packedChunkPos));
		}

		// Keep recording the area around the player, so that changes to the world show up on the map
		final LocalPlayer player = minecraft.player;
		if (player != null) {
			sweepNearbyChunks(minecraft, world, player, currentTime);
		}

		// Write the changed tiles to disk, one at a time, to avoid frame spikes
		if (currentTime > nextSaveTime) {
			nextSaveTime = currentTime + SAVE_INTERVAL;
			saveChangedTile();
		}

		// Release tiles that are no longer used
		if (!TILES.isEmpty()) {
			TILES.values().removeIf(tile -> {
				if (currentTime <= tile.fetchTimeout) {
					return false;
				}
				tile.release();
				return true;
			});
		}
	}

	/**
	 * Gets the texture of the tile containing the given tile coordinates, creating it from the recorded
	 * terrain if this tile has not been used in this session yet.
	 *
	 * @param tileX the tile coordinate (block coordinate divided by {@link #TILE_SIZE})
	 * @param tileY the tile Y coordinate, only used for {@link MapType#DYNAMIC}
	 * @param tileZ the tile coordinate (block coordinate divided by {@link #TILE_SIZE})
	 * @return the tile texture, or {@code null} if nothing has been recorded for this tile yet
	 */
	@Nullable
	public static DynamicTexture getTile(int tileX, int tileY, int tileZ) {
		final Level world = Minecraft.getInstance().level;
		if (world == null) {
			return null;
		}
		checkWorld(world);

		final Tile tile = getOrCreateTile(world, tileX, mapType == MapType.DYNAMIC ? tileY : 0, tileZ);
		tile.fetchTimeout = System.currentTimeMillis() + DISPLAYED_LIFESPAN + RANDOM.nextInt(500);
		return tile.ensureTexture();
	}

	/**
	 * Sets the type of map that gets recorded. All cached tiles are discarded if the type changes.
	 */
	public static void setMapType(MapType newMapType) {
		if (mapType != newMapType) {
			mapType = newMapType;
			releaseAll();
		}
	}

	public static MapType getMapType() {
		return mapType;
	}

	/**
	 * @return the directory the map tiles of all worlds are stored in
	 */
	public static Path getTileRoot() {
		return MapTilePaths.getRoot();
	}

	private static void sweepNearbyChunks(Minecraft minecraft, Level world, LocalPlayer player, long currentTime) {
		final int radius = Math.max(1, Math.min(SWEEP_RADIUS, minecraft.options.getEffectiveRenderDistance()));
		final int side = radius * 2 + 1;

		if (sweepIndex < 0) {
			if (currentTime < nextSweepTime) {
				return;
			}
			sweepIndex = 0;
		}

		final int centerChunkX = player.blockPosition().getX() >> 4;
		final int centerChunkZ = player.blockPosition().getZ() >> 4;

		for (int i = 0; i < CHUNKS_PER_TICK && sweepIndex < side * side; i++, sweepIndex++) {
			recordChunkNow(world, centerChunkX + sweepIndex % side - radius, centerChunkZ + sweepIndex / side - radius);
		}

		if (sweepIndex >= side * side) {
			sweepIndex = -1;
			nextSweepTime = currentTime + SWEEP_INTERVAL;
		}
	}

	/**
	 * Samples the terrain of a single chunk and writes it into the tile that contains it.
	 */
	private static void recordChunkNow(Level world, int chunkX, int chunkZ) {
		if (!world.hasChunk(chunkX, chunkZ)) {
			return;
		}

		final Minecraft minecraft = Minecraft.getInstance();
		final int y = mapType == MapType.DYNAMIC ? minecraft.player == null ? 0 : minecraft.player.blockPosition().getY() : 0;
		final int minBlockX = chunkX * CHUNK_SIZE;
		final int minBlockZ = chunkZ * CHUNK_SIZE;
		final int tileX = Math.floorDiv(minBlockX, TILE_SIZE);
		final int tileZ = Math.floorDiv(minBlockZ, TILE_SIZE);
		final Tile tile = getOrCreateTile(world, tileX, y, tileZ);
		final int offsetX = minBlockX - tileX * TILE_SIZE;
		final int offsetZ = minBlockZ - tileZ * TILE_SIZE;

		boolean modified = false;
		for (int localX = 0; localX < CHUNK_SIZE; localX++) {
			final int blockX = minBlockX + localX;
			Integer previousY = null;

			// The row above the chunk is only sampled for the elevation shading of the first row
			for (int localZ = -1; localZ < CHUNK_SIZE; localZ++) {
				final int blockZ = minBlockZ + localZ;

				if (!world.hasChunk(blockX >> 4, blockZ >> 4)) {
					previousY = null;
					continue;
				}

				final int blockY = getSurfaceY(world, blockX, blockZ, y);
				final float elevationShadow;
				if (previousY == null) {
					elevationShadow = SHADOW_FLAT;
				} else if (blockY > previousY) {
					elevationShadow = SHADOW_HIGHER;
				} else if (blockY < previousY) {
					elevationShadow = SHADOW_LOWER;
				} else {
					elevationShadow = SHADOW_FLAT;
				}
				previousY = blockY;

				// Only the rows inside the chunk are written; the row above only provides shading
				if (localZ >= 0) {
					final Color color = getBlockColor(world, blockX, blockY, blockZ);
					final float lightLevel = getLightLevel(world, blockX, blockY, blockZ);
					final int red = Math.min(255, Math.round(color.getRed() * elevationShadow * lightLevel));
					final int green = Math.min(255, Math.round(color.getGreen() * elevationShadow * lightLevel));
					final int blue = Math.min(255, Math.round(color.getBlue() * elevationShadow * lightLevel));
					modified |= tile.setPixel(offsetX + localX, offsetZ + localZ, 0xFF000000 | (red << 16) | (green << 8) | blue);
				}
			}
		}

		if (modified) {
			tile.generated = true;
			tile.needsUpload = true;
			tile.needsSave = true;
		}

		tile.fetchTimeout = Math.max(tile.fetchTimeout, System.currentTimeMillis() + RECORDED_LIFESPAN);
	}

	/**
	 * @return the Y level of the block that should be drawn, which is the surface unless the
	 * {@link MapType#DYNAMIC} map type is used
	 */
	private static int getSurfaceY(Level world, int blockX, int blockZ, int tileY) {
		final int topY = world.getHeight(Heightmap.Types.MOTION_BLOCKING, blockX, blockZ) - 1;

		if (mapType == MapType.DYNAMIC && tileY < topY) {
			int currentY = tileY;
			while (true) {
				if (currentY < world.getMinY() || !world.isEmptyBlock(new BlockPos(blockX, currentY, blockZ))) {
					break;
				} else {
					currentY--;
				}
			}
			return currentY;
		} else {
			return topY;
		}
	}

	private static float getLightLevel(Level world, int blockX, int blockY, int blockZ) {
		if (mapType != MapType.DYNAMIC) {
			return 1;
		}

		final BlockPos lightReferencePos = new BlockPos(blockX, blockY + 1, blockZ);
		final LevelLightEngine lightEngine = world.getLightEngine();
		final int blockLight = lightEngine.getLayerListener(LightLayer.BLOCK).getLightValue(lightReferencePos);
		final int skyLight = lightEngine.getLayerListener(LightLayer.SKY).getLightValue(lightReferencePos);
		return (Math.max(blockLight, skyLight) + 5) / 20F;
	}

	/**
	 * Get the block colour at the specified position, taking into account grass, foliage, and water colours.
	 * For water, draw some underwater blocks as well.
	 *
	 * @param world  the level to read blocks from
	 * @param blockX the block X coordinate
	 * @param blockY the block Y coordinate
	 * @param blockZ the block Z coordinate
	 * @return the block colour (RGB)
	 */
	private static Color getBlockColor(Level world, int blockX, int blockY, int blockZ) {
		final BlockPos blockPos = new BlockPos(blockX, blockY, blockZ);
		final BlockState blockState = world.getBlockState(blockPos);
		final Block block = blockState.getBlock();
		final int defaultColor = blockState.getMapColor(world, blockPos).col;
		final BiomeSpecialEffects biomeEffects = world.getBiome(blockPos).value().getSpecialEffects();

		if (GRASS_COLOR_BLOCKS.contains(block)) {
			return new Color(biomeEffects.grassColorOverride().orElse(defaultColor));
		} else if (FOLIAGE_COLOR_BLOCKS.contains(block)) {
			return new Color(biomeEffects.foliageColorOverride().orElse(defaultColor));
		} else if (block.defaultMapColor() == MapColor.WATER) {
			for (int i = 1; i < WATER_DEPTH_CHECK; i++) {
				final BlockPos checkPos = blockPos.below(i);
				if (world.getBlockState(checkPos).getMapColor(world, checkPos) != MapColor.WATER) {
					return blendColors(getBlockColor(world, checkPos.getX(), checkPos.getY(), checkPos.getZ()), WATER_DEPTH_CHECK - i, new Color(biomeEffects.waterColor()), i + WATER_DEPTH_CHECK);
				}
			}
			return new Color(biomeEffects.waterColor());
		} else {
			return new Color(defaultColor);
		}
	}

	private static Color blendColors(Color color1, int weight1, Color color2, int weight2) {
		final int red = (color1.getRed() * weight1 + color2.getRed() * weight2) / (weight1 + weight2);
		final int green = (color1.getGreen() * weight1 + color2.getGreen() * weight2) / (weight1 + weight2);
		final int blue = (color1.getBlue() * weight1 + color2.getBlue() * weight2) / (weight1 + weight2);
		return new Color(red, green, blue);
	}

	private static Tile getOrCreateTile(Level world, int tileX, int tileY, int tileZ) {
		final long key = BlockPos.asLong(tileX, tileY, tileZ);
		Tile tile = TILES.get(key);
		if (tile == null) {
			tile = new Tile(world, tileX, tileY, tileZ);
			TILES.put(key, tile);
		}
		return tile;
	}

	private static void saveChangedTile() {
		for (final Tile tile : TILES.values()) {
			if (tile.needsSave) {
				tile.writeToDisk();
				return;
			}
		}
	}

	private static void checkWorld(Level world) {
		if (cachedWorld != world) {
			cachedWorld = world;
			PENDING_CHUNKS.clear();
			sweepIndex = -1;
			nextSweepTime = 0;
			releaseAll();
		}
	}

	private static void releaseAll() {
		TILES.values().forEach(Tile::release);
		TILES.clear();
	}

	private static Path getTileDirectory(Level world) {
		final Minecraft minecraft = Minecraft.getInstance();
		return getTileRoot()
				.resolve(sanitize(getWorldKey(minecraft)))
				.resolve(sanitize(world.dimension().identifier().toString()));
	}

	private static String getWorldKey(Minecraft minecraft) {
		if (minecraft.getSingleplayerServer() != null) {
			return minecraft.getSingleplayerServer().getWorldData().getLevelName();
		}
		final ServerData serverData = minecraft.getCurrentServer();
		return serverData == null ? "unknown" : serverData.ip;
	}

	private static String sanitize(String string) {
		return string.replaceAll("[^a-zA-Z0-9_.-]", "_");
	}

	/**
	 * Shading modes for the recorded map. Only {@link #DYNAMIC} changes how blocks are picked and lit,
	 * matching the original implementation.
	 */
	public enum MapType {
		TERRAIN, ELEVATION, SATELLITE, DYNAMIC
	}

	private static class Tile {

		private final Identifier identifier;
		private final Path path;
		private final int[] pixels = new int[TILE_SIZE * TILE_SIZE];

		/** Whether anything has ever been recorded into {@link #pixels}. */
		private boolean generated;
		/** Whether {@link #pixels} changed since {@link #texture} was uploaded. */
		private boolean needsUpload;
		/** Whether {@link #pixels} changed since it was written to disk. */
		private boolean needsSave;

		@Nullable
		private DynamicTexture texture;

		private long fetchTimeout;

		private Tile(Level world, int tileX, int tileY, int tileZ) {
			final String fileName = MapTilePaths.getFileName(mapType.name().toLowerCase(Locale.ENGLISH), tileX, tileY, tileZ);
			identifier = MTR.id("map_tile_" + fileName.substring(0, fileName.length() - ".png".length()));
			path = getTileDirectory(world).resolve(fileName);

			if (Files.exists(path)) {
				try {
					final NativeImage image = NativeImage.read(Files.readAllBytes(path));
					if (image.getWidth() == TILE_SIZE && image.getHeight() == TILE_SIZE && image.format() == NativeImage.Format.RGBA) {
						for (int x = 0; x < TILE_SIZE; x++) {
							for (int z = 0; z < TILE_SIZE; z++) {
								pixels[x + z * TILE_SIZE] = image.getPixel(x, z);
							}
						}
						generated = true;
					}
					image.close();
				} catch (Exception e) {
					MTR.LOGGER.error("Failed to read map tile " + path, e);
				}
			}
		}

		/**
		 * Creates or updates the texture of this tile, uploading {@link #pixels} to the GPU if needed.
		 *
		 * @return the texture, or {@code null} if nothing has been recorded for this tile yet
		 */
		@Nullable
		private DynamicTexture ensureTexture() {
			if (!generated) {
				return null;
			}

			if (texture == null) {
				texture = new DynamicTexture(identifier::toString, createImage());
				Minecraft.getInstance().getTextureManager().register(identifier, texture);
				needsUpload = false;
			} else if (needsUpload) {
				// setPixels closes the old image, upload pushes the new one to the GPU
				texture.setPixels(createImage());
				texture.upload();
				needsUpload = false;
			}

			return texture;
		}

		private void release() {
			if (texture != null) {
				final TextureManager textureManager = Minecraft.getInstance().getTextureManager();
				textureManager.release(identifier);
				texture = null;
			}
		}

		private boolean setPixel(int x, int z, int color) {
			final int index = x + z * TILE_SIZE;
			if (color != pixels[index]) {
				pixels[index] = color;
				return true;
			} else {
				return false;
			}
		}

		private NativeImage createImage() {
			final NativeImage image = new NativeImage(NativeImage.Format.RGBA, TILE_SIZE, TILE_SIZE, false);
			for (int x = 0; x < TILE_SIZE; x++) {
				for (int z = 0; z < TILE_SIZE; z++) {
					image.setPixel(x, z, pixels[x + z * TILE_SIZE]);
				}
			}
			return image;
		}

		private void writeToDisk() {
			needsSave = false;
			try {
				Files.createDirectories(path.getParent());
				final NativeImage image = createImage();
				try {
					// Write to a temporary file first so that readers never see a partially written tile
					final Path temporaryPath = path.resolveSibling(path.getFileName() + ".tmp");
					image.writeToFile(temporaryPath);
					try {
						Files.move(temporaryPath, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
					} catch (Exception e) {
						Files.move(temporaryPath, path, StandardCopyOption.REPLACE_EXISTING);
					}
				} finally {
					image.close();
				}
			} catch (Exception e) {
				MTR.LOGGER.error("Failed to save map tile " + path, e);
			}
		}
	}
}
