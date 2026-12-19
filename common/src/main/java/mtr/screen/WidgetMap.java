package mtr.screen;

import mtr.util.UtilitiesClient;

#if MC_VERSION >= "260200"
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
#else
import com.mojang.blaze3d.pipeline.RenderPipeline;
#endif
import com.mojang.blaze3d.vertex.VertexConsumer;
import mtr.MTR;
import mtr.RegistryClient;
import mtr.client.ClientData;
import mtr.client.IDrawing;
import mtr.data.*;
import mtr.mappings.MatrixStackWrapper;
import mtr.mappings.Text;
import mtr.util.MapTileCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
#if MC_VERSION >= "260200"
import mtr.util.MultiBufferSource;
#else
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import mtr.util.Tuple;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;


public class WidgetMap implements Renderable, NarratableEntry, GuiEventListener, IGui {

	private int x;
	private int y;
	private int width;
	private int height;
	private double scale;
	private double centerX;
	private double centerY;
	private Tuple<Integer, Integer> drawArea1, drawArea2;
	private MapState mapState;
	private boolean showStations;
	private boolean mouseDownMoved;
	private Tuple<Double, Double> pendingMapClick;

	private final TransportMode transportMode;
	private final OnDrawCorners onDrawCorners;
	private final Runnable onDrawCornersMouseRelease;
	private final Consumer<Long> onClickAddPlatformToRoute;
	private final Consumer<SavedRailBase> onClickEditSavedRail;
	private final BiFunction<Double, Double, Boolean> isRestrictedMouseArea;
	private final Consumer<Tuple<Double, Double>> onMapClicked; // 新增字段
	private final LocalPlayer player;
	private final Font textRenderer;
	private final Map<Long, Float> tileOpacityValues = new HashMap<>();

	private static final int ARGB_BLUE = 0xFF4285F4;
	private static final int SCALE_UPPER_LIMIT = 64;
	private static final double SCALE_LOWER_LIMIT = 1 / 128D;
	private static final float DARKEN_MAP = 0.8F;
	private static final float OPACITY_PER_TICK = 0.1F;

