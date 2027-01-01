package mtr.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mtr.mappings.Text;
import mtr.screen.base.MTRScreen;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.model.object.cart.MinecartModel;
import net.minecraft.ChatFormatting;
#if MC_VERSION >= "260200"
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.font.TextRenderable;
#else
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.Util;
import net.minecraft.client.renderer.MultiBufferSource;
#endif
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.entity.state.MinecartRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public interface UtilitiesClient {

	static final Map<ChatFormatting, Integer> FORMATTING_COLORS = new EnumMap<>(ChatFormatting.class);

	static Map<ChatFormatting, Integer> buildFormattingColors() {
		// MC 26.3 dropped ChatFormatting#getColor, so the legacy palette is spelled out here.
		FORMATTING_COLORS.put(ChatFormatting.BLACK, 0x000000);
		FORMATTING_COLORS.put(ChatFormatting.DARK_BLUE, 0x0000AA);
		FORMATTING_COLORS.put(ChatFormatting.DARK_GREEN, 0x00AA00);
		FORMATTING_COLORS.put(ChatFormatting.DARK_AQUA, 0x00AAAA);
		FORMATTING_COLORS.put(ChatFormatting.DARK_RED, 0xAA0000);
		FORMATTING_COLORS.put(ChatFormatting.DARK_PURPLE, 0xAA00AA);
		FORMATTING_COLORS.put(ChatFormatting.GOLD, 0xFFAA00);
		FORMATTING_COLORS.put(ChatFormatting.GRAY, 0xAAAAAA);
		FORMATTING_COLORS.put(ChatFormatting.DARK_GRAY, 0x555555);
		FORMATTING_COLORS.put(ChatFormatting.BLUE, 0x5555FF);
		FORMATTING_COLORS.put(ChatFormatting.GREEN, 0x55FF55);
		FORMATTING_COLORS.put(ChatFormatting.AQUA, 0x55FFFF);
		FORMATTING_COLORS.put(ChatFormatting.RED, 0xFF5555);
		FORMATTING_COLORS.put(ChatFormatting.LIGHT_PURPLE, 0xFF55FF);
		FORMATTING_COLORS.put(ChatFormatting.YELLOW, 0xFFFF55);
		FORMATTING_COLORS.put(ChatFormatting.WHITE, 0xFFFFFF);
		return FORMATTING_COLORS;
	}

	static Integer getFormattingColor(ChatFormatting formatting) {
#if MC_VERSION >= "260200"
		return buildFormattingColors().get(formatting);
#else
		return formatting.getColor();
#endif
	}

	static NativeImage readNativeImage(InputStream inputStream) throws IOException {
#if MC_VERSION >= "260200"
		// MC 26.3 dropped the explicit pixel format argument.
		return NativeImage.read(inputStream);
#else
		return NativeImage.read(NativeImage.Format.RGBA, inputStream);
#endif
	}

	static void openFile(File file) {
#if MC_VERSION >= "260200"
		Blaze3D.openPath(file.toPath());
#else
		Util.getPlatform().openFile(file);
#endif
	}

	static void openUri(String uri) {
#if MC_VERSION >= "260200"
		Blaze3D.openUri(URI.create(uri));
#else
		Util.getPlatform().openUri(uri);
#endif
	}

	static void setHideGui(boolean hide) {
#if MC_VERSION >= "260200"
		// MC 26.3 moved the HUD visibility flag from the options onto the HUD itself.
		final net.minecraft.client.gui.Hud hud = Minecraft.getInstance().gui.hud;
		if (hud.isHidden() != hide) {
			hud.toggle();
		}
#else
		Minecraft.getInstance().options.hideGui = hide;
#endif
	}

	static boolean isHideGui() {
#if MC_VERSION >= "260200"
		return Minecraft.getInstance().gui.hud.isHidden();
#else
		return Minecraft.getInstance().options.hideGui;
#endif
	}

	static void reloadChunkRendering() {
		final Minecraft client = Minecraft.getInstance();
#if MC_VERSION >= "260200"
		if (client.level != null) {
			client.levelRenderer.invalidateCompiledGeometry(client.level, client.options, client.gameRenderer.mainCamera(), client.getBlockColors());
		}
#else
		client.levelRenderer.allChanged();
#endif
	}

	static void drawInBatch(Font textRenderer, FormattedCharSequence formattedCharSequence, float x, float y, int color, boolean shadow, Matrix4f matrix4f, MultiBufferSource immediate, int overlay, int light) {
#if MC_VERSION >= "260200"
		// MC 26.3 prepares the glyphs and leaves it to the caller where they go, so they are pushed
		// straight into the buffer source that was handed to us.
		final MultiBufferSource buffers = immediate == null ? MultiBufferSource.current() : immediate;
		textRenderer.prepareText(formattedCharSequence, x, y, color, shadow, false, 0).visit(new Font.GlyphVisitor() {
			@Override
			public void acceptRenderable(TextRenderable renderable) {
				renderable.render(matrix4f, buffers.getBuffer(renderable.renderType(Font.DisplayMode.NORMAL)), light, false);
			}
		});
#else
		textRenderer.drawInBatch(formattedCharSequence, x, y, color, shadow, matrix4f, immediate, Font.DisplayMode.NORMAL, overlay, light);
#endif
	}

	/**
	 * MC 26.3 dropped the shared buffer source, so the mod's immediate mode drawing now records into
	 * submit nodes instead. Every call site behaves the same on both versions.
	 */
	static MultiBufferSource.BufferSource getBufferSource() {
#if MC_VERSION >= "260200"
		return MultiBufferSource.currentBufferSource();
#else
		return Minecraft.getInstance().renderBuffers().bufferSource();
#endif
	}

	static void setScreen(Minecraft client, MTRScreen screen) {
		client.setScreenAndShow(screen);
	}

	static Screen getScreen(Minecraft client) {
#if MC_VERSION >= "260200"
		// MC 26.3 moved the current screen from Minecraft to Gui.
		return client.gui.screen();
#else
		return client.screen;
#endif
	}

	static Camera getMainCamera(GameRenderer gameRenderer) {
#if MC_VERSION >= "260200"
		return gameRenderer.mainCamera();
#else
		return gameRenderer.getMainCamera();
#endif
	}

	static void rotate(PoseStack matrices, org.joml.Quaternionfc quaternion) {
#if MC_VERSION >= "260200"
		matrices.rotate(quaternion);
#else
		matrices.mulPose(quaternion);
#endif
	}

	static RenderBuffers getRenderBuffers(Minecraft client) {
#if MC_VERSION >= "260200"
		// MC 26.3 moved the render buffers onto GameRenderer.
		return client.gameRenderer.renderBuffers();
#else
		return client.renderBuffers();
#endif
	}

	static EntityModel<MinecartRenderState> getMinecartModel() {
		return new MinecartModel(MinecartModel.createBodyLayer().bakeRoot());
	}

	static EntityModel<BoatRenderState> getBoatModel() {
		return new BoatModel(BoatModel.createBoatModel().bakeRoot());
	}

	static int getRenderDistance() {
		return Minecraft.getInstance().options.renderDistance().get();
	}

	static List<Resource> getResources(ResourceManager resourceManager, Identifier Identifier) throws IOException {
		return resourceManager.getResourceStack(Identifier);
	}

	static boolean hasResource(Identifier Identifier) {
		return Minecraft.getInstance().getResourceManager().getResource(Identifier).isPresent();
	}

	static boolean isHovered(AbstractWidget widget) {
		return widget.isHoveredOrFocused();
	}

	/**
	 * Mouse button numbers are backend specific: 26.1 uses GLFW numbers (left 0, right 1, middle 2),
	 * while 26.2+ creates its window through SDL and reports SDL numbers (left 1, middle 2, right 3).
	 * Compare with these helpers instead of hardcoding a number.
	 */
	static boolean isLeftClick(MouseButtonEvent event) {
		return event.button() == InputConstants.MOUSE_BUTTON_LEFT;
	}

	static boolean isRightClick(MouseButtonEvent event) {
		return event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
	}

	static boolean isMiddleClick(MouseButtonEvent event) {
		return event.button() == InputConstants.MOUSE_BUTTON_MIDDLE;
	}

	static File getResourcePackDirectory(Minecraft minecraft) {
		return minecraft.getResourcePackDirectory().toFile();
	}

	static Button newButton(Button.OnPress onPress) {
		return newButton(Text.literal(""), onPress);
	}

	static Button newButton(Component component, Button.OnPress onPress) {
		return Button.builder(component, onPress).build();
	}

	static Button newButton(int height, Component component, Button.OnPress onPress) {
		return Button.builder(component, onPress).size(0, height).build();
	}

	static int getWidgetX(AbstractWidget widget) {
		return widget.getX();
	}

	static void setWidgetX(AbstractWidget widget, int x) {
		widget.setX(x);
	}

	static void setWidgetY(AbstractWidget widget, int y) {
		widget.setY(y);
	}

	static int getWidgetY(AbstractWidget widget) {
		return widget.getY();
	}

	static void rotateX(PoseStack matrices, float angle) {
		UtilitiesClient.rotate(matrices, Axis.XP.rotation(angle));
	}

	static void rotateXDegrees(PoseStack matrices, float angle) {
		UtilitiesClient.rotate(matrices, Axis.XP.rotationDegrees(angle));
	}

	static void rotateY(PoseStack matrices, float angle) {
		UtilitiesClient.rotate(matrices, Axis.YP.rotation(angle));
	}

	static void rotateYDegrees(PoseStack matrices, float angle) {
		UtilitiesClient.rotate(matrices, Axis.YP.rotationDegrees(angle));
	}

	static void rotateZ(PoseStack matrices, float angle) {
		UtilitiesClient.rotate(matrices, Axis.ZP.rotation(angle));
	}

	static void rotateZDegrees(PoseStack matrices, float angle) {
		UtilitiesClient.rotate(matrices, Axis.ZP.rotationDegrees(angle));
	}
}