	public WidgetMap(TransportMode transportMode, OnDrawCorners onDrawCorners, Runnable onDrawCornersMouseRelease, Consumer<Long> onClickAddPlatformToRoute, Consumer<SavedRailBase> onClickEditSavedRail, BiFunction<Double, Double, Boolean> isRestrictedMouseArea, Consumer<Tuple<Double, Double>> onMapClicked) { // 构造函数新增参数
		this.transportMode = transportMode;
		this.onDrawCorners = onDrawCorners;
		this.onDrawCornersMouseRelease = onDrawCornersMouseRelease;
		this.onClickAddPlatformToRoute = onClickAddPlatformToRoute;
		this.onClickEditSavedRail = onClickEditSavedRail;
		this.isRestrictedMouseArea = isRestrictedMouseArea;
		this.onMapClicked = onMapClicked; // 赋值新增字段

		final Minecraft minecraftClient = Minecraft.getInstance();
		player = minecraftClient.player;
		textRenderer = minecraftClient.font;
		if (player == null) {
			centerX = 0;
			centerY = 0;
		} else {
			centerX = player.getX();
			centerY = player.getZ();
		}
		scale = 1;
		setShowStations(true);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
		final Tuple<Integer, Integer> topLeft = coordsToWorldPos(0, 0);
		final Tuple<Integer, Integer> bottomRight = coordsToWorldPos(width, height);
		final Tuple<Double, Double> mouseWorldPos = coordsToWorldPos((double) mouseX - x, mouseY - y);

		if (player != null) {
			// Background
			guiGraphics.fill(x, y, x + width, y + height, ARGB_BLACK);

			// World map tiles (layered below the areas, saved rails, and the player indicator)
			drawMapTiles(guiGraphics, delta, topLeft, bottomRight);

			GuiElementRenderState mapRenderer = new GuiElementRenderState() {
				@Override
				public void buildVertices(VertexConsumer vertexConsumer) {
					if (showStations) {
						ClientData.DATA_CACHE.getPosToPlatforms(transportMode).forEach((platformPos, platforms) -> drawRectangleFromWorldCoords(guiGraphics.pose(), vertexConsumer, platformPos.getX(), platformPos.getZ(), platformPos.getX() + 1, platformPos.getZ() + 1, ARGB_WHITE));
						for (final Station station : ClientData.STATIONS) {
							if (AreaBase.nonNullCorners(station)) {
								drawRectangleFromWorldCoords(guiGraphics.pose(), vertexConsumer, station.corner1, station.corner2, ARGB_BLACK_TRANSLUCENT + station.color);
							}
						}
						mouseOnSavedRail(mouseWorldPos, (savedRail, x1, z1, x2, z2) -> drawRectangleFromWorldCoords(guiGraphics.pose(), vertexConsumer, x1, z1, x2, z2, ARGB_WHITE), true);
					} else {
						ClientData.DATA_CACHE.getPosToSidings(transportMode).forEach((sidingPos, sidings) -> drawRectangleFromWorldCoords(guiGraphics.pose(), vertexConsumer, sidingPos.getX(), sidingPos.getZ(), sidingPos.getX() + 1, sidingPos.getZ() + 1, ARGB_WHITE));
						for (final Depot depot : ClientData.DEPOTS) {
							if (depot.isTransportMode(transportMode) && AreaBase.nonNullCorners(depot)) {
								drawRectangleFromWorldCoords(guiGraphics.pose(), vertexConsumer, depot.corner1, depot.corner2, ARGB_BLACK_TRANSLUCENT + depot.color);
							}
						}
						mouseOnSavedRail(mouseWorldPos, (savedRail, x1, z1, x2, z2) -> drawRectangleFromWorldCoords(guiGraphics.pose(), vertexConsumer, x1, z1, x2, z2, ARGB_WHITE), false);
					}

					if (mapState == MapState.EDITING_AREA && drawArea1 != null && drawArea2 != null) {
						drawRectangleFromWorldCoords(guiGraphics.pose(), vertexConsumer, drawArea1, drawArea2, ARGB_WHITE_TRANSLUCENT);
					}

					drawFromWorldCoords(player.getX(), player.getZ(), (x1, y1) -> {
						drawRectangle(guiGraphics.pose(), vertexConsumer, x1 - 2, y1 - 3, x1 + 2, y1 + 3, ARGB_WHITE);
						drawRectangle(guiGraphics.pose(), vertexConsumer, x1 - 3, y1 - 2, x1 + 3, y1 + 2, ARGB_WHITE);
						drawRectangle(guiGraphics.pose(), vertexConsumer, x1 - 2, y1 - 2, x1 + 2, y1 + 2, ARGB_BLUE);
					});
				}

				@Override
				public RenderPipeline pipeline() {
					return RenderPipelines.GUI;
				}

				@Override
				public TextureSetup textureSetup() {
					return TextureSetup.noTexture();
				}

				@Override
				public @Nullable ScreenRectangle scissorArea() {
					return null;
				}

				@Override
				public ScreenRectangle bounds() {
					return new ScreenRectangle(x, y, width, height);
				}
			};

			RegistryClient.submitGuiElementRenderState(guiGraphics, mapRenderer);
		}

		if (mapState == MapState.EDITING_AREA) {
			guiGraphics.text(textRenderer, Text.translatable("gui.mtr.edit_area").getString(), x + TEXT_PADDING, y + TEXT_PADDING, ARGB_WHITE);
		} else if (mapState == MapState.EDITING_ROUTE) {
			guiGraphics.text(textRenderer, Text.translatable("gui.mtr.edit_route").getString(), x + TEXT_PADDING, y + TEXT_PADDING, ARGB_WHITE);
		}

		if (scale >= 8) {
			try {
				if (showStations) {
					ClientData.DATA_CACHE.getPosToPlatforms(transportMode).forEach((platformPos, platforms) -> drawSavedRail(guiGraphics, platformPos, platforms));
				} else {
					ClientData.DATA_CACHE.getPosToSidings(transportMode).forEach((sidingPos, sidings) -> drawSavedRail(guiGraphics, sidingPos, sidings));
				}
			} catch (Exception e) {
				MTR.LOGGER.error("", e);
			}
		}

		final MultiBufferSource.BufferSource immediate = UtilitiesClient.getBufferSource();
		if (showStations) {
			for (final Station station : ClientData.STATIONS) {
				if (canDrawAreaText(station)) {
					final BlockPos pos = station.getCenter();
					final String stationString = String.format("%s|(%s)", station.name, Text.translatable("gui.mtr.zone_number", station.zone).getString());
					drawFromWorldCoords(pos.getX(), pos.getZ(), (x1, y1) -> IDrawing.drawStringWithFont(new MatrixStackWrapper.Matrix3x2f(guiGraphics.pose()), textRenderer, immediate, stationString, x + x1.floatValue(), y + y1.floatValue(), MAX_LIGHT_GLOWING,
					new IDrawing.TextDrawingCallback.GUI(guiGraphics)));
				}
			}
		} else {
			for (final Depot depot : ClientData.DEPOTS) {
				if (canDrawAreaText(depot)) {
					final BlockPos pos = depot.getCenter();
					drawFromWorldCoords(pos.getX(), pos.getZ(), (x1, y1) -> IDrawing.drawStringWithFont(new MatrixStackWrapper.Matrix3x2f(guiGraphics.pose()), textRenderer, immediate, depot.name, x + x1.floatValue(), y + y1.floatValue(), MAX_LIGHT_GLOWING,
					new IDrawing.TextDrawingCallback.GUI(guiGraphics)));
				}
			}
		}

		final String mousePosText = String.format("(%s, %s)", RailwayData.round(mouseWorldPos.getA(), 1), RailwayData.round(mouseWorldPos.getB(), 1));
		guiGraphics.text(textRenderer, mousePosText, x + width - TEXT_PADDING - textRenderer.width(mousePosText), y + TEXT_PADDING, ARGB_WHITE);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		mouseDownMoved = true;
		if (mapState == MapState.EDITING_AREA) {
			drawArea2 = coordsToWorldPos((int) Math.round(event.x() - x), (int) Math.round(event.y() - y));
			if (drawArea1.getA().equals(drawArea2.getA())) {
				drawArea2 = new Tuple<>(drawArea2.getA() + 1, drawArea2.getB());
			}
			if (drawArea1.getB().equals(drawArea2.getB())) {
				drawArea2 = new Tuple<>(drawArea2.getA(), drawArea2.getB() + 1);
			}
			onDrawCorners.onDrawCorners(drawArea1, drawArea2);
		} else {
			centerX -= deltaX / scale;
			centerY -= deltaY / scale;
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (mapState == MapState.EDITING_AREA) {
			onDrawCornersMouseRelease.run();
		}
		if (!mouseDownMoved && pendingMapClick != null) {
			onMapClicked.accept(pendingMapClick);
		}
		pendingMapClick = null;
		mouseDownMoved = false;
		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean isDoubleClick) {
		if (isMouseOver(event.x(), event.y())) {
			final Tuple<Double, Double> mouseWorldPos = coordsToWorldPos(event.x() - x, event.y() - y);
			if (ClientData.hasPermission()) {
				mouseDownMoved = false;
				boolean isOnSavedRail = false;
				if (mapState == MapState.EDITING_AREA) {
					drawArea1 = coordsToWorldPos((int) (event.x() - x), (int) (event.y() - y));
					drawArea2 = null;
				} else if (mapState == MapState.EDITING_ROUTE) {
					isOnSavedRail = mouseOnSavedRail(mouseWorldPos, (savedRail, x1, z1, x2, z2) -> onClickAddPlatformToRoute.accept(savedRail.id), true);
				} else {
					isOnSavedRail = mouseOnSavedRail(mouseWorldPos, (savedRail, x1, z1, x2, z2) -> onClickEditSavedRail.accept(savedRail), showStations);
				}
				pendingMapClick = mapState == MapState.DEFAULT && !isOnSavedRail ? mouseWorldPos : null;
			}
			return true;
		} else {
			return false;
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double amount) {
		final double oldScale = scale;
		if (oldScale > SCALE_LOWER_LIMIT && amount < 0) {
			centerX -= (mouseX - x - width / 2D) / scale;
			centerY -= (mouseY - y - height / 2D) / scale;
		}
		scale(amount);
		if (oldScale < SCALE_UPPER_LIMIT && amount > 0) {
			centerX += (mouseX - x - width / 2D) / scale;
			centerY += (mouseY - y - height / 2D) / scale;
		}
		return true;
	}

	@Override
	public boolean isMouseOver(double mouseX, double mouseY) {
		return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height && !(mouseX >= x + width - SQUARE_SIZE * 10 && mouseY >= y + height - SQUARE_SIZE) && !isRestrictedMouseArea.apply(mouseX, mouseY);
	}

	@Override
	public NarrationPriority narrationPriority() {
		return NarrationPriority.NONE;
	}

	@Override
	public void updateNarration(NarrationElementOutput narrationElementOutput) {
	}

	public void setFocused(boolean focused) {
	}

	public boolean isFocused() {
		return false;
	}

	public void setPositionAndSize(int x, int y, int width, int height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
	}

	public void scale(double amount) {
		scale *= Math.pow(2, amount);
		scale = Mth.clamp(scale, SCALE_LOWER_LIMIT, SCALE_UPPER_LIMIT);
	}

	public void find(double x1, double z1, double x2, double z2) {
		centerX = (x1 + x2) / 2;
		centerY = (z1 + z2) / 2;
		scale = Math.max(2, scale);
	}

	public void find(BlockPos pos) {
		centerX = pos.getX();
		centerY = pos.getZ();
		scale = Math.max(8, scale);
	}

	public void startEditingArea(AreaBase editingArea) {
		mapState = MapState.EDITING_AREA;
		drawArea1 = editingArea.corner1;
		drawArea2 = editingArea.corner2;
	}

	public void startEditingRoute() {
		mapState = MapState.EDITING_ROUTE;
	}

	public void stopEditing() {
		mapState = MapState.DEFAULT;
	}

	public void setShowStations(boolean showStations) {
		this.showStations = showStations;
	}

	private boolean mouseOnSavedRail(Tuple<Double, Double> mouseWorldPos, MouseOnSavedRailCallback mouseOnSavedRailCallback, boolean isPlatform) {
		final boolean[] found = {false};
		try {
			(isPlatform ? ClientData.DATA_CACHE.getPosToPlatforms(transportMode) : ClientData.DATA_CACHE.getPosToSidings(transportMode)).forEach((savedRailPos, savedRails) -> {
				final int savedRailCount = savedRails.size();
				for (int i = 0; i < savedRailCount; i++) {
					final float left = savedRailPos.getX();
					final float right = savedRailPos.getX() + 1;
					final float top = savedRailPos.getZ() + (float) i / savedRailCount;
					final float bottom = savedRailPos.getZ() + (i + 1F) / savedRailCount;
					if (RailwayData.isBetween(mouseWorldPos.getA(), left, right) && RailwayData.isBetween(mouseWorldPos.getB(), top, bottom)) {
						found[0] = true;
						mouseOnSavedRailCallback.mouseOnSavedRailCallback(savedRails.get(i), left, top, right, bottom);
					}
				}
			});
		} catch (ConcurrentModificationException ignored) {
		} catch (Exception e) {
			MTR.LOGGER.error("", e);
		}
		return found[0];
	}

	private Tuple<Integer, Integer> coordsToWorldPos(int mouseX, int mouseY) {
		final Tuple<Double, Double> worldPos = coordsToWorldPos((double) mouseX, mouseY);
		return new Tuple<>((int) Math.floor(worldPos.getA()), (int) Math.floor(worldPos.getB()));
	}

	private Tuple<Double, Double> coordsToWorldPos(double mouseX, double mouseY) {
		final double left = (mouseX - width / 2D) / scale + centerX;
		final double right = (mouseY - height / 2D) / scale + centerY;
		return new Tuple<>(left, right);
	}

	private void drawFromWorldCoords(double worldX, double worldZ, BiConsumer<Double, Double> callback) {
		final double coordsX = (worldX - centerX) * scale + width / 2D;
		final double coordsY = (worldZ - centerY) * scale + height / 2D;
		if (RailwayData.isBetween(coordsX, 0, width) && RailwayData.isBetween(coordsY, 0, height)) {
			callback.accept(coordsX, coordsY);
		}
	}

	private void drawRectangleFromWorldCoords(Matrix3x2fStack matrices, VertexConsumer buffer, Tuple<Integer, Integer> corner1, Tuple<Integer, Integer> corner2, int color) {
		drawRectangleFromWorldCoords(matrices, buffer, corner1.getA(), corner1.getB(), corner2.getA(), corner2.getB(), color);
	}

	private void drawRectangleFromWorldCoords(Matrix3x2fStack matrices, VertexConsumer buffer, double posX1, double posZ1, double posX2, double posZ2, int color) {
		final double x1 = (posX1 - centerX) * scale + width / 2D;
		final double z1 = (posZ1 - centerY) * scale + height / 2D;
		final double x2 = (posX2 - centerX) * scale + width / 2D;
		final double z2 = (posZ2 - centerY) * scale + height / 2D;
		drawRectangle(matrices, buffer, x1, z1, x2, z2, color);
	}

	private void drawRectangle(Matrix3x2fStack matrices, VertexConsumer buffer, double xA, double yA, double xB, double yB, int color) {
		final double x1 = Math.min(xA, xB);
		final double y1 = Math.min(yA, yB);
		final double x2 = Math.max(xA, xB);
		final double y2 = Math.max(yA, yB);
		if (x1 < width && y1 < height && x2 >= 0 && y2 >= 0) {
			IDrawing.drawRectangle(matrices, buffer, x + Math.max(0, x1), y + y1, x + x2, y + y2, color);
		}
	}

	private boolean canDrawAreaText(AreaBase areaBase) {
		return areaBase.getCenter() != null && scale >= 80F / Math.max(Math.abs(areaBase.corner1.getA() - areaBase.corner2.getA()), Math.abs(areaBase.corner1.getB() - areaBase.corner2.getB()));
	}

	private void drawSavedRail(GuiGraphicsExtractor guiGraphics, BlockPos savedRailPos, List<? extends SavedRailBase> savedRails) {
		final int savedRailCount = savedRails.size();
		for (int i = 0; i < savedRailCount; i++) {
			final int index = i;
			drawFromWorldCoords(savedRailPos.getX() + 0.5, savedRailPos.getZ() + (i + 0.5) / savedRailCount, (x1, y1) -> guiGraphics.centeredText(textRenderer, savedRails.get(index).name, x + x1.intValue(), y + y1.intValue() - TEXT_HEIGHT / 2, ARGB_WHITE));
		}
	}

	/**
	 * Draws the cached world map tiles that are currently visible.
	 * <br/>
	 * Ported from MTR 4.0's {@code MapComponent.draw} (which drew one {@code VertexBuffer} per tile), adapted to
	 * Minecraft 26.1's GUI render states, which are backed by textures instead of vertex buffers.
	 */
	private void drawMapTiles(GuiGraphicsExtractor guiGraphics, float delta, Tuple<Integer, Integer> topLeft, Tuple<Integer, Integer> bottomRight) {
		final int playerY = player == null ? 0 : player.blockPosition().getY();
		final int minTileX = Math.floorDiv(topLeft.getA(), MapTileCache.TILE_SIZE);
		final int maxTileX = Math.floorDiv(bottomRight.getA(), MapTileCache.TILE_SIZE);
		final int minTileZ = Math.floorDiv(topLeft.getB(), MapTileCache.TILE_SIZE);
		final int maxTileZ = Math.floorDiv(bottomRight.getB(), MapTileCache.TILE_SIZE);

		for (int tileX = minTileX; tileX <= maxTileX; tileX++) {
			for (int tileZ = minTileZ; tileZ <= maxTileZ; tileZ++) {
				final long key = BlockPos.asLong(tileX, 0, tileZ);
				final DynamicTexture texture = MapTileCache.getTile(tileX, playerY, tileZ);

				if (texture == null) {
					tileOpacityValues.remove(key);
					continue;
				}

				final float opacity = tileOpacityValues.getOrDefault(key, 0F);
				final float newOpacity = Math.min(1, opacity + delta * OPACITY_PER_TICK);
				if (opacity < 1) {
					tileOpacityValues.put(key, newOpacity);
				}

				final double screenX1 = (tileX * MapTileCache.TILE_SIZE - centerX) * scale + width / 2D;
				final double screenZ1 = (tileZ * MapTileCache.TILE_SIZE - centerY) * scale + height / 2D;
				final double screenSize = MapTileCache.TILE_SIZE * scale;

				final double clippedX1 = Math.max(screenX1, 0);
				final double clippedX2 = Math.min(screenX1 + screenSize, width);
				final double clippedZ1 = Math.max(screenZ1, 0);
				final double clippedZ2 = Math.min(screenZ1 + screenSize, height);

				if (clippedX2 <= clippedX1 || clippedZ2 <= clippedZ1) {
					continue;
				}

				final int shade = Mth.clamp(Math.round(255 * DARKEN_MAP * newOpacity), 0, 255);
				RegistryClient.submitGuiElementRenderState(guiGraphics, new MapTileRenderState(
						new Matrix3x2f(guiGraphics.pose()),
						texture,
						(float) (x + clippedX1),
						(float) (y + clippedZ1),
						(float) (x + clippedX2),
						(float) (y + clippedZ2),
						(float) ((clippedX1 - screenX1) / screenSize),
						(float) ((clippedZ1 - screenZ1) / screenSize),
						(float) ((clippedX2 - screenX1) / screenSize),
						(float) ((clippedZ2 - screenZ1) / screenSize),
						ARGB_BLACK | (shade << 16) | (shade << 8) | shade
				));
			}
		}

		MapTileCache.tick();
	}

	private static class MapTileRenderState implements GuiElementRenderState {

		private final Matrix3x2fc pose;
		private final TextureSetup textureSetup;
		private final float x1;
		private final float y1;
		private final float x2;
		private final float y2;
		private final float u1;
		private final float v1;
		private final float u2;
		private final float v2;
		private final int color;

		private MapTileRenderState(Matrix3x2fc pose, DynamicTexture texture, float x1, float y1, float x2, float y2, float u1, float v1, float u2, float v2, int color) {
			this.pose = pose;
			textureSetup = TextureSetup.singleTexture(texture.getTextureView(), texture.getSampler());
			this.x1 = x1;
			this.y1 = y1;
			this.x2 = x2;
			this.y2 = y2;
			this.u1 = u1;
			this.v1 = v1;
			this.u2 = u2;
			this.v2 = v2;
			this.color = color;
		}

		@Override
		public void buildVertices(VertexConsumer vertexConsumer) {
			vertexConsumer.addVertexWith2DPose(pose, x1, y1).setUv(u1, v1).setColor(color);
			vertexConsumer.addVertexWith2DPose(pose, x1, y2).setUv(u1, v2).setColor(color);
			vertexConsumer.addVertexWith2DPose(pose, x2, y2).setUv(u2, v2).setColor(color);
			vertexConsumer.addVertexWith2DPose(pose, x2, y1).setUv(u2, v1).setColor(color);
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI_TEXTURED;
		}

		@Override
		public TextureSetup textureSetup() {
			return textureSetup;
		}

		@Override
		public @Nullable ScreenRectangle scissorArea() {
			return null;
		}

		@Override
		public ScreenRectangle bounds() {
			return new ScreenRectangle((int) x1, (int) y1, Math.max(1, (int) (x2 - x1)), Math.max(1, (int) (y2 - y1)));
		}
	}

	@FunctionalInterface
	public interface OnDrawCorners {
		void onDrawCorners(Tuple<Integer, Integer> corner1, Tuple<Integer, Integer> corner2);
	}

	@FunctionalInterface
	private interface MouseOnSavedRailCallback {
		void mouseOnSavedRailCallback(SavedRailBase savedRail, double x1, double z1, double x2, double z2);
	}

	private enum MapState {DEFAULT, EDITING_AREA, EDITING_ROUTE}
}